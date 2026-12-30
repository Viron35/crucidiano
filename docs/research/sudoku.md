# Sudoku

## Regole

### Base (verificato)
- Griglia 9×9 divisa in 9 riquadri 3×3
- Ogni riga, colonna e riquadro deve contenere i numeri da 1 a 9 senza ripetizioni
- La griglia di partenza ha alcune caselle già riempite (dati/givens)
- Esiste una sola soluzione valida

### Varianti comuni
- **Killer Sudoku:** gabbie con somma indicata, nessun numero ripetuto nella gabbia
- **Diagonal Sudoku:** anche le due diagonali principali devono contenere 1-9
- **Irregolare (Jigsaw):** riquadri di forma irregolare invece di 3×3
- **Mini Sudoku:** griglie 4×4 o 6×6 (utili per principianti o su schermi piccoli)
- **Mia deduzione:** per la prima versione, solo il sudoku classico 9×9. Le varianti possono arrivare dopo.

---

## Tecniche di risoluzione umane

### Livello 1: Singoli nudi (Naked Singles)
- Se una casella ha un solo candidato possibile, quel numero è la risposta
- Tecnica più basilare, sufficiente per i puzzle più semplici

### Livello 2: Singoli nascosti (Hidden Singles)
- Se un numero può stare in un'unica casella dentro una riga/colonna/riquadro, va lì
- Richiede di analizzare i candidati in un'unità intera

### Livello 3: Coppie nude/nascoste (Naked/Hidden Pairs)
- Due caselle in un'unità con gli stessi due candidati → quei numeri si eliminano dalle altre caselle dell'unità
- Analogamente per triple e quadruple

### Livello 4: Incastri (Pointing/Claiming, Box-Line Reduction)
- Se un candidato in un riquadro è limitato a una sola riga/colonna, si elimina dalla stessa riga/colonna negli altri riquadri
- E viceversa

### Livello 5+: Tecniche avanzate
- X-Wing, Swordfish, XY-Wing, Coloring, ecc.
- Raramente necessarie per puzzle generati per il pubblico generale

### Classificazione per il progetto web esistente
Il generatore web usa `valuta()` con questa scala:
- **1:** solo singoli nudi → Principiante
- **2:** singoli (nudi + nascosti) → Facile/Medio
- **3:** coppie e incastri → Difficile
- **9:** oltre (tecniche avanzate) → Esperto

---

## Generazione con soluzione unica

### Approccio classico (verificato)
1. **Generare una griglia completa valida:** riempire casualmente una griglia 9×9 rispettando le regole (backtracking con randomizzazione)
2. **Rimuovere caselle una alla volta:** per ogni casella rimossa, verificare che la soluzione resti unica
3. **Verifica unicità:** risolvere con un solver che conta le soluzioni (se ne trova più di una, la casella non si può rimuovere)
4. **Criterio di stop:** fermarsi quando si raggiunge il numero desiderato di caselle date, o quando non si possono rimuovere altre caselle senza perdere l'unicità
- **Fonte:** [Washington Math MCM](https://sites.math.washington.edu/~morrow/mcm/team_2280_summary.pdf), [UAF CS](https://www.cs.uaf.edu/2008/mcm/sudoku_2008mcm_halliday_rutter_stjohn.pdf)

### Difficoltà basata sulle tecniche (verificato)
- **Non basta contare le caselle date:** un puzzle con 30 dati che richiede X-Wing è molto più difficile di uno con 25 dati risolvibile solo con singoli nudi
- L'**Explainer Rating (ER)** assegna un punteggio basato sulla tecnica più complessa necessaria (da 1.0 a 6.2+)
- Approccio pratico: dopo la rimozione, risolvere con un solver umano simulato che applica le tecniche in ordine di complessità. Se il puzzle richiede tecniche del livello desiderato, è accettato.
- **Fonte:** [Difficulty Rating paper](https://arxiv.org/pdf/1403.7373)

### Approccio del progetto web
Il generatore in `sudoku.js` fa esattamente questo:
- Genera una griglia casuale completa
- Rimuove caselle simmetricamente
- `valuta()` stima la tecnica richiesta (1=singoli nudi, 2=singoli, 3=coppie/incastri, 9=avanzato)
- Livelli con `date` minime (da 44 per Principiante a 22 per Esperto) e `tecniche` massime
- Questo approccio è direttamente trasferibile in Kotlin

---

## Funzioni attese

### Note (pencil marks) (verificato)
- Annotare i candidati possibili in ogni casella (1-9 in piccolo)
- **Auto-note opzionale:** riempimento automatico di tutti i candidati
- **Pulizia automatica:** quando si inserisce un numero, rimuovere quel candidato dalle caselle nella stessa riga/colonna/riquadro
- Le note sono visivamente distinte dal numero confermato (più piccole, colore diverso)
- **Fonte:** App Store listings (Sudoku Classic, Cuspart, Sudoku Auto-Note)

### Evidenziazioni (verificato)
- Tocco su un numero → evidenziare tutte le occorrenze di quel numero nella griglia
- Evidenziare riga, colonna e riquadro della casella selezionata
- Evidenziare i conflitti (stesso numero nella stessa unità)
- **Fonte:** multiple app listings

### Annulla/Ripeti (verificato parzialmente)
- Cronologia illimitata di mosse
- Sia per numeri confermati che per note
- Almeno una app offre "Unlimited Undo/Redo"
- **Mia deduzione:** implementare come stack di azioni (inserimento, cancellazione, nota aggiunta/rimossa)

### Controllo errori (verificato)
- **Modalità senza errori:** nessun feedback (il classico)
- **Evidenziazione conflitti:** mostra solo i numeri che violano le regole (non confronta con la soluzione)
- **Confronto con la soluzione:** mostra se il numero è giusto o sbagliato
- **Limite errori opzionale:** 3, 5, 10 errori, o illimitato
- **Fonte:** multiple app listings

### Aiuti che spiegano (verificato parzialmente)
- Il livello più utile: non solo rivelare il numero, ma spiegare **quale tecnica** usarlo e **perché**
- Es. "La casella R3C5 può essere solo 7 perché è un singolo nascosto nella colonna 5: il 7 non può stare in nessuna altra casella della colonna"
- Poche app lo fanno bene. Una offre "Instructional Hints" che spiegano passo per passo
- **Fonte:** [Sudoku BrainTrain](https://apps.apple.com/us/app/-/id6759259527)

### Timer e statistiche
- Cronometro (facoltativo)
- Tempo migliore per livello
- Partite completate/abbandonate

---

## Dubbi aperti
1. **Varianti nella v1?** Solo 9×9 classico, o anche mini 4×4/6×6?
2. **Auto-note:** attivarle di default o solo su richiesta?
3. **Aiuti con spiegazione:** quanto investire nella spiegazione? È complesso da implementare bene
4. **Generazione on-device vs pre-generata:** generare in tempo reale (pochi secondi) o avere un database di puzzle pronti?
5. **Simmetria nella rimozione:** il progetto web usa rimozione simmetrica (estetica). Mantenerla?
