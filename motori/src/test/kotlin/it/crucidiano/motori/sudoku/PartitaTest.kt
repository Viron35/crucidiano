package it.crucidiano.motori.sudoku

import it.crucidiano.motori.Livello
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class PartitaTest {
    private val iniziale = PartitaSudoku(generaSudoku(Livello.MEDIO, Random(1))!!)
    private val libere = (0..80).filter { !iniziale.data(it) }
    private val data = (0..80).first { iniziale.data(it) }

    private fun PartitaSudoku.fai(vararg mosse: Mossa) = mosse.fold(this) { p, m -> p.applica(m) }
    private fun scrivi(casella: Int, cifra: Int) = arrayOf(Mossa.Seleziona(casella), Mossa.Cifra(cifra))

    /** Due caselle libere che si vedono. */
    private val coppia = libere.firstNotNullOf { a -> libere.firstOrNull { Tavola.siVedono(a, it) }?.let { a to it } }

    @Test
    fun leCaselleDateNonCambiano() {
        val prima = iniziale.fai(Mossa.Seleziona(data))
        for (m in listOf(Mossa.Cifra(5), Mossa.Cancella)) assertSame(prima.stato, prima.applica(m).stato)
        val aMatita = prima.fai(Mossa.CambiaMatita)
        assertSame(aMatita.stato, aMatita.applica(Mossa.Cifra(5)).stato)
    }

    @Test
    fun senzaCasellaSelezionataNonSuccedeNulla() =
        assertEquals(iniziale, iniziale.fai(Mossa.Cifra(3), Mossa.Cancella, Mossa.Annulla, Mossa.Ripeti))

    @Test
    fun laPennaToglieLeNoteEAnnullaLeRipristina() {
        val (a, b) = coppia
        val note = iniziale.fai(
            Mossa.CambiaMatita, *scrivi(a, 4), Mossa.Cifra(7), *scrivi(b, 4), Mossa.Cifra(9), Mossa.CambiaMatita,
        )
        assertEquals(listOf(4, 7), note.note(a))
        assertEquals(listOf(4, 9), note.note(b))

        val scritta = note.fai(*scrivi(a, 4))
        assertEquals(4, scritta.cifra(a))
        assertEquals(emptyList<Int>(), scritta.note(a))
        assertEquals(listOf(9), scritta.note(b))

        val annullata = scritta.applica(Mossa.Annulla)
        assertEquals(note.stato.caselle, annullata.stato.caselle)
        assertEquals(scritta.stato, annullata.applica(Mossa.Ripeti).stato)
    }

    @Test
    fun laMatitaNonCopreUnaCifraAPenna() {
        val scritta = iniziale.fai(*scrivi(libere[0], 4), Mossa.CambiaMatita)
        assertEquals(scritta, scritta.applica(Mossa.Cifra(8)))
    }

    @Test
    fun laStessaNotaDueVolteSparisce() {
        val p = iniziale.fai(Mossa.CambiaMatita, *scrivi(libere[0], 4), Mossa.Cifra(4))
        assertEquals(emptyList<Int>(), p.note(libere[0]))
    }

    @Test
    fun riempiLeNoteScriveICandidatiESiAnnullaInUnaVolta() {
        val piena = iniziale.applica(Mossa.RiempiNote)
        val risolutore = Risolutore(iniziale.schema.date.griglia())
        for (c in 0..80) assertEquals("casella $c", risolutore.candidati(c), piena.note(c))
        assertEquals(1, piena.stato.annulla.size)
        assertEquals(iniziale.stato.caselle, piena.applica(Mossa.Annulla).stato.caselle)
    }

    @Test
    fun conflittiSuEntrambeLeCaselle() {
        assertTrue(iniziale.conflitti.isEmpty())
        val (a, b) = coppia
        val cifra = (1..9).first { d -> (Tavola.vicine[a] + Tavola.vicine[b]).none { iniziale.cifra(it) == d } }
        val p = iniziale.fai(*scrivi(a, cifra), *scrivi(b, cifra))
        assertEquals(setOf(a, b), p.conflitti)
        assertTrue(p.applica(Mossa.Cancella).conflitti.isEmpty())
    }

    @Test
    fun unConflittoSegnaAncheLaCasellaData() {
        val casella = Tavola.vicine[data].first { !iniziale.data(it) }
        assertTrue(iniziale.fai(*scrivi(casella, iniziale.cifra(data))).conflitti.containsAll(setOf(data, casella)))
    }

    @Test
    fun cifreMancantiMaiSottoZero() {
        val p = libere.fold(iniziale) { p, c -> p.fai(*scrivi(c, 5)) }
        assertEquals(0, p.mancanti(5))
        assertEquals(9 - iniziale.schema.date.count { it == '1' }, p.mancanti(1))
    }

    @Test
    fun finisceSoloConLaSoluzioneGiusta() {
        val quasi = libere.dropLast(1).fold(iniziale) { p, c -> p.fai(*scrivi(c, p.schema.giusta(c))) }
        val ultima = libere.last()
        assertFalse(quasi.risolta)
        assertEquals(1, quasi.vuote)
        assertTrue(quasi.percentuale < 100)

        val sbagliata = quasi.fai(*scrivi(ultima, quasi.schema.giusta(ultima) % 9 + 1))
        assertEquals(0, sbagliata.vuote)
        assertFalse(sbagliata.risolta)

        val giusta = quasi.fai(*scrivi(ultima, quasi.schema.giusta(ultima)))
        assertTrue(giusta.risolta)
        assertEquals(100, giusta.percentuale)
    }

    /** Criterio C5, su partite a caso con tutti i tipi di mossa. */
    @Test
    fun annullareERipetereTutto() {
        repeat(50) { seme ->
            val caso = Random(seme)
            val finale = (1..300).fold(iniziale) { p, _ ->
                p.applica(
                    when (caso.nextInt(12)) {
                        in 0..3 -> Mossa.Seleziona(caso.nextInt(81))
                        in 4..7 -> Mossa.Cifra(caso.nextInt(1, 10))
                        8 -> Mossa.Cancella
                        9 -> Mossa.CambiaMatita
                        10 -> Mossa.Annulla
                        else -> if (caso.nextInt(10) == 0) Mossa.RiempiNote else Mossa.Ripeti
                    },
                )
            }
            val inizio = generateSequence(finale) { it.applica(Mossa.Annulla) }.first { it.stato.annulla.isEmpty() }
            assertEquals("seme $seme", iniziale.stato.caselle, inizio.stato.caselle)
            var fine = inizio
            repeat(finale.stato.annulla.size) { fine = fine.applica(Mossa.Ripeti) }
            assertEquals("seme $seme", finale.stato.caselle, fine.stato.caselle)
            assertEquals("seme $seme", finale.stato.annulla, fine.stato.annulla)
        }
    }

    @Test
    fun unaMossaNuovaCancellaIRipeti() {
        val p = iniziale.fai(*scrivi(libere[0], 4), Mossa.Annulla, Mossa.Cifra(6))
        assertTrue(p.stato.ripeti.isEmpty())
    }
}
