package it.crucidiano.motori

import it.crucidiano.motori.sudoku.Mossa
import it.crucidiano.motori.sudoku.PartitaSudoku
import it.crucidiano.motori.sudoku.SchemaSudoku
import it.crucidiano.motori.sudoku.generaSudoku
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import kotlin.random.Random

class FormatoTest {
    private fun file(nome: String) = javaClass.getResource("/$nome")!!.readText().trim()

    private val partita = PartitaSudoku(generaSudoku(Livello.FACILE, Random(3))!!).let { nuova ->
        val libera = (0..80).first { !nuova.data(it) }
        listOf(
            Mossa.CambiaMatita, Mossa.RiempiNote, Mossa.CambiaMatita, Mossa.Seleziona(libera), Mossa.Cifra(3),
            Mossa.Cifra(4), Mossa.Annulla, Mossa.CambiaMatita,
        ).fold(nuova) { p, m -> p.applica(m) }
    }

    @Test
    fun andataERitorno() {
        assertEquals(partita.schema, Formato.leggiSchemaSudoku(Formato.scrivi(partita.schema)))
        assertEquals(partita.stato, Formato.leggiStatoSudoku(Formato.scrivi(partita.stato)))
    }

    /** Criterio C9: questi due file sono partite salvate dalla 0.2.0 e non si modificano mai. */
    @Test
    fun siLeggeLaVersione1() {
        val letta = PartitaSudoku(
            Formato.leggiSchemaSudoku(file("sudoku-schema-v1.json")), Formato.leggiStatoSudoku(file("sudoku-stato-v1.json")),
        )
        assertEquals(Livello.FACILE, letta.schema.livello)
        assertEquals(listOf(5, 4, 3, 0), (0..3).map { letta.cifra(it) })
        assertEquals(listOf(8, 9), letta.note(4))
        assertEquals(2, letta.stato.selezione)
        assertEquals(true, letta.stato.matita)
        assertEquals(listOf(2, 1), listOf(letta.stato.annulla.size, letta.stato.ripeti.size))
        assertEquals(4, letta.applica(Mossa.Ripeti).cifra(2))
    }

    @Test
    fun iTestiRovinatiSonoSegnalati() {
        val schema = Formato.scrivi(partita.schema)
        val rovinati = listOf(
            "", "{", schema.dropLast(20), schema.replace("\"v\":1", "\"v\":99"), schema.replace("sudoku", "scacchi"),
            schema.replace(partita.schema.soluzione, partita.schema.soluzione.reversed()),
        )
        for (testo in rovinati) {
            assertThrows(testo, PartitaIlleggibile::class.java) { Formato.leggiSchemaSudoku(testo) }
        }
        val stato = Formato.scrivi(partita.stato)
        for (testo in listOf(stato.replace("\"selezione\":2", "\"selezione\":81"), stato.replace("\"c\":2", "\"c\":-1"), """{"v":1,"caselle":[1]}""")) {
            assertThrows(testo, PartitaIlleggibile::class.java) { Formato.leggiStatoSudoku(testo) }
        }
    }

    @Test
    fun loSchemaHaIlFormatoDellaSpecifica() {
        val s = SchemaSudoku(livello = Livello.MEDIO, date = "." + "1".repeat(80), soluzione = "1".repeat(81))
        assertEquals(
            """{"v":1,"gioco":"sudoku","livello":"MEDIO","date":"${s.date}","soluzione":"${s.soluzione}"}""",
            Formato.scrivi(s),
        )
    }
}
