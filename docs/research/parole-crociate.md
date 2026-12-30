# Parole crociate

## Regole e convenzioni dello schema italiano

### Schema italiano classico (verificato)
- Griglie di solito **oblunghe e grandi**: 13×21 è una dimensione comune
- **Non simmetriche** (a differenza dello schema americano)
- **Parole da 2 lettere ammesse** (AL, DI, RE, OK sono frequentissime)
- Meno caselle nere possibili (obiettivo: schema "aperto")
- Le definizioni si dividono in **Orizzontali** e **Verticali**
- Variante senza caselle nere: le parole sono delimitate da bordi spessi
- **Fonte:** [Wikipedia - Crossword](https://en.wikipedia.org/?title=Crossword), [La Settimana Enigmistica](https://en.wikipedia.org/wiki/La_Settimana_Enigmistica)

### Differenze con lo schema americano (verificato)
| Caratteristica | Italiano | Americano |
|---|---|---|
| Simmetria | Di solito no | Sì (rotazionale 180°) |
| Parole da 2 lettere | Ammesse | Vietate |
| Parole da 3 lettere | Comuni | Da minimizzare |
| Ogni lettera in incrocio | Non obbligatorio | Obbligatorio (fully checked) |
| Caselle nere | Poche, non vincolate | Max ~16%, simmetriche |
| Dimensioni tipiche | 13×21, rettangolari | 15×15, 21×21, quadrate |

### Convenzioni del progetto web esistente
Dal CLAUDE.md e dal codice del progetto web:
- Le risposte sono in MAIUSCOLO senza accenti (CITTA, PERCHE)
- Max due parole separate da spazio
- Notorietà 1-3 (1=comune, 2=cultura generale, 3=ricercata)
- Tre livelli di definizione: facile, media, difficile
- Ogni definizione può avere alternative (array)
- Generatore a schema libero con 5 livelli (dal base con lato 7 al campione con lato 15)

---

## Algoritmi di riempimento della griglia

### Approccio a constraint satisfaction (CSP) (verificato)
- Ogni sequenza di caselle bianche (slot) è una variabile
- Il dominio è l'insieme delle parole della lunghezza giusta
- Vincoli: lettere condivise agli incroci, nessuna parola duplicata
- Si risolve con **backtracking** + constraint propagation
- **Fonte:** [Columbia CS](https://www.cs.columbia.edu/~evs/ais/finalprojs/steinthal), [Checkpoint Search paper](https://static.aminer.org/pdf/PDF/000/258/751/practical_crossword_generation_with_checkpoint_search.pdf)

### Criteri di qualità
- Nessuna parola duplicata nello stesso schema
- Minimizzare le parole da 2-3 lettere (meno riempitivo)
- Massimizzare gli incroci (ogni lettera controllata da due parole)
- Equilibrio tra parole comuni e ricercate
- Definizioni non ripetute nella stessa partita
- **Mia deduzione dal progetto web:** il generatore esistente (`tentativo`, `genera`, `componi`) usa backtracking con un indice per lunghezza/posizione, e annerisce caselle dove fallisce. Questo approccio può essere portato in Kotlin.

### Approccio pratico per questo progetto
1. Partire da una griglia con caselle nere predefinite (template) o generate con simmetria opzionale
2. Riempire con backtracking + indice per lunghezza/lettera in posizione
3. Se il riempimento fallisce dopo N tentativi, rigenerare la griglia
4. Fare il riempimento **off-thread** (coroutine) o pre-generare puzzle

---

## Interazione su telefono e tablet

### Su telefono (verificato parzialmente)
- **Selezione casella:** tocco diretto sulla cella
- **Cambio direzione:** secondo tocco sulla stessa cella alterna orizzontale/verticale
- **Tastiera:** tastiera di sistema o tastiera custom (solo lettere A-Z)
  - Tastiera custom occupa meno spazio e può avere tasti più grandi
  - Pro: nessuna autocorrezione, nessun suggerimento, solo le lettere che servono
  - Contro: da implementare
- **Navigazione definizioni:** la definizione della parola corrente appare sopra la tastiera; frecce ◀▶ per scorrere le definizioni
- **Zoom:** pinch-to-zoom sulla griglia per schemi grandi
- **Auto-avanzamento:** dopo aver inserito una lettera, il cursore avanza alla casella successiva nella direzione corrente
- **Fonte:** [Apple iPad Guide](https://support.apple.com/te-in/guide/ipad/ipad2ec144e7/17.0/ipados/17.0), [Arkadium](https://support.arkadium.com/support/solutions/articles/44001739824)

### Su tablet (dedotto + verificato)
- **Layout a due pannelli:** griglia a sinistra, elenco definizioni a destra
- Tocco su una definizione → la griglia scrolla e evidenzia la parola corrispondente
- Tocco su una casella → la definizione corrispondente si evidenzia nell'elenco
- **Tastiera:** può restare aperta senza coprire la griglia (c'è spazio)
- **S Pen:** selezione precisa delle caselle, potenzialmente scrittura a mano (v2)
- **Fonte:** [AppleVis](https://applevis.com/comment/51973), [Puzzazz](https://apps.apple.com/app/id516440494)

---

## Punto critico: origine dei contenuti

### Dataset CSV allegato (447.163 coppie) — fatto verificato
- 78.674 risposte uniche, 447.163 definizioni
- Distribuzione lunghezze: picco a 5-6 lettere, coda fino a 34
- 47.032 risposte con definizioni multiple
- Colonne: `clue`, `answer`, `answer_length`
- File con terminatori CR+LF (Windows)
- **Qualità da verificare:** origine sconosciuta, possibili errori, possibili definizioni copiate

### Archivio del progetto web esistente (9.623 parole, 40.912 definizioni) — fatto verificato
- Scritte appositamente, con regole di qualità documentate
- 18 materie, 3 livelli di notorietà, 3 livelli di definizione
- Formato strutturato (JS con array)
- Regole esplicite: no copie da riviste, concordanza genere/numero, max ~70 caratteri

### Confronto fonti per le definizioni

| Fonte | Quantità | Qualità | Licenza | Note |
|---|---|---|---|---|
| CSV allegato | ~447K definizioni | Da verificare | Sconosciuta | Enorme ma qualità incerta |
| Archivio web esistente | ~41K definizioni | Alta (curate a mano) | Proprietario (tuo) | Pronte all'uso |
| Dizionari aperti (witalian, Morph-it!) | Solo parole, no definizioni | N/A | GPL / LGPL | Utili come lista parole, non per le definizioni |
| Wiktionary italiano | ~370K lemmi con definizioni | Variabile | CC BY-SA 4.0 | Definizioni tipo dizionario, non tipo cruciverba |
| Scrittura manuale | Illimitata | Massima | Tua | Ma conoscerai le risposte |
| Generazione AI + revisione | Illimitata | Da verificare | Nessun vincolo | Richiede revisione accurata |

### Mia raccomandazione
1. **Partire dall'archivio web esistente** (41K definizioni curate): è la base più solida
2. **Analizzare il CSV** per trovare parole e definizioni di qualità da integrare (dopo verifica)
3. **Per il crucipuzzle e le parole crociate:** l'archivio esistente è sufficiente per centinaia di schemi diversi
4. Il problema del "conosco le risposte" si attenua con:
   - Schemi generati casualmente (combinazioni diverse ogni volta)
   - Definizioni alternative (una a caso tra le disponibili)
   - Molte definizioni per ogni parola
   - Tempo che passa (si dimenticano)

### Il problema della conoscenza delle risposte
Se scrivi o rivedi tu le definizioni, conoscerai molte risposte. Questo è un limite reale per le parole crociate ma meno per:
- **Sudoku:** generato algoritmicamente, nessun contenuto testuale
- **Crucipuzzle:** anche se conosci le parole, devi trovarle nella griglia (componente visuo-spaziale)
- **Parole crociate:** il CSV da 447K offre abbastanza varietà da rendere improbabile ricordare tutto

---

## Dubbi aperti
1. **Qualità del CSV:** serve un'analisi sistematica (errori, duplicati, definizioni che contengono la risposta, contenuti inappropriati)
2. **Licenza del CSV:** da dove viene? Ci sono vincoli d'uso?
3. **Formato griglia:** schema italiano classico (non simmetrico, 2 lettere ammesse) o stile più internazionale?
4. **Tastiera:** custom o di sistema?
5. **Dimensioni griglia:** quali dimensioni offrire per telefono vs tablet?
