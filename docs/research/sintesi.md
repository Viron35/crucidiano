# Sintesi della ricerca

## Conclusioni principali

**Stack:** Kotlin + Jetpack Compose è la scelta più adatta. L'app è solo Android, i giochi sono griglie interattive (non sprite), e Compose offre layout adattivi nativi per tutti e 5 i dispositivi target. Flutter e Godot aggiungono complessità senza vantaggi reali.

**Dispositivi:** tutti supportano Android 17 (One UI 9). Target minimo SDK: Android 14 (API 34). La S Pen è disponibile solo su Galaxy S26 Ultra e Tab S9. I telefoni hanno schermi da 6.2"-6.9" (compact width), il tablet 11" (expanded width, 16:10).

**Layout:** usare le window size classes di Compose. Telefoni: pannello singolo. Tablet: due pannelli (griglia + contenuti accessori). Supportare rotazione e multi-window senza perdere lo stato della partita.

**Installazione:** ADB rimane aperto e senza restrizioni nonostante le nuove regole Google di settembre 2026. L'aggiornamento via ADB preserva i dati se la firma è la stessa. Conservare il keystore fuori dal repository.

**Contenuti per le parole crociate:** l'archivio web esistente (41K definizioni curate in 18 materie) è la base più solida. Il CSV da 447K coppie va analizzato per qualità ma è una risorsa enorme. I dizionari aperti (witalian, Morph-it!, Wiktionary) forniscono liste di parole ma non definizioni stile cruciverba.

**S Pen:** Samsung non offre API per il riconoscimento calligrafico. Google ML Kit Digital Ink Recognition funziona offline ma è complesso da integrare per singoli caratteri. Consiglio: usare la S Pen come puntatore preciso (selezione, navigazione) e la tastiera per l'input. La scrittura a mano è rimandabile alla v2.

**Stile giornale:** font serif + texture carta + filetti + colonne. Font consigliati: Italiana/Source Serif 4 per i titoli, Noto Serif/Literata per il corpo, Caveat per l'effetto "scritto a mano". Tema scuro: sfondo seppia scuro, caselle della griglia che restano chiare (pattern già validato nel progetto web).

**Sudoku:** il generatore del progetto web (backtracking + valutazione tecnica) è direttamente trasferibile. 5 livelli basati sulle tecniche di risoluzione, non solo sul numero di caselle date.

**Crucipuzzle:** il generatore del progetto web (tre fasi: parole, buchi, chiave + verifica unicità) è solido. Attenzione alla dimensione della griglia su telefono (15×15 potrebbe richiedere zoom obbligatorio).

---

## Decisioni da prendere

### App in generale
1. Nome dell'app
2. Sfida giornaliera: sì/no e per quali giochi
3. Statistiche: quanto dettagliate
4. Sincronizzazione tra dispositivi: separata, esportazione manuale, o sincronizzazione
5. Orientamento: libero o bloccato su telefono

### S Pen
6. Usarla nella v1 (solo come puntatore) o rimandare tutto alla v2

### Parole crociate
7. Stile schema: italiano classico (non simmetrico, 2 lettere ammesse) o ibrido
8. Dimensioni griglie per telefono e tablet
9. Origine contenuti: solo archivio web, o anche CSV dopo verifica
10. Tastiera: custom (solo lettere) o di sistema
11. Aiuti: quali livelli

### Crucipuzzle
12. Dimensioni griglie per livello (il progetto web va da 8 a 15)
13. Aiuti specifici
14. Temi o solo materie dall'archivio

### Sudoku
15. Varianti nella v1 o solo 9×9 classico
16. Auto-note: attive di default o su richiesta
17. Aiuti con spiegazione del ragionamento: nella v1 o rimandati
18. Generazione in tempo reale o puzzle pre-generati

### Stile visivo
19. Livello di realismo della texture carta
20. Animazioni di scrittura: sì/no e complessità
21. Suoni e vibrazione
22. Layout della schermata iniziale (quanto "prima pagina")

### Priorità
23. Cosa entra nella v1 e cosa è rimandato
