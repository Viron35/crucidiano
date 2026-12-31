package it.crucidiano.app.crociate

import kotlin.math.abs

/**
 * Quale parte della griglia si vede. Le misure sono in caselle: [scala] è l'ingrandimento e ([x], [y]) il punto della
 * griglia nell'angolo in alto a sinistra. Con [scala] 1 si vede tutta.
 */
data class Vista(val lato: Int, val scala: Float = 1f, val x: Float = 0f, val y: Float = 0f) {
    /** Quante caselle si vedono in ogni direzione. */
    val aperta get() = lato / scala
    val intera get() = scala == 1f

    /** Ingrandisce di [zoom] intorno al punto ([cx], [cy]) dello schermo e segue le dita di ([dx], [dy]): tutto da 0 a 1. */
    fun muovi(zoom: Float, cx: Float, cy: Float, dx: Float, dy: Float, massima: Float): Vista {
        val nuova = (scala * zoom).coerceIn(1f, massima)
        val dopo = lato / nuova
        return copy(scala = nuova, x = x + cx * aperta - (cx + dx) * dopo, y = y + cy * aperta - (cy + dy) * dopo).dentro()
    }

    /** Al massimo ingrandimento, intorno alla casella [corrente]. */
    fun ingrandita(massima: Float, caselle: List<Int>, corrente: Int): Vista = copy(
        scala = massima, x = corrente % lato + 0.5f - lato / massima / 2, y = corrente / lato + 0.5f - lato / massima / 2,
    ).segui(caselle, corrente)

    /** Si sposta quel poco che basta per vedere tutte le [caselle]; se non ci stanno, almeno la [corrente] e le sue vicine. */
    fun segui(caselle: List<Int>, corrente: Int): Vista {
        fun asse(da: Float, prima: Int, ultima: Int, qui: Int): Float {
            val intera = ultima + 1 - prima <= aperta
            val inizio = if (intera) prima.toFloat() else maxOf(prima.toFloat(), qui - 1f)
            val fine = if (intera) ultima + 1f else minOf(ultima + 1f, qui + 2f)
            return da.coerceAtLeast(fine - aperta).coerceAtMost(inizio)
        }
        return copy(
            x = asse(x, caselle.first() % lato, caselle.last() % lato, corrente % lato),
            y = asse(y, caselle.first() / lato, caselle.last() / lato, corrente / lato),
        ).dentro()
    }

    /** La casella sotto il punto ([px], [py]) dello schermo, da 0 a 1. */
    fun casella(px: Float, py: Float): Int {
        fun indice(inizio: Float, p: Float) = (inizio + p * aperta).toInt().coerceIn(0, lato - 1)
        return indice(y, py) * lato + indice(x, px)
    }

    /** A metà strada [quanto] verso [altra]. */
    fun verso(altra: Vista, quanto: Float): Vista {
        fun tra(a: Float, b: Float) = if (abs(b - a) < 0.001f || quanto == 1f) b else a + (b - a) * quanto
        return Vista(lato, tra(scala, altra.scala), tra(x, altra.x), tra(y, altra.y))
    }

    private fun dentro() = copy(x = x.coerceIn(0f, lato - aperta), y = y.coerceIn(0f, lato - aperta))
}
