package it.crucidiano.motori

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CronometroTest {
    private val minuto = 60_000L

    @Test
    fun contaSoloDaRiprendiAFerma() {
        val c = Cronometro(minuto).riprendi(1_000_000).ferma(1_010_000)
        assertEquals(minuto + 10_000, c.tempo(9_999_999))
    }

    @Test
    fun riprendereDueVolteNonContaDoppio() =
        assertEquals(3000L, Cronometro().riprendi(1000).riprendi(2000).tempo(4000))

    @Test
    fun siFermaDopoCinqueMinutiSenzaTocchi() {
        val c = Cronometro().riprendi(0).tocco(minuto)
        assertTrue(c.scorre(5 * minuto))
        assertFalse(c.scorre(6 * minuto))
        assertEquals(6 * minuto, c.tempo(60 * minuto))
    }

    @Test
    fun ilToccoDopoLaPausaRiparteDaAdesso() {
        val c = Cronometro().riprendi(0).tocco(60 * minuto)
        assertEquals(5 * minuto, c.tempo(60 * minuto))
        assertEquals(7 * minuto, c.tempo(62 * minuto))
    }

    @Test
    fun ilToccoDaFermoNonLoFaPartire() = assertEquals(0L, Cronometro().tocco(minuto).tempo(3 * minuto))
}
