#version 330

layout(std140) uniform SamplerInfo {
    vec2 OutSize;
    vec2 InSize;
};
// Порядок полей обязан совпадать со списком в post_effect/weather_blizzard.json.
layout(std140) uniform ZenithPost {
    float NearPlane;
    float FarPlane;
    float TanHalfFov;
    float Aspect;
    float SkyPitch;
    float SkyYaw;
    // Сила метели: доля режима на экране, умноженная на ползунок. Единица — видимость около
    // семидесяти блоков, двойка — вдвое меньше.
    float Amount;
    float Time;
    // y — высота камеры в мире; x и z не нужны: колонка камеры приходит в CoverCam.
    vec4 CameraPosition4;
    vec4 CoverInfo;
    vec4 CoverCam;
    // xy — куда дует ветер (единичный вектор в плоскости мира), z — скорость ветра сейчас,
    // блоков в секунду, вместе с порывом, w — порыв 0..1.
    vec4 FlowAxis;
    // Камера в системах отсчёта, которые несёт ветер: снежинки, рукава метели и позёмка
    // движутся с разной скоростью, и у каждого слоя своё начало. Считаются на процессоре в
    // double и сворачиваются по периоду решётки — см. PERIOD.
    vec4 FlakeOrigin4;
    vec4 VeilOrigin4;
    vec4 DriftOrigin4;
    // Свет, рассеянный взвесью, — цвет самой метели.
    vec4 LightColor4;
    vec4 FlakeColor4;
    // xyz — направление на светило, w — сколько его пробивается сквозь тучи.
    vec4 SunDir4;
    vec4 SunColor4;
    float Visibility;
    float GroundBase;
    float FallSpeed;
    float Shutter;
    // Ползунок снежинок: в метель хлопья рисует только этот проход.
    float FlakeDensity;
};
#define CameraPosition CameraPosition4.xyz
#define FlakeOrigin FlakeOrigin4.xyz
#define VeilOrigin VeilOrigin4.xyz
#define DriftOrigin DriftOrigin4.xyz
#define LightColor LightColor4.rgb
#define FlakeColor FlakeColor4.rgb
#define SunDir SunDir4.xyz
#define SunColor SunColor4.rgb

// Метель. Не частицы и не ровный туман, а три слоя одной и той же взвеси.
//
// 1. Мгла. Снег в воздухе гасит даль по закону Бугера: видимость метели — это расстояние, на
//    котором от света предмета остаётся пять процентов. Взвесь не ровная: ветер гонит её
//    рукавами, которые то закрывают склон, то открывают, — поэтому плотность вдоль луча
//    интегрируется по шагам, и рукава видно как бегущие по миру полосы. Снизу взвесь гуще:
//    основная масса снега несётся в нижних метрах.
// 2. Позёмка. Снег, сорванный с наста, струями течёт по самой поверхности высотой по колено.
//    Шагами марша такой слой не поймать — он тоньше шага, — поэтому он считается отдельно,
//    в точке, куда смотрит пиксель: сколько луч прошёл в слое и какая там струя.
// 3. Снежинки. Ближние хлопья — отдельные, с размазкой за время выдержки: в метель они
//    пролетают мимо со скоростью ветра и читаются чертами, а не точками. Хлопья сидят в
//    решётке, которую несёт ветер, и луч проходит её ячейки по порядку (DDA): картинка
//    привязана к миру и не плывёт при поворотах головы.
//
// Под крышей, в пещере и в доме метели нет: каждый отсчёт проверяется по карте навесов, той
// же, что у глянца, — из окна метель видно, а в комнате её нет.

uniform sampler2D InSampler;
uniform sampler2D DepthSampler;
uniform sampler2D CoverSampler;

in vec2 texCoord;
in vec2 oneTexel;

out vec4 fragColor;

// Период решёток в блоках. Начала слоёв сворачиваются по нему на процессоре, и все решётки
// повторяются через ровно столько же: ячейки снежинок и узлы шума кратны ему, поэтому
// свёртка не сдвигает ни одной снежинки. Без неё начала росли бы со временем без предела, и
// во float снег через час ветра дрожал бы сотыми долями блока.
const float PERIOD = 2048.0;

// Восемь шагов: рукава крупные, и с дроблением шага больше их не различить, а каждый шаг —
// шестнадцать хешей шума на пиксель во весь экран.
const int STEPS = 6;
// Докуда шагает марш. Дальше рукава уже неразличимы — там остаток пути считается разом.
const float MARCH_FAR = 80.0;
// До какой дальности считаются отдельные снежинки. Дальше хлопок мельче пикселя, и снег
// там — уже мгла.
const float FLAKE_FAR = 9.0;
const float FLAKE_NEAR = 0.3;
const int FLAKE_CELLS = 24;
// Ячейка решётки снежинок, блоки: вдоль ветра, по высоте, поперёк. Вдоль ветра ячейка длиннее
// — в ней должна поместиться черта размазки, иначе хлопок обрезался бы гранью ячейки.
const vec3 CELL = vec3(1.0, 0.5, 0.5);
const float FLAKE_RADIUS = 0.022;
const float FLAKE_RADIUS_SPAN = 0.030;
// Небо считается на таком расстоянии: дальше метель всё равно глухая.
const float SKY_DISTANCE = 360.0;
// Высота слоя позёмки, блоки.
const float DRIFT_LAYER = 0.85;

float camPitchCos;
float camPitchSin;
float camYawCos;
float camYawSin;

vec3 toWorld(vec3 v) {
    vec3 p = vec3(v.x, v.y * camPitchCos + v.z * camPitchSin, v.z * camPitchCos - v.y * camPitchSin);
    return vec3(p.x * camYawCos + p.z * camYawSin, p.y, p.z * camYawCos - p.x * camYawSin);
}

float linearDepth(float depth) {
    float ndc = depth * 2.0 - 1.0;
    return 2.0 * NearPlane * FarPlane / (FarPlane + NearPlane - ndc * (FarPlane - NearPlane));
}

// Мир в систему ветра: x — по ветру, y — вверх, z — поперёк.
vec3 toFlow(vec3 world) {
    return vec3(world.x * FlowAxis.x + world.z * FlowAxis.y, world.y,
            world.z * FlowAxis.x - world.x * FlowAxis.y);
}

// Целочисленный хеш (PCG3D): три независимых значения за раз и без синусов. Решётка — целые
// числа, свёрнутые по периоду, поэтому хеш и повторяется ровно с ним.
uvec3 pcg3d(uvec3 v) {
    v = v * 1664525u + 1013904223u;
    v.x += v.y * v.z;
    v.y += v.z * v.x;
    v.z += v.x * v.y;
    v ^= v >> 16u;
    v.x += v.y * v.z;
    v.y += v.z * v.x;
    v.z += v.x * v.y;
    return v;
}

float lattice(vec3 cell, vec3 period) {
    return float(pcg3d(uvec3(mod(cell, period))).x) * (1.0 / 4294967295.0);
}

// Шум значений с периодом period узлов по каждой оси.
float periodicNoise(vec3 p, vec3 period) {
    vec3 i = floor(p);
    vec3 f = p - i;
    vec3 u = f * f * (3.0 - 2.0 * f);
    float n000 = lattice(i, period);
    float n100 = lattice(i + vec3(1.0, 0.0, 0.0), period);
    float n010 = lattice(i + vec3(0.0, 1.0, 0.0), period);
    float n110 = lattice(i + vec3(1.0, 1.0, 0.0), period);
    float n001 = lattice(i + vec3(0.0, 0.0, 1.0), period);
    float n101 = lattice(i + vec3(1.0, 0.0, 1.0), period);
    float n011 = lattice(i + vec3(0.0, 1.0, 1.0), period);
    float n111 = lattice(i + vec3(1.0, 1.0, 1.0), period);
    return mix(mix(mix(n000, n100, u.x), mix(n010, n110, u.x), u.y),
            mix(mix(n001, n101, u.x), mix(n011, n111, u.x), u.y), u.z);
}

// Рукава метели: крупные полосы, вытянутые по ветру втрое против поперечника. Частоты —
// степени двойки, чтобы PERIOD делился на них нацело.
const vec3 VEIL_FREQ = vec3(1.0 / 32.0, 1.0 / 16.0, 1.0 / 8.0);

float veil(vec3 flow) {
    vec3 p = flow * VEIL_FREQ;
    vec3 period = PERIOD * VEIL_FREQ;
    float n = periodicNoise(p, period) * 0.66 + periodicNoise(p * 2.0 + 11.0, period * 2.0) * 0.34;
    return smoothstep(0.30, 0.80, n);
}

// Струи позёмки: узкие и длинные, вчетверо длиннее по ветру, чем поперёк.
const vec3 DRIFT_FREQ = vec3(1.0 / 4.0, 1.0 / 2.0, 1.0);

float driftStreams(vec3 flow) {
    vec3 p = flow * DRIFT_FREQ;
    vec3 period = PERIOD * DRIFT_FREQ;
    float n = periodicNoise(p, period) * 0.62 + periodicNoise(p * 2.0 + 5.0, period * 2.0) * 0.38;
    return smoothstep(0.38, 0.86, n);
}

// Навес и земля колонки под точкой (смещение от камеры): x — сколько неба над точкой, y —
// высота земли. Под кроной метель тише, но идёт — ветер задувает снег под деревья; земли под
// кроной карта не знает, и за неё берётся общий уровень вокруг.
vec2 coverProbe(vec3 offset) {
    if (CoverInfo.w < 0.5) {
        return vec2(1.0, GroundBase);
    }
    vec2 cell = floor(CoverCam.xy + offset.xz) - CoverInfo.xy;
    if (cell.x < 0.0 || cell.y < 0.0 || cell.x >= CoverInfo.z || cell.y >= CoverInfo.z) {
        return vec2(1.0, GroundBase);
    }
    vec4 data = texelFetch(CoverSampler, ivec2(cell), 0);
    float code = floor(data.r * 255.0 + 0.5) * 256.0 + floor(data.g * 255.0 + 0.5);
    if (code < 0.5) {
        return vec2(1.0, GroundBase);
    }
    float coverY = code / 64.0 - 128.0;
    float open = smoothstep(coverY - 1.25, coverY - 0.95, CameraPosition.y + offset.y);
    if (data.b > 0.5) {
        return vec2(mix(0.45, 1.0, open), GroundBase);
    }
    return vec2(open, coverY);
}

// Сколько снега в воздухе на высоте h над землёй: основная масса несётся в нижних метрах,
// выше остаётся то, что падает из туч.
float heightProfile(float h) {
    return 0.62 + 0.95 * exp(-max(h, 0.0) / 3.5);
}

// Индикатриса Хеньи — Гринстейна: снежинка рассеивает свет в основном вперёд, и светило за
// пеленой стоит размытым пятном.
float phaseHG(float cosTheta, float g) {
    float g2 = g * g;
    return (1.0 - g2) / (12.566 * pow(max(1.0 + g2 - 2.0 * g * cosTheta, 1.0e-4), 1.5));
}

float interleavedNoise(vec2 pixel) {
    return fract(52.9829189 * fract(dot(pixel, vec2(0.06711056, 0.00583715))));
}

void main() {
    camPitchCos = cos(SkyPitch);
    camPitchSin = sin(SkyPitch);
    camYawCos = cos(SkyYaw);
    camYawSin = sin(SkyYaw);

    vec4 source = texture(InSampler, texCoord);
    if (Amount <= 0.001) {
        fragColor = source;
        return;
    }
    float depth = texture(DepthSampler, texCoord).r;
    bool sky = depth >= 0.999999;

    vec2 ndc = texCoord * 2.0 - 1.0;
    vec3 rayView = vec3(ndc.x * Aspect * TanHalfFov, ndc.y * TanHalfFov, -1.0);
    // Глубина кадра — расстояние по оси взгляда; вдоль луча оно длиннее на длину rayView.
    float rayLength = sky ? SKY_DISTANCE : linearDepth(depth) * length(rayView);
    vec3 dir = normalize(toWorld(rayView));
    vec3 dirFlow = toFlow(dir);

    vec2 pixel = texCoord * OutSize;
    float jitter = interleavedNoise(pixel);

    float gust = FlowAxis.w;
    float sigmaBase = 3.0 / max(Visibility, 1.0) * Amount * (0.85 + 0.30 * gust);

    // Свет взвеси: рассеянный свет неба и вперёд — светило, сколько его пробивается.
    // Ореол вокруг светила мягкий (g = 0.35) и неяркий: в метели солнце — бледный диск в
    // пелене, а не прожектор.
    vec3 medium = LightColor + SunColor * SunDir4.w * phaseHG(dot(dir, normalize(SunDir)), 0.35) * 1.2;

    vec3 color = source.rgb;

    // ---------------------------------------------------------------- 2. Позёмка
    if (!sky) {
        vec3 hit = dir * rayLength;
        vec2 under = coverProbe(hit + vec3(0.0, 0.1, 0.0));
        float lift = CameraPosition.y + hit.y - under.y;
        // Струи начинаются с ветром посильнее: при лёгком ветре снег лежит.
        float windy = smoothstep(4.0, 11.0, FlowAxis.z);
        float layer = exp(-max(lift, 0.0) / (DRIFT_LAYER * 0.6)) * under.x * windy;
        if (layer > 0.003) {
            // Сколько луч прошёл в слое перед точкой. У ног взгляд пересекает слой круто и коротко,
            // вдали — по касательной. Путь в слое ограничен пятью блоками: без предела взгляд
            // вдоль земли набирал в нём по два десятка блоков, и позёмка вставала белой стеной.
            float inside = min(min(rayLength, DRIFT_LAYER / max(abs(dir.y), 0.04)), 5.0);
            vec3 back = hit - dir * inside * 0.5;
            float streams = driftStreams(DriftOrigin + toFlow(hit)) * 0.6
                    + driftStreams(DriftOrigin + toFlow(back)) * 0.4;
            // Вдали струи уже не различить — там их работу делает мгла.
            float nearDrift = 1.0 - smoothstep(24.0, 48.0, rayLength);
            float optical = inside * layer * (0.15 + 1.35 * streams) * 0.45 * min(Amount, 1.6) * nearDrift;
            color = mix(color, medium, 1.0 - exp(-optical));
        }
    }

    // ---------------------------------------------------------------- 1. Мгла
    float reach = min(rayLength, MARCH_FAR);
    float transmit = 1.0;
    vec3 scatter = vec3(0.0);
    float lastOpen = 1.0;
    float previous = 0.0;
    for (int i = 0; i < STEPS; i++) {
        // Шаги гуще у камеры: там рукава крупнее на экране и видна каждая ступень.
        float edge = float(i + 1) / float(STEPS);
        float next = reach * edge * edge;
        float segment = next - previous;
        float s = previous + segment * jitter;
        previous = next;
        if (segment <= 1.0e-4) {
            continue;
        }

        vec3 offset = dir * s;
        vec2 probe = coverProbe(offset);
        lastOpen = probe.x;
        if (probe.x <= 0.01) {
            continue;
        }
        float h = CameraPosition.y + offset.y - probe.y;
        float density = veil(VeilOrigin + toFlow(offset));
        float sigma = sigmaBase * heightProfile(h) * (0.45 + 1.10 * density) * probe.x;
        float absorbed = 1.0 - exp(-sigma * segment);
        // Плотный рукав темнее разреженного: свет в нём гаснет, не дойдя до середины. Из-за
        // этого рукава и видно на фоне глухой белизны — серыми волнами, а не одной ровной стеной.
        scatter += transmit * absorbed * medium * (1.06 - 0.24 * density);
        transmit *= 1.0 - absorbed;
    }
    // Остаток пути — разом: рукава там уже неразличимы, и взвесь в среднем ровная.
    if (rayLength > reach) {
        float far = min(rayLength, SKY_DISTANCE) - reach;
        float midHeight = CameraPosition.y + dir.y * (reach + far * 0.5) - GroundBase;
        float absorbed = 1.0 - exp(-sigmaBase * heightProfile(midHeight) * far * lastOpen);
        scatter += transmit * absorbed * medium;
        transmit *= 1.0 - absorbed;
    }
    color = color * transmit + scatter;

    // Ореолы огней. Ночью метель подсвечена фонарями: снег вокруг лампы светится облаком, и
    // свет её расползается тем шире, чем гуще взвесь между нею и глазом. Восемь отсчётов кадра
    // по двум кольцам: всё, что ярче самой мглы, растекается в неё.
    // Только ночью и в сумерках: днём огни против светлой пелены не видны, а восемь выборок
    // кадра на каждый пиксель стоили бы впустую.
    float haze = 1.0 - transmit;
    float mediumLuma = dot(medium, vec3(0.2126, 0.7152, 0.0722));
    if (haze > 0.05 && mediumLuma < 0.40) {
        vec3 glow = vec3(0.0);
        for (int k = 0; k < 8; k++) {
            float angle = (float(k) + jitter) * 0.785398;
            float radius = (k % 2 == 0) ? 0.020 : 0.048;
            vec2 tap = texCoord + vec2(cos(angle) / Aspect, sin(angle)) * radius;
            vec3 lit = texture(InSampler, clamp(tap, vec2(0.0), vec2(1.0))).rgb;
            float luma = dot(lit, vec3(0.2126, 0.7152, 0.0722));
            glow += lit * (max(luma - mediumLuma - 0.12, 0.0) / max(luma, 1.0e-3));
        }
        color += glow * (haze * 0.40 * min(Amount, 1.5));
    }

    // ---------------------------------------------------------------- 3. Снежинки
    // Ветер в системе хлопьев: по оси x, вниз — падение. Черта размазки тянется назад по
    // скорости, туда, где хлопок был за время выдержки.
    vec3 velocity = vec3(FlowAxis.z, -FallSpeed, 0.0);
    vec3 trail = -velocity * Shutter;
    // Черта обязана поместиться в ячейку вместе с хлопком и болтанкой.
    trail.x = max(trail.x, -(CELL.x * 0.5));
    float flakeEnd = min(rayLength, FLAKE_FAR);
    float flakeAmount = clamp(Amount * FlakeDensity * 0.62, 0.0, 0.95);
    if (flakeEnd > FLAKE_NEAR && flakeAmount > 0.01) {
        // Затухание хлопка взвесью перед ним: плотность у камеры.
        float sigmaNear = sigmaBase * heightProfile(CameraPosition.y - GroundBase) * 1.0;
        float pixelSize = 2.0 * TanHalfFov / OutSize.y;

        vec3 origin = FlakeOrigin;
        vec3 rd = dirFlow;
        vec3 rdCell = rd / CELL;
        rdCell = sign(rdCell) * max(abs(rdCell), vec3(1.0e-6));
        vec3 startCell = (origin + rd * FLAKE_NEAR) / CELL;
        vec3 cell = floor(startCell);
        vec3 stepDir = sign(rdCell);
        vec3 delta = abs(1.0 / rdCell);
        vec3 boundary = cell + max(stepDir, 0.0);
        vec3 nextHit = FLAKE_NEAR + (boundary - startCell) / rdCell;
        vec3 periodCells = PERIOD / CELL;

        vec3 flakes = vec3(0.0);
        float cover = 0.0;
        // Поля ячейки в блоках: со стороны черты — её длина, с остальных — радиус и болтанка.
        vec3 wobbleAmp = vec3(0.0, 0.05, 0.06);
        float margin = FLAKE_RADIUS + FLAKE_RADIUS_SPAN;
        vec3 low = vec3(margin - trail.x, margin + wobbleAmp.y, margin + wobbleAmp.z);
        vec3 high = vec3(margin, margin + wobbleAmp.y + trail.y, margin + wobbleAmp.z);
        vec3 cellSpan = max(CELL - low - high, vec3(0.0));
        float rdDotTrail = dot(rd, trail);
        vec3 q = trail - rd * rdDotTrail;
        float qq = dot(q, q);
        float streak = sqrt(qq);
        float invQq = qq > 1.0e-8 ? 1.0 / qq : 0.0;

        for (int i = 0; i < FLAKE_CELLS; i++) {
            uvec3 seed = pcg3d(uvec3(mod(cell, periodCells)));
            vec3 r = vec3(seed) * (1.0 / 4294967295.0);
            if (r.x < flakeAmount) {
                uvec3 extra = pcg3d(seed ^ uvec3(0x9E3779B9u, 0x85EBCA6Bu, 0xC2B2AE35u));
                vec3 e = vec3(extra) * (1.0 / 4294967295.0);
                // r.x уже потрачен на жребий — положение вдоль ветра берётся из r.y и e.z.
                vec3 inCell = vec3(fract(r.y * 7.13 + e.z), r.z, e.x);
                vec3 lo = cell * CELL + low;
                vec3 center = lo + cellSpan * inCell;
                // Болтанка: хлопья в метели кувыркаются в вихрях, а не летят по линейке.
                float phase = e.y * 6.2831;
                center.y += sin(Time * (2.1 + 2.6 * e.z) + phase) * wobbleAmp.y;
                center.z += cos(Time * (1.7 + 2.2 * r.y) + phase * 1.3) * wobbleAmp.z;

                // Ближайшая точка между лучом и чертой хлопка.
                vec3 w = origin - center;
                float rdDotW = dot(rd, w);
                float u = qq > 1.0e-8 ? clamp((dot(w, q)) * invQq, 0.0, 1.0) : 0.0;
                float along = -rdDotW + rdDotTrail * u;
                if (along > FLAKE_NEAR && along < flakeEnd) {
                    vec3 p = w - rd * rdDotW;
                    vec3 gap = p - q * u;
                    float radius = FLAKE_RADIUS + FLAKE_RADIUS_SPAN * e.x * e.x;
                    float drawn = max(radius, pixelSize * along * 0.8);
                    float distSq = dot(gap, gap);
                    if (distSq < drawn * drawn) {
                        float dist = sqrt(distSq);
                        float energy = (radius * radius) / (drawn * drawn);
                        float spread = (2.0 * drawn) / (2.0 * drawn + streak);
                        float shape = 1.0 - smoothstep(drawn * 0.35, drawn, dist);
                        float fade = smoothstep(FLAKE_NEAR, FLAKE_NEAR + 0.6, along)
                                * (1.0 - smoothstep(FLAKE_FAR * 0.6, FLAKE_FAR, along));
                        float alpha = shape * min(1.0, energy * spread * 1.6) * fade * (0.55 + 0.45 * r.z);
                        if (alpha > 0.002) {
                            alpha *= coverProbe(dir * along).x;
                            float clearAir = exp(-sigmaNear * along);
                            vec3 flake = mix(medium, FlakeColor * (0.86 + 0.28 * e.y), clearAir);
                            flakes += (1.0 - cover) * alpha * flake;
                            cover += (1.0 - cover) * alpha;
                        }
                    }
                }
            }

            float exitAt = min(nextHit.x, min(nextHit.y, nextHit.z));
            if (exitAt > flakeEnd || cover > 0.97) {
                break;
            }
            vec3 pick = step(nextHit.xyz, min(nextHit.yzx, nextHit.zxy));
            // Ровно одна ось за шаг: при равенстве двух step отметил бы обе.
            if (pick.x > 0.5) {
                pick = vec3(1.0, 0.0, 0.0);
            } else if (pick.y > 0.5) {
                pick = vec3(0.0, 1.0, 0.0);
            } else {
                pick = vec3(0.0, 0.0, 1.0);
            }
            cell += pick * stepDir;
            nextHit += pick * delta;
        }
        color = flakes + (1.0 - cover) * color;
    }

    // Дизеринг: ровная белая мгла в восьми битах лежит ступенями.
    color += (jitter - 0.5) / 255.0;
    fragColor = vec4(clamp(color, 0.0, 1.0), source.a);
}
