# Crucipuzzle (cerca-parole)

## Regole

### Base (verificato)
- Una griglia di lettere NxM contiene parole nascoste
- Le parole da trovare sono elencate accanto alla griglia
- Una volta trovate tutte le parole, le **lettere rimaste** (lette in ordine da sinistra a destra, dall'alto in basso) formano la **chiave finale** (parola o frase segreta)
- **Fonte:** [Wikipedia - Word search](https://en.wikipedia.org/wiki/Word_search)

### Direzioni
- **Livello base:** solo orizzontale (→) e verticale (↓)
- **Livello intermedio:** aggiungere diagonale (↘)
- **Livello avanzato:** tutte e 8 le direzioni, incluse quelle all'indietro (←, ↑, ↙, ↖, ↗, ↖)
- Il progetto web esistente codifica le direzioni come vettori: D2 (2 dir), D3 (3), D6 (6), D8 (8)

### Sovrapposizioni
- Due parole **possono condividere lettere** se la lettera in comune è la stessa
- Questo rende la griglia più compatta e interessante
- Attenzione: le sovrapposizioni possono creare parole "fantasma" non intenzionali

### Temi
- Le parole possono seguire un tema (animali, geografia, cucina, ecc.)
- Il tema aiuta il giocatore a indovinare parole che non trova
- Nel progetto web esistente: le parole vengono dall'archivio del cruciverba, filtrate per materia

### Livelli di difficoltà (dal progetto web)
| Livello | Nome | Lato | Notorietà max | Lunghezza parole | Direzioni | Chiave |
|---|---|---|---|---|---|---|
| 1 | Principiante | 8 | 1 | 3-7 | 2 (→↓) | 3-12 lettere |
| 2 | Facile | 10 | 2 | 3-9 | 3 (+↘) | 4-12 |
| 3 | Medio | 12 | 2 | 3-11 | 6 (+indietro) | 5-13 |
| 4 | Difficile | 14 | 3 | 4-13 | 8 (tutte) | 5-14 |
| 5 | Esperto | 15 | 3 | 4-14 | 8 | 6-14, definizioni al posto delle parole |

---

## Algoritmo di generazione

### Approccio generale (verificato + dedotto dal codice)
L'algoritmo deve garantire che:
1. Tutte le parole siano presenti nella griglia esattamente una volta
2. Le lettere rimaste formino esattamente la chiave scelta
3. Non ci siano parole "fantasma" (parole dell'archivio che appaiono per caso)

### Fasi (dedotto dal codice del progetto web + fonti)

**Fase 1: Scelta delle parole e della chiave**
- Scegliere la parola segreta (chiave) dall'archivio
- Calcolare quante lettere di riempimento servono: `lato × lato - somma(lunghezze parole) = lettere rimaste`
- Le lettere rimaste devono corrispondere esattamente alla chiave
- Se non combacia, aggiungere/togliere parole o cambiare la chiave

**Fase 2: Piazzamento delle parole**
- Per ogni parola, tentare posizioni e direzioni casuali
- Verificare che ogni casella occupata sia libera o contenga la stessa lettera (sovrapposizione valida)
- Priorità alle parole più lunghe (più difficili da piazzare)
- Se una parola non entra dopo N tentativi, ricominciare con un nuovo seed
- **Fonte:** [Rosetta Code - Word search](https://rosettacode.org/wiki/Wordsearch)

**Fase 3: Riempimento con la chiave**
- Le caselle rimaste vengono riempite con le lettere della chiave, **in ordine** da sinistra a destra, dall'alto in basso
- Questo è il vincolo più delicato: il numero di caselle vuote deve essere esattamente uguale alla lunghezza della chiave

**Fase 4: Verifica**
- Controllare che ogni parola compaia **una sola volta** nella griglia (in tutte le direzioni)
- Il progetto web ha una funzione `occorrenze` che conta quante volte ogni parola appare
- Se una parola appare più di una volta, rigenerare
- **Fonte:** CLAUDE.md del progetto web

### Gestione della chiave (dedotto)
Il progetto web usa un approccio in tre fasi: piazza le parole principali cercando incroci, riempie i buchi con un indice per lunghezza/posizione, e infine piazza la parola segreta con le lettere avanzate.

L'approccio alternativo (Rosetta Code) piazza prima le lettere della chiave a intervalli regolari e poi inserisce le parole attorno ad esse.

### Evitare parole indesiderate (mia deduzione)
- Dopo il riempimento, cercare nella griglia tutte le parole dell'archivio in tutte le direzioni
- Se ne trova di non intenzionali, rigenerare (o sostituire una lettera della chiave/riempimento)
- Il progetto web ha una lista di parole escluse (`data/sfinge/escluse.js`) per evitare termini inappropriati

---

## Selezione parole: dito e S Pen

### Con il dito (dedotto + verificato)
Due approcci principali:
1. **Trascinamento (drag):** toccare la prima lettera e trascinare fino all'ultima. Un tratto SVG/Canvas segue il dito
2. **Tocco inizio/fine:** toccare la prima lettera, poi toccare l'ultima. Più preciso su schermi piccoli
- Il progetto web implementa entrambi: trascinamento e tocco inizio/fine
- I tratti sono disegnati come SVG sopra la griglia

### Con la S Pen (dedotto)
- La S Pen si comporta come un tocco con maggiore precisione
- Il trascinamento è più naturale con la penna che con il dito
- Pressione e hover possono dare feedback aggiuntivo (es. evidenziare le lettere sotto il cursore)
- L'hover della S Pen (prima del tocco) potrebbe mostrare un'anteprima della selezione

### Evidenziazione
- Parole trovate: tratto colorato semitrasparente sopra le lettere (ogni parola un colore diverso o lo stesso)
- Lettere di parole trovate: colore del testo diverso o barrate
- Al completamento: le lettere rimaste si evidenziano per formare la chiave
- Animazione: le parole trovate possono "illuminarsi" brevemente

---

## Dubbi aperti
1. **Dimensione griglia su telefono:** una griglia 15×15 ha caselle molto piccole su un 6.2". Zoom obbligatorio?
2. **Tratto di selezione:** SVG come nel web, o Canvas di Compose?
3. **Tempo limite:** mettere un timer o no?
4. **Aiuti:** rivelare una parola? Evidenziare la prima lettera? Ridurre le direzioni?
