package it.crucidiano.app

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp
import it.crucidiano.app.aspetto.Colori
import it.crucidiano.app.aspetto.Disposizione
import it.crucidiano.app.aspetto.Penna
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AspettoTest {
    private fun contrasto(a: Color, b: Color): Float {
        val (chiaro, scuro) = listOf(a.luminance(), b.luminance()).sortedDescending()
        return (chiaro + 0.05f) / (scuro + 0.05f)
    }

    /** Criterio C8. */
    @Test fun `ogni colore di testo si legge su ogni fondo con tutte le penne`() {
        val fondi = listOf(Colori.Carta, Colori.Casella, Colori.Selezione, Colori.Zona)
        val testi = listOf(Colori.Inchiostro, Colori.Secondario, Colori.Matita, Colori.Verde) + Penna.entries.map { it.colore }
        for (fondo in fondi) for (testo in testi) {
            val c = contrasto(testo, fondo)
            assertTrue("$testo su $fondo: $c", c >= 4.5f)
        }
    }

    @Test fun `il tratto dell'errore non ha mai il colore della penna`() {
        Penna.entries.forEach { assertNotEquals(it.colore, it.errore) }
    }

    @Test fun `la disposizione dipende solo dallo spazio`() {
        assertEquals(Disposizione.TELEFONO, Disposizione.per(360.dp, 780.dp))
        assertEquals(Disposizione.TELEFONO, Disposizione.per(384.dp, 832.dp))
        assertEquals(Disposizione.TABLET_VERTICALE, Disposizione.per(753.dp, 1205.dp))
        assertEquals(Disposizione.TABLET_ORIZZONTALE, Disposizione.per(1205.dp, 753.dp))
    }
}
