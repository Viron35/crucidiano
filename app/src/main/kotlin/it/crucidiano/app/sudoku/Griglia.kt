package it.crucidiano.app.sudoku

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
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
import it.crucidiano.app.aspetto.scrittura
import it.crucidiano.app.aspetto.scrivi
import it.crucidiano.app.aspetto.svela
import it.crucidiano.app.aspetto.trattoErrore
import it.crucidiano.app.impostazioni.Impostazioni
import it.crucidiano.motori.sudoku.PartitaSudoku
import it.crucidiano.motori.sudoku.Passo

/**
 * La griglia 9×9 in un solo disegno. Senza [selezione] il bordo della casella scelta non si vede. Le cifre date e i filetti, che non cambiano, si preparano una volta.
 * Con [soluzione] le caselle vuote o sbagliate mostrano la cifra giusta, stampata.
 */
@Composable
fun GrigliaSudoku(
    partita: PartitaSudoku, impostazioni: Impostazioni, modifier: Modifier = Modifier, soluzione: Boolean = false,
    selezione: Boolean = true, onCasella: (Int) -> Unit,
) {
    val tocca by rememberUpdatedState(onCasella)
    Disegno(
        partita, soluzione, if (soluzione) Risalto() else risalto(partita, impostazioni),
        sbagliate = if (impostazioni.erroriSubito) partita.errori else partita.stato.sbagliate.orEmpty(),
        scelta = partita.stato.selezione.takeIf { selezione }, piccola = false,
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

/** La stessa griglia, piccola: senza note, selezione, segni e tocchi. */
@Composable
fun MiniaturaSudoku(partita: PartitaSudoku, modifier: Modifier = Modifier) =
    Disegno(partita, soluzione = false, Risalto(), emptySet(), scelta = null, piccola = true, modifier)

private fun descrizione(partita: PartitaSudoku): String {
    val c = partita.stato.selezione ?: return "Griglia"
    val contenuto = when {
        partita.cifra(c) != 0 -> partita.cifra(c).toString()
        partita.note(c).isNotEmpty() -> "note ${partita.note(c).joinToString(" ")}"
        else -> "vuota"
    }
    val segno = if (c in partita.stato.sbagliate.orEmpty()) ", sbagliata" else ""
    return "Griglia, riga ${c / 9 + 1}, colonna ${c % 9 + 1}: $contenuto$segno"
}

@Composable
private fun Disegno(
    partita: PartitaSudoku, soluzione: Boolean, risalto: Risalto, sbagliate: Set<Int>, scelta: Int?, piccola: Boolean,
    modifier: Modifier,
) {
    val penna = LocalPenna.current
    val misura = rememberTextMeasurer(cacheSize = 128)
    val schema = partita.schema
    // Letti solo mentre si disegna: una mossa ridisegna, ma non rifà la parte fissa.
    val corrente by rememberUpdatedState(partita)
    val mostra by rememberUpdatedState(soluzione)
    val evidenza by rememberUpdatedState(risalto)
    val segnate by rememberUpdatedState(sbagliate)
    val bordata by rememberUpdatedState(scelta)
    val scrittura by rememberUpdatedState(
        scrittura(remember(partita) { List(81) { c -> partita.cifra(c).takeIf { it != 0 && !partita.data(c) && !partita.fissa(c) } } }),
    )
    Spacer(
        modifier.aspectRatio(1f).drawWithCache {
            val spesso = if (piccola) 1.5.dp.toPx() else 2.5.dp.toPx()
            val passo = (size.width - spesso) / 9
            val interno = Size(passo, passo)
            fun origine(casella: Int) = Offset(spesso / 2 + casella % 9 * passo, spesso / 2 + casella / 9 * passo)
            fun DrawScope.stampa(c: Int, cifra: Int, peso: FontWeight, colore: Color = Colori.Inchiostro) =
                scrivi(misura, cifra.digitToChar(), Lettura, 0.62f, colore, origine(c), interno, peso)

            /** Una cifra piccola al suo posto fisso, tre per tre. */
            fun DrawScope.nota(c: Int, n: Int, scrivi: DrawScope.(Offset, Size) -> Unit) {
                val terzo = passo * 0.3f
                val angolo = origine(c) + Offset(passo * 0.05f, passo * 0.06f)
                scrivi(angolo + Offset((n - 1) % 3 * terzo, (n - 1) / 3 * terzo), Size(terzo, terzo))
            }

            /** I candidati calcolati dall'app, con quelli del ragionamento in nero e quelli da escludere barrati. */
            fun DrawScope.candidati(c: Int, spiegato: Passo) {
                for (n in corrente.candidati(c)) nota(c, n) { dove, spazio ->
                    val conta = c in spiegato.caselle && n in spiegato.cifre
                    val via = spiegato.togli.any { it.casella == c && it.cifra == n }
                    scrivi(
                        misura, n.digitToChar(), Lettura, 1.05f, if (conta || via) Colori.Inchiostro else Colori.Secondario,
                        dove, spazio, if (conta) FontWeight.Bold else FontWeight.Normal,
                    )
                    if (via) trattoErrore(penna.errore, dove, spazio)
                }
            }

            val fissa = obtainGraphicsLayer().apply {
                record {
                    for (c in 0..80) if (schema.data(c) != 0) stampa(c, schema.data(c), FontWeight.SemiBold)
                    filetti(passo, spesso, if (piccola) 0.5.dp.toPx() else 1.dp.toPx())
                }
            }
            onDrawBehind {
                drawRect(Colori.Casella)
                for (c in evidenza.ombra) drawRect(Colori.Zona, origine(c), interno)
                for (c in evidenza.forte) drawRect(Colori.Selezione, origine(c), interno)
                drawLayer(fissa)
                val spiegato = evidenza.ragionamento
                for (c in 0..80) {
                    val cifra = corrente.cifra(c)
                    val risalta = cifra != 0 && cifra == evidenza.cifra
                    when {
                        corrente.data(c) -> if (risalta) stampa(c, cifra, FontWeight.Black)
                        mostra && cifra != schema.giusta(c) -> stampa(c, schema.giusta(c), FontWeight.Normal, Colori.Secondario)
                        corrente.fissa(c) -> stampa(c, cifra, if (risalta) FontWeight.Black else FontWeight.Normal, Colori.Secondario)
                        cifra != 0 -> {
                            svela(scrittura.quanto(c), origine(c), interno) {
                                scrivi(misura, cifra.digitToChar(), AMano, 0.78f, penna.colore, origine(c), interno, risalta = risalta)
                            }
                            if (c in segnate) trattoErrore(penna.errore, origine(c), interno)
                        }
                        piccola || mostra -> Unit
                        spiegato != null && (c in spiegato.caselle || spiegato.togli.any { it.casella == c }) -> candidati(c, spiegato)
                        else -> for (n in corrente.note(c)) nota(c, n) { dove, spazio ->
                            scrivi(misura, n.digitToChar(), AMano, 1.15f, Colori.Matita, dove, spazio)
                        }
                    }
                }
                if (piccola || mostra) return@onDrawBehind
                for (c in corrente.conflitti) onda(origine(c), passo, penna.errore)
                bordata?.let { c ->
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
