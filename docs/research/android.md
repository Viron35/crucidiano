# Sviluppo Android e dispositivi

## Dispositivi target

### Samsung Galaxy S24
- **Schermo:** 6.2" Dynamic AMOLED 2X, FHD+ 1080×2340, 120 Hz, ~416 ppi
- **Rapporto:** 19.5:9
- **Luminosità picco:** 2600 nit
- **Android al lancio:** Android 14, One UI 6.1
- **S Pen:** No (nessun modello S24 ha la S Pen integrata)
- **Fonte:** [Samsung Support](https://www.samsung.com/ae/support/mobile-devices/what-are-the-sizes-and-the-resolution-of-the-new-s24-series), [GSMArena](https://gsmarena.com/samsung_galaxy_s24-12773.php)

### Samsung Galaxy S25
- **Schermo:** 6.2" Dynamic LTPO AMOLED 2X, FHD+ 1080×2340, 120 Hz, ~416 ppi
- **Rapporto:** 19.5:9
- **Luminosità picco:** 2600 nit
- **Android al lancio:** Android 15, One UI 7
- **S Pen:** No
- **Fonte:** [Samsung Canada](https://www.samsung.com/ca/smartphones/galaxy-s25/specs/), [GSMArena](https://m.gsmarena.com/_galaxy_s25-13610.php)

### Samsung Galaxy S26
- **Schermo:** 6.3" (6.1" area visibile con angoli arrotondati), FHD+ (risoluzione esatta non confermata, presumibilmente 1080×2340)
- **Rapporto:** ~19.5:9
- **Android al lancio:** Android 17, One UI 9
- **S Pen:** No
- **Fonte:** [Samsung UK](https://www.samsung.com/uk/smartphones/galaxy-s26/compare/)

### Samsung Galaxy S26 Ultra
- **Schermo:** 6.9" (6.8" visibile) Dynamic AMOLED 2X, QHD+ 1440×3120, 120 Hz, ~498 ppi
- **Rapporto:** 19.5:9
- **Luminosità picco:** 2600 nit
- **Privacy Display:** Sì (prima al mondo su mobile)
- **Android al lancio:** Android 17, One UI 9
- **S Pen:** Sì, integrata
- **Fonte:** [TechRadar review](https://www.techradar.com/uk/phones/samsung-galaxy-phones/samsung-galaxy-s26-ultra-review), [Samsung Newsroom](https://news.samsung.com/global/samsung-unveils-galaxy-s26-series-the-most-intuitive-galaxy-ai-phone)

### Samsung Galaxy Tab S9
- **Schermo:** 11" (10.9" visibile) Dynamic AMOLED 2X, 2560×1600, 120 Hz
- **Rapporto:** 16:10
- **S Pen:** Sì, inclusa nella confezione (IP68)
- **Android al lancio:** Android 13, One UI 5.1
- **Aggiornamento attuale:** One UI 9.0 (Android 17), rollout dal 16 novembre 2026
- **Fonte:** [Samsung US](https://www.samsung.com/us/tablets/galaxy-tab-s9/), [Sammy Fans](https://www.sammyfans.com/2026/11/16/samsung-galaxy-tab-s9-one-ui-9-0-update/)

### Tabella riassuntiva

| Dispositivo | Schermo | Risoluzione | ppi | Rapporto | S Pen | Android |
|---|---|---|---|---|---|---|
| Galaxy S24 | 6.2" | 1080×2340 | 416 | 19.5:9 | No | 14→17 |
| Galaxy S25 | 6.2" | 1080×2340 | 416 | 19.5:9 | No | 15→17 |
| Galaxy S26 | 6.3" | ~1080×2340 | ~410 | ~19.5:9 | No | 17 |
| Galaxy S26 Ultra | 6.9" | 1440×3120 | 498 | 19.5:9 | Sì | 17 |
| Galaxy Tab S9 | 11" | 2560×1600 | 274 | 16:10 | Sì | 13→17 |

### Versione Android minima

Tutti i dispositivi elencati supportano Android 17 (One UI 9). Il più vecchio è il Galaxy S24, lanciato con Android 14. **Consiglio: target minimo SDK = Android 14 (API 34).** Questo copre tutti e cinque i dispositivi senza alcun compromesso e permette di usare le API più recenti di Jetpack Compose.

*Nota: non serve supportare versioni più vecchie, dato che l'app è solo per questi dispositivi.*

---

## Linee guida ufficiali Android

### Architettura e qualità
- **Fonte:** [developer.android.com/develop/ui/compose/layouts/adaptive](https://developer.android.com/develop/ui/compose/layouts/adaptive)
- Usare le **window size classes** (compact, medium, expanded) per decidere il layout
- Il layout si basa sulla **dimensione della finestra dell'app**, non dello schermo del dispositivo
- Usare `currentWindowAdaptiveInfo()` dalla libreria Material 3 Adaptive
- Layout canonici: `ListDetailPaneScaffold`, `SupportingPaneScaffold`
- Testare a tutte le dimensioni (compact, medium, expanded)

### Rotazione, schermo diviso e finestre ridimensionabili
- **Fonte:** [Android multi-window](https://developer.android.com/develop/ui/views/layout/support-multi-window-mode), [Desktop windowing](https://developer.android.com/develop/ui/compose/layouts/adaptive/support-desktop-windowing)
- Non bloccare l'orientamento: in desktop windowing, le app con orientamento bloccato vengono comunque ridimensionate liberamente
- In Compose, `LocalConfiguration.current` si aggiorna automaticamente ai cambi di configurazione
- Solo cambi significativi di dimensione ricreano l'Activity; cambi piccoli no
- Da Android 10+ tutte le attività restano in stato RESUMED in multi-window (multi-resume)
- Salvare lo stato è **essenziale**: con il ridimensionamento freeform, i configuration change avvengono a ogni resize
- Testare dal più piccolo al più grande ridimensionamento

### Conclusioni pratiche
- **Telefoni (S24, S25, S26):** compact width (~6.2"), layout a pannello singolo, griglia che occupa tutto lo schermo
- **S26 Ultra:** compact/medium width (~6.9"), stessa logica dei telefoni ma più spazio per definizioni/indizi
- **Tab S9:** expanded width (11"), layout a due pannelli possibile (griglia + definizioni affiancate)
- Supportare rotazione e split-screen senza perdere la partita in corso

---

## S Pen: scrittura a mano

### Stato dell'arte
- **Samsung non offre un'API pubblica** per il riconoscimento della calligrafia con S Pen
  - Fonte: [Samsung Developer Forum](https://forum.developer.samsung.com/t/s-pen-handwriting-recognition/28287)
  - L'SDK S Pen Remote fornisce solo coordinate e stato del pulsante laterale
  - Il servizio HandwritingService di Samsung è un'app di sistema, non un'API documentata

### Google ML Kit Digital Ink Recognition
- **Fonte:** [developers.google.com/ml-kit/vision/digital-ink-recognition](https://developers.google.com/ml-kit/vision/digital-ink-recognition)
- Funziona **completamente offline** dopo il download del modello (~20 MB per lingua)
- Supporta 300+ lingue e 25+ sistemi di scrittura
- Input: sequenza di tratti (coordinate x, y, timestamp) → output: testo Unicode
- Integrazione: `com.google.mlkit:digital-ink-recognition`
- **Da verificare:** supporto specifico per l'italiano (tag `it-IT`), accuratezza con singole lettere e cifre

### Cosa è realistico
- **Fattibile:** usare ML Kit per riconoscere una singola lettera o cifra scritta con S Pen (o dito) su una casella
- **Problematico:** l'accuratezza per singoli caratteri (soprattutto lettere brevi) potrebbe essere bassa, perché ML Kit è ottimizzato per parole intere
- **Alternativa più semplice:** trattare la S Pen come un puntatore preciso per selezionare caselle e usare la tastiera per l'input. Il valore aggiunto principale della S Pen sarebbe la **precisione nella selezione** (crucipuzzle) e nella navigazione, non la scrittura

### Mia deduzione
Per un'app personale, la complessità del riconoscimento calligrafico è alta e il vantaggio è marginale rispetto alla tastiera. Consiglio di rimandare la scrittura a mano alla v2 e concentrarsi sulla S Pen come strumento di selezione precisa, specialmente nel crucipuzzle.

---

## Installazione senza Play Store

### Situazione attuale (dicembre 2026)
- **Nuova regola Google (dal 30 settembre 2026):** i dispositivi Android certificati richiedono la "developer verification" per le app sideloaded
  - Fonte: [Android Authority](https://www.androidauthority.com/p-3652845/), [Digital Trends](https://www.digitaltrends.com/phones/the-sideloading-workaround-google-promised-months-ago-is-finally-rolling-out/)
- **ADB rimane completamente aperto:** l'installazione via ADB (cablato o wireless) non è soggetta a restrizioni
  - Fonte: [Android Authority](https://androidauthority.com/how-to-bypass-android-developer-verification-sideloading-rules-3718002)
- **Shizuku:** alternativa che usa il debug wireless on-device, funziona come ADB
- **Google Play Protect** analizza comunque le app sideloaded

### Procedura di installazione
1. Firmare l'APK con una chiave propria (keystore)
2. Abilitare il debug USB sul dispositivo
3. `adb install app.apk` per la prima installazione
4. `adb install -r app.apk` per gli aggiornamenti (mantiene i dati se la firma è la stessa)
5. Se la firma cambia, serve `adb install -r -d` oppure disinstallare prima (perdendo i dati)

### Aggiornamenti senza perdere i dati
- Finché la **chiave di firma è la stessa**, l'aggiornamento via ADB preserva tutti i dati dell'app
- **Fondamentale:** conservare il keystore in un luogo sicuro e NON metterlo nel repository
- Se il versionCode dell'APK nuovo è maggiore o uguale a quello installato, l'aggiornamento funziona

### Mia deduzione
Per uso personale, ADB è la via più semplice e non ha restrizioni. Per rendere l'aggiornamento più comodo si potrebbe considerare un piccolo meccanismo di auto-update (scarica APK da un link privato), ma è una complessità evitabile per pochi dispositivi.

---

## Confronto stack di sviluppo

### Kotlin + Jetpack Compose (Android nativo)
- **Pro:**
  - Accesso diretto a tutte le API Android (S Pen, multi-window, Material 3 Adaptive)
  - Layout adattivi con window size classes integrati
  - Performance nativa, nessun overhead di runtime
  - Tooling maturo (Android Studio, preview, test)
  - L'app è solo Android: il cross-platform non serve
- **Contro:**
  - Solo Android (non rilevante per questo progetto)
  - Curva di apprendimento se non si conosce Kotlin
- **Per questo progetto:** ★★★★★

### Flutter (+ Flame per 2D)
- **Pro:**
  - Hot reload veloce
  - Flame engine per giochi 2D (sprite, animazioni, collisioni)
  - Cross-platform (non serve qui)
- **Contro:**
  - Accesso alle API native (S Pen, multi-window) richiede plugin o piattaform channels
  - Layout adattivi tablet meno integrati rispetto a Compose
  - Runtime Dart aggiunge peso all'APK
  - Flame è sovradimensionato per griglie statiche
- **Per questo progetto:** ★★★☆☆

### Godot (game engine)
- **Pro:**
  - Eccellente per 2D: puzzle, platformer, giochi a griglia
  - Editor integrato, GDScript semplice
  - Open source, gratuito
- **Contro:**
  - Build più pesanti del nativo
  - Scarso supporto per layout adattivi Android (window size classes, multi-window)
  - Accesso alle API Android richiede plugin custom
  - Sovradimensionato: l'app è essenzialmente un'interfaccia a griglia, non un gioco con sprite o fisica
- **Per questo progetto:** ★★☆☆☆

### Raccomandazione
**Kotlin + Jetpack Compose** è la scelta migliore per questo progetto. I tre giochi sono essenzialmente griglie interattive con testo, non giochi 2D con sprite o animazioni complesse. Compose offre:
- Layout adattivi nativi per i 5 dispositivi target
- Accesso diretto a S Pen e multi-window
- APK leggero
- Nessuna dipendenza da runtime esterni
- Il progetto web esistente dimostra che la logica dei giochi è semplice e non richiede un game engine

---

## Dubbi aperti
1. **Galaxy S26 base:** risoluzione esatta non confermata (probabilmente FHD+ 1080×2340)
2. **ML Kit italiano:** verificare che il modello `it-IT` esista e funzioni bene con singoli caratteri
3. **Developer verification:** come si comporta esattamente su dispositivi Samsung con One UI 9? Va testato
4. **Compose Adaptive Layouts 1.2:** verificare se è uscita la versione stabile (era in beta a settembre 2025)
