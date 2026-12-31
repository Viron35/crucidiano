package it.crucidiano.app.crociate

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import it.crucidiano.app.aspetto.Colori
import it.crucidiano.app.aspetto.Etichetta
import it.crucidiano.app.aspetto.Filetto
import it.crucidiano.app.aspetto.Stili
import it.crucidiano.app.aspetto.Testo
import it.crucidiano.app.aspetto.fissi
import it.crucidiano.motori.crociate.Mossa
import it.crucidiano.motori.crociate.Parola
import it.crucidiano.motori.crociate.PartitaCrociate
import it.crucidiano.motori.crociate.Verso

/** Una definizione come si legge: dice di quante parole è la risposta solo quando sono più di una. */
fun Parola.siLegge(definizione: String = def) = if (quante > 1) "$definizione ($quante\u00A0parole)" else definizione

/**
 * La parola corrente e la sua definizione. Un tocco cambia direzione, le frecce cambiano parola e, se c'è [onElenco],
 * trascinando verso l'alto si apre l'elenco; con [onSegnala], tenendo premuto si segnala la definizione. C'è sempre posto per
 * due righe: così la griglia non si sposta.
 */
@Composable
fun BarraDefinizione(
    partita: PartitaCrociate, corpo: TextUnit, onMossa: (Mossa) -> Unit, onElenco: (() -> Unit)?, onSegnala: (() -> Unit)?,
    vibrazione: Boolean, modifier: Modifier = Modifier,
) {
    val parola = partita.schema.parole[partita.corrente]
    val definizione = parola.siLegge(partita.definizioni(partita.corrente).last())
    // Le poche definizioni lunghe si scrivono un po' più piccole.
    val testo = Stili.Corpo.copy(fontSize = if (definizione.length > 46) corpo * 0.88f else corpo, lineHeight = 1.25.em)
    val dueRighe = with(LocalDensity.current) { (corpo * 2.5f).toDp() + 18.sp.toDp() }
    val soglia = with(LocalDensity.current) { 24.dp.toPx() }
    var salita by remember { mutableFloatStateOf(0f) }
    Column(modifier) {
        Filetto()
        Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
            Freccia("‹", "Parola precedente") { onMossa(Mossa.Precedente) }
            val tocco = remember { MutableInteractionSource() }
            val premuta by tocco.collectIsPressedAsState()
            Column(
                Modifier
                    .weight(1f)
                    .background(if (premuta) Colori.Selezione else Color.Transparent)
                    .combinedClickable(
                        tocco, indication = null, role = Role.Button, onClickLabel = "Cambia direzione",
                        onLongClickLabel = onSegnala?.let { "Segnala la definizione" }, onLongClick = onSegnala,
                        hapticFeedbackEnabled = vibrazione,
                    ) { onMossa(Mossa.CambiaVerso) }
                    .then(
                        if (onElenco == null) Modifier else Modifier.draggable(
                            rememberDraggableState { salita += it }, Orientation.Vertical, onDragStarted = { salita = 0f },
                            onDragStopped = { if (salita < -soglia) onElenco() },
                        ),
                    )
                    .padding(vertical = 7.dp)
                    .heightIn(min = dueRighe),
                Arrangement.Center,
            ) {
                Etichetta("${parola.n} ${parola.dir.nome}", Modifier.padding(bottom = 2.dp))
                Testo(definizione, testo)
            }
            Freccia("›", "Parola successiva") { onMossa(Mossa.Successiva) }
        }
        Filetto()
    }
}

@Composable
private fun Freccia(segno: String, descrizione: String, onClick: () -> Unit) {
    val tocco = remember { MutableInteractionSource() }
    val premuta by tocco.collectIsPressedAsState()
    Box(
        Modifier
            .width(48.dp).fillMaxHeight().heightIn(min = 48.dp)
            .background(if (premuta) Colori.Selezione else Color.Transparent)
            .clickable(tocco, indication = null, role = Role.Button, onClick = onClick)
            .semantics { contentDescription = descrizione },
        contentAlignment = Alignment.Center,
    ) { Testo(segno, Stili.Tasto.copy(fontSize = 30.dp.fissi()), Modifier.offset(y = (-3).dp)) }
}

/** Le definizioni in un elenco che scorre fino alla parola corrente, anche quelle avute come aiuto. Le complete sono [barrate]. */
@Composable
fun ElencoDefinizioni(partita: PartitaCrociate, onParola: (Int) -> Unit, modifier: Modifier = Modifier, barrate: Boolean = true) =
    Column(modifier.verticalScroll(rememberScrollState())) {
        for (verso in Verso.entries) {
            TitoloElenco(verso)
            Definizioni(partita, verso, barrate, onParola)
        }
    }

/** I due elenchi uno accanto all'altro, con i titoli sempre in vista. */
@Composable
fun ElenchiAffiancati(partita: PartitaCrociate, onParola: (Int) -> Unit, modifier: Modifier = Modifier, barrate: Boolean = true) =
    Row(modifier, Arrangement.spacedBy(18.dp)) {
        for (verso in Verso.entries) Column(Modifier.weight(1f)) {
            TitoloElenco(verso)
            Column(Modifier.verticalScroll(rememberScrollState())) { Definizioni(partita, verso, barrate, onParola) }
        }
    }

@Composable
private fun TitoloElenco(verso: Verso) {
    Testo(
        if (verso == Verso.O) "Orizzontali" else "Verticali", Stili.Titolo.copy(fontSize = 21.sp),
        Modifier.padding(start = 6.dp, top = 10.dp, bottom = 5.dp),
    )
    Filetto()
}

@Composable
private fun Definizioni(partita: PartitaCrociate, verso: Verso, barrate: Boolean, onParola: (Int) -> Unit) =
    partita.schema.parole.forEachIndexed { i, parola ->
        if (parola.dir == verso) {
            val testo = partita.definizioni(i).joinToString("\n", transform = parola::siLegge)
            Definizione(parola.n, testo, barrate && partita.completa(i), i == partita.corrente) { onParola(i) }
        }
    }

@Composable
private fun Definizione(numero: Int, testo: String, completa: Boolean, corrente: Boolean, onClick: () -> Unit) {
    val tocco = remember { MutableInteractionSource() }
    val premuta by tocco.collectIsPressedAsState()
    val inVista = remember { BringIntoViewRequester() }
    // Con un poco di quelle prima e dopo.
    val intorno = with(LocalDensity.current) { 70.dp.toPx() }
    if (corrente) LaunchedEffect(Unit) { inVista.bringIntoView(Rect(0f, -intorno, 1f, intorno * 1.6f)) }
    val stile = Stili.Corpo.copy(
        fontSize = 16.sp, lineHeight = 1.28.em, textDecoration = if (completa) TextDecoration.LineThrough else null,
    )
    val colore = if (completa) Colori.Secondario else Colori.Inchiostro
    Row(
        Modifier
            .bringIntoViewRequester(inVista)
            .fillMaxWidth()
            .background(if (corrente || premuta) Colori.Selezione else Color.Transparent)
            .clickable(tocco, indication = null, role = Role.Button, onClick = onClick)
            .semantics(mergeDescendants = true) { if (completa) stateDescription = "completa" }
            .heightIn(min = 40.dp)
            .padding(horizontal = 6.dp, vertical = 5.dp),
        Arrangement.spacedBy(9.dp), Alignment.CenterVertically,
    ) {
        val largo = with(LocalDensity.current) { 21.sp.toDp() }
        Testo(
            "$numero", stile.copy(fontWeight = FontWeight.Bold, textAlign = TextAlign.End),
            Modifier.widthIn(min = largo).alignByBaseline(), colore,
        )
        Testo(testo, stile, Modifier.weight(1f).alignByBaseline(), colore)
    }
}
