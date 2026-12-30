#!/usr/bin/env bash
# Legge CHIAVE (base64) e PASSWORD. Scrive in GITHUB_OUTPUT la versione e se va pubblicata.
set -euo pipefail
V=$(sed -n 's/.*versionName = "\(.*\)".*/\1/p' app/build.gradle.kts)
echo "versione=$V" >> "$GITHUB_OUTPUT"
errore() { echo "::error::$1 Vedi docs/CHIAVE.md."; exit 1; }

if [ -z "$CHIAVE" ] && [ -z "$PASSWORD" ]; then
  echo "::warning::Manca la chiave di firma: segui docs/CHIAVE.md. Nessun APK pubblicato."; exit 0
fi
[ -n "$CHIAVE" ] || errore "Manca il segreto CHIAVE_BASE64."
[ -n "$PASSWORD" ] || errore "Manca il segreto CHIAVE_PASSWORD."

FILE=$(mktemp); trap 'rm -f "$FILE"' EXIT
printf '%s' "$CHIAVE" | base64 --decode > "$FILE" 2> /dev/null || errore "CHIAVE_BASE64 non è un testo base64 completo: copialo di nuovo."
export PASSWORD
ESITO=$(LC_ALL=C keytool -list -v -keystore "$FILE" -storepass:env PASSWORD -alias crucidiano 2>&1) || case $ESITO in
  *"password was incorrect"*) errore "La password in CHIAVE_PASSWORD non apre la chiave." ;;
  *"does not exist"*) errore "Nel file non c'è l'alias crucidiano." ;;
  *) errore "CHIAVE_BASE64 non contiene una chiave leggibile." ;;
esac
# Solo dati pubblici: scadenza e impronta del certificato.
grep -E "Valid from|SHA256:" <<< "$ESITO"

# Impronta pubblica della chiave definitiva. Con un'altra chiave l'APK non si installerebbe sopra
# quello esistente, e disinstallare fa perdere le partite: questa riga non va cambiata.
IMPRONTA=2C:F5:06:F1:CB:63:6A:CA:AB:A2:54:02:E4:79:4E:18:EB:2F:FB:A7:97:2E:8B:4A:76:91:11:CF:3B:2A:6A:36
[[ $ESITO == *"SHA256: $IMPRONTA"* ]] || errore "La chiave nei segreti non è quella con cui è stata pubblicata l'app."

if gh release view "v$V" > /dev/null 2>&1; then
  echo "::notice::La versione $V è già pubblicata."
else
  echo "procedi=si" >> "$GITHUB_OUTPUT"; echo "Chiave valida: la versione $V verrà pubblicata."
fi
