package it.crucidiano.app

import android.Manifest
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import it.crucidiano.motori.Livello
import it.crucidiano.motori.sudoku.PartitaSudoku
import it.crucidiano.motori.sudoku.generaSudoku
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import kotlin.random.Random

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp-port-480dpi")
class AppTest {
    @get:Rule val regola = createAndroidComposeRule<MainActivity>()

    /** La prima pagina compare quando le partite sono state lette. */
    @Before fun aspetta() = regola.waitUntil(10_000) {
        regola.onAllNodesWithText("Impostazioni").fetchSemanticsNodes().isNotEmpty()
    }

    private fun tocca(testo: String) = regola.onNodeWithText(testo).run {
        runCatching { performScrollTo() } // la pagina di gioco non scorre
        performClick()
    }

    /** Criterio C6: i soli permessi sono quelli di "Cerca aggiornamenti", e nessuna libreria ne aggiunge. */
    @Test fun `il manifest chiede solo i permessi per aggiornarsi e non consente copie nel cloud`() {
        val app = regola.activity
        val pacchetto = app.packageManager.getPackageInfo(app.packageName, PackageManager.GET_PERMISSIONS)
        assertEquals(
            setOf(Manifest.permission.INTERNET, Manifest.permission.REQUEST_INSTALL_PACKAGES),
            pacchetto.requestedPermissions.orEmpty().filter { it.startsWith("android.") }.toSet(),
        )
        assertEquals(0, app.applicationInfo.flags and ApplicationInfo.FLAG_ALLOW_BACKUP)
    }

    @Test fun `la penna scelta resta dopo aver ricreato la schermata`() {
        tocca("Impostazioni")
        tocca("Nera")
        regola.waitUntil(5_000) { runCatching { regola.onNodeWithText("Nera").assertIsSelected() }.isSuccess }
        regola.activityRule.scenario.recreate()
        regola.onNodeWithText("Nera").assertIsSelected()
    }

    @Test fun `due tocchi veloci aprono la schermata una volta sola`() {
        regola.mainClock.autoAdvance = false
        repeat(2) { regola.onNodeWithText("Impostazioni").performClick() }
        regola.mainClock.autoAdvance = true
        regola.onNodeWithContentDescription("Indietro").performClick()
        regola.waitForIdle()
        regola.onNodeWithText("CRUCIDIANO").assertExists()
    }

    @Test fun `si arriva alle licenze e si torna in prima pagina`() {
        tocca("Impostazioni")
        tocca("Informazioni e licenze")
        tocca("Kalam")
        repeat(2) { regola.onNodeWithContentDescription("Indietro").performClick(); regola.waitForIdle() }
        regola.onNodeWithText("CRUCIDIANO").assertExists()
    }

    private val archivio get() = (regola.activity.application as CrucidianoApp).partite
    private fun aperte() = runBlocking { archivio.aperte.first() }
    private fun compare(testo: String) = regola.waitUntil(10_000) {
        regola.onAllNodesWithText(testo).fetchSemanticsNodes().isNotEmpty()
    }

    private val griglia get() = regola.onNodeWithContentDescription("Griglia", substring = true)
    private fun nuova(livello: String): PartitaSudoku {
        tocca("Nuova"); compare("Inizia")
        tocca(livello); tocca("Inizia")
        regola.waitUntil(10_000) { runCatching { griglia.assertExists() }.isSuccess }
        return aperte().first().sudoku!!
    }

    private fun toccaCasella(c: Int) = griglia.performTouchInput {
        click(Offset((c % 9 + 0.5f) * width / 9, (c / 9 + 0.5f) * height / 9))
    }
    private fun scrivi(cifra: Int) = regola.onNodeWithContentDescription("Cifra $cifra,", substring = true).performClick()
    private fun casella(c: Int, contenuto: String) =
        griglia.assertContentDescriptionEquals("Griglia, riga ${c / 9 + 1}, colonna ${c % 9 + 1}: $contenuto")

    /** Criteri C2 e C3. */
    @Test fun `una partita lasciata a meta si ritrova dov'era`() {
        val partita = nuova("Medio")
        val libera = (0..80).last { !partita.data(it) }
        toccaCasella(libera); casella(libera, "vuota")
        tocca("Matita"); scrivi(4); scrivi(7); casella(libera, "note 4 7")
        tocca("Penna"); scrivi(5); casella(libera, "5")

        RuntimeEnvironment.setQualifiers("w1205dp-h753dp-land-340dpi")
        regola.activityRule.scenario.recreate()
        casella(libera, "5")

        regola.onNodeWithContentDescription("Indietro").performClick()
        compare("Riprendi")
        regola.onNodeWithText("MEDIO").assertExists()
        tocca("Riprendi")
        regola.waitUntil(5_000) { runCatching { casella(libera, "5") }.isSuccess }
        tocca("Annulla"); casella(libera, "note 4 7")
        tocca("Ripeti"); casella(libera, "5")
        regola.onNodeWithContentDescription("Cancella").performClick(); casella(libera, "vuota")
    }

    @Test fun `finita la partita compare il timbro e Nuova ne crea un'altra dello stesso livello`() {
        val partita = nuova("Difficile")
        for (c in (0..80).filter { !partita.data(it) }) { toccaCasella(c); scrivi(partita.schema.giusta(c)) }
        regola.onNodeWithText("RISOLTO").assertExists()
        regola.waitUntil(5_000) { aperte().isEmpty() }
        tocca("Nuova")
        regola.waitUntil(10_000) { aperte().size == 1 }
        compare("Annulla")
        assertEquals(Livello.DIFFICILE, aperte().single().livello)
        regola.onNodeWithContentDescription("Indietro").performClick()
        compare("Riprendi")
    }

    @Test fun `il menu riempie le note, mostra la soluzione solo dopo conferma e si chiude con Indietro`() {
        val partita = nuova("Facile")
        val libera = (0..80).first { !partita.data(it) }
        toccaCasella(libera)
        regola.onNodeWithContentDescription("Menu").performClick(); tocca("Riempi le note")
        griglia.assert(hasContentDescription("note", substring = true))
        tocca("Annulla"); casella(libera, "vuota")

        regola.onNodeWithContentDescription("Menu").performClick(); tocca("Mostra soluzione")
        compare("Mostrare la soluzione?")
        regola.runOnUiThread { regola.activity.onBackPressedDispatcher.onBackPressed() }
        regola.onNodeWithText("Mostrare la soluzione?").assertDoesNotExist()
        casella(libera, "vuota")

        regola.onNodeWithContentDescription("Menu").performClick(); tocca("Mostra soluzione")
        compare("Mostrare la soluzione?"); tocca("Mostra soluzione")
        regola.onNodeWithText("SOLUZIONE").assertExists()
        tocca("Prima pagina")
        compare("QUATTRO LIVELLI")
    }

    @Test fun `l'aiuto sale di tre gradini, scrive in stampa e si conta`() {
        val partita = nuova("Facile")
        tocca("Aiuto"); compare("Dove guardare")
        regola.runOnUiThread { regola.activity.onBackPressedDispatcher.onBackPressed() } // chiude solo l'aiuto
        compare("Annulla")
        tocca("Aiuto"); tocca("Perché?"); compare("Fai la mossa")
        tocca("Fai la mossa"); compare("Fatto")
        val dopo = aperte().single().sudoku!!
        val scritta = dopo.stato.stampate.single()
        casella(scritta, "${partita.schema.giusta(scritta)}")
        toccaCasella(scritta) // toccare la griglia chiude il pannello
        compare("Annulla")
        regola.onNodeWithContentDescription("Cancella").performClick()
        casella(scritta, "${partita.schema.giusta(scritta)}")

        for (c in (0..80).filter { !partita.data(it) && it != scritta }) { toccaCasella(c); scrivi(partita.schema.giusta(c)) }
        regola.onNodeWithText("RISOLTO").assertExists()
        regola.onNodeWithText("Aiuti usati: 1").assertExists()
    }

    @Test fun `una cifra tenuta premuta si scrive in ogni casella toccata`() {
        val partita = nuova("Medio")
        val (a, b, c) = (0..80).filter { !partita.data(it) }
        fun tasto(cifra: Int) = regola.onNodeWithContentDescription("Cifra $cifra,", substring = true)
        tasto(8).performTouchInput { longClick() }
        tasto(8).assert(hasContentDescription("tenuta attiva", substring = true))
        compare("Tocca le caselle in cui va l’8")
        toccaCasella(a); casella(a, "8"); toccaCasella(b); casella(b, "8")
        tasto(8).performClick() // rilasciata
        toccaCasella(c); casella(c, "vuota")
    }

    @Test fun `verifica segna lo sbaglio e il segno sparisce correggendo`() {
        val partita = nuova("Medio")
        val libera = (0..80).last { !partita.data(it) }
        val giusta = partita.schema.giusta(libera)
        tocca("Verifica"); compare("Nessun errore")
        toccaCasella(libera); scrivi(giusta % 9 + 1)
        tocca("Aiuto"); compare("Prima un errore")
        tocca("Verifica"); compare("Una casella sbagliata")
        casella(libera, "${giusta % 9 + 1}, sbagliata")
        scrivi(giusta); casella(libera, "$giusta")
        regola.onNodeWithText("Una casella sbagliata").assertDoesNotExist()
    }

    /** Ogni creazione deve ripartire da zero, senza ritrovare quella precedente. */
    @Test fun `si creano piu partite di fila`() {
        fun chiudi() {
            regola.onNodeWithContentDescription("Menu").performClick(); tocca("Mostra soluzione")
            compare("Mostrare la soluzione?"); tocca("Mostra soluzione"); compare("SOLUZIONE")
            regola.waitUntil(5_000) { aperte().isEmpty() }
        }
        val schemi = mutableListOf(nuova("Facile").schema)
        repeat(2) {
            chiudi(); tocca("Nuova")
            regola.waitUntil(10_000) { aperte().size == 1 }
            compare("Annulla")
            schemi += aperte().single().sudoku!!.schema
        }
        chiudi(); tocca("Prima pagina"); compare("QUATTRO LIVELLI")
        schemi += nuova("Facile").schema
        assertEquals(4, schemi.toSet().size)
    }

    /** Criterio C4, visto dallo schermo. */
    @Test fun `con cinque partite aperte Nuova chiede quale chiudere`() {
        runBlocking { repeat(5) { archivio.crea(generaSudoku(Livello.FACILE, Random(it))!!) } }
        compare("Altre quattro aperte")
        val prima = aperte()
        tocca("Nuova")
        compare("Hai già cinque partite aperte. Chiudine una per cominciarne un’altra.")
        regola.onAllNodesWithText("Chiudi")[1].performScrollTo().performClick()
        tocca("Chiudi la partita")
        compare("Inizia")
        assertEquals(prima - prima[1], aperte())
    }
}
