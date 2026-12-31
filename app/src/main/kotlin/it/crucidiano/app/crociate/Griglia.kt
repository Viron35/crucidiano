package it.crucidiano.app.crociate

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateCentroid
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.systemGestureExclusion
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import it.crucidiano.app.aspetto.AMano
import it.crucidiano.app.aspetto.Colori
import it.crucidiano.app.aspetto.Lettura
import it.crucidiano.app.aspetto.LocalPenna
import it.crucidiano.app.aspetto.scrittura
import it.crucidiano.app.aspetto.scrivi
import it.crucidiano.app.aspetto.svela
import it.crucidiano.app.aspetto.trattoErrore
import it.crucidiano.motori.crociate.PartitaCrociate

/**
 * La griglia, con la parola corrente evidenziata. Le lettere scritte dagli aiuti sono stampate. Con [soluzione] le caselle vuote o sbagliate mostrano la lettera
 * giusta, stampata. Se [massima] è più di 1 si ingrandisce con due dita e, ingrandita, si sposta con uno: [onVista] riceve
 * il cambiamento e non il risultato, perché tra un disegno e l'altro possono arrivarne più di uno.
 */
@Composable
fun GrigliaCrociate(
    partita: PartitaCrociate, vista: Vista, massima: Float, sbagliate: Set<Int>, soluzione: Boolean, giocabile: Boolean,
    onVista: (Vista.() -> Vista) -> Unit, onCasella: (Int) -> Unit, modifier: Modifier = Modifier,
) {
    val ora by rememberUpdatedState(vista)
    val muovi by rememberUpdatedState(onVista)
    val tocca by rememberUpdatedState(onCasella)
    val attiva by rememberUpdatedState(giocabile)
    Disegno(
        partita, vista, sbagliate, soluzione, scelta = giocabile, piccola = false,
        modifier
            // Ingrandita si sposta con un dito: dal bordo non deve voler dire Indietro.
            .then(if (vista.intera) Modifier else Modifier.systemGestureExclusion())
            .semantics { contentDescription = descrizione(partita) }
            .pointerInput(massima) {
                awaitEachGesture {
                    val primo = awaitFirstDown()
                    var spostato = Offset.Zero
                    var mosso = false
                    do {
                        val evento = awaitPointerEvent()
                        val dita = evento.changes.count { it.pressed }
                        spostato += evento.calculatePan()
                        // Un tocco un po' mosso resta un tocco; due dita non lo sono mai.
                        if (dita > 1 || spostato.getDistance() > viewConfiguration.touchSlop) mosso = true
                        if (mosso && massima > 1f && dita > 0) {
                            val centro = evento.calculateCentroid(useCurrent = false)
                            val passo = evento.calculatePan()
                            val zoom = evento.calculateZoom()
                            if (centro != Offset.Unspecified) muovi {
                                muovi(zoom, centro.x / size.width, centro.y / size.height, passo.x / size.width, passo.y / size.height, massima)
                            }
                            evento.changes.forEach { if (it.positionChanged()) it.consume() }
                        }
                    } while (evento.changes.any { it.pressed })
                    if (!mosso && attiva) tocca(ora.casella(primo.position.x / size.width, primo.position.y / size.height))
                }
            },
    )
}

/** La stessa griglia, piccola: senza numeri, selezione e tocchi. */
@Composable
fun MiniaturaCrociate(partita: PartitaCrociate, modifier: Modifier = Modifier) =
    Disegno(partita, Vista(partita.schema.lato), emptySet(), soluzione = false, scelta = false, piccola = true, modifier)

private fun descrizione(partita: PartitaCrociate): String {
    val c = partita.stato.casella
    val lato = partita.schema.lato
    return "Griglia, riga ${c / lato + 1}, colonna ${c % lato + 1}: ${partita.lettera(c) ?: "vuota"}"
}

@Composable
private fun Disegno(
    partita: PartitaCrociate, vista: Vista, sbagliate: Set<Int>, soluzione: Boolean, scelta: Boolean, piccola: Boolean,
    modifier: Modifier,
) {
    val penna = LocalPenna.current
    val misura = rememberTextMeasurer(cacheSize = 128)
    val schema = partita.schema
    val lato = schema.lato
    // Letti solo mentre si disegna: una mossa ridisegna, ma non rifà la parte fissa.
    val corrente by rememberUpdatedState(partita)
    val veduta by rememberUpdatedState(vista)
    val segnate by rememberUpdatedState(sbagliate)
    val mostra by rememberUpdatedState(soluzione)
    val evidenzia by rememberUpdatedState(scelta)
    val scrittura by rememberUpdatedState(
        scrittura(remember(partita) { List(lato * lato) { c -> if (partita.fissa(c)) null else partita.lettera(c)?.to(partita.aMatita(c)) } }),
    )
    Spacer(
        modifier.aspectRatio(1f).clipToBounds().drawWithCache {
            val filo = if (piccola) 0.75.dp.toPx() else 1.25.dp.toPx()
            val passo = (size.width - filo) / lato
            val interno = Size(passo - filo, passo - filo)
            fun origine(casella: Int) = Offset(casella % lato * passo + filo, casella / lato * passo + filo)
            val numero = TextStyle(
                fontFamily = Lettura, fontWeight = FontWeight.Medium, color = Colori.Secondario, fontSize = (passo * 0.27f).toSp(),
            )
            fun DrawScope.numera(casella: Int, dentro: Float = 0f) {
                val testo = misura.measure("${schema.numeri[casella] ?: return}", numero)
                drawText(testo, topLeft = origine(casella) + Offset(passo * 0.05f + dentro, passo * 0.24f - testo.firstBaseline + dentro))
            }
            val numeri = obtainGraphicsLayer().apply { record { if (!piccola) schema.numeri.keys.forEach { numera(it) } } }
            // Le lettere stanno un poco in basso, per lasciare posto al numero.
            val abbassa = if (piccola) Offset.Zero else Offset(passo * 0.03f, passo * 0.07f)
            onDrawBehind {
                withTransform({
                    val ingrandita = size.width / (veduta.aperta * passo + filo)
                    scale(ingrandita, ingrandita, Offset.Zero)
                    translate(-veduta.x * passo, -veduta.y * passo)
                }) {
                    drawRect(Colori.Inchiostro)
                    val parola = if (evidenzia) schema.caselle[corrente.corrente] else emptyList()
                    for (c in schema.bianche) drawRect(if (c in parola) Colori.Selezione else Colori.Casella, origine(c), interno)
                    drawLayer(numeri)
                    if (evidenzia) {
                        val qui = corrente.stato.casella
                        val bordo = maxOf(passo * 0.09f, 2.5.dp.toPx() / veduta.scala)
                        drawRect(penna.colore, origine(qui), interno)
                        drawRect(Colori.Casella, origine(qui) + Offset(bordo, bordo), Size(interno.width - bordo * 2, interno.height - bordo * 2))
                        numera(qui, dentro = bordo * 0.75f)
                    }
                    for (c in schema.bianche) {
                        val lettera = corrente.lettera(c)
                        val dove = origine(c) + abbassa
                        when {
                            mostra && lettera != schema.griglia[c] ->
                                scrivi(misura, schema.griglia[c], Lettura, 0.6f, Colori.Secondario, dove, interno, FontWeight.Normal)
                            corrente.fissa(c) -> scrivi(misura, schema.griglia[c], Lettura, 0.6f, Colori.Secondario, dove, interno, FontWeight.Normal)
                            lettera != null -> svela(scrittura.quanto(c), dove, interno) {
                                scrivi(misura, lettera, AMano, 0.78f, if (corrente.aMatita(c)) Colori.Matita else penna.colore, dove, interno)
                            }
                        }
                        if (lettera != null && c in segnate) trattoErrore(penna.errore, origine(c), interno)
                    }
                }
            }
        },
    )
}
