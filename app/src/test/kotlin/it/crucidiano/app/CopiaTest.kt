package it.crucidiano.app

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import it.crucidiano.app.copia.CopiaViewModel
import it.crucidiano.app.copia.FileCopia
import it.crucidiano.app.copia.Lettura
import it.crucidiano.app.copia.StatoCopia
import it.crucidiano.app.dati.ArchivioPartite
import it.crucidiano.app.dati.BaseDati
import it.crucidiano.app.dati.Contenuto
import it.crucidiano.app.dati.Creazione
import it.crucidiano.app.dati.Esito
import it.crucidiano.app.dati.Importazione
import it.crucidiano.app.dati.partita
import it.crucidiano.motori.Gioco
import it.crucidiano.motori.Livello
import it.crucidiano.motori.sudoku.Mossa
import it.crucidiano.motori.sudoku.PartitaSudoku
import it.crucidiano.motori.sudoku.generaSudoku
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.IOException
import java.time.LocalDate
import java.time.ZoneId
import kotlin.random.Random

/** Due dispositivi, ognuno con la sua base dati, che si scambiano file veri. */
@RunWith(RobolectricTestRunner::class)
class CopiaTest : ConArchivio() {
    private var ora = 1_000L
    private val basi = mutableListOf<BaseDati>()

    private inner class Dispositivo {
        val base = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext<Context>(), BaseDati::class.java).build().also { basi += it }
        val archivio = ArchivioPartite(base.partite(), CoroutineScope(Job() + Dispatchers.IO)) { ora++ }
        val aperte get() = runBlocking { archivio.aperte.first() }
        fun esporta() = FileCopia.scrivi(runBlocking { archivio.esporta() }, VERSIONE)
        fun importa(file: String, tenute: Set<String>? = null) =
            runBlocking { archivio.importa((leggi(file, VERSIONE) as Lettura.Riuscita).contenuto, tenute) }
        fun crea(seme: Int) = runBlocking { (archivio.crea(nuova(seme)) as Creazione.Riuscita).id }
        fun gioca(id: String, mosse: Int, tempo: Long): PartitaSudoku {
            var partita = runBlocking { archivio.leggi(id)!!.partita() } as PartitaSudoku
            repeat(mosse) {
                val c = (0..80).first { partita.cifra(it) == 0 }
                partita = partita.applica(Mossa.Seleziona(c)).applica(Mossa.Cifra(partita.schema.soluzione[c] - '0'))
            }
            archivio.salva(id, partita, tempo)
            return partita
        }
        fun finisci(id: String, tempo: Long) {
            val salvata = runBlocking { archivio.leggi(id)!! }
            archivio.concludi(salvata, salvata.partita(), tempo, Esito.FINITA)
        }
        val statistiche get() = runBlocking { archivio.esporta(); archivio.statistiche.first() }
        fun tutto(): Contenuto = runBlocking { archivio.esporta() }.run { Contenuto(partite.sortedBy { it.id }, conclusioni.sortedBy { it.id }, segnalazioni) }
    }

    @After fun chiudiBasi() = basi.forEach { it.close() }
    private fun leggi(testo: String, versione: Int) = FileCopia.leggi(ByteArrayInputStream(testo.toByteArray()), versione)
    private fun nuova(seme: Int) = PartitaSudoku(generaSudoku(Livello.FACILE, Random(seme))!!)

    /** Criterio E2. */
    @Test fun `iniziata sul telefono e finita sul tablet - le statistiche sono giuste su entrambi`() {
        val telefono = Dispositivo(); val tablet = Dispositivo()
        val id = telefono.crea(1)
        val aMeta = telefono.gioca(id, 10, tempo = 60_000)
        assertEquals(Importazione.Riuscita(aperte = 1, finite = 0, segnalate = 0), tablet.importa(telefono.esporta()))
        assertEquals("anche l'ultima mossa", aMeta, tablet.aperte.single().partita)

        tablet.gioca(id, 5, tempo = 90_000)
        tablet.finisci(id, tempo = 100_000)
        assertEquals(Importazione.Riuscita(aperte = 0, finite = 1, segnalate = 0), telefono.importa(tablet.esporta()))
        assertEquals(0, telefono.aperte.size)
        assertEquals(telefono.tutto(), tablet.tutto())
        for (d in listOf(telefono, tablet)) d.statistiche.single().run {
            assertEquals(listOf(1L, 100_000L, 100_000L), listOf(finite.toLong(), tempo, migliore))
        }
        assertTrue("si può rivedere", runBlocking { telefono.archivio.rivedi(id) } != null)
    }

    @Test fun `aprire una partita senza toccarla non cancella i progressi dell'altro dispositivo`() {
        val telefono = Dispositivo(); val tablet = Dispositivo()
        val id = telefono.crea(1)
        telefono.gioca(id, 5, tempo = 10_000); tablet.importa(telefono.esporta())
        val avanti = telefono.gioca(id, 10, tempo = 50_000)
        tablet.gioca(id, mosse = 0, tempo = 12_000)
        telefono.importa(tablet.esporta())
        assertEquals(avanti, telefono.aperte.single().partita)
    }

    @Test fun `importare due volte lo stesso file non cambia nulla`() {
        val telefono = Dispositivo(); val tablet = Dispositivo()
        repeat(2) { telefono.crea(it) }
        telefono.finisci(telefono.aperte[0].id, 5_000)
        telefono.archivio.segnala("ARTE", "Sbagliata")
        val file = telefono.esporta()
        tablet.importa(file)
        val dopo = tablet.tutto()
        assertEquals(Importazione.Riuscita(0, 0, 0), tablet.importa(file))
        assertEquals(dopo, tablet.tutto())
    }

    @Test fun `con piu di cinque aperte non cambia nulla finche non si sceglie`() {
        val telefono = Dispositivo(); val tablet = Dispositivo()
        val delTelefono = List(3) { telefono.crea(it) }
        val delTablet = List(4) { tablet.crea(10 + it) }
        val file = telefono.esporta(); val prima = tablet.tutto()
        val troppe = tablet.importa(file) as Importazione.Troppe
        assertEquals((delTelefono + delTablet).toSet(), troppe.partite.map { it.id }.toSet())
        assertEquals(delTablet.toSet(), troppe.qui)
        assertEquals("sei sono ancora troppe", Importazione.Troppe::class, tablet.importa(file, (delTelefono + delTablet).drop(1).toSet())::class)
        assertEquals(prima, tablet.tutto())

        val tenute = (delTelefono.take(2) + delTablet.take(3)).toSet()
        assertEquals(Importazione.Riuscita(aperte = 2, finite = 0, segnalate = 0), tablet.importa(file, tenute))
        assertEquals(tenute, tablet.aperte.map { it.id }.toSet())
        assertEquals("quella di qui si chiude, quella del file resta sull'altro", listOf(delTablet[3]), tablet.tutto().conclusioni.map { it.id })
        telefono.importa(tablet.esporta(), tenute = tenute)
        assertTrue(telefono.aperte.any { it.id == delTelefono[0] })
    }

    /** Criterio E3. */
    @Test fun `un file troncato o modificato si riconosce sempre`() {
        val telefono = Dispositivo()
        telefono.gioca(telefono.crea(1), 10, tempo = 1_000)
        telefono.finisci(telefono.crea(2), tempo = 2_000)
        val file = telefono.esporta()
        assertTrue(leggi(file, VERSIONE) is Lettura.Riuscita)
        val caso = Random(7)
        repeat(300) {
            val qui = caso.nextInt(file.length)
            assertEquals("troncato a $qui", Lettura.Rovinata, leggi(file.take(qui), VERSIONE))
            val altro = ('0'..'9').random(caso).let { if (it == file[qui]) 'x' else it }
            val cambiato = file.replaceRange(qui, qui + 1, "$altro")
            assertTrue("cambiato a $qui", leggi(cambiato, VERSIONE) !is Lettura.Riuscita)
        }
        for (estraneo in listOf("", "ciao", "{}", "[1]", """{"app":"crucidiano",""", """{"app":"crucidiano","v":1}""")) {
            assertEquals(estraneo, Lettura.Rovinata, leggi(estraneo, VERSIONE))
        }
    }

    @Test fun `un file di una versione piu recente non si importa`() {
        val file = Dispositivo().esporta()
        assertEquals(Lettura.Recente, leggi(file, VERSIONE - 1))
        assertTrue(leggi(file, VERSIONE + 1) is Lettura.Riuscita)
    }

    /** Criterio C9: un file della 0.9.0 si legge sempre. Il file di riferimento non si modifica mai. */
    @Test fun `si legge il file della prima versione`() {
        val testo = javaClass.getResource("/copia-v1.json")!!.readText()
        val tablet = Dispositivo()
        assertEquals(Importazione.Riuscita(aperte = 1, finite = 1, segnalate = 1), tablet.importa(testo))
        assertEquals(35, tablet.aperte.single().percentuale)
        assertEquals(Gioco.SUDOKU, runBlocking { tablet.archivio.rivedi(tablet.tutto().conclusioni.single().id) }?.gioco)
    }

    private fun modello(archivio: ArchivioPartite, versione: Int = VERSIONE) =
        CopiaViewModel(archivio, impostazioni, File(cartella.root, "copia"), versione) { SAN_SILVESTRO }
    private fun CopiaViewModel.detto(): String {
        aspetta("una risposta") { stato.value is StatoCopia.Detto }
        return (stato.value as StatoCopia.Detto).testo
    }

    @Test fun `quello che si legge dopo aver salvato e importato`() {
        val telefono = Dispositivo(); val tablet = Dispositivo()
        repeat(4) { telefono.crea(it) }
        telefono.finisci(telefono.aperte[0].id, 5_000)
        val file = ByteArrayOutputStream()
        val salva = modello(telefono.archivio)
        assertEquals(null, runBlocking { salva.ultima.first() })
        assertEquals("crucidiano-2026-12-31.json", salva.nome())
        salva.salva { file }
        assertEquals("Salvato: 3 partite aperte e una finita.", salva.detto())
        assertEquals(SAN_SILVESTRO, runBlocking { salva.ultima.first() })

        val importa = modello(tablet.archivio)
        importa.importa { ByteArrayInputStream(file.toByteArray()) }
        assertEquals("Importate dal file: 3 partite aperte, una partita finita.", importa.detto())
        importa.importa { ByteArrayInputStream(file.toByteArray()) }
        aspetta("la seconda risposta") { importa.stato.value == StatoCopia.Detto("Fatto: nel file non c’era niente di nuovo.") }
        importa.importa { ByteArrayInputStream("altro".toByteArray()) }
        assertTrue(importa.apply { aspetta("il rifiuto") { (stato.value as? StatoCopia.Detto)?.testo?.startsWith("Non è un file") == true } }.detto().endsWith("Non è cambiato nulla."))
        val vecchia = modello(tablet.archivio, VERSIONE - 1)
        vecchia.importa { ByteArrayInputStream(file.toByteArray()) }
        assertTrue(vecchia.detto().startsWith("Questo file viene da una versione più nuova"))
        val rotta = modello(tablet.archivio)
        rotta.importa { throw IOException() }
        assertEquals("Non sono riuscito a leggere il file.", rotta.detto())
        rotta.annulla(); rotta.salva { null }
        assertTrue(rotta.detto().startsWith("Non sono riuscito a scrivere"))
    }

    @Test fun `si sceglie quali tenere e si importa`() {
        val telefono = Dispositivo(); val tablet = Dispositivo()
        repeat(3) { telefono.crea(it) }; repeat(4) { tablet.crea(10 + it) }
        val modello = modello(tablet.archivio)
        modello.importa { ByteArrayInputStream(telefono.esporta().toByteArray()) }
        aspetta("la scelta") { modello.stato.value is StatoCopia.Scegli }
        val troppe = (modello.stato.value as StatoCopia.Scegli).troppe
        modello.scegli(troppe.partite.take(5).map { it.id }.toSet())
        assertTrue(modello.detto().startsWith("Importate dal file:"))
        assertEquals(5, tablet.aperte.size)
    }

    @Test fun `condividere prepara un file che si puo importare`() {
        val telefono = Dispositivo(); telefono.crea(1)
        val modello = modello(telefono.archivio)
        repeat(2) { modello.condividi(); aspetta("fatto") { modello.stato.value == StatoCopia.Ferma } }
        val file = runBlocking { modello.daCondividere.receive() }
        assertEquals("crucidiano-2026-12-31.json", file.name)
        assertEquals(1, file.parentFile!!.list()!!.size)
        assertTrue(file.inputStream().use { FileCopia.leggi(it, VERSIONE) } is Lettura.Riuscita)
    }

    private companion object {
        const val VERSIONE = 900
        val SAN_SILVESTRO = LocalDate.of(2026, 12, 31).atTime(12, 0).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
    }
}
