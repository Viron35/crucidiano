# Crucidiano

App Android personale di enigmistica: parole crociate, crucipuzzle, sudoku. Non è pubblicata sul Play Store. La specifica è in SPEC.md, il piano di sviluppo in PIANO.md, le decisioni di prodotto in docs/decisioni.md.

## Stack

Kotlin + Jetpack Compose. SDK minimo: Android 14 (API 34). Nessun game engine, nessun framework cross-platform.

## Struttura

```
app/src/main/java/com/crucidiano/
  ui/           → schermate e composable
    theme/      → colori, tipografia, forme (stile inchiostro)
    home/       → schermata iniziale "prima pagina"
    crociate/   → parole crociate
    crucipuzzle/
    sudoku/
  domain/       → logica di gioco e generatori
    crociate/
    crucipuzzle/
    sudoku/
  data/         → persistenza, database, archivio parole
    db/
```

## Regole

- Non scrivere codice di gioco senza aver letto SPEC.md.
- Non aggiungere dipendenze senza motivo. Le dipendenze previste sono: Compose BOM, Material 3, Compose Adaptive, Room, Navigation. Nient'altro salvo necessità documentata.
- Non creare file README, documentazione aggiuntiva o commenti prolissi. La documentazione sta in SPEC.md, PIANO.md e docs/.
- Non copiare grafica, schemi o definizioni da app o riviste esistenti. Basarsi su app esistenti per pattern di interazione e UX va bene: non reinventare la ruota, personalizzarla.
- Il keystore di firma non va mai nel repository.

## Stile del codice

- Kotlin idiomatico. Preferire `val` a `var`, data class, sealed class, extension function.
- Composable: un file per schermata, composable ausiliari nello stesso file se piccoli, file separato se riusati.
- State hoisting: lo stato vive nel ViewModel, i composable sono stateless dove possibile.
- Nomi in inglese nel codice. Stringhe visibili all'utente in italiano (in `res/values/strings.xml` o hardcoded dove appropriato per un'app personale).
- I generatori (sudoku, crucipuzzle, crociate) sono funzioni pure in `domain/`. Nessuna dipendenza da Android. Testabili in isolamento.

## Stile visivo

Tema "inchiostro" (riferimento: temi-minimal/temi/inchiostro.css):
- Monocromo. Nessun colore tranne errori.
- Filetti sottili (1dp) come separatori. Border-radius: 0 ovunque.
- Tipografia per gerarchia: dimensione e peso, non colore o sfondo.
- Font: Italiana (titoli), Noto Serif (corpo), Caveat (input utente), Roboto (UI).
- Light: sfondo #FDFDFC, testo #111111, linee #DEDEDB.
- Dark: sfondo #000000, testo #F5F5F3, linee #2C2C2C. Caselle griglia chiare.

## Generatori

Tutti e tre i generatori lavorano off-thread (coroutine Dispatchers.Default) e non toccano la UI. Accettano parametri (livello, dimensione, tema) e restituiscono un oggetto puzzle immutabile.

- **Sudoku**: backtracking → rimozione con verifica unicità → valutazione tecnica.
- **Crucipuzzle**: scelta parole per tema → piazzamento → riempimento con chiave → verifica.
- **Crociate**: layout caselle nere → riempimento backtracking con indice parole → assegnazione definizioni.

## Contenuti

L'archivio parole/definizioni è in `data/`. Viene dal progetto web (enigmistica-main) convertito in formato Room o JSON. Il CSV supplementare va pulito prima dell'integrazione. Le regole dell'archivio web sono documentate nel suo CLAUDE.md (in /tmp/claude-0/s/212572162935/scratchpad/enigmistica/enigmistica-main/CLAUDE.md).

## Test

- I generatori hanno unit test (JUnit) che verificano: soluzione unica (sudoku), chiave corretta (crucipuzzle), nessuna parola duplicata (crociate).
- I test non richiedono Android (logica pura in `domain/`).
- Il test UI si fa installando l'APK su un dispositivo reale o emulatore.

## Build e installazione

```bash
./gradlew assembleRelease
adb install -r app/build/outputs/apk/release/app-release.apk
```

Il keystore è fuori dal repository. La procedura di firma è documentata a parte.
