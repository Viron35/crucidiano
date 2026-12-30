package it.crucidiano.app

import it.crucidiano.app.dati.Creazione
import it.crucidiano.app.dati.Esito
import it.crucidiano.app.dati.partita
import it.crucidiano.app.partita.StatoPartita
import it.crucidiano.app.partita.Vibrazione
import it.crucidiano.app.sudoku.SudokuViewModel
import it.crucidiano.app.sudoku.nuovoSudoku
import it.crucidiano.motori.Livello
import it.crucidiano.motori.sudoku.Mossa
import it.crucidiano.motori.sudoku.PartitaSudoku
import it.crucidiano.motori.sudoku.Tavola
import it.crucidiano.motori.sudoku.generaSudoku
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import android.os.Looper
import java.time.Duration
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.random.Random

@RunWith(RobolectricTestRunner::class)
class SudokuViewModelTest : ConArchivio() {
    private val schema = generaSudoku(Livello.FACILE, Random(1))!!
    private var ora = 0L

    private fun apri(): Pair<String, SudokuViewModel> {
        val id = runBlocking { (archivio.crea(PartitaSudoku(schema)) as Creazione.Riuscita).id }
        return id to riapri(id)
    }

    private fun riapri(id: String) = SudokuViewModel(id, archivio) { ora }.also { m ->
        aspetta("partita aperta") { m.stato.value is StatoPartita.Aperta<*> }
        m.riprendi()
    }

    private val SudokuViewModel.aperta get() = stato.value as StatoPartita.Aperta<PartitaSudoku>
    private val libere = (0..80).filter { schema.data(it) == 0 }

    @Test fun `si gioca fino alla fine e il tempo giusto va nel registro`() {
        val (id, modello) = apri()
        for (c in libere) {
            ora += 1000
            modello.tocco()
            modello.gioca(Mossa.Seleziona(c)); modello.gioca(Mossa.Cifra(schema.giusta(c)))
        }
        assertEquals(Esito.FINITA, modello.aperta.fine!!.esito)
        val finita = modello.aperta
        ora += 60_000
        modello.gioca(Mossa.Annulla); modello.gioca(Mossa.Cancella); modello.riprendi(); modello.ferma()
        assertEquals("dopo la fine non cambia più nulla", finita, modello.aperta)
        aspetta("registro") { runBlocking { base.partite().conclusioni() }.isNotEmpty() }
        val registro = runBlocking { base.partite().conclusioni() }.single()
        assertEquals(listOf(id, Esito.FINITA, 1000L * libere.size), listOf(registro.id, registro.esito, registro.tempo))
        assertTrue(runBlocking { base.partite().aperte().first() }.isEmpty())
    }

    @Test fun `il tempo si ferma in secondo piano e riprende dopo la riapertura`() {
        val (id, modello) = apri()
        ora = 10_000; modello.ferma()
        ora = 500_000; modello.riprendi()
        ora = 505_000; modello.ferma()
        aspetta("salvataggio") { runBlocking { archivio.leggi(id)!!.tempo } == 15_000L }
        ora = 900_000
        val dopo = riapri(id)
        ora = 901_000
        assertEquals(16_000L, dopo.tempo())
    }

    @Test fun `cinque minuti senza tocchi fermano il tempo e lasciano spegnere lo schermo`() {
        val (_, modello) = apri()
        assertTrue(modello.attivo.value)
        ora = 20 * 60_000
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMinutes(5).plusSeconds(1))
        assertFalse(modello.attivo.value)
        assertEquals(5 * 60_000L, modello.tempo())
        modello.tocco()
        assertTrue(modello.attivo.value)
        ora += 2000
        assertEquals(5 * 60_000L + 2000, modello.tempo())
    }

    @Test fun `mostra soluzione chiude la partita`() {
        val (_, modello) = apri()
        modello.mostraSoluzione()
        assertEquals(Esito.CHIUSA, modello.aperta.fine!!.esito)
        aspetta("registro") { runBlocking { base.partite().conclusioni() }.singleOrNull()?.esito == Esito.CHIUSA }
    }

    @Test fun `ogni mossa si salva senza uscire dalla partita`() {
        val (id, modello) = apri()
        modello.gioca(Mossa.Seleziona(libere[0])); modello.gioca(Mossa.Cifra(4))
        aspetta("salvataggio") { runBlocking { base.partite().leggi(id)!! }.partita() == modello.aperta.partita }
    }

    @Test fun `vibra per un conflitto e alla fine, non per il resto`() {
        val (_, modello) = apri()
        fun sentita() = modello.vibrazioni.tryReceive().getOrNull()
        val libera = libere.first()
        val doppia = Tavola.vicine[libera].map { schema.data(it) }.first { it != 0 }
        modello.gioca(Mossa.Seleziona(libera)); assertNull(sentita())
        modello.gioca(Mossa.Cifra(doppia)); assertEquals(Vibrazione.CONFLITTO, sentita())
        modello.gioca(Mossa.Seleziona(libere[1])); assertNull("il conflitto di prima non si ripete", sentita())
        modello.gioca(Mossa.Annulla); modello.gioca(Mossa.Ripeti); assertNull(sentita())
        modello.gioca(Mossa.Tieni(schema.giusta(libera))); modello.gioca(Mossa.Seleziona(libera)); assertNull(sentita())
        modello.gioca(Mossa.Tieni(schema.giusta(libera)))
        for (c in libere.drop(1)) { modello.gioca(Mossa.Seleziona(c)); modello.gioca(Mossa.Cifra(schema.giusta(c))) }
        assertEquals(Vibrazione.FINE, sentita())
    }

    @Test fun `una partita risolta con i soli aiuti li porta tutti nel registro`() {
        val (_, modello) = apri()
        while (modello.aperta.fine == null) {
            modello.gioca(Mossa.ChiediAiuto); modello.gioca(Mossa.AvanzaAiuto); modello.gioca(Mossa.AvanzaAiuto)
        }
        assertEquals(libere.size, modello.aperta.fine!!.aiuti)
        assertNull("alla fine il pannello non resta aperto", modello.aperta.partita.stato.aiuto)
        aspetta("registro") { runBlocking { base.partite().conclusioni() }.singleOrNull()?.aiuti == libere.size }
    }

    /** Criterio C10: uno schema che non arriva mai si può interrompere, e non lascia nulla. */
    @Test fun `la creazione gira in disparte e si annulla`() {
        val avviato = AtomicBoolean()
        val fermato = AtomicBoolean()
        val modello = nuovoSudoku(null, archivio, impostazioni, genera = { _, _, interrotto ->
            avviato.set(true)
            while (!interrotto()) Thread.sleep(1)
            fermato.set(true); null
        })
        aspetta("livello letto") { modello.stato.value.scelta != null }
        modello.scegli(Livello.ESPERTO)
        modello.inizia() // se girasse qui, il test non andrebbe più avanti
        assertTrue(modello.stato.value.inCorso)
        aspetta("generatore avviato") { avviato.get() }
        modello.annulla()
        assertFalse(modello.stato.value.inCorso)
        assertEquals(Livello.ESPERTO, modello.stato.value.scelta)
        aspetta("generatore fermato") { fermato.get() }
        assertTrue(runBlocking { base.partite().aperte().first() }.isEmpty())
    }

    @Test fun `ricorda l'ultimo livello e il tempo di creazione`() {
        val modello = nuovoSudoku(null, archivio, impostazioni)
        aspetta("livello letto") { modello.stato.value.scelta == Livello.FACILE }
        modello.scegli(Livello.DIFFICILE)
        modello.inizia()
        aspetta("partita creata") { modello.stato.value.esito is Creazione.Riuscita }
        assertEquals(Livello.DIFFICILE, runBlocking { impostazioni.livelloSudoku.first() })
        assertEquals(Livello.DIFFICILE, runBlocking { impostazioni.creazioniSudoku.first() }.single().livello)
        val successivo = nuovoSudoku(null, archivio, impostazioni)
        aspetta("livello preselezionato") { successivo.stato.value.scelta == Livello.DIFFICILE }
    }
}
