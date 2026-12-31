package it.crucidiano.app.crucipuzzle

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Spacer
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import it.crucidiano.app.aspetto.AMano
import it.crucidiano.app.aspetto.Colori
import it.crucidiano.app.aspetto.LocalPenna
import it.crucidiano.app.aspetto.scrittura
import it.crucidiano.app.aspetto.scrivi
import it.crucidiano.app.aspetto.svela
import it.crucidiano.motori.crucipuzzle.Mossa
import it.crucidiano.motori.crucipuzzle.PartitaCrucipuzzle

/**
 * Le caselle della chiave, divise in parole. Sono larghe quanto serve per stare in due righe senza spezzare parole,
 * al massimo [grandi]; alte almeno 30 dp anche quando sono strette.
 */
@Composable
fun CaselleChiave(partita: PartitaCrucipuzzle, grandi: Dp, onMossa: (Mossa) -> Unit, modifier: Modifier = Modifier) = Layout(
    { for (posto in partita.schema.rimaste.indices) Casella(posto, partita.scritta(posto), posto == partita.stato.cursore, onMossa) },
    modifier,
) { caselle, vincoli ->
    val gruppi = partita.schema.chiave.gruppi
    val filo = 1.dp.roundToPx() // le caselle vicine hanno il bordo in comune
    fun spazio(larga: Int) = larga * 2 / 5
    fun righe(larga: Int): List<List<Int>> {
        val righe = mutableListOf(mutableListOf<Int>())
        var x = 0
        for (gruppo in gruppi) {
            val lunga = gruppo * (larga - filo) + filo
            if (x > 0 && x + lunga > vincoli.maxWidth) { righe += mutableListOf<Int>(); x = 0 }
            righe.last() += gruppo
            x += lunga + spazio(larga)
        }
        return righe
    }
    val larga = (grandi.roundToPx() downTo 1).first { l ->
        gruppi.max() * (l - filo) + filo <= vincoli.maxWidth && righe(l).size <= 2
    }
    val alta = maxOf(larga, 30.dp.roundToPx())
    val interlinea = 5.dp.roundToPx()
    val misurate = caselle.map { it.measure(Constraints.fixed(larga, alta)) }
    val righe = righe(larga)
    layout(vincoli.maxWidth, righe.size * (alta + interlinea) - interlinea) {
        var posto = 0
        righe.forEachIndexed { r, gruppiInRiga ->
            var x = 0
            for (gruppo in gruppiInRiga) {
                repeat(gruppo) {
                    // Il bordo spesso di quella scelta sta sopra le vicine.
                    misurate[posto].place(x, r * (alta + interlinea), if (posto == partita.stato.cursore) 1f else 0f)
                    posto++
                    x += larga - filo
                }
                x += filo + spazio(larga)
            }
        }
    }
}

@Composable
private fun Casella(posto: Int, lettera: Char?, scelta: Boolean, onMossa: (Mossa) -> Unit) {
    val penna = LocalPenna.current.colore
    val misura = rememberTextMeasurer(cacheSize = 2)
    val scrittura = scrittura(listOf(lettera))
    Spacer(
        Modifier
            .clickable(null, indication = null) { onMossa(Mossa.ScegliChiave(posto)) }
            .semantics { contentDescription = "Chiave, casella ${posto + 1}: ${lettera ?: "vuota"}"; selected = scelta }
            .drawBehind {
                drawRect(Colori.Casella)
                val bordo = if (scelta) 2.5.dp.toPx() else 1.dp.toPx()
                drawRect(
                    if (scelta) penna else Colori.Inchiostro, Offset(bordo / 2, bordo / 2),
                    Size(size.width - bordo, size.height - bordo), style = Stroke(bordo),
                )
                if (lettera != null) svela(scrittura.quanto(0), Offset.Zero, size) { scrivi(misura, lettera, AMano, 0.68f, penna, Offset.Zero, size) }
            },
    )
}
