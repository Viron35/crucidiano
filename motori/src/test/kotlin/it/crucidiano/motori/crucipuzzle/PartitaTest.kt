package it.crucidiano.motori.crucipuzzle

import it.crucidiano.motori.Formato
import it.crucidiano.motori.Gioco
import it.crucidiano.motori.Livello
import it.crucidiano.motori.PartitaIlleggibile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class PartitaTest {
    private fun file(nome: String) = javaClass.getResource("/$nome")!!.readText().trim()
    private val testoSchema = file("crucipuzzle-schema-v1.json")
    private val testoStato = file("crucipuzzle-stato-v1.json")
    private fun leggi(schema: String = testoSchema, stato: String = testoStato) =
        Formato.leggi(Gioco.CRUCIPUZZLE, schema, stato) as PartitaCrucipuzzle

    /** 8×8, cucina, difficile. In riga 0 si legge NOCE al contrario, nella prima colonna CHITARRA. */
    private val nuova = leggi(stato = Formato.scrivi(StatoCrucipuzzle()))
    private fun PartitaCrucipuzzle.nomi() = stato.trovate.map { schema.parole[it].testo }

    @Test
    fun siTrovaUnaParolaNeiDueVersi() {
        assertEquals(listOf("NOCE"), nuova.applica(Mossa.Traccia(7, 4)).nomi())
        assertEquals(listOf("NOCE"), nuova.applica(Mossa.Traccia(4, 7)).nomi())
        val due = nuova.applica(Mossa.Traccia(0, 56)).applica(Mossa.Traccia(7, 4))
        assertEquals("nell'ordine in cui si trovano", listOf("CHITARRA", "NOCE"), due.nomi())
        assertEquals("una seconda volta non cambia nulla", due, due.applica(Mossa.Traccia(56, 0)))
    }

    @Test
    fun unaSelezioneSbagliataNonLasciaTraccia() {
        for ((da, a) in listOf(7 to 5, 7 to 3, 0 to 0, 0 to 17, 3 to 59)) assertEquals("$da-$a", nuova, nuova.applica(Mossa.Traccia(da, a)))
    }

    @Test
    fun dueTocchiValgonoUnTrascinamento() {
        val primo = nuova.applica(Mossa.Tocca(7))
        assertEquals(7, primo.stato.prima)
        assertEquals(nuova.applica(Mossa.Traccia(7, 4)), primo.applica(Mossa.Tocca(4)))
        assertEquals("lo stesso tocco lascia la lettera", nuova, primo.applica(Mossa.Tocca(7)))
        assertEquals("un tocco fuori linea ricomincia da lì", 20, primo.applica(Mossa.Tocca(20)).stato.prima)
        assertEquals("in linea ma sbagliata", nuova, primo.applica(Mossa.Tocca(0)))
        assertNull("trascinare annulla il primo tocco", primo.applica(Mossa.Traccia(0, 56)).stato.prima)
    }

    @Test
    fun laPercentualeArrivaACentoSoloConLaChiave() {
        val tutte = nuova.schema.parole.fold(nuova) { p, n -> n.caselle(8).let { p.applica(Mossa.Traccia(it.first(), it.last())) } }
        assertEquals(0, nuova.percentuale)
        assertFalse(nuova.trovateTutte)
        assertTrue(tutte.trovateTutte)
        assertEquals(14 * 100 / 15, tutte.percentuale)
        assertEquals("BAGEL", tutte.schema.rimaste.map { tutte.schema.griglia[it] }.joinToString(""))
    }

    @Test
    fun ilTrattoEsisteSoloInLineaRetta() {
        assertEquals(listOf(9), tratto(8, 9, 9))
        assertEquals(listOf(0, 9, 18), tratto(8, 0, 18))
        assertEquals(listOf(7, 14, 21), tratto(8, 7, 21))
        assertEquals(listOf(17, 16), tratto(8, 17, 16))
        assertNull(tratto(8, 0, 10))
        assertNull("la fine di una riga non continua nella successiva", tratto(8, 7, 8).takeIf { it?.size == 2 })
    }

    /** Il dito parte dal centro di una casella: in ogni direzione, anche con uno scarto, si arriva dove si vuole. */
    @Test
    fun ilTrascinamentoSiAggancia() {
        val lato = 12
        for (da in 0 until lato * lato) for (a in 0 until lato * lato) {
            val passi = (tratto(lato, da, a) ?: continue).size - 1
            for ((sx, sy) in listOf(0f to 0f, 0.3f to 0.1f, -0.3f to 0.2f, 0.1f to -0.3f, -0.2f to -0.3f)) {
                if (passi == 1 && (sx != 0f || sy != 0f)) continue // su due lettere uno scarto può cambiare direzione
                assertEquals("$da-$a $sx $sy", a, aggancia(lato, da, a % lato + 0.5f + sx, a / lato + 0.5f + sy))
            }
        }
        assertEquals("fuori dalla griglia si ferma al bordo", 11, aggancia(lato, 5, 40f, 0.5f))
        assertEquals("anche in diagonale", 135, aggancia(lato, 47, -5f, 15f))
        assertEquals("un tremolio non è un trascinamento", 5, aggancia(lato, 5, 5.8f, 0.2f))
    }

    /** Criterio C9: questi due file sono una partita salvata dalla 0.4.0 e non si modificano mai. */
    @Test
    fun siLeggeLaVersione1() {
        val letta = leggi()
        assertEquals(listOf(Livello.DIFFICILE, 8, "CUCINA"), listOf(letta.livello, letta.lato, letta.tema))
        assertEquals(listOf("VANIGLIA", "CHAI"), letta.nomi())
        assertEquals(49, letta.stato.prima)
        assertEquals(Chiave("BAGEL", "Panino col buco"), letta.schema.chiave)
        assertEquals(testoSchema, letta.schemaInTesto())
        assertEquals(testoStato, letta.statoInTesto())
    }

    @Test
    fun iTestiRovinatiSonoSegnalati() {
        val schemi = listOf(
            "", testoSchema.dropLast(9), testoSchema.replace("\"v\":1", "\"v\":2"), testoSchema.replace("CICBECON", "CICBECOX"),
            testoSchema.replace("BAGEL", "BAGET"), testoSchema.replace("\"lato\":8", "\"lato\":7"),
            testoSchema.replace("\"r\":7,\"c\":7", "\"r\":7,\"c\":3"),
        )
        for (s in schemi) assertThrows(s, PartitaIlleggibile::class.java) { leggi(schema = s) }
        for (s in listOf("{", testoStato.replace("13", "14"), testoStato.replace("49", "64"), testoStato.replace("\"v\":1", "\"v\":9"))) {
            assertThrows(s, PartitaIlleggibile::class.java) { leggi(stato = s) }
        }
    }
}
