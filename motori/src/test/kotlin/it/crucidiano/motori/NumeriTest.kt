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

    @Test
    fun durate() {
        val attese = mapOf(
            0L to "0 secondi", 1L to "1 secondo", 60L to "1 minuto", 61L to "1 minuto e 1 secondo",
            751L to "12 minuti e 31 secondi", 3600L to "1 ora", 3905L to "1 ora e 5 minuti", 7260L to "2 ore e 1 minuto",
        )
        attese.forEach { (secondi, testo) -> assertEquals(testo, durata(secondi * 1000 + 999)) }
    }

    @Test
    fun cronometro() {
        val attesi = mapOf(5L to "0:05", 751L to "12:31", 3909L to "1:05:09")
        attesi.forEach { (secondi, testo) -> assertEquals(testo, orologio(secondi * 1000)) }
    }
}
