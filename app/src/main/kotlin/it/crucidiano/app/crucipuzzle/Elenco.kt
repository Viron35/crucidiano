package it.crucidiano.app.crucipuzzle

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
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
import androidx.compose.ui.unit.em
import it.crucidiano.app.aspetto.Colori
import it.crucidiano.app.aspetto.LocalPenna
import it.crucidiano.app.aspetto.Stili
import it.crucidiano.app.aspetto.Testo
import it.crucidiano.app.aspetto.durata
import it.crucidiano.motori.crucipuzzle.PartitaCrucipuzzle
import kotlin.math.roundToInt

/** Le parole da trovare, in colonne. Quelle trovate sono barrate a penna, le altre si toccano per avere un aiuto. */
@Composable
fun Elenco(partita: PartitaCrucipuzzle, corpo: TextUnit, onAiuto: (Int) -> Unit, modifier: Modifier = Modifier) = Layout(
    {
        val stato = partita.stato
        partita.schema.parole.forEachIndexed { i, n ->
            Parola(n.testo, i in stato.trovate, i in stato.svelate, scelta = i == stato.aiuto, corpo) { onAiuto(i) }
        }
    },
    modifier, Colonne,
)

@Composable
private fun Parola(testo: String, trovata: Boolean, svelata: Boolean, scelta: Boolean, corpo: TextUnit, onAiuto: () -> Unit) {
    val penna = if (svelata) Colori.Secondario else LocalPenna.current.colore
    val tocco = remember { MutableInteractionSource() }
    val premuta by tocco.collectIsPressedAsState()
    val barra by animateFloatAsState(if (trovata) 1f else 0f, tween(durata(150)))
    Testo(
        testo, Stili.Corpo.copy(fontSize = corpo, lineHeight = 1.25.em),
        Modifier
            .clickable(tocco, indication = null, enabled = !trovata, onClickLabel = "Aiuto", onClick = onAiuto)
            .semantics { if (trovata) stateDescription = "trovata" }
            .background(if (premuta || scelta) Colori.Selezione else Color.Transparent)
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
 */
internal object Colonne : MeasurePolicy {
    override fun MeasureScope.measure(measurables: List<Measurable>, constraints: Constraints): MeasureResult {
        val parole = measurables.map { it.measure(Constraints()) }
        val spazio = 12.dp.roundToPx()
        val sporge = 3.dp.roundToPx() // la barra esce un poco dalla parola, da tutti e due i lati
        val larga = constraints.maxWidth - 2 * sporge
        fun colonne(quante: Int) = parole.chunked((parole.size + quante - 1) / quante)
        fun larghezza(colonne: List<List<Placeable>>) =
            colonne.sumOf { c -> c.maxOf { it.width } } + spazio * (colonne.size - 1)
        val colonne = (4 downTo 2).map(::colonne).firstOrNull { larghezza(it) <= larga } ?: colonne(1)
        // Lo spazio che avanza si divide tra le colonne, senza allontanarle troppo.
        val avanzo = (larga - larghezza(colonne)) / (colonne.size - 1).coerceAtLeast(1)
        val distanza = spazio + avanzo.coerceIn(0, 28.dp.roundToPx())
        val vuoto = (parole.first().height * 0.12f).roundToInt()
        val riga = parole.maxOf { it.height } + vuoto
        return layout(constraints.maxWidth, riga * colonne.maxOf { it.size }) {
            var x = sporge
            for (colonna in colonne) {
                colonna.forEachIndexed { i, parola -> parola.place(x, i * riga + vuoto / 2) }
                x += colonna.maxOf { it.width } + distanza
            }
        }
    }
}
