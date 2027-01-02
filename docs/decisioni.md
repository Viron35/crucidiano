# Decisioni di prodotto

Raccolte nella Fase 2, una sessione alla volta. Motivi e dati di partenza in [research/](research/sintesi.md).

## Sessione 1: app in generale (30 dicembre 2026)

| Tema | Scelta | Motivo | Alternative scartate |
|---|---|---|---|
| Stack | Kotlin + Jetpack Compose | Solo Android, tanto testo e griglie, supporto nativo per tablet e S Pen | Flutter, Godot |
| Nome | **Crucidiano** | Unisce cruciverba e quotidiano, sta bene in testata e sotto l'icona | Il Crucidiano, La Gazzetta dei Giochi |
| Partite in corso | Fino a 5 per gioco | Un cruciverba lungo può convivere con partite brevi | Una per gioco, una per livello, senza limite |
| Schermata iniziale | Tre riquadri fissi, uno per gioco, con Riprendi, Nuova e accesso alle altre partite aperte | Si riprende con un tocco e i giochi stanno sullo stesso piano | Elenco delle partite in alto; solo i tre titoli |
| Aspetto della schermata iniziale | **Come la prima pagina di un quotidiano**: ogni gioco è un articolo | Richiesta esplicita. È impaginazione, non struttura: niente edizioni né pagine da sfogliare | Riquadri neutri |
| Passaggio tra dispositivi | File da esportare e importare a mano (es. con Quick Share) | Offline, senza account, vale anche come copia di sicurezza | Cartella sincronizzata, dispositivi separati |
| Importazione | Unisce: aggiunge le partite nuove, tiene la versione giocata più di recente, somma le statistiche senza doppioni | Non si perde nulla su nessuno dei due dispositivi | Sostituire tutto, chiedere ogni volta |
| Backup automatico di Android | **Disattivato** | Tutto resta sul dispositivo | Attivo su Google Drive (era il consigliato) |
| Statistiche | Essenziali, per gioco e livello: partite finite, tempo medio, tempo migliore, aiuti usati | Utili senza creare obblighi | Storico delle partite (poi richiesto: tappa 9), nessuna statistica |
| Cronometro | Nascosto, attivabile dalle impostazioni; il tempo si misura comunque | Nessuna pressione durante il gioco | Visibile, nessun tempo |
| Firma dell'APK | GitHub Actions compila, prova e firma; la chiave sta nei segreti della repo | Automatico e sempre con la stessa chiave | Firma manuale sul PC |
| Installazione | APK scaricato e aperto sul dispositivo | Niente cavo né PC | ADB dal PC, che resta il piano B per il 2027 |
| Dispositivo di riferimento | Telefono: si progetta e si prova per primo | Lo spazio stretto è il vincolo più difficile | Tablet, in parti uguali |
| Mano | Disposizione per destri, con opzione per invertirla | Copre entrambi i casi | Solo destra, sinistra predefinita |

### Dettagli che ne derivano

- Una partita finita esce dall'elenco e conta solo nelle statistiche.
- Con 5 partite già aperte, per iniziarne una nuova si sceglie quale chiudere, con conferma.
- Una partita chiusa senza finirla non entra nelle statistiche.
- Le impostazioni mostrano la data dell'ultima esportazione, senza notifiche.
- Se importando si superano le 5 partite per gioco, si sceglie quali tenere.
- Il tempo si ferma quando l'app non è in primo piano.
- L'identificativo dell'app e la chiave di firma non cambiano mai.

### Dopo la prova della tappa 1

- Nelle impostazioni "Sinistra" sta a sinistra e "Destra" a destra, come le mani.

### Tappa 2: dettagli scelti durante lo sviluppo, confermati con la prova

| Tema | Scelta | Motivo |
|---|---|---|
| Penna o matita nel sudoku | Due pulsanti affiancati sopra il tastierino | Le due file da cinque erano già piene; così si vede sempre con cosa si scrive |
| Comandi | Solo Annulla e Ripeti; Verifica e Aiuto compaiono alla tappa 3 | Un pulsante che non fa nulla confonde |
| Soluzione mostrata | Le cifre che mancavano o erano sbagliate compaiono stampate, chiare; le tue giuste restano a penna | Si vede subito cosa mancava |
| Note del sudoku | Posizione fissa per cifra, tre per tre | Si riconosce la cifra anche dal posto |

Misure: 200 schemi per livello, su un computer. Esperto: metà entro 34 ms, il più lento 441 ms. La riserva di schemi non serve, salvo sorprese sui telefoni: i tempi veri si leggono in "Informazioni".

### Rischio accettato

Senza backup automatico, se un dispositivo si rompe, si perde o viene sostituito si recupera solo ciò che è stato esportato.

## Sessione 2: parole crociate (30 dicembre 2026)

| Tema | Scelta | Motivo | Alternative scartate |
|---|---|---|---|
| Uso del CSV | Parole **e definizioni**, dopo revisione e correzione | Era la richiesta iniziale: usare entrambi i dataset ripulendoli. La repo resta privata | Solo elenco parole (era il consigliato), non usarlo |
| Origine degli schemi | Creati sul momento, sul dispositivo | Schemi infiniti | Pacchetto pronto (era il consigliato), pacchetto + generatore |
| Quantità dal CSV | Le 10.000 parole più usate che mancano all'archivio web, con al massimo 4 definizioni ciascuna (circa 40.000), filtrate e poi rilette a lotti | Bastano: un 13×13 riesce in circa 0,2 s sul computer di prova, contro 2,5 s con il solo archivio web | 25.000 parole solo filtrate, 5.000 parole |
| Ampliamenti futuri | L'archivio è separato dal codice: nuovi lotti arrivano con un aggiornamento, senza toccare le partite in corso | Richiesta esplicita | - |
| Definizioni sbagliate | Comando "Segnala": la definizione non esce più e la segnalazione finisce nel file esportato | L'archivio migliora giocando | Correzione nell'app, nessun comando |
| Formati | 9×9, 11×11, 13×13, uguali su telefono e tablet | Partita breve, media e lunga; fino a 11 senza zoom sul telefono | Anche 15×15, solo 11 e 13, griglie alte |
| Parole di 2 lettere | Poche: obiettivo circa una su otto | Schemi più belli e meno ripetizioni; oggi sono circa una su cinque | Come vengono, nessuna |
| Materie | Schemi sempre misti | Il CSV non ha materie | Materia prevalente, materie escludibili |
| Difficoltà | Facile, Medio, Difficile, indipendente dal formato | È la divisione dell'archivio web; per il CSV il livello si assegna rileggendo | Cinque livelli, livello unico |
| Tastiera | Interna, QWERTY, con cancella, cambio direzione, parola precedente e successiva | Non copre la griglia e non suggerisce | Alfabetica, di sistema |
| Definizioni sul telefono | Barra con la definizione corrente tra griglia e tastiera; elenco completo scorrendo verso l'alto | Leggibile e vicino al pollice | Elenco sempre visibile |
| Zoom sul 13×13 | Griglia intera, ingrandibile con due dita; la vista segue la parola corrente | Si vede tutto e si ingrandisce solo se serve | Sempre ingrandita, nessuno zoom |
| Errori | Comando "Verifica" su casella, parola o tutto; segnalazione immediata solo come opzione | Come su carta | Immediato, solo a fine schema |
| Aiuti | Altra definizione, poi una lettera, poi la parola | Ci si sblocca senza rovinarsi la soluzione | Solo lettera e parola, nessuno |
| Penna e matita | Sì: le lettere incerte si scrivono a matita | Coerente con la carta | Solo penna |
| Indicazione della lunghezza | Solo quando la risposta ha più parole: "(2 parole)" | La lunghezza si vede dalla griglia, lo spazio no | Sempre, mai |

### Dettagli che ne derivano

- Le caselle nere sono simmetriche; tutte le parole sono collegate e nessuna si ripete nello stesso schema.
- Il generatore prepara più schemi e tiene il migliore: meno parole di 2 lettere, meno caselle nere, nessun incrocio tra due parole rare.
- Una definizione uscita di recente viene evitata finché ce ne sono altre.
- Primo tocco: seleziona la casella. Secondo tocco, tocco sulla barra o tasto dedicato: cambia direzione. Per tornare alla griglia intera si usa il pizzico o un pulsante, non il doppio tocco.
- Le risposte di più parole che nel CSV sono scritte unite si usano solo se durante la revisione si indica il numero di parole.
- Una partita salvata contiene griglia, parole e definizioni: gli aggiornamenti dell'archivio non la cambiano.
- La scrittura con S Pen si decide nella sessione su stile e tablet.

### Da verificare in sviluppo

- Tempi di generazione sul telefono più lento (S24): se un 13×13 richiede troppo, lo schema successivo si prepara in anticipo.
- Che l'obiettivo sulle parole di 2 lettere sia raggiungibile senza peggiorare il resto.

## Sessione 3: crucipuzzle (30 dicembre 2026)

| Tema | Scelta | Motivo | Alternative scartate |
|---|---|---|---|
| Argomento | Un tema alla volta tra 15 materie, più "Misto" e "A sorpresa" | Le materie dell'archivio web sono già pronte e provate | Tutte le 18, più temi insieme, sempre misto |
| Chiave finale | Frase breve (12-25 lettere) nelle griglie 10×10 e 12×12, parola singola nella 8×8 | Più soddisfacente da scoprire | Sempre una parola, sempre una frase a tema |
| Misure | 8×8, 10×10, 12×12, uguali su telefono e tablet | Trascinamento preciso senza zoom | Anche 15×15; 10, 12 e 15 |
| Livelli | Facile: orizzontale e verticale. Medio: anche diagonale. Difficile: tutte e 8 le direzioni | Differenza chiara, spiegabile in una riga | Modalità "solo definizioni", cinque livelli |
| Selezione | Trascinamento con aggancio alla direzione, oppure due tocchi (prima e ultima lettera); parola in corso mostrata sopra la griglia | Naturale e precisa, il dito non nasconde nulla | Solo trascinamento, solo due tocchi |
| Segno | Ovale del colore della penna attorno alla parola, **regolare** (dopo la prova della 0.4.0) | Incroci e chiave restano leggibili | Riga sopra, evidenziatore; ovale tracciato a mano, con i capi che si incrociano |
| Finale | La chiave la scrive il giocatore, anche prima di aver trovato tutte le parole | Un ultimo piccolo enigma | Rivelazione automatica |
| Aiuti | Prima dove inizia la parola scelta, poi la parola intera | Coerenti con le parole crociate | Anche una lettera della chiave, nessuno |
| Elenco | Più colonne in ordine alfabetico; le parole trovate restano al loro posto, barrate | L'aspetto della pagina di enigmistica | Trovate in fondo, trovate nascoste |

### Dettagli che ne derivano

- Temi esclusi: Parole comuni e Italiano. Le loro parole si usano nel "Misto". La materia Inglese è stata tolta del tutto (tappa 7).
- Si usano solo parole dell'archivio web, minimo 3 lettere. Il CSV qui non serve.
- Le direzioni del Medio vanno sempre in avanti: verso destra, verso il basso e lungo le due diagonali che procedono verso destra.
- Ogni parola compare una sola volta nella griglia, in qualunque direzione, e nessuna è contenuta in un'altra.
- Le parole volgari formate per caso fanno scartare la griglia: serve un piccolo elenco di controllo.
- Le caselle della chiave mostrano la divisione in parole. Per scriverla si usa la stessa tastiera interna delle parole crociate.
- La partita è finita quando tutte le parole sono state trovate e la chiave è corretta.
- L'elenco delle frasi per la chiave va scritto e fatto rivedere prima della tappa del crucipuzzle: solo modi di dire, proverbi e titoli, niente testi di canzoni.

## Sessione 4: sudoku (30 dicembre 2026)

| Tema | Scelta | Motivo | Alternative scartate |
|---|---|---|---|
| Livelli | Quattro, definiti dalla tecnica più difficile richiesta: Facile, Medio, Difficile, Esperto | Le caselle date non misurano la difficoltà | Tre livelli; cinque, con "Diabolico" |
| Varianti | Solo il classico; il diagonale si potrà aggiungere dopo | Si cura bene un gioco solo | Classico + diagonale, classico + Killer |
| Inserimento | Casella e poi cifra; in alternativa, pressione lunga su una cifra per tenerla attiva e toccare più caselle | Il secondo modo è rapido per completare una cifra | Un solo modo |
| Note | A mano, con la matita; si cancellano da sole quando una cifra scritta a penna le esclude; comando "Riempi le note" | Toglie il lavoro noioso, non il ragionamento | Tutto a mano, sempre automatiche |
| Evidenziazioni | Riga, colonna e riquadro con un'ombra leggera, cifre uguali in grassetto; si spengono separatamente | Aiutano l'occhio senza dare soluzioni | Solo cifre uguali, nessuna |
| Errori | I doppioni in riga, colonna o riquadro si segnano subito; il resto solo con "Verifica"; segnalazione immediata come opzione | Una svista non è un errore di ragionamento | Solo Verifica, tutto immediato |
| Aiuti | Tre gradini: dove guardare, perché (tecnica spiegata), mossa | Insegnano invece di dare la risposta | Solo la mossa, aiuti + guida alle tecniche |
| Tastierino sul telefono | Due file da cinque: cifre da 1 a 9 e cancella, con le cifre mancanti indicate | Tasti oltre la misura minima di 48 dp | Tre per tre, una fila |

### Livelli

| Livello | Tecniche ammesse | Richiede almeno |
|---|---|---|
| Facile | Ultima casella libera, singolo nascosto nel riquadro | - |
| Medio | Anche singolo nascosto in riga e colonna, singolo nudo | Una di queste |
| Difficile | Anche candidati bloccati, coppie nude e nascoste | Una di queste |
| Esperto | Anche terne e quaterne, X-Wing, Swordfish, Skyscraper, XY-Wing | Una di queste |

Nessun livello richiede di tentare a caso.

### Dettagli che ne derivano

- Un solo risolutore a tecniche umane serve sia per assegnare il livello sia per gli aiuti: restituisce i passi, non solo un voto.
- Se nella griglia c'è un errore, l'aiuto lo segnala prima di proporre una mossa.
- Le caselle date sono disposte in modo simmetrico e non si possono modificare.
- "Annulla" e "Ripeti" sono senza limiti, valgono per tutti e tre i giochi e si salvano con la partita.
- Il rettangolo unico non si usa: funziona solo dando per scontato che la soluzione sia unica, e sarebbe difficile da spiegare.

### Da verificare in sviluppo

- Tempi di generazione dell'Esperto sul telefono: i sudoku che richiedono una figura precisa sono rari. Se serve troppo tempo, se ne preparano alcuni in anticipo.

## Sessione 5: stile, tablet e priorità (30 dicembre 2026)

Bozze approvate: [telefono](design/telefono.jpg), [tablet](design/tablet.jpg). Mostrano impaginazione, colori e caratteri; le partite sono di esempio.

| Tema | Scelta | Motivo | Alternative scartate |
|---|---|---|---|
| Prima pagina | Un articolo di apertura (parole crociate) e due colonne sotto (crucipuzzle, sudoku), a posti fissi | Sembra un quotidiano e ogni gioco si trova a colpo d'occhio | Tre articoli in colonna; in apertura l'ultimo gioco usato |
| Realismo | Misurato: grana appena percepibile, lettere scritte a penna | Si sente la carta, la lettura resta pulita | Essenziale, molto realistico, lettere irregolari |
| Tema scuro | **Nessuno** | Scelta dell'utente: un giornale è chiaro | Due versioni scure (era consigliata quella con caselle nere) |
| Colore della carta | Bianco sporco, **non giallo**: grigio giornale `#E8E7E3` | Richiesta dell'utente; fa risaltare le caselle e abbaglia meno | Crema `#F6F1E4` della ricerca, bianco caldo `#F5F3ED`, bianco neutro `#F2F2EF` |
| Colore della penna | A scelta tra **blu** (iniziale), **nero** e **rosso** ([bozza](design/penne.jpg)) | Richiesta dell'utente | Solo blu |
| Tablet | Disposizione propria nei due orientamenti: in orizzontale griglia e tastiera da un lato ed elenchi dall'altro, in verticale tutto impilato | Pensata per lo schermo grande | Solo orizzontale, tastiera sul lato degli elenchi |
| S Pen | Puntatore preciso; la scrittura a mano si prova con un esperimento a giochi finiti | Il riconoscimento di una lettera singola è incerto | Scrittura subito, mai |
| Animazioni | Poche e brevi, legate alla penna: lettera, ovale, riga che barra, timbro "Risolto" | Non fanno mai aspettare | Nessuna, scenografiche |
| Suoni e vibrazione | Nessun suono; vibrazione leggera, disattivabile | Discreta | Fruscio di penna, niente |
| Prima versione | Tutto ciò che è stato deciso nelle cinque sessioni | Si procede a tappe installabili | Versione ridotta |

### Fuori dalla prima versione

Scrittura con S Pen, sudoku diagonale, parole crociate per materia, parole del CSV oltre le prime 10.000. Il tema scuro non è rimandato: è escluso.

### Colori

Contrasti calcolati; il minimo per il testo è 4,5.

| Uso | Colore | Su carta | Su casella | Su selezione |
|---|---|---|---|---|
| Carta / casella / selezione | `#E8E7E3` / `#F6F5F2` / `#D2D3D2` | - | - | - |
| Inchiostro | `#1A1A19` | 14,1 | 16,0 | 11,6 |
| Testo secondario | `#5A5955` | 5,7 | 6,4 | 4,7 |
| Penna blu | `#1B2F6B` | 10,2 | 11,6 | 8,4 |
| Matita | `#595957` | 5,7 | 6,4 | 4,7 |
| Penna nera | `#1A1A19` | 14,1 | 16,0 | 11,6 |
| Penna rossa ed errore | `#A3231C` | 6,0 | 6,8 | 5,0 |

### Dettagli che ne derivano

- Caratteri: Old Standard TT per i titoli, Source Serif 4 per testi e tasti, Kalam per penna e matita.
- Con la penna rossa il segno d'errore diventa blu, per non confondersi; con le altre è rosso.
- Gli errori si riconoscono anche da un segno, non solo dal colore. Lo stesso vale per la casella selezionata, che ha un bordo.
- Il numero della casella non deve toccare la lettera, nemmeno con due cifre.
- La sera si può contare solo sulla luminosità del telefono: la carta grigia aiuta, ma lo schermo resta chiaro.
- Le animazioni si spengono se sono disattivate nel sistema.
- Se il tablet non vibra, resta il segno visivo.
- Le bozze coprono parole crociate e prima pagina: le schermate di sudoku e crucipuzzle seguono gli stessi elementi e si vedranno nelle rispettive tappe.

## Durante lo sviluppo

### Tappa 3 (30 dicembre 2026)

| Tema | Scelta | Motivo | Alternative scartate |
|---|---|---|---|
| Aggiornamenti | Pulsante nelle impostazioni: cerca, scarica e apre l'installazione | Richiesta dell'utente: non passare più dalla repo | - |
| Accesso alla repo privata | **Chiave di sola lettura dentro l'app**, messa una volta nei segreti di GitHub | Niente da configurare sui cinque dispositivi | Chiave incollata a mano su ogni dispositivo; app Obtainium |
| Parole nuove | Arrivano con una nuova versione dell'app; le partite in corso non cambiano | Un tocco basta, e parole e codice restano sempre d'accordo | Archivio scaricato a parte: un secondo meccanismo da mantenere |

**Rischio accettato**: chi ottiene il file APK può estrarre la chiave e leggere la repo, CSV compreso. Non può modificarla. L'APK quindi non va dato ad altri; in caso si revoca la chiave su GitHub ([guida](CHIAVE.md)).

Dettagli proposti in questa tappa, confermati dall'utente con l'approvazione:

- I tre gradini di un aiuto contano come uno. Verifica non conta.
- Sul telefono la spiegazione copre comandi e tastierino, non la griglia.
- Con una cifra tenuta attiva, toccare una casella la scrive; toccare un'altra cifra la sostituisce.
- Cronometro, vibrazione, errori subito ed evidenziazioni sono caselle da spuntare nelle impostazioni.

### Tappa 4 (30 dicembre 2026)

Le 401 [frasi per la chiave](frasi-chiave.md) sono approvate dall'utente così come proposte.

Dettagli proposti in questa tappa e confermati dall'utente:

| Tema | Scelta | Motivo |
|---|---|---|
| Barra di navigazione | Nascosta mentre si gioca al crucipuzzle, solo con la navigazione a gesti | È l'unico modo che Android offre per non uscire trascinando dal bordo su tutta la griglia. In cambio, la prima volta compare un avviso di Android e per uscire col gesto servono due passate |
| Numero di parole | Circa 12, 15 e 23, invece di 12, 18 e 25 | Le frasi approvate occupano da 12 a 25 caselle: con più parole servirebbero parole più corte |
| Parole vietate | Ammesse solo dentro una parola da trovare | Altrimenti ARGENTO, PENELOPE e altre parole normali non uscirebbero mai |
| Elenco | In maiuscolo | Si confronta meglio con la griglia |
| Annulla e Ripeti | Non ci sono nel crucipuzzle | Restano solo parole giuste: non c'è nulla da annullare |
| Chiave finché non si può scrivere | Tutte le parole trovate lasciano la partita aperta | Si finisce con la 0.5.0, senza perdere il lavoro fatto |

Nell'archivio web sono stati corretti gli accenti di circa 130 parole, 8 definizioni troppo lunghe o che contenevano la risposta, e un carattere rovinato.

### Tappa 5 (30 dicembre 2026)

L'utente ha chiesto l'ovale regolare, senza imperfezioni. Gli altri dettagli, proposti in questa tappa, sono confermati con l'approvazione:

| Tema | Scelta | Motivo |
|---|---|---|
| Come si chiede un aiuto | Toccando la parola nell'elenco | Si sceglie la parola e basta: niente pulsanti in più, e aprirlo per sbaglio non costa |
| Conto degli aiuti | Lettera iniziale e parola intera contano come uno | Come i tre gradini del sudoku |
| Parola segnata dall'app | Ovale e riga grigi | A penna scrive solo chi gioca |
| Tastiera | Prende il posto dell'elenco su telefono e tablet verticale; sul tablet orizzontale stanno insieme | In orizzontale lo spazio c'è |
| Tema e suggerimento | Sotto l'elenco invece che sopra | Con la chiave da scrivere lo spazio sul telefono è meno: nel 12×12 le parole restano tutte in vista 53 volte su 64, invece di 22 |
| Tutte le parole trovate | La tastiera non si apre da sola | L'elenco non sparisce mentre si sta guardando |

### Tappa 6 (31 dicembre 2026)

Dettagli proposti in questa tappa e confermati con l'approvazione, tranne il primo, sostituito nella tappa 7:

| Tema | Scelta | Motivo |
|---|---|---|
| Parole solo inglesi | Una su dieci partecipa a ogni schema, estratta a caso | Senza, in un 13×13 erano una su sei. Così sono una o due |
| Definizioni ripetute | Prima di ripetere una definizione se ne usa una del livello vicino, entro il 30% dello schema | Le ripetizioni nelle ultime 20 partite scendono dal 17% all'1-2%; l'85-90% resta del livello scelto |
| Zoom | Oltre alle due dita c'è un comando "Zoom", che diventa "Intera"; solo per il 13×13 sul telefono | Si usa con una mano sola. Dalla 0.8.0 sta nel menu |
| Dopo l'ultima lettera | Il cursore torna alla prima casella vuota della stessa parola | Se si comincia una parola da metà non serve tornare indietro a mano |
| Matita | Un tasto della tastiera, accanto alle lettere, con il bordo spesso quando è attiva | Si cambia spesso: sotto il pollice è più comoda che tra i comandi |
| Elenchi sul tablet | Già i due elenchi affiancati, in verticale e in orizzontale | Lo spazio c'era. La disposizione definitiva del tablet orizzontale resta alla tappa 8 |
| Gesto Indietro sulla griglia ingrandita | Protetti i 200 dp più bassi della griglia, senza nascondere la barra di navigazione | La vista segue da sola la parola: si trascina di rado, e uscire per sbaglio non perde nulla |

### Tappa 7 (31 dicembre 2026)

Decisioni dell'utente:

| Tema | Scelta | Motivo | Alternative scartate |
|---|---|---|---|
| Quantità dal CSV | Si parte da 2.000 parole corte, invece di 10.000 | Danno circa due terzi del vantaggio ([misure](research/parole-crociate.md), punto 8) | 10.000 subito |
| Parole inglesi | Inglesismi sì, parole solo inglesi no | Trovare LOST e RAIN in uno schema italiano coglie di sorpresa | Una su dieci per schema, com'era nella 0.6.0 |

Dopo il campione del lotto 01 l'utente ha chiesto anche:

| Tema | Scelta | Motivo |
|---|---|---|
| Testo delle parole del CSV | Tutto maiuscolo, senza accenti | OBLO, come si legge nella griglia |
| Abbreviazioni | Solo quelle italiane, e la definizione avvisa sempre | Danno parole corte e sono d'uso nei cruciverba. «ten.» non era chiaro perché la definizione non lo diceva. Toglierle, la prima scelta, è stato ritirato |
| Quante | Le 17 che c'erano | Misurato su 200 schemi per caso: tolgono circa un punto di ripetizioni; aggiungerne altre 19 (mesi, giorni, titoli) non migliora |

Dettagli proposti in questa tappa e confermati con l'approvazione:

| Tema | Scelta | Motivo |
|---|---|---|
| Materia Inglese | Tolta dall'archivio, anche dal crucipuzzle "Misto"; resta nell'originale | Le sue definizioni chiedono di tradurre, non parlano di italiano |
| Inglesismi | 79 parole in un file loro, con definizioni nuove sull'uso italiano | «Fine settimana» invece di una traduzione |
| Nomi e titoli stranieri | Restano, senza le definizioni che ne chiedono la traduzione | REED è Carol Reed, il regista, non «Canna, in inglese» |
| Parole del CSV | Solo nelle parole crociate | Nel crucipuzzle "Misto" porterebbero troppe parole di 3-5 lettere |
| Lotti | Circa 600 parole, invece di 500 il primo | Bastano 3 o 4 lotti |

### Tappa 8 (31 dicembre 2026)

Decisioni dell'utente:

| Tema | Scelta | Motivo |
|---|---|---|
| Guida | Un pulsante (?) accanto al menu apre "Come si gioca", con regole, varianti e livelli del gioco in corso | Certe possibilità, come le parole al contrario nel crucipuzzle, non si scoprono da sole. [Esempi approvati](design/guida-crucipuzzle.jpg) |
| "Altre due aperte" | Di nuovo sopra i pulsanti, senza il riquadro alla pressione, con i pulsanti un po' più bassi (0.8.1) | Accanto alla figura, provata sull'S25, non piaceva. Così la pagina sta comunque tutta nello schermo |

Dettagli proposti in questa tappa e confermati con l'approvazione:

| Tema | Scelta | Motivo |
|---|---|---|
| Scelte di Verifica e Aiuto | Prendono il posto della fila dei comandi | Due tocchi nello stesso punto, senza coprire griglia e definizione e senza una fila in più: sul telefono lo spazio in altezza è finito |
| "Elenco" e "Zoom" sul telefono | "Elenco" resta come quinto comando; "Zoom" passa nel menu | Sei comandi non stanno in una fila. L'elenco serve spesso; per ingrandire bastano due dita |
| Tablet orizzontale | Tastiera sotto la griglia, elenchi alti dall'altro lato, come nella bozza approvata | Nella 0.6.0 la tastiera era provvisoriamente sotto gli elenchi. Ora si vedono circa 11 definizioni per colonna invece di 6 o 7; la griglia è più piccola, con caselle di circa 35 dp nel 13×13 |
| Segnala | Tenendo premuta la definizione, o dal menu, con conferma | Il gesto è comodo, ma da solo non si scoprirebbe |
| Aiuti | Una lettera o una parola intera contano entrambe uno | Una regola sola, come nel sudoku. Si può cambiare prima delle statistiche, nella tappa 9 |
| Riserva di schemi | Non si fa | Su 900 schemi il più lento ha richiesto 0,4 secondi, su un computer ([misure](research/parole-crociate.md), punto 12). Da confermare con i tempi in "Informazioni" sull'S24 |

### Parole fuori elenco (0.8.2, 31 dicembre 2026)

Chieste dall'utente dopo aver trovato in un crucipuzzle RENNA, RUTTO, NEO, RING, PIENO e SACCO.

| Tema | Scelta | Motivo | Scartate |
|---|---|---|---|
| Quali parole valgono | Quelle dell'archivio dell'app | Ci sono anche i nomi propri, niente file nuovi. Se ne manca una si aggiunge in `contenuti/parole/richieste.tsv`: la prima è RUTTO | Dizionario ortografico: accetta GIOE e SOPE, non ROMA. Segnare liberamente: restano anche gli errori. [Misure](research/crucipuzzle.md), punto 5 |
| Lunghezza minima | 4 lettere | Circa 7, 14 e 21 parole per griglia. Con 3 lettere un 12×12 ne ha più di 100 | 3 lettere |
| Aspetto | Ovale verde, avviso, riga "Fuori elenco" | Il verde è diverso dalle tre penne | - |
| Peso | Nessuno: non servono per finire e non si dice quante ne restano | Resta una sorpresa, non un compito | - |

### Tappa 9: cronologia, statistiche e file (31 dicembre 2026)

| Tema | Scelta | Motivo | Scartate |
|---|---|---|---|
| Cronologia | Elenco a righe, per giorno, con filtro | Scelta dell'utente sulle [bozze](design/bozza-cronologia.jpg): circa otto partite per schermata | Righe con la figura della griglia: più riconoscibili, ma cinque per schermata |
| Partite finite | Si riaprono, in sola lettura | Un crucipuzzle finito e chiuso per sbaglio non si poteva più guardare. Mille partite occupano meno di 12 MB | Conservarne solo i dati |

Dettagli scelti durante lo sviluppo, confermati con la prova:

| Tema | Scelta | Motivo | Scartate |
|---|---|---|---|
| Dove stanno | Cronologia e Statistiche nel piede della prima pagina, i file nelle impostazioni | Un tocco per ciò che si guarda spesso; i file servono di rado | Cronologia dentro le statistiche |
| File modificato | Un'impronta lo fa rifiutare tutto | Non si importa mai a metà | Importare ciò che si legge |
| File di un'app più nuova | Sempre rifiutato, con l'invito ad aggiornare | Aggiornare è un tocco; indovinare cosa è compatibile no | Provare a leggerlo |
| Partite di troppo, importando | Quelle del file non scelte restano solo sull'altro dispositivo | Chiuderle qui le chiuderebbe anche là, allo scambio successivo | Chiuderle tutte |
| Partita più recente | Conta l'ultimo tocco, non l'ultima apertura | Guardare una partita vecchia sul tablet non deve cancellare i progressi del telefono | Ultima apertura |

### Minuti di GitHub (31 dicembre 2026)

| Tema | Scelta | Motivo | Scartate |
|---|---|---|---|
| Lavoro su GitHub Actions | Solo emulatore, firma e pubblicazione, quando c'è una versione nuova. Test e lint si eseguono prima dell'invio, e fotografie e rapporti non si caricano più | I minuti gratuiti stavano finendo e i file temporanei erano a 4,2 GB sui 500 MB inclusi. Si perde il secondo controllo indipendente dei test | Continuare come prima; rendere pubblica la repo, che contiene il CSV; firmare fuori da GitHub |

### Tappa 10: versione 1.0 (31 dicembre 2026)

Dettagli scelti durante lo sviluppo, confermati con la prova:

| Tema | Scelta | Motivo | Scartate |
|---|---|---|---|
| Lettera a penna | Compare da sinistra a destra in 150 ms | Sembra scritta, e con un solo carattere da disegnare | Seguire il tratto della penna: servirebbe disegnare a mano ogni lettera |
| Mezzo schermo del telefono | Nessun adattamento | Griglia e tastiera insieme non ci stanno; a schermo intero la partita è dov'era | Pagina che scorre, con la griglia che si sposta mentre si scrive |

### 1.1.0: richieste dopo la 1.0 (31 dicembre 2026)

| Tema | Scelta | Motivo | Scartate |
|---|---|---|---|
| Spegnere le animazioni | Un interruttore solo, acceso, nelle impostazioni (richiesta dell'utente) | Chi non le vuole di solito non ne vuole nessuna, e l'elenco delle impostazioni resta corto | Uno per lettere, ovali e timbro |
| Figure di crucipuzzle e sudoku in prima pagina | Di nuovo 90 dp sull'S25, fino a 110 dove c'è posto (richiesta dell'utente) | La 0.7.4 le aveva ridotte a 70 per far stare tutto nell'S25 | Farle più grandi e lasciare scorrere la pagina |
| Livello del crucipuzzle in prima pagina | Accanto al tema, sopra il titolo | Libera la riga che serve alla figura, ed è scritto come nelle parole crociate | Toglierlo |

### 1.2.0: livello Estremo del crucipuzzle (31 dicembre 2026)

Richiesta dell'utente: niente elenco, più parole si trovano e meglio è, la chiave si svela solo trovandole tutte. Regole e aspetto approvati sulle [bozze](design/bozza-estremo.jpg).

| Tema | Scelta | Motivo | Scartate |
|---|---|---|---|
| Sotto la griglia | Solo le parole trovate | Scelta dell'utente: non si riceve nessun indizio | Un posto vuoto per ogni parola, lungo quanto le sue lettere: più facile, ma assomiglia di nuovo a un elenco |
| Parole da trovare | Solo singole, note e di almeno 4 lettere | Una su quattro, negli altri livelli, è corta, doppia o rara: senza elenco nessuno la cercherebbe | Le stesse del Difficile |
| Quante sono | Si vede | Senza, non si sa se vale la pena continuare | Nasconderlo |
| Fine | "Consegna" quando si vuole, con le mancanti in grigio | Trovarle tutte può non riuscire: serve un modo per chiudere e vedere quali erano | Tenere la partita aperta finché non si trovano tutte |
| Aiuto | Solo la prima lettera, senza dire di quale parola | Dire la parola è dare l'elenco | I due gradini degli altri livelli |
| Mostra soluzione | Non c'è | Svelerebbe la chiave, contro la regola del livello; per le parole basta consegnare | Lasciarla, con la chiave nascosta: sarebbe uguale a "Consegna" |
| Statistiche | Tabella a parte, con le parole invece dei tempi | Chi consegna subito avrebbe il tempo migliore | Mescolarle con gli altri livelli |

### 1.3.0: il CSV pulito dall'utente (1° gennaio 2027)

L'utente ha fatto pulire tutto il CSV: 58.183 parole e 88.992 definizioni, con livello e tipo. Proposta approvata dopo le [misure](research/parole-crociate.md), punto 13.

| Tema | Scelta | Motivo | Scartate |
|---|---|---|---|
| Archivio | Le parole nuove si aggiungono | Il file non ha 1.239 parole che l'app aveva già, tra cui quelle di 2 lettere e RUTTO | Sostituire tutto: nelle parole in comune le definizioni passerebbero da 4,6 a 2,7 |
| Parole in comune | Definizioni di prima; notorietà dal file nuovo, e materia dove mancava | La notorietà nuova è più uniforme: NUCA ed EPPURE da noi erano rare | Unire le definizioni: molte direbbero la stessa cosa |
| Quante definizioni | Anche una sola, e non per tutti i livelli | Scriverne tre per 58.000 parole non è alla portata | Almeno una per livello, la regola di prima |
| Crociate: livelli | Solo definizioni del livello o di quello accanto; di più le parole che ne hanno una del livello | Senza, nel Difficile quattro definizioni su dieci erano di un altro livello, metà delle quali facili | Escludere le parole senza la definizione giusta: si ripeterebbero |
| Facile | Di più le parole di notorietà 1, senza escludere la 2 | Con la sola 1 le parole già viste di recente salgono al 30-40% | Solo notorietà 1, come proponeva il file |
| Crucipuzzle | Tra due parole possibili la più conosciuta, a tutti i livelli | Nell'Estremo si cercano senza elenco: senza questa scelta quelle note a tutti scenderebbero dal 68 al 44% | Nessuna preferenza |
| Parole escluse | 403 in più: 163 solo inglesi, 235 sigle poco note, 5 numeri romani | Regole già decise; il file dichiarava di averle tolte, ma ne restavano | Tenerle perché hanno una definizione |
| Parole mancanti nell'Estremo | Bastano quelle del file | In una 12×12 le riconosciute in più passano da 22 a 42 | L'elenco di sole parole da un dizionario, proposto prima: accetta forme che nessuno usa |

### Dopo la 1.3.0: parole straniere (1° gennaio 2027)

| Tema | Scelta | Motivo | Scartate |
|---|---|---|---|
| Parole solo straniere | Fuori, in qualunque lingua: 105 in meno | Vale la regola già decisa per l'inglese. KAMPF e NOTRE, da soli, in italiano non dicono niente | Tenerle perché hanno una definizione |
| Che cosa resta | Prestiti (CROCHET, BOULEVARD), nomi propri (PLATA, MANS), latino con un senso suo (LEX, PAX) | Si usano da soli, o sono nomi | Togliere tutto ciò che il dizionario italiano non conosce: se ne andrebbero migliaia di nomi |

### Parole solo del crucipuzzle: quali (2 gennaio 2027)

Regole scritte dall'utente per le parole senza definizione. Applicate alla lista delle mancanti: da 37.766 a 14.854.

| Tema | Scelta | Motivo | Scartate |
|---|---|---|---|
| Tipi di parola | Sostantivi, nomi propri comuni, aggettivi, verbi all'infinito, in quest'ordine | Regola dell'utente | Tutte le parole italiane di uso comune, come nella prima lista |
| Verbi coniugati | Vietati; ammessi i participi usati come aggettivi | Regola dell'utente. In una 12×12 le parole nuove riconosciute per caso passano da 4 a 0,4 in media, perché quasi tutte le brevi erano verbi (SONO, VEDO) | Accettarli solo come parole in più |
| Parole condivise con le crociate | Restano com'erano | Scelta dell'utente. Circa 700 sono verbi coniugati, ma senza materia: il crucipuzzle non li nasconde, li riconosce soltanto | Toglierli dal crucipuzzle |

### 1.3.1: le parole nuove nell'app (2 gennaio 2027)

Chiesta dall'utente: «aggiungi solo le parole che rispettano le regole richieste». Le scelte di dettaglio sono di chi ha preparato la versione: si confermano approvandola. Le parole sono 14.719: 3.916 da nascondere e 10.803 solo riconosciute.

| Tema | Scelta | Motivo | Scartate |
|---|---|---|---|
| Uso | Riconosciute in tutti i temi e, le più usate, nascoste nel Misto | In una 12×12 se ne formano per caso 0,4: solo riconosciute non si noterebbero | Solo riconosciute |
| Quali si nascondono | Sostantivi, nomi propri e infiniti usati spesso; gli aggettivi descrittivi | Un aggettivo come LEGISLATIVO o un participio, da cercare senza indizi, dice poco | Tutte |
| Ordine di preferenza | Prima la più conosciuta, poi il tipo | Le regole chiedono i sostantivi «più frequenti»: una parola rara non deve passare davanti a una nota | Prima il tipo |
| Quante ne escono | Circa una parola su venti nel Misto | Sono quasi tutte lunghe, e i buchi si riempiono con le corte. In compenso le parole di 11 e 12 lettere, che erano 403, sono più di 2.700 | Dare loro un vantaggio |
| Parole sgradevoli | Riconosciute, mai nascoste (GENOCIDI, TUMORE) | Si possono trovare per caso, non si mettono apposta | Toglierle |
| Parole offensive e volgari | Fuori, 58, scritte tra le scartate | Regola già decisa per tutte le parole | Riconoscerle soltanto |
