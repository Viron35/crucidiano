package it.crucidiano.app.partita

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import it.crucidiano.app.aspetto.AMano
import it.crucidiano.app.aspetto.Colori
import it.crucidiano.app.aspetto.Filetto
import it.crucidiano.app.aspetto.LocalPenna
import it.crucidiano.app.aspetto.Scelte
import it.crucidiano.app.aspetto.Stili
import it.crucidiano.app.aspetto.Testo
import it.crucidiano.app.aspetto.fissi
import it.crucidiano.app.impostazioni.Mano

class Comando(val testo: String, val disponibile: Boolean, val descrizione: String? = null, val onClick: () -> Unit)

/**
 * La fila di comandi, uguale nei tre giochi. Con la mano sinistra l'ordine si specchia. Quando sono tanti, o con una
 * parola lunga, lo spazio si divide [aMisura]: di più a chi ha più lettere.
 */
@Composable
fun Comandi(comandi: List<Comando>, mano: Mano, modifier: Modifier = Modifier, aMisura: Boolean = false) {
    // In cinque, con il carattere grande di Android, sul telefono non starebbero.
    val massimo = 17.5.dp.fissi()
    val stile = if (comandi.size > 4 && Stili.Tasto.fontSize > massimo) Stili.Tasto.copy(fontSize = massimo) else Stili.Tasto
    Column(modifier) {
        Filetto()
        Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
            val inOrdine = if (mano == Mano.DESTRA) comandi else comandi.reversed()
            inOrdine.forEachIndexed { i, comando ->
                if (i > 0) Spacer(Modifier.fillMaxHeight().width(1.dp).background(Colori.FiloTenue))
                val tocco = remember { MutableInteractionSource() }
                val premuto by tocco.collectIsPressedAsState()
                Box(
                    Modifier
                        .weight(if (aMisura) comando.testo.length + 4f else 1f)
                        .heightIn(min = 48.dp)
                        .background(if (premuto) Colori.Selezione else Color.Transparent)
                        .clickable(
                            tocco, indication = null, enabled = comando.disponibile, role = Role.Button,
                            onClick = comando.onClick,
                        )
                        .then(comando.descrizione?.let { Modifier.semantics { contentDescription = it } } ?: Modifier),
                    contentAlignment = Alignment.Center,
                ) {
                    if (comando.disponibile) Testo(comando.testo, stile)
                    else Testo(comando.testo, stile.copy(fontWeight = FontWeight.Normal), colore = Colori.Secondario)
                }
            }
        }
        Filetto()
    }
}

/** Con cosa si scrive. Ogni voce è scritta con lo strumento che indica. */
@Composable
fun PennaOMatita(matita: Boolean, mano: Mano, onCambia: () -> Unit) {
    val penna = LocalPenna.current.colore
    val voci = listOf(false, true).let { if (mano == Mano.DESTRA) it else it.reversed() }
    Scelte(voci, matita, { if (it != matita) onCambia() }) { aMatita ->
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
