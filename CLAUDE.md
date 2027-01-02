# Crucidiano

App Android personale con parole crociate, crucipuzzle e sudoku, in stile giornale. Si gioca offline; installata a mano su cinque Samsung. Rispondi in italiano.

## Stato

Fase 4 conclusa: tutte le 10 tappe approvate, versione 1.0.0 del 31 dicembre 2026. I tre giochi completi con guida, aiuti e verifica, parole fuori elenco nel crucipuzzle, aggiornamento dall'app, cronologia, statistiche e file delle partite. Animazioni a penna. Esito dei criteri in `docs/criteri-1.0.md`. Da qui in poi piccole versioni, su richiesta: approvate la 1.1.0 (animazioni che si spengono, figure più grandi in prima pagina), la 1.2.0 (livello Estremo del crucipuzzle), la 1.3.0 (CSV pulito dall'utente) e la 1.3.1 (14.719 parole solo del crucipuzzle, con le regole grammaticali dell'utente; 58.855 quelle con definizione). Specifica approvata il 30 dicembre 2026. Aggiorna questa sezione a ogni versione approvata.

## Dove guardare

- `docs/SPEC.md`: prima di scrivere o cambiare qualsiasi comportamento, schermata, formato o colore.
- `docs/PIANO.md`: all'inizio di ogni tappa, per contenuto, prove e criteri.
- `docs/decisioni.md`: quando stai per proporre un'alternativa; forse è già stata scartata, con il motivo.
- `docs/REVISIONE-CSV.md`: prima di aggiungere, togliere o correggere parole e definizioni.
- `docs/PULIZIA-PAROLE.md`: criteri, formato e file delle parole; quando l'utente manda parole nuove, i controlli da fare.
- `docs/research/`: dati e misure dietro le scelte.

## Regole

- Le scelte di prodotto sono dell'utente: proponi un'opzione consigliata con il motivo, poi aspetta. Una scelta nuova si scrive in `decisioni.md` e in `SPEC.md` nello stesso commit.
- Una tappa per volta. Finisce con test, fotografie nei quattro formati, commit, push, APK, istruzioni per installare e un resoconto diviso in funziona / non funziona / non verificato. Poi fermati.
- Scegli la soluzione più semplice; una libreria nuova va motivata nel commit.
- La repo contiene il CSV e resta privata.
- La chiave di firma vive solo nei segreti di GitHub (`docs/CHIAVE.md`). `it.crucidiano.app` e la firma restano identici per sempre: cambiarli fa perdere le partite. `.github/controlla-chiave.sh` ferma la pubblicazione se l'impronta è diversa.
- La rete si usa solo in `Aggiornatore.kt`, dopo un tocco su "Cerca aggiornamenti". `CHIAVE_AGGIORNAMENTI`, di sola lettura, vive nei segreti di GitHub e finisce nell'APK: l'APK non si dà ad altri.
- Ogni modifica al database o al JSON di schemi e stati porta migrazione e test con un salvataggio della versione precedente.

## Convenzioni

- Nomi del dominio in italiano, gli stessi della specifica: `Partita`, `Schema`, `Stato`, `Mossa`, `Definizione`, `Livello`.
- Regole, generatori e mosse stanno in `motori`, Kotlin puro: funzioni pure, casualità ricevuta come parametro. La UI le chiama soltanto.
- Parole, frasi e parole vietate stanno in `contenuti/`. `strumenti` le controlla e ne fa l'archivio dell'app a ogni compilazione: un errore la ferma e dice file e riga. `contenuti/originali` non si modifica.
- I nomi dei test non hanno lettere accentate: qui la compilazione fallisce.
- Un errore di gioco diventa prima un test in `motori`, con il seme che lo riproduce.
- Le definizioni seguono le regole in `SPEC.md`, punto 9.3.

## Comandi

```bash
./gradlew :motori:test :strumenti:test :app:testDebugUnitTest
./gradlew :app:lintRelease :app:assembleRelease
```

- I test di `app` rifanno le fotografie in `app/build/fotografie`: guardale dopo ogni modifica alla UI. `FotografieTest` controlla da solo i testi tagliati; ogni schermata nuova va aggiunta lì.
- L'SDK sta in `/opt/android-sdk`. L'emulatore qui non funziona (manca KVM): gira in GitHub Actions con `.github/prova-emulatore.sh`, e le sue foto stanno nel registro del job, in base64, sulle righe `FOTO <nome>`.
- Si lavora e si pubblica dal ramo `claude/…`. `main` si aggiorna a ogni tappa approvata dall'utente.
- Per pubblicare un APK aumenta `versionCode` e `versionName` in `app/build.gradle.kts`: GitHub Actions prova sull'emulatore, firma e crea la Release. Ogni pubblicazione costa circa 27 dei minuti gratuiti di Actions, un invio senza versione nuova uno solo: raggruppa le correzioni in poche versioni.
- GitHub non ripete né test né lint: prima di ogni invio che tocca il codice eseguili tutti qui, sul codice che stai per inviare.
- Se Maven Central risponde 429 usa la copia di Google: `/root/.gradle/init.d/copia-maven-central.gradle`.
