package it.crucidiano.app.crucipuzzle

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.IntrinsicMeasurable
import androidx.compose.ui.layout.IntrinsicMeasureScope
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasurePolicy
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.layout.Placeable
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import it.crucidiano.app.aspetto.Colori
import it.crucidiano.app.aspetto.LocalPenna
import it.crucidiano.app.aspetto.Stili
import it.crucidiano.app.aspetto.Testo
import it.crucidiano.motori.crucipuzzle.PartitaCrucipuzzle

/** Le parole da trovare, in colonne: quelle trovate sono barrate a penna. */
@Composable
fun Elenco(partita: PartitaCrucipuzzle, corpo: TextUnit, modifier: Modifier = Modifier) = Layout(
    { partita.schema.parole.forEachIndexed { i, n -> Parola(n.testo, i in partita.stato.trovate, corpo) } }, modifier, Colonne,
)

@Composable
private fun Parola(testo: String, trovata: Boolean, corpo: TextUnit) {
    val penna = LocalPenna.current.colore
    val barra by animateFloatAsState(if (trovata) 1f else 0f, tween(150))
    Testo(
        testo, Stili.Corpo.copy(fontSize = corpo),
        Modifier
            .semantics { if (trovata) stateDescription = "trovata" }
            .drawWithContent {
                drawContent()
                if (barra > 0f) {
                    val fuori = 3.dp.toPx()
                    val da = Offset(-fuori, size.height * 0.58f)
                    val a = Offset(size.width + fuori, size.height * 0.46f)
                    drawLine(penna, da, da + (a - da) * barra, 1.8.dp.toPx(), StrokeCap.Round)
                }
            },
        if (trovata) Colori.Secondario else Colori.Inchiostro,
    )
}

/**
 * Più colonne possibile, fino a quattro, ognuna larga quanto la sua parola più lunga. Si leggono dall'alto in basso.
 * L'elenco non chiede altezza: se non ci sta scorre, e la griglia resta grande.
 */
private object Colonne : MeasurePolicy {
    override fun MeasureScope.measure(measurables: List<Measurable>, constraints: Constraints): MeasureResult {
        val parole = measurables.map { it.measure(Constraints()) }
        val spazio = 16.dp.roundToPx()
        val sporge = 3.dp.roundToPx() // la barra esce un poco dalla parola, da tutti e due i lati
        val larga = constraints.maxWidth - 2 * sporge
        fun colonne(quante: Int) = parole.chunked((parole.size + quante - 1) / quante)
        fun larghezza(colonne: List<List<Placeable>>) =
            colonne.sumOf { c -> c.maxOf { it.width } } + spazio * (colonne.size - 1)
        val colonne = (4 downTo 2).map(::colonne).firstOrNull { larghezza(it) <= larga } ?: colonne(1)
        // Lo spazio che avanza si divide tra le colonne, senza allontanarle troppo.
        val avanzo = (larga - larghezza(colonne)) / (colonne.size - 1).coerceAtLeast(1)
        val distanza = spazio + avanzo.coerceIn(0, 24.dp.roundToPx())
        val riga = parole.maxOf { it.height } + 4.dp.roundToPx()
        return layout(constraints.maxWidth, riga * colonne.maxOf { it.size }) {
            var x = sporge
            for (colonna in colonne) {
                colonna.forEachIndexed { i, parola -> parola.place(x, i * riga + 2.dp.roundToPx()) }
                x += colonna.maxOf { it.width } + distanza
            }
        }
    }

    override fun IntrinsicMeasureScope.minIntrinsicHeight(measurables: List<IntrinsicMeasurable>, width: Int) = 0
}
