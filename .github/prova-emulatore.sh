#!/usr/bin/env bash
# Prova di fumo su emulatore: gioca con l'ultima versione pubblicata, ci installa sopra quella nuova e ricontrolla tutto,
# prova gli aiuti del sudoku, un crucipuzzle intero con i gesti di Android e alla fine l'aggiornamento dall'app, con una
# copia che si crede vecchia.
set -Eeuo pipefail
APK=$1 VECCHIA=$2 PUBBLICATA=$3
USCITA=emulatore
APP=it.crucidiano.app
SDK=$ANDROID_HOME
IMMAGINE="system-images;android-37.0;default;x86_64"
export PATH="$SDK/cmdline-tools/latest/bin:$SDK/platform-tools:$SDK/emulator:$PATH"
# Senza, avdmanager ed emulator cercano il dispositivo virtuale in due cartelle diverse.
export ANDROID_AVD_HOME="$HOME/.android/avd"
mkdir -p "$USCITA" "$ANDROID_AVD_HOME"
trap 'echo "--- registro emulatore ---"; tail -40 "$USCITA/emulatore.log" 2> /dev/null' ERR

(yes 2> /dev/null || true) | sdkmanager "$IMMAGINE" emulator platform-tools > /dev/null
echo no | avdmanager create avd -n prova -k "$IMMAGINE" -d pixel_6 --force > /dev/null
emulator -avd prova -no-window -no-audio -no-boot-anim -no-snapshot -gpu swiftshader_indirect > "$USCITA/emulatore.log" 2>&1 &
EMULATORE=$!
for _ in $(seq 150); do
  kill -0 "$EMULATORE" 2> /dev/null || { echo "L'emulatore si è chiuso"; false; }
  [ "$(adb shell getprop sys.boot_completed 2> /dev/null | tr -d '\r')" = 1 ] && break
  sleep 2
done
[ "$(adb shell getprop sys.boot_completed | tr -d '\r')" = 1 ]
echo "Android $(adb shell getprop ro.build.version.release) avviato in $SECONDS secondi"
adb shell settings put global window_animation_scale 0
# L'emulatore appena avviato è lento e può coprire lo schermo con "System UI isn't responding".
# Gli arresti e i blocchi di Crucidiano si cercano nel registro, qui sotto.
adb shell settings put global hide_error_dialogs 1
sleep 30 # finisce i lavori del primo avvio: prima, i tocchi si perdono
adb shell cmd uimode night yes > /dev/null # il tema scuro di sistema non deve cambiare niente

# Chiave usa e getta: serve solo a installare qui, non ha niente a che fare con quella definitiva.
keytool -genkeypair -keystore prova.p12 -storepass provaprova -alias prova -keyalg RSA -validity 2 -dname CN=Prova 2> /dev/null
firma() { "$(ls -d "$SDK"/build-tools/* | sort -V | tail -1)/apksigner" sign --ks prova.p12 --ks-pass pass:provaprova --out "$2" "$1"; }
firma "$APK" prova.apk; firma "$VECCHIA" vecchia.apk; firma "$PUBBLICATA" pubblicata.apk

# Le foto vanno anche nel registro, rimpicciolite: si leggono senza scaricare i file dell'esecuzione.
foto() {
  adb exec-out screencap -p > "$USCITA/$1.png"
  echo "::group::foto $1"; convert "$USCITA/$1.png" -resize 480x -quality 75 jpg:- | base64 -w 2000 | sed "s/^/FOTO $1 /"; echo "::endgroup::"
}
schermo() { adb shell uiautomator dump /sdcard/s.xml > /dev/null 2>&1 && adb pull /sdcard/s.xml "$USCITA/schermo.xml" > /dev/null; }
compare() { for _ in $(seq "$2"); do schermo && grep -q "$1" "$USCITA/schermo.xml" && return; sleep 1; done; return 1; }
fallisce() {
  foto errore; echo "$1"; echo "--- registro di Android ---"
  adb logcat -d -b main,system,crash | grep -iE "crucidiano|packageinstaller|CertificateTransparency" | tail -60; exit 1
}
aspetta() { compare "$1" 20 || fallisce "Non trovo: $1"; }
# bordi <attributo>: x1 y1 x2 y2 del primo elemento che lo contiene
bordi() {
  grep -oE "$1[^>]*bounds=\"\[[0-9]+,[0-9]+\]\[[0-9]+,[0-9]+\]\"" "$USCITA/schermo.xml" | head -1 \
    | sed -E 's/.*\[([0-9]+),([0-9]+)\]\[([0-9]+),([0-9]+)\]"/\1 \2 \3 \4/'
}
# tocca <testo, oppure @inizio della descrizione> <cosa deve comparire dopo>
tocca() {
  local COSA="text=\"$1\""
  [[ $1 == @* ]] && COSA="content-desc=\"${1#@}"
  aspetta "$COSA"
  read -r X Y < <(bordi "$COSA" | awk '{print int(($1+$3)/2), int(($2+$4)/2)}')
  adb shell input tap "$X" "$Y"
  if ! compare "$2" 5; then
    echo "::warning::Tocco su \"$1\" perso e ripetuto: se succede spesso il difetto è nell'app, non nell'emulatore."
    adb shell input tap "$X" "$Y"; aspetta "$2"
  fi
}
apri() {
  adb shell am start -W -n "$APP/.MainActivity" > /dev/null
  for _ in $(seq 20); do
    FUOCO=$(adb shell dumpsys window | grep mCurrentFocus || true)
    [[ $FUOCO == *$APP* ]] && break; sleep 1
  done
  aspetta CRUCIDIANO
}
# Tra i tre elementi che seguono una voce scelta deve esserci "Rossa".
rossa_scelta() {
  for _ in $(seq 10); do
    if schermo; then
      SCELTE=$(sed 's/>/>\n/g' "$USCITA/schermo.xml" | grep -A3 -E '(checked|selected)="true"' || true)
      [[ $SCELTE == *Rossa* ]] && return
    fi
    sleep 1
  done
  fallisce "$1"
}

adb logcat -c
adb install pubblicata.apk
apri; foto 1-prima
tocca Impostazioni 'text="Rossa"'; tocca Rossa 'text="Rossa"'; rossa_scelta "Il tocco su Rossa non ha effetto"; foto 2-penna-rossa
adb shell input keyevent BACK; aspetta CRUCIDIANO

# Fino alla 0.3.0 il pulsante era uno solo e senza descrizione.
NUOVA=Nuova; grep -q 'Sudoku: nuova' "$USCITA/schermo.xml" && NUOVA='@Sudoku: nuova'
tocca "$NUOVA" 'text="Inizia"'; foto 3-nuova
tocca Inizia 'content-desc="Griglia'
read -r X1 Y1 X2 Y2 < <(bordi 'content-desc="Griglia')
MOSSA=""
for R in 5 6 7; do for C in $(seq 9); do # la prima casella vuota da metà griglia in giù
  adb shell input tap $((X1 + (2 * C - 1) * (X2 - X1) / 18)) $((Y1 + (2 * R - 1) * (Y2 - Y1) / 18))
  if compare "riga $R, colonna $C: vuota" 1; then MOSSA="riga $R, colonna $C: 5"; break 2; fi
done; done
[ -n "$MOSSA" ] || fallisce "Nessuna casella vuota risponde al tocco"
tocca '@Cifra 5,' "$MOSSA"; foto 4-partita
# Aggiornamento con l'app lasciata a metà nelle impostazioni, come dopo "Cerca aggiornamenti".
adb shell input keyevent BACK; tocca Impostazioni 'text="Rossa"'; adb shell input keyevent HOME; sleep 3
adb install -r prova.apk
apri; foto 5-dopo-aggiornamento
tocca '@Sudoku: riprendi' "$MOSSA"; foto 6-partita-ripresa
adb shell am force-stop "$APP"; apri; tocca '@Sudoku: riprendi' "$MOSSA"
tocca Verifica 'casell[ae] sbagliat\|Nessun errore'
tocca Annulla "${MOSSA%: 5}: vuota" # l'aiuto deve partire da uno schema senza sbagli
tocca Aiuto 'text="Dove guardare"'; tocca 'Perch[^"]*' 'text="Fai la mossa"'; foto 7-aiuto
tocca 'Fai la mossa' 'text="Fatto"'; foto 8-aiuto-fatto
adb shell input keyevent BACK; aspetta 'text="Annulla"' # Indietro chiude l'aiuto, non la partita
adb shell input keyevent BACK
tocca Impostazioni 'text="Rossa"'; rossa_scelta "La penna non è rimasta"
adb shell input keyevent BACK

# Crucipuzzle con la navigazione a gesti: trascinare dal bordo vuol dire Indietro, ma non sulla griglia.
navigazione() { adb shell cmd overlay enable-exclusive --category "com.android.internal.systemui.navbar.$1"; sleep 8; }
navigazione gestural
tocca '@Crucipuzzle: nuova' 'text="Inizia"'
adb shell input swipe 5 1200 500 1200 200 # controprova: qui il gesto deve funzionare
compare 'CRUCIDIANO' 10 || fallisce "Il gesto Indietro non è attivo: la prova sulla griglia non direbbe nulla"
tocca '@Crucipuzzle: nuova' 'text="Inizia"'
tocca '12[^"]*12' 'text="Inizia"'; tocca Difficile 'In tutte le direzioni'; foto 6a-crucipuzzle-nuovo
tocca Inizia 'content-desc="Griglia\.\|text="Got it"'
# La prima volta che un'app nasconde la barra, Android lo annuncia e aspetta una conferma.
if compare 'text="Got it"' 10; then foto 6b-avviso-di-android; tocca 'Got it' 'content-desc="Griglia\.'; fi
aspetta 'content-desc="Griglia\.'; foto 6b-crucipuzzle
read -r X1 Y1 X2 Y2 < <(bordi 'content-desc="Griglia\.')
for R in $(seq 12); do
  Y=$((Y1 + (2 * R - 1) * (Y2 - Y1) / 24))
  adb shell input swipe $((X1 + 4)) $Y $((X1 + 400)) $Y 200; adb shell input swipe $((X2 - 4)) $Y $((X2 - 400)) $Y 200
done
compare 'content-desc="Griglia\.' 5 || fallisce "Trascinando dai bordi della griglia si esce dalla partita"
for GIRO in 1 2 3 4; do # le parole in fondo all'elenco si vedono scorrendolo
  python3 .github/crucipuzzle.py "$USCITA/schermo.xml" > "$USCITA/parole.txt"
  while read -r A B C D; do adb shell input swipe "$A" "$B" "$C" "$D" 350 < /dev/null; done < "$USCITA/parole.txt"
  compare 'Trovate tutte' 3 && break
  echo "Dopo il giro $GIRO: $(grep -oE 'text="[^"]* parole su [^"]*"' "$USCITA/schermo.xml")"
  adb shell input swipe 500 $((Y2 + 700)) 500 $((Y2 + 350)) 400; sleep 1; schermo
done
aspetta 'Trovate tutte'; echo "Trovate tutte al giro $GIRO, $(wc -l < "$USCITA/parole.txt") trascinamenti a giro"; foto 6c-crucipuzzle-trovate
adb shell am force-stop "$APP"; apri; foto 6d-prima-pagina
tocca '@Crucipuzzle: riprendi' 'Trovate tutte'
tocca @Menu 'text="Mostra soluzione"'; tocca 'Mostra soluzione' 'Mostrare la soluzione'
tocca 'Mostra soluzione' 'text="SOLUZIONE"'; foto 6e-crucipuzzle-soluzione
tocca 'Prima pagina' CRUCIDIANO
navigazione threebutton

# Aggiornamento dall'app: scarica davvero l'ultima versione pubblicata e la passa ad Android; senza rete deve dirlo.
adb uninstall "$APP" > /dev/null; adb install vecchia.apk
scorri() { for _ in $(seq 6); do schermo && grep -q "$1" "$USCITA/schermo.xml" && return; adb shell input swipe 500 1500 500 600 300; sleep 1; done; fallisce "Non trovo: $1"; }
centro() { schermo; bordi "$1" | awk '{print int(($1+$3)/2), int(($2+$4)/2)}'; }
# installatore <pulsante>: lo tocca finché Android apre l'installazione
installatore() {
  for T in 1 2 3; do
    read -r X Y < <(centro "$1"); adb shell input tap "$X" "$Y"
    for _ in $(seq 25); do
      adb shell dumpsys window | grep mCurrentFocus | grep packageinstaller && return
      sleep 1
    done
    schermo; echo "::warning::Tentativo $T: l'installazione non si è aperta. Sullo schermo: $(grep -oE 'text="(Cerc|Scaric|GitHub|Il file|È già)[^"]*"' "$USCITA/schermo.xml" | tr '\n' ' ')"
    # Una riga per ogni ricerca fallita: se non aumentano, si è perso il tocco.
    adb logcat -d -s Crucidiano | grep -E "Aggiornamento non riuscito|Exception" | tail -6 || true
  done
  fallisce "L'installatore non si è aperto"
}
apri; tocca Impostazioni 'text="Rossa"'; scorri 'Informazioni e licenze'
if grep -q "senza la chiave" "$USCITA/schermo.xml"; then
  echo "::warning::App compilata senza CHIAVE_AGGIORNAMENTI: aggiornamento non provato."; foto 9-senza-chiave
else
  # La prima volta Android ferma tutto e chiede il permesso: è la schermata che vedrà l'utente.
  installatore 'text="Cerca aggiornamenti"'; sleep 3; foto 9-permesso
  adb shell input keyevent BACK; sleep 2
  adb shell appops set "$APP" REQUEST_INSTALL_PACKAGES allow
  scorri 'text="Installa la '; foto 10-scaricata
  installatore 'text="Installa la '; sleep 3; foto 11-installatore
  adb shell input keyevent BACK; sleep 2
  adb shell am force-stop "$APP"; adb shell cmd connectivity airplane-mode enable; sleep 3
  apri; tocca Impostazioni 'text="Rossa"'; scorri 'Informazioni e licenze'
  tocca 'Cerca aggiornamenti' 'controlla la connessione'; foto 12-senza-rete
  # Tornata la rete, lo stesso pulsante nella stessa pagina deve funzionare.
  adb shell cmd connectivity airplane-mode disable
  for _ in $(seq 30); do adb shell ping -c1 -W2 api.github.com > /dev/null 2>&1 && break; sleep 2; done
  sleep 5; installatore 'text="Cerca aggiornamenti"'; sleep 3; foto 13-rete-tornata
fi
adb logcat -d -b main,system,crash > "$USCITA/android.log"
if grep -E "ANR in $APP|Process: $APP|>>> $APP <<<" "$USCITA/android.log"; then
  echo "Crucidiano si è bloccato o arrestato"; grep -A30 "Process: $APP" "$USCITA/android.log" || true; exit 1
fi
echo "Tutto bene: aggiornamento dalla versione pubblicata, impostazioni, sudoku, aiuti, crucipuzzle, gesti e ricerca di aggiornamenti."
