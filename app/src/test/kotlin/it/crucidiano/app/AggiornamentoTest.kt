package it.crucidiano.app

import android.content.Intent
import android.content.pm.PackageManager
import androidx.test.core.app.ApplicationProvider
import it.crucidiano.app.aggiornamento.Aggiornamento
import it.crucidiano.app.aggiornamento.AggiornamentoViewModel
import it.crucidiano.app.aggiornamento.Aggiornatore
import it.crucidiano.app.aggiornamento.installa
import it.crucidiano.app.aggiornamento.piuNuova
import org.junit.After
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import android.os.Looper
import java.io.File
import java.net.InetAddress
import java.net.ServerSocket
import java.net.SocketException
import java.security.MessageDigest
import java.util.concurrent.CopyOnWriteArrayList
import kotlin.concurrent.thread
import kotlin.random.Random

/** Un piccolo GitHub finto sulla rete interna del computer: stesse risposte, stesso rinvio a un altro sito per il file. */
@RunWith(RobolectricTestRunner::class)
class AggiornamentoTest {
    private class Richiesta(val percorso: String, val intestazioni: Map<String, String>)

    private val contesto = ApplicationProvider.getApplicationContext<CrucidianoApp>()
    private val cartella = File(contesto.cacheDir, "aggiornamento")
    private val apk = Random(1).nextBytes(300_000)
    private val impronta = MessageDigest.getInstance("SHA-256").digest(apk).joinToString("") { "%02x".format(it) }
    private val richieste = CopyOnWriteArrayList<Richiesta>()
    private val server = ServerSocket(0, 50, InetAddress.getByName("127.0.0.1"))
    private val sito = "http://127.0.0.1:${server.localPort}"

    private var codice = 200
    private var ultima = "v0.4.0"
    private var digest = "sha256:$impronta"
    private var spedito = apk
    private var annunciati = apk.size

    @Before fun apre() {
        thread(isDaemon = true) {
            try {
                while (true) server.accept().use { presa ->
                    val righe = presa.getInputStream().bufferedReader().run { generateSequence { readLine()?.takeIf(String::isNotEmpty) }.toList() }
                    val percorso = righe.first().split(" ")[1]
                    richieste += Richiesta(percorso, righe.drop(1).associate { it.substringBefore(":").lowercase() to it.substringAfter(": ") })
                    val (stato, altro, corpo) = when (percorso) {
                        "/latest" -> Triple(
                            codice, "",
                            """{"tag_name":"$ultima","assets":[{"name":"note.txt","url":"x","size":1},
                               {"name":"crucidiano.apk","url":"$sito/file","size":$annunciati,"digest":"$digest"}]}""".toByteArray(),
                        )
                        "/file" -> Triple(302, "Location: $sito/altrove?firma=1\r\n", ByteArray(0))
                        else -> Triple(200, "", spedito)
                    }
                    presa.getOutputStream().run {
                        write("HTTP/1.1 $stato X\r\n${altro}Content-Length: ${corpo.size}\r\nConnection: close\r\n\r\n".toByteArray())
                        write(corpo); flush()
                    }
                }
            } catch (_: SocketException) { /* chiuso */ }
        }
    }

    @After fun chiude() { server.close(); cartella.deleteRecursively() }

    private fun modello(attuale: String = "0.3.0", chiave: String = "prova") =
        AggiornamentoViewModel(Aggiornatore(cartella, chiave, attuale, "$sito/latest"))

    /** Tocca il pulsante e aspetta che il lavoro finisca. */
    private fun AggiornamentoViewModel.cerca(): Aggiornamento {
        avanti()
        val limite = System.currentTimeMillis() + 10_000
        while (stato.value == Aggiornamento.Cerca || stato.value is Aggiornamento.Scarica) {
            check(System.currentTimeMillis() < limite) { "Fermo su ${stato.value}" }
            shadowOf(Looper.getMainLooper()).idle()
            Thread.sleep(5)
        }
        return stato.value
    }

    private fun motivo() = (modello().cerca() as Aggiornamento.Fallito).motivo

    @Test fun `scarica la versione nuova e la passa all'installatore una volta`() {
        val modello = modello()
        val pronto = modello.cerca() as Aggiornamento.Pronto
        assertEquals("0.4.0", pronto.versione)
        assertArrayEquals(apk, pronto.file.readBytes())
        assertEquals(pronto.file, modello.daInstallare.tryReceive().getOrNull())
        assertNull(modello.daInstallare.tryReceive().getOrNull())
        modello.avanti() // l'installazione era stata annullata: si riapre senza riscaricare
        assertEquals(pronto.file, modello.daInstallare.tryReceive().getOrNull())
        assertEquals(3, richieste.size)
    }

    /** Criterio C6. */
    @Test fun `la rete tace finche non si tocca, e la chiave va solo a GitHub`() {
        val modello = modello()
        shadowOf(Looper.getMainLooper()).idle()
        Thread.sleep(200)
        assertEquals(0, richieste.size)
        modello.cerca()
        assertEquals(listOf("/latest", "/file", "/altrove?firma=1"), richieste.map { it.percorso })
        assertEquals(listOf("Bearer prova", "Bearer prova", null), richieste.map { it.intestazioni["authorization"] })
        assertEquals("niente modello del telefono", setOf("Crucidiano"), richieste.map { it.intestazioni["user-agent"] }.toSet())
    }

    @Test fun `un file gia scaricato non si riscarica, e sparisce quando non serve piu`() {
        modello().cerca()
        richieste.clear()
        assertTrue(modello().cerca() is Aggiornamento.Pronto)
        assertEquals(listOf("/latest"), richieste.map { it.percorso })
        assertEquals(Aggiornamento.GiaUltima, modello(attuale = "0.4.0").cerca())
        assertFalse(cartella.exists())
    }

    @Test fun `un file diverso da quello pubblicato si butta`() {
        spedito = apk.copyOf().also { it[1000] = (it[1000] + 1).toByte() }
        assertTrue("incompleto" in motivo())
        spedito = apk.copyOf(1000)
        assertTrue("incompleto" in motivo())
        assertEquals(0, cartella.listFiles()!!.size)
        spedito = apk
        assertTrue("riprovando riesce", modello().cerca() is Aggiornamento.Pronto)
    }

    @Test fun `ogni guasto ha il suo messaggio e si puo riprovare`() {
        for (rifiuto in listOf(401, 403, 404)) { codice = rifiuto; assertTrue("chiave" in motivo()) }
        codice = 503
        assertTrue("503" in motivo())
        codice = 200
        val modello = modello()
        server.close()
        assertTrue("connessione" in (modello.cerca() as Aggiornamento.Fallito).motivo)
        assertTrue("connessione" in (modello.cerca() as Aggiornamento.Fallito).motivo)
    }

    @Test fun `senza chiave non cerca`() {
        val modello = modello(chiave = "")
        modello.avanti()
        assertEquals(Aggiornamento.Assente, modello.stato.value)
        assertEquals(0, richieste.size)
    }

    @Test fun `le versioni si confrontano per numero`() {
        assertTrue(piuNuova("0.10.0", "0.9.3")); assertTrue(piuNuova("1.0", "0.9.9")); assertTrue(piuNuova("0.3.0.1", "0.3.0"))
        assertFalse(piuNuova("0.3.0", "0.3.0")); assertFalse(piuNuova("0.2.9", "0.3.0")); assertFalse(piuNuova("0.3", "0.3.0"))
    }

    @Test fun `l'installatore riceve il solo file scaricato`() {
        cartella.mkdirs()
        val richiesta = installa(contesto, File(cartella, "crucidiano-0.4.0.apk").apply { writeBytes(apk) })
        assertEquals("application/vnd.android.package-archive", richiesta.type)
        assertEquals("content://it.crucidiano.app.aggiornamento/aggiornamento/crucidiano-0.4.0.apk", richiesta.dataString)
        assertTrue(richiesta.flags and Intent.FLAG_GRANT_READ_URI_PERMISSION != 0)
        assertArrayEquals(apk, contesto.contentResolver.openInputStream(richiesta.data!!)!!.use { it.readBytes() })
        assertTrue(runCatching { installa(contesto, File(contesto.filesDir, "partite.db")) }.isFailure)
        val fornitore = contesto.packageManager.resolveContentProvider("it.crucidiano.app.aggiornamento", PackageManager.MATCH_ALL)!!
        assertFalse(fornitore.exported)
    }

    /** Criterio C6: nessun altro punto dell'app apre connessioni. */
    @Test fun `la rete si usa in un file solo`() {
        val sorgenti = listOf(File("src/main/kotlin"), File("../motori/src/main/kotlin"))
        sorgenti.forEach { assertTrue("$it", it.isDirectory) }
        val usano = sorgenti.flatMap { it.walk() }.filter { it.extension == "kt" && Regex("java\\.net\\.|javax\\.net|android\\.net\\.http|android\\.webkit").containsMatchIn(it.readText()) }
        assertEquals(listOf("Aggiornatore.kt"), usano.map { it.name })
    }
}
