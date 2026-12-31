package it.crucidiano.app.aspetto

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun Testo(testo: String, stile: TextStyle, modifier: Modifier = Modifier, colore: Color = Colori.Inchiostro) {
    BasicText(testo, modifier, stile.copy(color = colore))
}

@Composable
fun Etichetta(testo: String, modifier: Modifier = Modifier, corpo: TextUnit = Stili.Etichetta.fontSize) {
    Testo(testo.uppercase(), Stili.Etichetta.copy(fontSize = corpo), modifier, Colori.Secondario)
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
fun Pulsante(
    testo: String, onClick: () -> Unit, modifier: Modifier = Modifier, principale: Boolean = false, attivo: Boolean = true,
) {
    val tocco = remember { MutableInteractionSource() }
    val premuto by tocco.collectIsPressedAsState()
    val fondo = when {
        principale && attivo -> if (premuto) Colori.Secondario else Colori.Inchiostro
        else -> if (premuto) Colori.Selezione else Color.Transparent
    }
    Box(
        modifier
            .heightIn(min = 48.dp)
            .background(fondo)
            .border(1.dp, if (attivo) Colori.Inchiostro else Colori.FiloTenue)
            .clickable(tocco, indication = null, enabled = attivo, role = Role.Button, onClick = onClick)
            .padding(horizontal = 5.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Testo(testo, Stili.Tasto, colore = if (!attivo) Colori.Secondario else if (principale) Colori.Carta else Colori.Inchiostro)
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

/** Intestazione delle schermate interne: ritorno, titolo e, se serve, altro a destra. */
@Composable
fun Intestazione(titolo: String, onIndietro: () -> Unit, corpo: TextUnit = 25.sp, altro: @Composable RowScope.() -> Unit = {}) {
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
        Testo(titolo, Stili.Titolo.copy(fontSize = corpo), Modifier.offset(x = (-22).dp))
        altro()
    }
    FilettoDoppio()
}

/** Una riga di scelte in cui una sola è attiva. */
@Composable
fun <T> Scelte(voci: List<T>, scelta: T, onScelta: (T) -> Unit, contenuto: @Composable (T) -> Unit) {
    Row(Modifier.fillMaxWidth().selectableGroup(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        voci.forEach { voce ->
            Scelta(voce == scelta, { onScelta(voce) }, Modifier.weight(1f)) { contenuto(voce) }
        }
    }
}

@Composable
fun Scelta(
    attiva: Boolean, onScelta: () -> Unit, modifier: Modifier = Modifier,
    allineamento: Alignment.Horizontal = Alignment.CenterHorizontally, contenuto: @Composable () -> Unit,
) {
    Column(
        modifier
            .heightIn(min = 48.dp)
            .background(if (attiva) Colori.Casella else Colori.Carta)
            .border(if (attiva) 3.dp else 1.dp, Colori.Inchiostro)
            .selectable(attiva, role = Role.RadioButton, onClick = onScelta)
            .padding(horizontal = 6.dp, vertical = 9.dp),
        horizontalAlignment = allineamento,
        verticalArrangement = Arrangement.Center,
    ) { contenuto() }
}

/** Una voce che si accende e si spegne: la casella si segna a penna, come su un modulo. */
@Composable
fun Spunta(testo: String, attiva: Boolean, onCambia: (Boolean) -> Unit) {
    val penna = LocalPenna.current.colore
    val misura = rememberTextMeasurer()
    Row(
        Modifier.fillMaxWidth().heightIn(min = 48.dp)
            .toggleable(attiva, role = Role.Switch, onValueChange = onCambia).padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically,
    ) {
        Spacer(
            Modifier.size(28.dp).background(Colori.Casella).border(1.5.dp, Colori.Inchiostro)
                .drawBehind { if (attiva) scrivi(misura, 'X', AMano, 1.05f, penna, Offset.Zero, size) },
        )
        Testo(testo, Stili.Corpo.copy(fontSize = 16.sp), Modifier.weight(1f))
    }
}

/** Misura che non segue la dimensione del carattere di sistema: per testata, griglie e simboli. */
@Composable
fun Dp.fissi(): TextUnit = with(LocalDensity.current) { toSp() }
