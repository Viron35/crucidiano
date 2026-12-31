package it.crucidiano.app.partita

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.IntrinsicMeasurable
import androidx.compose.ui.layout.IntrinsicMeasureScope
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.LayoutModifier
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import it.crucidiano.app.aspetto.Disposizione
import it.crucidiano.app.impostazioni.Mano

/**
 * L'impaginazione di una partita, uguale nei tre giochi. In verticale i comandi stanno sotto la griglia, in orizzontale
 * di fianco, dal lato della [mano]. Se lo spazio non basta si riduce la griglia, mai i comandi.
 * [sopra] è una riga appena sopra la griglia, larga quanto lei. [davanti], se c'è, prende il posto dei comandi nello
 * stesso spazio: la griglia non si sposta mai.
 */
@Composable
fun PaginaDiGioco(
    disposizione: Disposizione, mano: Mano, modifier: Modifier = Modifier,
    intestazione: @Composable () -> Unit, griglia: @Composable () -> Unit, comandi: @Composable () -> Unit,
    davanti: (@Composable () -> Unit)? = null, sopra: (@Composable () -> Unit)? = null,
) = Layout(
    listOf(
        intestazione, griglia,
        // Coperti restano, perché decidono quanto è grande la griglia, ma non si leggono e non si toccano.
        { Box(if (davanti != null) Modifier.clearAndSetSemantics {} else Modifier, propagateMinConstraints = true) { comandi() } },
        davanti ?: {},
        sopra ?: {},
    ),
    modifier,
) { (testate, griglie, sotto, davanti, righe), vincoli ->
    val larghezza = vincoli.maxWidth
    val testata = testate.single().measure(Constraints.fixedWidth(larghezza))
    val alto = testata.height + 8.dp.roundToPx()
    val libera = (vincoli.maxHeight - alto).coerceAtLeast(0)
    val riga = righe.singleOrNull()?.minIntrinsicHeight(larghezza) ?: 0
    val lato: Int
    val pannello: Constraints
    val xGriglia: Int
    val xPannello: Int
    val yPannello: Int
    if (disposizione == Disposizione.TABLET_ORIZZONTALE) {
        val spazio = 40.dp.roundToPx()
        lato = minOf(libera - riga, (larghezza - spazio) * 3 / 5)
        val fianco = minOf(larghezza - spazio - lato, 460.dp.roundToPx())
        val margine = (larghezza - lato - spazio - fianco) / 2
        xGriglia = if (mano == Mano.DESTRA) margine else margine + fianco + spazio
        xPannello = if (mano == Mano.DESTRA) margine + lato + spazio else margine
        yPannello = alto
        pannello = Constraints.fixed(fianco, libera)
    } else {
        lato = minOf(larghezza, libera - riga - sotto.single().minIntrinsicHeight(larghezza)).coerceAtLeast(0)
        xGriglia = (larghezza - lato) / 2
        xPannello = 0
        yPannello = alto + riga + lato
        pannello = Constraints.fixed(larghezza, libera - riga - lato)
    }
    val scacchiera = griglie.single().measure(Constraints.fixed(lato, lato))
    // I comandi si misurano anche da coperti: altrimenti Compose li considera sempre in attesa e ridisegna senza fine.
    val coperti = sotto.single().measure(pannello)
    val sottoGriglia = davanti.singleOrNull()?.measure(pannello) ?: coperti
    val sopraGriglia = righe.singleOrNull()?.measure(Constraints.fixed(lato, riga))
    layout(larghezza, vincoli.maxHeight) {
        testata.place(0, 0)
        sopraGriglia?.place(xGriglia, alto)
        scacchiera.place(xGriglia, alto + riga)
        sottoGriglia.place(xPannello, yPannello)
    }
}

/** Dice alla pagina di aver bisogno sempre di [altezza], qualunque cosa ci sia dentro. */
class Riserva(private val altezza: Dp) : LayoutModifier {
    override fun MeasureScope.measure(measurable: Measurable, constraints: Constraints) =
        measurable.measure(constraints).let { layout(it.width, it.height) { it.place(0, 0) } }

    override fun IntrinsicMeasureScope.minIntrinsicHeight(measurable: IntrinsicMeasurable, width: Int) = altezza.roundToPx()
}
