package it.crucidiano.app

import androidx.test.core.app.ApplicationProvider
import it.crucidiano.app.crucipuzzle.CrucipuzzleViewModel
import it.crucidiano.app.crucipuzzle.SceltaCrucipuzzle
import it.crucidiano.app.crucipuzzle.nuovoCrucipuzzle
import it.crucidiano.app.dati.Creazione
import it.crucidiano.app.dati.Esito
import it.crucidiano.app.dati.Finita
import it.crucidiano.app.dati.partita
import it.crucidiano.app.finite.Estreme
import it.crucidiano.app.finite.estreme
import it.crucidiano.app.partita.Fine
import it.crucidiano.app.partita.StatoPartita
import it.crucidiano.app.partita.Vibrazione
import it.crucidiano.motori.Gioco
import it.crucidiano.motori.Livello
import it.crucidiano.motori.crucipuzzle.Mossa
import it.crucidiano.motori.crucipuzzle.PartitaCrucipuzzle
import it.crucidiano.motori.crucipuzzle.Tema
import it.crucidiano.motori.lettere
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

    @Suppress("UNCHECKED_CAST")
    private fun CrucipuzzleViewModel.aperta() = stato.value as StatoPartita.Aperta<PartitaCrucipuzzle>
    private fun apri(id: String) = CrucipuzzleViewModel(id, archivio, parole::await) { 0 }.also { m ->
        aspetta("partita aperta") { m.stato.value is StatoPartita.Aperta<*> }
    }

    @Test fun `si gioca, si salva da solo e la chiave finisce la partita`() {
        val id = crea(SceltaCrucipuzzle(Tema.MUSICA, 8, Livello.DIFFICILE))
        val modello = apri(id)
        fun aperta() = modello.aperta()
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

        modello.gioca(Mossa.ScegliChiave(0))
        val chiave = lettere(aperta().partita.schema.chiave.testo)
        for (c in chiave.dropLast(1)) modello.gioca(Mossa.Lettera(c))
        assertNull(sentita()); assertNull(aperta().fine)
        modello.gioca(Mossa.Lettera(chiave.last()))
        assertEquals(Vibrazione.FINE, sentita())
        assertEquals(Fine(Esito.FINITA, 0, 0), aperta().fine)
        assertNull("la tastiera si chiude", aperta().partita.stato.cursore)
        modello.gioca(Mossa.Cancella); assertEquals("a partita finita non si scrive più", 100, aperta().partita.percentuale)
        aspetta("registro") { runBlocking { base.partite().conclusioni() }.singleOrNull()?.formato == "8" }
    }

    @Test fun `la soluzione chiude la partita e gli aiuti restano contati`() {
        val modello = apri(crea(SceltaCrucipuzzle(Tema.ARTE, 8, Livello.FACILE)))
        modello.gioca(Mossa.ChiediAiuto(1)); modello.gioca(Mossa.AvanzaAiuto); modello.gioca(Mossa.AvanzaAiuto)
        modello.gioca(Mossa.ChiediAiuto(2)); modello.gioca(Mossa.AvanzaAiuto); modello.gioca(Mossa.ChiediAiuto(3))
        modello.mostraSoluzione()
        assertEquals(Fine(Esito.CHIUSA, 0, 2), modello.aperta().fine)
        assertNull(modello.aperta().partita.stato.aiuto)
        aspetta("registro") { runBlocking { base.partite().conclusioni() }.singleOrNull()?.aiuti == 2 }
    }

    @Test fun `al livello Estremo si consegna quando si vuole`() {
        val scelta = SceltaCrucipuzzle(Tema.CUCINA, 8, Livello.ESTREMO)
        val id = crea(scelta)
        assertEquals("proposto anche la volta dopo", scelta, runBlocking { impostazioni.ultimoCrucipuzzle.first() })
        val modello = apri(id)
        val schema = modello.aperta().partita.schema
        modello.suggerisci()
        val suggerita = modello.aperta().partita.stato.aiutate.single()
        schema.parole[suggerita].caselle(8).let { modello.gioca(Mossa.Traccia(it.first(), it.last())) }
        assertEquals(Vibrazione.TROVATA, modello.vibrazioni.tryReceive().getOrNull())
        assertNull(modello.aperta().fine)
        modello.consegna()
        assertEquals(Vibrazione.FINE, modello.vibrazioni.tryReceive().getOrNull())
        assertEquals(Fine(Esito.FINITA, 0, 1), modello.aperta().fine)
        modello.suggerisci(); modello.consegna(); assertEquals("a partita finita non succede più niente", 1, modello.aperta().partita.aiuti)
        aspetta("registro") { runBlocking { archivio.finite.first() }.singleOrNull()?.run { listOf(trovate, parole) } == listOf(1, schema.parole.size) }
        assertEquals("si rivede com'era", modello.aperta().partita, runBlocking { archivio.rivedi(id) })
        assertTrue("i tempi degli altri livelli non c'entrano", runBlocking { archivio.statistiche.first() }.isEmpty())
    }

    @Test fun `al livello Estremo l'ultima parola finisce la partita`() {
        val modello = apri(crea(SceltaCrucipuzzle(Tema.MUSICA, 8, Livello.ESTREMO)))
        val schema = modello.aperta().partita.schema
        for (n in schema.parole) { assertNull(modello.aperta().fine); n.caselle(8).let { modello.gioca(Mossa.Traccia(it.first(), it.last())) } }
        assertEquals(Fine(Esito.FINITA, 0, 0), modello.aperta().fine)
        aspetta("registro") { runBlocking { archivio.finite.first() }.singleOrNull()?.run { trovate == parole && parole == schema.parole.size } == true }
    }

    @Test fun `le statistiche del livello Estremo contano le parole`() {
        fun finita(formato: String, trovate: Int?, parole: Int?, aiuti: Int = 0) =
            Finita("$formato $trovate", Gioco.CRUCIPUZZLE, if (trovate == null) Livello.MEDIO else Livello.ESTREMO, formato, null, 1, aiuti, 0, 1, true, trovate, parole)
        val estreme = listOf(
            finita("12", 20, 24, 2), finita("8", 11, 11), finita("12", 22, 25, 1), finita("10", null, null), finita("8", 12, 12), finita("8", 10, 13, 3),
        ).estreme()
        assertEquals(listOf(Estreme("8", 3, 2, 12, 12, 3), Estreme("12", 2, 0, 22, 25, 3)), estreme)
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
