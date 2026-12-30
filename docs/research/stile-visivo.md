# Stile visivo

> **Superato in parte dalla Fase 2**: carta grigio giornale `#E8E7E3` invece della crema e nessun tema scuro. Valgono le [decisioni](../decisioni.md).

Ricerca del 30 dicembre 2026. **[V]** fonte verificata, **[S]** fonte secondaria, **[M]** controllato da me sui file dei font, **[D]** mia deduzione.

## 1. Cosa fa sembrare "giornale" una schermata [D]

In ordine di efficacia:
1. **Tipografia**: caratteri con grazie, titoli grandi e stretti tra filetti, testatina in maiuscoletto.
2. **Filetti e colonne**: linee sottili, doppie sotto la testata, colonne strette per le definizioni.
3. **Colore**: carta non bianca pura, inchiostro non nero puro, al massimo un colore d'accento.
4. **Scrittura a penna** sopra la stampa: è il contrasto che dà carattere all'app.
5. **Texture**: ultima per importanza e prima causa di illeggibilità.

Da evitare: ombre, angoli arrotondati, bottoni colorati, carta ingiallita o strappata. È uno stile, non una scenografia.

## 2. Font

Tutti hanno licenza **OFL** (si possono includere nell'app) e contengono le lettere accentate italiane, le virgolette e i trattini. [M] Confronto reale:

![Font a confronto](img/font-a-confronto.png)

| Uso | Consigliato | Perché | Alternativa |
|---|---|---|---|
| Titoli e testata | **Old Standard TT** | riproduce i caratteri [usati a fine Ottocento e inizio Novecento](https://fontsource.org/fonts/old-standard-tt/about) [S] | Playfair Display, più elegante ma con cifre "ballerine" |
| Definizioni e testi | **Source Serif 4** | molto leggibile in piccolo, si adatta alla dimensione, cifre allineate | [Newsreader](https://productiontype.com/font/newsreader), nato per la lettura a schermo |
| Lettere scritte a mano | **Kalam** | si legge bene, tratto da penna | Patrick Hand (più ordinato), Architects Daughter |
| Pulsanti e menu | lo stesso delle definizioni | meno caratteri, più coerenza | quello di sistema |

Osservazioni [M]:
- **Caveat**, il più usato in questi casi, è gradevole ma piccolo e inclinato: in caselle da 31 dp perde leggibilità.
- **Italiana** è molto sottile e nella prova il trattino lungo non si vedeva: adatto semmai a un solo titolo grande.
- Reenie Beanie, Shadows Into Light e Nothing You Could Do sono troppo leggeri per una casella.
- Peso contenuto: da 0,2 a 1,2 MB per file, riducibile togliendo gli alfabeti che non servono.

## 3. Carta [D, salvo indicazione]

- **Fondo pieno** color carta (per esempio `#F6F1E4`) più una **grana leggerissima**, contrasto 2-3%, fissa e non ripetuta in modo visibile.
- Due tecniche: una piccola immagine ripetuta, semplice ed economica, oppure uno shader ([AGSL, da Android 13](https://developer.android.com/develop/ui/views/graphics/agsl/using-agsl) [V]). **Consiglio l'immagine**: stesso effetto, nessun calcolo continuo.
- La grana sta sotto il testo e mai dentro le caselle attive.

## 4. Inchiostro e animazioni

- **Stampa**: quasi nero caldo (`#1C1A17`). **Penna**: blu scuro (`#1B2F6B`), così ciò che hai scritto si distingue da ciò che è stampato. Contrasto sulla carta: 15,4:1 e 11,2:1, ben oltre il minimo di 4,5:1. [M]
- **Scrittura animata**: per disegnare davvero ogni lettera serve il percorso della penna, che i font non contengono (hanno solo il contorno). Alternative:
  - rivelazione della lettera da sinistra a destra in 120-180 ms: semplice ed efficace;
  - 35 tracciati disegnati a mano (26 lettere e 9 cifre): più realistico, più lavoro.
- **Varietà**: piccole differenze di rotazione e posizione per casella, sempre le stesse per quella casella, evitano l'effetto "font".
- **Cancellatura**: la lettera svanisce. Errori: un segno di matita, non un fondo rosso.
- **Crucipuzzle**: ovale a penna attorno alla parola. **Fine partita**: un timbro o una firma, breve.
- Le animazioni non devono mai bloccare l'inserimento e vanno ridotte se il sistema lo chiede.

## 5. Tema scuro

- **Consigliato: "carta di notte"**: fondo quasi nero caldo, testo color carta, penna azzurro chiaro. Rilassante al buio e riconoscibile. [D]
- Il tuo progetto web tiene chiare le caselle anche nel tema scuro: fedele alla carta, ma al buio la griglia abbaglia.
- Il nero puro fa risparmiare batteria sugli schermi AMOLED ma toglie l'effetto carta.

## 6. Fluidità [D]

- Griglia disegnata in un solo canvas, non con un componente per casella.
- Sfondo e linee memorizzati; si ridisegna solo ciò che cambia.
- A schermo fermo non deve girare alcuna animazione: conta per la batteria.

## Conclusioni pratiche

1. Old Standard TT + Source Serif 4 + Kalam, da confermare guardandoli sul telefono.
2. Realismo leggero: grana appena percepibile, filetti, penna blu.
3. Animazioni brevi, disattivabili e mai bloccanti.

## Dubbi aperti

- Quanto realismo: pulito, leggero (consigliato) o marcato?
- Penna blu, nera o a scelta?
- Suoni (fruscio della penna) e vibrazione: sì, no, spenti di default?
