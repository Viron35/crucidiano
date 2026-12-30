package it.crucidiano.app.sudoku

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import it.crucidiano.app.aspetto.Colori
import it.crucidiano.app.aspetto.Stili
import it.crucidiano.app.aspetto.Testo
import it.crucidiano.app.aspetto.fissi
import it.crucidiano.motori.sudoku.PartitaSudoku

/** Due file da cinque: le cifre, ognuna con quante ne mancano, e "Canc". */
@Composable
fun Tastierino(partita: PartitaSudoku, onCifra: (Int) -> Unit, onCancella: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        for (fila in listOf(1..5, 6..10)) {
            Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), Arrangement.spacedBy(6.dp)) {
                for (n in fila) if (n < 10) Cifra(n, partita.mancanti(n)) { onCifra(n) } else {
                    Tasto("Cancella", onCancella) { Testo("Canc", Stili.Tasto) }
                }
            }
        }
    }
}

/** A zero si attenua ma resta usabile: una di quelle scritte potrebbe essere sbagliata. */
@Composable
private fun RowScope.Cifra(cifra: Int, mancanti: Int, onClick: () -> Unit) =
    Tasto("Cifra $cifra, ne mancano $mancanti", onClick, attenuato = mancanti == 0) {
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
    descrizione: String, onClick: () -> Unit, attenuato: Boolean = false, contenuto: @Composable () -> Unit,
) {
    val tocco = remember { MutableInteractionSource() }
    val premuto by tocco.collectIsPressedAsState()
    Column(
        Modifier
            .weight(1f)
            .fillMaxHeight()
            .heightIn(min = 54.dp)
            .background(if (premuto) Colori.Selezione else if (attenuato) Colori.Carta else Colori.Casella)
            .border(1.dp, Colori.FiloTenue)
            .clickable(tocco, indication = null, role = Role.Button, onClick = onClick)
            .semantics { contentDescription = descrizione }
            .padding(vertical = 3.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) { contenuto() }
}
