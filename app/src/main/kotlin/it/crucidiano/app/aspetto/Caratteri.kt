package it.crucidiano.app.aspetto

import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import it.crucidiano.app.R

/** Titoli: ricalca i caratteri da stampa di fine Ottocento. */
val Stampa = FontFamily(
    Font(R.font.oldstandard_bold, FontWeight.Bold),
    Font(R.font.oldstandard_italic, FontWeight.Normal, FontStyle.Italic),
)

@OptIn(ExperimentalTextApi::class)
private fun lettura(peso: FontWeight) =
    Font(R.font.sourceserif4, peso, variationSettings = FontVariation.Settings(FontVariation.weight(peso.weight)))

/** Testi, tasti, cifre stampate. */
val Lettura = FontFamily(
    listOf(FontWeight.Normal, FontWeight.Medium, FontWeight.SemiBold, FontWeight.Bold, FontWeight.Black).map(::lettura),
)

/** Tutto ciò che scrive il giocatore. */
val AMano = FontFamily(Font(R.font.kalam))

object Stili {
    val Titolo = TextStyle(fontFamily = Stampa, fontWeight = FontWeight.Bold, lineHeight = 1.05.em)
    val Corsivo = TextStyle(fontFamily = Stampa, fontStyle = FontStyle.Italic, fontSize = 15.sp)
    val Corpo = TextStyle(fontFamily = Lettura, fontSize = 15.sp, lineHeight = 1.36.em)
    val Tasto = TextStyle(fontFamily = Lettura, fontWeight = FontWeight.SemiBold, fontSize = 15.5.sp)
    val Etichetta = TextStyle(
        fontFamily = Lettura, fontWeight = FontWeight.SemiBold, fontSize = 11.5.sp, letterSpacing = 0.09.em,
    )
    val Collegamento = Corsivo.copy(textDecoration = TextDecoration.Underline)
}
