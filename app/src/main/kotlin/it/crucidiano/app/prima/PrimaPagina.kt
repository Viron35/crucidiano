package it.crucidiano.app.prima

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import it.crucidiano.app.aspetto.Colori
import it.crucidiano.app.aspetto.Disposizione
import it.crucidiano.app.aspetto.Etichetta
import it.crucidiano.app.aspetto.Filetto
import it.crucidiano.app.aspetto.FilettoDoppio
import it.crucidiano.app.aspetto.FilettoVerticale
import it.crucidiano.app.aspetto.Miniatura
import it.crucidiano.app.aspetto.Stili
import it.crucidiano.app.aspetto.Testo
import it.crucidiano.app.aspetto.Voce
import it.crucidiano.app.aspetto.fissi
import it.crucidiano.motori.Gioco

/** Un gioco raccontato come un articolo. Finché non è pronto, l'occhiello dice "In preparazione". */
private data class Articolo(val titolo: String, val testo: String, val figura: List<String>)

private val articoli = mapOf(
    Gioco.CROCIATE to Articolo(
        "Parole crociate",
        "Schemi sempre nuovi in tre formati e tre gradi di difficoltà. Si scrive a penna, o a matita quando non si è sicuri.",
        listOf("ARTE#", "L#.R.", "B.NO#", "A#.S.", "#.IO."),
    ),
    Gioco.CRUCIPUZZLE to Articolo(
        "Crucipuzzle",
        "Parole nascoste in ogni direzione. Le lettere che restano formano una frase.",
        listOf("qzare", "lunat", "osrio", "tcive", "raman"),
    ),
    Gioco.SUDOKU to Articolo(
        "Sudoku",
        "Quattro livelli, tutti risolvibili con la sola logica.",
        listOf("5.3", ".7.", "6.1"),
    ),
)

@Composable
fun PrimaPagina(onImpostazioni: () -> Unit) {
    BoxWithConstraints(Modifier.fillMaxSize().safeDrawingPadding()) {
        val disposizione = Disposizione.per(maxWidth, maxHeight)
        val margine = if (disposizione == Disposizione.TELEFONO) 16.dp else 34.dp
        Column(
            Modifier
                .verticalScroll(rememberScrollState())
                .heightIn(min = maxHeight)
                .height(IntrinsicSize.Min) // riempie lo schermo, ma cresce e scorre se il carattere è grande
                .padding(start = margine, end = margine, top = 8.dp),
        ) {
            when (disposizione) {
                Disposizione.TELEFONO -> {
                    Testata(corpo = 43.dp, motto = 14.sp)
                    Apertura(titolo = 39.sp, casella = 23.dp, corpo = 15.sp)
                    Filetto()
                    DueColonne(titolo = 25.sp, casella = 18.dp, corpo = 14.5.sp, spazio = 12.dp)
                }
                Disposizione.TABLET_VERTICALE -> {
                    Testata(corpo = 78.dp, motto = 19.sp)
                    Apertura(titolo = 64.sp, casella = 62.dp, corpo = 21.sp)
                    Filetto()
                    DueColonne(titolo = 40.sp, casella = 52.dp, corpo = 19.sp, spazio = 24.dp)
                }
                Disposizione.TABLET_ORIZZONTALE -> {
                    Testata(corpo = 78.dp, motto = 19.sp)
                    TreColonne()
                }
            }
            Filetto()
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                Voce("Impostazioni", onImpostazioni)
            }
        }
    }
}

@Composable
private fun Testata(corpo: Dp, motto: TextUnit) {
    FilettoDoppio()
    Testo(
        "CRUCIDIANO",
        Stili.Titolo.copy(fontSize = corpo.fissi(), letterSpacing = 0.055.em, textAlign = TextAlign.Center),
        Modifier.fillMaxWidth().padding(top = 10.dp, bottom = 4.dp),
    )
    Testo(
        "Giochi di parole e di numeri", Stili.Corsivo.copy(fontSize = motto, textAlign = TextAlign.Center),
        Modifier.fillMaxWidth().padding(bottom = 10.dp), Colori.Secondario,
    )
    FilettoDoppio()
}

/** L'articolo principale: titolo centrato a tutta pagina, figura e testo affiancati. */
@Composable
private fun Apertura(titolo: TextUnit, casella: Dp, corpo: TextUnit) {
    val articolo = articoli.getValue(Gioco.CROCIATE)
    Column(
        Modifier.fillMaxWidth().padding(vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Etichetta("In preparazione")
        Testo(
            articolo.titolo, Stili.Titolo.copy(fontSize = titolo, textAlign = TextAlign.Center),
            Modifier.padding(top = 5.dp, bottom = 10.dp),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(if (casella > 30.dp) 26.dp else 14.dp)) {
            Miniatura(articolo.figura, casella)
            Testo(articolo.testo, Stili.Corpo.copy(fontSize = corpo), Modifier.weight(1f))
        }
    }
}

@Composable
private fun ColumnScope.DueColonne(titolo: TextUnit, casella: Dp, corpo: TextUnit, spazio: Dp) {
    Row(Modifier.fillMaxWidth().weight(1f)) {
        Colonna(Gioco.CRUCIPUZZLE, titolo, casella, corpo, Modifier.weight(1f).padding(end = spazio))
        FilettoVerticale()
        Colonna(Gioco.SUDOKU, titolo, casella, corpo, Modifier.weight(1f).padding(start = spazio))
    }
}

@Composable
private fun ColumnScope.TreColonne() {
    Row(Modifier.fillMaxWidth().weight(1f)) {
        Colonna(Gioco.CROCIATE, 56.sp, 44.dp, 19.sp, Modifier.weight(1.9f).padding(end = 26.dp), affiancata = true)
        FilettoVerticale()
        Colonna(Gioco.CRUCIPUZZLE, 36.sp, 34.dp, 17.sp, Modifier.weight(1f).padding(horizontal = 24.dp))
        FilettoVerticale()
        Colonna(Gioco.SUDOKU, 36.sp, 34.dp, 17.sp, Modifier.weight(1f).padding(start = 24.dp))
    }
}

@Composable
private fun Colonna(
    gioco: Gioco, titolo: TextUnit, casella: Dp, corpo: TextUnit, modifier: Modifier, affiancata: Boolean = false,
) {
    val articolo = articoli.getValue(gioco)
    // Le figure hanno tutte la stessa larghezza, quale che sia il numero di caselle.
    val figura = @Composable { Miniatura(articolo.figura, casella * 5 / articolo.figura.size) }
    val testo = @Composable { Testo(articolo.testo, Stili.Corpo.copy(fontSize = corpo)) }
    Column(modifier.padding(vertical = 14.dp)) {
        Etichetta("In preparazione")
        Testo(articolo.titolo, Stili.Titolo.copy(fontSize = titolo), Modifier.padding(top = 5.dp, bottom = 9.dp))
        if (affiancata) {
            Row(horizontalArrangement = Arrangement.spacedBy(22.dp)) { figura(); testo() }
        } else {
            figura()
            Spacer(Modifier.height(10.dp))
            testo()
        }
    }
}
