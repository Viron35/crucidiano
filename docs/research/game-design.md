# Design di puzzle game

Ricerca del 30 dicembre 2026. **[V]** fonte verificata, **[S]** fonte secondaria, **[D]** mia deduzione. Le recensioni sono state lette tramite aggregatori e risultati di ricerca: indicano tendenze, non statistiche.

## 1. Cosa lodano e cosa lamentano gli utenti

| Lamentele ricorrenti | Per noi |
|---|---|
| Pubblicità invadente, anche dopo aver pagato ([classifica recensioni](https://unstar.app/blog/wordscapes-words-with-friends-nyt-games-sudoku-word-cookies-word-games-ranked-2026)) [S] | già risolto: niente pubblicità |
| **Progressi persi** cambiando telefono, aggiornando o reinstallando (stessa fonte, [Daily POP](https://justuseapp.com/en/app/1287540998/daily-pop-crossword-puzzles/reviews)) [S] | salvataggio continuo ed esportazione su file |
| Blocchi e chiusure improvvise [S] | logica testata, generazione fuori dal thread principale |
| Evidenziazioni poco contrastate o non disattivabili ([recensioni sudoku](https://apps.apple.com/us/app/sudoku/id521559009)) [S] | aiuti visivi sempre opzionali |
| Assistenza imposta a chi non la vuole [S] | aiuti solo su richiesta |

| Punti di forza apprezzati | Per noi |
|---|---|
| [Good Sudoku](https://www.vice.com/en/article/good-sudoku-is-making-me-good-at-sudoku): aiuti che insegnano la tecnica [S] | aiuti in tre passi nel sudoku |
| [NYT Crossword](https://thenewyorktimeshelpcenter.helpjuice.com/360052406391-The-New-York-Times-Crossword-Puzzle): verifica e rivelazione su casella, parola o tutto, controllo automatico opzionale [V] | stesso modello |
| Personalizzazione dell'aspetto e tema scuro [S] | tema chiaro, scuro o di sistema |

## 2. Buone pratiche

**Difficoltà** [D]
- Livelli con un significato dichiarato ("servono le coppie"), non solo un aggettivo.
- Tutto aperto subito, come hai già deciso: la progressione la sceglie chi gioca.

**Aiuti** [D]
- Graduali: prima un indizio, poi la spiegazione, infine la risposta.
- Si contano nelle statistiche, ma non puniscono.

**Errori** [D]
- Tre modi uguali per tutti i giochi: nessun controllo, su richiesta, immediato.
- Niente vite, niente "partita persa".

**Salvataggio** [D]
- A ogni mossa, non all'uscita: Android può chiudere l'app in qualsiasi momento.
- Si salvano anche note, annullamenti, tempo e casella selezionata.
- "Nuova partita" non cancella mai quella in corso senza conferma.

**Statistiche** [D]
- Poche e utili: partite finite, tempo medio e migliore per gioco e livello, aiuti usati.
- Niente serie giornaliere né notifiche: contrastano con "gioco quando voglio".
- Tempo nascondibile durante la partita, fermo quando l'app è in secondo piano.

## 3. Comodità d'uso

- **Una mano** [S]: in uno studio del 2013 su 1.333 persone il 49% usava il telefono con una mano sola, il 36% con una mano che regge e l'altra che tocca ([Smashing Magazine](https://www.smashingmagazine.com/2016/09/the-thumb-zone-designing-for-mobile-users/)). Sui telefoni grandi [prevalgono le due mani](https://alistapart.com/1-8-phablet-choke-2x-jpg/).
- L'angolo in alto a sinistra e la fascia più bassa sono fuori dalla zona naturale del pollice ([Kim e Ji, 2019](https://rd.springer.com/chapter/10.1007/978-3-319-96071-5_50)) [S].
- **Quindi** [D]: tastierino, note, annulla e aiuto nella metà inferiore, ma non a filo del bordo. In alto solo ciò che si usa di rado: indietro, impostazioni, tempo.
- **Testo** [V]: contrasto minimo 4,5:1, tasti da almeno 48 dp ([Android](https://developer.android.com/docs/quality-guidelines/core-app-quality)). Definizioni da 16 sp in su, rispettando la dimensione del carattere scelta nel sistema. [D]
- **Tablet** [D]: in orizzontale griglia da un lato e pannello dall'altro, invertibile per chi è mancino; in verticale griglia sopra e pannello sotto. Lo spazio in più serve a mostrare le definizioni, non a ingrandire tutto.
- **Gesto indietro** [D]: su Android parte dai bordi laterali e può disturbare il trascinamento del crucipuzzle. La griglia deve lasciare un margine o escludere quella zona.

## Conclusioni pratiche

1. Stessa struttura per i tre giochi: griglia, barra delle informazioni, comandi in basso.
2. Stesse regole per aiuti, errori, annulla e salvataggio: si imparano una volta.
3. Il salvataggio è la funzione più importante: va provato chiudendo l'app a forza, ruotando e aggiornando.

## Dubbi aperti

- Una sola partita in corso per gioco o più d'una (per esempio una per livello)?
- Quanto contano per te statistiche e tempo?
- Sei mancino? Usi di più il telefono o il tablet per giocare?
