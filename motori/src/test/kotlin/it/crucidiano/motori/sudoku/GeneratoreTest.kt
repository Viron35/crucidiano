package it.crucidiano.motori.sudoku

import it.crucidiano.motori.Livello
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.Parameterized
import java.util.stream.IntStream
import kotlin.random.Random

/** Criteri S1 e S2: 200 sudoku per livello. In caso di errore il messaggio riporta il seme. */
@RunWith(Parameterized::class)
class GeneratoreTest(private val livello: Livello) {

    @Test
    fun duecentoSchemiValidi() {
        val tempi = LongArray(200)
        IntStream.range(0, 200).parallel().forEach { seme ->
            val inizio = System.nanoTime()
            val schema = generaSudoku(livello, Random(seme))!!
            tempi[seme] = (System.nanoTime() - inizio) / 1_000_000
            controlla(schema, "$livello, seme $seme")
        }
        tempi.sort()
        println("TEMPI $livello: mediana ${tempi[100]} ms, 95% ${tempi[190]} ms, massimo ${tempi[199]} ms")
    }

    private fun controlla(schema: SchemaSudoku, dove: String) {
        val date = schema.date.griglia()
        assertEquals("$dove: soluzioni", 1, contaSoluzioni(date.copyOf()))
        for (c in 0..80) assertEquals("$dove: simmetria", date[c] == 0, date[80 - c] == 0)
        for (z in Tavola.zone) assertEquals("$dove: zona", 9, z.map { schema.giusta(it) }.toSet().size)

        val risolutore = Risolutore(date)
        val passi = risolutore.prosegui(livello)
        assertTrue("$dove: non si risolve", risolutore.risolto)
        for (c in 0..80) assertEquals("$dove: soluzione", schema.giusta(c), risolutore.cifra(c))
        for (passo in passi) {
            passo.scrivi?.let { assertEquals("$dove: $passo", schema.giusta(it.casella), it.cifra) }
            for (s in passo.togli) assertNotEquals("$dove: $passo", schema.giusta(s.casella), s.cifra)
        }
        if (livello != Livello.FACILE) {
            val inferiore = Risolutore(date).apply { prosegui(Livello.entries[livello.ordinal - 1]) }
            assertFalse("$dove: basta il livello inferiore", inferiore.risolto)
        }
    }

    @Test
    fun stessoSemeStessoSchema() {
        assertEquals(generaSudoku(livello, Random(7)), generaSudoku(livello, Random(7)))
        assertNotEquals(generaSudoku(livello, Random(7)), generaSudoku(livello, Random(8)))
    }

    @Test
    fun siInterrompe() {
        var controlli = 0
        assertNull(generaSudoku(livello, Random(1)) { ++controlli > 5 })
        assertEquals(6, controlli)
    }

    companion object {
        @JvmStatic
        @Parameterized.Parameters(name = "{0}")
        fun livelli() = Livello.entries - Livello.ESTREMO // solo nel crucipuzzle

        /** Conta fino a 2 per tentativi: non usa il risolutore, così ne controlla il lavoro. */
        private fun contaSoluzioni(griglia: IntArray): Int {
            var scelta = -1
            var meno = 10
            var libere = 0
            for (c in 0..80) if (griglia[c] == 0) {
                var m = 0b1111111110
                for (v in Tavola.vicine[c]) m = m and (1 shl griglia[v]).inv()
                if (m.countOneBits() < meno) { scelta = c; meno = m.countOneBits(); libere = m }
            }
            if (scelta < 0) return 1
            var n = 0
            for (d in 1..9) if (libere and (1 shl d) != 0 && n < 2) {
                griglia[scelta] = d
                n += contaSoluzioni(griglia)
            }
            griglia[scelta] = 0
            return n
        }
    }
}
