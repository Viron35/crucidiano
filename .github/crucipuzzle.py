"""Legge dallo schermo la griglia e l'elenco di un crucipuzzle e dice dove trascinare: "x1 y1 x2 y2", una riga per parola."""
import re, sys, xml.etree.ElementTree as xml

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


senza_accenti = str.maketrans("ÀÈÉÌÒÓÙÜÖ", "AEEIOOUUO")
for n in nodi:
    parola = re.sub("[^A-Z]", "", n.get("text").translate(senza_accenti))
    if n.get("text").isupper() and len(parola) > 2 and int(re.findall(r"\d+", n.get("bounds"))[1]) > y2:
        dove = cerca(parola)
        if dove:
            print(dove)
