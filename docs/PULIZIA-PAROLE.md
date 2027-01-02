# Parole e definizioni: come si scelgono e come si consegnano

Questa guida serve a chi prepara parole nuove, persona o AI. Basta da sola: non serve conoscere l'app.

**In breve.** Per ogni parola decidi se entra. Se entra scegli una o più definizioni, le correggi o le riscrivi, e dai un voto a parola e definizioni. Restituisci un file di testo nel formato del punto 5.

Il CSV dei cruciverba è già pulito: l'ha fatto l'utente, ed è nell'app dalla 1.3.0. La guida serve per le aggiunte.

## 1. Come sono organizzati i file

Le parole con una definizione, 58.855, stanno in `contenuti/parole/`, in file di testo a colonne. A ogni compilazione un programma li controlla tutti e ne fa un archivio unico, che finisce nell'app. Un errore ferma la compilazione e dice file e riga.

| File | Cosa contiene |
|---|---|
| `pulite.tsv` | 49.428 parole di 3-10 lettere dal CSV pulito dall'utente |
| `web.tsv` | Le parole del progetto web, comprese quelle di 2 lettere e quelle più lunghe di 10 |
| `csv-01.tsv`, `csv-02.tsv`, `csv-03.tsv` | 2.031 parole corte del CSV, riviste prima delle altre |
| `inglesismi.tsv`, `abbreviazioni.tsv` | Parole inglesi usate in italiano; abbreviazioni italiane |
| `richieste.tsv` | Le parole mancanti segnalate giocando |

Una parola sta in un file solo, e ogni file ha le stesse colonne. Dove si usa dipende dalle colonne, non dal file:

| Gioco | Quali parole |
|---|---|
| Parole crociate | Tutte |
| Crucipuzzle, da trovare | Quelle con una materia; nell'Estremo solo di notorietà 1 o 2, singole e di almeno 4 lettere |
| Crucipuzzle, parole in più | Tutte quelle singole di almeno 4 lettere |

Le parole senza definizione servono solo al crucipuzzle e stanno in due file a parte:

| File | Parole | Colonne |
|---|---|---|
| `contenuti/crucipuzzle.tsv` | 3.916, che il gioco può nascondere nel Misto o nel tema della materia | testo, notorietà, materia, tipo |
| `contenuti/riconosciute.tsv` | 10.803, riconosciute soltanto come parole in più | parola, senza accenti |

Qui valgono altre regole: sostantivi, nomi propri, aggettivi e verbi all'infinito, mai verbi coniugati ([SPEC.md](SPEC.md), punto 9.3). Se una di queste parole riceve una definizione, passa in `contenuti/parole/` e si toglie da qui: altrimenti la compilazione si ferma.

Fuori da quella cartella:
- `contenuti/scartate.tsv`: le parole escluse, con il motivo. Un test impedisce che rientrino.
- `contenuti/vietate.tsv`: quelle che non devono mai leggersi in una griglia.
- `contenuti/originali/`: i file come sono arrivati, che non si toccano. `parole-tutte.tsv.xz` contiene anche le definizioni non usate delle parole che l'app aveva già.

## 2. Da dove partire

Le parole possono arrivare da un elenco qualsiasi. Se servono altri spunti dal CSV, `strumenti/csv/revisione.py dapulire` prepara file da cento parole che l'app non ha, con fino a nove definizioni l'una, già passate dai filtri descritti in [REVISIONE-CSV.md](REVISIONE-CSV.md). I filtri non capiscono il significato: tutto ciò che segue è il lavoro da fare a mano.

## 3. Primo passo: la parola entra o no?

| | Entra | Resta fuori |
|---|---|---|
| Parole italiane | Anche plurali, femminili e verbi coniugati: OPERAI, BELLA, APRE | |
| Inglese | Le parole che si usano in italiano: WEEKEND, LEADER, SHOPPING, TOAST. La definizione parla dell'uso italiano | Quelle che si capiscono solo sapendo l'inglese: LOST, RAIN, WHO, CAR |
| Altre lingue | Le parole che si usano da sole in italiano: OLÉ, POIS, CROCHET. Il latino con un senso suo: LEX, PAX | RAT e AMOUR, solo francesi; FRAU, solo tedesco. I pezzi di un nome o di una locuzione: NOTRE, KAMPF, DULCIS |
| Nomi di persona | Se almeno una persona è nota: SEAN (Connery), LIZ (Taylor) | Se sono tutte poco note: ROD, ALEC |
| Luoghi | Anche poco noti, con notorietà 3: ARONA, ETON | Se nessuna definizione è chiara |
| Sigle e forme brevi | Quelle note: ABS, LSD, GPL. Le tronche che si usano parlando: BEN, FAR, SAN | Le sigle che nessuno conosce, i numeri romani, le abbreviazioni straniere |
| Pezzi di parola | Se hanno anche un significato loro: ANTE (dell'armadio) | Prefissi, suffissi e parole che vivono solo dentro un nome: OTO, IPO, TOR |
| Parole antiche o da cruciverba | ALEA, EPA, REFE, con notorietà 3 | Se hanno solo significati oscuri: ANI, ARI |
| Parole volgari o che offendono | | Sempre fuori |

Nel dubbio la parola resta fuori: il CSV ne ha altre 50.000. Uno scarto si scrive con il suo motivo, così non viene riproposta.

## 4. Secondo passo: le definizioni

### 4.1 Quante e quali

**Almeno una, al massimo tre per livello.** I livelli possono mancare, ma ognuno apre la parola a più schemi: il Facile e il Medio usano le definizioni 1 e 2, il Difficile le 2 e le 3. Con una sola definizione, l'aiuto "altra definizione" resta spento. Quelle del CSV sono un punto di partenza: se non vanno, si riscrivono. Le migliori dicono cose diverse tra loro: tre modi di dire la stessa cosa valgono una definizione sola.

| Livello | Com'è | SIRENA |
|---|---|---|
| 1, facile | Dice la cosa. Chi conosce la parola ci arriva subito | Metà donna e metà pesce |
| 2, medio | Chiede una conoscenza o un passaggio | Ulisse ne ascoltò il canto, legato all’albero |
| 3, difficile | Gioca con le parole, oppure chiede una conoscenza meno comune | Incanta i marinai e mette in allarme Venezia |

Le definizioni di livello 3 hanno anche un **tipo**: `ingegno` se giocano con le parole («Rende cupi gli occhioni» per RIMMEL), `conoscenza` se bisogna sapere una cosa («Eugène, inventore del mascara»). Quelle d'ingegno escono per prime.

### 4.2 Le regole

1. **Al massimo 70 caratteri**, spazi compresi. Meglio sotto i 45.
2. **Comincia con la maiuscola e non ha il punto finale.** Vanno bene i puntini e le abbreviazioni: «nel 146 a.C.».
3. **Concorda con la risposta** in genere, numero e tempo. Prova: definizione e risposta devono potersi scambiare in una frase.
4. **Non contiene la risposta**, né una parola che la contiene o che ha la stessa radice.
5. **I fatti sono esatti e non cambiano nel tempo.** Niente «attuale», «il più recente», «l'ultimo vincitore», niente cariche di oggi. Se non sei sicuro di un fatto, non usarlo.
6. **Neutrale** su politica e religione. Nessuno scherzo su aspetto, origine, malattie.
7. **Nessun testo di canzoni.**
8. **Da sola basta.** Una definizione che va bene per cento parole non aiuta: «Può essere grande».
9. **Niente giochi sulle lettere**: «Inizia con la S», «Un po' di pane».

### 4.3 Esempi di correzione

| Parola | Com'era | Difetto | Come diventa |
|---|---|---|---|
| OPERAI | Lavora in fabbrica | Non concorda: OPERAI è plurale | Lavorano in fabbrica |
| ORARIO | Lo guarda chi controlla l'ora. | Contiene la radice, «ora», e ha il punto | Lo consulta chi deve partire |
| TEORIA | È famosa quella di Einstein | Va bene, ma si può precisare | Quella di Einstein è la relatività |
| AVARIA | Un danno | Vale per troppe parole | Può fermare la nave in mare |
| POSTER | Manifesto con «big» alla parete | Non si capisce | Manifesto da appendere in camera |

### 4.4 Come si scrive

- Apostrofo tipografico ’ e virgolette «». Se il programma mette ' e " va bene lo stesso: li converto io.
- Virgolette solo per titoli, soprannomi e parole citate.
- La **parola** è sempre in MAIUSCOLO e senza accenti: VARIETA, CITTA. Nelle **definizioni** gli accenti si mettono.
- Per un'abbreviazione la definizione avvisa: «(abbr.)» o «in breve».

### 4.5 Notorietà della parola

È un voto solo per parola, uguale su tutte le sue righe.

| Voto | Significa | Esempi | Cosa cambia nel gioco |
|---|---|---|---|
| 1 | La conoscono tutti, anche un ragazzo | SIRENA, TEATRO, APRE | Può comparire ovunque, e di più nelle parole crociate facili e nel crucipuzzle |
| 2 | La conosce chi legge un giornale | AVARIA, ERESIA | Come 1, ma non è mai la chiave di un crucipuzzle 8×8 facile |
| 3 | Rara, tecnica o da cruciverba | REFE, ATONIA | Mai nelle parole crociate facili, di rado nelle medie, e mai nascosta nel crucipuzzle Estremo |

Il voto conta molto per l'Estremo: lì le parole si cercano senza elenco. Dai 1 o 2 solo se una persona qualsiasi può riconoscerla in mezzo alle lettere.

### 4.6 Materia

È il tema del crucipuzzle in cui la parola può essere nascosta. Una sola per parola, scritta in minuscolo:

| Materia | Per esempio |
|---|---|
| `arte` | MAUSOLEO, PASTELLO, NURAGHE |
| `cinema` | NOIR, CANNES, OLLIO |
| `civica` | SENATO, SCRUTATORE, IBAN |
| `cucina` | GELATO, SALVIA, OSTERIA |
| `cultura` | ALPINI, HANUKKAH, PASCAL |
| `geografia` | VARESE, VIENNA, BASILICATA |
| `letteratura` | NOVELLA, METAFORA, GOETHE |
| `matematica` | ALGEBRA, DIVISORE, TEOREMA |
| `mitologia` | NINFE, PANTHEON, SIRENA |
| `musica` | OPERETTA, DIAPASON, MESSA |
| `natura` | GIRAFFA, TUNDRA, SCORPIONE |
| `scienze` | DIAMANTE, TUONO, BULBO |
| `sport` | PANCHINA, PUNIZIONE, PESO |
| `storia` | SOVIET, TAMERLANO, SECESSIONE |
| `tecnologia` | GOMMA, SEGA, BROWSER |
| `generale` | Parole comuni senza un tema: ORMA, GRIGIO, OPERAI. Escono solo nel tema Misto |

Si lascia **vuota** per verbi coniugati, forme rare e parole poco interessanti da cercare: APRE, ESENTI. Queste restano alle parole crociate, e nel crucipuzzle contano come parole in più. Nel dubbio tra una materia e `generale`, scegli `generale`.

## 5. Il file da restituire

Un file di testo UTF-8, con questa prima riga e poi una riga per definizione. Sette campi separati da tabulazione, senza virgolette attorno:

```
risposta	testo	notorietà	materia	livello	tipo	definizione
```

`testo` è uguale a `risposta`, tranne quando le parole sono più d'una: allora ha gli spazi. `tipo` è vuoto ai livelli 1 e 2.

```
SIRENA	SIRENA	1	mitologia	1		Metà donna e metà pesce
SIRENA	SIRENA	1	mitologia	2		Ulisse ne ascoltò il canto, legato all’albero
SIRENA	SIRENA	1	mitologia	3	ingegno	Incanta i marinai e mette in allarme Venezia
APRE	APRE	1		1		Il contrario di chiude
CINCIN	CIN CIN	1	cucina	1		Si dice alzando i bicchieri
CINCIN	CIN CIN	1	cucina	3	ingegno	Due sillabe per due calici
```

Le parole scartate vanno in un secondo file, una per riga: parola, tabulazione, motivo.

## 6. Controllo prima di restituire

- [ ] Ogni parola ricevuta è in uno dei due file.
- [ ] Notorietà e materia sono uguali su tutte le righe della stessa parola.
- [ ] La materia è una di quelle del punto 4.6, o vuota.
- [ ] Nessuna definizione supera i 70 caratteri, ha il punto finale o contiene la risposta.
- [ ] Ho riletto ogni definizione insieme alla sua parola: concorda, è vera, si capisce.

L'ultimo controllo è il più importante. Gli altri li ripete un programma; la verità e la concordanza no.

## 7. Se lo fa un'AI

- Dalle questa guida intera e cento parole per volta. Se verso la fine lavora peggio o salta parole, dagliene 25.
- Fai partire una conversazione nuova per ogni gruppo: in quelle lunghe le regole si perdono.
- Leggi tu una ventina di definizioni a caso. Se più di una non ti convince, rimanda indietro il file dicendo che cosa non va.

## 8. Cosa succede quando arriva un file

1. Un programma controlla formato, lunghezze, tipi e doppioni.
2. Si tolgono le parole già scartate. Si controllano una per una quelle che sembrano solo straniere, e le sigle rare.
3. Le parole nuove entrano in `contenuti/parole/`. Di quelle che l'app ha già restano le definizioni di prima, e si aggiorna la notorietà.
4. Si legge un campione, si misura che gli schemi si creino ancora bene e in fretta, poi le parole escono nella prima versione utile.
