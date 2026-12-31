"""Risolve un cruciverba cercando le definizioni in contenuti/, come farebbe chi conosce tutte le risposte.
crociate.py leggi <schermo.xml>        la parola scelta: "numero verso riga colonna definizione", separati da tabulazioni
crociate.py risolvi <parole> <lato>    da quelle righe, tutte le caselle: "riga colonna lettera"
"""
import glob, re, sys, xml.etree.ElementTree as xml

if sys.argv[1] == "leggi":
    nodi = list(xml.parse(sys.argv[2]).iter("node"))
    riga, colonna = next(m for n in nodi if (m := re.match(r"Griglia, riga (\d+), colonna (\d+)", n.get("content-desc")))).groups()
    testi = " ".join(n.get("text") for n in nodi if n.get("text"))
    numero, verso, dopo = re.search(r"(\d+) (ORIZZONTALE|VERTICALE),? (.*)", testi).groups()
    definizione = re.split(r" › | Annulla | \(\d+\sparole\)", dopo)[0]
    print(numero, verso[0], riga, colonna, definizione, sep="\t")
    sys.exit()

semplice = lambda testo: "".join(c for c in testo.lower() if c.isalnum())
risposte = {}
for file in glob.glob("contenuti/parole/*.tsv"):
    righe = [r.rstrip("\n").split("\t") for r in open(file, encoding="utf8")]
    dove, cosa = righe[0].index("definizione"), righe[0].index("risposta")
    for r in righe[1:]:
        if len(r) > dove:
            risposte.setdefault(semplice(r[dove]), set()).add(r[cosa])

lato = int(sys.argv[3])
parole = []
for r in open(sys.argv[2], encoding="utf8"):
    numero, verso, riga, colonna, definizione = r.rstrip("\n").split("\t")
    passo = (0, 1) if verso == "O" else (1, 0)
    posti = lambda parola: [(int(riga) + passo[0] * i, int(colonna) + passo[1] * i) for i in range(len(parola))]
    possibili = [list(zip(posti(p), p)) for p in risposte.get(semplice(definizione), ())]
    possibili = [p for p in possibili if max(p[-1][0]) <= lato]
    assert possibili, f"Definizione sconosciuta: {numero} {verso} {definizione}"
    parole.append((verso, possibili))
parole.sort(key=lambda p: len(p[1]))


def giusta(scelte, griglia):
    """Due caselle bianche vicine stanno sempre in una stessa parola."""
    unite = {(v, a, b) for v, p in scelte for (a, _), (b, _) in zip(p, p[1:])}
    return all((v, (r, c), vicina) in unite for r, c in griglia for v, vicina in (("O", (r, c + 1)), ("V", (r + 1, c))) if vicina in griglia)


def prova(i, scelte, griglia):
    if i == len(parole):
        return griglia if giusta(scelte, griglia) else None
    for p in parole[i][1]:
        if all(griglia.get(posto, l) == l for posto, l in p):
            esito = prova(i + 1, scelte + [(parole[i][0], p)], griglia | dict(p))
            if esito:
                return esito


griglia = prova(0, [], {})
assert griglia, "Nessuna soluzione"
for (r, c), l in sorted(griglia.items()):
    print(r, c, l)
