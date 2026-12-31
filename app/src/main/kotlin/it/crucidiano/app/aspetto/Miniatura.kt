package it.crucidiano.app.aspetto

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Piccola griglia illustrativa. `#` casella nera, `.` vuota, maiuscole a penna, minuscole e cifre stampate,
 * `!` davanti a una lettera: scritta a penna e segnata come errore; `*` davanti a una cifra: scritta a penna;
 * `?` davanti a una lettera: scritta a matita.
 */
@Composable
fun Miniatura(righe: List<String>, casella: Dp, modifier: Modifier = Modifier) {
    val penna = LocalPenna.current
    val misura = rememberTextMeasurer()
    val caselle = righe.map { riga -> Regex("[!*?]?.").findAll(riga).map { it.value }.toList() }
    Canvas(modifier.size(casella * caselle[0].size + 1.dp, casella * caselle.size + 1.dp)) {
        val lato = casella.toPx()
        val filo = 1.dp.toPx()
        drawRect(Colori.Inchiostro)
        caselle.forEachIndexed { r, riga ->
            riga.forEachIndexed { c, contenuto ->
                val origine = Offset(c * lato + filo, r * lato + filo)
                val interno = Size(lato - filo, lato - filo)
                val segno = contenuto.last()
                if (segno != '#') drawRect(Colori.Casella, origine, interno)
                if (segno.isUpperCase() || contenuto.startsWith('*')) {
                    scrivi(misura, segno, AMano, 0.74f, if (contenuto.startsWith('?')) Colori.Matita else penna.colore, origine, interno)
                } else if (segno.isLowerCase() || segno.isDigit()) {
                    scrivi(misura, segno.uppercaseChar(), Lettura, 0.56f, Colori.Inchiostro, origine, interno)
                }
                if (contenuto.startsWith('!')) trattoErrore(penna.errore, origine, interno)
            }
        }
    }
}

/** Un segno centrato in [interno], alto [scala] volte il suo lato. [risalta] ingrossa quelli scritti a mano. */
fun DrawScope.scrivi(
    misura: TextMeasurer, segno: Char, famiglia: FontFamily, scala: Float,
    colore: Color, origine: Offset, interno: Size, peso: FontWeight = FontWeight.SemiBold,
    risalta: Boolean = false,
) {
    val stile = TextStyle(
        fontFamily = famiglia, color = colore, fontSize = (interno.height * scala).toSp(),
        // Kalam ha un peso solo: il grassetto lo ricava il sistema.
        fontWeight = if (famiglia == Lettura) peso else if (risalta) FontWeight.Bold else null,
    )
    val testo = misura.measure(segno.toString(), stile)
    // Centra le maiuscole tra la linea di base e la loro altezza, non sull'interlinea del carattere.
    val altezza = interno.height * scala * 0.68f
    val y = origine.y + (interno.height + altezza) / 2 - testo.firstBaseline
    drawText(testo, topLeft = Offset(origine.x + (interno.width - testo.size.width) / 2, y))
}

/** Il segno di uno sbaglio: riconoscibile dalla forma, oltre che dal colore. */
fun DrawScope.trattoErrore(colore: Color, origine: Offset, interno: Size) {
    drawLine(
        colore,
        origine + Offset(interno.width * 0.12f, interno.height * 0.88f),
        origine + Offset(interno.width * 0.88f, interno.height * 0.12f),
        strokeWidth = interno.width * 0.085f,
        cap = StrokeCap.Round,
    )
}
