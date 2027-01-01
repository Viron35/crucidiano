package it.crucidiano.motori

import org.junit.Assert.assertEquals
import org.junit.Test

class ArchivioTest {
    @Test
    fun restanoSoloLeLettere() {
        assertEquals("PIULA", lettere("Più là"))
        assertEquals("CHIDORMENONPIGLIAPESCI", lettere("Chi dorme non piglia pesci"))
        assertEquals("CEDUESENZATRE", lettere("C’è due senza tre"))
        assertEquals("DVORAK", lettere("Dvořák"))
    }

    @Test
    fun andataERitorno() {
        val archivio = Archivio(
            listOf(
                Voce("cucina", "TÈ", 1, mapOf(Livello.FACILE to listOf("Infuso", "Bevanda delle cinque"), Livello.DIFFICILE to listOf("3 lettere? No, 2", "Si fa in tre")), setOf("Si fa in tre")),
                Voce("", "VIA LATTEA", 3, emptyMap()),
            ),
            listOf(Frase("Chi va piano va sano", "Proverbio")), listOf("ABCD", "EFGH"),
        )
        assertEquals(archivio, Archivio.leggi(archivio.inTesto()))
        assertEquals("VIALATTEA", archivio.voci[1].risposta)
    }
}
