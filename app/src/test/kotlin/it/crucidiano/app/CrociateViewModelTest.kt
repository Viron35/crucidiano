package it.crucidiano.app

import androidx.test.core.app.ApplicationProvider
import it.crucidiano.app.crociate.CrociateViewModel
import it.crucidiano.app.crociate.SceltaCrociate
import it.crucidiano.app.crociate.nuoveCrociate
import it.crucidiano.app.dati.Creazione
import it.crucidiano.app.dati.Esito
import it.crucidiano.app.dati.partita
import it.crucidiano.app.partita.Fine
import it.crucidiano.app.partita.StatoPartita
import it.crucidiano.app.partita.Vibrazione
import it.crucidiano.motori.Livello
import it.crucidiano.motori.crociate.Mossa
import it.crucidiano.motori.crociate.PartitaCrociate
import it.crucidiano.motori.crociate.Verso
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class CrociateViewModelTest : ConArchivio() {
    private val parole = ApplicationProvider.getApplicationContext<CrucidianoApp>().parole

    private fun crea(scelta: SceltaCrociate): String {
        val modello = nuoveCrociate(scelta, archivio, impostazioni, parole::await)
        aspetta("schema creato") { modello.stato.value.esito != null }
        return (modello.stato.value.esito as Creazione.Riuscita).id
    }

    private fun partita(id: String) = runBlocking { archivio.leggi(id)!! }.partita() as PartitaCrociate

    @Suppress("UNCHECKED_CAST")
    private fun CrociateViewModel.aperta() = stato.value as StatoPartita.Aperta<PartitaCrociate>
    private fun apri(id: String) = CrociateViewModel(id, archivio) { 0 }.also { m ->
        aspetta("partita aperta") { m.stato.value is StatoPartita.Aperta<*> }
    }

    @Test fun `si gioca, si salva da solo e l'ultima lettera giusta finisce la partita`() {
        val id = crea(SceltaCrociate(9, Livello.DIFFICILE))
        val modello = apri(id)
        fun partita() = modello.aperta().partita
        fun sentita() = modello.vibrazioni.tryReceive().getOrNull()
        val schema = partita().schema
        assertEquals(listOf(9, Livello.DIFFICILE), listOf(schema.lato, schema.livello))

        modello.gioca(Mossa.CambiaMatita)
        val orizzontali = schema.parole.indices.filter { schema.parole[it].dir == Verso.O }
        for (i in orizzontali) { modello.gioca(Mossa.Scegli(i)); schema.parole[i].p.forEach { modello.gioca(Mossa.Lettera(it)) } }
        modello.gioca(Mossa.CambiaMatita)
        for (c in schema.bianche.filter { partita().lettera(it) == null }) { modello.gioca(Mossa.Tocca(c)); modello.gioca(Mossa.Lettera(schema.griglia[c])) }
        // I tocchi su una casella già scelta cambiano verso, ma la lettera va sempre lì.
        val ultima = schema.bianche.last()
        assertEquals("era finita", Fine(Esito.FINITA, 0, 0), modello.aperta().fine)
        assertEquals(Vibrazione.FINE, sentita()); assertNull(sentita())
        assertTrue("la matita è ripassata a penna", schema.bianche.none { partita().aMatita(it) })
        modello.gioca(Mossa.Tocca(ultima)); modello.gioca(Mossa.Cancella); assertEquals("a partita finita non si scrive più", 100, partita().percentuale)
        aspetta("registro") { runBlocking { base.partite().conclusioni() }.singleOrNull()?.formato == "9" }
    }

    @Test fun `piena con uno sbaglio resta aperta, e correggendolo finisce`() {
        val id = crea(SceltaCrociate(9, Livello.FACILE))
        val modello = apri(id)
        val schema = modello.aperta().partita.schema
        val ultima = schema.bianche.last()
        for (c in schema.bianche) {
            if (modello.aperta().partita.stato.casella != c) modello.gioca(Mossa.Tocca(c))
            modello.gioca(Mossa.Lettera(if (c != ultima) schema.griglia[c] else if (schema.griglia[c] == 'A') 'E' else 'A'))
        }
        assertTrue(modello.aperta().partita.piena)
        assertEquals(setOf(ultima), modello.aperta().partita.errori)
        assertNull(modello.aperta().fine); assertNull(modello.vibrazioni.tryReceive().getOrNull())
        aspetta("salvataggio") { partita(id) == modello.aperta().partita }
        if (modello.aperta().partita.stato.casella != ultima) modello.gioca(Mossa.Tocca(ultima))
        modello.gioca(Mossa.Lettera(schema.griglia[ultima]))
        assertEquals(Esito.FINITA, modello.aperta().fine?.esito)
    }

    @Test fun `la soluzione chiude la partita`() {
        val modello = apri(crea(SceltaCrociate(11, Livello.MEDIO)))
        modello.gioca(Mossa.Lettera('A')); modello.mostraSoluzione()
        assertEquals(Fine(Esito.CHIUSA, 0, 0), modello.aperta().fine)
        assertEquals(1, modello.aperta().partita.stato.annulla.size)
        aspetta("registro") { runBlocking { base.partite().conclusioni() }.singleOrNull()?.esito == Esito.CHIUSA }
    }

    @Test fun `ricorda le scelte, i tempi e le definizioni uscite`() {
        val scelta = SceltaCrociate(11, Livello.DIFFICILE)
        val schemi = (1..5).map { partita(crea(scelta)).schema }
        assertEquals(scelta, runBlocking { impostazioni.ultimeCrociate.first() })
        assertEquals(List(5) { 11 to Livello.DIFFICILE }, runBlocking { impostazioni.creazioniCrociate.first() }.map { it.lato to it.livello })
        val uscite = runBlocking { archivio.definizioniRecenti() }
        assertEquals(schemi.flatMap { s -> s.parole.map { it.p to it.def } }.toSet(), uscite.flatMap { (p, d) -> d.map { p to it } }.toSet())

        val successivo = nuoveCrociate(null, archivio, impostazioni, parole::await)
        aspetta("scelte ritrovate") { successivo.stato.value.scelta == scelta }
        successivo.inizia()
        aspetta("la sesta non parte") { successivo.stato.value.esito == Creazione.Troppe }
        assertEquals("e non lascia tracce", uscite, runBlocking { archivio.definizioniRecenti() })
    }

    @Test fun `una definizione segnalata non esce piu, finche non si riammette`() {
        val modello = apri(crea(SceltaCrociate(9, Livello.FACILE)))
        val parola = modello.aperta().partita.run { schema.parole[corrente] }
        modello.segnala()
        aspetta("segnalazione scritta") { runBlocking { archivio.definizioniSegnalate() } == mapOf(parola.p to setOf(parola.def)) }
        assertEquals(parola.altre.firstOrNull() ?: parola.def, modello.aperta().partita.run { definizioni(corrente) }.last())
        archivio.riammetti(runBlocking { archivio.segnalazioni.first() }.single())
        aspetta("riammessa") { runBlocking { archivio.definizioniSegnalate() }.isEmpty() }
    }

    @Test fun `mentre si legge la guida il tempo e fermo`() {
        var ora = 0L
        val modello = CrociateViewModel(crea(SceltaCrociate(9, Livello.FACILE)), archivio) { ora }
        aspetta("partita aperta") { modello.stato.value is StatoPartita.Aperta<*> }
        modello.riprendi(); ora = 10_000; assertEquals(10_000, modello.tempo())
        modello.leggeGuida(true); ora = 60_000; modello.tocco(); ora = 70_000; assertEquals(10_000, modello.tempo())
        modello.ferma(); modello.riprendi(); ora = 80_000; assertEquals("anche uscendo e tornando", 10_000, modello.tempo())
        modello.leggeGuida(false); ora = 85_000; assertEquals(15_000, modello.tempo())
        modello.leggeGuida(false); ora = 86_000; assertEquals(16_000, modello.tempo())
    }

    @Test fun `la prima volta propone il piu semplice`() {
        val modello = nuoveCrociate(null, archivio, impostazioni, parole::await)
        aspetta("proposta") { modello.stato.value.scelta == SceltaCrociate(9, Livello.FACILE) }
    }
}
