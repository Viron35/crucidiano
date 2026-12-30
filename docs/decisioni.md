# Decisioni di progetto

Ogni decisione riporta: scelta, motivo, alternative scartate.

---

## Round 1 — Le basi

### D1. Nome dell'app
**Scelta:** Crucidiano
**Motivo:** breve, originale, unisce "cruciverba" e "quotidiano", funziona come testata di giornale.

### D2. Sfida giornaliera
**Scelta:** No. Partite generate su richiesta, quando l'utente vuole giocare.
**Scartate:** sfida giornaliera per tutti i giochi (A), solo sudoku e crucipuzzle (B).

### D4. Sincronizzazione tra dispositivi
**Scelta:** A — Progressi separati. Ogni dispositivo ha i suoi salvataggi.
**Motivo:** zero complessità per un'app personale su pochi dispositivi.
**Scartate:** esportazione manuale (B), sincronizzazione automatica (C).

### D5. Orientamento
**Scelta:** C — Rotazione libera ovunque, layout ottimizzato per portrait su telefono.
**Motivo:** rispetta le linee guida Android, non sorprende l'utente.
**Scartate:** libero senza ottimizzazione (A), portrait bloccato su telefono (B).

### D6. S Pen nella v1
**Scelta:** A — S Pen come puntatore preciso (selezione, hover, trascinamento). Input lettere/numeri via tastiera.
**Motivo:** quasi gratis da supportare, valore aggiunto nella precisione senza la complessità di ML Kit.
**Scartate:** rimandare tutto alla v2 (B).

### D7. Stile schema parole crociate
**Scelta:** A — Italiano classico (non simmetrico, 2 lettere ammesse, Orizzontali/Verticali).
**Motivo:** è lo stile delle riviste italiane e del progetto web esistente.
**Scartate:** americano (B), ibrido (C).

### D14. Temi crucipuzzle
**Scelta:** C — Misto. Il giocatore sceglie un tema (dalle 18 materie dell'archivio) o gioca con parole casuali.
**Motivo:** varietà e rigiocabilità, l'archivio web ha già le materie taggate.
**Scartate:** solo temi (A), solo materie senza scelta (B).

### D15. Varianti sudoku
**Scelta:** A — Solo 9×9 classico nella v1.
**Motivo:** i 5 livelli di difficoltà coprono un'ampia gamma. Le varianti aggiungono complessità al generatore e all'interfaccia.
**Scartate:** 9×9 + mini (B), 9×9 + varianti (C).

### D19. Stile visivo / texture
**Scelta:** B stilizzato, con riferimento allo stile "inchiostro" di temi-minimal.
**Riferimento:** monocromo, gerarchia con dimensione del testo e filetti sottili, zero decorazione, angoli vivi, nessuna texture di carta. Colore solo per errori. Light: sfondo quasi bianco, testo quasi nero. Dark: sfondo nero, testo chiaro.
**Scartate:** realistico con grana (A), minimalista generico (C).

### D21. Suoni e vibrazione
**Scelta:** B — Solo vibrazione aptica, breve e discreta (come la tastiera Android).
**Motivo:** feedback senza disturbare.
**Scartate:** silenzio totale (A), suoni + vibrazione (C), opzionale (D).

---

## Round 2 — Dettagli di gioco e interfaccia

### D3. Statistiche
**Scelta:** B — Moderate. Partite completate, tempo medio, miglior tempo per livello, percentuale completamento.
**Scartate:** minime (A), dettagliate con grafici (C).

### D8. Dimensioni griglie parole crociate
**Scelta:** D — Variabili per livello. Piccole per principianti, grandi per esperti.
**Motivo:** copre sia il telefono (griglie piccole senza zoom) sia il tablet (griglie grandi comode).
**Scartate:** fisse piccole (A), fisse medie (B), fisse grandi (C).

### D9. Origine contenuti parole crociate
**Scelta:** B — Archivio web (41K curate) come base + CSV (447K) dopo pulizia e verifica qualità.
**Motivo:** più varietà senza sacrificare la qualità.
**Scartate:** solo archivio web (A), solo CSV (C).

### D10. Tastiera
**Scelta:** C — Ibrida. Tastiera custom con solo lettere A-Z per crociate/crucipuzzle, pad numerico 1-9 per sudoku.
**Motivo:** compatta, niente distrazioni, nello stile inchiostro.
**Scartate:** custom solo lettere per tutto (A), tastiera di sistema (B).

### D12. Dimensioni griglie crucipuzzle
**Scelta:** C — Adattive. Telefono: 8→12. Tablet: 8→15.
**Motivo:** caselle toccabili su telefono (min ~25dp), sfida massima su tablet.
**Scartate:** come il web 8→15 ovunque (A), ridotte 8→12 ovunque (B).

### D16. Auto-note sudoku
**Scelta:** A + C — Note manuali con auto-pulizia. Il giocatore le inserisce, ma quando conferma un numero le note obsolete nella stessa riga/colonna/riquadro si rimuovono.
**Motivo:** l'auto-compilazione toglie ragionamento; l'auto-pulizia è solo comodità.
**Scartate:** solo manuali senza pulizia (A solo), auto-compilazione (B).

### D17. Aiuti sudoku con spiegazione
**Scelta:** C — Rimandati alla v2. Nella v1 solo "rivela questa casella".
**Motivo:** il solver che spiega passo per passo è un progetto nel progetto.
**Scartate:** spiegazioni nella v1 (A), rivela semplificato nella v1 (B).

### D18. Generazione puzzle
**Scelta:** A — Tutto in tempo reale. Genera lo schema quando il giocatore preme "nuova partita".
**Motivo:** schemi infiniti, zero peso nell'APK.
**Scartate:** pre-generati (B), misto (C).

### D20. Animazioni di scrittura
**Scelta:** B — Fade-in rapido (~150ms). Dissolvenza sottile all'inserimento.
**Motivo:** coerente con lo stile inchiostro, dà feedback senza essere appariscente.
**Scartate:** nessuna (A), scale-in (C).

### D22. Layout schermata iniziale
**Scelta:** A — Prima pagina di giornale. Testata "Crucidiano" grande con la data, tre giochi come "articoli" con titolo, filetti sottili tra le sezioni.
**Motivo:** coerente con lo stile inchiostro di temi-minimal, distintivo.
**Scartate:** lista essenziale (B), dashboard (C).

---

## Round 3 — Aiuti e completamento

### D11. Aiuti parole crociate
**Scelta:** B — Progressivi. 1) controlla una lettera, 2) rivela una lettera, 3) rivela una parola intera. La partita viene segnata "con aiuto" nelle statistiche.
**Motivo:** rete di sicurezza senza togliere la sfida, permette di distinguere i completamenti puliti.
**Scartate:** solo controllo errori (A), liberi senza penalità (C), nessun aiuto (D).

### D13. Aiuti crucipuzzle
**Scelta:** Solo su richiesta da un pulsante. L'aiuto rivela la posizione di una parola dall'elenco.
**Motivo:** il crucipuzzle è frustrante quando mancano 1-2 parole. Un pulsante esplicito mantiene il controllo del giocatore.

### D23. Priorità v1 vs v2
**Scelta:** A — Confermata la suddivisione.

**v1 (prima release):**
- Tre giochi funzionanti: crociate, crucipuzzle, sudoku
- Stile inchiostro (light + dark), riferimento temi-minimal
- Tastiera custom ibrida (lettere A-Z + pad 1-9)
- Griglie variabili per livello (crociate), adattive per dispositivo (crucipuzzle)
- S Pen come puntatore preciso
- Aiuti progressivi (crociate) + rivela parola su richiesta (crucipuzzle) + rivela casella (sudoku)
- Note manuali con auto-pulizia (sudoku)
- Generazione in tempo reale
- Statistiche moderate
- Home "prima pagina di giornale"
- Vibrazione aptica
- Fade-in lettere (~150ms)
- Contenuti: archivio web + CSV pulito

**v2 (futura):**
- Aiuti sudoku con spiegazione del ragionamento
- Varianti sudoku (killer, diagonale, mini)
- Scrittura a mano con S Pen (ML Kit)
- Eventuale esportazione/sincronizzazione progressi
