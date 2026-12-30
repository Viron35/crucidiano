package it.crucidiano.app.sudoku

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import it.crucidiano.app.aspetto.AMano
import it.crucidiano.app.aspetto.Colori
import it.crucidiano.app.aspetto.Lettura
import it.crucidiano.app.aspetto.LocalPenna
import it.crucidiano.app.aspetto.scrivi
import it.crucidiano.motori.sudoku.PartitaSudoku

/**
 * La griglia 9×9 in un solo disegno. Le cifre date e i filetti, che non cambiano, si preparano una volta.
 * Con [soluzione] le caselle vuote o sbagliate mostrano la cifra giusta, stampata.
 */
@Composable
fun GrigliaSudoku(
    partita: PartitaSudoku, modifier: Modifier = Modifier, soluzione: Boolean = false, onCasella: (Int) -> Unit,
) {
    val tocca by rememberUpdatedState(onCasella)
    Disegno(
        partita, soluzione, piccola = false,
        modifier
            .semantics { contentDescription = descrizione(partita) }
            .pointerInput(Unit) {
                detectTapGestures { punto ->
                    fun indice(v: Float, lato: Int) = (v * 9 / lato).toInt().coerceIn(0, 8)
                    tocca(indice(punto.y, size.height) * 9 + indice(punto.x, size.width))
                }
            },
    )
}

/** La stessa griglia, piccola: senza note, selezione e tocchi. */
@Composable
fun MiniaturaSudoku(partita: PartitaSudoku, modifier: Modifier = Modifier) =
    Disegno(partita, soluzione = false, piccola = true, modifier)

private fun descrizione(partita: PartitaSudoku): String {
    val c = partita.stato.selezione ?: return "Griglia"
    val contenuto = when {
        partita.cifra(c) != 0 -> partita.cifra(c).toString()
        partita.note(c).isNotEmpty() -> "note ${partita.note(c).joinToString(" ")}"
        else -> "vuota"
    }
    return "Griglia, riga ${c / 9 + 1}, colonna ${c % 9 + 1}: $contenuto"
}

@Composable
private fun Disegno(partita: PartitaSudoku, soluzione: Boolean, piccola: Boolean, modifier: Modifier) {
    val penna = LocalPenna.current
    val misura = rememberTextMeasurer(cacheSize = 64)
    val schema = partita.schema
    // Letta solo mentre si disegna: una mossa ridisegna, ma non rifà la parte fissa.
    val corrente by rememberUpdatedState(partita)
    val mostra by rememberUpdatedState(soluzione)
    Spacer(
        modifier.aspectRatio(1f).drawWithCache {
            val spesso = if (piccola) 1.5.dp.toPx() else 2.5.dp.toPx()
            val passo = (size.width - spesso) / 9
            val interno = Size(passo, passo)
            fun origine(casella: Int) = Offset(spesso / 2 + casella % 9 * passo, spesso / 2 + casella / 9 * passo)

            val fissa = obtainGraphicsLayer().apply {
                record {
                    for (c in 0..80) if (schema.data(c) != 0) {
                        scrivi(misura, schema.date[c], Lettura, 0.62f, Colori.Inchiostro, origine(c), interno)
                    }
                    filetti(passo, spesso, if (piccola) 0.5.dp.toPx() else 1.dp.toPx())
                }
            }
            onDrawBehind {
                drawRect(Colori.Casella)
                drawLayer(fissa)
                for (c in 0..80) if (!corrente.data(c)) {
                    val cifra = corrente.cifra(c)
                    val giusta = schema.giusta(c)
                    when {
                        mostra && cifra != giusta -> scrivi(
                            misura, giusta.digitToChar(), Lettura, 0.62f, Colori.Secondario, origine(c), interno, FontWeight.Normal,
                        )
                        cifra != 0 -> scrivi(misura, cifra.digitToChar(), AMano, 0.78f, penna.colore, origine(c), interno)
                        !piccola && !mostra -> for (n in corrente.note(c)) {
                            val terzo = passo * 0.3f
                            val angolo = origine(c) + Offset(passo * 0.05f, passo * 0.06f)
                            scrivi(
                                misura, n.digitToChar(), AMano, 1.15f, Colori.Matita,
                                angolo + Offset((n - 1) % 3 * terzo, (n - 1) / 3 * terzo), Size(terzo, terzo),
                            )
                        }
                    }
                }
                if (piccola || mostra) return@onDrawBehind
                for (c in corrente.conflitti) onda(origine(c), passo, penna.errore)
                corrente.stato.selezione?.let { c ->
                    val bordo = 3.dp.toPx()
                    drawRect(
                        penna.colore, origine(c) + Offset(bordo / 2, bordo / 2), Size(passo - bordo, passo - bordo),
                        style = Stroke(bordo),
                    )
                }
            }
        },
    )
}

private fun DrawScope.filetti(passo: Float, spesso: Float, sottile: Float) {
    for (i in (0..9).sortedBy { it % 3 == 0 }) { // prima i sottili: gli incroci restano puliti
        val p = spesso / 2 + i * passo
        val filo = if (i % 3 == 0) spesso else sottile
        val colore = if (i % 3 == 0) Colori.Inchiostro else Colori.Secondario
        drawLine(colore, Offset(p, 0f), Offset(p, size.height), filo)
        drawLine(colore, Offset(0f, p), Offset(size.width, p), filo)
    }
}

/** La sottolineatura delle cifre in conflitto. */
private fun DrawScope.onda(origine: Offset, passo: Float, colore: Color) {
    val y = origine.y + passo * 0.86f
    val tratto = passo * 0.6f / 8
    val onda = Path().apply {
        moveTo(origine.x + passo * 0.2f, y)
        repeat(8) { i -> relativeQuadraticTo(tratto / 2, if (i % 2 == 0) -passo * 0.09f else passo * 0.09f, tratto, 0f) }
    }
    drawPath(onda, colore, style = Stroke(passo * 0.045f, cap = StrokeCap.Round))
}
