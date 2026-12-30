# Crucidiano

App Android personale con parole crociate, crucipuzzle e sudoku, in stile giornale. Offline, installata a mano su cinque Samsung. Rispondi in italiano.

## Stato

Fase 3: specifica in attesa di approvazione. Il codice dell'app inizia solo dopo l'approvazione dell'utente. Aggiorna questa sezione a ogni tappa conclusa.

## Dove guardare

- `docs/SPEC.md`: prima di scrivere o cambiare qualsiasi comportamento, schermata, formato o colore.
- `docs/PIANO.md`: all'inizio di ogni tappa, per contenuto, prove e criteri.
- `docs/decisioni.md`: quando stai per proporre un'alternativa; forse è già stata scartata, con il motivo.
- `docs/research/`: dati e misure dietro le scelte.

## Regole

- Le scelte di prodotto sono dell'utente: proponi un'opzione consigliata con il motivo, poi aspetta. Una scelta nuova si scrive in `decisioni.md` e in `SPEC.md` nello stesso commit.
- Una tappa per volta. Finisce con test, fotografie nei quattro formati, commit, push, APK, istruzioni per installare e un resoconto diviso in funziona / non funziona / non verificato. Poi fermati.
- Scegli la soluzione più semplice; una libreria nuova va motivata nel commit.
- La repo contiene il CSV e resta privata.
- La chiave di firma vive solo nei segreti di GitHub. `it.crucidiano.app` e la firma restano identici per sempre: cambiarli fa perdere le partite.
- Il manifest resta senza permesso Internet.
- Ogni modifica al database o al JSON di schemi e stati porta migrazione e test con un salvataggio della versione precedente.

## Convenzioni

- Nomi del dominio in italiano, gli stessi della specifica: `Partita`, `Schema`, `Stato`, `Mossa`, `Definizione`, `Livello`.
- Regole, generatori e mosse stanno in `motori`, Kotlin puro: funzioni pure, casualità ricevuta come parametro. La UI le chiama soltanto.
- Un errore di gioco diventa prima un test in `motori`, con il seme che lo riproduce.
- Le definizioni seguono le regole in `SPEC.md`, punto 9.3.

## Comandi

Validi dalla tappa 1, quando il progetto esiste:

```bash
./gradlew :motori:test
./gradlew :app:testDebugUnitTest
./gradlew :strumenti:run
```

L'emulatore non funziona in questo ambiente (manca KVM): le schermate si controllano con le fotografie generate sulla JVM.
