# Piano di sviluppo

Dieci tappe, raggruppate nei cinque blocchi che hai indicato. Ogni tappa finisce con un'app installabile (la 7 riguarda solo i contenuti) e con una mia pausa: provi, mi dici, e solo dopo proseguo. I codici tra parentesi sono i criteri di [SPEC.md](SPEC.md#12-criteri-di-accettazione).

## Cosa serve da te prima di iniziare

1. **Approvare** la specifica, comprese le [proposte da confermare](SPEC.md#11-proposte-da-confermare).
2. **Creare la chiave di firma**, una volta sola: un comando sul tuo computer, poi due valori da incollare nei segreti della repo su GitHub: la [guida](CHIAVE.md) è passo per passo. Va conservata in due posti: se la perdi, gli aggiornamenti successivi richiedono di disinstallare l'app e le partite si perdono.
3. **Decidere il ramo principale.** Oggi quello della repo è `claude/exciting-hamilton-9xvg4x`, del vecchio progetto, e io lavoro su un altro. Consiglio di creare `main` da questo lavoro e renderlo principale. Lo faccio solo con il tuo via libera.

## Le tappe

### Blocco 1: struttura

**Tappa 1. App vuota ma vera**
- Preparazione dell'ambiente: SDK Android, progetto a moduli (`motori` e `app`; `strumenti` nasce alla tappa 4, con i primi contenuti da controllare), catalogo delle versioni.
- Aspetto: colori, caratteri, carta, filetti, pulsanti, icona.
- Prima pagina nelle tre disposizioni, con i tre giochi "in preparazione". Impostazioni funzionanti: penna, mano.
- GitHub Actions: compila, prova, firma e pubblica l'APK.
- Prove preliminari: fotografie delle schermate con Android 17; emulatore dentro GitHub Actions, che qui manca.
- **Provi tu**: installi, ruoti il tablet, cambi la penna, installi sopra la versione 0.1.1 e la penna scelta è rimasta. (C6, C7, C8, prima parte di C1)

### Blocco 2: sudoku

**Tappa 2. Sudoku giocabile**
- Generatore e risolutore a tecniche umane, quattro livelli.
- Schermata su telefono: penna, note, conflitti, annulla e ripeti, fine partita.
- Salvataggi, 5 partite aperte, riprendi. Registro delle partite finite.
- **Provi tu**: una partita per livello; chiudi l'app a metà e la ritrovi. (S1, S2, S5, C1-C5, C10)

**Tappa 3. Sudoku completo**
- Aiuti in tre gradini per tutte le tecniche, verifica, evidenziazioni, cifra tenuta attiva, vibrazione.
- Disposizioni tablet e mano invertita.
- "Cerca aggiornamenti" nelle impostazioni, richiesto il 30 dicembre 2026.
- **Provi tu**: un Esperto risolto solo con gli aiuti; sul tablet, nei due versi. L'aggiornamento dall'app si prova davvero con la versione dopo, la 0.4.0. (S3, S4, C6, C11)

### Blocco 3: crucipuzzle

**Tappa 4. Crucipuzzle giocabile**
- Ti mando le frasi per la chiave: le approvi o le correggi **prima** che entrino nell'app.
- Generatore con temi, misure, livelli e parole vietate.
- Schermata su telefono: trascinamento, due tocchi, ovali, elenco.
- **Provi tu**: trascinamento sul 12×12 e gesto Indietro vicino ai bordi. (P1-P6)

**Tappa 5. Crucipuzzle completo**
- Chiave da scrivere, aiuti, fine partita, disposizioni tablet.
- **Provi tu**: una partita intera per misura, anche con la S Pen.

### Blocco 4: parole crociate

**Tappa 6. Parole crociate giocabili**
- Generatore con il solo archivio web: schemi validi, ma con più parole di 2 lettere.
- Schermata su telefono: tastiera, barra, elenco, matita, zoom del 13×13.
- Misura di quante parole servono davvero per ogni livello, prima di iniziare la revisione.
- **Provi tu**: comodità della tastiera e dello zoom, il punto più incerto dell'interfaccia. (W1, W6)

**Tappa 7. Contenuti dal CSV**
- 2.000 parole di 3-5 lettere e circa 8.000 definizioni, in 3 o 4 lotti, con il metodo di [REVISIONE-CSV.md](REVISIONE-CSV.md).
- Le parole solo inglesi escono dall'archivio; gli inglesismi restano.
- **Provi tu**: leggi il campione del primo lotto. Se il tono o la severità non vanno, correggo il metodo prima di fare gli altri. (W5, W7)

**Tappa 8. Parole crociate complete**
- Archivio completo, controllo della qualità degli schemi, riserva se serve (misurata: non serve).
- Verifica, aiuti, "Segnala", disposizioni tablet con i due elenchi.
- Guida "Come si gioca" nei tre giochi, chiesta dopo la tappa 7.
- **Provi tu**: una partita per formato e livello. (W2, W3, W4)

### Blocco 5: funzioni comuni e rifinitura

**Tappa 9. Statistiche e file**
- Pagina delle statistiche, con tutte le partite finite dalla tappa 2.
- Cronologia delle partite finite, che si possono rivedere (richiesta il 31 dicembre 2026).
- Esporta e importa, unione tra dispositivi.
- **Provi tu**: una partita iniziata sul telefono e finita sul tablet. (E1-E3)

**Tappa 10. Versione 1.0**
- Animazioni, timbro, casi limite, fluidità, consumo a schermo fermo.
- Tutti i criteri ripassati uno per uno, con l'esito.
- **Provi tu**: qualche giorno di uso normale su tutti i dispositivi. (C1-C10)

## Cosa trovi alla fine di ogni tappa

- Test eseguiti e fotografie delle schermate nei quattro formati: S24-S26, S26 Ultra, Tab S9 verticale e orizzontale.
- Codice salvato sul ramo e APK firmato tra le Release della repo.
- Come installarlo e cosa provare, in pochi punti.
- Un resoconto diviso in: funziona, non funziona, non verificato.

## Rischi

| Rischio | Quando si scopre | Cosa facciamo |
|---|---|---|
| Fino alla tappa 9 non c'è esportazione | da subito | gli aggiornamenti conservano le partite; non disinstallare l'app. Se preferisci, anticipo l'esportazione alla tappa 3 |
| Creazione lenta sul telefono | tappe 2, 4, 6 | riserva di schemi preparata in anticipo |
| Gesto Indietro durante il trascinamento | tappa 4 | margini più larghi; restano i due tocchi |
| Zoom scomodo sul 13×13 | tappa 6 | vista che parte ingrandita, scelta che avevi scartato ma resta possibile |
| Minuti gratuiti di GitHub Actions esauriti: 2.000 al mese per tutte le repo private dell'account, più 500 MB per i file temporanei | se GitHub avvisa che stanno finendo (successo il 31 dicembre 2026) | su GitHub solo emulatore, firma e pubblicazione, e solo per una versione nuova: circa 27 minuti invece di 37 |
| Installazione più complicata dal 2027 | quando Google estende le nuove regole | vale anche per gli aggiornamenti dall'app; resta libera l'installazione dal PC con ADB |

## Dopo la 1.0

Esperimento di scrittura con la S Pen, sudoku diagonale, altri lotti di parole, parole crociate per materia.
