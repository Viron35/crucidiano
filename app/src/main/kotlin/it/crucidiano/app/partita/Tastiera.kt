package it.crucidiano.app.partita

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import it.crucidiano.app.aspetto.Colori
import it.crucidiano.app.aspetto.Stili
import it.crucidiano.app.aspetto.Testo
import it.crucidiano.app.aspetto.fissi
import it.crucidiano.app.impostazioni.Mano

/** Quanto è alta la tastiera con i tasti alti [tasto]. */
fun altezzaTastiera(tasto: Dp) = tasto * 3 + 12.dp

/**
 * La tastiera dei giochi di parole. In basso "Canc" sta dal lato della [mano] e [altro], un tasto del gioco, dall'altro;
 * se è [altroAttivo] ha il bordo spesso.
 */
@Composable
fun Tastiera(
    mano: Mano, altezza: Dp, altro: String, onAltro: () -> Unit, onLettera: (Char) -> Unit, onCancella: () -> Unit,
    modifier: Modifier = Modifier, altroAttivo: Boolean = false,
) = Column(modifier, Arrangement.spacedBy(6.dp)) {
    val largo = 1.75f
    val comando = Stili.Tasto.copy(fontSize = 14.dp.fissi())
    for (fila in listOf("QWERTYUIOP", "ASDFGHJKL", "ZXCVBNM")) Row(Modifier.fillMaxWidth().height(altezza), Arrangement.spacedBy(4.dp)) {
        val canc = @Composable { Tasto("Cancella", onCancella, peso = largo) { Testo("Canc", comando) } }
        val gioco = @Composable { Tasto(if (altroAttivo) "$altro, attiva" else altro, onAltro, attivo = altroAttivo, peso = largo) { Testo(altro, comando) } }
        val ultima = fila.length == 7
        if (ultima) if (mano == Mano.DESTRA) gioco() else canc()
        for (lettera in fila) Tasto("Lettera $lettera", { onLettera(lettera) }) {
            Testo("$lettera", Stili.Tasto.copy(fontSize = 21.dp.fissi(), lineHeight = 1.05.em))
        }
        if (ultima) if (mano == Mano.DESTRA) canc() else gioco()
    }
}

/** Un tasto di una fila: la larghezza si divide secondo il [peso]. */
@Composable
fun RowScope.Tasto(
    descrizione: String, onClick: () -> Unit, onTieni: (() -> Unit)? = null, attenuato: Boolean = false,
    attivo: Boolean = false, vibrazione: Boolean = false, peso: Float = 1f, contenuto: @Composable () -> Unit,
) {
    val tocco = remember { MutableInteractionSource() }
    val premuto by tocco.collectIsPressedAsState()
    Column(
        Modifier
            .weight(peso)
            .fillMaxHeight()
            .background(if (premuto) Colori.Selezione else if (attenuato && !attivo) Colori.Carta else Colori.Casella)
            .border(if (attivo) 3.dp else 1.dp, if (attivo) Colori.Inchiostro else Colori.FiloTenue)
            .combinedClickable(
                tocco, indication = null, role = Role.Button, onLongClickLabel = onTieni?.let { "Tieni attiva" },
                onLongClick = onTieni, hapticFeedbackEnabled = vibrazione, onClick = onClick,
            )
            .semantics { contentDescription = descrizione }
            .padding(vertical = 3.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) { contenuto() }
}
