#!/usr/bin/env python3
"""Prepara la revisione del CSV. Il metodo e i criteri sono in docs/REVISIONE-CSV.md. Si lancia dalla radice della repo.

revisione.py dapulire <cartella> <file>    altrettanti file da cento parole, da far pulire a qualcun altro con docs/PULIZIA-PAROLE.md
revisione.py schede <quante>          le prossime parole da rivedere, una per riga: PAROLA 1definizione | 2definizione ...
revisione.py lotto <file> <numero>    dalle scelte scrive contenuti/parole/csv-<numero>.tsv e allunga contenuti/scartate.tsv
revisione.py campione <numero>        cento definizioni a caso di quel lotto, in Markdown

Le scelte, una parola per riga; a, b, c sono i livelli Facile, Medio e Difficile, i numeri quelli della scheda:
PAROLA[=TESTO CON SPAZI]/<notorietà> 5a 7b 9c ;b Definizione riscritta
PAROLA X motivo per cui è scartata
"""
import collections, csv, glob, io, lzma, random, re, sys, unicodedata

LUNGHEZZE = range(3, 6)
DA_PULIRE = range(4, 11)  # nel crucipuzzle le parole nascoste ne hanno almeno 4
LIVELLI = {"a": "1", "b": "2", "c": "3"}
SERVIZIO = re.compile(r"soluzion|scrivi|letter[ae]\b.*(parola|rispost)|parola di \d|maiuscol|\brispost|cruciverba|\b\d+ lettere|\(\d+\)|^\d+[ .)]", re.I)
GIOCO_DI_LETTERE = re.compile(
    r"\biniz|\bfine d|\binizio d|in mezzo a|\bcuore d|\bcentro d|estrem|vocali|consonant|doppi[ae]\b|\bmet[aà]\b|\bpari\b|dispari|\bprive? d"
    r"|\bsenza (testa|coda|capo|fine)|anagramm|\bun po[’']|\bper primo|\bper ultim|\bin fondo a|\btra .* e .*\blettere|sigla", re.I)
INVECCHIA = re.compile(r"\boggi\b|attual|recente|quest[’']anno|scors[oa]|\bodiern|\b20[012]\d\b|\bnuov[oa] presid", re.I)
CANZONE = re.compile(r"canzon|cantav|canta\b|brano d|hit d", re.I)


def lettere(testo):
    return "".join(c for c in unicodedata.normalize("NFD", testo.upper()) if "A" <= c <= "Z")


def colonna(file, n=0):
    return {r.split("\t")[n] for r in open(file, encoding="utf8").read().split("\n")[1:] if r}


def buone(lunghezze=LUNGHEZZE):
    """Per ogni risposta le definizioni che passano i filtri automatici, e quante volte ognuna è nel CSV."""
    righe = list(csv.reader(io.TextIOWrapper(lzma.open("contenuti/originali/cruciverba.csv.xz"), "utf8")))[1:]
    volte = collections.Counter((a.strip(), lettere(c)) for c, a, _ in righe)
    tutte = collections.defaultdict(dict)
    for definizione, risposta, _ in righe:
        a = risposta.strip()
        c = " ".join(definizione.split()).strip(" .;:,").replace("…", "...")
        if not re.fullmatch("[A-Z]+", a) or len(a) not in lunghezze or not 3 <= len(c) <= 70: continue
        if SERVIZIO.search(c) or "\ufffd" in c or re.search(r"[<>{}|\\#=]|http|www", c): continue
        if any(a in lettere(p) for p in re.split(r"[^\w]+", c)): continue
        tutte[a].setdefault(lettere(c), c)
    return tutte, volte


def tipografia(c):
    c = c.strip().replace("É ", "È ").replace("E' ", "È ").replace("´", "’").replace("`", "’").replace("'", "’")
    c = re.sub(r'"([^"]*)"', r"«\1»", c)
    c = re.sub(r"[“”]([^“”]*)[“”]", r"«\1»", c)
    if '"' in c or c.count("«") != c.count("»") or c.count("(") != c.count(")"): return None
    return c[0].upper() + c[1:]


def scheda(a, tutte, volte, quante=9):
    """Fino a nove definizioni diverse tra loro, prima quelle più ripetute nel CSV. L'ordine è sempre lo stesso."""
    candidate = []
    for chiave, c in tutte[a].items():
        c = None if GIOCO_DI_LETTERE.search(c) or INVECCHIA.search(c) or CANZONE.search(c) else tipografia(c)
        if c and len(c) <= 60: candidate.append((volte[a, chiave], c))
    random.Random(a).shuffle(candidate)
    candidate.sort(key=lambda t: (-t[0], len(t[1]) > 45))
    scelte, temi = [], []
    for _, c in candidate:
        parole = set(re.findall(r"\w{4,}", c.lower()))
        if any(parole and t and len(parole & t) / min(len(parole), len(t)) > 0.5 for t in temi): continue
        scelte.append(c)
        temi.append(parole)
        if len(scelte) == quante: break
    return scelte


def aggiusta(c):
    """Corregge i refusi meccanici del CSV. Si usa solo sulle definizioni scelte: le schede restano come sono."""
    c = re.sub(r"\b([lLdDnNsStTcC]|[Uu]n|all|[Tt]utt|[Dd]ell|[Nn]ell|dall|sull|[Qq]uest|[Qq]uell|[Bb]ell)’ (?=\w)", r"\1’", c)
    c = re.sub(r"« +", "«", c).replace("’ «", "’«")
    c = re.sub(r" +([»,!?)])", r"\1", c)
    c = re.sub(r"(?<=[\w,])«", " «", c)
    c = re.sub(r"»(?=\w)", "» ", c)
    c = re.sub(r"_+", "___", c)
    c = re.sub(r"(?<=.)\.\.\.(?=\w)", "... ", c)
    c = re.sub(r",(?=[^\W\d])", ", ", c)
    c = re.sub(r"\b([Dd])ànno\b", r"\1anno", c)
    return re.sub(r"\b([Nn])è\b", r"\1é", " ".join(c.split()))


def difetto(a, c):
    if len(c) > 70: return "troppo lunga"
    if c.endswith(".") and not re.search(r"(\.\.\.|\b[A-Z]\.)$", c): return "punto finale"
    if re.search(r"['\"\ufffd]", c): return "carattere"
    if len(a) > 2 and any(a in lettere(p) for p in re.split(r"[^\w]+", c)): return "contiene la risposta"


def da_fare(tutte):
    """Le parole che mancano, prima quelle con più definizioni diverse."""
    note = set().union(*(colonna(f) for f in glob.glob("contenuti/parole/*.tsv"))) | colonna("contenuti/scartate.tsv")
    return [a for a, v in sorted(tutte.items(), key=lambda t: -len(t[1])) if a not in note]


def dapulire(cartella, quanti):
    tutte, volte = buone(DA_PULIRE)
    parole = da_fare(tutte)
    for n in range(quanti):
        with open(f"{cartella}/da-pulire-{n + 1:02}.txt", "w", encoding="utf8") as f:
            for a in parole[n * 100:n * 100 + 100]:
                f.write("\n".join([a] + [f"- {aggiusta(c)}" for c in scheda(a, tutte, volte)]) + "\n\n")


def schede(quante):
    tutte, volte = buone()
    for a in da_fare(tutte)[:quante]:
        print(a, " | ".join(f"{i}{c}" for i, c in enumerate(scheda(a, tutte, volte), 1)))


def lotto(file, numero):
    tutte, volte = buone()
    righe, scartate = [], []
    for riga in filter(str.strip, open(file, encoding="utf8").read().split("\n")):
        if m := re.fullmatch(r"([A-Z]+) X (.+)", riga):
            scartate.append("\t".join(m.groups()))
            continue
        m = re.fullmatch(r"([A-Z]+)(?:=([A-Z’ -]+))?/([123])((?: \d+[abc])*)((?: ;[abc] [^;]+)*)", riga) or sys.exit(f"Non capisco: {riga}")
        a, testo, notorieta, scelte, riscritte = m.groups()
        della_scheda = scheda(a, tutte, volte)
        voci = [(LIVELLI[s[-1]], aggiusta(della_scheda[int(s[:-1]) - 1])) for s in scelte.split()]
        voci += [(LIVELLI[r[0]], r[2:].strip()) for r in riscritte.split(" ;")[1:]]
        if {l for l, _ in voci} != {"1", "2", "3"}: print(f"{a}: manca un livello")
        if len(voci) > 4 or len({c for _, c in voci}) < len(voci): print(f"{a}: più di 4 definizioni o una doppia")
        if testo and lettere(testo) != a: print(f"{a}: testo diverso, {testo}")
        for _, c in voci:
            if d := difetto(a, c): print(f"{a}: {d}: {c}")
        righe += ["\t".join((a, testo or a, notorieta, "", l, "", c)) for l, c in sorted(voci, key=lambda v: v[0])]
    righe.sort(key=lambda r: r.split("\t")[0])
    with open(f"contenuti/parole/csv-{numero}.tsv", "w", encoding="utf8") as f:
        f.write("\n".join(["risposta\ttesto\tnotorietà\tmateria\tlivello\ttipo\tdefinizione"] + righe) + "\n")
    gia = colonna("contenuti/scartate.tsv")
    with open("contenuti/scartate.tsv", "a", encoding="utf8") as f: f.writelines(s + "\n" for s in scartate if s.split("\t")[0] not in gia)
    print(len({r.split("\t")[0] for r in righe}), "parole,", len(righe), "definizioni,", len(scartate), "scartate")


def campione(numero):
    righe = [r.split("\t") for r in open(f"contenuti/parole/csv-{numero}.tsv", encoding="utf8").read().split("\n")[1:] if r]
    livelli = dict(zip("123", ("Facile", "Medio", "Difficile")))
    print("| N. | Parola | Definizione | Livello |\n|---|---|---|---|")
    for i, r in enumerate(sorted(random.Random(int(numero)).sample(righe, 100)), 1): print(f"| {i} | {r[1]} | {r[6]} | {livelli[r[4]]} |")


comandi = {"dapulire": lambda c, n: dapulire(c, int(n)), "schede": lambda n: schede(int(n)), "lotto": lotto, "campione": campione}
if len(sys.argv) < 3 or sys.argv[1] not in comandi: sys.exit(__doc__)
comandi[sys.argv[1]](*sys.argv[2:])
