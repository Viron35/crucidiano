# Creare la chiave di firma

Si fa una volta sola, da un computer, in circa dieci minuti. La chiave è un file protetto da una password: Android la usa per riconoscere che un aggiornamento viene da te.

**Se la perdi**, non potrai più aggiornare l'app: dovresti disinstallarla da tutti i dispositivi, perdendo le partite non esportate. **Se la dai a qualcuno**, quella persona può creare aggiornamenti che i tuoi dispositivi accettano. Per questo non va nella repo e non va incollata in chat, nemmeno a me.

## 1. Installa Java

Serve solo per il comando `keytool`.

Windows, in PowerShell:

```powershell
winget install --id EclipseAdoptium.Temurin.21.JDK -e
```

Poi chiudi e riapri PowerShell.

Mac: scarica e installa Temurin 21 da [adoptium.net](https://adoptium.net), poi apri Terminale.

## 2. Crea la chiave

Lo stesso comando per Windows e Mac:

```bash
keytool -genkeypair -keystore "$HOME/crucidiano.keystore" -alias crucidiano -keyalg RSA -keysize 4096 -validity 36500 -dname "CN=Crucidiano"
```

Chiede una password due volte: scegline una lunga, di almeno 12 caratteri. Mentre la scrivi non si vede niente, è normale. Alla fine trovi il file `crucidiano.keystore` nella tua cartella utente.

## 3. Metti al sicuro

Copia il file **in due posti diversi**, per esempio una chiavetta e il tuo spazio cloud, e salva la password nel gestore di password. Un file senza password, o viceversa, non serve a nulla.

## 4. Copia la chiave come testo

GitHub accetta solo testo, quindi il file va convertito. Questi comandi mettono il risultato negli appunti, senza mostrarlo.

Windows:

```powershell
[Convert]::ToBase64String([IO.File]::ReadAllBytes("$HOME/crucidiano.keystore")) | Set-Clipboard
```

Mac:

```bash
base64 -i "$HOME/crucidiano.keystore" | pbcopy
```

## 5. Crea i due segreti su GitHub

Apri [Settings → Secrets and variables → Actions → New repository secret](https://github.com/Viron35/crucidiano/settings/secrets/actions/new) e aggiungi, uno alla volta:

| Name | Secret |
|---|---|
| `CHIAVE_BASE64` | quello che hai negli appunti: incolla |
| `CHIAVE_PASSWORD` | la password scelta al punto 2 |

GitHub li conserva cifrati: dopo il salvataggio non si possono più rileggere, solo sostituire. Io non li vedo.

## 6. Avvisami

Scrivimi "chiave pronta" e pubblico la prima versione installabile.

Fatto il 30 dicembre 2026. L'impronta pubblica della chiave è in `.github/controlla-chiave.sh`: se i segreti venissero sostituiti con un'altra chiave, la pubblicazione si fermerebbe.

# La chiave degli aggiornamenti

È un'altra chiave e serve a un'altra cosa: permette all'app di leggere le versioni pubblicate in questa repo privata. Finisce dentro l'APK, quindi deve poter soltanto leggere, e soltanto questa repo.

1. Apri la [pagina già compilata](https://github.com/settings/personal-access-tokens/new?name=Crucidiano+aggiornamenti&description=Sola+lettura+delle+versioni+di+Crucidiano&expires_in=none&contents=read).
2. In "Repository access" scegli **Only select repositories** e poi solo `crucidiano`.
3. In "Permissions" deve esserci **Contents: Read-only**. GitHub aggiunge da sé "Metadata". Nient'altro.
4. Premi "Generate token" e copia il testo, che inizia con `github_pat_`. Si vede una volta sola.
5. Incollalo in un [nuovo segreto](https://github.com/Viron35/crucidiano/settings/secrets/actions/new) di nome `CHIAVE_AGGIORNAMENTI`.

Fatto il 30 dicembre 2026. A ogni pubblicazione `.github/controlla-chiave.sh` verifica che legga questa repo, non veda altre repo private e non possa scrivere. Se qualcosa non torna, o se manca, non pubblica.

**Se va sostituita** (file APK finito in mani altrui, o chiave rimasta inutilizzata per un anno, che GitHub revoca): creane una nuova allo stesso modo, sostituisci il segreto e cancella la vecchia da [questa pagina](https://github.com/settings/personal-access-tokens). Le app già installate non potranno più aggiornarsi da sole: la versione successiva va installata a mano una volta.
