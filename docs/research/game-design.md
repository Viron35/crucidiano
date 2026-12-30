# Design di puzzle game

## Best practice per giochi di enigmistica

### Curva di difficoltà
- Offrire **livelli progressivi** (es. Principiante → Esperto) con criteri chiari su cosa cambia
- I principianti hanno bisogno di successi immediati: schemi più piccoli, parole più comuni, più indizi
- La difficoltà dovrebbe basarsi sulle **tecniche richieste**, non solo sulla quantità di informazioni date
- Alcune app usano difficoltà adattiva (analizzano i pattern di risoluzione), ma per un'app personale livelli fissi sono più semplici e prevedibili
- **Fonte:** [GridGenius - Best Crossword Apps for Beginners](https://gridgenius.app/blog/best-crossword-apps-for-beginners/)

### Sistema di aiuti
- Gli aiuti devono essere **opzionali e a livelli progressivi:**
  1. Indizio generico (es. evidenziare un errore senza dire quale)
  2. Rivelare una lettera specifica
  3. Rivelare una parola intera
  4. Spiegare il ragionamento (il più utile per imparare)
- **Non paywallare gli aiuti:** in un'app personale non c'è motivo, ma è importante che gli aiuti non tolgano il senso della sfida
- L'utente deve poter scegliere se usare aiuti e quale livello
- **Fonte:** [GridGenius - Best Crossword Apps with Hints](https://gridgenius.app/blog/best-crossword-apps-with-hints/)

### Gestione degli errori
- **Modalità "controllo errori" opt-in:** l'utente sceglie se attivarlo
- Opzioni comuni:
  - Nessun controllo (modalità pura)
  - Evidenziazione immediata degli errori (autocheck)
  - Controllo manuale su richiesta (singola cella, parola, o schema intero)
- L'app NYT permette di attivare/disattivare l'autocheck e di controllare su richiesta lettera/parola/puzzle
- Quando si cancella, saltare le lettere corrette e rimuovere solo quelle sbagliate è un'opzione apprezzata
- **Fonte:** [IxD Pratt - NYT Crossword Design Critique](https://ixd.prattsi.org/2021/01/design-critique-the-new-york-times-crossword-puzzle-iphone-app/), [Arkadium Crossword](https://support.arkadium.com/support/solutions/articles/44001739824)

### Salvataggio
- **Auto-save continuo:** ogni mossa salvata immediatamente
- Ripristino completo dopo chiusura, rotazione, ridimensionamento, aggiornamento dell'app
- Multipli salvataggi: poter avere più partite in corso contemporaneamente
- Su Android: usare `ViewModel` + `SavedStateHandle` per sopravvivere ai configuration change, e persistenza locale (Room o file) per sopravvivere alla chiusura

### Statistiche
- Tracciare: partite completate, tempo medio, streak (serie di completamenti), migliore tempo per livello
- Le streak sono un forte motivatore ma possono diventare stressanti se si perdono per un bug
- NYT: usare "Check" o "Reveal" resetta la streak di quel puzzle
- **Mia deduzione:** per un'app personale, statistiche semplici (completati/tempo/migliore) bastano, senza pressione da streak

### Sfida giornaliera
- Schema nuovo ogni giorno, uguale per tutti (o derivato dalla data)
- Genera senso di routine e abitudine
- Se l'utente conosce già le risposte (perché le ha scritte), perde senso → rilevante per le parole crociate
- Per il sudoku, la sfida giornaliera funziona benissimo perché è generata algoritmicamente

---

## Punti di forza e lamentele delle app note

### Lamentele ricorrenti (verificato)
1. **Pubblicità invasiva:** il problema #1 nelle recensioni delle app gratuite. Non rilevante per noi
2. **Paywall su aiuti e funzioni:** hint a pagamento, livelli bloccati. Non rilevante per noi
3. **Subscription creep (NYT):** sempre più funzioni spostate dietro abbonamento
4. **Account obbligatorio:** dover creare un account per giocare. Non rilevante per noi
5. **Bug di salvataggio:** perdere una partita in corso è la lamentela più frustrante dopo le pubblicità
6. **Interfaccia piccola su telefono:** caselle troppo piccole, zoom scomodo, tastiera che copre la griglia
7. **Mancanza di modalità offline:** alcune app richiedono connessione. Non rilevante per noi
- **Fonte:** [Unstar - Word Games ranked by 1-star reviews](https://unstar.app/blog/wordscapes-words-with-friends-nyt-games-sudoku-word-cookies-word-games-ranked-2026), [JustUseApp NYT reviews](https://justuseapp.com/en/app/307569751/the-new-york-times-crossword/reviews)

### Punti di forza (verificato)
1. **Design pulito e leggibile** (NYT, Sudoku.com)
2. **Aiuti che spiegano** (non solo rivelano la risposta)
3. **Varietà di puzzle** con un'interfaccia coerente
4. **Offline completo**
5. **Statistiche e streak** come motivatore

### Mia deduzione
I problemi principali delle app commerciali (pubblicità, paywall, account) non ci riguardano. I problemi che dobbiamo evitare sono: salvataggio inaffidabile, caselle troppo piccole su telefono, e mancanza di aiuti intelligenti.

---

## Leggibilità e comfort

### Su telefono (uso con una mano)
- Caselle del cruciverba: minimo ~32-36dp di lato per essere toccabili con il pollice (linea guida Android: 48dp per i touch target, ma le caselle di griglia possono essere più piccole se lo zoom è disponibile)
- La tastiera occupa ~40-50% dello schermo: la griglia deve adattarsi nello spazio rimanente
- Zoom pinch-to-zoom è essenziale per griglie grandi su telefono
- Le definizioni devono essere leggibili senza zoom: minimo 14sp
- Evitare testo troppo chiaro o troppo sottile
- **Fonte:** linee guida Material Design, [Apple iPad Guide](https://support.apple.com/te-in/guide/ipad/ipad2ec144e7/17.0/ipados/17.0)

### Su tablet (uso a due mani o con penna)
- Lo schermo del Tab S9 (11") permette layout a due pannelli
- Griglia a sinistra + definizioni/indizi a destra (o sopra/sotto in orizzontale)
- In orizzontale (16:10): spazio abbondante per affiancare
- In verticale: griglia in alto, definizioni sotto, o overlay scorrevole
- Con S Pen: target touch possono essere più piccoli (la penna è precisa), ma il dito deve comunque funzionare
- Font più grandi che su telefono: il tablet si tiene più lontano
- **Fonte:** [Puzzazz App Store](https://apps.apple.com/app/id516440494), [AppleVis accessibility threads](https://applevis.com/comment/51973)

### Contrasto e accessibilità
- Rapporto di contrasto minimo 4.5:1 (WCAG AA)
- Evitare testo bianco puro su nero puro (affaticamento, halation)
- Colori della griglia: lo sfondo delle caselle deve restare chiaro anche in tema scuro (come nel progetto web esistente con `--cv-*`)
- **Fonte:** [Google Accessibility](https://support.google.com/accessibility/android/answer/7158390), [Material Design Dark Theme](https://m2.material.io/design/color/dark-theme)

---

## Dubbi aperti
1. Quale dimensione minima delle caselle funziona bene sui vari dispositivi? → da testare con prototipi
2. La sfida giornaliera ha senso per le parole crociate se l'utente conosce le risposte? → decisione di prodotto
3. Quanto dettagliate devono essere le statistiche? → decisione di prodotto
