# Crucipuzzle

Ricerca del 30 dicembre 2026. **[V]** fonte verificata, **[S]** fonte secondaria, **[M]** misurato da me, **[D]** mia deduzione.

## 1. Regole

- Si cercano nella griglia le parole di un elenco e si cancellano; le lettere rimaste, lette in ordine, formano la **chiave**. Di solito della chiave si conosce la lunghezza. [S] ([Mensa Italia](https://www.mensa.it/wp-content/uploads/2020/10/INTRECCI.pdf))
- Direzioni: orizzontale, verticale e diagonale, in entrambi i versi, per un totale di 8. Le parole possono incrociarsi e condividere lettere. [S]
- Non ho trovato fonti sulle convenzioni precise della Settimana Enigmistica.

**Cosa rende difficile un crucipuzzle** [D], in ordine di peso: direzioni all'indietro e diagonali, dimensione della griglia, parole corte, molte sovrapposizioni, elenco sostituito da definizioni.

## 2. Generazione

Le fonti descrivono due strade: piazzare le parole finché le caselle libere sono tante quante le lettere della chiave ([esempio](https://beta.cachesleuth.com/tools/wordsearch/)), oppure riservare prima le caselle della chiave ([Rosetta Code](https://rosettacode.org/wiki/Wordsearch)). [S]

Il generatore del tuo progetto web usa una terza variante, più flessibile: riempie finché restano poche caselle, **poi sceglie una chiave lunga esattamente quanto le caselle libere**. Così la chiave torna sempre.

### Prova del generatore web [M]

| Livello | Griglia | Direzioni | Riusciti | Parole (mediana) | Tempo mediano |
|---|---|---|---|---|---|
| 1 Principiante | 8×8 | 2 | 25/25 | 12 | 3 ms |
| 2 Facile | 10×10 | 3 | 25/25 | 18 | 7 ms |
| 3 Medio | 12×12 | 6 | 25/25 | 25 | 22 ms |
| 4 Difficile | 14×14 | 8 | 25/25 | 34 | 31 ms |
| 5 Esperto | 15×15 | 8 | 25/25 | 40 | 44 ms |

- In tutti i 341 schemi provati (125 misti e 216 a tema) le parole erano al loro posto e le lettere rimaste formavano esattamente la chiave.
- **Funziona con ciascuna delle 18 materie presa da sola**, anche con la più piccola (Matematica, 265 parole).
- Direzioni distribuite in modo equilibrato.
- È abbastanza veloce da generare sul telefono, senza schemi pronti.

### Regole da rispettare

- Nessuna parola contenuta in un'altra dello stesso schema (ARTE in CARTELLA): il generatore web lo fa già.
- Ogni parola compare **una sola volta** in tutte le 8 direzioni: controllo già presente. Attenzione alle palindrome.
- **Parole indesiderate**: volgarità formate per caso. Serve un piccolo elenco da cercare nella griglia finita; se compare, si rigenera. Oggi manca. [D]
- La chiave deve avere senso rispetto al tema e una definizione propria. Oggi è una parola singola dell'archivio; una frase o un proverbio sarebbe più soddisfacente. [D]

## 3. Temi

- Le 18 materie dell'archivio sono già temi pronti. In più: "Misto".
- Alcune sono poco adatte come tema (Parole comuni, Italiano, Inglese). Da decidere quali tenere.
- Il CSV non ha temi: qui non serve.

## 4. Interazione

- **Trascinamento** dalla prima all'ultima lettera, con aggancio alla direzione più vicina tra le 8, tolleranza in diagonale e segno che segue il dito. [D]
- **In alternativa, due tocchi**: prima e ultima lettera. Più preciso sulle griglie grandi. Il progetto web li ha entrambi.
- Il dito copre le lettere: la parola in corso va mostrata sopra la griglia. [D]
- Parola trovata: segno a penna attorno alle lettere, come su carta, e voce barrata nell'elenco. Vista l'estetica in bianco e nero, tratti tutti uguali sono più coerenti dei colori. [D]
- Sul telefono una griglia 12×12 dà caselle di circa 29 dp: leggibile e adatta al trascinamento. Con 15×15 si scende a 23 dp: meglio riservarla al tablet o prevedere lo zoom. [D]
- Elenco sempre visibile: sotto la griglia sul telefono, di lato sul tablet.
- Alla fine le lettere rimaste si evidenziano e si scrive la chiave.
- **Aiuti** [D]: mostra la prima lettera di una parola, mostra una parola intera, mostra una lettera della chiave.

## 5. Parole fuori elenco (31 dicembre 2026)

[M] 540 griglie dell'app, 60 per formato e livello. Parole che si leggono in una delle 8 direzioni, non sono in elenco e non stanno per intero dentro una parola dell'elenco. Mediana per griglia:

| Griglia | Da 3 lettere, archivio dell'app | Da 4, archivio | Da 4, dizionario ortografico | Da 4, dentro una parola dell'elenco |
|---|---|---|---|---|
| 8×8 | 36-41 | 6-7 | 10 | 8-9 |
| 10×10 | 70-72 | 13-14 | 20-21 | 14-16 |
| 12×12 | 102-107 | 20-22 | 31-33 | 22-23 |

- L'archivio ha 9.428 parole. Di sei trovate dall'utente ne conosce cinque: RENNA, NEO, RING, PIENO, SACCO. Manca RUTTO.
- Il [dizionario ortografico](https://www.npmjs.com/package/dictionary-it) (GPL 3) le conosce tutte e sei, ma accetta anche forme come GIOE, SOPE, PACAI e non ha i nomi propri che l'archivio ha: ROMA, ATENE, ORIONE.

Con le parole della 1.3.0 le misure sono rifatte in [parole-crociate.md](parole-crociate.md), punto 13.

## Conclusioni pratiche

1. Riscrivere in Kotlin il metodo del progetto web: è provato e veloce.
2. Generare sul dispositivo, senza pacchetti pronti.
3. Aggiungere il filtro delle parole indesiderate e, se vuoi, chiavi a frase.
4. Sul telefono fermarsi a 12×12 senza zoom.

## Dubbi aperti

- Chiave: parola singola o frase? Per le frasi serve un elenco scritto apposta.
- Quali materie proporre come tema.
- Tenere la modalità "solo definizioni" del livello Esperto?
