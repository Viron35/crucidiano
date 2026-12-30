package it.crucidiano.motori

import org.junit.Assert.assertEquals
import org.junit.Test

class NumeriTest {
    @Test
    fun comeSiScrivono() {
        val attesi = mapOf(
            0 to "zero", 1 to "uno", 3 to "tre", 17 to "diciassette", 20 to "venti", 21 to "ventuno", 23 to "ventitré",
            28 to "ventotto", 30 to "trenta", 31 to "trentuno", 33 to "trentatré", 45 to "quarantacinque", 58 to "cinquantotto",
        )
        attesi.forEach { (n, testo) -> assertEquals(testo, inLettere(n)) }
    }
}
