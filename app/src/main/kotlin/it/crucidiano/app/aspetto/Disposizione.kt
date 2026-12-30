package it.crucidiano.app.aspetto

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Le tre impaginazioni dell'app. Dipendono dallo spazio disponibile, non dal modello del dispositivo. */
enum class Disposizione {
    TELEFONO, TABLET_VERTICALE, TABLET_ORIZZONTALE;

    companion object {
        fun per(larghezza: Dp, altezza: Dp) = when {
            larghezza < 600.dp -> TELEFONO
            altezza >= larghezza -> TABLET_VERTICALE
            else -> TABLET_ORIZZONTALE
        }
    }
}
