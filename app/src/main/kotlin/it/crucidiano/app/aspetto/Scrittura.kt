package it.crucidiano.app.aspetto

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipRect

private const val LETTERA = 150

/** Quanto si vede dei segni appena scritti a mano, che compaiono da sinistra a destra come sotto la penna. */
class Scrittura internal constructor(private val nuovi: Set<Int>) {
    private val tratto: Animatable<Float, AnimationVector1D> = Animatable(if (nuovi.isEmpty()) 1f else 0f)
    internal suspend fun anima() { tratto.animateTo(1f, tween(LETTERA, easing = LinearEasing)) }

    /** Da 0 a 1. Si legge solo mentre si disegna: l'animazione ridisegna, ma non rifà la pagina. */
    fun quanto(posto: Int) = if (posto in nuovi) tratto.value else 1f
}

/** [segni] ha un elemento per posto, `null` se lì non c'è niente di scritto a mano. Quelli che c'erano all'apertura sono completi. */
@Composable
fun scrittura(segni: List<Any?>): Scrittura {
    val animate = LocalAnimazioni.current
    val ultimi = remember { arrayOf(segni) }
    val scrittura = remember(segni) {
        val prima = ultimi[0]
        ultimi[0] = segni
        Scrittura(segni.indices.filterTo(HashSet()) { animate && segni[it] != null && segni[it] != prima[it] })
    }
    LaunchedEffect(scrittura) { scrittura.anima() }
    return scrittura
}

/** Disegna solo la parte sinistra del segno centrato in [interno]. Comincia da dove comincia il segno, non dal bordo: si vede subito. */
fun DrawScope.svela(quanto: Float, origine: Offset, interno: Size, disegna: DrawScope.() -> Unit) {
    if (quanto == 1f) return disegna()
    val destra = origine.x + interno.width * (0.2f + 0.7f * quanto)
    clipRect(origine.x - interno.width, origine.y - interno.height, destra, origine.y + interno.height * 2, block = disegna)
}
