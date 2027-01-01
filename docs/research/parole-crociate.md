# Parole crociate

Ricerca del 30 dicembre 2026. **[V]** fonte autorevole, **[S]** fonte secondaria, **[M]** misurato da me sui tuoi dati, **[D]** mia deduzione. Treccani e Mentinfuga sono state lette tramite i risultati di ricerca, non per intero.

## 1. Lo schema italiano

- Ogni sequenza di caselle bianche delimitata da nere o dal bordo è una parola, in orizzontale e in verticale. [V] ([Treccani, voce di S. Bartezzaghi](https://www.treccani.it/enciclopedia/parole-crociate_(Enciclopedia-dell'Italiano)/))
- **Schema fisso**: caselle nere già disegnate e simmetriche. **Schema libero**: le decide l'autore, cercando di metterne poche. [V] (Treccani)
- Tutte le parole devono essere collegate: lo schema non può dividersi in due. Indicazione pratica: una nera ogni 5-6 bianche, cioè il **14-17%**. [S] ([Mentinfuga](https://www.mentinfuga.com/come-fare-un-cruciverba-un-passatempo-nato-oltre-un-secolo-fa/))
- Dagli anni Cinquanta sono ammessi nomi stranieri e le lettere J, K, W, X, Y. [V] (Treccani)
- Convenzioni note [D]: accenti ignorati (CITTA), apostrofi e spazi tolti, sigle e targhe ammesse, parole di 2 lettere ammesse.

| | Italiano | Americano |
|---|---|---|
| Parole di 2 lettere | sì [D] | no, minimo 3 [D] |
| Simmetria | solo nello schema fisso [V] | [regola](https://www.otto.unito.it/it/articoli/alle-origini-del-cruciverba-con-bartezzaghi-100-anni-di-incroci-obbligati) [V] |
| Formato | spesso rettangolare e più piccolo [D] | quadrato e più grande [V] |
| Tema | raro [D] | frequente [D] |

Varianti esistenti: a schema libero (il solutore trova anche le nere), facilitate, sillabiche, crittografate (numeri al posto delle definizioni). La crittografata non richiede definizioni: è una buona candidata per il futuro. [D]

## 2. Algoritmi

Il riempimento è un problema di soddisfacimento di vincoli: ogni parola è una variabile, ogni incrocio un vincolo ([Ginsberg, Dr.Fill](https://arxiv.org/abs/1401.4597)) [V]. Metodo adatto a noi [D]:

1. disegno delle nere: simmetrico, collegato, senza blocchi 2×2;
2. riempimento con ritorno indietro, partendo ogni volta dallo spazio con meno parole possibili e controllando subito gli incroci;
3. se fallisce, altro disegno o una nera in più;
4. voto di qualità: si generano molti schemi e si tengono i migliori.

**Criteri di qualità** [D]: nere sotto il 18%, poche parole di 2 lettere, nessuna ripetizione, nessun incrocio tra due parole oscure, poche sigle, lunghezza media alta.

## 3. I due dataset

### Archivio del tuo progetto web [M]

- 7.976 parole diverse (9.623 contando le ripetizioni tra materie) e **40.912 definizioni**, in media 5 per parola.
- 18 materie, 3 gradi di notorietà, definizioni divise in facili, medie e difficili: è già la struttura che serve per la difficoltà.
- Pulito: 11 definizioni contengono la risposta, quasi sempre in modo innocuo.
- Il README dichiara che le definizioni sono originali.
- Limite: poche parole corte. 195 di due lettere e 469 di tre.

### CSV [M]

- 447.163 righe, 77.104 risposte diverse.
- **Problemi trovati**: circa 20.000 righe con testo di servizio ("La soluzione è una parola di 4 lettere", "Ricorda, la soluzione va in maiuscolo"), 22.867 doppioni, 5.256 residui sospetti, risposte unite senza spazi (ARANCIAAOROLOGERIA), errori di battitura (NACINARE), definizioni scadute nel tempo ("Ricomincia domenica").
- Dopo una pulizia di prova restano 415.261 righe e 74.678 risposte. Quelle con almeno 3 definizioni, quindi più affidabili, sono 33.251.
- Non ha né difficoltà né materie.

### ⚠️ Provenienza del CSV

Struttura, dimensione e contenuto coincidono con **[Cruciverb-IT (EVALITA 2026)](https://huggingface.co/datasets/cruciverb-it/evalita2026)**, circa 410.000 coppie raccolte in gran parte dal web ([articolo](https://ceur-ws.org/Vol-4195/62.pdf)). È una mia deduzione: confermami tu da dove viene. La sua licenza, letta tramite ricerca, consente **solo ricerca non commerciale** e dice che i diritti sulle singole definizioni restano ai rispettivi titolari.

Molte sono con ogni probabilità definizioni di riviste. **Deciso nella Fase 2**: il CSV si usa, definizioni comprese, dopo revisione ([decisioni](../decisioni.md)). Per un'app che usi solo tu il rischio pratico è basso, ma il CSV non va messo in una repo pubblica (la tua oggi è privata).

Circa 1.960 definizioni dell'archivio web (4,8%) sono identiche a righe del CSV. Quelle che ho visto sono frasi brevi e generiche ("La Gioconda", "Lapis"), dove la coincidenza è naturale.

## 4. Prova di riempimento [M]

Usando il risolutore del tuo progetto web, 6 schemi simmetrici per caso, tutti completati e senza parole doppie:

| Griglia | Archivio | Nere finali | Parole | Di 2 lettere | Con definizione tua |
|---|---|---|---|---|---|
| 11×11 | solo web | 21% | 43 | 20-25% | 100% |
| 13×13 | solo web | 20% | 62 | 26-28% | 100% |
| 11×11 | web + CSV (≥5 def.) | 15-19% | 39-45 | 14-21% | 59-72% |
| 13×13 | web + CSV (≥5 def.) | 18-19% | 58-61 | 19-22% | 63-65% |

Successo al primo tentativo su 13×13, senza aggiungere nere: **13 su 75 con il solo web, 40 su 44 con web + CSV** (≥3 definizioni). Tempi da frazioni di secondo a 6 secondi su questo computer.

**Lettura**: il tuo archivio da solo basta per schemi validi, ma con qualche nera di troppo e troppe parole di 2 lettere. Con più parole gli schemi migliorano nettamente.

**Ripetizioni**: con il solo web ogni 13×13 usa circa 13 parole di due lettere e 12 di tre. Su 500 schemi ogni parola di due lettere tornerebbe in media circa 34 volte e ogni parola di tre circa 13. Il vero limite è il vocabolario corto, non il numero di schemi.

## 5. Da dove prendere parole e definizioni

| Fonte | Qualità | Quantità | Licenza |
|---|---|---|---|
| Archivio web | alta, con livelli e materie | 41.000 def. | tua |
| CSV, definizioni | variabile, stile autentico | 415.000 def. | problematica |
| CSV, solo elenco parole | buona se filtrata per frequenza | 33.000 parole | rischio molto minore [D] |
| [Dizionario LibreOffice](https://extensions.libreoffice.org/extensions/italian-dictionary-thesaurus-hyphenation-patterns), [Morph-it!](https://godzilla.sslmit.unibo.it/~eros/downloads/Morph-it.pdf) | solo parole, molte forme rare | enorme | GPL v3 / Creative Commons, da ricontrollare |
| Wikizionario | definizioni da dizionario, non da enigmistica | grande | CC BY-SA |
| Scrittura a mano | massima | lentissima | tua |
| AI + revisione | buona, con errori di fatto e di concordanza | alta | tua [D] |

**Raccomandazione**: definizioni dal tuo archivio web; elenco e frequenze del CSV per scegliere quali parole mancanti aggiungere; definizioni nuove scritte con AI secondo le regole del tuo progetto web, con controlli automatici (lunghezza, risposta non contenuta, doppioni) e tua revisione a campione. Si parte dalle parole corte, dove rende di più: qualche centinaio di parole di 3-5 lettere.

## 6. Avere abbastanza schemi

- **Pacchetto già pronto** (consigliato): schemi generati al computer con calma, votati, verificati da test e inclusi nell'app. Qualità controllata, nessuna attesa. Per esempio 300-500 schemi in tre formati.
- **Generazione sul dispositivo**: infinita, ma con qualità più variabile.
- **Aggiunte**: un nuovo pacchetto arriva con un aggiornamento dell'app, oppure importando un file.

Le due strade possono convivere: il pacchetto nella prima versione, il generatore dopo.

## 7. Interazione

- Tocco su una casella: selezione; secondo tocco: cambio direzione. Definizione corrente in una barra sempre visibile, con frecce precedente/successiva; un tocco sulla barra cambia direzione. È uno schema d'uso diffuso, per esempio nei cruciverba di Apple News. [S, letto tramite ricerca]
- Verifica e rivelazione su tre livelli: casella, parola, tutto. Controllo automatico opzionale. ([NYT](https://thenewyorktimeshelpcenter.helpjuice.com/360052406391-The-New-York-Times-Crossword-Puzzle)) [V]
- **Tastiera interna** [D]: 26 lettere, cancella, cambio direzione. Evita suggerimenti e correzione automatica della tastiera Samsung e non copre la griglia.
- **Telefono** [D]: griglia in alto, barra della definizione, tastiera in basso; elenco completo in un pannello. Fino a 11 colonne senza zoom; oltre serve lo zoom.
- **Tablet** [D]: griglia da un lato, due colonne di definizioni dall'altro; in verticale, definizioni sotto.

### Scrittura con S Pen (Tab S9 e S26 Ultra)

- La scrittura nei campi di testo [funziona da Android 14](https://developer.android.com/develop/ui/compose/touch-input/stylus-input/stylus-input-in-text-fields) [V], ma è pensata per righe di testo, non per una lettera per casella.
- [ML Kit](https://developers.google.com/ml-kit/vision/digital-ink-recognition/android) riconosce la scrittura sul dispositivo, [italiano incluso](https://developers.google.com/ml-kit/vision/digital-ink-recognition/base-models). Il modello pesa circa 20 MB e **va scaricato una volta da internet**: poi funziona offline. [V, tramite ricerca]
- Non ho trovato dati sulla precisione con lettere singole: serve una prova sul tuo tablet.

## 8. Il generatore dell'app, misurato (tappa 6, 31 dicembre 2026)

Il punto 4 usava il risolutore del progetto web. Quello dell'app sceglie prima dove mettere le caselle nere, con una ricerca che tiene d'occhio le parole di 2 lettere, e poi riempie. Solo archivio web, 7.976 risposte, su questo computer; 100 schemi per ogni formato e livello.

| Formato | Nere | Parole | Di 2 lettere | Tempo mediano | Nel 95% dei casi |
|---|---|---|---|---|---|
| 9×9 | 17% | 33-34 | 10,4-11,2% | 15 ms | meno di 50 ms |
| 11×11 | 17% | 47-48 | 11,5-11,9% | 20-65 ms | meno di 200 ms |
| 13×13 | 17,5% | 63-66 | 10,9-11,2% | 50-160 ms | 200-510 ms |

L'obiettivo del 12,5% si raggiunge **già senza il CSV**: nel punto 4 erano il 26-28%, in 2,5 secondi. Anche il Facile 13×13 riesce sempre, con l'87% di definizioni del suo livello.

**Il limite sono le ripetizioni.** Quante parole di un 13×13 sono già uscite nei 20 precedenti, e come cambia aggiungendo le parole più usate del CSV:

| Parole aggiunte | Facile | Medio | Difficile |
|---|---|---|---|
| 0 | 54% | 42% | 37% |
| 500 | 43% | 34% | 32% |
| 1.000 | 36% | 30% | 28% |
| 2.000 | 33% | 24% | 24% |
| 2.000, solo di 3-5 lettere | 29% | 22% | 21% |
| 5.000 | 22% | 17% | 17% |
| 10.000 | 18% | 13% | 12% |

Le prime 2.000 parole, se corte, danno circa il 65-70% del vantaggio di 10.000. Senza aggiunte, nel Facile si ripete il 73% delle parole di 2 lettere, l'82% di quelle di 3, il 49% di quelle di 4 e il 18% delle più lunghe. Le **definizioni** invece si ripetono poco, il 1-2%, perché ogni parola ne ha più di una.

**Parole inglesi (fino alla 0.6.0).** Con definizioni tutte della materia inglese (WHO, TEN) erano una su sei, perché molte sono corte. Ne partecipa a ogni schema una su dieci, estratta a caso: in media diventano una o due per 13×13. Dalla 0.7.0 non ci sono più.

## 9. Senza parole inglesi e con il primo lotto del CSV (tappa 7, 31 dicembre 2026)

Archivio della 0.7.0: 8.011 parole, di cui 623 dal CSV. 60 schemi di fila per ogni formato e livello, ognuno con i 20 precedenti come "recenti"; tempi su questo computer, con tre prove in parallelo.

| Formato e livello | Parole già uscite nei 20 precedenti, senza e con il lotto | Tempo mediano, senza e con | Parole dal CSV |
|---|---|---|---|
| 9×9 Facile | 38% → 28% | 23 → 11 ms | 29% |
| 9×9 Medio | 30% → 21% | 11 → 9 ms | 26% |
| 9×9 Difficile | 25% → 15% | 11 → 9 ms | 27% |
| 11×11 Facile | 45% → 34% | 72 → 20 ms | 23% |
| 11×11 Medio | 38% → 29% | 24 → 19 ms | 21% |
| 11×11 Difficile | 31% → 23% | 27 → 17 ms | 22% |
| 13×13 Facile | 54% → 43% | 124 → 47 ms | 22% |
| 13×13 Medio | 44% → 35% | 108 → 60 ms | 22% |
| 13×13 Difficile | 40% → 31% | 48 → 31 ms | 22% |

Le parole di 2 lettere restano tra il 10,1 e l'11,3%. Le definizioni ripetute sono al massimo l'1%.

## 10. Con il secondo lotto del CSV (31 dicembre 2026)

Archivio della 0.7.2: 8.709 parole, di cui 1.322 dal CSV. 120 schemi per caso (due serie da 60), ognuno con i 20 precedenti come "recenti"; tempi su questo computer, con tre prove in parallelo.

| Formato e livello | Parole già uscite nei 20 precedenti, con il lotto 01 e con i lotti 01 e 02 | Tempo mediano | Parole dal CSV |
|---|---|---|---|
| 9×9 Facile | 25% → 21% | 13 → 10 ms | 36% |
| 9×9 Medio | 23% → 19% | 17 → 10 ms | 35% |
| 9×9 Difficile | 16% → 13% | 16 → 13 ms | 35% |
| 11×11 Facile | 35% → 30% | 18 → 15 ms | 31% |
| 11×11 Medio | 30% → 25% | 19 → 18 ms | 30% |
| 11×11 Difficile | 24% → 19% | 17 → 16 ms | 31% |
| 13×13 Facile | 43% → 38% | 36 → 29 ms | 30% |
| 13×13 Medio | 37% → 31% | 70 → 45 ms | 30% |
| 13×13 Difficile | 32% → 27% | 31 → 29 ms | 29% |

Il secondo lotto toglie da 3 a 6 punti, il primo ne toglieva circa 10. Le parole di 2 lettere restano tra il 9,7 e l'11,2%; le definizioni ripetute sono al massimo l'1,3%.

## 11. Con il terzo lotto del CSV (31 dicembre 2026)

Archivio della 0.7.3: 9.428 parole, di cui 2.041 dal CSV. Stessa prova del punto 10.

| Formato e livello | Parole già uscite nei 20 precedenti, con i lotti 01 e 02 e con tutti e tre | Tempo mediano | Parole dal CSV |
|---|---|---|---|
| 9×9 Facile | 21% → 19% | 12 → 13 ms | 40% |
| 9×9 Medio | 19% → 17% | 11 → 15 ms | 39% |
| 9×9 Difficile | 13% → 12% | 10 → 10 ms | 40% |
| 11×11 Facile | 30% → 27% | 18 → 21 ms | 34% |
| 11×11 Medio | 25% → 21% | 21 → 20 ms | 34% |
| 11×11 Difficile | 19% → 18% | 17 → 17 ms | 36% |
| 13×13 Facile | 38% → 36% | 35 → 33 ms | 33% |
| 13×13 Medio | 31% → 30% | 50 → 84 ms | 33% |
| 13×13 Difficile | 27% → 24% | 30 → 35 ms | 34% |

Il terzo lotto toglie da 1 a 4 punti: ogni lotto rende meno del precedente (circa 10, poi da 3 a 6). Dall'inizio della tappa 7 il 13×13 Facile è passato dal 54 al 36% e il 9×9 Difficile dal 25 al 12%. Il 13×13 Medio è più lento, 84 ms invece di 50: resta impercettibile. Le parole di 2 lettere sono tra il 9,3 e il 10,7%, le definizioni ripetute al massimo l'1,5%.

## 12. Qualità degli schemi e tempi (31 dicembre 2026)

Archivio della 0.8.0, uguale a quello della 0.7.3. 100 schemi per formato e livello, uno alla volta, su un computer.

| Formato e livello | Tempo mediano | 95 su 100 entro | Il più lento | Nere | Parole di 2 lettere | Parole per schema |
|---|---|---|---|---|---|---|
| 9×9 Facile | 11 ms | 16 ms | 20 ms | 17,0% | 9,9% | 33 |
| 9×9 Medio | 11 ms | 19 ms | 32 ms | 16,9% | 9,8% | 32 |
| 9×9 Difficile | 10 ms | 16 ms | 18 ms | 16,9% | 9,8% | 32 |
| 11×11 Facile | 17 ms | 48 ms | 77 ms | 17,0% | 10,8% | 47 |
| 11×11 Medio | 19 ms | 82 ms | 119 ms | 16,8% | 9,3% | 46 |
| 11×11 Difficile | 16 ms | 49 ms | 72 ms | 16,9% | 9,5% | 46 |
| 13×13 Facile | 31 ms | 108 ms | 180 ms | 17,5% | 10,6% | 64 |
| 13×13 Medio | 83 ms | 268 ms | 414 ms | 17,5% | 9,5% | 62 |
| 13×13 Difficile | 39 ms | 126 ms | 230 ms | 17,5% | 9,7% | 62 |

- La riserva di schemi non serve: anche un telefono dieci volte più lento resterebbe sotto i 5 secondi del criterio W6.
- Quasi ogni parola uscita ha almeno una definizione di riserva: l'aiuto "altra definizione" è disponibile quasi sempre.

## 13. Con il CSV pulito dall'utente (1° gennaio 2027)

Archivio della 1.3.0: 58.960 parole, 110.275 definizioni. 60 schemi per formato e livello, ognuno con i 20 precedenti come "recenti"; tempi su questo computer, con tre prove in parallelo. Prima = 1.2.0.

| Formato e livello | Parole già uscite nei 20 precedenti | Definizioni di un altro livello | Tempo mediano | 95 su 100 entro |
|---|---|---|---|---|
| 9×9 Facile | 17% → 10% | 8% → 10% | 8 → 58 ms | 15 → 146 ms |
| 9×9 Medio | 15% → 6% | 6% → 11% | 11 → 52 ms | 28 → 170 ms |
| 9×9 Difficile | 12% → 6% | 7% → 12% | 8 → 47 ms | 21 → 140 ms |
| 11×11 Facile | 24% → 11% | 11% → 11% | 55 → 90 ms | 133 → 296 ms |
| 11×11 Medio | 20% → 8% | 9% → 14% | 40 → 74 ms | 188 → 253 ms |
| 11×11 Difficile | 16% → 7% | 10% → 18% | 30 → 67 ms | 78 → 186 ms |
| 13×13 Facile | 32% → 15% | 14% → 14% | 55 → 96 ms | 141 → 311 ms |
| 13×13 Medio | 26% → 11% | 11% → 17% | 72 → 110 ms | 299 → 482 ms |
| 13×13 Difficile | 22% → 11% | 13% → 20% | 36 → 63 ms | 153 → 276 ms |

- Nessuno dei 540 schemi supera il 30% di definizioni di un altro livello.
- Nel Facile le parole note a tutti sono il 56-67%, prima il 51-55%.
- Negli schemi una parola su cinque non ha una definizione di riserva (19-25%); prima ne avevano tutte. Nell'archivio ne hanno una sola 36.990 parole su 58.960, soprattutto le lunghe: il 40% di quelle di 3 lettere, l'80% di quelle di 10. Le definizioni ripetute sono l'1-3%.
- Le definizioni d'ingegno sono il 2-4% di quelle del Difficile: nelle parole nuove ce ne sono solo 637.

**Crucipuzzle.** 128 griglie per misura e livello. Le parole rare sono il 14-17%, prima il 18-20%. Le parole diverse in 128 griglie 12×12 sono il 90%, prima il 73%. Il tempo mediano resta sotto i 12 ms.

| Estremo | Parole in più riconosciute | Parole comuni non riconosciute |
|---|---|---|
| 8×8 | 6,8 → 13,1 | 2,1 → 0,7 |
| 10×10 | 13,6 → 26,0 | 3,8 → 1,6 |
| 12×12 | 22,1 → 42,1 | 6,3 → 2,7 |

Quelle che mancano ancora sono quasi tutte verbi coniugati: APRE, SONO, TRAE, CADE.

**Archivio.** Il testo passa da 1,4 a 4,2 MB, la lettura da 12 a 37 ms su questo computer. In memoria occupa 36 MB.

## Dubbi aperti

1. Da dove viene il CSV e come vuoi usarlo: definizioni, solo parole, o niente?
2. Formati preferiti: 11×11 per il telefono e 13×13 o 15×11 per il tablet?
3. Accetti le parole di 2 lettere, limitandole, o le vuoi quasi assenti?
4. S Pen nella prima versione o rimandata dopo una prova?
