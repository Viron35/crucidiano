package it.crucidiano.app.partita

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import it.crucidiano.app.aspetto.AMano
import it.crucidiano.app.aspetto.Colori
import it.crucidiano.app.aspetto.Filetto
import it.crucidiano.app.aspetto.LocalPenna
import it.crucidiano.app.aspetto.Scelte
import it.crucidiano.app.aspetto.Stili
import it.crucidiano.app.aspetto.Testo

class Comando(val testo: String, val disponibile: Boolean, val onClick: () -> Unit)

/** La fila di comandi tra la griglia e la tastiera, uguale nei tre giochi. */
@Composable
fun Comandi(comandi: List<Comando>, modifier: Modifier = Modifier) {
    Column(modifier) {
        Filetto()
        Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
            comandi.forEachIndexed { i, comando ->
                if (i > 0) Spacer(Modifier.fillMaxHeight().width(1.dp).background(Colori.FiloTenue))
                val tocco = remember { MutableInteractionSource() }
                val premuto by tocco.collectIsPressedAsState()
                Box(
                    Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .background(if (premuto) Colori.Selezione else Color.Transparent)
                        .clickable(
                            tocco, indication = null, enabled = comando.disponibile, role = Role.Button,
                            onClick = comando.onClick,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    if (comando.disponibile) Testo(comando.testo, Stili.Tasto)
                    else Testo(comando.testo, Stili.Tasto.copy(fontWeight = FontWeight.Normal), colore = Colori.Secondario)
                }
            }
        }
        Filetto()
    }
}

/** Con cosa si scrive. Ogni voce è scritta con lo strumento che indica. */
@Composable
fun PennaOMatita(matita: Boolean, onCambia: () -> Unit) {
    val penna = LocalPenna.current.colore
    Scelte(listOf(false, true), matita, { if (it != matita) onCambia() }) { aMatita ->
        Testo(
            if (aMatita) "Matita" else "Penna", Stili.Tasto.copy(fontFamily = AMano, fontSize = 18.sp),
            colore = if (aMatita) Colori.Matita else penna,
        )
    }
}

/** Una riga sempre presente, vuota quando non c'è niente da dire: così la pagina non si sposta. */
@Composable
fun Avviso(testo: String?, modifier: Modifier = Modifier) {
    Testo(testo.orEmpty(), Stili.Corsivo.copy(fontSize = 16.sp, textAlign = TextAlign.Center), modifier.fillMaxWidth())
}

/** Intestazione e griglia stanno in alto e non si spostano mai; il vuoto si divide tra ciò che segue. */
object PaginaDiGioco : Arrangement.Vertical {
    override fun Density.arrange(totalSize: Int, sizes: IntArray, outPositions: IntArray) {
        val vuoti = (sizes.size - 2).coerceAtLeast(1)
        val libero = (totalSize - sizes.sum()).coerceAtLeast(0)
        var y = 0
        sizes.forEachIndexed { i, altezza ->
            outPositions[i] = y + if (i < 2) 0 else libero * (i - 1) / vuoti
            y += altezza
        }
    }
}
