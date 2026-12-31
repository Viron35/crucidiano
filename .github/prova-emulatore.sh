#!/usr/bin/env bash
# Prova di fumo su emulatore: gioca con l'ultima versione pubblicata, ci installa sopra quella nuova e ricontrolla tutto,
# prova gli aiuti del sudoku, un crucipuzzle e un cruciverba dall'inizio alla fine, il livello Estremo, la cronologia, il file con le partite, i
# gesti di Android e l'aggiornamento dall'app, con una copia che si crede vecchia.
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
# scorri <testo>: scende nella pagina finché non compare
scorri() { for _ in $(seq 6); do schermo && grep -q "$1" "$USCITA/schermo.xml" && return; adb shell input swipe 500 1500 500 600 300; sleep 1; done; fallisce "Non trovo: $1"; }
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
# fermo <dove>: senza toccare niente non si deve ridisegnare nulla. Ogni fotogramma in più è batteria.
quadri() { adb shell dumpsys gfxinfo "$APP" | awk '/Total frames rendered/ && !n { n = $4 + 0 } END { print n + 0 }'; }
fermo() {
  sleep 5; local PRIMA DOPO; PRIMA=$(quadri); sleep 8; DOPO=$(quadri)
  echo "A schermo fermo $1: $((DOPO - PRIMA)) fotogrammi in 8 secondi, $DOPO dall'avvio"
  [ "$DOPO" -gt 0 ] || fallisce "Android non dice quanti fotogrammi ha disegnato"
  [ $((DOPO - PRIMA)) -le 3 ] || fallisce "A schermo fermo $1 l'app continua a disegnare"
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

# Con i tre pulsanti il crucipuzzle non nasconde la barra: l'avviso di Android sullo schermo intero arriva più avanti.
navigazione() { adb shell cmd overlay enable-exclusive --category "com.android.internal.systemui.navbar.$1"; sleep 8; }
navigazione threebutton
adb logcat -c
adb install pubblicata.apk
apri; foto 1-prima
tocca Impostazioni 'text="Rossa"'; tocca Rossa 'text="Rossa"'; rossa_scelta "Il tocco su Rossa non ha effetto"; foto 2-penna-rossa
adb shell input keyevent BACK; aspetta CRUCIDIANO

tocca '@Sudoku: nuova' 'text="Inizia"'; foto 3-nuova
tocca Inizia 'content-desc="Griglia'
read -r X1 Y1 X2 Y2 < <(bordi 'content-desc="Griglia')
MOSSA=""
for R in 5 6 7; do for C in $(seq 9); do # la prima casella vuota da metà griglia in giù
  adb shell input tap $((X1 + (2 * C - 1) * (X2 - X1) / 18)) $((Y1 + (2 * R - 1) * (Y2 - Y1) / 18))
  if compare "riga $R, colonna $C: vuota" 1; then MOSSA="riga $R, colonna $C: 5"; break 2; fi
done; done
[ -n "$MOSSA" ] || fallisce "Nessuna casella vuota risponde al tocco"
tocca '@Cifra 5,' "$MOSSA"; foto 4-partita
adb shell input keyevent BACK
# segna: trascina su tutte le parole in vista e le ricorda in segnate.txt
segna() {
  python3 .github/crucipuzzle.py "$USCITA/schermo.xml" > "$USCITA/parole.txt"
  while read -r A B C D _; do adb shell input swipe "$A" "$B" "$C" "$D" 350 < /dev/null; done < <(head -"${1:-99}" "$USCITA/parole.txt")
  cat "$USCITA/parole.txt" >> "$USCITA/segnate.txt"
}
tocca '@Crucipuzzle: nuova' 'text="Inizia"'; tocca Inizia 'content-desc="Griglia\.'
segna 1; aspetta 'Una parola su'; foto 4b-crucipuzzle-vecchio; adb shell input keyevent BACK
# Aggiornamento con l'app lasciata a metà nelle impostazioni, come dopo "Cerca aggiornamenti".
tocca Impostazioni 'text="Rossa"'; adb shell input keyevent HOME; sleep 3
adb install -r prova.apk
apri; foto 5-dopo-aggiornamento
tocca '@Crucipuzzle: riprendi' 'Una parola su'; foto 5b-crucipuzzle-ripreso; adb shell input keyevent BACK
tocca '@Sudoku: riprendi' "$MOSSA"; foto 6-partita-ripresa; fermo "nel sudoku"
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
# Un aiuto intero sulla prima parola: quando il pannello si chiude ricompare l'elenco, con la seconda.
schermo; python3 .github/crucipuzzle.py "$USCITA/schermo.xml" > "$USCITA/parole.txt"
{ read -r _ _ _ _ AIUTATA; read -r _ _ _ _ SECONDA; } < "$USCITA/parole.txt"
tocca "$AIUTATA" 'text="Prima lettera"'; tocca 'Prima lettera' 'text="Tutta la parola"'; foto 6b-aiuto
tocca 'Tutta la parola' "text=\"$SECONDA\""
rm "$USCITA/segnate.txt"
for GIRO in 1 2 3 4; do # le parole in fondo all'elenco si vedono scorrendolo
  segna
  compare 'Trovate tutte' 3 && break
  echo "Dopo il giro $GIRO: $(grep -oE 'text="[^"]* parole su [^"]*"' "$USCITA/schermo.xml")"
  adb shell input swipe 500 $((Y2 + 700)) 500 $((Y2 + 350)) 400; sleep 1; schermo
done
aspetta 'Trovate tutte'; echo "Trovate tutte al giro $GIRO, $(wc -l < "$USCITA/parole.txt") trascinamenti a giro"; foto 6c-crucipuzzle-trovate
adb shell am force-stop "$APP"; apri; foto 6d-prima-pagina; fermo "in prima pagina"
tocca '@Crucipuzzle: riprendi' 'Trovate tutte'
tocca '@Chiave, casella 1:' 'content-desc="Lettera Q"'
python3 .github/crucipuzzle.py "$USCITA/schermo.xml" "$USCITA/segnate.txt" > "$USCITA/chiave.txt"
echo "Chiave: $(tr -d '\n' < "$USCITA/chiave.txt")"
sed '$d' "$USCITA/chiave.txt" > "$USCITA/quasi.txt"; ULTIMA=$(tail -1 "$USCITA/chiave.txt")
batti() { read -r X Y < <(bordi "content-desc=\"Lettera $1\"" | awk '{print int(($1+$3)/2), int(($2+$4)/2)}'); adb shell input tap "$X" "$Y" < /dev/null; }
while read -r L; do batti "$L"; done < "$USCITA/quasi.txt"
aspetta "Chiave, casella $(wc -l < "$USCITA/quasi.txt"): [A-Z]"; foto 6e-crucipuzzle-chiave
batti "$ULTIMA"; aspetta 'text="RISOLTO"'; aspetta 'Aiuti usati: 1'; foto 6f-crucipuzzle-risolto
tocca 'Prima pagina' CRUCIDIANO

# Livello Estremo, senza elenco: qualche parola, un aiuto e la consegna.
tocca '@Crucipuzzle: nuova' 'text="Inizia"'; tocca '8[^"]*8' 'text="Inizia"'; tocca Estremo 'Senza elenco'
tocca Inizia 'content-desc="Griglia\.'; aspetta 'Le parole che trovi si scrivono qui'
python3 .github/crucipuzzle.py "$USCITA/schermo.xml" estremo > "$USCITA/parole.txt"; echo "Estremo: $(cut -d' ' -f5 "$USCITA/parole.txt" | tr '\n' ' ')"
while read -r A B C D _; do adb shell input swipe "$A" "$B" "$C" "$D" 350 < /dev/null; done < "$USCITA/parole.txt"
aspetta 'parol[ae] su '; tocca Aiuto 'comincia dalla lettera cerchiata'; foto 6g-estremo
tocca Consegna 'text="Consegnare?"'
# Il pulsante della domanda sta più in alto di quello della partita.
read -r X Y < <(grep -oE 'text="Consegna"[^>]*bounds="[^"]*"' "$USCITA/schermo.xml" | sed -E 's/.*\[([0-9]+),([0-9]+)\]\[([0-9]+),([0-9]+)\]"/\1 \2 \3 \4/' \
  | sort -n -k2 | head -1 | awk '{print int(($1+$3)/2), int(($2+$4)/2)}')
adb shell input tap "$X" "$Y"; aspetta 'text="CONSEGNATO"'; aspetta 'Mancavano '; foto 6g-estremo-consegnato
tocca 'Prima pagina' CRUCIDIANO

# Cruciverba 13×13 ingrandito, con lo schermo largo 360 dp come sull'S24: trascinando dal bordo si sposta la griglia.
# Android lascia proteggere dal gesto Indietro solo 200 dp di altezza, i più bassi: lì si prova.
adb shell wm density 480; sleep 5; apri
tocca '@Parole crociate: nuova' 'text="Inizia"'; tocca '13[^"]*13' 'text="Inizia"'; foto 6g-crociate-nuove
tocca Inizia 'content-desc="Griglia, '; foto 6h-crociate-13
tocca '@Come si gioca' 'text="Penna e matita"'; foto 6i-guida; adb shell input keyevent BACK; aspetta 'text="Annulla"'
tocca '@Menu' 'text="Ingrandisci la griglia"'; tocca 'Ingrandisci la griglia' 'text="Annulla"'; sleep 1; foto 6j-crociate-ingrandite
read -r X1 Y1 X2 Y2 < <(bordi 'content-desc="Griglia, ')
for Y in $((Y2 - 100)) $((Y2 - 300)) $((Y2 - 500)); do
  adb shell input swipe $((X2 - 4)) $Y $((X2 - 500)) $Y 200; adb shell input swipe $((X1 + 4)) $Y $((X1 + 500)) $Y 200
done
compare 'content-desc="Griglia, ' 5 || fallisce "Trascinando la griglia ingrandita si esce dalla partita"
tocca '@Menu' 'text="Griglia intera"'; adb shell input keyevent BACK; aspetta 'text="Annulla"'
adb shell input keyevent BACK; aspetta CRUCIDIANO
adb shell wm density reset; sleep 5; navigazione threebutton; apri

# Cruciverba 9×9 dall'inizio alla fine. Le frecce fanno il giro delle parole; le risposte si cercano in contenuti/.
tocca '@Parole crociate: nuova' 'text="Inizia"'; tocca '9[^"]*9' 'text="Inizia"'; tocca Inizia 'content-desc="Griglia, '
: > "$USCITA/definizioni.txt"
read -r AX AY < <(bordi 'content-desc="Parola successiva"' | awk '{print int(($1+$3)/2), int(($2+$4)/2)}')
for _ in $(seq 80); do
  schermo; UNA=$(python3 .github/crociate.py leggi "$USCITA/schermo.xml")
  [ "$(wc -l < "$USCITA/definizioni.txt")" -gt 1 ] && [ "$UNA" = "$(head -1 "$USCITA/definizioni.txt")" ] && break
  if [ "$UNA" = "$(tail -1 "$USCITA/definizioni.txt")" ]; then # tocco lento o perso
    sleep 1; schermo; [ "$UNA" = "$(python3 .github/crociate.py leggi "$USCITA/schermo.xml")" ] || continue
  else echo "$UNA" >> "$USCITA/definizioni.txt"; fi
  adb shell input tap "$AX" "$AY"
done
python3 .github/crociate.py risolvi "$USCITA/definizioni.txt" 9 > "$USCITA/soluzione.txt" || { cat "$USCITA/definizioni.txt"; fallisce "Cruciverba non risolto"; }
echo "Cruciverba: $(wc -l < "$USCITA/definizioni.txt") parole, $(wc -l < "$USCITA/soluzione.txt") caselle"
read -r X1 Y1 X2 Y2 < <(bordi 'content-desc="Griglia, ')
declare -A TASTO
for L in {A..Z}; do TASTO[$L]=$(bordi "content-desc=\"Lettera $L\"" | awk '{print int(($1+$3)/2), int(($2+$4)/2)}'); done
riempi() {
  while read -r R C L; do
    adb shell "input tap $((X1 + (2 * C - 1) * (X2 - X1) / 18)) $((Y1 + (2 * R - 1) * (Y2 - Y1) / 18)); input tap ${TASTO[$L]}" < /dev/null
  done
}
META=$(($(wc -l < "$USCITA/soluzione.txt") / 2))
head -"$META" "$USCITA/soluzione.txt" | riempi; foto 7a-cruciverba-a-meta; fermo "nel cruciverba"
adb shell am force-stop "$APP"; apri; foto 7b-prima-pagina
# Lo stesso cruciverba su uno schermo grande come il Tab S9, girato in orizzontale: deve restare tutto com'era.
adb shell am force-stop "$APP"; adb shell settings put system accelerometer_rotation 0
adb shell wm size 1600x2560; adb shell wm density 340; sleep 8; apri
tocca '@Parole crociate: riprendi' 'content-desc="Griglia, '; QUI=$(grep -oE 'content-desc="Griglia, [^"]*"' "$USCITA/schermo.xml"); foto 7b-tablet
adb shell settings put system user_rotation 1; sleep 5; aspetta "$QUI"; foto 7b-tablet-girato
read -r _ _ LARGO _ < <(bordi 'class="android.widget.FrameLayout"')
[ "$LARGO" -gt 2000 ] || fallisce "Il tablet non si è girato: schermo largo $LARGO"
adb shell settings put system user_rotation 0; adb shell am force-stop "$APP"
adb shell wm size reset; adb shell wm density reset; sleep 8; apri
tocca '@Parole crociate: riprendi' 'content-desc="Griglia, '; tocca Elenco 'text="Definizioni"'; foto 7c-elenco
adb shell input keyevent BACK; aspetta 'text="Annulla"'
# Fin qui è tutto giusto. Poi un aiuto, e una definizione segnalata, che dopo si ritrova nelle impostazioni.
tocca Verifica 'text="Che cosa controllo?"'; tocca '@Controlla tutto' 'text="Nessun errore"'; foto 7d-verifica
tocca Aiuto 'content-desc="Scrivi la lettera"'; tocca '@Scrivi la lettera' 'text="Verifica"'
tocca '@Menu' 'text="Segnala la definizione"'; tocca 'Segnala la definizione' 'text="Segnalare la definizione?"'; foto 7e-segnala
tocca Segnala 'text="Verifica"'
tail -n +$((META + 1)) "$USCITA/soluzione.txt" | riempi
compare 'text="RISOLTO"' 5 || { echo "::warning::Qualche tocco perso: riscrivo il cruciverba."; foto 7f-incompleto; riempi < "$USCITA/soluzione.txt"; }
aspetta 'text="RISOLTO"'; aspetta 'Aiuti usati: 1'; foto 7g-cruciverba-risolto
tocca 'Prima pagina' CRUCIDIANO
tocca Impostazioni 'text="Rossa"'; scorri 'Definizioni segnalate: 1'
tocca 'Definizioni segnalate: 1' 'text="Riammetti"'; foto 7h-segnalate
adb shell input keyevent BACK; aspetta 'Definizioni segnalate: 1'; adb shell input keyevent BACK; aspetta CRUCIDIANO
tocca Cronologia 'text="OGGI"'; aspetta '9×9, '; foto 7i-cronologia
tocca '9×9, [^"]*' 'content-desc="Griglia, '; aspetta 'text="Oggi alle'; foto 7j-rivista
adb shell input keyevent BACK; aspetta 'text="OGGI"'; adb shell input keyevent BACK; aspetta CRUCIDIANO
tocca Statistiche 'content-desc="9×9 [^"]*: finite 1'; foto 7k-statistiche; adb shell input keyevent BACK

# Le partite in un file, passando dalle schermate vere di Android; poi l'app si disinstalla, e il file le riporta.
file_partite() { tocca Impostazioni 'text="Rossa"'; scorri 'text="Aggiornamenti"'; } # così si vede anche l'esito, sotto i pulsanti
file_partite; tocca 'Salva in un file' 'text="[Ss][Aa][Vv][Ee]"'; foto 8a-dove-salvare
tocca '[Ss][Aa][Vv][Ee]' 'text="Salvato: '; foto 8b-salvato
adb uninstall "$APP" > /dev/null; adb install prova.apk; apri
file_partite; tocca 'Importa da un file' 'text="crucidiano-'; foto 8c-quale-file
tocca 'crucidiano-[^"]*' 'text="Importate dal file: '; foto 8d-importato
adb shell input keyevent BACK; aspetta CRUCIDIANO; aspetta 'content-desc="Sudoku: riprendi"'
tocca Cronologia 'text="OGGI"'; aspetta '9×9, '; foto 8e-cronologia-ritrovata

# Aggiornamento dall'app: scarica davvero l'ultima versione pubblicata e la passa ad Android; senza rete deve dirlo.
adb uninstall "$APP" > /dev/null; adb install vecchia.apk
centro() { schermo; bordi "$1" | awk '{print int(($1+$3)/2), int(($2+$4)/2)}'; }
# installatore <pulsante>: lo tocca finché Android apre l'installazione
installatore() {
  for T in 1 2 3; do
    read -r X Y < <(centro "$1"); adb shell input tap "$X" "$Y"
    for _ in $(seq 25); do
      adb shell dumpsys window | grep mCurrentFocus | grep packageinstaller && return
      sleep 1
    done
    schermo; FUOCO=$(adb shell dumpsys window | grep -E "mCurrentFocus|mFocusedApp" | tr -s '\n ' ' ' || true)
    # A volte l'emulatore la mostra senza darle il fuoco: vale ciò che si vede.
    if grep -q 'package="com.android.packageinstaller"' "$USCITA/schermo.xml"; then echo "::warning::Installazione aperta ma senza fuoco:$FUOCO"; return; fi
    echo "::warning::Tentativo $T: l'installazione non si è aperta. Fuoco:$FUOCO Sullo schermo: $(grep -oE 'text="(Cerc|Scaric|GitHub|Il file|È già)[^"]*"' "$USCITA/schermo.xml" | tr '\n' ' ' || true)"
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
  adb shell am force-stop com.android.packageinstaller # senza fuoco, Indietro non la chiude
  adb shell am force-stop "$APP"; adb shell cmd connectivity airplane-mode enable; sleep 3
  apri; tocca '@Parole crociate: nuova' 'text="Inizia"'; tocca Inizia 'content-desc="Griglia, '; foto 11b-partita-senza-rete
  adb shell input keyevent BACK; aspetta CRUCIDIANO
  tocca Impostazioni 'text="Rossa"'; scorri 'Informazioni e licenze'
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
echo "Tutto bene: aggiornamento dalla versione pubblicata, impostazioni, sudoku, aiuti, crucipuzzle, cruciverba, cronologia, statistiche, file delle partite, tablet girato, schermo fermo, gioco senza rete, gesti e ricerca di aggiornamenti."
