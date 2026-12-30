package it.crucidiano.app

import androidx.test.core.app.ApplicationProvider
import it.crucidiano.app.crucipuzzle.CrucipuzzleViewModel
import it.crucidiano.app.crucipuzzle.SceltaCrucipuzzle
import it.crucidiano.app.crucipuzzle.nuovoCrucipuzzle
import it.crucidiano.app.dati.Creazione
import it.crucidiano.app.dati.Esito
import it.crucidiano.app.dati.partita
import it.crucidiano.app.partita.StatoPartita
import it.crucidiano.app.partita.Vibrazione
import it.crucidiano.motori.Livello
import it.crucidiano.motori.crucipuzzle.Mossa
import it.crucidiano.motori.crucipuzzle.PartitaCrucipuzzle
import it.crucidiano.motori.crucipuzzle.Tema
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class CrucipuzzleViewModelTest : ConArchivio() {
    private val parole = ApplicationProvider.getApplicationContext<CrucidianoApp>().parole

    private fun crea(scelta: SceltaCrucipuzzle): String {
        val modello = nuovoCrucipuzzle(scelta, archivio, impostazioni, parole::await)
        aspetta("schema creato") { modello.stato.value.esito != null }
        return (modello.stato.value.esito as Creazione.Riuscita).id
    }

    private fun partita(id: String) = runBlocking { archivio.leggi(id)!! }.partita() as PartitaCrucipuzzle

    @Test fun `si gioca, si salva da solo e la soluzione chiude la partita`() {
        val id = crea(SceltaCrucipuzzle(Tema.MUSICA, 8, Livello.DIFFICILE))
        val modello = CrucipuzzleViewModel(id, archivio) { 0 }
        @Suppress("UNCHECKED_CAST")
        fun aperta() = modello.stato.value as StatoPartita.Aperta<PartitaCrucipuzzle>
        aspetta("partita aperta") { modello.stato.value is StatoPartita.Aperta<*> }
        assertEquals(listOf(Tema.MUSICA, 8), aperta().partita.schema.run { listOf(tema, lato) })

        fun sentita() = modello.vibrazioni.tryReceive().getOrNull()
        for (n in aperta().partita.schema.parole) {
            val caselle = n.caselle(8)
            modello.gioca(Mossa.Tocca(caselle.last())); assertNull(sentita())
            modello.gioca(Mossa.Tocca(caselle.first())); assertEquals(Vibrazione.TROVATA, sentita())
        }
        assertTrue(aperta().partita.trovateTutte)
        assertNull("resta aperta: manca la chiave", aperta().fine)
        aspetta("salvataggio") { partita(id) == aperta().partita }

        modello.mostraSoluzione()
        assertEquals(Esito.CHIUSA, aperta().fine!!.esito)
        aspetta("registro") { runBlocking { base.partite().conclusioni() }.singleOrNull()?.formato == "8" }
    }

    @Test fun `ricorda le scelte, i tempi e le chiavi uscite`() {
        val scelta = SceltaCrucipuzzle(null, 12, Livello.MEDIO)
        val temi = (1..5).map { partita(crea(scelta)).schema }
        assertTrue("a sorpresa non è mai misto", temi.none { it.tema == Tema.MISTO })
        assertEquals(scelta, runBlocking { impostazioni.ultimoCrucipuzzle.first() })
        assertEquals(temi.map { it.chiave.testo }.toSet(), runBlocking { impostazioni.chiaviRecenti.first() })
        assertEquals(listOf(12, 12), runBlocking { impostazioni.creazioniCrucipuzzle.first() }.take(2).map { it.lato })

        val successivo = nuovoCrucipuzzle(null, archivio, impostazioni, parole::await)
        aspetta("scelte ritrovate") { successivo.stato.value.scelta == scelta }
        successivo.inizia()
        aspetta("la sesta non parte") { successivo.stato.value.esito == Creazione.Troppe }
    }

    @Test fun `la prima volta propone il piu semplice`() {
        val modello = nuovoCrucipuzzle(null, archivio, impostazioni, parole::await)
        aspetta("proposta") { modello.stato.value.scelta == SceltaCrucipuzzle(Tema.MISTO, 8, Livello.FACILE) }
    }
}
