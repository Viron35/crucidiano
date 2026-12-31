package it.crucidiano.app.partita

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import it.crucidiano.app.aspetto.Colori
import it.crucidiano.app.aspetto.LocalPenna
import it.crucidiano.app.aspetto.Pulsante
import it.crucidiano.app.aspetto.Stili
import it.crucidiano.app.aspetto.Testo
import it.crucidiano.app.aspetto.durata
import it.crucidiano.app.dati.Esito
import it.crucidiano.motori.durata
import it.crucidiano.motori.inLettere

private const val TIMBRO = 300

/** Com'è andata. [tempo] in millisecondi. */
data class Fine(val esito: Esito, val tempo: Long, val aiuti: Int)

/** Com'è andata al livello Estremo: quante parole trovate, e quali no. Si può finire anche senza averle [tutte]. */
class Consegna(val tutte: Boolean, val risultato: String, val mancavano: String)

/**
 * Prende il posto della tastiera quando la partita è finita o chiusa. [fuori] sono le parole trovate fuori elenco.
 * [consegna] c'è solo al livello Estremo del crucipuzzle.
 */
@Composable
fun FinePartita(
    fine: Fine, onNuova: () -> Unit, onPrima: () -> Unit, modifier: Modifier = Modifier, fuori: Int = 0, consegna: Consegna? = null,
) = Column(modifier, verticalArrangement = Arrangement.SpaceEvenly) {
    val risolto = fine.esito == Esito.FINITA
    Timbro(
        if (consegna?.tutte == false) "Consegnato" else if (risolto) "Risolto" else "Soluzione", Modifier.align(Alignment.CenterHorizontally),
    )
    Column(Modifier.fillMaxWidth(), Arrangement.spacedBy(3.dp), Alignment.CenterHorizontally) {
        val centrato = Stili.Corpo.copy(fontSize = 17.sp, textAlign = TextAlign.Center)
        if (consegna != null) {
            val aiuti = when (fine.aiuti) { 0 -> "senza aiuti"; 1 -> "con un aiuto"; else -> "con ${inLettere(fine.aiuti)} aiuti" }
            Testo(consegna.risultato, centrato.copy(fontSize = 19.sp, fontWeight = FontWeight.SemiBold))
            Testo("In ${durata(fine.tempo)}, $aiuti", centrato, colore = Colori.Secondario)
            if (fuori > 0) Testo("Parole in più: $fuori", centrato, colore = Colori.Verde)
        } else if (risolto) {
            Testo("In ${durata(fine.tempo)}", centrato)
            Testo(if (fine.aiuti == 0) "Senza aiuti" else "Aiuti usati: ${fine.aiuti}", centrato, colore = Colori.Secondario)
            if (fuori > 0) Testo("Parole fuori elenco: $fuori", centrato, colore = Colori.Verde)
        } else {
            Testo("Partita chiusa. Non entra nelle statistiche.", centrato)
        }
    }
    // Possono essere tante: scorrono, e non tolgono spazio alla griglia.
    if (!consegna?.mancavano.isNullOrEmpty()) Testo(
        consegna.mancavano, Stili.Corpo.copy(textAlign = TextAlign.Center),
        Modifier.fillMaxWidth().weight(1f, fill = false).then(Riserva(44.dp)).verticalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 6.dp),
        Colori.Secondario,
    )
    Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(10.dp)) {
        Pulsante("Nuova", onNuova, Modifier.weight(1f), principale = true)
        Pulsante("Prima pagina", onPrima, Modifier.weight(1f))
    }
}

@Composable
private fun Timbro(testo: String, modifier: Modifier) {
    val penna = LocalPenna.current.colore
    // Scende sulla carta una volta sola: ruotando il tablet è già lì.
    var battuto by rememberSaveable { mutableStateOf(false) }
    val durata = durata(TIMBRO)
    val discesa = remember { Animatable(if (battuto || durata == 0) 1f else 0f) }
    LaunchedEffect(Unit) {
        discesa.animateTo(1f, tween(durata, easing = FastOutLinearInEasing))
        battuto = true
    }
    // Il margine lascia posto agli angoli, che ruotando escono dal riquadro.
    Box(
        modifier
            .padding(vertical = 10.dp)
            .graphicsLayer {
                rotationZ = -5f
                scaleX = 1.5f - discesa.value / 2
                scaleY = scaleX
                alpha = discesa.value
            }
            .border(3.dp, penna).padding(5.dp).border(1.dp, penna).padding(horizontal = 20.dp, vertical = 7.dp),
    ) {
        Testo(testo.uppercase(), Stili.Titolo.copy(fontSize = 30.sp, letterSpacing = 0.12.em), colore = penna)
    }
}
