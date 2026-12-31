package it.crucidiano.app.prima

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import it.crucidiano.app.aspetto.Colori
import it.crucidiano.app.aspetto.Disposizione
import it.crucidiano.app.aspetto.Etichetta
import it.crucidiano.app.aspetto.Filetto
import it.crucidiano.app.aspetto.FilettoDoppio
import it.crucidiano.app.aspetto.FilettoVerticale
import it.crucidiano.app.aspetto.Miniatura
import it.crucidiano.app.aspetto.Pulsante
import it.crucidiano.app.aspetto.Stili
import it.crucidiano.app.aspetto.Testo
import it.crucidiano.app.aspetto.Voce
import it.crucidiano.app.aspetto.fissi
import it.crucidiano.app.crucipuzzle.progresso
import it.crucidiano.app.dati.PartitaAperta
import it.crucidiano.motori.Gioco
import it.crucidiano.motori.alla
import it.crucidiano.motori.crociate.PartitaCrociate
import it.crucidiano.motori.crociate.SchemaCrociate
import it.crucidiano.motori.crucipuzzle.PartitaCrucipuzzle
import it.crucidiano.motori.inLettere
import it.crucidiano.motori.sudoku.PartitaSudoku

/** Un gioco raccontato come un articolo. */
private data class Articolo(val titolo: String, val testo: String, val figura: List<String>, val occhiello: String, val azioni: Azioni? = null)

/** Cosa si può fare da un articolo. Le voci che non servono in questo momento sono `null`. */
private class Azioni(val gioco: String, val nuova: () -> Unit, val riprendi: (() -> Unit)?, val altre: Pair<String, () -> Unit>?)

/** Dove si va toccando un gioco. */
class Uscite(
    val nuova: (Gioco) -> Unit = {}, val riprendi: (PartitaAperta) -> Unit = {}, val aperte: (Gioco) -> Unit = {},
    val cronologia: () -> Unit = {}, val statistiche: () -> Unit = {}, val impostazioni: () -> Unit = {},
)

private val fissi = mapOf(
    Gioco.CROCIATE to Articolo(
        "Parole crociate",
        "Schemi sempre nuovi in tre formati e tre gradi di difficoltà. Si scrive a penna, o a matita quando non si è sicuri.",
        listOf("ARTE#", "L#.R.", "B.NO#", "A#.S.", "#.IO."), "Tre formati",
    ),
    Gioco.CRUCIPUZZLE to Articolo(
        "Crucipuzzle",
        "Parole nascoste in ogni direzione. Ciò che resta è una frase.",
        listOf("qzare", "lunat", "osrio", "tcive", "raman"), "Quindici temi",
    ),
    Gioco.SUDOKU to Articolo(
        "Sudoku",
        "Quattro livelli, tutti risolvibili con la sola logica.",
        listOf("5.3", ".7.", "6.1"), "Quattro livelli",
    ),
)

/** L'articolo di un gioco: parla dell'ultima partita usata, se ce n'è una. */
private fun articolo(gioco: Gioco, tutte: List<PartitaAperta>, uscite: Uscite): Articolo {
    val aperte = tutte.filter { it.gioco == gioco }
    val ultima = aperte.firstOrNull { it.partita != null }
    val altre = aperte.size - if (ultima == null) 0 else 1
    val articolo = fissi.getValue(gioco).copy(
        azioni = Azioni(
            gioco = fissi.getValue(gioco).titolo,
            nuova = { uscite.nuova(gioco) },
            riprendi = ultima?.let { { uscite.riprendi(it) } },
            altre = when (altre) {
                0 -> null
                1 -> "Un’altra aperta"
                else -> "Altre ${inLettere(altre)} aperte"
            }?.let { it to { uscite.aperte(gioco) } },
        ),
    )
    return when (val partita = ultima?.partita) {
        is PartitaCrociate -> articolo.copy(
            occhiello = "${partita.lato}×${partita.lato} · ${partita.livello.nome}",
            testo = partita.punto(),
            figura = List(5) { r ->
                (0..4).joinToString("") { c ->
                    val casella = r * partita.lato + c
                    val lettera = partita.lettera(casella)
                    when {
                        partita.schema.griglia[casella] == SchemaCrociate.NERA -> "#"
                        lettera == null -> "."
                        partita.aMatita(casella) -> "?$lettera"
                        else -> "$lettera"
                    }
                }
            },
        )
        is PartitaSudoku -> articolo.copy(
            occhiello = partita.livello.nome,
            testo = when (partita.vuote) {
                0 -> "Griglia piena, ma c’è almeno un errore."
                1 -> "Una sola casella da riempire."
                else -> "${inLettere(partita.vuote).replaceFirstChar(Char::uppercaseChar)} caselle da riempire."
            },
            figura = List(3) { r ->
                (0..2).joinToString("") { c ->
                    val casella = r * 9 + c
                    val cifra = partita.cifra(casella)
                    if (cifra == 0) "." else if (partita.data(casella)) "$cifra" else "*$cifra"
                }
            },
        )
        is PartitaCrucipuzzle -> articolo.copy(
            occhiello = "${partita.schema.tema.nome} · ${partita.livello.nome}",
            testo = "${partita.progresso()}.",
            figura = partita.schema.griglia.lowercase().chunked(partita.schema.lato).take(5).map { it.take(5) },
        )
        else -> articolo
    }
}

/** Quanto manca: "Completate al 62 per cento: mancano ventitré parole". */
private fun PartitaCrociate.punto(): String {
    if (piena) return "Griglia piena, ma c’è almeno un errore."
    val mancano = when (val quante = schema.parole.size - complete) {
        1 -> "manca una parola"
        else -> "mancano ${inLettere(quante)} parole"
    }
    return if (percentuale == 0) "Ancora tutte da scrivere: ${inLettere(schema.parole.size)} parole." else "Completate ${alla(percentuale)} per cento: $mancano."
}

@Composable
fun PrimaPagina(aperte: List<PartitaAperta>, uscite: Uscite) {
    val articoli = Gioco.entries.associateWith { articolo(it, aperte, uscite) }
    BoxWithConstraints(Modifier.fillMaxSize().safeDrawingPadding()) {
        val disposizione = Disposizione.per(maxWidth, maxHeight)
        val margine = if (disposizione == Disposizione.TELEFONO) 16.dp else 34.dp
        val carattere = LocalDensity.current.fontScale
        // Un tablet con le barre di Android può essere più basso di quanto chiede la pagina: si stringono le figure, mai i testi.
        val stretta = maxHeight < (if (disposizione == Disposizione.TABLET_VERTICALE) 1160.dp else 680.dp) * carattere
        // Sul telefono, invece, le due figure piccole prendono quel che avanza: senza di loro la pagina è alta 600 dp.
        val resto = maxHeight - 602.dp * carattere.coerceAtLeast(1f)
        Column(
            Modifier
                .verticalScroll(rememberScrollState())
                .heightIn(min = maxHeight)
                .height(IntrinsicSize.Min) // riempie lo schermo, ma cresce e scorre se il carattere è grande
                .padding(start = margine, end = margine, top = 8.dp),
        ) {
            when (disposizione) {
                Disposizione.TELEFONO -> {
                    Testata(corpo = 43.dp, motto = 14.sp)
                    // Misure prese sull'S25, il più basso: con cinque partite per gioco la pagina ci sta tutta.
                    Apertura(articoli.getValue(Gioco.CROCIATE), titolo = 39.sp, casella = 23.dp, corpo = 15.sp, aria = 9.dp)
                    Filetto()
                    DueColonne(
                        articoli, titolo = 25.sp, casella = (resto / 5).coerceIn(18.dp, 22.dp), corpo = 14.5.sp, spazio = 12.dp, aria = 9.dp,
                        affiancati = carattere <= 1.1f, // più grande, "Riprendi" non ci starebbe
                        etichetta = 10.5.sp, // "Letteratura · Difficile" su una riga
                    )
                }
                Disposizione.TABLET_VERTICALE -> {
                    Testata(corpo = 78.dp, motto = 19.sp)
                    Apertura(articoli.getValue(Gioco.CROCIATE), titolo = 64.sp, casella = if (stretta) 56.dp else 62.dp, corpo = 21.sp)
                    Filetto()
                    DueColonne(articoli, titolo = 40.sp, casella = if (stretta) 49.dp else 52.dp, corpo = 19.sp, spazio = 24.dp)
                }
                Disposizione.TABLET_ORIZZONTALE -> {
                    Testata(corpo = 78.dp, motto = 19.sp)
                    TreColonne(articoli, grande = if (stretta) 52.dp else 56.dp, casella = if (stretta) 34.dp else 38.dp)
                }
            }
            Filetto()
            Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                Voce("Cronologia", uscite.cronologia)
                Voce("Statistiche", uscite.statistiche)
                Voce("Impostazioni", uscite.impostazioni)
            }
        }
    }
}

@Composable
private fun Testata(corpo: Dp, motto: TextUnit) {
    FilettoDoppio()
    Testo(
        "CRUCIDIANO",
        Stili.Titolo.copy(fontSize = corpo.fissi(), letterSpacing = 0.055.em, textAlign = TextAlign.Center),
        Modifier.fillMaxWidth().padding(top = 10.dp, bottom = 4.dp),
    )
    Testo(
        "Giochi di parole e di numeri", Stili.Corsivo.copy(fontSize = motto, textAlign = TextAlign.Center),
        Modifier.fillMaxWidth().padding(bottom = 10.dp), Colori.Secondario,
    )
    FilettoDoppio()
}

/** L'articolo principale: titolo centrato a tutta pagina, figura e testo affiancati. */
@Composable
private fun Apertura(articolo: Articolo, titolo: TextUnit, casella: Dp, corpo: TextUnit, aria: Dp = 14.dp) {
    Column(
        Modifier.fillMaxWidth().padding(vertical = aria),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Etichetta(articolo.occhiello)
        Testo(
            articolo.titolo, Stili.Titolo.copy(fontSize = titolo, textAlign = TextAlign.Center),
            Modifier.padding(top = 5.dp, bottom = 10.dp),
        )
        val largo = casella > 30.dp // accanto alla figura c'è posto anche per i pulsanti
        Row(Modifier.height(IntrinsicSize.Min), Arrangement.spacedBy(if (largo) 26.dp else 14.dp)) {
            Miniatura(articolo.figura, casella)
            Column(Modifier.weight(1f)) {
                Testo(articolo.testo, Stili.Corpo.copy(fontSize = corpo))
                if (largo) articolo.azioni?.let { Azioni(it, affiancati = false, Modifier.weight(1f)) }
                else articolo.azioni?.let { Altre(it) }
            }
        }
        if (!largo) articolo.azioni?.let { Pulsanti(it, Modifier.padding(top = 10.dp), bassi = true) }
    }
}

@Composable
private fun ColumnScope.DueColonne(
    articoli: Map<Gioco, Articolo>, titolo: TextUnit, casella: Dp, corpo: TextUnit, spazio: Dp, aria: Dp = 14.dp,
    affiancati: Boolean = false, etichetta: TextUnit = Stili.Etichetta.fontSize,
) {
    Row(Modifier.fillMaxWidth().weight(1f)) {
        Colonna(
            articoli.getValue(Gioco.CRUCIPUZZLE), titolo, casella, corpo,
            Modifier.weight(1f).padding(end = spazio, top = aria, bottom = aria), affiancati, etichetta = etichetta,
        )
        FilettoVerticale()
        Colonna(
            articoli.getValue(Gioco.SUDOKU), titolo, casella, corpo,
            Modifier.weight(1f).padding(start = spazio, top = aria, bottom = aria), affiancati, etichetta = etichetta,
        )
    }
}

@Composable
private fun ColumnScope.TreColonne(articoli: Map<Gioco, Articolo>, grande: Dp, casella: Dp) {
    Row(Modifier.fillMaxWidth().weight(1f)) {
        Colonna(
            articoli.getValue(Gioco.CROCIATE), 56.sp, grande, 19.sp, Modifier.weight(1.9f).padding(end = 26.dp, top = 14.dp, bottom = 14.dp),
            affiancati = true, larga = true,
        )
        FilettoVerticale()
        Colonna(
            articoli.getValue(Gioco.CRUCIPUZZLE), 36.sp, casella, 17.sp, Modifier.weight(1f).padding(horizontal = 24.dp, vertical = 14.dp),
        )
        FilettoVerticale()
        Colonna(
            articoli.getValue(Gioco.SUDOKU), 36.sp, casella, 17.sp, Modifier.weight(1f).padding(start = 24.dp, top = 14.dp, bottom = 14.dp),
        )
    }
}

/** In una colonna [larga] il testo sta accanto alla figura; [affiancati] sono i pulsanti. */
@Composable
private fun Colonna(
    articolo: Articolo, titolo: TextUnit, casella: Dp, corpo: TextUnit, modifier: Modifier, affiancati: Boolean = false, larga: Boolean = false,
    etichetta: TextUnit = Stili.Etichetta.fontSize,
) = Column(modifier) {
    // Le figure hanno tutte la stessa larghezza, quale che sia il numero di caselle.
    val figura = @Composable { Miniatura(articolo.figura, casella * 5 / articolo.figura.size) }
    val testo = @Composable { Testo(articolo.testo, Stili.Corpo.copy(fontSize = corpo)) }
    Etichetta(articolo.occhiello, corpo = etichetta)
    Testo(articolo.titolo, Stili.Titolo.copy(fontSize = titolo), Modifier.padding(top = 5.dp, bottom = 9.dp))
    if (larga) {
        Row(horizontalArrangement = Arrangement.spacedBy(22.dp)) { figura(); testo() }
    } else {
        figura()
        Spacer(Modifier.height(8.dp))
        testo()
    }
    articolo.azioni?.let { Azioni(it, affiancati, Modifier.weight(1f), stretti = !larga) }
}

/** "Altre due aperte": si tocca come un collegamento, senza il riquadro che i pulsanti mostrano quando sono premuti. */
@Composable
private fun Altre(azioni: Azioni) {
    azioni.altre?.let { (testo, apri) ->
        // Il tocco vale comunque su 48 dp: Android allarga da solo le zone più piccole.
        Testo(
            testo, Stili.Collegamento,
            Modifier.clickable(interactionSource = null, indication = null, role = Role.Button, onClick = apri).padding(top = 4.dp, bottom = 2.dp),
        )
    }
}

/** I pulsanti stanno in fondo alla colonna, alla stessa altezza in tutti gli articoli. */
@Composable
private fun Azioni(azioni: Azioni, affiancati: Boolean, modifier: Modifier, stretti: Boolean = false) {
    Column(modifier.fillMaxWidth().padding(top = 6.dp), Arrangement.spacedBy(8.dp, Alignment.Bottom)) {
        Altre(azioni)
        if (affiancati) return@Column Pulsanti(azioni, stretti = stretti, bassi = stretti)
        azioni.riprendi?.let { Pulsante("Riprendi", it, Modifier.fillMaxWidth().voce(azioni, "riprendi"), principale = true) }
        Pulsante("Nuova", azioni.nuova, Modifier.fillMaxWidth().voce(azioni, "nuova"), principale = azioni.riprendi == null)
    }
}

/**
 * I pulsanti affiancati. In una colonna stretta "Riprendi", più lungo, prende un po' di spazio a "Nuova". Quelli [bassi]
 * lasciano il posto ad "Altre due aperte"; il tocco vale comunque su 48 dp.
 */
@Composable
private fun Pulsanti(azioni: Azioni, modifier: Modifier = Modifier, stretti: Boolean = false, bassi: Boolean = false) =
    Row(modifier.fillMaxWidth(), Arrangement.spacedBy(if (stretti) 8.dp else 10.dp)) {
        val altezza = if (bassi) Modifier.heightIn(max = 40.dp * LocalDensity.current.fontScale.coerceAtLeast(1f)) else Modifier
        azioni.riprendi?.let {
            Pulsante("Riprendi", it, altezza.weight(if (stretti) 1.3f else 1f).voce(azioni, "riprendi"), principale = true)
        }
        Pulsante("Nuova", azioni.nuova, altezza.weight(1f).voce(azioni, "nuova"), principale = azioni.riprendi == null)
    }

/** Letti ad alta voce, i pulsanti dei tre giochi sarebbero uguali. */
private fun Modifier.voce(azioni: Azioni, voce: String) = semantics { contentDescription = "${azioni.gioco}: $voce" }
