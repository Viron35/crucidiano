# Stile visivo

## Tipografia e impaginazione dei giornali

### Caratteristiche tipiche (verificato)
- **Titoli:** font serif condensati, grande corpo, spesso in grassetto o maiuscolo
- **Corpo:** serif leggibile (tradizionalmente Times, Century, Caslon)
- **Colonne:** testo in colonne strette (giornali a 5-6 colonne), giustificato
- **Testatone:** nome del giornale in font blackletter o serif display
- **Filetti:** linee sottili che separano le colonne e le sezioni
- **Numeri di pagina, date, sezioni** nell'intestazione
- **Fonte:** [Creative Market - 80s Editorial](https://creativemarket.com/blog/recreate-the-look-80s-editorial), [Newspack Brand](https://brand.newspack.com/typography/), [DesignShack - Newspaper Fonts](https://designshack.net/articles/inspiration/newspaper-fonts/)

### Texture della carta
- **Carta da giornale:** grana visibile, leggermente giallina/crema, non bianca pura
- **Tecniche digitali:** texture di grana sottile come sfondo, blend mode Multiply/Overlay/Soft Light
- **Effetti di invecchiamento:** ingiallimento, macchie d'inchiostro leggere, bordi scuriti
- **Attenzione:** non esagerare con le texture, che devono restare sullo sfondo senza interferire con la leggibilità
- **Fonte:** [Figma Vintage Newspaper Tutorial](https://grandavehousing.calpoly.edu/blog/create-a-vintage-newspaper-effect-in-figma-1764803793), [Print Pulse - Vintage Design Elements](https://print-pulse-marketing.pages.dev/guides/vintage-newspaper-design-elements)

### Resa dell'inchiostro
- **Inchiostro nero** su carta crema: il contrasto classico
- **Variazioni:** il nero non è mai uniforme sulla carta vera — leggere variazioni di intensità
- **Sbavature sottili:** un minimo blur o irregolarità ai bordi delle lettere dà autenticità
- **Per le griglie:** le linee della griglia come filetti di inchiostro, non linee digitali perfette

### Animazioni di scrittura
- **Effetto penna:** quando si inserisce una lettera, disegnarla come se fosse scritta a mano
  - Approccio: animazione breve (~200ms) con path drawing o fade-in
  - Alternativa più semplice: la lettera appare con un leggero effetto "ink spread"
- **Non esagerare:** l'animazione deve essere rapida e non rallentare il gioco
- **Mia deduzione:** un'animazione sottile di comparsa (scale + opacity) è efficace e semplice

---

## Layout tablet: pagina di giornale

### Concetto (dedotto)
Il Tab S9 con il suo schermo 11" a 16:10 ha un rapporto simile a un foglio di giornale. Questo permette:

**In orizzontale (landscape):**
- Due "colonne" di giornale: il gioco a sinistra, contenuti accessori a destra (definizioni, statistiche, elenco parole)
- Intestazione con testata del "giornale" (nome dell'app, data, sezione)
- Filetti verticali tra le sezioni
- Effetto "pagina aperta" di giornale

**In verticale (portrait):**
- Una "pagina" di giornale: gioco in alto, contenuti sotto
- Più simile a una rivista di enigmistica

### Approccio per telefono
- **Nessuna colonna:** layout a pannello singolo
- L'effetto giornale viene dato dalla tipografia, dalla texture e dai filetti
- La schermata iniziale può avere un aspetto da "prima pagina" con i tre giochi come "articoli"

---

## Font utilizzabili

### Font serif per titoli e testo (verificato)
| Font | Stile | Licenza | Accenti italiani | Note |
|---|---|---|---|---|
| **Noto Serif** | Transitional serif | OFL 1.1 | ✅ Completo (Latin Extended) | Ottimo per corpo testo, multilingua |
| **Lora** | Calligraphic serif | OFL 1.1 | ✅ Completo | Corsivo molto elegante, effetto calligrafico |
| **Literata** | Contemporary serif | OFL 1.1 | ✅ Completo | Progettato per lettura prolungata (Google Play Books) |
| **Source Serif 4** | Transitional serif | OFL 1.1 | ✅ Completo | Molto leggibile, stile classico |
| **Italiana** | Display/headline | OFL 1.1 | ✅ | Ispirata alla calligrafia italiana, pensata per titoli di giornale |
| **Roboto Serif** | Variable serif | OFL 1.1 | ✅ Completo | Si abbina a Roboto, stile moderno |
- **Fonte:** [Google Fonts](https://fonts.google.com), [Fontsource](https://fontsource.org), [FontSquirrel](https://www.fontsquirrel.com/fonts/list/language/italian)

### Font per effetto scrittura a mano
| Font | Stile | Licenza | Note |
|---|---|---|---|
| **Caveat** | Handwriting | OFL 1.1 | Leggibile, stile corsivo rilassato |
| **Patrick Hand** | Handwriting | OFL 1.1 | Stile blocchetto, molto leggibile |
| **Italianno** | Script | OFL 1.1 | Script elegante, meno leggibile in piccolo |
| **Carattere** | Calligraphic | OFL 1.1 | Corsivo italiano |

### Font per numeri (sudoku)
- Per il sudoku servono cifre chiaramente distinguibili (1 vs 7, 6 vs 9)
- **Raccomandazione:** usare il font serif principale per i numeri dati, e un font handwriting per i numeri inseriti dall'utente
- Questo rafforza la metafora "stampato + scritto a mano"

### Combinazione consigliata (mia raccomandazione)
- **Testata/titoli:** Italiana o Source Serif 4 Bold
- **Corpo/definizioni:** Noto Serif o Literata
- **Numeri/lettere inseriti dall'utente:** Caveat o Patrick Hand (effetto penna)
- **UI/pulsanti:** Roboto (è il default Android, familiare)

---

## Tema scuro

### Il problema (verificato)
- Lo stile "giornale su carta" è intrinsecamente chiaro (inchiostro scuro su carta chiara)
- Un tema scuro letterale (invertire i colori) distrugge la metafora
- **Fonte:** [Superhuman - Dark Themes](https://blog.superhuman.com/how-to-design-delightful-dark-themes/), [Material Design - Dark Theme](https://m2.material.io/design/color/dark-theme)

### Requisiti Android
- **AEP (Android Ecosystem Partner):** il supporto al tema scuro è richiesto per le app sul Play Store
- Anche per un'app personale, è buona pratica supportarlo (il tablet in camera da letto di sera)
- Rapporto contrasto minimo 4.5:1 (WCAG AA)
- Evitare bianco puro (#FFFFFF) su nero puro (#000000): causa halation
- **Fonte:** [Android AEP Dark Theme](https://developer.android.com/distribute/aep/aep-req-dark-theme), [Google Accessibility](https://support.google.com/accessibility/android/answer/7158390)

### Approccio consigliato (mia deduzione)
1. **Sfondo scuro caldo:** non #000000 ma un grigio-seppia scuro (es. #1A1612 o #1E1B18)
2. **Testo:** non bianco puro ma crema tenue (es. #E8E0D4)
3. **Texture carta:** versione scura della stessa texture, molto attenuata
4. **Griglia dei giochi:** le caselle della griglia restano **chiare** anche in tema scuro (come nel progetto web con `--cv-*`). Questo preserva l'effetto "foglio su cui scrivi" ed è un pattern comune nei giochi
5. **Effetto:** "stai leggendo il giornale in una stanza buia con una lampada"
6. **Filetti e bordi:** invertiti (chiari su scuro) ma con lo stesso spessore

### Il progetto web come riferimento
Il progetto web ha già un tema scuro con variabili CSS separate. Le caselle del cruciverba usano token `--cv-*` che restano chiari. Questa scelta è già validata e va mantenuta.

---

## Dubbi aperti
1. **Quanto realismo?** Texture carta realistica (con grana, ingiallimento) o stile piatto ispirato al giornale?
2. **Animazioni di scrittura:** quanto elaborate? Solo fade-in o effetto ink?
3. **Suoni:** suono di penna che scrive? Fruscio di pagina? O silenzio?
4. **Vibrazione aptica:** feedback tattile breve alla selezione/inserimento?
5. **Font della griglia:** serif (più "giornale") o mono (più leggibile in piccolo)?
6. **Schermata iniziale:** quanto deve sembrare una "prima pagina" di giornale?
