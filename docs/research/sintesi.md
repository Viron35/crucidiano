# Sintesi della ricerca

30 dicembre 2026. Dettagli e fonti nei singoli file.

## Conclusioni

1. **Tecnologia**: Kotlin + Jetpack Compose, minimo Android 16, target 17. Tutti i tuoi dispositivi hanno o stanno ricevendo Android 17. ([android](android.md))
2. **Installazione**: in Italia oggi nessun blocco nuovo. Nel 2027 arriva la verifica degli sviluppatori, ma l'installazione via ADB resta libera. Va spento Auto Blocker di Samsung durante l'operazione.
3. **Salvataggi**: gli aggiornamenti li conservano solo se la chiave di firma è sempre la stessa. Perderla significa ricominciare da zero.
4. **Sudoku**: il generatore del tuo progetto web è veloce e sempre a soluzione unica, ma Facile e Medio si somigliano ed Esperto non è garantito risolvibile con la logica. Serve un risolutore più ricco, utile anche per gli aiuti. ([sudoku](sudoku.md))
5. **Crucipuzzle**: il generatore web funziona sempre (341 prove su 341) e con ogni materia. Si può riscrivere quasi com'è. ([crucipuzzle](crucipuzzle.md))
6. **Parole crociate**: il tuo archivio (7.976 parole, 40.912 definizioni con livelli e materie) basta per schemi validi, ma con troppe caselle nere e parole di 2 lettere. Con più parole corte migliora molto. ([parole crociate](parole-crociate.md))
7. **Stile**: contano tipografia, filetti e penna; la texture deve essere appena percepibile. ([stile](stile-visivo.md))

## ⚠️ Rischi da conoscere

- **Il CSV** sembra il dataset accademico Cruciverb-IT: licenza di sola ricerca e definizioni con ogni probabilità prese anche da riviste. Usarne le definizioni contrasta con la tua regola di non copiarle. Consiglio di usarlo solo come elenco di parole.
- **Emulatore**: qui non è utilizzabile. Il controllo sui dispositivi reali dipende da te.
- **S Pen**: riconoscere una lettera per casella è incerto. Va provato prima di prometterlo.

## Decisioni da prendere nella Fase 2

| Sessione | Decisioni principali |
|---|---|
| **App** | nome; partite in corso per gioco; statistiche; esporta/importa; chi firma gli APK |
| **Parole crociate** | uso del CSV; formati (11×11, 13×13, 15×11); pacchetto pronto o generatore; aiuti e controllo errori |
| **Crucipuzzle** | temi; dimensioni; chiave parola o frase; modalità a definizioni |
| **Sudoku** | quattro o cinque livelli; variante diagonale; quante tecniche spiegare |
| **Stile e tablet** | livello di realismo; colore della penna; tema scuro; suoni e vibrazione; S Pen subito o dopo |
| **Priorità** | cosa entra nella prima versione |
