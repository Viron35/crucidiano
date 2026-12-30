package it.crucidiano.app.partita

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import it.crucidiano.app.aspetto.Colori
import it.crucidiano.app.aspetto.Filetto
import it.crucidiano.app.aspetto.Pulsante
import it.crucidiano.app.aspetto.Stili
import it.crucidiano.app.aspetto.Testo
import it.crucidiano.app.aspetto.Voce

/** Attenua la pagina e tiene un foglio davanti. Toccare fuori o tornare indietro lo toglie. */
@Composable
private fun Velo(onChiudi: () -> Unit, contenuto: @Composable BoxScope.() -> Unit) {
    BackHandler(onBack = onChiudi)
    Box(Modifier.fillMaxSize().background(Color(0x801A1A19)).clickable(null, null, onClick = onChiudi)) {
        Box(Modifier.fillMaxSize().safeDrawingPadding().padding(horizontal = 8.dp), content = contenuto)
    }
}

private val foglio = Modifier.background(Colori.Carta).border(1.dp, Colori.Inchiostro).pointerInput(Unit) {}

/** Un menu che scende sotto il pulsante "•••". */
@Composable
fun Menu(voci: List<Pair<String, () -> Unit>>, onChiudi: () -> Unit) = Velo(onChiudi) {
    Column(Modifier.align(Alignment.TopEnd).padding(top = 48.dp).then(foglio).width(230.dp)) {
        voci.forEachIndexed { i, (testo, azione) ->
            if (i > 0) Filetto()
            Voce(testo, { onChiudi(); azione() }, Modifier.fillMaxWidth().padding(horizontal = 16.dp))
        }
    }
}

/** Chiede conferma prima di qualcosa che non si può annullare. */
@Composable
fun Domanda(titolo: String, testo: String, conferma: String, onConferma: () -> Unit, onChiudi: () -> Unit) = Velo(onChiudi) {
    Column(
        Modifier.align(Alignment.Center).then(foglio).widthIn(max = 420.dp).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Testo(titolo, Stili.Titolo.copy(fontSize = 25.sp))
        Testo(testo, Stili.Corpo, Modifier.padding(bottom = 8.dp))
        Pulsante(conferma, { onChiudi(); onConferma() }, Modifier.fillMaxWidth(), principale = true)
        Pulsante("Annulla", onChiudi, Modifier.fillMaxWidth())
    }
}
