"""Define figuras de palitos (vista lateral, mirando a la derecha) para cada ejercicio.
Genera vistas previas PNG y el archivo Kotlin con los puntos de cada cuadro.
Convención de ángulos: 0 = hacia abajo, 90 = hacia adelante (+x), 180 = arriba, -90 = atrás.
"""
import math, sys
from PIL import Image, ImageDraw

G = 94  # suelo
TORSO, BRAZO, ANTEBRAZO, MUSLO, PIERNA, PIE, CABEZA = 25, 17, 16, 19, 19, 6, 5


def punto(p, ang, L):
    r = math.radians(ang)
    return (p[0] + L * math.sin(r), p[1] + L * math.cos(r))


def ik(a, t, l1, l2, lado):
    """Articulación media entre a y t (lado=+1 / -1 elige hacia dónde dobla)."""
    dx, dy = t[0] - a[0], t[1] - a[1]
    d = math.hypot(dx, dy)
    d = max(min(d, l1 + l2 - 0.01), abs(l1 - l2) + 0.01)
    base = math.atan2(dy, dx)
    c = (l1 * l1 + d * d - l2 * l2) / (2 * l1 * d)
    off = math.acos(max(-1, min(1, c)))
    ang = base - lado * off
    return (a[0] + l1 * math.cos(ang), a[1] + l1 * math.sin(ang))


def lado_para(a, t, hacia):
    """Elige el lado de doblez para que la articulación quede hacia el punto 'hacia'."""
    m1 = ik(a, t, 10, 10, 1)
    m2 = ik(a, t, 10, 10, -1)
    d1 = math.dist(m1, hacia)
    d2 = math.dist(m2, hacia)
    return 1 if d1 < d2 else -1


def cuadro(cadera, torso=180, cuello=None, curva=0, cabeza=None,
           manos=((0, 0), (0, 0)), codos=("atras", "atras"),
           tobillos=((0, 0), (0, 0)), rodillas=("adelante", "adelante"),
           pies=(90, 90)):
    if cuello is not None:
        ang = math.degrees(math.atan2(cuello[0] - cadera[0], cuello[1] - cadera[1]))
        torso = ang
    n = punto(cadera, torso, TORSO)
    if cabeza is None:
        cab = punto(n, torso, CABEZA + 3)
    else:
        cab = punto(n, cabeza, CABEZA + 3)

    def hacia(dir_, base):
        if isinstance(dir_, tuple):
            return dir_
        return {
            "adelante": (base[0] + 50, base[1]), "atras": (base[0] - 50, base[1]),
            "arriba": (base[0], base[1] - 50), "abajo": (base[0], base[1] + 50),
        }[dir_]

    codo_pts, mano_pts = [], []
    for i in range(2):
        m = manos[i]
        if isinstance(codos[i], tuple) and len(codos[i]) == 3:
            c = codos[i][:2]
        else:
            lado = lado_para(n, m, hacia(codos[i], n))
            c = ik(n, m, BRAZO, ANTEBRAZO, lado)
        codo_pts.append(c)
        mano_pts.append(m)
    rod_pts, tob_pts, punta_pts = [], [], []
    for i in range(2):
        t = tobillos[i]
        if isinstance(rodillas[i], tuple) and len(rodillas[i]) == 3:  # rodilla explícita
            r = rodillas[i][:2]
        else:
            lado = lado_para(cadera, t, hacia(rodillas[i], cadera))
            r = ik(cadera, t, MUSLO, PIERNA, lado)
        rod_pts.append(r)
        tob_pts.append(t)
        punta_pts.append(punto(t, pies[i], PIE))
    pts = [cab, n, cadera, codo_pts[0], mano_pts[0], codo_pts[1], mano_pts[1],
           rod_pts[0], tob_pts[0], punta_pts[0], rod_pts[1], tob_pts[1], punta_pts[1]]
    return {"p": pts, "curva": curva}


def de_pie(x, **kw):
    """Cuadro de pie con valores por defecto."""
    cad = kw.pop("cadera", (x, G - 2 - 36.5))
    n = punto(cad, kw.get("torso", 180), TORSO)
    kw.setdefault("manos", ((n[0] + 1, n[1] + 34), (n[0] - 1, n[1] + 34)))
    kw.setdefault("tobillos", ((x + 1, G - 2), (x - 1, G - 2)))
    return cuadro(cad, **kw)


F = {}  # nombre -> dict(a, b, banca, pared, mancuernas)


def fig(nombre, a, b, banca=None, pared=None, mancuernas=0):
    F[nombre] = dict(a=a, b=b, banca=banca, pared=pared, mancuernas=mancuernas)


# ---------------- Fuerza A ----------------
fig("Sentadilla a la banca con mancuerna",
    de_pie(70, manos=((76, 33), (76, 33)), codos=("abajo", "abajo")),
    cuadro((58, 72), torso=148, manos=((80, 53), (80, 53)), codos=("abajo", "abajo"),
           tobillos=((71, 92), (69, 92))),
    banca=(30, 58, 74), mancuernas=1)

fig("Press de pecho con mancuernas",
    cuadro((50, 67), torso=90, manos=((80, 58), (78, 58)), codos=("abajo", "abajo"),
           tobillos=((33, 92), (31, 92)), rodillas=("arriba", "arriba")),
    cuadro((50, 67), torso=90, manos=((80, 34), (78, 34)), codos=("abajo", "abajo"),
           tobillos=((33, 92), (31, 92)), rodillas=("arriba", "arriba")),
    banca=(40, 102, 72), mancuernas=3)

fig("Remo con mancuerna a una mano",
    cuadro((55, 55), torso=95, manos=((86, 86), (84, 72)), codos=("atras", "atras"),
           tobillos=((64, 92), (37, 72)), rodillas=("adelante", "abajo"), pies=(90, -90)),
    cuadro((55, 55), torso=95, manos=((72, 59), (84, 72)), codos=("arriba", "atras"),
           tobillos=((64, 92), (37, 72)), rodillas=("adelante", "abajo"), pies=(90, -90)),
    banca=(34, 96, 72), mancuernas=1)

fig("Peso muerto rumano con mancuernas",
    de_pie(66, manos=((68, 65), (66, 65))),
    cuadro((57, 58), torso=112, manos=((84, 81), (82, 81)),
           tobillos=((67, 92), (65, 92))),
    mancuernas=3)

fig("Paseo del granjero",
    cuadro((68, 56.5), torso=180, manos=((70, 66), (66, 66)), tobillos=((78, 92), (58, 92))),
    cuadro((68, 56.5), torso=180, manos=((70, 66), (66, 66)), tobillos=((58, 92), (78, 92))),
    mancuernas=3)

# ---------------- Fuerza B ----------------
fig("Zancada estática",
    cuadro((66, 56), manos=((67, 66), (65, 66)), tobillos=((84, 92), (46, 88)), pies=(90, 60)),
    cuadro((64, 70), manos=((65, 75), (63, 75)), tobillos=((84, 92), (42, 88)),
           rodillas=("adelante", "abajo"), pies=(90, 60)),
    mancuernas=3)

fig("Press de hombros sentado",
    cuadro((60, 70), manos=((66, 36), (64, 36)), codos=("abajo", "abajo"),
           tobillos=((86, 92), (84, 92)), rodillas=("arriba", "arriba")),
    cuadro((60, 70), manos=((63, 13), (61, 13)), codos=("adelante", "adelante"),
           tobillos=((86, 92), (84, 92)), rodillas=("arriba", "arriba")),
    banca=(36, 82, 74), mancuernas=3)

fig("Remo boca abajo en la banca",
    cuadro((54, 62), torso=90, cabeza=100, manos=((84, 92), (82, 92)),
           tobillos=((28, 91), (26, 91)), rodillas=("abajo", "abajo"), pies=(0, 0)),
    cuadro((54, 62), torso=90, cabeza=100, manos=((76, 69), (74, 69)), codos=("arriba", "arriba"),
           tobillos=((28, 91), (26, 91)), rodillas=("abajo", "abajo"), pies=(0, 0)),
    banca=(34, 100, 67), mancuernas=3)

fig("Puente de cadera con espalda en la banca",
    cuadro((64, 86), cuello=(42, 71), manos=((64, 82), (64, 82)), codos=("arriba", "arriba"),
           tobillos=((86, 92), (84, 92)), rodillas=("arriba", "arriba")),
    cuadro((68, 72), cuello=(40, 72), manos=((68, 68), (68, 68)), codos=("arriba", "arriba"),
           tobillos=((86, 92), (84, 92)), rodillas=("arriba", "arriba")),
    banca=(10, 44, 74), mancuernas=1)

fig("Paseo de maleta",
    cuadro((68, 56.5), manos=((70, 66), (66, 66)), tobillos=((78, 92), (58, 92))),
    cuadro((68, 56.5), manos=((70, 66), (66, 66)), tobillos=((58, 92), (78, 92))),
    mancuernas=1)

# ---------------- Núcleo ----------------
cuatro = dict(torso=105, manos=((83, 92), (81, 92)), codos=("atras", "atras"),
              tobillos=((32, 92), (30, 92)), rodillas=("abajo", "abajo"), pies=(-90, -90))
fig("Bird dog",
    cuadro((52, 66), **cuatro),
    cuadro((52, 66), torso=105, manos=((116, 56), (81, 92)), codos=("arriba", "atras"),
           tobillos=((32, 92), (15, 64)), rodillas=("abajo", "arriba"), pies=(-90, -90)))

fig("Plancha lateral",
    cuadro((44, 90), cuello=(78, 80), manos=((90, 92), (46, 88)), codos=((79, 92, 1), "arriba"),
           tobillos=((8, 91), (6, 91)), rodillas=("arriba", "arriba"), pies=(180, 180)),
    cuadro((45, 85), cuello=(78, 79), manos=((90, 92), (46, 82)), codos=((79, 92, 1), "arriba"),
           tobillos=((8, 91), (6, 91)), rodillas=("arriba", "arriba"), pies=(180, 180)))

fig("Curl up",
    cuadro((50, 90), torso=90, manos=((56, 92), (54, 92)), codos=("arriba", "arriba"),
           tobillos=((13, 90), (32, 92)), rodillas=("arriba", "arriba"), pies=(180, -90)),
    cuadro((50, 90), cuello=(79, 83), manos=((56, 92), (54, 92)), codos=("arriba", "arriba"),
           tobillos=((13, 90), (32, 92)), rodillas=("arriba", "arriba"), pies=(180, -90)))

fig("Dead bug",
    cuadro((60, 90), torso=90, manos=((90, 56), (88, 56)), codos=("adelante", "adelante"),
           tobillos=((42, 72), (40, 72)), rodillas=("arriba", "arriba"), pies=(180, 180)),
    cuadro((60, 90), torso=90, manos=((118, 86), (88, 56)), codos=("arriba", "adelante"),
           tobillos=((42, 72), (24, 86)), rodillas=("arriba", "arriba"), pies=(180, -90)))

# ---------------- Movilidad ----------------
fig("Círculos de cadera",
    de_pie(68, cadera=(73, 56), torso=172, manos=((73, 55), (71, 55)), codos=("atras", "atras"),
           tobillos=((69, 92), (67, 92))),
    de_pie(68, cadera=(63, 57), torso=188, manos=((63, 56), (61, 56)), codos=("atras", "atras"),
           tobillos=((69, 92), (67, 92))))

fig("Balanceo de pierna",
    de_pie(68, manos=((96, 40), (66, 83)), codos=("abajo", "atras"), tobillos=((92, 75), (67, 92))),
    de_pie(68, manos=((96, 40), (66, 83)), codos=("abajo", "atras"), tobillos=((46, 80), (67, 92))),
    pared=98)

fig("Rodilla a la pared",
    cuadro((74, 62), manos=((98, 42), (98, 44)), codos=("abajo", "abajo"),
           tobillos=((88, 92), (54, 92)), pies=(90, 60)),
    cuadro((79, 65), manos=((98, 42), (98, 44)), codos=("abajo", "abajo"),
           tobillos=((88, 92), (56, 92)), rodillas=((98, 76, 1), "abajo"), pies=(90, 60)),
    pared=100)

fig("Gato y camello",
    cuadro((52, 66), curva=-7, cabeza=60, **{k: v for k, v in cuatro.items()}),
    cuadro((52, 66), curva=6, cabeza=150, **{k: v for k, v in cuatro.items()}))

fig("Rotación de espalda alta",
    cuadro((52, 66), torso=105, manos=((86, 54), (81, 92)), codos=("abajo", "atras"),
           tobillos=((32, 92), (30, 92)), rodillas=("abajo", "abajo"), pies=(-90, -90)),
    cuadro((52, 66), torso=105, manos=((84, 50), (81, 92)), codos=("arriba", "atras"),
           tobillos=((32, 92), (30, 92)), rodillas=("abajo", "abajo"), pies=(-90, -90)))

fig("Sentadilla sin peso",
    de_pie(70, manos=((92, 30), (90, 30)), codos=("abajo", "abajo")),
    cuadro((58, 72), torso=148, manos=((96, 48), (94, 48)), codos=("abajo", "abajo"),
           tobillos=((71, 92), (69, 92))))

# ---------------- Estiramientos ----------------
fig("Estiramiento de cuádriceps",
    de_pie(66, manos=((58, 66), (96, 34)), codos=("atras", "abajo"),
           tobillos=((58, 64), (65, 92)), rodillas=((67, 75, 1), "adelante"), pies=(180, 90)),
    de_pie(66, manos=((57, 63), (96, 34)), codos=("atras", "abajo"),
           tobillos=((57, 61), (65, 92)), rodillas=((66, 76, 1), "adelante"), pies=(180, 90)),
    pared=98)

fig("Estiramiento de isquiotibiales",
    cuadro((56, 55), torso=176, manos=((66, 66), (64, 66)),
           tobillos=((92, 70), (57, 92)), pies=(180, 90)),
    cuadro((56, 56), torso=135, manos=((80, 68), (78, 68)),
           tobillos=((92, 70), (57, 92)), pies=(180, 90)),
    banca=(84, 112, 72))

fig("Flexor de cadera",
    cuadro((64, 72), manos=((84, 72), (82, 72)), codos=("abajo", "abajo"),
           tobillos=((86, 92), (34, 92)), rodillas=((86, 74, 1), (52, 92, 1)), pies=(90, -90)),
    cuadro((70, 74), manos=((86, 72), (84, 72)), codos=("abajo", "abajo"),
           tobillos=((86, 92), (34, 92)), rodillas=((88, 74, 1), (52, 92, 1)), pies=(90, -90)))

fig("Glúteo en figura cuatro",
    cuadro((72, 90), torso=-90, manos=((80, 76), (80, 76)), codos=("abajo", "abajo"),
           tobillos=((80, 72), (96, 74)), rodillas=((92, 70, 1), (82, 74, 1)), pies=(180, 180)),
    cuadro((72, 90), torso=-90, manos=((78, 74), (78, 74)), codos=("abajo", "abajo"),
           tobillos=((78, 69), (92, 70)), rodillas=((90, 66, 1), (79, 70, 1)), pies=(180, 180)))

fig("Pecho en el marco",
    cuadro((66, 56.5), manos=((56, 18), (66, 83)), codos=((52, 32), "atras"),
           tobillos=((72, 92), (60, 92))),
    cuadro((71, 57), torso=176, manos=((56, 18), (70, 83)), codos=((52, 32), "atras"),
           tobillos=((78, 92), (60, 92))),
    pared=54)

fig("Postura del niño",
    cuadro((56, 82), cuello=(84, 86), cabeza=120, manos=((110, 92), (108, 92)), codos=("arriba", "arriba"),
           tobillos=((52, 92), (50, 92)), rodillas=((72, 92, 1), (70, 92, 1)), pies=(-90, -90)),
    cuadro((54, 84), cuello=(83, 88), cabeza=110, manos=((112, 92), (110, 92)), codos=("arriba", "arriba"),
           tobillos=((52, 92), (50, 92)), rodillas=((72, 92, 1), (70, 92, 1)), pies=(-90, -90)))


# ---------------- Render de vista previa ----------------
def dibujar(d, f, banca, pared, mancuernas, ox, oy, s):
    P = [(ox + x * s, oy + y * s) for x, y in f["p"]]
    W = lambda a, b, c, w: d.line([P[a], P[b]], fill=c, width=w)
    d.line([(ox, oy + G * s), (ox + 130 * s, oy + G * s)], fill=(80, 90, 100), width=2)
    if banca:
        x1, x2, top = banca
        d.rectangle([ox + x1 * s, oy + top * s, ox + x2 * s, oy + (top + 4) * s], fill=(90, 100, 110))
        for x in (x1 + 3, x2 - 3):
            d.line([(ox + x * s, oy + (top + 4) * s), (ox + x * s, oy + G * s)], fill=(90, 100, 110), width=3)
    if pared:
        d.line([(ox + pared * s, oy + 5 * s), (ox + pared * s, oy + G * s)], fill=(90, 100, 110), width=3)
    far, near = (130, 140, 150), (240, 240, 240)
    for c, (a, b, cc) in ((far, (1, 5, 6)), (far, (2, 10, 11))):
        pass
    # lejanos
    W(1, 5, far, 4); W(5, 6, far, 4); W(2, 10, far, 4); W(10, 11, far, 4); W(11, 12, far, 4)
    # torso (con curva)
    n, h = P[1], P[2]
    mx, my = (n[0] + h[0]) / 2, (n[1] + h[1]) / 2
    dx, dy = n[0] - h[0], n[1] - h[1]
    L = math.hypot(dx, dy) or 1
    nx, ny = dy / L, -dx / L  # perpendicular (positivo = "arriba" con torso hacia adelante)
    k = f["curva"] * s
    cx, cy = mx + nx * k, my + ny * k
    pts = []
    for i in range(11):
        t = i / 10
        pts.append(((1 - t) ** 2 * h[0] + 2 * (1 - t) * t * cx + t * t * n[0],
                    (1 - t) ** 2 * h[1] + 2 * (1 - t) * t * cy + t * t * n[1]))
    d.line(pts, fill=near, width=5)
    W(2, 7, near, 5); W(7, 8, near, 5); W(8, 9, near, 5)
    W(1, 3, near, 5); W(3, 4, near, 5)
    r = CABEZA * s
    d.ellipse([P[0][0] - r, P[0][1] - r, P[0][0] + r, P[0][1] + r], outline=near, width=4)
    rr = 4 * s
    if mancuernas in (1, 3):
        d.ellipse([P[4][0] - rr, P[4][1] - rr, P[4][0] + rr, P[4][1] + rr], fill=(255, 138, 61))
    if mancuernas in (2, 3):
        d.ellipse([P[6][0] - rr, P[6][1] - rr, P[6][0] + rr, P[6][1] + rr], fill=(200, 110, 50))


if __name__ == "__main__":
    s = 2.2
    nombres = list(F)
    cols = 4
    cw, ch = int(130 * s) * 2 + 20, int(100 * s) + 30
    filas = (len(nombres) + cols - 1) // cols
    img = Image.new("RGB", (cols * cw, filas * ch), (16, 20, 24))
    d = ImageDraw.Draw(img)
    for i, nm in enumerate(nombres):
        x0, y0 = (i % cols) * cw, (i // cols) * ch
        v = F[nm]
        d.text((x0 + 6, y0 + 4), nm, fill=(255, 200, 120))
        dibujar(d, v["a"], v["banca"], v["pared"], v["mancuernas"], x0 + 4, y0 + 18, s)
        dibujar(d, v["b"], v["banca"], v["pared"], v["mancuernas"], x0 + 8 + int(130 * s), y0 + 18, s)
    img.save("vista.png")
    print(len(nombres), "figuras")


def kotlin():
    def arr(f):
        return "floatArrayOf(" + ", ".join(f"{v:.1f}f" for p in f["p"] for v in p) + ")"
    out = ["package gt.fuerzavital.app", "",
           "// Archivo generado por figuras/figuras.py — no editar a mano.", "",
           "/** Puntos (x, y) de una figura en un lienzo de 130 x 100: cabeza, cuello, cadera,",
           " *  codo y mano cercanos, codo y mano lejanos, rodilla/tobillo/punta cercanos y lejanos. */",
           "class Cuadro(val p: FloatArray, val curva: Float)", "",
           "class Figura(val a: Cuadro, val b: Cuadro, val banca: FloatArray?, val pared: Float?, val mancuernas: Int)", "",
           "object Figuras {", "    private val datos: Map<String, Figura> = mapOf("]
    for nm, v in F.items():
        banca = f"floatArrayOf({v['banca'][0]}f, {v['banca'][1]}f, {v['banca'][2]}f)" if v["banca"] else "null"
        pared = f"{v['pared']}f" if v["pared"] else "null"
        out.append(f'        "{nm}" to Figura(')
        out.append(f"            Cuadro({arr(v['a'])}, {v['a']['curva']}f),")
        out.append(f"            Cuadro({arr(v['b'])}, {v['b']['curva']}f),")
        out.append(f"            {banca}, {pared}, {v['mancuernas']},")
        out.append("        ),")
    out += ["    )", "", "    fun de(nombre: String): Figura? = datos[nombre]", "}", ""]
    return "\n".join(out)


if len(sys.argv) > 1 and sys.argv[1] == "kotlin":
    open(sys.argv[2], "w").write(kotlin())
    print("kotlin ok")
