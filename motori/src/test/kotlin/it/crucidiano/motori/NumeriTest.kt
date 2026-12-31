package it.crucidiano.motori

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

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

    @Test
    fun percentuali() {
        assertEquals(listOf("al 7", "all’8", "all’11", "al 18", "all’80", "all’89", "al 90"), listOf(7, 8, 11, 18, 80, 89, 90).map(::alla))
    }

    @Test
    fun giorni() {
        val oggi = LocalDate.of(2027, 1, 1)
        val attesi = mapOf(
            0L to "Oggi", 1L to "Ieri", 2L to "Mercoledì 30 dicembre 2026", 200L to "Lunedì 15 giugno 2026",
        )
        attesi.forEach { (fa, testo) -> assertEquals(testo, giorno(oggi.minusDays(fa), oggi)) }
        assertEquals("Venerdì 1 gennaio", giorno(oggi, oggi.plusDays(9)))
    }
}
