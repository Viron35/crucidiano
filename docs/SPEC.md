# Crucidiano: specifica della prima versione

Versione del 30 dicembre 2026, approvata il 30 dicembre 2026. Le scelte vengono da [decisioni.md](decisioni.md); i dati da [research/](research/sintesi.md). L'ordine di lavoro è in [PIANO.md](PIANO.md).

Il segno **◆** indica un dettaglio proposto in questa specifica e non ancora deciso da te. Sono raccolti nell'[ultima sezione](#11-proposte-da-confermare).

## 1. Cosa fa e cosa non fa

**Nella prima versione**
- Tre giochi indipendenti: parole crociate, crucipuzzle, sudoku. Schemi creati sul momento, sul dispositivo.
- Fino a 5 partite aperte per gioco, salvate a ogni mossa.
- Aiuti graduali, verifica degli errori, annulla e ripeti senza limiti.
- Statistiche, esportazione e importazione su file.
- Disposizioni dedicate a telefono verticale, tablet verticale e tablet orizzontale.
- Penna blu, nera o rossa. Inversione per mancini.
- Aggiornamento dall'app, a richiesta.

**Fuori dalla prima versione, possibili dopo**: scrittura a mano con S Pen, sudoku diagonale, parole crociate per materia.

**Esclusi**: rete per giocare, controlli automatici degli aggiornamenti, account, pubblicità, acquisti, raccolta dati, notifiche, suoni, tema scuro, contenuti legati alla data, livelli da sbloccare, altri dispositivi oltre ai cinque indicati, uso completo con lettore di schermo.

**Dispositivi**: Galaxy S24, S25, S26 (360 × 780 dp stimati), S26 Ultra (384 × 832), Tab S9 (753 × 1205). Android 16 o successivo.

## 2. Schermate

| Schermata | Contenuto |
|---|---|
| **Prima pagina** | Testata, articolo di apertura per le parole crociate, due colonne per crucipuzzle e sudoku, piede con Cronologia, Statistiche e Impostazioni |
| **Nuova partita** | Le scelte del gioco (sotto), con l'ultima combinazione già selezionata, e il pulsante "Inizia" |
| **Partite aperte** | Fino a 5 partite di un gioco: miniatura, formato, livello, percentuale. Riprendi o chiudi |
| **Partita** | Griglia, comandi, tastiera o tastierino. Cambia con il gioco |
| **Definizioni** | Solo telefono e solo parole crociate: elenco completo, sale dal basso |
| **Come si gioca** | La guida del gioco in corso, dal pulsante (?) accanto al menu: regole, comandi e i tre o quattro livelli, con evidenziato quello della partita |
| **Cronologia** | Le partite finite, dall'ultima, raggruppate per giorno, con il filtro Tutte, Crociate, Crucipuzzle, Sudoku. Ogni riga: gioco, tema, formato, livello, aiuti, parole fuori elenco e tempo; all'Estremo anche quante parole trovate ("19 su 24") |
| **Partita finita** | Dalla cronologia: griglia, giorno e ora, tempo e aiuti; con le definizioni nelle parole crociate, chiave e parole nel crucipuzzle. Non si gioca |
| **Statistiche** | Una sezione per gioco |
| **Quali tenere?** | Solo importando, se per un gioco le aperte diventano più di cinque |
| **Impostazioni** | Vedi 2.3 |
| **Definizioni segnalate** | Dalle impostazioni: risposta, definizione e "Riammetti" |
| **Informazioni** | Versione, licenze dei caratteri, tempi delle ultime creazioni di schemi |

Scelte di "Nuova partita": parole crociate = formato e livello; crucipuzzle = tema, misura e livello; sudoku = livello.

### 2.1 Navigazione

- Dalla prima pagina, **Riprendi** apre la partita di quel gioco giocata per ultima (aprirla e basta non conta); **Nuova** apre le scelte; "Altre due aperte" apre l'elenco.
- Se non ci sono partite aperte, Riprendi non compare. Con 5 partite aperte, Nuova chiede prima quale chiudere.
- Dalla partita, Indietro torna alla prima pagina senza chiedere nulla: è già tutto salvato.
- A fine partita, sulla stessa schermata: timbro "Risolto" ("Consegnato" all'Estremo, se manca qualche parola), tempo, aiuti usati, "Nuova" (stesse scelte) e "Prima pagina".
- "Partite aperte" mostra la griglia in piccolo con ciò che è già scritto. Se serve a fare posto a una partita nuova, dopo la chiusura si passa alle scelte.
- Dalla cronologia una riga con la freccia riapre la partita finita ([esempio approvato](design/bozza-cronologia.jpg)). Nel cruciverba si toccano caselle e definizioni, per rileggerle. Le partite finite prima della 0.8.2 compaiono senza freccia, perché allora lo schema non si conservava.
- Mentre lo schema si crea compare "Sto componendo lo schema", con "Annulla" se dura più di un secondo.

- La guida si apre solo con il suo pulsante, mai da sola, e mentre la si legge il tempo è fermo. Sul telefono occupa quasi tutto lo schermo; sul tablet è a due colonne ([esempi](design/guida-crucipuzzle.jpg)).

### 2.2 Disposizione

Riferimenti visivi: [telefono](design/telefono.jpg), [tablet](design/tablet.jpg).

| | Telefono, verticale | Tablet, verticale | Tablet, orizzontale |
|---|---|---|---|
| Prima pagina | apertura sopra, due colonne sotto | come il telefono, più ampia | tre colonne, l'apertura più larga |
| Parole crociate | griglia, barra, comandi, tastiera | griglia, barra, due elenchi, tastiera | griglia e tastiera da un lato, barra e due elenchi dall'altro |
| Crucipuzzle | griglia, chiave, elenco | griglia, chiave, elenco a più colonne | griglia da un lato, chiave ed elenco dall'altro |
| Sudoku | griglia, comandi, tastierino a due file | griglia, comandi, tastierino | griglia da un lato, comandi, tastierino 3×3 e spiegazione dell'aiuto dall'altro |

- La disposizione dipende dallo spazio: sotto 600 dp di larghezza è "telefono"; sopra, conta se la finestra è più alta o più larga.
- La prima pagina sta tutta nello schermo, anche con cinque partite per gioco e le barre di Android: sul telefono "Riprendi" e "Nuova" sono affiancati e un po' più bassi, sul tablet si stringono le figure se lo schermo è basso. Scorre solo con il carattere di sistema ingrandito. Sul telefono le figure di crucipuzzle e sudoku prendono lo spazio che avanza: da 90 a 110 dp, poco meno di quella delle parole crociate.
- Sopra il titolo di una partita aperta: formato e livello nelle parole crociate, tema e livello nel crucipuzzle, livello nel sudoku.
- "Altre due aperte" sta sopra i pulsanti; nelle parole crociate, sul telefono, sotto il testo. È un collegamento: quando si tocca non mostra nessun riquadro.
- Il telefono resta in verticale ◆. Il tablet ruota liberamente e la partita resta identica: casella selezionata, zoom, pannelli.
- **Comandi** (annulla, ripeti, verifica, aiuto): sul telefono stanno tra la griglia e la tastiera, vicini al pollice ([bozza](design/comandi.jpg)). Nella prima bozza quello spazio era vuoto e Aiuto stava in alto ◆. Nelle parole crociate sul telefono si aggiunge "Elenco"; sul tablet orizzontale stanno sotto i due elenchi.
- **Penna o matita**, nel sudoku: due pulsanti affiancati sopra il tastierino, ognuno scritto con il suo strumento; quello attivo ha il bordo spesso. Nel tastierino il decimo tasto è "Canc".
- **Fine partita**: la griglia resta ferma; timbro, tempo e pulsanti prendono il posto di comandi e tastierino.
- **Se lo spazio non basta** (carattere di sistema ingrandito, definizione lunga) si riduce prima il vuoto, poi la griglia. Comandi e tasti restano alti 48 dp. Se nell'intestazione il livello non ci sta accanto al cronometro, non si vede.
- **Mano invertita**: sul tablet orizzontale i due lati si scambiano; sul telefono e sul tablet verticale si specchiano l'ordine dei comandi, Penna e Matita, il tasto Canc.
- **Aiuto aperto**: sul telefono e sul tablet verticale la spiegazione prende il posto di comandi e tastierino, così la griglia resta ferma e intera; si chiude con "Chiudi", con Indietro o toccando la griglia. Sul tablet orizzontale ha un posto suo sopra i comandi, che restano usabili.

### 2.3 Impostazioni

Colore della penna; mano destra o sinistra; cronometro visibile (spento); vibrazione (accesa); animazioni (accese); errori segnalati subito nelle parole crociate e nel sudoku (spento); zona evidenziata e cifre uguali nel sudoku (accese, separate); definizioni segnalate; copia delle partite (salva in un file, condividi, importa da un file, data dell'ultimo file preparato); cerca aggiornamenti; informazioni.

Le impostazioni valgono per il dispositivo e non si esportano.

**Cerca aggiornamenti**: un tocco legge l'ultima versione pubblicata su GitHub e, se è più recente, la scarica, la controlla (dimensione e impronta) e apre l'installazione di Android, che chiede conferma. La prima volta Android chiede anche il permesso di installare app da Crucidiano. Se manca la rete, la chiave non vale più o il file è rovinato, un messaggio dice quale dei tre. Uscire dalla pagina interrompe tutto.

## 3. Regole comuni ai tre giochi

- **Salvataggio** a ogni mossa. Si salvano anche note, annullamenti, tempo, casella selezionata e aiuti già ricevuti.
- **La partita contiene tutto il suo schema**: aggiornare l'app o l'archivio non la cambia.
- **Annulla e ripeti** senza limiti, anche dopo la riapertura. Un comando che cambia più caselle (per esempio "Riempi le note") si annulla in una volta. Gli aiuti non si annullano e restano contati.
- **Penna e matita**: nelle parole crociate la matita scrive lettere incerte, grigie; nel sudoku scrive le note.
- **Verifica**: segna con un tratto diagonale le caselle sbagliate, mai quelle vuote. Il segno sparisce quando la casella cambia. Le caselle giuste non si bloccano.
- **Aiuti**: ciò che scrive l'app compare in carattere da stampa e non si modifica.
- **Griglia piena ma sbagliata**: l'app avvisa che c'è almeno un errore, senza dire dove ◆.
- **Mostra soluzione**, nel menu e con conferma: chiude la partita, che non entra nelle statistiche ◆. All'Estremo non c'è.
- **Tempo**: scorre solo con la partita in primo piano. Durante la partita lo schermo resta acceso; dopo 5 minuti senza tocchi può spegnersi e il tempo si ferma ◆.
- **Vibrazione**: parola trovata, cifra in conflitto, partita finita.

**Casi limite**
- Chiusura forzata, batteria scarica o rotazione: si riparte dall'ultima mossa.
- Creazione dello schema interrotta: nessuna partita vuota nell'elenco.
- Schermo diviso e finestre piccole: sul tablet si gioca anche in mezza finestra. Su mezzo telefono la griglia diventa troppo piccola, ma la partita resta.
- Memoria piena: avviso visibile, la partita prosegue e il salvataggio si ritenta alla mossa successiva.
- Partita illeggibile per un errore: le altre si aprono comunque; quella viene conservata e segnalata, mai cancellata da sola.

## 4. Parole crociate

**Schema**
- Formati 9×9, 11×11, 13×13. Caselle nere simmetriche rispetto al centro, nessun blocco nero 2×2, tutte le bianche collegate.
- Ogni sequenza di almeno 2 caselle bianche è una parola dell'archivio. Ogni casella bianca appartiene ad almeno una parola.
- Nessuna parola ripetuta, né due parole di almeno 4 lettere uguali tranne l'ultima (GATTO e GATTI).
- Accenti, spazi e apostrofi si tolgono: CITTÀ diventa CITTA.
- Qualità: in uno schema al massimo il 22% di nere e il 20% di parole di 2 lettere. In media le parole di 2 lettere sono tra il 10 e il 12% ([misure](research/parole-crociate.md), punto 8).
- Due parole rare non si incrociano.
- Gli inglesismi usati in italiano entrano (WEEKEND, LEADER); le parole che si capiscono solo sapendo l'inglese no (LOST, RAIN).

**Livelli**

| Livello | Parole | Definizioni |
|---|---|---|
| Facile | comuni e abbastanza note, di più quelle che conoscono tutti | facili, o medie |
| Medio | comuni e abbastanza note, poche rare | medie, o facili |
| Difficile | tutte | difficili, o medie; prima quelle d'ingegno |

Il secondo livello serve quando la parola non ha una definizione del primo, o l'ha già mostrata di recente: al massimo per il 30% dello schema. Una parola senza né l'una né l'altra non entra. Le definizioni d'ingegno giocano con le parole; le altre difficili chiedono una conoscenza.

**Definizioni**: una per parola, mai due uguali nello stesso schema; si evitano quelle uscite nelle ultime 20 partite finché ce ne sono altre; mai quelle segnalate. Se la risposta ha più parole si aggiunge "(2 parole)".

**Gioco**
- Tocco su una casella: la seleziona. Secondo tocco, o tocco sulla barra: cambia direzione, se la casella ha due parole.
- Dopo una lettera il cursore va alla prossima casella vuota della parola; arrivato in fondo ricomincia dall'inizio e, se non ce ne sono, resta dov'è.
- Cancella svuota la casella; se è già vuota, torna indietro e svuota la precedente.
- Le frecce della barra passano alla parola precedente o successiva, prima tutte le orizzontali e poi le verticali.
- Negli elenchi le parole complete sono barrate; toccare una definizione porta alla parola, alla sua prima casella vuota.
- Sul telefono l'elenco si apre con "Elenco" o trascinando la barra verso l'alto.
- 13×13 sul telefono: griglia intera, ingrandibile con due dita fino a caselle di 48 dp; con un dito si sposta e la vista segue la parola corrente. Nel menu ci sono anche "Ingrandisci la griglia" e "Griglia intera", solo se le caselle sono sotto i 30 dp.

**Verifica** e **Aiuto** trasformano la fila dei comandi nelle loro scelte, con "Chiudi": griglia e definizione restano in vista. Dopo la scelta, "Chiudi", Indietro o una lettera tornano i comandi. Le scelte che non cambierebbero niente sono spente.

- **Verifica**: casella, parola, tutto. Poi una riga dice quante lettere sono sbagliate. Non conta come aiuto.
- **Aiuti**: altra definizione (la barra mostra la nuova, l'elenco le mostra tutte; spenta se non ce ne sono: negli schemi capita a una parola su cinque), lettera, parola. Ognuno conta uno, la parola intera compresa.
- **Segnala**: tenendo premuta la definizione, o dal menu; chiede conferma. La definizione non esce più nelle partite nuove; in quella corrente viene sostituita e, se non ce n'è un'altra, resta. Non conta come aiuto. Una parola con tutte le definizioni segnalate non esce più. Le segnalazioni si vedono e si annullano dalle impostazioni ◆.

**Fine**: tutte le lettere giuste. Le lettere a matita diventano a penna.

## 5. Crucipuzzle

**Schema**
- Misure 8×8, 10×10, 12×12: circa 12, 15 e 23 parole.
- Temi: Arte, Cinema, Civica, Cucina, Cultura, Geografia, Letteratura, Matematica, Mitologia, Musica, Natura, Scienze, Sport, Storia, Tecnologia. In più "Misto" (tutte le parole con una materia, anche «generale») e "A sorpresa" (uno dei quindici, a caso).
- Parole di almeno 3 lettere, con una materia. Tra due che entrano nello stesso posto vince quasi sempre la più conosciuta; se lo sono allo stesso modo, prima il sostantivo, poi il nome proprio, l'aggettivo e il verbo. Nessuna è contenuta in un'altra; ognuna compare una sola volta, contando tutte le 8 direzioni. Palindrome escluse.
- Le lettere non coperte, lette da sinistra a destra e dall'alto in basso, formano la chiave.
- Chiave: una parola di 4-10 lettere con la sua definizione nella 8×8; una frase di 12-25 lettere con un indizio ("Proverbio", "Titolo di romanzo") nelle altre.
- Se in una direzione qualsiasi si legge una parola dell'elenco vietato, lo schema si scarta. Fa eccezione quella chiusa dentro una parola da trovare, come "pene" in PENELOPE.
- Le ultime 150 chiavi uscite non si ripetono.

| Livello | Direzioni |
|---|---|
| Facile | verso destra, verso il basso |
| Medio | anche le due diagonali verso destra |
| Difficile | tutte e 8 |
| Estremo | tutte e 8, senza elenco: regole in fondo a questo punto |

**Gioco**
- Trascinamento dalla prima all'ultima lettera o viceversa, agganciato alla direzione più vicina; oppure due tocchi. La parola in corso si legge sopra la griglia; da fermo, lì c'è a che punto si è.
- **Fuori elenco**: una parola di almeno 4 lettere che l'app conosce ma che non è in elenco si segna con un ovale verde, un po' più stretto; sopra la griglia si legge "CANOA: non era in elenco" fino al tocco successivo, e la parola si aggiunge in fondo all'elenco, dopo "Fuori elenco". Non vale una parola contenuta in una dell'elenco. Se si legge nei due versi (ROMA, AMOR) vale quello del dito. Non serve per finire, non è un aiuto, e l'app non dice quante ne restano ([esempio approvato](design/bozza-fuori-elenco.jpg)).
- Le parole conosciute sono tutte quelle dell'archivio, anche delle parole crociate, senza quelle con spazi o apostrofi.
- Le parole dell'elenco sono in maiuscolo, con accenti e spazi, in ordine alfabetico e su più colonne che scorrono se non ci stanno.
- Annulla e Ripeti non ci sono: sulla griglia restano solo parole vere.
- Parola giusta: ovale regolare del colore della penna, vibrazione, voce barrata. Selezione sbagliata: il tratto svanisce, senza penalità.
- **Chiave**: caselle vuote raggruppate per parola, su una o due righe. Toccandole compare la tastiera al posto dell'elenco; sul tablet orizzontale stanno insieme. Si può scrivere in qualsiasi momento. "Elenco" o Indietro chiudono la tastiera.
- Dopo una lettera si passa alla prossima casella vuota; se più avanti sono tutte piene, a quella accanto. Canc svuota la casella; se è già vuota, torna indietro e svuota la precedente.
- Trovata l'ultima parola, le lettere rimaste si evidenziano.
- La percentuale conta la chiave come una parola in più: arriva a 100 solo a partita finita.

**Aiuti**: scelta una parola dall'elenco, prima il cerchio sulla lettera iniziale, poi la parola intera. Aprire l'aiuto non costa; i due gradini sulla stessa parola contano come uno. Le parole segnate dall'app hanno l'ovale grigio.
**Fine**: tutte le parole trovate **e** chiave corretta, in qualsiasi ordine. Se la chiave è piena ma sbagliata, l'app lo dice.
**Gesto Indietro**: con la navigazione a gesti, trascinare dal bordo vuol dire Indietro. Android lascia escludere solo 200 dp di altezza, meno della griglia, a meno di nascondere la barra di navigazione: durante la partita quindi la barra è nascosta e torna con una passata dal bordo. Per uscire servono due passate, oppure la freccia in alto. La prima volta Android mostra un suo avviso sullo schermo intero, da confermare con un tocco. Con i tre pulsanti non cambia nulla.

**Livello Estremo** (dalla 1.2.0, [esempi approvati](design/bozza-estremo.jpg)): le parole non si sanno, più se ne trovano e meglio è.
- Le parole da trovare sono singole, di almeno 4 lettere e conosciute (notorietà 1 o 2), perché si possano indovinare. In media sono 12, 16 e 24. Le chiavi sono quelle del Difficile.
- Sopra la griglia si legge quante sono: "Undici parole su ventiquattro". Sotto, al posto dell'elenco, si scrivono a penna quelle trovate, nell'ordine in cui si trovano; dopo "In più" le parole vere non previste, in verde. Una parola vera contenuta in una da trovare non dà risposta, come negli altri livelli.
- Al posto delle caselle della chiave c'è "Si svela solo se le trovi tutte". Trovata l'ultima parola la partita finisce da sola, la chiave si illumina e il timbro è "Risolto".
- **Consegna**, con conferma e solo con almeno una parola trovata: la partita finisce, le parole mancanti si cerchiano in grigio e si leggono per nome, il timbro è "Consegnato". L'app non svela la chiave; le lettere mai coperte però restano lì, e chi vuole la ricava.
- **Aiuto**: cerchia la prima lettera di una parola mancante a caso, senza dire quale. Ogni cerchio conta come un aiuto.
- "Mostra soluzione" non c'è, perché svelerebbe la chiave: per vedere le parole si consegna.

## 6. Sudoku

**Schema**
- Classico 9×9, soluzione unica, caselle date simmetriche rispetto al centro.
- Il livello è la tecnica più difficile necessaria, calcolata dal risolutore. Nessun livello richiede tentativi.

| Livello | Tecniche ammesse | Richiede almeno | Caselle date (indicative) |
|---|---|---|---|
| Facile | ultima casella libera, singolo nascosto nel riquadro | - | 36-42 |
| Medio | + singolo nascosto in riga o colonna, singolo nudo | una delle nuove | 30-35 |
| Difficile | + candidati bloccati, coppie nude e nascoste | una delle nuove | 26-30 |
| Esperto | + terne, quaterne, X-Wing, Swordfish, Skyscraper, XY-Wing | una delle nuove | 23-28 |

**Gioco**
- Casella e poi cifra. In alternativa, pressione lunga su una cifra: resta attiva e ogni casella toccata la riceve; si rilascia toccandola di nuovo.
- Con la matita attiva, le cifre diventano note. Una cifra a penna cancella le note della casella e quelle uguali in riga, colonna e riquadro; Annulla le ripristina.
- "Riempi le note", nel menu: scrive tutti i candidati possibili nelle caselle vuote.
- Ogni tasto mostra quante cifre mancano. A zero si attenua ma resta usabile, perché una di quelle scritte potrebbe essere sbagliata.
- **Conflitto** (stessa cifra in riga, colonna o riquadro): sottolineatura ondulata sotto entrambe, subito.

**Aiuti**, tre gradini: dove guardare (zona evidenziata), perché (nome della tecnica e spiegazione), mossa.
- Se c'è un errore, l'aiuto lo dice prima di tutto e propone la verifica.
- I tre gradini della stessa mossa contano come un aiuto solo. Verifica non conta come aiuto.
- Si basa sui candidati calcolati dall'app, non sulle note del giocatore. Al secondo gradino li mostra nelle caselle del ragionamento, con quelli da escludere barrati; se la mossa è una cifra da scrivere, spiega senza indicare la casella.
- Se la mossa elimina candidati invece di scrivere una cifra, l'app aggiorna le note delle caselle coinvolte e **ricorda l'eliminazione**: altrimenti riproporrebbe sempre lo stesso aiuto.

**Fine**: griglia piena e corretta.

## 7. Statistiche, esportazione, importazione

**Statistiche**, per gioco e livello: partite finite, tempo medio, tempo migliore, aiuti usati. Per parole crociate e crucipuzzle anche per formato, perché un 9×9 e un 13×13 non hanno tempi confrontabili ◆. Le partite finite si registrano dalla prima tappa giocabile. Compaiono solo le righe con almeno una partita. Il livello Estremo ha una tabella sua, con partite finite, quante volte si sono trovate tutte le parole, record di parole ("19 su 24") e aiuti; i suoi tempi non contano, perché si può consegnare subito. I pulsanti stanno nel piede della prima pagina, quelli dei file nelle impostazioni.

**Esportazione**: un solo file, `crucidiano-2026-12-30.json`, da salvare o condividere (per esempio con Quick Share). Contiene partite aperte, partite concluse e segnalazioni.

È un JSON con un'impronta SHA-256, che fa riconoscere un file troncato o modificato, e la versione dell'app che lo ha scritto:

```json
{"app":"crucidiano","v":1,"versione":900,"impronta":"…","dati":{"partite":[…],"conclusioni":[…],"segnalazioni":[…]}}
```

**Importazione**, regole di unione:

| Caso | Risultato |
|---|---|
| Partita presente solo nel file | si aggiunge |
| Presente in entrambi | resta la versione giocata più di recente |
| Finita su un dispositivo, aperta sull'altro | è finita |
| Chiusa su un dispositivo e continuata dopo sull'altro | resta aperta |
| Stessa partita finita in entrambi | conta una volta sola, la prima; se solo una si può rivedere, quella |
| Più di 5 aperte per un gioco | scegli quali tenere prima di confermare: le altre, se sono di qui, si chiudono; se sono del file, non si aggiungono |
| Definizioni segnalate | si sommano |
| File danneggiato o estraneo | nessuna modifica, messaggio chiaro |
| File di una versione più recente | nessuna modifica, invito ad aggiornare l'app |

L'importazione avviene tutta insieme o per niente. Importare due volte lo stesso file non cambia nulla, e scambiandosi i file due dispositivi finiscono con le stesse partite. "Giocata" vuol dire con almeno un tocco: riaprire una partita per guardarla non la fa vincere su quella più avanti.

## 8. Architettura

Una sola app, senza server. Tre moduli:

| Modulo | Contenuto | Dipende da |
|---|---|---|
| `motori` | Kotlin puro, senza Android: regole, generatori, risolutori, mosse e annulla | - |
| `app` | Compose, ViewModel, salvataggi, unione delle importazioni, impostazioni | `motori` |
| `strumenti` | Programma da riga di comando: controlla i contenuti e crea l'archivio per l'app | `motori` |

```
tocco → ViewModel → motori: nuovo stato = applica(stato, mossa) → schermo
                          └→ salvataggio in coda, sempre l'ultimo stato
```

- Lo stato di una partita è immutabile; ogni mossa ne produce uno nuovo con una funzione pura.
- I generatori ricevono il generatore di numeri casuali dall'esterno: stesso seme, stesso schema. Girano fuori dal thread principale e si possono interrompere.
- Il salvataggio parte a ogni mossa e si completa comunque quando l'app va in secondo piano.
- Ogni griglia è un solo disegno (Canvas), con la parte fissa memorizzata.
- Dipendenze collegate a mano, senza librerie dedicate.
- **Riserva di schemi**: solo se le misure sui dispositivi superano i tempi del punto 10, l'app prepara in anticipo uno schema per le combinazioni usate più di recente.

**Librerie** (versioni stabili verificate il 30 dicembre 2026, da fissare nel catalogo Gradle): Kotlin 2.4.21, Android Gradle Plugin 9.5.3, Compose BOM 2026.12.00, Navigation 3 1.2.2, Room 2.8.5, DataStore 1.3.0, kotlinx.serialization 1.13.0, coroutines 1.11.0. Per i test: JUnit, Robolectric 4.18.1 e Roborazzi 1.85.0, che fotografano le schermate senza emulatore. Provati nella tappa 1: funzionano con AGP 9.5 e Android 17.

**Compilazione**: `minSdk` 36, `targetSdk` 37, `compileSdk` 37.1 (lo richiede Compose), JDK 21. Test e controlli si eseguono prima di ogni invio; per ogni versione nuova GitHub Actions compila l'APK, lo prova sull'emulatore, lo firma e lo pubblica tra le Release della repo privata.

**Rete**: la usa un file solo, `Aggiornatore.kt`, e solo dopo un tocco su "Cerca aggiornamenti". Verso GitHub partono la richiesta e la chiave di sola lettura, niente sul dispositivo o sulle partite. I permessi sono due: `INTERNET` e `REQUEST_INSTALL_PACKAGES`. Un test controlla che nessun altro punto dell'app o libreria ne aggiunga. `allowBackup` è falso.

**Identificativo**: `it.crucidiano.app` ◆. Non potrà più cambiare dopo la prima installazione.

## 9. Dati

### 9.1 Database sul dispositivo (Room)

| Tabella | Campi |
|---|---|
| `partite` | id (UUID), gioco, livello, formato, tema, schema (JSON), stato (JSON), percentuale, tempo, aiuti, creata, aggiornata |
| `conclusioni` | id della partita, gioco, livello, formato, tema, esito (finita o chiusa), tempo, aiuti, parole fuori elenco, quando; all'Estremo parole trovate e parole da trovare; di quelle finite anche schema e stato, per rivederle |
| `segnalazioni` | risposta, definizione, quando |
| `uscite` | risposta, definizione, partita: le definizioni degli ultimi 20 cruciverba, per non ripeterle |

`schema` non cambia mai dopo la creazione; `stato` cambia a ogni mossa. Le impostazioni stanno in DataStore. Ogni modifica alla struttura ha una migrazione con il suo test. La struttura è alla versione 5: la 2, dalla 0.6.0, ha aggiunto `uscite`; la 3, dalla 0.8.0, `segnalazioni`; la 4, dalla 0.8.2, tema, parole fuori elenco, schema e stato delle partite finite; la 5, dalla 1.2.0, parole trovate e da trovare.

### 9.2 Formato degli schemi

Ogni JSON porta il numero di versione `v`. Le versioni vecchie si leggono sempre. Lo stato del sudoku è alla 2 dalla 0.3.0 (aiuti, verifica, cifra attiva), quello del crucipuzzle dalla 0.5.0 (chiave scritta, aiuti) e alla 3 dalla 0.8.2 (parole fuori elenco), quello delle parole crociate dalla 0.8.0 (verifica, aiuti, definizioni viste e segnalate).

```json
{"v":1,"gioco":"sudoku","livello":"MEDIO","date":"…81 caratteri, punto se vuota…","soluzione":"…81 cifre…"}
```
```json
{"v":1,"gioco":"crucipuzzle","livello":"MEDIO","tema":"CUCINA","lato":10,"griglia":"…100 lettere…",
 "parole":[{"testo":"TÈ VERDE","p":"TEVERDE","r":0,"c":3,"dir":"SE"}],
 "chiave":{"testo":"Chi va piano va sano","indizio":"Proverbio"}}
```
```json
{"v":1,"gioco":"crociate","livello":"MEDIO","lato":11,"griglia":"CIME#CACI#VUFO#…",
 "parole":[{"n":1,"dir":"O","r":0,"c":0,"p":"CIME","quante":1,"def":"Quelle tempestose sono di Emily Brontë","altre":["Le sommità dei monti"]}]}
```

`altre` contiene le definizioni di riserva per l'aiuto, così la partita non dipende dall'archivio.

### 9.3 Contenuti

Sorgenti nella repo, in file di testo a colonne:

| File | Colonne |
|---|---|
| `contenuti/parole/*.tsv` | risposta, testo in maiuscolo con spazi, notorietà 1-3, materia, livello, tipo, definizione |
| `contenuti/crucipuzzle.tsv` | testo, notorietà 1-2, materia, tipo: `sostantivo`, `proprio`, `aggettivo`, `verbo` |
| `contenuti/riconosciute.tsv` | parola |
| `contenuti/chiavi.tsv` | frase, indizio |
| `contenuti/vietate.tsv` | parola |
| `contenuti/scartate.tsv` | parola scartata, motivo |
| `contenuti/originali/` | CSV originale e file pulito, compressi, e archivio web ◆ |

Una riga per definizione. Il **tipo** c'è solo nelle definizioni difficili: `ingegno`, `conoscenza`, o vuoto se non si sa. Chi non ha **materia** (verbi, aggettivi, abbreviazioni) serve alle parole crociate e, nel crucipuzzle, vale come parola fuori elenco. Che cosa c'è in ogni file: [PULIZIA-PAROLE.md](PULIZIA-PAROLE.md), punto 1.

`strumenti` li controlla e produce un unico archivio compatto incluso nell'app. Un contenuto non valido blocca la compilazione.

**Quali parole**: con un significato loro; niente prefissi, suffissi, numeri romani, sigle poco note o parole solo straniere. Una parola straniera entra se si usa da sola in italiano (CROCHET, LEADER) o se è un nome proprio; non entra se serve a completare un'espressione (NOTRE, DULCIS). Quelle in `scartate.tsv` non possono rientrare: un test lo controlla. Le abbreviazioni sono ammesse se italiane (TEN, DOTT), e la definizione lo dice: «(abbr.)» o «in breve».

**Parole solo del crucipuzzle** (regole dell'utente, 2 gennaio 2027): quelle che non hanno una definizione e quindi non servono alle parole crociate. Sono 14.719, dalla 1.3.1. In ordine di preferenza, quando due vanno bene:
1. sostantivi, al singolare e al plurale, i più frequenti;
2. nomi propri molto comuni (NAPOLI, VERDI, MARTE);
3. aggettivi;
4. verbi, solo all'infinito (CORRERE) e senza pronomi attaccati.

I verbi coniugati sono vietati (CORREVO). Fanno eccezione i participi passati che si usano come aggettivi (COTTO). Restano fuori anche avverbi, pronomi, preposizioni e parole troncate (VOLER). Le parole condivise con le parole crociate non cambiano.

Sono divise in due file:
- `crucipuzzle.tsv`, 3.916 parole che il gioco può **nascondere**: i sostantivi più usati, i nomi propri, gli infiniti più usati e gli aggettivi che dicono com'è qualcuno o qualcosa. Escono nel tema Misto; i nomi propri che ne hanno uno, anche nel loro tema;
- `riconosciute.tsv`, 10.803 parole che il gioco **riconosce** come fuori elenco, in tutti i temi, e non nasconde mai: le meno usate, gli aggettivi tecnici (LEGISLATIVO), i participi usati come aggettivi e le parole sgradevoli.

Una parola sta in un solo posto: il controllo dei contenuti rifiuta quelle che hanno già una definizione.

**Regole di una definizione** (dalle tue): breve, al massimo 70 caratteri; senza punto finale; concorda con la risposta in genere, numero e tempo; non contiene la risposta né una parola che la contiene; fatti esatti e che non cambiano nel tempo; neutrale su politica e religione; nessun testo di canzoni.

**Da dove vengono**: 7.400 parole dall'archivio web, 2.031 dal CSV riviste a lotti ([REVISIONE-CSV.md](REVISIONE-CSV.md)) e 49.531 dal CSV pulito dall'utente, nella 1.3.0. Tolte poi le parole solo straniere, sono 58.855. Con quelle solo del crucipuzzle, 73.574: vengono dalle liste di frequenza dell'italiano di oggi e dal dizionario libero Morph-it!, rilette a mano.

## 10. Aspetto

### 10.1 Colori

| Uso | Colore | Contrasto minimo |
|---|---|---|
| Carta | `#E8E7E3` | - |
| Casella e tasti | `#F6F5F2` | - |
| Parola selezionata | `#D2D3D2` | - |
| Zona evidenziata | `#E3E3E0` | - |
| Inchiostro | `#1A1A19` | 11,6 |
| Testo secondario | `#5A5955` | 4,7 |
| Matita | `#595957` | 4,7 |
| Fuori elenco | `#24603B` | 5,0 |

**Penna**, a scelta nelle impostazioni ([bozza](design/penne.jpg)); il cambio vale subito, anche per le partite già iniziate:

| Penna | Colore | Contrasto minimo | Tratto dell'errore |
|---|---|---|---|
| Blu (iniziale) | `#1B2F6B` | 8,4 | rosso `#A3231C` |
| Nera | `#1A1A19` | 11,6 | rosso `#A3231C` |
| Rossa | `#A3231C` | 5,0 | blu `#1B2F6B` |

L'errore è sempre riconoscibile dalla forma, un tratto diagonale, oltre che dal colore. Il bordo della casella corrente ha il colore della penna. Con la penna nera, nel sudoku le tue cifre si distinguono da quelle stampate solo per la scrittura a mano.

### 10.2 Caratteri

| Uso | Carattere | Corpo |
|---|---|---|
| Testata | Old Standard TT Bold | 43 sp (telefono), 78 sp (tablet) |
| Titoli | Old Standard TT Bold | 21-39 sp (telefono), fino a 56 sp (tablet) |
| Testi, tasti, cifre stampate | Source Serif 4 | 15 sp o più |
| Definizioni | Source Serif 4 | barra 17,5 sp, elenchi 16 sp |
| Etichette | Source Serif 4 Semibold, maiuscolo spaziato | 11,5 sp |
| Penna e matita | Kalam | circa il 70% della casella |

Tutti con licenza OFL, inclusi nell'app.

### 10.3 Elementi

- Filetti: 1 dp tra gli articoli, doppio (3 + 1 dp) sotto la testata. Angoli vivi, nessuna ombra, nessun colore pieno oltre all'inchiostro.
- Pulsante principale: inchiostro pieno. Secondario: solo bordo. Altezza minima 48 dp; nelle bozze erano 44.
- Tasti della tastiera alti 48 dp e larghi circa 32: con dieci tasti per riga su 360 dp non possono arrivare a 48.
- Numero della casella in alto a sinistra, mai a contatto con la lettera.
- Grana: piccola immagine ripetuta sulla carta, appena percepibile, mai nelle animazioni.
- Animazioni: lettera a penna o a matita 150 ms, da sinistra a destra; ovale 250 ms; riga che barra 150 ms; timbro 300 ms, scende sulla carta una volta sola. Non bloccano i tocchi: chi scrive in fretta completa subito la lettera precedente. Le note e ciò che stampa l'app compaiono senza animazione. Un solo interruttore nelle impostazioni le spegne tutte, compresi il passaggio tra le pagine, i fogli che salgono e lo spostamento della griglia ingrandita. Disattivate comunque se lo sono nel sistema.
- Icona: due caselle di cruciverba, una nera e una con la C a penna.
- Testi dell'interfaccia: brevi, tono da redazione, numeri in lettere negli articoli ("mancano ventitré parole").
- Il tema scuro del telefono non modifica l'app.

## 11. Proposte da confermare

I punti ◆, in breve. Se approvi la specifica senza osservazioni, valgono come decisi.

1. Telefono solo in verticale.
2. Annulla, ripeti, verifica e aiuto in una fila tra griglia e tastiera.
3. A griglia piena ma sbagliata, l'app avvisa senza dire dove.
4. "Mostra soluzione" chiude la partita, fuori dalle statistiche.
5. Schermo acceso durante la partita; dopo 5 minuti senza tocchi può spegnersi e il tempo si ferma.
6. Segnalazioni consultabili e annullabili dalle impostazioni.
7. Statistiche divise anche per formato.
8. Identificativo `it.crucidiano.app`, **definitivo**.
9. CSV originale compresso conservato nella repo, che deve restare privata.

## 12. Criteri di accettazione

Esito per la 1.0, uno per uno: [criteri-1.0.md](criteri-1.0.md).

Come si verifica: **T** test automatico, **F** fotografia delle schermate, **D** prova tua sul dispositivo.

### Comuni

| | Criterio | |
|---|---|---|
| C1 | L'APK si installa e si aggiorna sui dispositivi mantenendo le partite | D |
| C2 | Chiudendo l'app a forza dopo una mossa, alla riapertura la mossa c'è, con note, annullamenti e casella selezionata | T, D |
| C3 | Ruotando il tablet durante una partita non cambia nulla dello stato | T, D |
| C4 | Si aprono 5 partite per gioco; la sesta chiede quale chiudere; le altre restano intatte | T |
| C5 | Annullare tutte le mosse riporta alla partita iniziale; ripeterle tutte riporta allo stato di prima | T |
| C6 | La rete si usa solo dopo un tocco su "Cerca aggiornamenti"; in modalità aereo funziona tutto il resto | T, D |
| C11 | Una versione vecchia trova la nuova, la scarica e apre l'installazione; le partite restano | T, D |
| C7 | Nessun testo tagliato o sovrapposto nei quattro formati, anche con il carattere di sistema al 130% | F |
| C8 | Ogni colore di testo ha contrasto di almeno 4,5 sui fondi su cui compare, con le tre penne | T |
| C9 | Un salvataggio di ogni versione precedente si apre con quella nuova | T |
| C10 | Mentre si crea uno schema l'interfaccia risponde e "Annulla" funziona | T, D |

### Sudoku

| | Criterio | |
|---|---|---|
| S1 | 200 sudoku per livello: tutti con una sola soluzione e caselle date simmetriche | T |
| S2 | Gli stessi: risolti con le sole tecniche ammesse, e non risolvibili con quelle del livello inferiore | T |
| S3 | Per ogni tecnica, almeno un caso noto in cui il risolutore la riconosce e la spiega | T |
| S4 | Seguendo solo gli aiuti si risolve qualsiasi sudoku generato, senza aiuti ripetuti | T |
| S5 | Sull'S24 si crea entro 1 secondo, l'Esperto entro 5 | D |

### Crucipuzzle

| | Criterio | |
|---|---|---|
| P1 | Ogni combinazione di tema, misura e livello riesce in 20 prove su 20 | T |
| P2 | In ogni schema tutte le parole sono al loro posto, una volta sola, nelle direzioni del livello | T |
| P3 | Le lettere rimaste, in ordine, formano esattamente la chiave | T |
| P4 | Nessuna parola vietata in nessuna direzione, salvo dentro una parola da trovare | T |
| P5 | Trascinamento preciso sul 12×12 del telefono: 20 parole di fila senza selezioni sbagliate né ritorni indietro involontari | D |
| P6 | Sull'S24 si crea entro 1 secondo | D |
| P7 | La partita finisce solo con tutte le parole e la chiave giusta, anche se cominciata con la 0.4.0 | T |
| P8 | All'Estremo le parole da trovare sono singole, note e di almeno 4 lettere, e la partita finisce trovandole tutte o consegnando | T |

### Parole crociate

| | Criterio | |
|---|---|---|
| W1 | 100 schemi per formato e livello: simmetrici, collegati, senza blocchi 2×2, ogni sequenza è una parola dell'archivio | T |
| W2 | Gli stessi: nessun duplicato, una definizione per parola, limiti di qualità rispettati, almeno 70% di definizioni del livello | T |
| W3 | Media delle parole di 2 lettere non sopra il 12,5% | T |
| W4 | Una definizione segnalata non compare in 200 schemi successivi | T |
| W5 | Tutti i contenuti rispettano le regole controllabili: lunghezza, punto finale, risposta non contenuta, nessun doppione | T |
| W6 | Sull'S24 un 13×13 si crea entro 5 secondi; oltre, si attiva la riserva | D |
| W7 | Su 100 definizioni del CSV scelte a caso dopo la revisione, al massimo 3 sbagliate o incomprensibili a tuo giudizio | D |

### Statistiche e file

| | Criterio | |
|---|---|---|
| E1 | Ogni riga della tabella di unione del punto 7 ha un test | T |
| E2 | Partita iniziata sul telefono, esportata, importata e finita sul tablet: statistiche corrette su entrambi | D |
| E3 | Un file troncato o modificato non cambia nulla | T |
