package it.crucidiano.app.partita

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import it.crucidiano.app.aspetto.Etichetta
import it.crucidiano.app.aspetto.Filetto
import it.crucidiano.app.aspetto.Pulsante
import it.crucidiano.app.aspetto.Stili
import it.crucidiano.app.aspetto.Testo
import it.crucidiano.app.impostazioni.Mano

/** Un aiuto spiegato, con il pulsante per andare avanti dal lato della [mano]. I pulsanti restano sempre visibili. */
@Composable
fun PannelloAiuto(
    occhiello: String, titolo: String, testo: String, avanti: String, mano: Mano,
    onAvanti: () -> Unit, onChiudi: () -> Unit, modifier: Modifier = Modifier, corpo: TextUnit = 16.sp,
) {
    Column(modifier.fillMaxWidth()) {
        Filetto()
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(vertical = 10.dp)) {
            Etichetta(occhiello)
            Testo(titolo, Stili.Titolo.copy(fontSize = 23.sp), Modifier.padding(top = 3.dp, bottom = 5.dp))
            Testo(testo, Stili.Corpo.copy(fontSize = corpo))
        }
        Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(10.dp)) {
            val chiudi = @Composable { Pulsante("Chiudi", onChiudi, Modifier.weight(1f)) }
            if (mano == Mano.DESTRA) chiudi()
            Pulsante(avanti, onAvanti, Modifier.weight(1f), principale = true)
            if (mano == Mano.SINISTRA) chiudi()
        }
    }
}
