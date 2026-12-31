package it.crucidiano.app.partita

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import it.crucidiano.app.aspetto.Colori
import it.crucidiano.app.aspetto.LocalPenna
import it.crucidiano.app.aspetto.Pulsante
import it.crucidiano.app.aspetto.Stili
import it.crucidiano.app.aspetto.Testo
import it.crucidiano.app.dati.Esito
import it.crucidiano.motori.durata

/** Com'è andata. [tempo] in millisecondi. */
data class Fine(val esito: Esito, val tempo: Long, val aiuti: Int)

/** Prende il posto della tastiera quando la partita è finita o chiusa. [fuori] sono le parole trovate fuori elenco. */
@Composable
fun FinePartita(
    fine: Fine, onNuova: () -> Unit, onPrima: () -> Unit, modifier: Modifier = Modifier, fuori: Int = 0,
) = Column(modifier, verticalArrangement = Arrangement.SpaceEvenly) {
    val risolto = fine.esito == Esito.FINITA
    Timbro(if (risolto) "Risolto" else "Soluzione", Modifier.align(Alignment.CenterHorizontally))
    Column(Modifier.fillMaxWidth(), Arrangement.spacedBy(3.dp), Alignment.CenterHorizontally) {
        val centrato = Stili.Corpo.copy(fontSize = 17.sp, textAlign = TextAlign.Center)
        if (risolto) {
            Testo("In ${durata(fine.tempo)}", centrato)
            Testo(if (fine.aiuti == 0) "Senza aiuti" else "Aiuti usati: ${fine.aiuti}", centrato, colore = Colori.Secondario)
            if (fuori > 0) Testo("Parole fuori elenco: $fuori", centrato, colore = Colori.Verde)
        } else {
            Testo("Partita chiusa. Non entra nelle statistiche.", centrato)
        }
    }
    Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(10.dp)) {
        Pulsante("Nuova", onNuova, Modifier.weight(1f), principale = true)
        Pulsante("Prima pagina", onPrima, Modifier.weight(1f))
    }
}

@Composable
private fun Timbro(testo: String, modifier: Modifier) {
    val penna = LocalPenna.current.colore
    // Il margine lascia posto agli angoli, che ruotando escono dal riquadro.
    Box(modifier.padding(vertical = 10.dp).rotate(-5f).border(3.dp, penna).padding(5.dp).border(1.dp, penna).padding(horizontal = 20.dp, vertical = 7.dp)) {
        Testo(testo.uppercase(), Stili.Titolo.copy(fontSize = 30.sp, letterSpacing = 0.12.em), colore = penna)
    }
}
