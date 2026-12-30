# Android e dispositivi

Ricerca del 30 dicembre 2026. Legenda: **[V]** verificato su fonte ufficiale, **[S]** da fonte secondaria, **[D]** mia deduzione o conoscenza non riverificata.

## 1. I tuoi dispositivi

| | Schermo | Risoluzione | Refresh | S Pen | Android / One UI oggi |
|---|---|---|---|---|---|
| Galaxy S24 | 6,2" [S] | 2340×1080 [S] | 1-120 Hz [S] | no [D] | 17 / One UI 9, da ottobre 2026 [S] |
| Galaxy S25 | 6,2" [V] | 2340×1080 (FHD+) [V] | 120 Hz [V] | no [D] | 17 / One UI 9, da ottobre 2026 [S] |
| Galaxy S26 | 6,3" [V] | 2340×1080 [V] | 1-120 Hz [V] | no [D] | 17 / One UI 9, dal 16 settembre 2026 [S] |
| Galaxy S26 Ultra | 6,9" [V] | 3120×1440 (QHD+) [V] | 120 Hz [V] | **sì, integrata** [V], senza Bluetooth [S] | 17 / One UI 9, dal 16 settembre 2026 [S] |
| Galaxy Tab S9 | 11" [D] | 2560×1600 [S] | 120 Hz [S] | **sì, in dotazione** [D] | 17 / One UI 9, da novembre 2026: prima Corea, poi Europa [S] |

Fonti: [S26 e S25, Samsung UK](https://www.samsung.com/uk/support/mobile-devices/what-are-the-differences-between-the-galaxy-s26-and-s25-series/), [S26 Ultra, Samsung UK](https://www.samsung.com/uk/mobile-phone-buying-guide/introducing-samsung-galaxy-s26/), [S24 e S26, PhoneArena](https://www.phonearena.com/reviews/samsung-galaxy-s26-vs-galaxy-s24_id7728), [S Pen S26 Ultra, GSMArena](https://www.gsmarena.com/dont_expect_bluetooth_features_on_the_galaxy_s26_ultras_s_pen-news-71669.php), [Tab S9, Wikipedia](https://en.wikipedia.org/wiki/Samsung_Galaxy_Tab_S9), [One UI 9, 9to5Google](https://9to5google.com/2026/09/16/samsung-android-17-one-ui-9-update-list/), [One UI 9 su S24, GSMArena](https://www.gsmarena.com/samsung_rolls_out_stable_one_ui_9_based_on_android_17_to_the_galaxy_s24_series_galaxy_z_fold6_and_fl-news-74932.php), [One UI 9 su Tab S9, SamMobile](https://www.sammobile.com/news/samsung-rolling-out-galaxy-tab-s9-one-ui-9-0-update-more-regions/).

**Versione minima consigliata: Android 16 (API 36), target Android 17 (API 37).** [D] Tutti i dispositivi possono avere Android 17; il margine di una versione copre il Tab S9, il cui aggiornamento è recente e graduale. Scendere più in basso non porta vantaggi.

### Spazio utile stimato [D, da misurare sui dispositivi]

| | dp stimati | 9 colonne | 11 | 13 | 15 |
|---|---|---|---|---|---|
| S24 / S25 / S26 | 360 di larghezza | 38 dp (6,1 mm) | 31 dp (5,0 mm) | 26 dp (4,2 mm) | 23 dp (3,6 mm) |
| S26 Ultra | 384 di larghezza | 41 dp (6,5 mm) | 33 dp (5,3 mm) | 28 dp (4,5 mm) | 24 dp (3,9 mm) |
| Tab S9 | circa 753 × 1205 | ampio | ampio | ampio | ampio |

La misura minima consigliata per un tasto è [48 dp](https://developer.android.com/docs/quality-guidelines/core-app-quality) [V]. Nessuna griglia ci arriva sul telefono: è inevitabile, ma dice che oltre 11 colonne serve un aiuto (zoom, oppure selezione per parola anziché per casella).

## 2. Linee guida ufficiali

- **Architettura** [V]: strato dati con repository, UI in Compose, stato in `ViewModel` esposto con `StateFlow`, flusso unidirezionale, una sola activity, Navigation 3. Lo strato "domain" è consigliato per le app grandi; nelle app semplici va bene l'iniezione manuale delle dipendenze, senza Hilt. ([raccomandazioni](https://developer.android.com/topic/architecture/recommendations))
- **Layout adattivi** [V]: si ragiona sulla larghezza della finestra, non sul tipo di dispositivo: compatta sotto 600 dp, media 600-839, espansa 840-1199, grande da 1200. ([classi di dimensione](https://developer.android.com/develop/ui/compose/layouts/adaptive/use-window-size-classes))
- **Orientamento** [V]: con target API 37 il blocco dell'orientamento è ignorato sugli schermi oltre 600 dp, salvo per le app dichiarate come giochi. Sui telefoni resta possibile. ([Android 17](https://developer.android.com/about/versions/17/changes/ff-restrictions-ignored))
- **Prestazioni** [V]: calcoli pesanti fuori dalla composizione, `remember`, build release con R8 e Baseline Profile. ([Compose](https://developer.android.com/develop/ui/compose/performance/bestpractices))
- **Contrasto** [V]: almeno 4,5:1 per il testo piccolo e 3:1 per testo grande e grafica. ([qualità](https://developer.android.com/docs/quality-guidelines/core-app-quality))

**Per noi** [D]: il Tab S9 in verticale è "medio" e in orizzontale è a cavallo tra "espanso" e "grande" (1205 dp stimati contro la soglia di 1200). Il layout non deve cambiare a quella soglia. Bastano tre disposizioni: telefono verticale, tablet verticale, tablet orizzontale.

## 3. Kotlin + Compose, Flutter o Godot

Non ho trovato un confronto serio e indipendente su giochi a griglia: la tabella è una mia valutazione [D], salvo dove c'è un link.

| | Kotlin + Compose | Flutter | Godot |
|---|---|---|---|
| Griglia, testo, elenchi di definizioni | ottimo | ottimo | testo ed elenchi più laboriosi |
| Layout telefono/tablet | componenti ufficiali adattivi | buono, da costruire | manuale |
| S Pen e scrittura a mano | [supporto nativo nei campi di testo](https://developer.android.com/develop/ui/compose/touch-input/stylus-input/stylus-input-in-text-fields) [V] | tramite plugin | manuale |
| Consumo a schermo fermo | ridisegna solo se cambia qualcosa | simile | pensato per un ciclo continuo |
| Test della logica | JVM, veloci | Dart, veloci | possibili, meno comodi |
| Vantaggio principale | è lo strumento consigliato da Google per Android | più piattaforme | animazioni e fisica |

**Raccomandazione: Kotlin + Jetpack Compose.** L'app è fatta soprattutto di testo, griglie e pannelli, gira solo su Android e deve sfruttare S Pen e tablet. I vantaggi di Flutter (altre piattaforme) e Godot (grafica di gioco) qui non servono.

Versioni attuali [V]: [Android Gradle Plugin 9.5.3](https://developer.android.com/build/releases/agp-9-5-0-release-notes) (richiede Gradle 9.6.0 e JDK 17, supporta fino ad API 37), [Compose BOM 2026.12.00](https://developer.android.com/develop/ui/compose/bom/bom-mapping), [Navigation 3 1.2.2](https://developer.android.com/jetpack/androidx/releases/navigation3), [Material 3 Adaptive 1.3.0](https://developer.android.com/jetpack/androidx/releases/compose-material3-adaptive), [Room 2.8.5](https://developer.android.com/jetpack/androidx/releases/room). [Kotlin 2.4.20](https://blog.jetbrains.com/kotlin/2026/09/kotlin-2-4-20-released/): è l'ultima trovata, da ricontrollare all'avvio.

## 4. Installazione senza Play Store

**Verifica degli sviluppatori** [V] ([guida](https://developer.android.com/developer-verification/guides), [FAQ](https://developer.android.com/developer-verification/guides/faq)):
- Dal 30 settembre 2026 vale solo in Brasile, Indonesia, Singapore e Thailandia, e solo per le app installate da alcuni store. **Oggi in Italia non cambia nulla.**
- Nel 2027 sarà estesa a tutto il mondo e a tutte le app. La data per l'Italia non è indicata.
- **ADB resta libero**: nessuna registrazione e nessuna attesa.
- Alternativa: "flusso avanzato" sul dispositivo, da attivare una volta, con riavvio e attesa di 24 ore. Se poi lo disattivi, gli aggiornamenti dell'app falliscono (tranne via ADB).
- Alternativa: [account a distribuzione limitata](https://developer.android.com/developer-verification/guides/limited-distribution), gratuito, senza documento d'identità, fino a 50 dispositivi. Richiede però un profilo pagamenti Google con nome e indirizzo.

**Auto Blocker di Samsung**: è [attivo di default alla prima configurazione](https://www.samsung.com/uk/support/mobile-devices/protect-your-galaxy-device-with-the-new-auto-blocker-feature/) [V] e blocca sia le app da fonti non autorizzate sia i comandi via cavo USB. Gli utenti segnalano che [disattiva anche il debug USB](https://forum.developer.samsung.com/t/s24-ultra-developer-option-usb-debugging-greyed-out/29526) [S]. Si spegne da Impostazioni > Sicurezza e privacy > Auto Blocker. Va riacceso dopo l'installazione.

**Procedura consigliata**: spegnere Auto Blocker, attivare il debug, `adb install -r app.apk`, riaccendere Auto Blocker. Per ora funziona anche aprire l'APK direttamente dal telefono.

## 5. Aggiornare senza perdere i salvataggi

- L'aggiornamento conserva i dati se l'APK ha **lo stesso identificativo, la stessa firma e un numero di versione più alto**. Con una firma diversa Android rifiuta l'aggiornamento e l'unica via è disinstallare, perdendo tutto. [V] ([firma](https://developer.android.com/studio/publish/app-signing))
- **Se perdi la chiave, perdi la possibilità di aggiornare.** [V] Serve una chiave valida almeno 25 anni, in due copie (gestore di password e chiavetta), mai nella repo.
- Il database va migrato, mai ricreato: ogni cambio di struttura ha una migrazione con un test. [D]
- **Backup automatico Android** [V]: fino a 25 MB su Google Drive, cifrato, ma ogni dispositivo ripristina solo i propri dati. **Non sincronizza telefono e tablet.** ([Auto Backup](https://developer.android.com/identity/data/autobackup))
- Per passare le partite da un dispositivo all'altro basta "Esporta / Importa" un file, da inviare con Quick Share. Non serve un server. [D]

## 6. Ambiente di sviluppo attuale

- Presenti: JDK 21, Gradle 8.14.9 (il progetto userà il proprio Gradle 9.6), Node, Python.
- **Mancano** SDK Android, ADB ed emulatore. L'SDK si scarica da `dl.google.com`: accesso autorizzato il 30 dicembre 2026 e verificato (API 36 e 37 disponibili). Va installato prima della Fase 4.
- **Manca l'accelerazione hardware (KVM)**: anche con l'SDK, l'emulatore qui sarebbe lentissimo o inutilizzabile. Per i controlli visivi si possono generare immagini delle schermate sulla JVM nei tre formati. [D]
- Da qui non raggiungo i tuoi dispositivi: l'installazione la fai tu.
- L'ambiente è temporaneo: la chiave di firma non può vivere qui.

## Conclusioni pratiche

1. Kotlin + Compose, API minima 36, target 37, poche librerie.
2. Tre layout: telefono verticale, tablet verticale, tablet orizzontale.
3. Installazione via ADB: è l'unica via che Google dichiara invariata anche nel 2027.
4. Chiave di firma creata da te una volta sola e salvata in due posti, prima della prima installazione "vera".
5. Esporta/Importa su file, più il backup automatico di Android come rete di sicurezza.

## Dubbi aperti

- Il tuo Tab S9 ha già ricevuto Android 17? Da vedere in Impostazioni > Informazioni sul tablet.
- Dimensioni in dp reali: dipendono anche dallo zoom schermo che usi.
- Chi firma gli APK: tu sul tuo PC, oppure GitHub Actions con la chiave nei segreti della repo?
