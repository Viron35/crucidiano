# Come si puliscono le parole del CSV

Questa guida serve a chi pulisce le parole al posto mio, persona o AI. Basta da sola: non serve conoscere l'app.

**In breve.** Ricevi un file con cento parole e, sotto ognuna, fino a nove definizioni prese dal CSV. Per ogni parola decidi se entra. Se entra scegli da 3 a 4 definizioni, le correggi o le riscrivi, e dai un voto a parola e definizioni. Restituisci un file di testo nel formato del punto 5.

## 1. Come sono organizzati i file

Tutte le parole dell'app stanno in `contenuti/parole/`, in file di testo a colonne. A ogni compilazione un programma li controlla tutti e ne fa un archivio unico, che finisce nell'app. Un errore ferma la compilazione e dice file e riga.

| File | Cosa contiene | Dove si usa |
|---|---|---|
| `web.tsv` | Le parole del progetto web, divise per materia | Crucipuzzle e parole crociate |
| `inglesismi.tsv` | Parole inglesi usate in italiano | Crucipuzzle, tema Misto, e parole crociate |
| `csv-01.tsv`, `csv-02.tsv`, `csv-03.tsv` | Le parole di 3-5 lettere già pulite dal CSV | Parole crociate |
| `abbreviazioni.tsv` | Le abbreviazioni italiane | Parole crociate |
| `richieste.tsv` | Le parole mancanti segnalate giocando | Parole crociate |

Nel crucipuzzle valgono come parole in più tutte quelle di almeno 4 lettere e senza spazi, da qualunque file vengano.

Fuori da quella cartella ci sono `contenuti/scartate.tsv`, con le parole escluse e il motivo, `contenuti/vietate.tsv`, con quelle che non devono mai leggersi in una griglia, e `contenuti/originali/`, con il CSV come era, che non si tocca.

In tutto sono 9.429 parole diverse. Dal CSV finora sono state pulite solo quelle da 3 a 5 lettere: di quelle più lunghe mancano anche parole comunissime, come STORIA, TEATRO e REGINA.

## 2. Cosa è già stato filtrato

I file `da-pulire-01.txt`, `da-pulire-02.txt` e così via hanno già passato questi filtri automatici. **Chi parte da questi file può saltare al punto 3.** Chi parte dal CSV deve applicarli prima.

Il CSV ha 447.163 righe; 354.914 hanno una risposta da 4 a 10 lettere. Si scartano le righe in cui:

| Filtro | Per esempio | Righe |
|---|---|---|
| La definizione ha meno di 3 o più di 70 caratteri | | 14.343 |
| Parla del gioco e non della parola: «soluzione», «scrivi», «cruciverba», «5 lettere», «(4)» | «Parola di 5 lettere che indica una nave» | 5.227 |
| Ripete una definizione già vista per la stessa parola. Maiuscole, accenti e punteggiatura non contano | | 6.062 |
| La risposta ha accenti, spazi o segni | «TABÙ» | 4.444 |
| La definizione contiene la risposta, anche dentro un'altra parola | «Un orario di lavoro» per ORARIO | 366 |
| Ha caratteri rovinati, simboli o indirizzi internet | «È il protagonista di <i>Otello</i>» | 275 |

Restano 324.197 righe per 57.868 parole. Poi:

1. Si tolgono le parole che l'app ha già e quelle in `scartate.tsv`. Ne restano 50.233.
2. Si ordinano per numero di definizioni diverse: più ne ha una parola, più è usata nei cruciverba. Le prime 4.000 ne hanno almeno 10.
3. Dalle definizioni di ogni parola si tolgono:
   - i **giochi di lettere**, che descrivono le lettere e non la cosa: «Fine di stagione», «In mezzo al mare», «Le vocali di casa», «Mare senza pari»;
   - ciò che **invecchia**: «oggi», «attuale», «recente», «quest'anno», gli anni dal 2000 in poi;
   - le **canzoni**: «Un brano di…», «La cantava…».
4. Di quelle rimaste si tengono fino a nove, di 60 caratteri al massimo e diverse tra loro: se due hanno in comune più di metà delle parole, ne resta una. Vengono prima quelle che nel CSV si ripetono di più.
5. Si sistemano i refusi meccanici: virgolette e apostrofi (vedi punto 4.4), spazi doppi, «nè» in «né», «dànno» in «danno».

I filtri non capiscono il significato. Tutto ciò che segue è il lavoro da fare a mano.

## 3. Primo passo: la parola entra o no?

| | Entra | Resta fuori |
|---|---|---|
| Parole italiane | Anche plurali, femminili e verbi coniugati: OPERAI, BELLA, APRE | |
| Inglese | Le parole che si usano in italiano: WEEKEND, LEADER, SHOPPING, TOAST. La definizione parla dell'uso italiano | Quelle che si capiscono solo sapendo l'inglese: LOST, RAIN, WHO, CAR |
| Altre lingue | Le parole entrate in italiano e quelle note a tutti: OLÉ, POIS | RAT e OUI, solo francesi; NEIN, solo tedesco; SALAM, solo arabo; IAM, solo latino |
| Nomi di persona | Se almeno una persona è nota: SEAN (Connery), LIZ (Taylor) | Se sono tutte poco note: ROD, ALEC |
| Luoghi | Anche poco noti, con notorietà 3: ARONA, ETON | Se nessuna definizione è chiara |
| Sigle e forme brevi | Quelle che si dicono così: ABS, LSD. Le tronche che si usano parlando: BEN, FAR, SAN | Le sigle che nessuno conosce, le abbreviazioni straniere |
| Pezzi di parola | Se hanno anche un significato loro: ANTE (dell'armadio) | Prefissi, suffissi e parole che vivono solo dentro un nome: OTO, IPO, TOR |
| Parole antiche o da cruciverba | ALEA, EPA, REFE, con notorietà 3 | Se hanno solo significati oscuri: ANI, ARI |
| Parole volgari o che offendono | | Sempre fuori |

Nel dubbio la parola resta fuori: il CSV ne ha altre 50.000. Uno scarto si scrive con il suo motivo, così non viene riproposta.

## 4. Secondo passo: le definizioni

### 4.1 Quante e quali

Da 3 a 4 per parola, con **almeno una per ogni livello**. Quelle del CSV sono un punto di partenza: se non vanno, si riscrivono. Le migliori dicono cose diverse tra loro: tre modi di dire la stessa cosa valgono una definizione sola.

| Livello | Com'è | SIRENA |
|---|---|---|
| 1, facile | Dice la cosa. Chi conosce la parola ci arriva subito | Metà donna e metà pesce |
| 2, medio | Chiede una conoscenza o un passaggio | Ulisse ne ascoltò il canto, legato all’albero |
| 3, difficile | Gioca con le parole, oppure chiede una conoscenza meno comune | Incanta i marinai e mette in allarme Venezia |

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
| 1 | La conoscono tutti, anche un ragazzo | SIRENA, TEATRO, APRE | Può comparire ovunque |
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

Un file di testo per ogni file ricevuto, con lo stesso numero: da `da-pulire-01.txt` a `pulito-01.txt`. Una riga per definizione, sei campi separati da una barra verticale `|`:

```
parola|testo|notorietà|materia|livello|definizione
```

`testo` è uguale a `parola`, tranne quando le parole sono più d'una: allora ha gli spazi.

```
SIRENA|SIRENA|1|mitologia|1|Metà donna e metà pesce
SIRENA|SIRENA|1|mitologia|2|Ulisse ne ascoltò il canto, legato all’albero
SIRENA|SIRENA|1|mitologia|3|Incanta i marinai e mette in allarme Venezia
OPERAI|OPERAI|1|generale|1|Lavorano in fabbrica
OPERAI|OPERAI|1|generale|2|Le tute blu
OPERAI|OPERAI|1|generale|3|Stanno alla catena senza essere prigionieri
APRE|APRE|1||1|Il contrario di chiude
APRE|APRE|1||2|Toglie il tappo
APRE|APRE|1||3|Suona prima del gruppo principale
CINCIN|CIN CIN|1|cucina|1|Si dice alzando i bicchieri
CINCIN|CIN CIN|1|cucina|2|L’augurio di chi brinda
CINCIN|CIN CIN|1|cucina|3|Due sillabe per due calici
RAIN|X|solo inglese
```

L'ultima riga è uno scarto: parola, `X`, motivo.

**Ogni parola del file ricevuto deve comparire**, con le sue definizioni o con una `X`. Niente titoli, commenti, numeri di riga o tabelle.

## 6. Controllo prima di restituire

- [ ] Le parole sono cento, tra entrate e scartate.
- [ ] Ogni parola che entra ha 3 o 4 definizioni, con i livelli 1, 2 e 3 tutti presenti.
- [ ] Notorietà e materia sono uguali su tutte le righe della stessa parola.
- [ ] La materia è una di quelle del punto 4.6, o vuota.
- [ ] Nessuna definizione supera i 70 caratteri, ha il punto finale o contiene la risposta.
- [ ] Ho riletto ogni definizione insieme alla sua parola: concorda, è vera, si capisce.

L'ultimo controllo è il più importante. I primi cinque li ripete un programma; la verità e la concordanza no.

## 7. Se la pulizia la fa un'AI

- Dalle questa guida intera e un file per volta. Se verso la fine lavora peggio o salta parole, dagliene 25 per volta.
- Fai partire una conversazione nuova per ogni file: in quelle lunghe le regole si perdono.
- Messaggio da usare:

> Leggi tutta la guida allegata, poi pulisci le parole del file `da-pulire-01.txt`. Rispondi solo con le righe nel formato del punto 5. Ogni parola del file deve comparire, con le sue definizioni o con una X. Usa solo fatti di cui sei sicuro: se una definizione del CSV ti sembra sbagliata, riscrivila. Prima di rispondere fai i controlli del punto 6.

- Leggi tu una ventina di definizioni a caso. Se più di una non ti convince, rimanda indietro il file dicendo che cosa non va.

## 8. Cosa succede quando mi mandi un file

1. Controllo in automatico formato, lunghezze, livelli, doppioni e parole mancanti.
2. Rileggo tutto e correggo ciò che è chiaramente sbagliato. Ti dico quante correzioni ho fatto e di che tipo, così il file dopo viene meglio.
3. Le parole entrano in `contenuti/parole/`, gli scarti in `contenuti/scartate.tsv`.
4. Provo che gli schemi si creino ancora bene e in fretta, poi escono nella prima versione utile.

**Comincia da `da-pulire-01.txt` e mandami solo quello.** Se c'è qualcosa da cambiare nel metodo, si cambia prima di farne altri.
