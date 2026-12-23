#version 330

layout(std140) uniform ZenithData {
    mat4 InverseView;
    vec4 Origin4;
    vec4 SunDir4;
    vec4 SunColor4;
    vec4 SkyColor4;
    float GrainScale;
    float WrapPeriod;
    float GrainStrength;
    float CrustAmount;
    float SparkleAmount;
    float Wetness;
    float Sheen;
};
// vec3 в std140 трактуется драйверами по-разному: тут он хранится как vec4,
// а имя остаётся прежним, чтобы не трогать тела шейдеров.
#define Origin Origin4.xyz
#define SunDir SunDir4.xyz
#define SunColor SunColor4.xyz
#define SkyColor SkyColor4.xyz


in vec3 WorldPos;
in vec3 ViewPos;
in vec4 FragColor;

out vec4 fragColor;

float hash13(vec3 p) {
    p = fract(p * 0.1031);
    p += dot(p, p.yzx + 33.33);
    return fract((p.x + p.y) * p.z);
}

float valueNoise(vec3 p, float period) {
    vec3 i = floor(p);
    vec3 f = fract(p);
    f = f * f * (3.0 - 2.0 * f);

    vec3 a = mod(i, period);
    vec3 b = mod(i + 1.0, period);

    float n000 = hash13(vec3(a.x, a.y, a.z));
    float n100 = hash13(vec3(b.x, a.y, a.z));
    float n010 = hash13(vec3(a.x, b.y, a.z));
    float n110 = hash13(vec3(b.x, b.y, a.z));
    float n001 = hash13(vec3(a.x, a.y, b.z));
    float n101 = hash13(vec3(b.x, a.y, b.z));
    float n011 = hash13(vec3(a.x, b.y, b.z));
    float n111 = hash13(vec3(b.x, b.y, b.z));

    float x00 = mix(n000, n100, f.x);
    float x10 = mix(n010, n110, f.x);
    float x01 = mix(n001, n101, f.x);
    float x11 = mix(n011, n111, f.x);
    return mix(mix(x00, x10, f.y), mix(x01, x11, f.y), f.z);
}

float fbm(vec3 p, float period) {
    float h = valueNoise(p, period) * 0.55;
    h += valueNoise(p * 2.0 + 17.0, period * 2.0) * 0.28;
    h += valueNoise(p * 4.0 + 37.0, period * 4.0) * 0.17;
    return h;
}

// Тот же valueNoise, но для точки vec3(p, c) с целым c — так его зовёт slopeNormal: третья
// координата там всегда целая константа (3, 11, 23 и их октавы). У целого c дробная часть ноль,
// вес верхнего слоя решётки после сглаживания тоже ноль, и mix(низ, верх, 0) возвращает низ как
// есть. Значит четыре хеша верхнего слоя считались и выбрасывались — здесь их просто нет, а
// нижние четыре берутся из тех же точек, что и раньше.
float valueNoisePlane(vec2 p, float c, float period) {
    vec2 i = floor(p);
    vec2 f = fract(p);
    f = f * f * (3.0 - 2.0 * f);

    vec2 a = mod(i, period);
    vec2 b = mod(i + 1.0, period);
    float az = mod(floor(c), period);

    float n000 = hash13(vec3(a.x, a.y, az));
    float n100 = hash13(vec3(b.x, a.y, az));
    float n010 = hash13(vec3(a.x, b.y, az));
    float n110 = hash13(vec3(b.x, b.y, az));

    float x00 = mix(n000, n100, f.x);
    float x10 = mix(n010, n110, f.x);
    return mix(x00, x10, f.y);
}

// fbm(vec3(p, c), period) для целого c: октавы сдвигают и третью координату тем же
// p * 2 + 17 и p * 4 + 37, она так и остаётся целой.
float fbmPlane(vec2 p, float c, float period) {
    float h = valueNoisePlane(p, c, period) * 0.55;
    h += valueNoisePlane(p * 2.0 + 17.0, c * 2.0 + 17.0, period * 2.0) * 0.28;
    h += valueNoisePlane(p * 4.0 + 37.0, c * 4.0 + 37.0, period * 4.0) * 0.17;
    return h;
}

const float SLOPE_CUTOFF = 0.004;

vec3 slopeNormal(vec3 pos, vec3 base, float scale, float period, float strength) {
    if (strength < 0.002) {
        return base;
    }

    vec3 blend = abs(base);
    blend *= blend;
    blend *= blend;
    blend /= max(blend.x + blend.y + blend.z, 1e-4);

    vec3 p = pos * scale;
    float d = 1.0;
    vec3 detail = vec3(0.0);

    if (blend.x > SLOPE_CUTOFF) {
        float h = fbmPlane(vec2(p.y, p.z), 3.0, period);
        float hu = fbmPlane(vec2(p.y + d, p.z), 3.0, period);
        float hv = fbmPlane(vec2(p.y, p.z + d), 3.0, period);
        detail += vec3(0.0, h - hu, h - hv) * blend.x;
    }

    if (blend.y > SLOPE_CUTOFF) {
        float h = fbmPlane(vec2(p.x, p.z), 11.0, period);
        float hu = fbmPlane(vec2(p.x + d, p.z), 11.0, period);
        float hv = fbmPlane(vec2(p.x, p.z + d), 11.0, period);
        detail += vec3(h - hu, 0.0, h - hv) * blend.y;
    }

    if (blend.z > SLOPE_CUTOFF) {
        float h = fbmPlane(vec2(p.x, p.y), 23.0, period);
        float hu = fbmPlane(vec2(p.x + d, p.y), 23.0, period);
        float hv = fbmPlane(vec2(p.x, p.y + d), 23.0, period);
        detail += vec3(h - hu, h - hv, 0.0) * blend.z;
    }

    return normalize(base + detail * strength);
}

float ggxDistribution(float ndh, float rough) {
    float a = rough * rough;
    float a2 = a * a;
    float d = ndh * ndh * (a2 - 1.0) + 1.0;
    return a2 / max(3.14159265 * d * d, 1.0e-6);
}

float smithVisibility(float ndv, float ndl, float rough) {
    float k = rough * rough * 0.5;
    float gv = ndv / (ndv * (1.0 - k) + k);
    float gl = ndl / (ndl * (1.0 - k) + k);
    return gv * gl;
}

float schlick(float u, float f0) {
    float t = 1.0 - u;
    float t2 = t * t;
    return f0 + (1.0 - f0) * (t2 * t2 * t);
}

void main() {
    vec3 view = normalize(-ViewPos);

    // Нормаль разворачивается к наблюдателю, а не по знаку Y. На срезе слоя грань
    // вертикальная, там Y обращается в ноль, и знак решался бы численным мусором в
    // производных — своим у каждого пикселя. Взгляд от грани всегда отвёрнут заметно,
    // поэтому по нему знак устойчив и на верхе, и на срезе.
    vec3 geometric = normalize(cross(dFdx(WorldPos), dFdy(WorldPos)));
    if (dot(geometric, view) < 0.0) {
        geometric = -geometric;
    }

    float footprint = max(length(fwidth(WorldPos)), 1.0e-5);

    float coarseCell = 16.0 / GrainScale;
    float coarseFade = 1.0 - smoothstep(coarseCell * 0.5, coarseCell * 2.0, footprint);
    float fineCell = 1.0 / GrainScale;
    float fineFade = 1.0 - smoothstep(fineCell * 0.5, fineCell * 2.0, footprint);
    // Сетка искр — мировая и неподвижная. Всякая её подгонка под экран означает, что при
    // шаге или повороте ячейки меняют размер, а вместе с ними переезжают и сами искры: поле
    // начинает жить своей жизнью, чего у примёрзшего к земле наста быть не может.
    //
    // Дальность решается не сеткой, а плотностью: вдали горит меньшая доля кристаллов, но
    // те, что горят, сидят там же, где сидели вблизи. Ячейка, ставшая мельче пикселя, иначе
    // дала бы кашу из десятка искр на один пиксель и мерцание на каждом шаге.
    float sparkleScale = GrainScale * 1.5;
    float sparkleCell = 1.0 / sparkleScale;
    // Сколько ячеек кристаллов приходится на пиксель по стороне.
    float sparklePerPixel = sparkleCell / footprint;
    float sparkleFade = 1.0;

    vec3 normal = slopeNormal(WorldPos, geometric, GrainScale / 16.0,
            WrapPeriod / 16.0, GrainStrength * 0.55 * coarseFade);
    normal = slopeNormal(WorldPos, normal, GrainScale, WrapPeriod,
            GrainStrength * 0.30 * fineFade);

    vec3 sun = normalize(SunDir);

    float wrap = 0.38;
    float lambert = max(0.0, (dot(normal, sun) + wrap) / (1.0 + wrap));
    // Снег просвечивает и переотражает внутри себя, поэтому боковая стенка сугроба почти
    // так же светла, как верх: разница в небе у них не втрое, а на четверть.
    float sky = 0.90 + 0.10 * max(0.0, normal.y);

    vec3 cool = mix(vec3(0.90, 0.94, 1.00), vec3(1.0), clamp(lambert, 0.0, 1.0));
    vec3 light = (SkyColor * sky + SunColor * lambert * 0.52) * cool;

    float crustAmount = CrustAmount * fineFade;
    float density = 1.0;
    if (crustAmount > 0.002) {
        float crust = fbm(WorldPos * GrainScale * 0.5, WrapPeriod * 0.5);
        density = mix(1.0, 0.88 + 0.20 * crust, crustAmount);
    }

    vec3 halfway = normalize(sun + view);
    float wet = clamp(Wetness, 0.0, 1.0);

    vec3 albedo = FragColor.rgb * mix(1.0, 0.90, wet);
    vec3 color = albedo * light * density;

    float ndl = max(dot(normal, sun), 0.0);
    float ndv = max(dot(normal, view), 1.0e-3);
    float ndh = max(dot(normal, halfway), 0.0);
    float vdh = max(dot(view, halfway), 0.0);

    float rough = clamp(mix(0.78, 0.42, wet) + (1.0 - fineFade) * 0.30, 0.10, 1.0);
    float f0 = mix(0.020, 0.035, wet);

    float specular = ggxDistribution(ndh, rough) * smithVisibility(ndv, ndl, rough)
            * schlick(vdh, f0) / max(4.0 * ndv * ndl, 1.0e-4);
    // Дорожка от светила. Снег отражает не только рассеянно: наст прихвачен коркой, и по нему
    // идёт та же светящаяся полоса, что по воде, — только шире и мягче.
    color += SunColor * specular * ndl * max(0.0, sun.y) * (0.95 + 1.20 * wet) * Sheen;

    float retroBase = max(dot(view, sun), 0.0);
    float retro = retroBase * retroBase;
    float daylight = smoothstep(-0.18, 0.22, sun.y);
    color += albedo * SunColor * retro * daylight * 0.22;
    color += albedo * SkyColor * retro * (1.0 - daylight) * 0.14;

    float g = 1.0 - ndv;
    float grazing = g * g * g;
    color += SkyColor * grazing * (0.26 + 0.24 * wet) * (0.55 + 0.45 * max(0.0, normal.y)) * Sheen;

    // Луна. Светило в шейдере одно, и ночью оно под горизонтом — а лунная дорожка на насте
    // есть, и ночью только она и читается. Луна стоит напротив солнца, и этого хватает:
    // блик широкий, направление в нём на глаз не проверить.
    vec3 moon = -sun;
    float moonUp = max(0.0, moon.y);
    if (moonUp > 0.0 && daylight < 0.999) {
        vec3 moonHalf = normalize(moon + view);
        float mdl = max(dot(normal, moon), 0.0);
        float mdh = max(dot(normal, moonHalf), 0.0);
        float mdv = max(dot(view, moonHalf), 0.0);
        // Ночной наст прихвачен настом и оттого глаже дневного: блик у луны собраннее.
        float moonRough = clamp(rough * 0.55, 0.10, 1.0);
        float moonSpec = ggxDistribution(mdh, moonRough) * smithVisibility(ndv, mdl, moonRough)
                * schlick(mdv, f0) / max(4.0 * ndv * mdl, 1.0e-4);
        vec3 moonLight = mix(vec3(0.66, 0.74, 0.96), SkyColor * 1.6, 0.45);
        color += moonLight * moonSpec * mdl * moonUp * (1.0 - daylight) * (1.70 + 1.30 * wet) * Sheen;
        // И мягкая подсветка всего поля: луна не только бликует, она ещё и освещает.
        color += albedo * moonLight * mdl * moonUp * (1.0 - daylight) * 0.10;
    }

    // Зеркало неба. Снег — не мел: наст отражает купол целиком, и по этому отражению он
    // читается ледяным даже там, куда ни солнце, ни луна не достают.
    vec3 mirror = reflect(-view, normal);
    vec3 skyHit = SkyColor * (0.80 + 0.60 * max(0.0, mirror.y));
    float fresnel = schlick(ndv, f0) * mix(0.34, 0.78, wet) * mix(0.35, 1.0, fineFade);
    color = mix(color, skyHit, clamp(fresnel * Sheen, 0.0, 0.55));

    // Кристаллы.
    //
    // Всё здесь считается от мира и от светила — и ни в одном месте от взгляда. Кристалл
    // вмёрз в наст: он не может ни переехать, когда игрок сделал шаг, ни погаснуть оттого,
    // что на него посмотрели с другой стороны. Раньше вспышка шла по половинному вектору со
    // взглядом, и поле искр катилось за камерой, как блик по мокрому асфальту, — на снегу
    // это читается сразу и неправильно.
    //
    // Своя случайная грань у каждого остаётся, и она здесь главная: с общей нормалью все
    // кристаллы вспыхнули бы разом одним пятном. Со своей — горит случайная россыпь, и
    // россыпь эта стоит на месте.
    float sparkleWanted = 0.022 * sparklePerPixel * sparklePerPixel;
    float sparkleAmount = min(SparkleAmount, sparkleWanted);
    if (sparkleAmount > 0.0004) {
        vec3 spCoord = WorldPos * sparkleScale;
        vec3 cellIndex = mod(floor(spCoord), WrapPeriod * 1.5);
        float glint = hash13(cellIndex);
        float pick = smoothstep(1.0 - sparkleAmount, 1.0 - sparkleAmount * 0.4, glint);
        float skyPick = smoothstep(1.0 - sparkleAmount * 1.6, 1.0 - sparkleAmount * 0.5, hash13(cellIndex + 53.0));
        if (pick > 0.0 || skyPick > 0.0) {
            vec3 inside = (fract(spCoord) - 0.5) * sparkleCell;
            float sparkleRadius = max(sparkleCell * 0.30, footprint * 1.2);
            float shape = 1.0 - smoothstep(sparkleRadius * 0.45, sparkleRadius, length(inside));
            if (shape > 0.0) {
                if (pick > 0.0) {
                    vec3 tilt = vec3(hash13(cellIndex + 13.0), hash13(cellIndex + 57.0), hash13(cellIndex + 91.0));
                    vec3 facetNormal = normalize(geometric + (tilt - 0.5) * 1.6);
                    float align = max(dot(facetNormal, sun), 0.0);
                    if (align > 0.65) {
                        float a2 = align * align;
                        float a4 = a2 * a2;
                        float a8 = a4 * a4;
                        float sparkle = pick * shape * (a8 * a8 * a8) * sparkleFade * 2.3 * Sheen;
                        vec3 sparkLight = mix(SkyColor * 1.5, SunColor, daylight);
                        color += sparkLight * sparkle;
                    }
                }
                if (skyPick > 0.0) {
                    vec3 skyTilt = vec3(hash13(cellIndex + 211.0), hash13(cellIndex + 307.0), hash13(cellIndex + 419.0));
                    vec3 skyFacet = normalize(geometric + (skyTilt - 0.5) * 1.9);
                    float sy = max(skyFacet.y, 0.0);
                    float sy2 = sy * sy;
                    float skyCatch = sy2 * sy2;
                    float skySpark = skyPick * shape * skyCatch * sparkleFade * 0.9 * Sheen;
                    color += SkyColor * skySpark;
                }
            }
        }
    }

    // Свет огней. Он приходит в альфе вершины (SnowFx.withLamp): 1 — темно, 0.5 — полный свет.
    // Снег рассеивает его так же, как небо, и вокруг факела ночью наст светится тёплым кругом.
    // Как у ванили, где свет — больший из двух, огонь виден только там, где он ярче неба.
    float lamp = clamp((1.0 - FragColor.a) * (255.0 / 127.0), 0.0, 1.0);
    if (lamp > 0.002) {
        float ambient = dot(light, vec3(0.2126, 0.7152, 0.0722));
        float fire = max(lamp * 1.05 - ambient * 0.85, 0.0);
        color += albedo * vec3(1.00, 0.72, 0.44) * fire;
    }
    // Слой непрозрачен: альфа вершины — не прозрачность, а свет огней.
    fragColor = vec4(clamp(color, 0.0, 1.0), 1.0);
}
