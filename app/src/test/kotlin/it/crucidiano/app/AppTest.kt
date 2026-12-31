package it.crucidiano.app

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.view.View
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasStateDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.pinch
import androidx.compose.ui.test.swipe
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.unit.dp
import androidx.test.platform.app.InstrumentationRegistry
import it.crucidiano.app.crociate.siLegge
import it.crucidiano.app.dati.Creazione
import it.crucidiano.app.dati.Esito
import it.crucidiano.app.dati.PartitaAperta
import it.crucidiano.motori.Livello
import it.crucidiano.motori.crociate.PartitaCrociate
import it.crucidiano.motori.crociate.Verso
import it.crucidiano.motori.crociate.generaCrociate
import it.crucidiano.motori.crucipuzzle.PartitaCrucipuzzle
import it.crucidiano.motori.crucipuzzle.Tema
import it.crucidiano.motori.crucipuzzle.conosciute
import it.crucidiano.motori.inLettere
import it.crucidiano.motori.lettere
import it.crucidiano.motori.sudoku.PartitaSudoku
import it.crucidiano.motori.sudoku.generaSudoku
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.io.File
import java.time.LocalDate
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

    private fun premi(descrizione: String) = regola.onNodeWithContentDescription(descrizione).run {
        runCatching { performScrollTo() }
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

    /** Lo stato conservato da Android contiene nomi di schermate che un'altra versione non conosce. */
    @Test fun `dopo un aggiornamento si riparte dalla prima pagina`() {
        tocca("Impostazioni"); compare("Nera")
        val stato = Bundle()
        regola.runOnUiThread { InstrumentationRegistry.getInstrumentation().callActivityOnSaveInstanceState(regola.activity, stato) }
        fun riapri(versione: Int): Boolean {
            stato.putInt("versione", versione)
            regola.runOnUiThread { regola.activity.setContentView(View(regola.activity)) } // resta solo la schermata nuova
            val nuova = Robolectric.buildActivity(MainActivity::class.java).setup(Bundle(stato))
            regola.waitUntil(5_000) { regola.onAllNodesWithText("Impostazioni").fetchSemanticsNodes().isNotEmpty() }
            return regola.onAllNodesWithText("CRUCIDIANO").fetchSemanticsNodes().isNotEmpty().also { nuova.pause().stop().destroy() }
        }
        assertEquals(false, riapri(BuildConfig.VERSION_CODE))
        assertEquals(true, riapri(300))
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
    private val conosciute get() = runBlocking { (regola.activity.application as CrucidianoApp).parole.await() }.conosciute()
    /** Il gesto o il tasto di Android, non la freccia della pagina. */
    private fun indietro() = regola.runOnUiThread { regola.activity.onBackPressedDispatcher.onBackPressed() }
    private fun aperte() = runBlocking { archivio.aperte.first() }
    private fun PartitaAperta.sudoku() = partita as PartitaSudoku
    private fun compare(testo: String) = regola.waitUntil(10_000) {
        regola.onAllNodesWithText(testo).fetchSemanticsNodes().isNotEmpty()
    }

    private val griglia get() = regola.onNodeWithContentDescription("Griglia", substring = true)
    private fun nuova(livello: String): PartitaSudoku {
        premi("Sudoku: nuova"); compare("Inizia")
        tocca(livello); tocca("Inizia")
        regola.waitUntil(10_000) { runCatching { griglia.assertExists() }.isSuccess }
        return aperte().first().sudoku()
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

    @Test fun `una partita finita si ritrova in cronologia, si rivede e conta nelle statistiche`() {
        tocca("Cronologia"); compare("Qui compaiono le partite finite. Per ora nessuna."); indietro()
        val partita = nuova("Facile")
        val libere = (0..80).filter { !partita.data(it) }
        for (c in libere) { toccaCasella(c); scrivi(partita.schema.giusta(c)) }
        regola.waitUntil(5_000) { aperte().isEmpty() }
        tocca("Prima pagina")

        tocca("Cronologia"); compare("OGGI")
        tocca("Crociate"); compare("Nessuna partita finita di questo gioco.")
        regola.onAllNodesWithText("Sudoku")[0].performClick(); compare("OGGI") // il filtro, sopra la riga
        regola.onNodeWithText("Facile", substring = true).performClick()
        regola.waitUntil(5_000) { runCatching { griglia.assertExists() }.isSuccess }
        regola.onNodeWithText("Oggi alle", substring = true).assertExists()
        griglia.assertContentDescriptionEquals("Griglia"); toccaCasella(libere[0]); griglia.assertContentDescriptionEquals("Griglia") // non si gioca
        regola.activityRule.scenario.recreate()
        regola.waitUntil(5_000) { runCatching { griglia.assertExists() }.isSuccess }
        indietro(); compare("OGGI"); indietro()

        tocca("Statistiche")
        regola.waitUntil(5_000) { regola.onAllNodesWithContentDescription("Facile: finite 1", substring = true).fetchSemanticsNodes().size == 1 }
        assertEquals(2, regola.onAllNodesWithText("Ancora nessuna partita finita.").fetchSemanticsNodes().size)
    }

    @Test fun `al livello Estremo si scoprono le parole e si consegna`() {
        premi("Crucipuzzle: nuova"); compare("Inizia"); tocca("Cucina"); tocca("8×8"); tocca("Estremo")
        compare("Senza elenco: le parole le scopri tu, in tutte le direzioni. Più ne trovi, meglio è.")
        tocca("Inizia"); compare("Trascina dalla prima all’ultima lettera"); compare("Le parole che trovi si scrivono qui.")
        val schema = (aperte().single().partita as PartitaCrucipuzzle).schema
        val totale = inLettere(schema.parole.size)
        fun trova(i: Int) = schema.parole[i].caselle(8).let { trascina(it.first(), it.last(), 8) }
        for (n in schema.parole) regola.onNodeWithText(n.testo).assertDoesNotExist()
        regola.onNodeWithContentDescription("Menu").assertDoesNotExist() // la soluzione svelerebbe la chiave
        regola.onNodeWithText("Consegna").assertIsNotEnabled()

        trova(0); compare("Una parola su $totale"); compare(schema.parole[0].testo)
        tocca("Aiuto"); compare("Una parola comincia dalla lettera cerchiata")
        trova(1); compare("Due parole su $totale")
        regola.activityRule.scenario.recreate(); compare("Due parole su $totale"); compare(schema.parole[1].testo)
        tocca("Consegna"); compare("Consegnare?"); tocca("Annulla"); compare("Due parole su $totale")
        tocca("Consegna"); compare("Consegnare?"); regola.onAllNodesWithText("Consegna").let { it[it.fetchSemanticsNodes().lastIndex] }.performClick()
        compare("CONSEGNATO"); compare("Due parole su $totale"); regola.onNodeWithText("con un aiuto", substring = true).assertExists()
        regola.onNodeWithText("LA CHIAVE").assertDoesNotExist()
        regola.onNodeWithText("Mancavano", substring = true).assert(hasText(schema.parole[2].testo, substring = true))
        regola.waitUntil(5_000) { aperte().isEmpty() }
        tocca("Prima pagina")

        tocca("Cronologia"); compare("OGGI")
        regola.onNodeWithText("2\u00A0su\u00A0${schema.parole.size}", substring = true).performClick()
        compare("Due parole su $totale"); regola.onNodeWithText("Mancavano", substring = true).assertExists(); indietro(); compare("OGGI"); indietro()
        tocca("Statistiche")
        regola.waitUntil(5_000) {
            regola.onAllNodesWithContentDescription("8×8 estremo: finite 1, con tutte le parole 0", substring = true).fetchSemanticsNodes().size == 1
        }
    }

    /** Un cruciverba finito si rilegge toccando caselle e definizioni, ma non si scrive. */
    @Test fun `un cruciverba finito si rilegge`() {
        val parole = runBlocking { (regola.activity.application as CrucidianoApp).parole.await() }
        val nuova = PartitaCrociate(generaCrociate(parole.voci, 9, Livello.FACILE, Random(3))!!)
        val finita = nuova.copy(stato = nuova.stato.copy(scritte = nuova.schema.griglia))
        runBlocking {
            val id = (archivio.crea(nuova) as Creazione.Riuscita).id
            archivio.concludi(archivio.leggi(id)!!, finita, 61_000, Esito.FINITA)
            archivio.esporta() // aspetta la coda
        }
        tocca("Cronologia"); compare("OGGI"); regola.onNodeWithText("9×9, facile", substring = true).performClick()
        compare("Orizzontali")
        val schema = finita.schema
        val ultima = schema.parole.lastIndex
        regola.onNodeWithText(schema.parole[ultima].siLegge()).performScrollTo().performClick()
        griglia.assert(hasContentDescription(schema.griglia[schema.caselle[ultima].first()].toString(), substring = true))
        for (tasto in listOf("Matita", "Verifica", "Aiuto")) regola.onNodeWithText(tasto).assertDoesNotExist()
        compare("1 minuto e 1 secondo · senza aiuti")
    }

    /** Dalle impostazioni, passando per le schermate di Android che scelgono il file. */
    @Test fun `le partite si salvano in un file, si condividono e si importano`() {
        runBlocking { archivio.crea(PartitaSudoku(generaSudoku(Livello.FACILE, Random(1))!!)) }
        val ombra = shadowOf(regola.activity)
        val file = File(regola.activity.cacheDir, "prova.json")
        fun rispondi(azione: String) {
            regola.waitUntil(5_000) { regola.waitForIdle(); ombra.peekNextStartedActivityForResult() != null }
            val richiesta = ombra.nextStartedActivityForResult
            assertEquals(azione, richiesta.intent.action)
            if (azione == Intent.ACTION_CREATE_DOCUMENT) assertEquals("crucidiano-${LocalDate.now()}.json", richiesta.intent.getStringExtra(Intent.EXTRA_TITLE))
            regola.runOnUiThread { ombra.receiveResult(richiesta.intent, Activity.RESULT_OK, Intent().setData(Uri.fromFile(file))) }
        }
        tocca("Impostazioni"); tocca("Salva in un file"); rispondi(Intent.ACTION_CREATE_DOCUMENT)
        compare("Salvato: una partita aperta e 0 finite.")

        tocca("Condividi")
        var scelta: Intent? = null // prima, nella stessa coda, c'è la richiesta di salvataggio
        regola.waitUntil(5_000) { regola.waitForIdle(); scelta = ombra.nextStartedActivity ?: scelta; scelta?.action == Intent.ACTION_CHOOSER }
        val invio = scelta!!.getParcelableExtra(Intent.EXTRA_INTENT, Intent::class.java)!!
        val condiviso = invio.getParcelableExtra(Intent.EXTRA_STREAM, Uri::class.java)!!
        assertEquals("content://it.crucidiano.app.file/copia/crucidiano-${LocalDate.now()}.json", condiviso.toString())
        assertEquals(file.readText(), regola.activity.contentResolver.openInputStream(condiviso)!!.use { it.readBytes().decodeToString() })

        runBlocking { archivio.chiudi(aperte().single().id) } // chiusa dopo il salvataggio: resta chiusa
        tocca("Importa da un file"); rispondi(Intent.ACTION_OPEN_DOCUMENT)
        compare("Fatto: nel file non c’era niente di nuovo.")
        assertEquals(0, aperte().size)
        file.writeText(file.readText().dropLast(9))
        tocca("Importa da un file"); rispondi(Intent.ACTION_OPEN_DOCUMENT)
        compare("Non è un file di Crucidiano, oppure è rovinato. Non è cambiato nulla.")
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
        indietro()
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
        indietro() // chiude solo l'aiuto
        compare("Annulla")
        tocca("Aiuto"); tocca("Perché?"); compare("Fai la mossa")
        tocca("Fai la mossa"); compare("Fatto")
        val dopo = aperte().single().sudoku()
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
            schemi += aperte().single().sudoku().schema
        }
        chiudi(); tocca("Prima pagina"); compare("QUATTRO LIVELLI")
        schemi += nuova("Facile").schema
        assertEquals(4, schemi.toSet().size)
    }

    /** Criterio C4, visto dallo schermo. */
    @Test fun `con cinque partite aperte Nuova chiede quale chiudere`() {
        runBlocking { repeat(5) { archivio.crea(PartitaSudoku(generaSudoku(Livello.FACILE, Random(it))!!)) } }
        tocca("Altre quattro aperte")
        compare("Sudoku aperti")
        indietro()
        compare("Altre quattro aperte")
        val prima = aperte()
        premi("Sudoku: nuova")
        compare("Hai già cinque partite aperte. Chiudine una per cominciarne un’altra.")
        regola.onAllNodesWithText("Chiudi")[1].performScrollTo().performClick()
        tocca("Chiudi la partita")
        compare("Inizia")
        assertEquals(prima - prima[1], aperte())
    }

    /** Con un gesto [veloce] l'ultimo tratto arriva solo quando il dito si alza. */
    private fun trascina(da: Int, a: Int, lato: Int, veloce: Boolean = false, interrotto: Boolean = false) = griglia.performTouchInput {
        fun centro(c: Int) = Offset((c % lato + 0.5f) * width / lato, (c / lato + 0.5f) * height / lato)
        down(centro(da))
        for (i in 1..if (veloce) 3 else 6) moveTo(centro(da) + (centro(a) - centro(da)) * (i / 6f))
        updatePointerTo(0, centro(a)); if (interrotto) cancel() else up()
    }

    @Test fun `un crucipuzzle si gioca trascinando o con due tocchi e si ritrova dov'era`() {
        premi("Crucipuzzle: nuova"); compare("Inizia")
        tocca("Storia"); tocca("10×10"); tocca("Medio")
        compare("Anche in diagonale, sempre verso destra.")
        tocca("Inizia"); compare("Trascina dalla prima all’ultima lettera")
        val schema = (aperte().single().partita as PartitaCrucipuzzle).schema
        assertEquals(listOf(Tema.STORIA, 10, Livello.MEDIO), listOf(schema.tema, schema.lato, schema.livello))
        val totale = inLettere(schema.parole.size)
        val (prima, seconda) = schema.parole.map { it.caselle(10) }

        trascina(prima.first(), prima[prima.size - 2], 10) // una lettera in meno
        trascina(prima.first(), prima.last(), 10, interrotto = true)
        compare("Trascina dalla prima all’ultima lettera")
        trascina(prima.last(), prima.first(), 10); compare("Una parola su $totale")
        regola.onNodeWithText(schema.parole[0].testo).assert(hasStateDescription("trovata"))
        griglia.performTouchInput { click(Offset((seconda.first() % 10 + 0.5f) * width / 10, (seconda.first() / 10 + 0.5f) * height / 10)) }
        compare("Ora tocca l’ultima lettera della parola")
        griglia.performTouchInput { click(Offset((seconda.last() % 10 + 0.5f) * width / 10, (seconda.last() / 10 + 0.5f) * height / 10)) }
        compare("Due parole su $totale")

        // Una parola che non è in elenco si annuncia, si aggiunge sotto e non conta.
        val (nuova, mossa) = (aperte().single().partita as PartitaCrucipuzzle).nascoste(conosciute).entries.first()
        trascina(mossa.da, mossa.a, 10); compare("$nuova: non era in elenco"); compare("FUORI ELENCO")
        regola.onNodeWithText(nuova).assertExists()
        trascina(mossa.da, mossa.a, 10); compare("Due parole su $totale")

        regola.activityRule.scenario.recreate(); compare("Due parole su $totale")
        regola.onNodeWithText(nuova).assertExists()
        regola.onNodeWithContentDescription("Indietro").performClick()
        compare("Due parole su $totale."); compare("STORIA · MEDIO")
        premi("Crucipuzzle: riprendi"); compare("Due parole su $totale")

        // Un aiuto in due gradini sulla terza parola, e la seconda metà delle parole con trascinamenti veloci.
        val terza = schema.parole[2].testo
        tocca(terza); compare("Posso cerchiare la sua prima lettera nella griglia.")
        indietro(); compare("Tocca una parola per un aiuto") // toglie l'aiuto, non la partita
        tocca(terza); tocca("Prima lettera"); compare("La prima lettera è cerchiata nella griglia.")
        tocca("Tutta la parola"); compare("Tre parole su $totale")
        for (n in schema.parole.drop(3)) n.caselle(10).let { trascina(it.first(), it.last(), 10, veloce = true) }
        compare("Trovate tutte: ora scrivi la chiave")

        val chiave = lettere(schema.chiave.testo)
        fun casella(posto: Int) = regola.onNodeWithContentDescription("Chiave, casella ${posto + 1}:", substring = true)
        fun batti(lettera: Char) = regola.onNodeWithContentDescription("Lettera $lettera").performClick()
        casella(0).performClick(); chiave.dropLast(1).forEach(::batti)
        batti(if (chiave.last() == 'X') 'Y' else 'X'); compare("La chiave non è giusta")
        indietro(); compare(terza) // chiude la tastiera
        regola.onNodeWithContentDescription("Indietro").performClick(); compare("Manca solo la chiave.")
        premi("Crucipuzzle: riprendi"); compare("La chiave non è giusta")
        casella(chiave.lastIndex).performClick(); premi("Cancella"); compare("Trovate tutte: ora scrivi la chiave")
        batti(chiave.last()); compare("RISOLTO"); compare("Aiuti usati: 1"); compare("Parole fuori elenco: 1")
        regola.onNodeWithText(schema.chiave.testo).assertExists()
        regola.waitUntil(5_000) { aperte().isEmpty() }
        tocca("Nuova"); compare("Trascina dalla prima all’ultima lettera")
        val altro = (aperte().single().partita as PartitaCrucipuzzle).schema
        assertEquals(listOf(Tema.STORIA, 10, Livello.MEDIO), listOf(altro.tema, altro.lato, altro.livello))
        assertNotEquals(schema.chiave, altro.chiave)
    }

    /** Dal menu si capisce se la griglia si vede tutta. */
    private fun intera(si: Boolean) {
        premi("Menu"); compare(if (si) "Ingrandisci la griglia" else "Griglia intera"); indietro(); regola.waitForIdle()
    }

    @Test fun `in un cruciverba si verifica, si chiede aiuto e si segnala una definizione`() {
        premi("Parole crociate: nuova"); compare("Inizia"); tocca("9×9"); tocca("Facile"); tocca("Inizia")
        regola.waitUntil(10_000) { runCatching { griglia.assertExists() }.isSuccess }
        fun partita() = aperte().single().partita as PartitaCrociate
        fun salvata(cosa: String, vero: (PartitaCrociate) -> Boolean) = regola.waitUntil(cosa, 5_000) { vero(partita()) }
        val schema = partita().schema

        // Finché non c'è niente da controllare le scelte sono spente; Indietro torna ai comandi senza uscire.
        tocca("Verifica"); compare("Che cosa controllo?"); regola.onNodeWithContentDescription("Controlla tutto").assertIsNotEnabled()
        indietro(); compare("Annulla")
        val prima = schema.caselle[0]
        regola.onNodeWithContentDescription("Lettera ${if (schema.griglia[prima[0]] == 'Z') 'Q' else 'Z'}").performClick()
        tocca("Verifica"); premi("Controlla tutto"); compare("Una lettera sbagliata"); compare("Annulla")
        salvata("segnata") { it.stato.sbagliate == setOf(prima[0]) }

        // Gli aiuti: la parola è stampata, e finita la partita si contano.
        tocca("Aiuto"); premi("Scrivi la parola"); salvata("parola scritta") { it.completa(0) && it.aiuti == 1 && it.stato.sbagliate.isEmpty() }

        // Una definizione segnalata: tenendola premuta, con la domanda. Ne compare un'altra.
        fun corrente() = partita().let { it.schema.parole[it.corrente] to it.definizioni(it.corrente).last() }
        while (corrente().first.altre.isEmpty()) { val qui = partita().corrente; premi("Parola successiva"); salvata("parola dopo") { it.corrente != qui } }
        val (parola, definizione) = corrente()
        regola.onNodeWithText(parola.siLegge(definizione)).performTouchInput { longClick() }
        compare("Segnalare la definizione?"); tocca("Segnala")
        compare(parola.siLegge(parola.altre[0])); salvata("sostituita") { definizione !in it.definizioni(it.corrente) }
        tocca("Aiuto"); if (parola.altre.size > 1) {
            premi("Un’altra definizione"); salvata("altra definizione") { it.aiuti == 2 }; tocca("Elenco")
            regola.onNodeWithText("${parola.siLegge(parola.altre[0])}\n${parola.siLegge(parola.altre[1])}").assertExists(); indietro()
        } else { regola.onNodeWithContentDescription("Un’altra definizione").assertIsNotEnabled(); tocca("Chiudi") }

        // Dalle impostazioni si rivede e si riammette.
        regola.onNodeWithContentDescription("Indietro").performClick(); tocca("Impostazioni"); compare("Definizioni segnalate: 1")
        tocca("Definizioni segnalate: 1"); compare(definizione); compare(parola.p)
        premi("Riammetti $definizione"); regola.waitUntil(5_000) { regola.onAllNodesWithText(definizione).fetchSemanticsNodes().isEmpty() }
        regola.onNodeWithContentDescription("Indietro").performClick(); compare("Definizioni segnalate")
    }

    @Test fun `la guida si apre in ogni gioco, e Indietro torna alla partita`() {
        for ((gioco, parte) in listOf("Sudoku" to "Le tre zone", "Crucipuzzle" to "La chiave", "Parole crociate" to "Penna e matita")) {
            premi("$gioco: nuova"); compare("Inizia"); tocca("Inizia")
            regola.waitUntil(10_000) { regola.onAllNodesWithContentDescription("Come si gioca").fetchSemanticsNodes().isNotEmpty() }
            regola.onNodeWithText("Come si gioca").assertDoesNotExist() // mai da sola
            premi("Come si gioca"); compare("Come si gioca"); regola.onNodeWithText(parte).assertExists()
            indietro(); regola.waitForIdle(); regola.onNodeWithText("Come si gioca").assertDoesNotExist()
            regola.onNodeWithContentDescription("Indietro").performClick(); compare("CRUCIDIANO")
        }
    }

    @Test fun `un cruciverba si gioca con tastiera, frecce, elenco e zoom, e si ritrova dov'era`() {
        premi("Parole crociate: nuova"); compare("Inizia")
        tocca("13×13"); tocca("Medio"); compare("Qualche parola rara e definizioni meno scontate."); tocca("Inizia")
        regola.waitUntil(10_000) { runCatching { griglia.assertExists() }.isSuccess }
        fun partita() = aperte().single().partita as PartitaCrociate
        val schema = partita().schema
        assertEquals(listOf(13, Livello.MEDIO), listOf(schema.lato, schema.livello))
        fun nome(parola: Int) = schema.parole[parola].run { "$n ${dir.nome.uppercase()}" }
        fun casella(c: Int, contenuto: String) = griglia.assertContentDescriptionEquals("Griglia, riga ${c / 13 + 1}, colonna ${c % 13 + 1}: $contenuto")
        fun punto(c: Int) = griglia.performTouchInput { click(Offset((c % 13 + 0.5f) * width / 13, (c / 13 + 0.5f) * height / 13)) }
        fun batti(lettera: Char) = regola.onNodeWithContentDescription("Lettera $lettera").performClick()

        // Una casella dove si incrociano due parole: un secondo tocco cambia direzione, e così la definizione.
        val incrocio = schema.bianche.first { c -> Verso.entries.all { schema.parola(c, it) != null } && c > 40 }
        val (orizzontale, verticale) = Verso.entries.map { schema.parola(incrocio, it)!! }
        punto(incrocio); casella(incrocio, "vuota"); compare(nome(orizzontale)); compare(schema.parole[orizzontale].siLegge())
        punto(incrocio); compare(nome(verticale))
        tocca(schema.parole[verticale].siLegge()); compare(nome(orizzontale))
        premi("Parola successiva"); compare(nome(orizzontale + 1))
        premi("Parola precedente"); compare(nome(orizzontale))
        punto(schema.griglia.indexOf('#')); compare(nome(orizzontale)) // una casella nera non fa niente

        // L'elenco si apre dal comando o trascinando in su la definizione; Indietro chiude solo quello.
        tocca("Elenco"); compare("Definizioni"); indietro(); regola.onNodeWithText("Definizioni").assertDoesNotExist()
        regola.onNodeWithText(schema.parole[orizzontale].siLegge()).performTouchInput { swipeUp(startY = centerY, endY = centerY - 200f) }
        compare("Definizioni"); compare("Orizzontali")
        val ultima = schema.parole.lastIndex
        regola.onNodeWithText(schema.parole[ultima].siLegge()).performScrollTo().performClick()
        regola.onNodeWithText("Definizioni").assertDoesNotExist(); compare(nome(ultima))

        // A matita, poi ingrandita: con un dito si sposta, e il tocco trova la casella che si vede.
        tocca("Matita"); schema.parole[ultima].p.forEach(::batti)
        fun menu(voce: String) { premi("Menu"); compare(voce); tocca(voce) }
        menu("Ingrandisci la griglia"); intera(false)
        val prima = schema.caselle[ultima].last()
        casella(prima, "${schema.griglia[prima]}")
        griglia.performTouchInput { swipe(center, center + Offset(width * 0.9f, height * 0.9f)) }
        casella(prima, "${schema.griglia[prima]}")
        repeat(2) { griglia.performTouchInput { swipe(Offset(width * 0.1f, height * 0.1f), Offset(width * 0.9f, height * 0.9f)) } }
        // Ora si vede l'angolo in alto a sinistra, con le caselle da 48 dp.
        val angolo = schema.bianche.first()
        griglia.performTouchInput { click(Offset((angolo + 0.5f) * 48.dp.toPx(), 24.dp.toPx())) }; casella(angolo, "vuota")
        menu("Griglia intera"); intera(true)
        griglia.performTouchInput { pinch(center - Offset(50f, 0f), center - Offset(400f, 0f), center + Offset(50f, 0f), center + Offset(400f, 0f)) }
        intera(false); casella(angolo, "vuota"); menu("Griglia intera"); intera(true)

        regola.waitUntil(5_000) { partita().complete == 1 }
        assertEquals(true, partita().stato.matita)
        regola.activityRule.scenario.recreate(); compare("Annulla")
        tocca("Annulla"); regola.waitUntil(5_000) { partita().complete == 0 }; tocca("Ripeti")
        regola.onNodeWithContentDescription("Indietro").performClick(); compare("13×13 · MEDIO")
        premi("Parole crociate: riprendi")
        regola.waitUntil(5_000) { runCatching { casella(prima, "${schema.griglia[prima]}") }.isSuccess }

        for (c in schema.bianche.filter { it !in schema.caselle[ultima] }) { if (partita().stato.casella != c) punto(c); batti(schema.griglia[c]) }
        compare("RISOLTO"); regola.waitUntil(5_000) { aperte().isEmpty() }
        tocca("Nuova"); regola.waitUntil(10_000) { aperte().size == 1 }
        assertEquals(listOf(13, Livello.MEDIO), partita().schema.run { listOf(lato, livello) })
        assertNotEquals(schema, partita().schema)
    }
}
