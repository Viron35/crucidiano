# Crucidiano

App Android personale con parole crociate, crucipuzzle e sudoku, in stile giornale. Offline, installata a mano su cinque Samsung. Rispondi in italiano.

## Stato

Fase 4, tappa 1 di 10 completata e pubblicata (0.1.0 e 0.1.1, uguali, per provare l'aggiornamento), in attesa che l'utente la provi e approvi: app con prima pagina, impostazioni e informazioni; i tre giochi sono "in preparazione". Specifica approvata il 30 dicembre 2026. Aggiorna questa sezione a ogni tappa conclusa.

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
- La chiave di firma vive solo nei segreti di GitHub (`docs/CHIAVE.md`). `it.crucidiano.app` e la firma restano identici per sempre: cambiarli fa perdere le partite. `.github/controlla-chiave.sh` ferma la pubblicazione se l'impronta è diversa.
- Il manifest resta senza permesso Internet.
- Ogni modifica al database o al JSON di schemi e stati porta migrazione e test con un salvataggio della versione precedente.

## Convenzioni

- Nomi del dominio in italiano, gli stessi della specifica: `Partita`, `Schema`, `Stato`, `Mossa`, `Definizione`, `Livello`.
- Regole, generatori e mosse stanno in `motori`, Kotlin puro: funzioni pure, casualità ricevuta come parametro. La UI le chiama soltanto.
- Un errore di gioco diventa prima un test in `motori`, con il seme che lo riproduce.
- Le definizioni seguono le regole in `SPEC.md`, punto 9.3.

## Comandi

```bash
./gradlew :motori:test :app:testDebugUnitTest
./gradlew :app:lintRelease :app:assembleRelease
```

- I test di `app` rifanno le fotografie in `app/build/fotografie`: guardale dopo ogni modifica alla UI. `FotografieTest` controlla da solo i testi tagliati; ogni schermata nuova va aggiunta lì.
- L'SDK sta in `/opt/android-sdk`. L'emulatore qui non funziona (manca KVM): gira in GitHub Actions con `.github/prova-emulatore.sh`, e le sue foto stanno nel registro del job, in base64, sulle righe `FOTO <nome>`.
- Per pubblicare un APK aumenta `versionCode` e `versionName` in `app/build.gradle.kts`: GitHub Actions firma e crea la Release.
- Se Maven Central risponde 429 usa la copia di Google: `/root/.gradle/init.d/copia-maven-central.gradle`.
