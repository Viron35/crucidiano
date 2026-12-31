# Criteri di accettazione: esito per la 1.0

Ripasso del 31 dicembre 2026 dei criteri in [SPEC.md](SPEC.md), punto 12. "Emulatore" è la prova su Android 17 che precede ogni pubblicazione (`.github/prova-emulatore.sh`). "Approvata" vuol dire che il criterio spetta alla tua prova e che hai approvato la tappa che lo contiene; se manca il risultato preciso, c'è scritto.

**In attesa della prova della 1.0.0 sull'emulatore:** tablet girato (C3), partita in modalità aereo (C6), consumo a schermo fermo.

## Comuni

| | Esito | Come è provato |
|---|---|---|
| C1 | Passa | Emulatore: la versione nuova sopra quella pubblicata, con partite aperte e penna rossa |
| C2 | Passa | `ArchivioPartiteTest`, `AppTest`; emulatore, chiudendo a forza sudoku, crucipuzzle e cruciverba |
| C3 | Passa | `AppTest` nei tre giochi; emulatore: cruciverba girato su uno schermo grande come il Tab S9 |
| C4 | Passa | `ArchivioPartiteTest`, `AppTest` |
| C5 | Passa | `PartitaTest` del sudoku e delle parole crociate. Nel crucipuzzle non c'è Annulla: un tocco sbagliato non lascia traccia |
| C6 | Passa | `AggiornamentoTest`: un solo file usa la rete, solo dopo il tocco. Emulatore: partita nuova in modalità aereo |
| C7 | Passa | `FotografieTest`: ogni schermata nei quattro formati, al 100% e al 130% |
| C8 | Passa | `AspettoTest`, con le tre penne |
| C9 | Passa | Salvataggi della 0.2.0, 0.3.0, 0.4.0, 0.5.0, 0.6.0, 0.8.0, 0.8.2 e il file della 0.9.0 |
| C10 | Passa | `SudokuViewModelTest`: la creazione gira in disparte e si annulla, con lo stesso codice per i tre giochi. Ogni generatore ha un test di interruzione |
| C11 | Passa | `AggiornamentoTest`; emulatore: scarica davvero l'ultima versione e apre l'installazione |

## Sudoku

| | Esito | Come è provato |
|---|---|---|
| S1, S2 | Passa | `GeneratoreTest`: 200 schemi per livello, con un controllo indipendente dal risolutore |
| S3, S4 | Passa | `AiutiTest`: ogni tecnica, poi 200 sudoku per livello risolti con i soli aiuti |
| S5 | Approvata, senza numeri | I tempi veri si leggono in Informazioni: 1 secondo, 5 per l'Esperto |

## Crucipuzzle

| | Esito | Come è provato |
|---|---|---|
| P1-P4 | Passa | `CrucipuzzleTest`: 16 temi per 3 misure per 3 livelli, 20 schemi ciascuno |
| P5 | Approvata | Emulatore: 24 trascinamenti di fila sul 12×12, e dai bordi non si esce |
| P6 | Approvata: "i tempi sono molto rapidi" | I tempi veri si leggono in Informazioni: 1 secondo |
| P7 | Passa | `PartitaTest` del crucipuzzle, anche su una partita della 0.4.0 |

## Parole crociate

| | Esito | Come è provato |
|---|---|---|
| W1-W3 | Passa | `CrociateTest`: 100 schemi per formato e livello, controllati senza il codice del generatore |
| W4 | Passa | `CrociateTest`: 200 schemi dopo le segnalazioni |
| W5 | Passa | `ContenutiTest`, e a ogni compilazione |
| W6 | Approvata, senza numeri | I tempi veri si leggono in Informazioni: 5 secondi per il 13×13 |
| W7 | Approvata | Tre campioni da 100 definizioni, approvati |

## Statistiche e file

| | Esito | Come è provato |
|---|---|---|
| E1 | Passa | `UnioneTest`, `CopiaTest` |
| E2 | Approvata, senza dettagli sul passaggio tra due dispositivi | `CopiaTest` con due archivi. Emulatore: salva, disinstalla, reinstalla, importa |
| E3 | Passa | `CopiaTest`: file tagliato o modificato in ogni punto |

## Oltre ai criteri

| Controllo | Esito |
|---|---|
| Consumo a schermo fermo | Emulatore: in 8 secondi senza tocchi l'app disegna al massimo 3 fotogrammi, in prima pagina, nel sudoku e nel cruciverba |
| Fluidità | Misurata solo in parte: l'aiuto più lento del sudoku costa meno di 2 ms sul computer di prova. La scorrevolezza vera si giudica solo sui telefoni |
| Animazioni | `AnimazioniTest`: lettera e timbro; scrivere in fretta non fa aspettare |
| Schermo diviso | `FinestreTest`: sul tablet si gioca; su mezzo telefono la griglia è troppo piccola per giocare, ma non si perde nulla |
| Memoria piena | `ArchivioPartiteTest`, con un errore simulato: avvisa, non perde lo stato e ritenta. Mai provata con un telefono davvero pieno |

## Limiti noti

- Le partite finite prima della 0.8.2 non si riaprono.
- Il livello conta le tecniche necessarie nel sudoku; nelle parole crociate è una stima, fatta su parole e definizioni.
- Le definizioni nuove arrivano solo con un aggiornamento dell'app.
