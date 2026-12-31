"""Legge un crucipuzzle dallo schermo.
crucipuzzle.py <schermo.xml>             dove trascinare: "x1 y1 x2 y2 PAROLA", una riga per ogni parola in vista
crucipuzzle.py <schermo.xml> <segnate>   le lettere che restano tolte quelle righe, cioè la chiave: una per riga
"""
import re, sys, unicodedata, xml.etree.ElementTree as xml

nodi = list(xml.parse(sys.argv[1]).iter("node"))
griglia = next(n for n in nodi if n.get("content-desc").startswith("Griglia. "))
righe = griglia.get("content-desc")[len("Griglia. "):].split(", ")
lato = len(righe)
x1, y1, x2, y2 = map(int, re.findall(r"\d+", griglia.get("bounds")))
centro = lambda r, c: f"{x1 + (2 * c + 1) * (x2 - x1) // (2 * lato)} {y1 + (2 * r + 1) * (y2 - y1) // (2 * lato)}"
versi = [(a, b) for a in (-1, 0, 1) for b in (-1, 0, 1) if a or b]


def cerca(parola):
    for r in range(lato):
        for c in range(lato):
            for dr, dc in versi:
                posti = [(r + dr * i, c + dc * i) for i in range(len(parola))]
                if all(0 <= a < lato and 0 <= b < lato and righe[a][b] == l for (a, b), l in zip(posti, parola)):
                    return f"{centro(*posti[0])} {centro(*posti[-1])}"


if len(sys.argv) > 2:
    posto = lambda x, y: ((int(y) - y1) * lato // (y2 - y1), (int(x) - x1) * lato // (x2 - x1))
    coperte = set()
    for segno in open(sys.argv[2], encoding="utf8"):
        (r, c), (r2, c2) = posto(*segno.split()[:2]), posto(*segno.split()[2:4])
        passi = max(abs(r2 - r), abs(c2 - c))
        coperte |= {(r + (r2 - r) // passi * i, c + (c2 - c) // passi * i) for i in range(passi + 1)}
    print("\n".join(righe[r][c] for r in range(lato) for c in range(lato) if (r, c) not in coperte))
    sys.exit()

# In fondo all'elenco ci sono le parole fuori elenco e il tema: se si leggono nella griglia, coprirebbero la chiave.
# Si guarda il centro: Android allarga i bordi delle voci che si toccano, e l'ultima riga finirebbe più in basso.
alto, basso = (lambda n, i=i: int(re.findall(r"\d+", n.get("bounds"))[i]) for i in (1, 3))
fine = min((alto(n) for n in nodi if n.get("text") in ("FUORI ELENCO", "Tocca una parola per un aiuto")), default=10**6)

for n in nodi:
    parola = re.sub("[^A-Z]", "", unicodedata.normalize("NFD", n.get("text")))
    if n.get("text").isupper() and len(parola) > 2 and alto(n) > y2 and (alto(n) + basso(n)) / 2 < fine:
        dove = cerca(parola)
        if dove:
            print(dove, n.get("text"))
