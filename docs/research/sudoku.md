# Sudoku

Ricerca del 30 dicembre 2026. **[V]** fonte verificata, **[S]** fonte secondaria, **[M]** misurato da me, **[D]** mia deduzione.

## 1. Regole e varianti

Griglia 9×9, cifre da 1 a 9 senza ripetizioni in righe, colonne e riquadri 3×3, **una sola soluzione**. Varianti [D]: diagonale (X), irregolare, Killer (gabbie con somma), 6×6, 16×16. La diagonale è la più economica da aggiungere: una regola in più, stessa interfaccia.

## 2. Tecniche umane

Raggruppate dalla più semplice, sulla base dell'[elenco di HoDoKu](https://hodoku.sourceforge.net/en/techniques.php) [V]. La divisione in fasce è mia [D].

| Fascia | Tecniche |
|---|---|
| 1. Base | ultima casella libera, singolo nascosto, singolo nudo |
| 2. Incastri | candidati bloccati (riquadro-riga e riga-riquadro) |
| 3. Gruppi | coppie, terne e quaterne, nude e nascoste |
| 4. Figure | X-Wing, Swordfish, Skyscraper, aquilone, XY-Wing, XYZ-Wing, rettangolo unico |
| 5. Catene | colorazione, catene XY, catene alternate, insiemi quasi bloccati |

## 3. Difficoltà

- HoDoKu assegna a ogni tecnica un livello e un punteggio. Il livello del sudoku non può essere inferiore a quello del passo più difficile; il punteggio totale può alzarlo. I sudoku troppo facili per il livello richiesto si scartano. [V] ([documentazione](https://hodoku.sourceforge.net/en/docs_cre.php))
- Uno studio su migliaia di ore di gioco reale mostra che un modello basato sul **modo umano di risolvere** predice bene i tempi: correlazione 0,88, fino a 0,95 combinando più misure. [V, letto nel sommario] ([Pelánek](https://arxiv.org/abs/1403.7373))
- Il numero di caselle date è quindi solo un parametro estetico, non la misura della difficoltà. [D]

## 4. Generazione

1. riempire una griglia completa a caso;
2. togliere coppie di caselle simmetriche, verificando ogni volta che la soluzione resti unica;
3. risolvere con le sole tecniche umane e assegnare il livello;
4. scartare e riprovare se il livello non è quello richiesto.

### Prova del generatore del tuo progetto web [M]

40 sudoku per livello:

| Livello | Soluzione unica | Caselle date (mediana) | Tecnica più difficile richiesta | Tempo mediano |
|---|---|---|---|---|
| Principiante | 40/40 | 44 | singoli nudi: 40 | 1 ms |
| Facile | 40/40 | 36 | singoli nudi: **33**, nascosti: 7 | 1 ms |
| Medio | 40/40 | 30 | singoli nudi: **14**, nascosti: 26 | 2 ms |
| Difficile | 40/40 | 26 | incastri o gruppi: 39 | 46 ms |
| Esperto | 40/40 | 26 | oltre le tecniche conosciute: 40 | 122 ms |

**Cosa va bene**: unicità sempre garantita e tempi ottimi.

**Cosa va corretto**:
- **Facile e Medio si distinguono poco**: molti "Medio" si risolvono con la sola tecnica del Principiante, cambia solo il numero di caselle date.
- **Esperto non è certificato**: significa "il risolutore non ci riesce", quindi potrebbe richiedere tentativi alla cieca. Per garantire che si risolva con la logica serve un risolutore che conosca almeno la fascia 4.
- Il singolo nascosto è valutato più difficile di quello nudo, ma a occhio è spesso il contrario: HoDoKu lo elenca per primo. [D]

### Livelli proposti [D]

| Livello | Richiede | Caselle date |
|---|---|---|
| Facile | singoli nascosti evidenti | 36-42 |
| Medio | anche singoli nudi, almeno alcuni | 30-35 |
| Difficile | almeno un incastro o una coppia | 26-30 |
| Esperto | almeno una terna, X-Wing o simile | 23-28 |
| Diabolico (forse dopo) | catene | 22-27 |

Tutti risolvibili con la logica, senza tentare a caso.

## 5. Interazione

- **Doppio modo di inserire** [D]: casella e poi cifra, oppure cifra e poi caselle. Il secondo è più rapido per riempire più caselle con lo stesso numero.
- **Note**: a mano, con pulsante per riempirle tutte. Quando scrivi una cifra, le note uguali nelle caselle collegate si cancellano da sole. Le recensioni lamentano la [pulizia manuale delle note](https://apps.apple.com/us/app/sudoku/id521559009). [S]
- **Evidenziazioni**: riga, colonna, riquadro e cifre uguali. Tutte disattivabili: [c'è chi le vuole spente](https://apps.apple.com/app/sudoku/id418044512). [S]
- **Annulla / ripeti** senza limiti, salvati con la partita.
- **Errori**, tre modi [D]: nessun controllo, solo su richiesta, segnalazione immediata. Mai una "vita" che finisce la partita.
- Cifre già complete segnate sul tastierino.

## 6. Aiuti che spiegano

Il riferimento è [Good Sudoku](https://www.macstories.net/reviews/game-day-good-sudoku/), apprezzato perché insegna le tecniche invece di dare solo la risposta. [S] Tre passi [D]:

1. **Dove guardare**: evidenzia la zona.
2. **Perché**: nomina la tecnica e la spiega ("In questo riquadro il 7 può stare solo qui, perché…").
3. **Risposta**: inserisce la cifra o toglie i candidati.

Lo stesso risolutore serve per valutare la difficoltà e per dare gli aiuti: va progettato così dall'inizio, facendogli restituire i passi e non solo un numero.

## Conclusioni pratiche

1. Generazione sul dispositivo: è istantanea e infinita.
2. Un unico risolutore a tecniche umane per difficoltà e aiuti, almeno fino alla fascia 4.
3. Test su centinaia di sudoku per livello: soluzione unica e tecnica massima coerente.

## Dubbi aperti

- Quattro o cinque livelli?
- Variante diagonale nella prima versione o dopo?
- Fino a quale fascia vuoi le spiegazioni? Ogni tecnica in più richiede testo e grafica propri.
