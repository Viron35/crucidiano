# Crucidiano — Piano di sviluppo v1

## Fase 4.1 — Struttura del progetto

Obiettivo: progetto Android compilabile con schermata vuota.

- [ ] Creare progetto Android con Gradle (Kotlin DSL)
- [ ] Configurare: minSdk 34, targetSdk 35, Jetpack Compose BOM
- [ ] Dipendenze: Compose Material 3, Compose Adaptive, Room, Navigation
- [ ] Struttura package: `ui`, `ui.theme`, `ui.home`, `ui.crociate`, `ui.crucipuzzle`, `ui.sudoku`, `data`, `data.db`, `domain`, `domain.crociate`, `domain.crucipuzzle`, `domain.sudoku`
- [ ] Tema inchiostro: colori light/dark, tipografia (Italiana, Noto Serif, Caveat, Roboto), forme (angoli vivi)
- [ ] Includere i font OFL nell'APK (`res/font/`)
- [ ] Navigazione base: Home → Crociate / Crucipuzzle / Sudoku
- [ ] Schermata Home "prima pagina": testata Crucidiano, data, tre giochi come titoli
- [ ] Build e installazione via ADB su un dispositivo (o emulatore)

Criterio di completamento: l'app si installa, si apre, mostra la home e naviga verso le tre schermate vuote.

## Fase 4.2 — Sudoku

Obiettivo: sudoku giocabile con tutti i 5 livelli.

- [ ] Generatore: griglia completa valida (backtracking randomizzato)
- [ ] Rimozione caselle con verifica unicità della soluzione
- [ ] Valutazione difficoltà con solver che simula tecniche umane (singoli nudi, nascosti, coppie, incastri)
- [ ] 5 livelli di difficoltà
- [ ] UI griglia 9×9 con caselle distinguibili (dati vs inseriti, font diversi)
- [ ] Pad numerico 1-9 custom (stile inchiostro)
- [ ] Selezione casella, inserimento numero, cancellazione
- [ ] Note (pencil marks) manuali con auto-pulizia
- [ ] Toggle modalità note
- [ ] Evidenziazione: numero selezionato, riga/colonna/riquadro, conflitti
- [ ] Annulla/ripeti (stack di azioni)
- [ ] Aiuto: rivela casella (segna "con aiuto")
- [ ] Timer (facoltativo, visibile)
- [ ] Auto-save (Room o SavedStateHandle)
- [ ] Schermata completamento
- [ ] Vibrazione aptica all'inserimento
- [ ] Fade-in lettere (~150ms)
- [ ] Generazione off-thread con indicatore di caricamento

Criterio di completamento: si può giocare una partita di sudoku dall'inizio alla fine su tutti e 5 i livelli. Le note funzionano. Il salvataggio sopravvive alla chiusura dell'app.

## Fase 4.3 — Crucipuzzle

Obiettivo: crucipuzzle giocabile con temi, livelli e chiave segreta.

- [ ] Generatore: scelta parole per tema/materia dall'archivio
- [ ] Piazzamento parole (più lunghe prima, direzioni per livello)
- [ ] Riempimento lettere rimanenti con la chiave segreta
- [ ] Verifica: ogni parola compare una sola volta
- [ ] Dimensioni griglia adattive (telefono vs tablet, per livello)
- [ ] 5 livelli di difficoltà (dimensione, direzioni)
- [ ] UI griglia con lettere
- [ ] Selezione parola tramite trascinamento (drag)
- [ ] Tratto visivo sopra le lettere della parola trovata
- [ ] Elenco parole da trovare (barrate quando trovate)
- [ ] Scelta tema/materia prima della partita
- [ ] Rivelazione chiave segreta al completamento
- [ ] Aiuto: pulsante "rivela parola"
- [ ] Tastiera A-Z custom (per eventuale input alternativo, se necessario)
- [ ] Auto-save
- [ ] Vibrazione aptica
- [ ] Fade-in
- [ ] Generazione off-thread

Criterio di completamento: si può giocare una partita di crucipuzzle. Le parole si selezionano trascinando. La chiave segreta appare alla fine.

## Fase 4.4 — Parole crociate

Obiettivo: parole crociate giocabili con schema italiano, livelli e aiuti.

- [ ] Importare archivio parole/definizioni dal progetto web (convertire JS → formato Room o JSON)
- [ ] Pipeline pulizia CSV: rimuovere duplicati, filtrare qualità, integrare nell'archivio
- [ ] Generatore: layout griglia con caselle nere (stile italiano, non simmetrico)
- [ ] Riempimento con backtracking e indice per lunghezza/lettera
- [ ] Dimensioni variabili per livello (7×7 → 15×15)
- [ ] UI griglia con caselle bianche/nere, numeri di definizione
- [ ] Tastiera A-Z custom
- [ ] Selezione casella, cambio direzione (secondo tocco)
- [ ] Auto-avanzamento dopo inserimento lettera
- [ ] Definizione corrente sopra la tastiera
- [ ] Layout tablet: due pannelli (griglia + elenco definizioni)
- [ ] Pinch-to-zoom per griglie grandi su telefono
- [ ] Aiuti progressivi: controlla lettera, rivela lettera, rivela parola
- [ ] Partita segnata "con aiuto" se si usano aiuti
- [ ] Auto-save
- [ ] Vibrazione aptica
- [ ] Fade-in
- [ ] Generazione off-thread

Criterio di completamento: si può giocare una partita di parole crociate dallo schema generato. Le definizioni appaiono. Gli aiuti funzionano. Il layout tablet mostra due pannelli.

## Fase 4.5 — Rifinitura

Obiettivo: app completa e pronta per l'uso quotidiano.

- [ ] Statistiche: schermata con completate, tempo medio, miglior tempo, percentuale
- [ ] Statistiche separate per gioco e per livello
- [ ] Tema scuro: verifica contrasto, caselle griglia chiare su sfondo scuro
- [ ] Test su tutti e 5 i dispositivi target (o emulatori con risoluzioni corrispondenti)
- [ ] Test rotazione e split-screen: lo stato si preserva
- [ ] Test S Pen su S26 Ultra e Tab S9 (hover, precisione selezione)
- [ ] Performance generazione: il cruciverba più grande si genera in <5 secondi
- [ ] Pulizia: rimuovere log, debug, TODO
- [ ] Build APK firmato con keystore dedicato
- [ ] Documentare procedura di firma e aggiornamento (keystore fuori dal repo)
- [ ] Installare su un dispositivo reale e giocare

Criterio di completamento: l'APK firmato si installa via ADB. Tutti e tre i giochi funzionano in light e dark, portrait e landscape, telefono e tablet.
