package it.crucidiano.app.aspetto

import android.graphics.Bitmap
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.ImageShader
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.asImageBitmap
import kotlin.random.Random

private const val LATO = 192
private const val FORZA = 34 // opacità massima di un granello, su 255

/** Granelli sfumati su un'immagine che si ripete senza giunture. Il seme fisso la rende sempre uguale. */
private fun creaGrana(): ImageBitmap {
    val caso = Random(4)
    val rumore = FloatArray(LATO * LATO) { caso.nextFloat() }
    fun punto(x: Int, y: Int) = rumore[(y % LATO) * LATO + x % LATO]
    val pixel = IntArray(LATO * LATO) { i ->
        val x = i % LATO
        val y = i / LATO
        val media = (punto(x, y) + punto(x + 1, y) + punto(x, y + 1) + punto(x + 1, y + 1)) / 4
        val alfa = ((media - 0.45f) * 2 * FORZA).toInt().coerceIn(0, FORZA)
        (alfa shl 24) or 0x333330
    }
    return Bitmap.createBitmap(pixel, LATO, LATO, Bitmap.Config.ARGB_8888).asImageBitmap()
}

private val pennello by lazy { ShaderBrush(ImageShader(creaGrana(), TileMode.Repeated, TileMode.Repeated)) }

/** Fondo di ogni schermata: carta da giornale con una grana appena percepibile. */
fun Modifier.carta() = drawBehind {
    drawRect(Colori.Carta)
    drawRect(pennello)
}
