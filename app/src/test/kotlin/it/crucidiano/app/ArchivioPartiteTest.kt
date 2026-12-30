package it.crucidiano.app

import android.content.Context
import android.database.sqlite.SQLiteFullException
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import it.crucidiano.app.dati.ArchivioPartite
import it.crucidiano.app.dati.BaseDati
import it.crucidiano.app.dati.Creazione
import it.crucidiano.app.dati.Esito
import it.crucidiano.app.dati.PartiteDao
import it.crucidiano.app.dati.Progresso
import it.crucidiano.app.dati.partita
import it.crucidiano.motori.Gioco
import it.crucidiano.motori.Livello
import it.crucidiano.motori.crucipuzzle.PartitaCrucipuzzle
import it.crucidiano.motori.crucipuzzle.Tema
import it.crucidiano.motori.crucipuzzle.generaCrucipuzzle
import it.crucidiano.motori.sudoku.Mossa
import it.crucidiano.motori.sudoku.PartitaSudoku
import it.crucidiano.motori.sudoku.StatoSudoku
import it.crucidiano.motori.sudoku.generaSudoku
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.random.Random
import it.crucidiano.motori.crucipuzzle.Mossa as MossaCrucipuzzle

@RunWith(RobolectricTestRunner::class)
class ArchivioPartiteTest {
    private val contesto = ApplicationProvider.getApplicationContext<Context>()
    private var ora = 1_000L
    private var base = apri()
    private val lavori = Job()
    private var archivio = archivio(base.partite())

    private fun apri() = Room.databaseBuilder(contesto, BaseDati::class.java, "prova.db").build()
    private fun archivio(dao: PartiteDao) = ArchivioPartite(dao, CoroutineScope(lavori + Dispatchers.IO)) { ora++ }
    private fun finisciLavori() = runBlocking { lavori.children.toList().joinAll() }
    private fun nuova(seme: Int = 1) = PartitaSudoku(generaSudoku(Livello.FACILE, Random(seme))!!)
    private fun crea(seme: Int = 1) = runBlocking { (archivio.crea(nuova(seme)) as Creazione.Riuscita).id }
    private fun aperte() = runBlocking { archivio.aperte.first() }

    private val mosse = nuova().let { p ->
        val libera = (0..80).first { !p.data(it) }
        listOf(Mossa.Seleziona(libera), Mossa.CambiaMatita, Mossa.Cifra(2), Mossa.Cifra(6), Mossa.CambiaMatita, Mossa.Cifra(9), Mossa.Annulla)
    }

    @After fun chiudi() { finisciLavori(); base.close() }

    /** Criterio C2: salvata mossa per mossa, riaperta da un'altra base dati sullo stesso file. */
    @Test fun `dopo la chiusura restano note, annullamenti, selezione e tempo`() {
        val id = crea()
        var partita = nuova()
        mosse.forEachIndexed { i, m -> partita = partita.applica(m); archivio.salva(id, partita, 1000L * i) }
        finisciLavori()
        base.close()

        base = apri()
        archivio = archivio(base.partite())
        val riletta = runBlocking { archivio.leggi(id)!! }
        assertEquals(partita, riletta.partita())
        assertEquals(6000L, riletta.tempo)
        assertTrue(partita.stato.annulla.isNotEmpty() && partita.stato.ripeti.isNotEmpty())
    }

    /** Criterio C4. */
    @Test fun `la sesta partita viene rifiutata e le altre restano intatte`() {
        repeat(5) { crea(it) }
        val prima = aperte()
        assertEquals(5, prima.size)
        assertEquals(Creazione.Troppe, runBlocking { archivio.crea(nuova(9)) })
        assertEquals(prima, aperte())
        runBlocking { archivio.chiudi(prima[2].id) }
        assertEquals(prima - prima[2], aperte())
        crea(9)
        assertEquals(5, aperte().size)
        assertTrue("ogni gioco ha le sue cinque", runBlocking { archivio.crea(crucipuzzle) } is Creazione.Riuscita)
        assertEquals(6, aperte().size)
    }

    private val crucipuzzle by lazy {
        val app = ApplicationProvider.getApplicationContext<CrucidianoApp>()
        PartitaCrucipuzzle(generaCrucipuzzle(runBlocking { app.parole.await() }, Tema.ARTE, 10, Livello.MEDIO, Random(1))!!)
    }

    @Test fun `un crucipuzzle si riapre com'era, e il registro ne conosce la misura`() {
        val id = runBlocking { (archivio.crea(crucipuzzle) as Creazione.Riuscita).id }
        val parola = crucipuzzle.schema.parole[3].caselle(10)
        val giocata = crucipuzzle.applica(MossaCrucipuzzle.Traccia(parola.first(), parola.last())).applica(MossaCrucipuzzle.Tocca(5))
        assertEquals(setOf(3), giocata.stato.trovate)
        archivio.salva(id, giocata, 7000)
        finisciLavori()
        assertEquals(giocata, aperte().single().partita)
        archivio.concludi(runBlocking { archivio.leggi(id)!! }, giocata, 8000, Esito.CHIUSA)
        finisciLavori()
        val registro = runBlocking { base.partite().conclusioni() }.single()
        assertEquals(listOf(Gioco.CRUCIPUZZLE, "10"), listOf(registro.gioco, registro.formato))
    }

    @Test fun `l'ultima usata sta in cima all'elenco`() {
        val (a, b) = listOf(crea(1), crea(2))
        assertEquals(listOf(b, a), aperte().map { it.id })
        archivio.salva(a, nuova(1), 0)
        finisciLavori()
        assertEquals(listOf(a, b), aperte().map { it.id })
    }

    @Test fun `una partita finita passa nel registro e non torna aperta`() {
        val id = crea()
        val salvata = runBlocking { archivio.leggi(id)!! }
        val partita = nuova().copy(stato = StatoSudoku(aiuti = 2))
        archivio.concludi(salvata, partita, 5000, Esito.FINITA)
        archivio.salva(id, partita, 6000) // un salvataggio arrivato tardi
        finisciLavori()
        assertTrue(aperte().isEmpty())
        assertNull(runBlocking { archivio.leggi(id) })
        val registro = runBlocking { base.partite().conclusioni() }.single()
        assertEquals(listOf(id, Esito.FINITA, 5000L, 2), listOf(registro.id, registro.esito, registro.tempo, registro.aiuti))
    }

    @Test fun `chiusa dall'elenco - il registro dice chiusa`() {
        val id = crea()
        runBlocking { archivio.chiudi(id) }
        assertEquals(Esito.CHIUSA, runBlocking { base.partite().conclusioni() }.single().esito)
    }

    @Test fun `una partita rovinata viene segnalata e le altre si aprono`() {
        val (buona, rovinata) = listOf(crea(1), crea(2))
        runBlocking { base.partite().aggiorna(Progresso(rovinata, "{rotto", 0, 0, 0, ora++)) }
        val elenco = aperte().associateBy { it.id }
        assertNotNull(elenco.getValue(buona).partita)
        assertNull(elenco.getValue(rovinata).partita)
        assertEquals("{rotto", runBlocking { archivio.leggi(rovinata)!! }.stato)
    }

    @Test fun `a memoria piena avvisa, non perde lo stato e ritenta`() {
        val id = crea()
        var piena = true
        val dao = object : PartiteDao by base.partite() {
            override suspend fun aggiorna(progresso: Progresso) {
                if (piena) throw SQLiteFullException()
                base.partite().aggiorna(progresso)
            }
        }
        archivio = archivio(dao)
        val partita = mosse.fold(nuova()) { p, m -> p.applica(m) }
        archivio.salva(id, partita, 3000)
        finisciLavori()
        assertTrue(archivio.fallito.value)
        assertEquals("lo stato in coda vale anche se non è scritto", partita, runBlocking { archivio.leggi(id)!! }.partita())

        piena = false
        archivio.salva(id, partita.applica(Mossa.Annulla), 4000)
        finisciLavori()
        assertEquals(false, archivio.fallito.value)
        assertEquals(4000L, runBlocking { base.partite().leggi(id)!! }.tempo)
    }
}
