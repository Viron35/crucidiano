package it.crucidiano.app.sudoku

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import it.crucidiano.app.aspetto.Colori
import it.crucidiano.app.aspetto.Stili
import it.crucidiano.app.aspetto.Testo
import it.crucidiano.app.aspetto.fissi
import it.crucidiano.app.impostazioni.Mano
import it.crucidiano.motori.sudoku.Mossa
import it.crucidiano.motori.sudoku.PartitaSudoku

/**
 * Le cifre, ognuna con quante ne mancano, e "Canc". Sul telefono due file da cinque, con "Canc" dal lato della [mano];
 * se [quadrato], tre per tre. I tasti sono alti almeno [altezza]. Una pressione lunga tiene attiva la cifra.
 */
@Composable
fun Tastierino(
    partita: PartitaSudoku, mano: Mano, quadrato: Boolean, altezza: Dp, vibrazione: Boolean, onMossa: (Mossa) -> Unit,
) {
    val canc = 0
    val file = when {
        quadrato -> listOf(listOf(1, 2, 3), listOf(4, 5, 6), listOf(7, 8, 9), listOf(canc))
        mano == Mano.DESTRA -> listOf((1..5).toList(), (6..9) + canc)
        else -> listOf((1..5).toList(), listOf(canc) + (6..9))
    }
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        for (fila in file) Row(
            Modifier.fillMaxWidth().height(IntrinsicSize.Min).heightIn(min = altezza), Arrangement.spacedBy(6.dp),
        ) {
            for (n in fila) if (n == canc) {
                Tasto("Cancella", { onMossa(Mossa.Cancella) }) { Testo("Canc", Stili.Tasto) }
            } else {
                Cifra(n, partita.mancanti(n), n == partita.stato.attiva, vibrazione, onMossa)
            }
        }
    }
}

/** A zero si attenua ma resta usabile: una di quelle scritte potrebbe essere sbagliata. */
@Composable
private fun RowScope.Cifra(cifra: Int, mancanti: Int, attiva: Boolean, vibrazione: Boolean, onMossa: (Mossa) -> Unit) = Tasto(
    "Cifra $cifra, ne mancano $mancanti" + if (attiva) ", tenuta attiva" else "", { onMossa(Mossa.Cifra(cifra)) },
    onTieni = { onMossa(Mossa.Tieni(cifra)) }, attenuato = mancanti == 0, attivo = attiva, vibrazione = vibrazione,
) {
    Testo(
        "$cifra",
        Stili.Tasto.copy(
            fontSize = 25.dp.fissi(), lineHeight = 1.05.em,
            fontWeight = if (mancanti == 0) FontWeight.Normal else FontWeight.SemiBold,
        ),
        colore = if (mancanti == 0) Colori.Secondario else Colori.Inchiostro,
    )
    Testo("$mancanti", Stili.Tasto.copy(fontSize = 12.sp, fontWeight = FontWeight.Normal), colore = Colori.Secondario)
}

@Composable
private fun RowScope.Tasto(
    descrizione: String, onClick: () -> Unit, onTieni: (() -> Unit)? = null, attenuato: Boolean = false,
    attivo: Boolean = false, vibrazione: Boolean = false, contenuto: @Composable () -> Unit,
) {
    val tocco = remember { MutableInteractionSource() }
    val premuto by tocco.collectIsPressedAsState()
    Column(
        Modifier
            .weight(1f)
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
