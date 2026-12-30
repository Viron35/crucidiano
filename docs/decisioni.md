# Decisioni di prodotto

Raccolte nella Fase 2, una sessione alla volta. Motivi e dati di partenza in [research/](research/sintesi.md).

## Sessione 1: app in generale (30 dicembre 2026)

| Tema | Scelta | Motivo | Alternative scartate |
|---|---|---|---|
| Stack | Kotlin + Jetpack Compose | Solo Android, tanto testo e griglie, supporto nativo per tablet e S Pen | Flutter, Godot |
| Nome | **Crucidiano** | Unisce cruciverba e quotidiano, sta bene in testata e sotto l'icona | Il Crucidiano, La Gazzetta dei Giochi |
| Partite in corso | Fino a 5 per gioco | Un cruciverba lungo può convivere con partite brevi | Una per gioco, una per livello, senza limite |
| Schermata iniziale | Tre riquadri fissi, uno per gioco, con Riprendi, Nuova e accesso alle altre partite aperte | Si riprende con un tocco e i giochi stanno sullo stesso piano | Elenco delle partite in alto; solo i tre titoli |
| Aspetto della schermata iniziale | **Come la prima pagina di un quotidiano**: ogni gioco è un articolo | Richiesta esplicita. È impaginazione, non struttura: niente edizioni né pagine da sfogliare | Riquadri neutri |
| Passaggio tra dispositivi | File da esportare e importare a mano (es. con Quick Share) | Offline, senza account, vale anche come copia di sicurezza | Cartella sincronizzata, dispositivi separati |
| Importazione | Unisce: aggiunge le partite nuove, tiene la versione giocata più di recente, somma le statistiche senza doppioni | Non si perde nulla su nessuno dei due dispositivi | Sostituire tutto, chiedere ogni volta |
| Backup automatico di Android | **Disattivato** | Tutto resta sul dispositivo | Attivo su Google Drive (era il consigliato) |
| Statistiche | Essenziali, per gioco e livello: partite finite, tempo medio, tempo migliore, aiuti usati | Utili senza creare obblighi | Storico delle partite, nessuna statistica |
| Cronometro | Nascosto, attivabile dalle impostazioni; il tempo si misura comunque | Nessuna pressione durante il gioco | Visibile, nessun tempo |
| Firma dell'APK | GitHub Actions compila, esegue i test e firma; la chiave sta nei segreti della repo | Automatico e sempre con la stessa chiave | Firma manuale sul PC |
| Installazione | APK scaricato e aperto sul dispositivo | Niente cavo né PC | ADB dal PC, che resta il piano B per il 2027 |
| Dispositivo di riferimento | Telefono: si progetta e si prova per primo | Lo spazio stretto è il vincolo più difficile | Tablet, in parti uguali |
| Mano | Disposizione per destri, con opzione per invertirla | Copre entrambi i casi | Solo destra, sinistra predefinita |

### Dettagli che ne derivano

- Una partita finita esce dall'elenco e conta solo nelle statistiche.
- Con 5 partite già aperte, per iniziarne una nuova si sceglie quale chiudere, con conferma.
- Una partita chiusa senza finirla non entra nelle statistiche.
- Le impostazioni mostrano la data dell'ultima esportazione, senza notifiche.
- Se importando si superano le 5 partite per gioco, si sceglie quali tenere.
- Il tempo si ferma quando l'app non è in primo piano.
- L'identificativo dell'app e la chiave di firma non cambiano mai.

### Rischio accettato

Senza backup automatico, se un dispositivo si rompe, si perde o viene sostituito si recupera solo ciò che è stato esportato.
