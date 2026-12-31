package it.crucidiano.app.aspetto

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

object Colori {
    val Carta = Color(0xFFE8E7E3)
    val Casella = Color(0xFFF6F5F2)
    val Selezione = Color(0xFFD2D3D2)
    val Zona = Color(0xFFE3E3E0)
    val Inchiostro = Color(0xFF1A1A19)
    val Secondario = Color(0xFF5A5955)
    val Matita = Color(0xFF595957)
    val FiloTenue = Color(0xFFAEADA8)
    /** Le parole che nel crucipuzzle non sono in elenco. Diverso dalle tre penne. */
    val Verde = Color(0xFF24603B)
}

private val Blu = Color(0xFF1B2F6B)
private val Rosso = Color(0xFFA3231C)

/** [errore] è il colore del tratto che segna gli sbagli: sempre diverso da quello della penna. */
enum class Penna(val nome: String, val colore: Color, val errore: Color) {
    BLU("Blu", Blu, Rosso),
    NERA("Nera", Colori.Inchiostro, Rosso),
    ROSSA("Rossa", Rosso, Blu),
}

val LocalPenna = staticCompositionLocalOf { Penna.BLU }
