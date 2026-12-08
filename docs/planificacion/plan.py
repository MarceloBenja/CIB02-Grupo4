"""EDT, estimación por tres puntos, red PERT (ida y vuelta) y Gantt del proyecto.

Uso: python plan.py <carpeta_salida>
Escribe EDT.png, Red_PERT.png, Gantt.png y tablas.md (tablas en Markdown para el documento).
Unidad de tiempo: semanas del ciclo. t = 0 es el inicio de la Semana 2.
"""
import math
import sys
import textwrap
from pathlib import Path

import matplotlib
matplotlib.use("Agg")
import matplotlib.pyplot as plt  # noqa: E402
from matplotlib.patches import FancyBboxPatch, Rectangle  # noqa: E402

plt.rcParams["font.family"] = "Arial"
sys.stdout.reconfigure(encoding="utf-8")
SALIDA = Path(sys.argv[1])
SALIDA.mkdir(parents=True, exist_ok=True)

INICIO_SEMANA = 2          # t = 0 corresponde al inicio de esta semana
SUSTENTACION = 13.6        # jueves de la Semana 15: 13 semanas y 3 días después del inicio

# ---------------------------------------------------------------- EDT (paquetes de trabajo)
EDT = [
    ("1", "Gestión del proyecto", [
        ("1.1", "Plan del proyecto y de los sprints", "Plan de fases y sprints, definición de terminado", "Marcelo", 16),
        ("1.2", "Seguimiento de los sprints", "Planificación, revisión y retrospectiva en Linear", "Marcelo", 24),
        ("1.3", "Repositorio e integración continua", "GitHub Flow, protección de main, workflow Compilar", "Marcelo", 12),
        ("1.4", "Capacitación técnica (guías 1 a 6)", "SQL Server, Git, JavaFX, MVC y CRUD practicados", "Angelo", 60),
    ]),
    ("2", "Requisitos", [
        ("2.1", "Product backlog", "Historias HU-01 a HU-12 priorizadas y estimadas", "Marvin", 16),
        ("2.2", "Requisitos funcionales y no funcionales", "Catálogo RF y RNF con criterio de aceptación", "Marvin", 16),
        ("2.3", "Casos de uso", "CU-01 a CU-10 con su especificación", "Marvin", 24),
    ]),
    ("3", "Diseño", [
        ("3.1", "Arquitectura y estándar de código", "Capas MVC, paquetes y guía R01 a R10", "Marcelo", 12),
        ("3.2", "Modelo de datos", "Scripts 01 a 05 de la base UNI_Matricula", "Marvin", 20),
        ("3.3", "Diagramas UML", "Siete diagramas en Visual Paradigm", "Marcelo", 30),
    ]),
    ("4", "Construcción", [
        ("4.1", "Inicio de sesión con roles", "HU-01 integrada en main", "Marcelo", 20),
        ("4.2", "Mantenimiento de cursos", "HU-02 integrada en main", "Angelo", 24),
        ("4.3", "Consulta de la oferta", "HU-03 integrada en main", "Angelo", 12),
        ("4.4", "Matrícula con vacantes y créditos", "HU-04.1 y HU-04.3 integradas en main", "Marcelo", 32),
    ]),
    ("5", "Pruebas", [
        ("5.1", "Pruebas unitarias de las reglas", "Casos JUnit que corren en cada solicitud", "Angelo", 10),
        ("5.2", "Pruebas de integración y aceptación", "Casos ejecutados con SQL Server y su resultado", "Angelo", 16),
    ]),
    ("6", "Despliegue", [
        ("6.1", "Empaquetado e instalación", ".jar con dependencias y guía de instalación", "Marcelo", 8),
        ("6.2", "Respaldo de la base de datos", "UNI_Matricula.bak en db-backup", "Marcelo", 8),
    ]),
    ("7", "Cierre", [
        ("7.1", "Documento de sustentación", "Documento final en Word y PDF", "Marcelo", 30),
        ("7.2", "Presentación de la sustentación", "Diapositivas y ensayo del equipo", "Marvin", 10),
    ]),
]

# ------------------------------------------------- Actividades de la red (en semanas del ciclo)
# id, nombre, paquetes EDT, responsable, O, M, P, predecesoras
ACTIVIDADES = [
    ("A", "Requisitos", "2.1, 2.2, 2.3", "Marvin", 3, 4, 6, []),
    ("B", "Plan del proyecto", "1.1", "Marcelo", 1, 2, 3, ["A"]),
    ("C", "Capacitación técnica", "1.4", "Angelo", 5, 7, 8, []),
    ("D", "Arquitectura y repositorio", "1.3, 3.1", "Marcelo", 0.5, 1, 1.5, ["B", "C"]),
    ("E", "Modelo de datos", "3.2", "Marvin", 0.5, 1, 2, ["A", "C"]),
    ("F", "Inicio de sesión", "4.1", "Marcelo", 0.5, 1, 2, ["D", "E"]),
    ("G", "Cursos y oferta", "4.2, 4.3", "Angelo", 1, 1.5, 3, ["D", "E"]),
    ("H", "Matrícula", "4.4", "Marcelo", 1, 1.5, 3, ["F", "G"]),
    ("I", "Diagramas UML", "3.3", "Marcelo", 1, 2, 3, ["A"]),
    ("J", "Pruebas", "5.1, 5.2", "Angelo", 0.5, 1, 2, ["H"]),
    ("K", "Empaquetado y respaldo", "6.1, 6.2", "Marcelo", 0.2, 0.4, 0.8, ["J"]),
    ("L", "Documento de sustentación", "7.1, 7.2", "Marcelo", 0.5, 1, 2, ["H", "I"]),
]
FIN = ("M", "Sustentación", ["K", "L"])


def tres_puntos(o, m, p):
    return (o + 4 * m + p) / 6, (p - o) / 6


def red(actividades, fin):
    """Pasada hacia adelante y hacia atrás. Devuelve dict id -> datos."""
    datos = {}
    for ident, nombre, paq, resp, o, m, p, pred in actividades:
        te, sigma = tres_puntos(o, m, p)
        datos[ident] = dict(nombre=nombre, paq=paq, resp=resp, o=o, m=m, p=p, te=te, sigma=sigma,
                            pred=pred, suc=[])
    datos[fin[0]] = dict(nombre=fin[1], paq="", resp="", o=0, m=0, p=0, te=0.0, sigma=0.0,
                         pred=fin[2], suc=[])
    for ident, d in datos.items():
        for q in d["pred"]:
            datos[q]["suc"].append(ident)
    orden = [a[0] for a in actividades] + [fin[0]]
    for ident in orden:                                   # ida
        d = datos[ident]
        d["es"] = max((datos[q]["ef"] for q in d["pred"]), default=0.0)
        d["ef"] = d["es"] + d["te"]
    total = datos[fin[0]]["ef"]
    for ident in reversed(orden):                         # vuelta
        d = datos[ident]
        d["lf"] = min((datos[s]["ls"] for s in d["suc"]), default=total)
        d["ls"] = d["lf"] - d["te"]
        d["h"] = d["ls"] - d["es"]
    return datos, total


def ruta_critica(datos, fin):
    ruta, actual = [], fin
    while True:
        pred = [q for q in datos[actual]["pred"] if abs(datos[q]["h"]) < 1e-9
                and abs(datos[q]["ef"] - datos[actual]["es"]) < 1e-9]
        if not pred:
            break
        actual = pred[0]
        ruta.append(actual)
    return list(reversed(ruta))


def fmt(x, dec=2):
    if abs(x) < 1e-9:
        x = 0.0
    return f"{x:.{dec}f}".replace(".", ",")


def phi(z):
    return 0.5 * (1 + math.erf(z / math.sqrt(2)))


datos, total = red(ACTIVIDADES, FIN)
critica = ruta_critica(datos, FIN[0])
sigma_ruta = math.sqrt(sum(datos[a]["sigma"] ** 2 for a in critica))
prob = phi((SUSTENTACION - total) / sigma_ruta)

# Variante con el alcance completo: HU-05 dentro de la matrícula y el documento al final.
completas = []
for a in ACTIVIDADES:
    if a[0] == "H":
        a = ("H", "Matrícula y cruce de horarios", "4.4, 4.5", "Marcelo", 1.5, 2.5, 4.5, ["F", "G"])
    if a[0] == "L":
        a = a[:7] + (["I", "K"],)
    completas.append(a)
datos_c, total_c = red(completas, ("M", "Sustentación", ["L"]))
critica_c = ruta_critica(datos_c, "M")
sigma_c = math.sqrt(sum(datos_c[a]["sigma"] ** 2 for a in critica_c))
prob_c = phi((SUSTENTACION - total_c) / sigma_c)

# ------------------------------------------------------------------------ tablas en Markdown
lineas = []
lineas.append("## EDT\n")
lineas.append("| Código | Paquete de trabajo | Resultado verificable | Responsable | Esfuerzo (h) |")
lineas.append("|---|---|---|---|---|")
suma = 0
for cod, nombre, paquetes in EDT:
    lineas.append(f"| **{cod}** | **{nombre}** | | | **{sum(p[4] for p in paquetes)}** |")
    for c, n, r, resp, h in paquetes:
        lineas.append(f"| {c} | {n} | {r} | {resp} | {h} |")
        suma += h
lineas.append(f"| | **Total** | | | **{suma}** |")
lineas.append("\n## Tres puntos\n")
lineas.append("| Actividad | Paquetes de la EDT | Responsable | O | M | P | TE | σ | Rango probable (TE ± σ) |")
lineas.append("|---|---|---|---|---|---|---|---|---|")
for a in ACTIVIDADES:
    d = datos[a[0]]
    lineas.append(f"| {a[0]} · {d['nombre']} | {d['paq']} | {d['resp']} | {fmt(d['o'],1)} | {fmt(d['m'],1)} | "
                  f"{fmt(d['p'],1)} | {fmt(d['te'])} | {fmt(d['sigma'])} | "
                  f"{fmt(d['te'] - d['sigma'])} a {fmt(d['te'] + d['sigma'])} |")
lineas.append("\n## Red\n")
lineas.append("| Actividad | Predecesoras | TE | ES | EF | LS | LF | Holgura | Crítica |")
lineas.append("|---|---|---|---|---|---|---|---|---|")
for a in ACTIVIDADES:
    d = datos[a[0]]
    lineas.append(f"| {a[0]} · {d['nombre']} | {', '.join(d['pred']) or 'ninguna'} | {fmt(d['te'])} | "
                  f"{fmt(d['es'])} | {fmt(d['ef'])} | {fmt(d['ls'])} | {fmt(d['lf'])} | {fmt(d['h'])} | "
                  f"{'sí' if abs(d['h']) < 1e-9 else 'no'} |")
lineas.append("")
lineas.append(f"Ruta crítica: {' → '.join(critica)} = {fmt(total)} semanas; sigma ruta {fmt(sigma_ruta)}; "
              f"P(T <= {fmt(SUSTENTACION,1)}) = {fmt(prob*100,0)} %")
lineas.append(f"Fin del plan: semana {fmt(INICIO_SEMANA + total)} del ciclo")
lineas.append(f"Alcance completo: {' → '.join(critica_c)} = {fmt(total_c)} semanas; sigma {fmt(sigma_c)}; "
              f"P = {fmt(prob_c*100,0)} %; termina en semana {fmt(INICIO_SEMANA + total_c)}")
(SALIDA / "tablas.md").write_text("\n".join(lineas), encoding="utf-8")
print("\n".join(lineas[-3:]))

NEGRO, OSCURO, MEDIO, CLARO = "#000000", "#404040", "#8C8C8C", "#D9D9D9"

# ------------------------------------------------------------------------------- imagen EDT
fig, ax = plt.subplots(figsize=(19, 8.6))
ax.set_xlim(0, 19)
ax.set_ylim(0.2, 8.6)
ax.axis("off")


def caja(x, y, w, h, texto, tam=9, negrita=False, fondo="white", borde=NEGRO, lw=1.0):
    ax.add_patch(Rectangle((x, y), w, h, facecolor=fondo, edgecolor=borde, linewidth=lw))
    ax.text(x + w / 2, y + h / 2, texto, ha="center", va="center", fontsize=tam,
            fontweight="bold" if negrita else "normal", color=NEGRO, wrap=True)


raiz_w = 5.4
caja((19 - raiz_w) / 2, 7.6, raiz_w, 0.75, "Sistema de Matrícula Universitaria\n(Grupo 4, CIB02)", 11, True, CLARO)
n = len(EDT)
col_w, sep = 2.5, (19 - len(EDT) * 2.5) / (len(EDT) + 1)
ax.plot([sep + col_w / 2, 19 - sep - col_w / 2], [7.25, 7.25], color=NEGRO, lw=1)
ax.plot([9.5, 9.5], [7.6, 7.25], color=NEGRO, lw=1)
for i, (cod, nombre, paquetes) in enumerate(EDT):
    x = sep + i * (col_w + sep)
    cx = x + col_w / 2
    ax.plot([cx, cx], [7.25, 6.95], color=NEGRO, lw=1)
    caja(x, 6.3, col_w, 0.65, f"{cod}. {nombre}", 10, True, CLARO)
    y = 6.3
    paso = 1.25
    ax.plot([x + 0.12, x + 0.12], [6.3, 6.3 - paso * len(paquetes) + 0.55], color=NEGRO, lw=0.8)
    for c, nom, _res, resp, h in paquetes:
        y -= paso
        ax.plot([x + 0.12, x + 0.3], [y + 0.55, y + 0.55], color=NEGRO, lw=0.8)
        texto = textwrap.fill(f"{c} {nom}", 24)
        caja(x + 0.3, y, col_w - 0.3, 1.1, f"{texto}\n{resp}, {h} h", 8.4)
ax.text(0.2, 0.55, "Paquetes de trabajo de 8 a 80 horas, cada uno con un solo responsable. "
        "HU-05 y HU-06 a HU-12 quedan fuera de esta línea base.", fontsize=9, color=NEGRO)
fig.savefig(SALIDA / "EDT.png", dpi=110, bbox_inches="tight", facecolor="white")
plt.close(fig)

# -------------------------------------------------------------------------- imagen red PERT
POS = {"A": (0, 2), "C": (0, 1), "B": (1, 2), "E": (1.5, 1), "I": (1.5, 0), "D": (2.5, 2),
       "F": (3.5, 2), "G": (3.5, 1), "H": (4.5, 1), "J": (5.5, 1), "L": (6, 0), "K": (6.5, 1),
       "M": (7.5, 1)}
fig, ax = plt.subplots(figsize=(19, 7.2))
ax.axis("off")
EX, EY, W, H = 2.45, 2.6, 2.05, 1.7
ax.set_xlim(-0.2, 7.5 * EX + W + 0.2)
ax.set_ylim(-0.3, 2 * EY + H + 0.3)


def centro(i):
    x, y = POS[i]
    return x * EX + W / 2, y * EY + H / 2


for ident, d in datos.items():
    for s in d["suc"]:
        x1, y1 = centro(ident)
        x2, y2 = centro(s)
        critico = abs(d["h"]) < 1e-9 and abs(datos[s]["h"]) < 1e-9 and abs(d["ef"] - datos[s]["es"]) < 1e-9
        # sale por el borde derecho del nodo y entra por el izquierdo del sucesor
        xa, xb = x1 + W / 2, x2 - W / 2
        if POS[s][0] == POS[ident][0] or xb <= xa:
            xa, ya, xb, yb = x1, y1 + (H / 2 if y2 > y1 else -H / 2), x2, y2 - (H / 2 if y2 > y1 else -H / 2)
        else:
            ya, yb = y1, y2
        ax.annotate("", xy=(xb, yb), xytext=(xa, ya),
                    arrowprops=dict(arrowstyle="-|>", color=NEGRO if critico else MEDIO,
                                    lw=2.4 if critico else 1.0, shrinkA=0, shrinkB=0))

for ident, d in datos.items():
    x, y = POS[ident]
    x0, y0 = x * EX, y * EY
    critico = abs(d["h"]) < 1e-9
    ax.add_patch(Rectangle((x0, y0), W, H, facecolor="white", edgecolor=NEGRO, lw=2.4 if critico else 1.0))
    ax.add_patch(Rectangle((x0, y0 + H - 0.42), W, 0.42, facecolor=OSCURO if critico else CLARO,
                           edgecolor=NEGRO, lw=2.4 if critico else 1.0))
    cab = f"{ident} · {fmt(d['te'])} sem" if ident != "M" else "M · hito"
    ax.text(x0 + W / 2, y0 + H - 0.21, cab, ha="center", va="center", fontsize=10, fontweight="bold",
            color="white" if critico else NEGRO)
    ax.text(x0 + W / 2, y0 + H - 0.66, d["nombre"], ha="center", va="center", fontsize=8.1, color=NEGRO)
    ax.text(x0 + W / 2, y0 + 0.78, f"ES {fmt(d['es'])} | EF {fmt(d['ef'])}", ha="center", va="center",
            fontsize=8.6, color=NEGRO)
    ax.text(x0 + W / 2, y0 + 0.47, f"LS {fmt(d['ls'])} | LF {fmt(d['lf'])}", ha="center", va="center",
            fontsize=8.6, color=NEGRO)
    ax.text(x0 + W / 2, y0 + 0.17, f"Holgura {fmt(d['h'])}", ha="center", va="center", fontsize=8.6,
            fontweight="bold" if critico else "normal", color=NEGRO)
ax.text(0, -0.25, f"Ruta crítica (bordes gruesos): {' → '.join(critica)} = {fmt(total)} semanas. "
        "Tiempos en semanas desde el inicio de la Semana 2 del ciclo.", fontsize=10, color=NEGRO)
fig.savefig(SALIDA / "Red_PERT.png", dpi=110, bbox_inches="tight", facecolor="white")
plt.close(fig)

# ------------------------------------------------------------------------------ imagen Gantt
filas = [a[0] for a in ACTIVIDADES]
fig, ax = plt.subplots(figsize=(15, 6.6))
for i, ident in enumerate(filas):
    d = datos[ident]
    y = len(filas) - i
    critico = abs(d["h"]) < 1e-9
    x0 = INICIO_SEMANA + d["es"]
    if d["h"] > 1e-9:
        ax.add_patch(Rectangle((INICIO_SEMANA + d["ef"], y - 0.18), d["h"], 0.36, facecolor="white",
                               edgecolor=MEDIO, lw=0.9, linestyle="--"))
    ax.add_patch(Rectangle((x0, y - 0.3), d["te"], 0.6, facecolor=OSCURO if critico else CLARO,
                           edgecolor=NEGRO, lw=0.8))
y_hito = 0
ax.plot([INICIO_SEMANA + SUSTENTACION], [y_hito + 0.4], marker="D", markersize=11, color=NEGRO)
ax.text(INICIO_SEMANA + SUSTENTACION + 0.15, y_hito + 0.4, "Sustentación (jueves de la Semana 15)",
        va="center", fontsize=9.5, color=NEGRO)
ax.axvline(INICIO_SEMANA + total, color=NEGRO, lw=0.9, linestyle=":")
ax.text(INICIO_SEMANA + total - 0.08, len(filas) + 0.75, "Fin esperado del plan",
        ha="right", va="center", fontsize=9, color=NEGRO)
ax.set_yticks([len(filas) - i for i in range(len(filas))] + [y_hito + 0.4])
ax.set_yticklabels([f"{f} · {datos[f]['nombre']} ({datos[f]['resp']})" for f in filas] + ["M · Hito"],
                   fontsize=9.5, color=NEGRO)
ax.set_xlim(1, 17)
ax.set_ylim(-0.4, len(filas) + 1.1)
ax.set_xticks([k + 0.5 for k in range(1, 17)])
ax.set_xticklabels([f"S{k}" for k in range(1, 17)], fontsize=9.5, color=NEGRO)
for k in range(1, 18):
    ax.axvline(k, color="#EDEDED", lw=0.6, zorder=0)
ax.set_xlabel("Semana del ciclo 2026-2", fontsize=10, color=NEGRO)
for lado in ("top", "right"):
    ax.spines[lado].set_visible(False)
yl = len(filas) + 0.75
ax.add_patch(Rectangle((1.2, yl - 0.15), 0.5, 0.3, facecolor=OSCURO, edgecolor=NEGRO, lw=0.8))
ax.text(1.8, yl, "ruta crítica", va="center", fontsize=9, color=NEGRO)
ax.add_patch(Rectangle((3.2, yl - 0.15), 0.5, 0.3, facecolor=CLARO, edgecolor=NEGRO, lw=0.8))
ax.text(3.8, yl, "con holgura", va="center", fontsize=9, color=NEGRO)
ax.add_patch(Rectangle((5.3, yl - 0.1), 0.5, 0.2, facecolor="white", edgecolor=MEDIO, lw=0.9, linestyle="--"))
ax.text(5.9, yl, "holgura", va="center", fontsize=9, color=NEGRO)
fig.savefig(SALIDA / "Gantt.png", dpi=110, bbox_inches="tight", facecolor="white")
plt.close(fig)
print("imagenes listas en", SALIDA)
