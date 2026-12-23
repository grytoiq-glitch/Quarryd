// ambient_strand.glsl
// Окружающие нити (AmbientParticles) на видеокарте: общая часть шейдеров линий и ореолов.
//
// Узлы нити — чистая функция от её номера и времени, поэтому считать их на процессоре и возить
// вершины в буфере каждый кадр незачем: буфер вершин постоянный (номер нити, номер узла, роль
// вершины), а на кадр приходит только этот блок. Эталон — AmbientFx.emitStrand и FxBatch:
// выражения здесь те же и в том же порядке, чтобы расхождение было не больше округления.
//
// Раскладку заполняют AmbientGpu (первые семь полей) и AmbientFx.pack (нити) — менять только
// вместе с ними.
layout(std140) uniform AmbientData {
    // Матрица кадра (MatrixStack.Entry): ею процессорный путь переводит вершины до шейдера.
    mat4 AmbientView;
    // Столбцы её матрицы нормалей; w первого — «после перевода нормировать».
    vec4 AmbientNormal0;
    vec4 AmbientNormal1;
    vec4 AmbientNormal2;
    // xyz — «вправо» билборда, w — сила ореола: min(1.5, свечение).
    vec4 AmbientRight;
    // xyz — «вверх» билборда, w — доля альфы широкого слоя линии.
    vec4 AmbientUp;
    // xyz — центр расталкивания относительно камеры.
    vec4 AmbientFollow;
    // x — толщина узкой линии, y — широкой.
    vec4 AmbientLine;
    // По четыре вектора на нить, до 160 нитей:
    //   0: xyz — якорь относительно камеры, w — гашение нити с пульсом (0 — нить скрыта);
    //   1: xyz — углы трёх синусоид у головы нити, уже приведённые к обороту, w — амплитуда;
    //   2: xyz — на сколько угол убывает с каждым узлом;
    //   3: цвет нити, все четыре канала в 0..255.
    vec4 AmbientStrand[640];
};

// 1 - k / 14 для каждого узла — те же float, что считает AmbientFx. Таблицей, а не делением:
// деление видеокарта вправе заменить умножением на обратное и уйти на младший бит.
const float AMBIENT_TAPER[14] = float[14](
    1.0, 0.9285714030, 0.8571428657, 0.7857142687, 0.7142857313, 0.6428571343, 0.5714285374,
    0.5, 0.4285714030, 0.3571428657, 0.2857142687, 0.2142857313, 0.1428571343, 0.07142859697
);

// Прозрачность узла: гашение нити на квадрат сужения к хвосту.
float ambient_alpha(int strand, int node) {
    float taper = AMBIENT_TAPER[node];
    return AmbientStrand[strand * 4].w * taper * taper;
}

// Узел нити относительно камеры. Углы пришли приведёнными к обороту, поэтому float здесь
// хватает с запасом: на процессоре тот же угол набегает до тысяч радиан.
vec3 ambient_node(int strand, int node) {
    int at = strand * 4;
    vec4 anchor = AmbientStrand[at];
    vec4 swing = AmbientStrand[at + 1];
    vec3 angle = swing.xyz - float(node) * AmbientStrand[at + 2].xyz;
    vec3 point = anchor.xyz + vec3(
        swing.w * sin(angle.x),
        swing.w * 0.5 * sin(angle.y),
        swing.w * cos(angle.z));

    // Расталкивание от игрока: чем ближе, тем сильнее, квадратично к краю зоны.
    vec3 away = point - AmbientFollow.xyz;
    float reach = length(away);
    if (reach < 3.4 && reach > 1.0e-3) {
        float falloff = (3.4 - reach) / 3.4;
        point += away * (falloff * falloff * 1.9 / reach);
    }
    return point;
}

// Байт цвета, как его считает ColorUtil.multAlpha: Math.round и границы 0..255. Вызывать
// только при value >= 0.5 — ниже процессорный путь даёт ноль и такую геометрию не рисует.
float ambient_byte(float value) {
    return min(floor(value + 0.5), 255.0);
}
