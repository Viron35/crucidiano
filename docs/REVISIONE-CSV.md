# Come rivedo le parole del CSV

Il CSV ha 447.163 righe con definizione, risposta e lunghezza. Non dice quanto è difficile una definizione, quanto è nota una parola, né se si scrive con spazi o accenti. Contiene righe di servizio, doppioni ed errori. Per questo nessuna parola entra nell'app senza una rilettura.

Il lavoro va a lotti di circa 600 parole. Di ogni lotto ricevi i numeri e 100 definizioni a caso da leggere; il lotto dopo parte solo quando dici che va bene.

## I passi

**1. Filtri automatici.** Tengo le risposte da 3 a 5 lettere: sono quelle che si ripetono di più negli schemi. Scarto le righe che:
- parlano del gioco invece che della parola («soluzione», «5 lettere»);
- superano i 70 caratteri o hanno caratteri rovinati;
- contengono la risposta;
- ripetono una definizione già vista.

Da 160.071 righe corte ne restano 145.894.

**2. Graduatoria.** Tolgo le parole che l'archivio ha già e quelle scartate nei lotti precedenti. Ordino le altre per numero di definizioni diverse nel CSV: più ne ha una parola, più è usata nei cruciverba.

**3. Scheda.** Per ogni parola preparo fino a 9 definizioni diverse tra loro. Restano fuori:
- i giochi di lettere («Fine di stagione», «In mezzo al mare»);
- i riferimenti che invecchiano («oggi», «attuale», «quest'anno»);
- le canzoni.

**4. Rilettura, una parola per volta.** Decido se la parola entra, poi scelgo fino a 4 definizioni e le tengo, le correggo o le riscrivo. Assegno:

| Cosa | Come |
|---|---|
| Livello della definizione | Facile: dice la cosa. Medio: chiede una conoscenza o un passaggio. Difficile: gioca con le parole o chiede una conoscenza meno comune. Ogni parola ne ha almeno una per livello |
| Notorietà della parola | 1 nota a tutti; 2 abbastanza nota; 3 rara: mai nel Facile, poche nel Medio |
| Testo | Tutto maiuscolo, senza accenti e per esteso; con gli spazi se sono più parole: OBLO, BABY SITTER |

**5. Controlli automatici.** Lo script corregge i refusi meccanici del CSV: spazi dopo l'apostrofo e dentro le virgolette, «dànno», «nè». Poi controlla lunghezza, punto finale, apostrofi e virgolette, risposta non contenuta nella definizione, doppioni. Gli stessi controlli girano a ogni compilazione dell'app: un errore la ferma e dice file e riga.

**6. Seconda lettura.** Rileggo tutto il lotto nella forma in cui si vedrà in partita: refusi, concordanza, fatti sbagliati o superati.

**7. Campione.** Leggi 100 definizioni prese a caso. Il lotto va bene se quelle sbagliate o incomprensibili sono al massimo 3.

## Quali parole entrano

| | Entra | Resta fuori |
|---|---|---|
| Inglese | Le parole che si usano in italiano: WEEKEND, LEADER, SHOPPING, TOAST. La definizione parla dell'uso italiano | Quelle che si capiscono solo sapendo l'inglese: LOST, RAIN, WHO, CAR |
| Altre lingue | Le parole entrate in italiano e quelle note: OLÉ, POIS | RAT, AIN e OUI, solo francesi; NEIN, solo tedesco; SALAM, solo arabo; IAM, solo latino |
| Nomi di persona | Se c'è almeno una persona nota: SEAN (Connery), LIZ (Taylor) | Se le persone sono poco note: ANN, ROD, ALEC |
| Luoghi | Anche poco noti, con notorietà 3: ARONA, ETON | Se non c'è nessuna definizione chiara |
| Forme accorciate | Le sigle che si dicono così: ABS, LSD. Le forme tronche che si usano parlando: BEN, FAR, SAN. Le abbreviazioni italiane: TEN, DOTT, PAG; la definizione avvisa sempre, con «(abbr.)» o «in breve» | Le abbreviazioni straniere che in italiano non si usano |
| Pezzi di parola | Se la parola ha anche un significato suo: ANTE (dell'armadio) | Prefissi, suffissi e parole che vivono solo dentro un nome: OTO, IPO, TOR |
| Parole antiche o da cruciverba | ALEA, EPA, REFE, con notorietà 3 | Se hanno solo significati oscuri: ANI, ARI |
| Parole offensive | | Quelle che oggi offendono: NEGRI, anche se è un cognome |

Le regole di scrittura delle definizioni sono in [SPEC.md](SPEC.md), punto 9.3.

## Cosa la revisione non garantisce

- I fatti li controllo con quello che so, senza cercare ogni definizione online. Uno sbagliato può sfuggire.
- Livello e notorietà sono un mio giudizio: tu puoi trovare facile ciò che ho messo difficile.

## Come segnalare qualcosa

Scrivi la parola e che cosa non va, per esempio «LOST: è inglese». Se è un caso singolo lo correggo. Se è un tipo di errore cambio la regola qui sopra e ricontrollo anche i lotti già fatti. Dalla tappa 8 potrai segnalare una definizione dall'app.

## Dove stanno le cose

| File | Contenuto |
|---|---|
| `contenuti/originali/cruciverba.csv.xz` | il CSV come lo hai dato, mai modificato |
| `contenuti/parole/csv-01.tsv` … | un file per lotto rivisto |
| `contenuti/parole/inglesismi.tsv` | gli inglesismi con le definizioni scritte da me |
| `contenuti/parole/abbreviazioni.tsv` | le abbreviazioni italiane, con le definizioni scritte da me |
| `contenuti/parole/richieste.tsv` | le parole mancanti trovate giocando, con le definizioni scritte da me |
| `contenuti/scartate.tsv` | le parole scartate, con il motivo: non vengono riproposte |
| `strumenti/csv/revisione.py` | filtri, graduatoria, schede, scrittura del lotto e campione |

## Lotti

| Lotto | Schede lette | Entrate dal CSV | Definizioni | Scartate | Stato |
|---|---|---|---|---|---|
| 01 | 650 | 617 | 2.414 | 23 | 623 parole nella 0.7.0; 4 tolte dopo le prime correzioni sul [campione](campione-csv-01.md). Campione approvato il 31 dicembre 2026 |
| 02 | 720 | 695 | 2.322 | 25 | Nella 0.7.2. [Campione](campione-csv-02.md) approvato il 31 dicembre 2026 |
| 03 | 740 | 719 | 2.297 | 21 | Nella 0.7.3. [Campione](campione-csv-03.md) approvato il 31 dicembre 2026 |

Le parole corte dal CSV sono 2.031, con 7.033 definizioni: il traguardo delle 2.000 è raggiunto.

Le altre 10 schede del lotto 01 erano 8 inglesismi e 2 abbreviazioni (TEN e RAG), riscritti nei loro file. In `csv-01.tsv` ci sono anche 10 parole più lunghe, le forme intere delle abbreviazioni: DOTTORE, ECCETERA, ESEMPIO, FIGURA, PAGINA, PROFESSORE, RAGIONIERE, SIGNORA, SIGNORE e TENENTE.

## Correzioni ricevute

| Data | Correzione | Cosa è cambiato |
|---|---|---|
| 31 dicembre 2026 | LOST e RAIN sono solo inglesi | Tolta la materia inglese dall'archivio web |
| 31 dicembre 2026 | «oblò» non è in maiuscolo | Testo in maiuscolo e senza accenti nei file del CSV e degli inglesismi; il maiuscolo è controllato a ogni compilazione |
| 31 dicembre 2026 | «ten.» non ha un significato preciso | Tolti 7 pezzi di parola, anche dall'archivio web. Le 17 abbreviazioni, prima tolte e poi rimesse, hanno definizioni nuove che avvisano sempre |
| 31 dicembre 2026 | Le abbreviazioni aiutano a incastrare: solo quelle italiane | Sono in `contenuti/parole/abbreviazioni.tsv`, e valgono solo per le parole crociate |
