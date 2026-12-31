package it.crucidiano.app

import it.crucidiano.app.crociate.Vista
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

/** L'ingrandimento della griglia: 13×13 con caselle da 48 dp invece di 26. */
class VistaTest {
    private val massima = 1.81f
    private fun Vista.dentro() = x >= 0 && y >= 0 && x + aperta <= lato + 0.001f && y + aperta <= lato + 0.001f
    private fun Vista.vede(casella: Int) =
        casella % lato >= x - 0.001f && casella % lato + 1 <= x + aperta + 0.001f && casella / lato >= y - 0.001f && casella / lato + 1 <= y + aperta + 0.001f

    @Test fun `ingrandendo resta fermo il punto sotto le dita`() {
        val prima = Vista(13)
        val dopo = prima.muovi(1.5f, 0.4f, 0.6f, 0f, 0f, massima)
        assertEquals(1.5f, dopo.scala, 0f)
        assertEquals(0.4f * 13, dopo.x + 0.4f * dopo.aperta, 0.001f)
        assertEquals(0.6f * 13, dopo.y + 0.6f * dopo.aperta, 0.001f)
        assertEquals(massima, dopo.muovi(9f, 0.5f, 0.5f, 0f, 0f, massima).scala, 0f)
        assertEquals(prima, dopo.muovi(0.1f, 0.5f, 0.5f, 0f, 0f, massima))
        assertEquals("intera non si sposta", prima, prima.muovi(1f, 0.5f, 0.5f, 0.3f, -0.3f, massima))
    }

    @Test fun `trascinando la griglia segue il dito e non esce dai bordi`() {
        val prima = Vista(13, 1.5f, 2f, 2f)
        assertEquals(2f - 0.1f * prima.aperta, prima.muovi(1f, 0.5f, 0.5f, 0.1f, 0f, massima).x, 0.001f)
        assertEquals(0f, prima.muovi(1f, 0.5f, 0.5f, 1f, 1f, massima).x, 0f)
        assertEquals(13f, prima.muovi(1f, 0.5f, 0.5f, -1f, -1f, massima).let { it.y + it.aperta }, 0.001f)
    }

    @Test fun `la vista segue la parola corrente e si sposta solo se serve`() {
        val caso = Random(1)
        repeat(5_000) {
            val vista = Vista(13).muovi(1 + caso.nextFloat(), caso.nextFloat(), caso.nextFloat(), 0f, 0f, massima)
            val lunga = caso.nextInt(2, 14)
            val inizio = caso.nextInt(0, 14 - lunga)
            val fila = caso.nextInt(13)
            val orizzontale = it % 2 == 0
            val caselle = List(lunga) { i -> if (orizzontale) fila * 13 + inizio + i else (inizio + i) * 13 + fila }
            val corrente = caselle.random(caso)
            val dopo = vista.segui(caselle, corrente)
            assertTrue("$dopo", dopo.dentro())
            assertTrue("$corrente in $dopo", dopo.vede(corrente))
            if (lunga <= vista.aperta) assertTrue("$caselle in $dopo", caselle.all { c -> dopo.vede(c) })
            if (caselle.all { c -> vista.vede(c) }) assertEquals(vista.x, dopo.x, 0.001f)
            assertEquals("dopo è ferma", dopo.x, dopo.segui(caselle, corrente).x, 0.001f)
        }
    }

    @Test fun `si tocca la casella che si vede`() {
        assertEquals(0, Vista(13).casella(0f, 0f))
        assertEquals(168, Vista(13).casella(1f, 1f))
        val vista = Vista(13, 13 / 7f, 3f, 5f)
        assertEquals(5 * 13 + 3, vista.casella(0.01f, 0.01f))
        assertEquals(8 * 13 + 6, vista.casella(0.5f, 0.5f))
        for (c in listOf(0, 90, 168)) assertTrue(Vista(13).ingrandita(massima, listOf(c), c).run { dentro() && vede(c) && scala == massima })
    }

    @Test fun `l'animazione finisce esattamente dove deve`() {
        val (a, b) = Vista(13) to Vista(13, massima, 2.3f, 5.1f)
        assertEquals(b, a.verso(b, 1f)); assertEquals(a, a.verso(b, 0f)); assertTrue(b.verso(a, 1f).intera)
    }
}
