package it.crucidiano.app.aspetto

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun Testo(testo: String, stile: TextStyle, modifier: Modifier = Modifier, colore: Color = Colori.Inchiostro) {
    BasicText(testo, modifier, stile.copy(color = colore))
}

@Composable
fun Etichetta(testo: String, modifier: Modifier = Modifier) {
    Testo(testo.uppercase(), Stili.Etichetta, modifier, Colori.Secondario)
}

@Composable
fun Filetto(modifier: Modifier = Modifier) {
    Spacer(modifier.fillMaxWidth().height(1.dp).background(Colori.Inchiostro))
}

@Composable
fun FilettoVerticale(modifier: Modifier = Modifier) {
    Spacer(modifier.fillMaxHeight().width(1.dp).background(Colori.Inchiostro))
}

/** Il filetto doppio che apre e chiude la testata. */
@Composable
fun FilettoDoppio(modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth()) {
        Spacer(Modifier.fillMaxWidth().height(3.dp).background(Colori.Inchiostro))
        Spacer(Modifier.height(1.dp))
        Filetto()
    }
}

@Composable
fun Pulsante(testo: String, onClick: () -> Unit, modifier: Modifier = Modifier, principale: Boolean = false) {
    val tocco = remember { MutableInteractionSource() }
    val premuto by tocco.collectIsPressedAsState()
    val fondo = when {
        principale -> if (premuto) Colori.Secondario else Colori.Inchiostro
        else -> if (premuto) Colori.Selezione else Color.Transparent
    }
    Box(
        modifier
            .heightIn(min = 48.dp)
            .background(fondo)
            .border(1.dp, Colori.Inchiostro)
            .clickable(tocco, indication = null, role = Role.Button, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Testo(testo, Stili.Tasto, colore = if (principale) Colori.Carta else Colori.Inchiostro)
    }
}

/** Voce toccabile senza bordo, alta almeno 48 dp. */
@Composable
fun Voce(testo: String, onClick: () -> Unit, modifier: Modifier = Modifier, stile: TextStyle = Stili.Tasto) {
    val tocco = remember { MutableInteractionSource() }
    val premuto by tocco.collectIsPressedAsState()
    Box(
        modifier
            .heightIn(min = 48.dp)
            .background(if (premuto) Colori.Selezione else Color.Transparent)
            .clickable(tocco, indication = null, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.CenterStart,
    ) { Testo(testo, stile) }
}

/** Intestazione delle schermate interne: ritorno e titolo. */
@Composable
fun Intestazione(titolo: String, onIndietro: () -> Unit) {
    Row(Modifier.fillMaxWidth().heightIn(min = 48.dp), verticalAlignment = Alignment.CenterVertically) {
        val tocco = remember { MutableInteractionSource() }
        val premuto by tocco.collectIsPressedAsState()
        Box(
            Modifier
                .size(48.dp)
                .background(if (premuto) Colori.Selezione else Color.Transparent)
                .clickable(tocco, indication = null, role = Role.Button, onClick = onIndietro)
                .semantics { contentDescription = "Indietro" },
            contentAlignment = Alignment.CenterStart,
        ) { Testo("‹", Stili.Tasto.copy(fontSize = 30.dp.fissi()), Modifier.offset(y = (-3).dp)) }
        Testo(titolo, Stili.Titolo.copy(fontSize = 25.sp), Modifier.offset(x = (-22).dp))
    }
    FilettoDoppio()
}

/** Misura che non segue la dimensione del carattere di sistema: per testata, griglie e simboli. */
@Composable
fun Dp.fissi(): TextUnit = with(LocalDensity.current) { toSp() }
