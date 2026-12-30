# Crucidiano — Specifica v1

App Android personale con tre giochi di enigmistica: parole crociate, crucipuzzle e sudoku.

## Vincoli

- Non sarà pubblicata sul Play Store. Installazione via ADB.
- Niente pubblicità, acquisti in-app, account o raccolta dati.
- Non copiare grafica, schemi o definizioni di app e riviste esistenti.
- Keystore di firma conservato fuori dal repository.
- Aggiornamenti installabili sopra la versione precedente senza perdere i progressi.

## Dispositivi target

| Dispositivo | Schermo | Risoluzione | S Pen |
|---|---|---|---|
| Galaxy S24 | 6.2" | 1080×2340 | No |
| Galaxy S25 | 6.2" | 1080×2340 | No |
| Galaxy S26 | 6.3" | ~1080×2340 | No |
| Galaxy S26 Ultra | 6.9" | 1440×3120 | Sì |
| Galaxy Tab S9 | 11" | 2560×1600 | Sì |

SDK minimo: Android 14 (API 34). Tutti i dispositivi supportano Android 17.

## Stack

Kotlin + Jetpack Compose. Nessun game engine. Nessun framework cross-platform.

## Stile visivo

Stile "inchiostro" ispirato al tema inchiostro di temi-minimal:
- Monocromo. Gerarchia solo con dimensione del testo e peso tipografico.
- Filetti sottili come separatori. Angoli vivi (border-radius: 0).
- Zero decorazione, nessuna texture di carta.
- Colore usato solo per segnalare errori.
- Tema chiaro: sfondo quasi bianco, testo quasi nero.
- Tema scuro: sfondo nero, testo chiaro. Caselle della griglia restano chiare.
- Vibrazione aptica breve alla selezione e all'inserimento.
- Fade-in rapido (~150ms) all'inserimento di lettere e numeri.

### Font

Tutti OFL 1.1 (Open Font License), da Google Fonts:
- Testata e titoli: Italiana o Source Serif 4 Bold (serif display).
- Corpo e definizioni: Noto Serif o Literata (serif leggibile).
- Lettere/numeri inseriti dal giocatore: Caveat o Patrick Hand (handwriting).
- UI e pulsanti: Roboto (default Android).
- Numeri dati nel sudoku: font serif principale. Numeri inseriti: font handwriting.

## Layout

Window size classes di Compose (`currentWindowAdaptiveInfo()`):
- **Compact** (telefoni): pannello singolo. Layout ottimizzato per portrait.
- **Expanded** (Tab S9): due pannelli (griglia + contenuti accessori).
- Rotazione libera ovunque. Multi-window supportato.
- Stato della partita preservato su ogni configuration change.

### Schermata iniziale

Prima pagina di giornale: testata "Crucidiano" grande con la data del giorno, i tre giochi presentati come titoli di articoli (testo grande, niente icone), filetti sottili tra le sezioni.

### Tastiera

Tastiera custom integrata nell'app:
- Parole crociate e crucipuzzle: solo lettere A-Z maiuscole (26 tasti).
- Sudoku: pad numerico 1-9 (9 tasti).
- Stile inchiostro: filetti sottili, nessuna decorazione.

## S Pen

Nella v1: la S Pen funziona come puntatore preciso.
- Selezione caselle con maggiore precisione rispetto al dito.
- Hover per anteprima/feedback prima del tocco.
- Trascinamento nel crucipuzzle per selezionare parole.
- Input lettere e numeri sempre via tastiera custom.

## Dati e persistenza

- Progressi separati per dispositivo. Nessuna sincronizzazione.
- Auto-save continuo: ogni mossa salvata immediatamente.
- Persistenza locale (Room o file) per sopravvivere alla chiusura dell'app.
- ViewModel + SavedStateHandle per sopravvivere ai configuration change.
- Più partite in corso contemporaneamente (una per gioco, o più).

## Statistiche

Per ciascun gioco:
- Partite completate (con e senza aiuto, contate separatamente).
- Tempo medio di completamento.
- Miglior tempo per livello di difficoltà.
- Percentuale di completamento (completate / iniziate).

---

## Parole crociate

### Regole

Schema italiano classico:
- Griglia non simmetrica.
- Parole da 2 lettere ammesse.
- Definizioni divise in Orizzontali e Verticali.
- Risposte in maiuscolo senza accenti.

### Dimensioni griglia

Variabili per livello di difficoltà:
- Principiante: 7×7 a 9×9 (caselle grandi, senza zoom su telefono).
- Intermedio: 11×11 a 13×13 (pinch-to-zoom su telefono).
- Esperto: 13×13 a 15×15 (zoom necessario su telefono, comodo su tablet).

### Generazione

In tempo reale, quando il giocatore preme "nuova partita".
- Backtracking con indice per lunghezza/lettera in posizione.
- Off-thread (coroutine) con indicatore di caricamento.
- Nessuna parola duplicata nello stesso schema.
- Equilibrio tra parole comuni e ricercate in base al livello.

### Contenuti

Base: archivio web esistente (~41K definizioni curate, 18 materie, 3 livelli di notorietà).
Integrazione: CSV (~447K coppie) dopo pulizia e verifica qualità.

### Interazione

**Telefono:**
- Tocco su una casella per selezionarla.
- Secondo tocco sulla stessa casella per alternare orizzontale/verticale.
- La definizione corrente appare sopra la tastiera.
- Auto-avanzamento dopo l'inserimento di una lettera.
- Pinch-to-zoom per griglie grandi.

**Tablet:**
- Due pannelli: griglia a sinistra, elenco definizioni a destra.
- Tocco su una definizione: la griglia scrolla e evidenzia la parola.
- Tocco su una casella: la definizione corrispondente si evidenzia.

### Aiuti

Progressivi, ciascuno segna la partita come "con aiuto":
1. Controlla una lettera (segnala se è giusta o sbagliata).
2. Rivela una lettera (inserisce la lettera corretta).
3. Rivela una parola intera.

---

## Crucipuzzle

### Regole

- Griglia di lettere con parole nascoste.
- Le parole da trovare sono elencate accanto alla griglia.
- Una volta trovate tutte, le lettere rimaste formano la chiave segreta (lette in ordine da sinistra a destra, dall'alto in basso).
- Sovrapposizioni ammesse se la lettera in comune è la stessa.

### Temi

Il giocatore sceglie un tema (dalle 18 materie dell'archivio) o gioca con parole casuali (misto).

### Dimensioni griglia

Adattive per dispositivo e livello:

| Livello | Telefono | Tablet | Direzioni |
|---|---|---|---|
| 1 Principiante | 8×8 | 8×8 | 2 (→↓) |
| 2 Facile | 9×9 | 10×10 | 3 (+↘) |
| 3 Medio | 10×10 | 12×12 | 6 (+indietro) |
| 4 Difficile | 11×11 | 14×14 | 8 (tutte) |
| 5 Esperto | 12×12 | 15×15 | 8 |

### Generazione

In tempo reale. Tre fasi:
1. Scegliere la chiave segreta e le parole dal tema.
2. Piazzare le parole nella griglia (più lunghe prima, posizioni e direzioni casuali).
3. Riempire le caselle rimaste con le lettere della chiave (in ordine).
4. Verificare: ogni parola compare una sola volta, nessuna parola indesiderata.

### Interazione

- Trascinamento (drag) dalla prima all'ultima lettera per selezionare una parola.
- Tratto colorato semitrasparente sopra le lettere trovate.
- Al completamento: le lettere rimaste si evidenziano per formare la chiave.

### Aiuti

Pulsante "rivela": mostra la posizione di una parola dall'elenco, su richiesta esplicita.

---

## Sudoku

### Regole

9×9 classico. Ogni riga, colonna e riquadro 3×3 contiene i numeri 1-9 senza ripetizioni. Soluzione unica.

### Livelli di difficoltà

Basati sulle tecniche di risoluzione richieste (non solo sul numero di caselle date):

| Livello | Tecnica massima | Caselle date (circa) |
|---|---|---|
| 1 Principiante | Singoli nudi | 40-44 |
| 2 Facile | Singoli nudi + nascosti | 34-40 |
| 3 Medio | Singoli (tutti) | 30-34 |
| 4 Difficile | Coppie e incastri | 26-30 |
| 5 Esperto | Tecniche avanzate | 22-26 |

### Generazione

In tempo reale:
1. Generare una griglia completa valida (backtracking con randomizzazione).
2. Rimuovere caselle una alla volta, verificando che la soluzione resti unica.
3. Valutare la difficoltà con un solver che simula tecniche umane.
4. Fermarsi quando la difficoltà rientra nel livello richiesto.

### Note (pencil marks)

- Manuali: il giocatore le inserisce una alla volta.
- Auto-pulizia: quando si conferma un numero, le note con quel numero nella stessa riga/colonna/riquadro si rimuovono automaticamente.
- Visivamente distinte: più piccole, disposte in griglia 3×3 dentro la casella.

### Interazione

- Tocco su una casella per selezionarla.
- Tocco su un numero del pad per inserirlo.
- Modalità note: toggle per inserire note invece di numeri.
- Evidenziazione: tocco su un numero → tutte le occorrenze nella griglia si evidenziano.
- Evidenziazione riga, colonna e riquadro della casella selezionata.
- Conflitti evidenziati (stesso numero nella stessa unità).
- Annulla/ripeti illimitato.

### Aiuti

Rivela casella: inserisce il numero corretto confrontando con la soluzione. La partita viene segnata "con aiuto".

---

## Fuori dalla v1

- Aiuti sudoku con spiegazione del ragionamento passo per passo.
- Varianti sudoku (killer, diagonale, irregolare, mini 4×4/6×6).
- Scrittura a mano con S Pen (Google ML Kit Digital Ink Recognition).
- Esportazione/sincronizzazione progressi tra dispositivi.
