package it.crucidiano.app.crucipuzzle

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.systemGestureExclusion
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import it.crucidiano.app.aspetto.Colori
import it.crucidiano.app.aspetto.Lettura
import it.crucidiano.app.aspetto.LocalPenna
import it.crucidiano.app.aspetto.durata
import it.crucidiano.app.aspetto.scrivi
import it.crucidiano.motori.crucipuzzle.Mossa
import it.crucidiano.motori.crucipuzzle.PartitaCrucipuzzle
import it.crucidiano.motori.crucipuzzle.aggancia
import it.crucidiano.motori.crucipuzzle.tratto
import kotlinx.coroutines.launch
import kotlin.math.atan2

private const val OVALE = 250
private const val SVANISCE = 200

/**
 * La griglia di lettere in un solo disegno. Si segna una parola trascinando o con due tocchi; mentre si trascina
 * [onSegna] riceve le caselle segnate, alla fine un elenco vuoto. Con [soluzione] si vedono anche le parole non trovate.
 */
@Composable
fun GrigliaCrucipuzzle(
    partita: PartitaCrucipuzzle, modifier: Modifier = Modifier, soluzione: Boolean = false, giocabile: Boolean = true,
    onSegna: (List<Int>) -> Unit = {}, onMossa: (Mossa) -> Unit = {},
) {
    val lato = partita.schema.lato
    val corrente by rememberUpdatedState(partita)
    val muovi by rememberUpdatedState(onMossa)
    val avvisa by rememberUpdatedState(onSegna)
    val ambito = rememberCoroutineScope()

    var segnate by remember { mutableStateOf(emptyList<Int>()) }
    /** L'ultima selezione, che si dissolve: se era giusta la copre l'ovale. */
    var lasciate by remember { mutableStateOf(emptyList<Int>()) }
    val presenza = remember { Animatable(0f) }
    val svanisce = durata(SVANISCE)
    fun lascia(caselle: List<Int>) {
        lasciate = caselle
        ambito.launch { presenza.snapTo(1f); presenza.animateTo(0f, tween(svanisce)) }
    }

    val tracciato = tracciato(partita.stato.trovate.size)
    val tracciatoFuori = tracciato(partita.stato.fuori.size)

    Disegno(
        partita, soluzione, piccola = false, { segnate.ifEmpty { listOfNotNull(corrente.stato.prima) } },
        { lasciate to presenza.value }, { tracciato.value }, { tracciatoFuori.value },
        modifier
            .semantics { contentDescription = "Griglia. " + partita.schema.griglia.chunked(lato).joinToString(", ") }
            .systemGestureExclusion()
            .then(
                if (!giocabile) Modifier else Modifier.pointerInput(lato) {
                    awaitEachGesture {
                        val giu = awaitFirstDown()
                        giu.consume()
                        val passo = size.width.toFloat() / lato
                        fun indice(v: Float) = (v / passo).toInt().coerceIn(0, lato - 1)
                        val da = indice(giu.position.y) * lato + indice(giu.position.x)
                        var a = da
                        var mosso = false
                        fun segna(caselle: List<Int>) { segnate = caselle; avvisa(caselle) }
                        segna(listOf(da))
                        // Non basta `drag`: ignora dove il dito si alza, e un gesto veloce resterebbe corto.
                        var finito = false
                        while (!finito) {
                            val dito = awaitPointerEvent().changes.firstOrNull { it.id == giu.id } ?: break
                            if (dito.isConsumed) break // il gesto è passato ad Android
                            dito.consume()
                            val nuova = aggancia(lato, da, dito.position.x / passo, dito.position.y / passo)
                            if (nuova != a) { a = nuova; mosso = true; segna(tratto(lato, da, a).orEmpty()) }
                            finito = !dito.pressed
                        }
                        segna(emptyList())
                        when {
                            !finito || (mosso && a == da) -> Unit // interrotto, o tornato alla lettera di partenza
                            mosso -> { lascia(tratto(lato, da, a).orEmpty()); muovi(Mossa.Traccia(da, a)) }
                            else -> {
                                corrente.stato.prima?.takeIf { it != da }?.let { tratto(lato, it, da) }?.let(::lascia)
                                muovi(Mossa.Tocca(da))
                            }
                        }
                    }
                },
            ),
    )
}

/** Quanta parte dell'ultimo ovale è già disegnata. Quelli che c'erano all'apertura sono completi. */
@Composable
private fun tracciato(quanti: Int): Animatable<Float, AnimationVector1D> {
    val iniziali = remember { quanti }
    val durata = durata(OVALE)
    val tracciato = remember(quanti) { Animatable(if (quanti == iniziali || durata == 0) 1f else 0f) }
    LaunchedEffect(tracciato) { tracciato.animateTo(1f, tween(durata, easing = LinearEasing)) }
    return tracciato
}

/** La stessa griglia, piccola: lettere e parole trovate. */
@Composable
fun MiniaturaCrucipuzzle(partita: PartitaCrucipuzzle, modifier: Modifier = Modifier) =
    Disegno(partita, soluzione = false, piccola = true, { emptyList() }, { emptyList<Int>() to 0f }, { 1f }, { 1f }, modifier)

/** Le funzioni si leggono solo mentre si disegna: il dito che si muove ridisegna, ma non rifà la pagina. */
@Composable
private fun Disegno(
    partita: PartitaCrucipuzzle, soluzione: Boolean, piccola: Boolean, segnate: () -> List<Int>,
    lasciate: () -> Pair<List<Int>, Float>, tracciato: () -> Float, tracciatoFuori: () -> Float, modifier: Modifier,
) {
    val penna = LocalPenna.current
    val misura = rememberTextMeasurer(cacheSize = 128)
    val schema = partita.schema
    val corrente by rememberUpdatedState(partita)
    val mostra by rememberUpdatedState(soluzione)
    Spacer(
        modifier.aspectRatio(1f).drawWithCache {
            val lato = schema.lato
            val bordo = if (piccola) 1.5.dp.toPx() else 2.5.dp.toPx()
            val passo = (size.width - bordo) / lato
            val interno = Size(passo, passo)
            fun origine(casella: Int) = Offset(bordo / 2 + casella % lato * passo, bordo / 2 + casella / lato * passo)
            fun centro(casella: Int) = origine(casella) + Offset(passo / 2, passo / 2)
            fun DrawScope.lettera(c: Int, peso: FontWeight, colore: Color) =
                scrivi(misura, schema.griglia[c], Lettura, 0.6f, colore, origine(c), interno, peso)

            val ovali = schema.parole.map { n -> n.caselle(lato).let { ovale(centro(it.first()), centro(it.last()), passo * 0.4f) } }
            val lettere = obtainGraphicsLayer().apply {
                record {
                    for (c in schema.griglia.indices) lettera(c, FontWeight.SemiBold, Colori.Inchiostro)
                }
            }
            val chiave = obtainGraphicsLayer().apply { // le lettere rimaste risaltano, le altre si ritirano
                record {
                    for (c in schema.rimaste) drawRect(Colori.Selezione, origine(c), interno)
                    for (c in schema.griglia.indices) {
                        if (c in schema.rimaste) lettera(c, FontWeight.Black, Colori.Inchiostro)
                        else lettera(c, FontWeight.Normal, Colori.Secondario)
                    }
                }
            }
            val tratto = Stroke(passo * 0.055f, cap = StrokeCap.Round, join = StrokeJoin.Round)

            /** La parola che si sta segnando, prima che diventi un ovale. */
            fun DrawScope.fascia(caselle: List<Int>, presenza: Float) {
                if (caselle.isEmpty() || presenza == 0f) return
                val (da, a) = centro(caselle.first()) to centro(caselle.last())
                drawLine(penna.colore, da, a, passo * 0.86f, StrokeCap.Round, alpha = presenza)
                drawLine(Colori.Selezione, da, a, passo * 0.86f - 3.dp.toPx(), StrokeCap.Round, alpha = presenza)
            }
            onDrawBehind {
                drawRect(Colori.Casella)
                for (i in corrente.stato.aiutate - corrente.stato.trovate) {
                    val inizio = centro(schema.parole[i].caselle(lato).first())
                    drawCircle(Colori.Selezione, passo * 0.42f, inizio)
                    drawCircle(Colori.Secondario, passo * 0.42f, inizio, style = tratto)
                }
                // Al livello Estremo la chiave si svela solo a chi le ha trovate tutte.
                val finita = corrente.trovateTutte || mostra && !corrente.senzaElenco
                if (!finita || piccola) {
                    lasciate().let { (caselle, presenza) -> fascia(caselle, presenza) }
                    fascia(segnate(), 1f)
                    drawLayer(lettere)
                } else {
                    drawLayer(chiave)
                }
                if (mostra) ovali.forEachIndexed { i, o -> if (i !in corrente.stato.trovate) drawPath(o, Colori.FiloTenue, style = tratto) }
                fun disegna(ovale: Path, quanto: Float, colore: Color) =
                    drawPath(if (quanto < 1f) parte(ovale, quanto) else ovale, colore, style = tratto)
                // Un po' più stretti, così si vedono anche quando si sovrappongono a una parola dell'elenco.
                corrente.stato.fuori.forEachIndexed { i, t ->
                    disegna(ovale(centro(t.da), centro(t.a), passo * 0.34f), if (i == corrente.stato.fuori.lastIndex) tracciatoFuori() else 1f, Colori.Verde)
                }
                val ultima = corrente.stato.trovate.lastOrNull()
                for (i in corrente.stato.trovate) {
                    val colore = if (i in corrente.stato.svelate) Colori.Secondario else penna.colore // a penna scrive solo chi gioca
                    disegna(ovali[i], if (i == ultima) tracciato() else 1f, colore)
                }
                drawRect(Colori.Inchiostro, Offset(bordo / 2, bordo / 2), Size(size.width - bordo, size.height - bordo), style = Stroke(bordo))
            }
        },
    )
}

private fun parte(percorso: Path, quanto: Float) = Path().also {
    val misura = PathMeasure().apply { setPath(percorso, false) }
    misura.getSegment(0f, misura.length * quanto, it, startWithMoveTo = true)
}

/** L'ovale attorno a una parola: due lati dritti e due mezzi cerchi, chiuso. */
internal fun ovale(da: Offset, a: Offset, raggio: Float): Path {
    val asse = a - da
    val lato = Offset(-asse.y, asse.x) / asse.getDistance() * raggio
    val gradi = Math.toDegrees(atan2(asse.y, asse.x).toDouble()).toFloat()
    return Path().apply {
        (da - lato).let { moveTo(it.x, it.y) }
        (a - lato).let { lineTo(it.x, it.y) }
        arcTo(Rect(a, raggio), gradi - 90, 180f, forceMoveTo = false)
        (da + lato).let { lineTo(it.x, it.y) }
        arcTo(Rect(da, raggio), gradi + 90, 180f, forceMoveTo = false)
        close()
    }
}
