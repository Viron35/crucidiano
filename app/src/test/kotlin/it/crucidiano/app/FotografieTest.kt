package it.crucidiano.app

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.github.takahirom.roborazzi.captureRoboImage
import it.crucidiano.app.aggiornamento.Aggiornamento
import it.crucidiano.app.aggiornamento.SezioneAggiornamenti
import it.crucidiano.app.aspetto.LocalPenna
import it.crucidiano.app.aspetto.Penna
import it.crucidiano.app.aspetto.carta
import it.crucidiano.app.copia.AzioniCopia
import it.crucidiano.app.copia.SchermataTroppe
import it.crucidiano.app.copia.StatoCopia
import it.crucidiano.app.crociate.CrociateAperte
import it.crucidiano.app.crociate.SceltaCrociate
import it.crucidiano.app.crociate.SchermataNuoveCrociate
import it.crucidiano.app.crociate.siLegge
import it.crucidiano.app.crucipuzzle.CrucipuzzleAperto
import it.crucidiano.app.crucipuzzle.SceltaCrucipuzzle
import it.crucidiano.app.crucipuzzle.SchermataNuovoCrucipuzzle
import it.crucidiano.app.dati.Esito
import it.crucidiano.app.dati.Finita
import it.crucidiano.app.dati.Importazione
import it.crucidiano.app.dati.PartitaAperta
import it.crucidiano.app.dati.PartitaSalvata
import it.crucidiano.app.dati.Riepilogo
import it.crucidiano.app.dati.Segnalazione
import it.crucidiano.app.finite.SchermataCronologia
import it.crucidiano.app.finite.SchermataRivista
import it.crucidiano.app.finite.SchermataStatistiche
import it.crucidiano.app.impostazioni.Impostazioni
import it.crucidiano.app.impostazioni.Mano
import it.crucidiano.app.impostazioni.Pagina
import it.crucidiano.app.impostazioni.SchermataImpostazioni
import it.crucidiano.app.impostazioni.SchermataSegnalate
import it.crucidiano.app.impostazioni.TempoCreazione
import it.crucidiano.app.informazioni.SchermataInformazioni
import it.crucidiano.app.partita.Fine
import it.crucidiano.app.partita.NuovaPartita
import it.crucidiano.app.partita.SchermataAperte
import it.crucidiano.app.partita.StatoPartita.Aperta
import it.crucidiano.app.prima.PrimaPagina
import it.crucidiano.app.prima.Uscite
import it.crucidiano.app.sudoku.SchermataNuovoSudoku
import it.crucidiano.app.sudoku.SudokuAperto
import it.crucidiano.motori.Gioco
import it.crucidiano.motori.Livello
import it.crucidiano.motori.crociate.Ambito
import it.crucidiano.motori.crociate.PartitaCrociate
import it.crucidiano.motori.crociate.generaCrociate
import it.crucidiano.motori.crucipuzzle.PartitaCrucipuzzle
import it.crucidiano.motori.crucipuzzle.Tema
import it.crucidiano.motori.crucipuzzle.conosciute
import it.crucidiano.motori.crucipuzzle.generaCrucipuzzle
import it.crucidiano.motori.sudoku.Gradino
import it.crucidiano.motori.sudoku.Mossa
import it.crucidiano.motori.sudoku.PartitaSudoku
import it.crucidiano.motori.sudoku.Tecnica
import it.crucidiano.motori.sudoku.generaSudoku
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.time.LocalDate
import java.time.ZoneId
import kotlin.random.Random
import it.crucidiano.motori.crociate.Mossa as MossaCrociate
import it.crucidiano.motori.crucipuzzle.Mossa as MossaCrucipuzzle

/** I quattro formati della specifica, in dp e densità reali. */
enum class Formato(val qualificatori: String) {
    S24_S25_S26("w360dp-h780dp-port-480dpi"),
    S26_ULTRA("w384dp-h832dp-port-600dpi"),
    TAB_VERTICALE("w753dp-h1205dp-port-340dpi"),
    TAB_ORIZZONTALE("w1205dp-h753dp-land-340dpi"),
}

/** Telefoni e tablet stanno in due classi perché Gradle le prova insieme: così si aspetta la metà. */
class FotografieTelefonoTest(formato: Formato, carattere: Float) : FotografieTest(formato, carattere) {
    companion object {
        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0} {1}")
        fun casi() = casi(Formato.S24_S25_S26, Formato.S26_ULTRA)
    }
}

class FotografieTabletTest(formato: Formato, carattere: Float) : FotografieTest(formato, carattere) {
    companion object {
        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0} {1}")
        fun casi() = casi(Formato.TAB_VERTICALE, Formato.TAB_ORIZZONTALE)
    }
}

/** Criterio C7: fotografie di ogni schermata, anche con il carattere di sistema al 130%. */
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
abstract class FotografieTest(private val formato: Formato, private val carattere: Float) {
    @get:Rule val regola = createComposeRule()

    @Composable
    private fun Sudoku(stato: Aperta<PartitaSudoku>, impostazioni: Impostazioni = Impostazioni()) =
        SudokuAperto(stato, impostazioni, {}, {}, {}, {}, tempo = { 751_000 })

    /** [prima] tocca ciò che serve ad arrivare alla situazione da fotografare. */
    private fun fotografa(
        nome: String, penna: Penna = Penna.BLU, prima: ComposeContentTestRule.() -> Unit = {}, contenuto: @Composable () -> Unit,
    ) {
        RuntimeEnvironment.setQualifiers(formato.qualificatori)
        RuntimeEnvironment.setFontScale(carattere)
        regola.setContent {
            CompositionLocalProvider(LocalPenna provides penna) {
                Box(Modifier.fillMaxSize().carta()) { contenuto() }
            }
        }
        regola.prima()
        controllaTesti()
        regola.onRoot().captureRoboImage("build/fotografie/$nome-$formato-${(carattere * 100).toInt()}.png")
    }

    /** Ogni testo ci sta per intero e nessuna parola va a capo a metà. */
    private fun controllaTesti() {
        val testi = regola.onAllNodes(hasText("", substring = true), useUnmergedTree = true).fetchSemanticsNodes()
            .filter { it.layoutInfo.isPlaced } // i comandi coperti da un aiuto non si vedono
        assertTrue("Nessun testo trovato", testi.size > 2)
        for (nodo in testi) {
            val misure = mutableListOf<TextLayoutResult>()
            nodo.config[SemanticsActions.GetTextLayoutResult].action!!(misure)
            val misura = misure.single()
            val testo = misura.layoutInput.text.text
            val riga = (0 until misura.lineCount).maxOf { misura.getLineRight(it) - misura.getLineLeft(it) }
            assertTrue("Tagliato in altezza: $testo", misura.multiParagraph.height <= misura.size.height + 1)
            assertTrue("Tagliato in larghezza: $testo", riga <= misura.size.width + 1)
            for (n in 0 until misura.lineCount - 1) {
                val fine = misura.getLineEnd(n)
                assertTrue("Parola spezzata: $testo", testo[fine - 1].isWhitespace())
            }
        }
    }

    @Test fun primaPagina() = fotografa("prima") { PrimaPagina(emptyList(), Uscite()) }

    @Test fun primaPaginaInCorso() = fotografa("prima-in-corso") { PrimaPagina(esempi.take(3) + crucipuzzleAperti + crociateAperte, Uscite()) }

    /** Con cinque partite per gioco o nessuna, i testi più lunghi e le barre di Android, la pagina sta tutta nello schermo. */
    @Test fun primaPaginaPiena() {
        val aperte = mutableStateOf(cinquePerGioco)
        fotografa("prima-piena") {
            Box(Modifier.padding(top = 40.dp, bottom = 48.dp)) { PrimaPagina(aperte.value, Uscite()) }
        }
        if (carattere == 1f) for (giochi in listOf(Gioco.entries, emptyList()) + Gioco.entries.map(::listOf)) {
            aperte.value = cinquePerGioco.filter { it.gioco in giochi }
            regola.waitForIdle()
            val scorre = regola.onNode(SemanticsMatcher.keyIsDefined(SemanticsProperties.VerticalScrollAxisRange))
                .fetchSemanticsNode().config[SemanticsProperties.VerticalScrollAxisRange].maxValue()
            assertEquals("La prima pagina scorre con partite aperte in $giochi", 0f, scorre)
        }
    }

    @Test fun nuovoSudoku() = fotografa("nuovo") { SchermataNuovoSudoku(NuovaPartita(Livello.MEDIO), {}, {}, {}, {}) }

    @Test fun nuovoInCorso() = fotografa("nuovo-in-corso", prima = { mainClock.advanceTimeBy(1_100) }) {
        SchermataNuovoSudoku(NuovaPartita(Livello.ESPERTO, inCorso = true), {}, {}, {}, {})
    }

    @Test fun sudokuInCorso() = fotografa("sudoku") { Sudoku(Aperta(inCorso), Impostazioni(cronometro = true)) }

    /** Il caso peggiore per le note: un Esperto appena iniziato, con tutti i candidati. */
    @Test fun sudokuPienoDiNote() = fotografa("sudoku-note") { Sudoku(Aperta(nuova(Livello.ESPERTO, 2).applica(Mossa.RiempiNote))) }

    @Test fun sudokuConConflitto() = fotografa("sudoku-conflitto", Penna.ROSSA) { Sudoku(Aperta(pienaConErrore)) }

    @Test fun sudokuRisolto() = fotografa("sudoku-risolto") {
        Sudoku(Aperta(risolta, Fine(Esito.FINITA, 751_000, 0)))
    }

    @Test fun sudokuSoluzione() = fotografa("sudoku-soluzione", Penna.NERA) {
        Sudoku(Aperta(inCorso, Fine(Esito.CHIUSA, 751_000, 0)))
    }

    @Test fun sudokuMenu() = fotografa("sudoku-menu", prima = { onNodeWithContentDescription("Menu").performClick() }) {
        Sudoku(Aperta(inCorso))
    }

    @Test fun sudokuAiutoDove() = fotografa("sudoku-aiuto-1") { Sudoku(Aperta(conAiuto(Tecnica.SINGOLO_NASCOSTO_RIQUADRO, Gradino.DOVE))) }

    @Test fun sudokuAiutoPerche() = fotografa("sudoku-aiuto-2") {
        Sudoku(Aperta(conAiuto(Tecnica.SINGOLO_NASCOSTO_RIQUADRO, Gradino.PERCHE)))
    }

    /** La spiegazione più lunga, con i candidati da escludere. */
    @Test fun sudokuAiutoLungo() = fotografa("sudoku-aiuto-lungo") { Sudoku(Aperta(conAiuto(Tecnica.SKYSCRAPER, Gradino.PERCHE))) }

    @Test fun sudokuAiutoCoppia() = fotografa("sudoku-aiuto-coppia", Penna.ROSSA) {
        Sudoku(Aperta(conAiuto(Tecnica.COPPIA_NASCOSTA, Gradino.PERCHE)), Impostazioni(mano = Mano.SINISTRA))
    }

    @Test fun sudokuAiutoFatto() = fotografa("sudoku-aiuto-3") { Sudoku(Aperta(conAiuto(Tecnica.CANDIDATI_BLOCCATI, Gradino.MOSSA))) }

    @Test fun sudokuAiutoErrore() = fotografa("sudoku-aiuto-errore") { Sudoku(Aperta(pienaConErrore.applica(Mossa.ChiediAiuto))) }

    @Test fun sudokuManoSinistraECifraAttiva() = fotografa("sudoku-sinistra") {
        Sudoku(Aperta(inCorso.applica(Mossa.CambiaMatita).applica(Mossa.Tieni(8))), Impostazioni(mano = Mano.SINISTRA))
    }

    @Test fun sudokuVerificato() = fotografa("sudoku-verifica") { Sudoku(Aperta(pienaConErrore.applica(Mossa.Verifica))) }

    @Test fun sudokuAperti() = fotografa("aperti") { SchermataAperte(Gioco.SUDOKU, esempi, true, {}, {}, {}) }

    @Test fun sudokuDaChiudere() = fotografa(
        "aperti-domanda", prima = { onAllNodesWithText("Chiudi")[0].performClick() },
    ) { SchermataAperte(Gioco.SUDOKU, esempi.take(2), false, {}, {}, {}) }

    @Composable
    private fun Crucipuzzle(stato: Aperta<PartitaCrucipuzzle>, impostazioni: Impostazioni = Impostazioni()) =
        CrucipuzzleAperto(stato, impostazioni, {}, {}, {}, {}, tempo = { 312_000 })

    @Test fun nuovoCrucipuzzle() = fotografa("crucipuzzle-nuovo") {
        SchermataNuovoCrucipuzzle(NuovaPartita(SceltaCrucipuzzle(Tema.CUCINA, 10, Livello.MEDIO)), {}, {}, {}, {})
    }

    @Test fun crucipuzzleOtto() = fotografa("crucipuzzle-8") { Crucipuzzle(Aperta(crucipuzzle(Tema.CUCINA, 8, Livello.FACILE, 3))) }

    /** Con il dito ancora giù su una parola. */
    @Test fun crucipuzzleInCorso() = crucipuzzle(Tema.GEOGRAFIA, 10, Livello.DIFFICILE, 7).let { partita ->
        val caselle = partita.schema.parole.last().caselle(10)
        fotografa(
            "crucipuzzle-10",
            prima = {
                onNodeWithContentDescription("Griglia", substring = true).performTouchInput {
                    fun centro(c: Int) = Offset((c % 10 + 0.5f) * width / 10, (c / 10 + 0.5f) * height / 10)
                    down(centro(caselle.first())); moveTo(centro(caselle.last()))
                }
                mainClock.advanceTimeBy(100)
            },
        ) { Crucipuzzle(Aperta(partita), Impostazioni(cronometro = true)) }
    }

    /** L'elenco più lungo. */
    @Test fun crucipuzzleDodici() = fotografa("crucipuzzle-12", Penna.ROSSA) {
        Crucipuzzle(Aperta(crucipuzzle(Tema.MISTO, 12, Livello.MEDIO, 12)), Impostazioni(mano = Mano.SINISTRA))
    }

    @Test fun crucipuzzleParoleLunghe() = fotografa("crucipuzzle-parole-lunghe") { Crucipuzzle(Aperta(paroleLunghe)) }

    /** Le parole fuori elenco: l'ultima è appena stata segnata. */
    @Test fun crucipuzzleFuoriElenco() {
        val partita = crucipuzzle(Tema.MISTO, 12, Livello.DIFFICILE, 11).conFuori(4)
        var stato by mutableStateOf(partita.copy(stato = partita.stato.copy(fuori = partita.stato.fuori.dropLast(1))))
        fotografa("crucipuzzle-fuori", prima = { stato = partita; waitForIdle() }) { Crucipuzzle(Aperta(stato)) }
    }

    @Test fun crucipuzzleRisoltoConFuori() = fotografa("crucipuzzle-risolto-fuori", Penna.ROSSA) {
        Crucipuzzle(Aperta(crucipuzzle(Tema.NATURA, 10, Livello.MEDIO, 99).conFuori(3), Fine(Esito.FINITA, 252_000, 1)))
    }

    @Test fun crucipuzzleTutteTrovate() = fotografa("crucipuzzle-trovate") {
        Crucipuzzle(Aperta(crucipuzzle(Tema.NATURA, 10, Livello.MEDIO, 99)))
    }

    /** La frase più lunga, scritta a metà. */
    @Test fun crucipuzzleChiave() = fotografa("crucipuzzle-chiave") {
        Crucipuzzle(Aperta(frasePiuLunga.scrivi("LAPRI")))
    }

    @Test fun crucipuzzleChiaveSbagliata() = fotografa("crucipuzzle-chiave-sbagliata", Penna.ROSSA) {
        val partita = crucipuzzle(Tema.CUCINA, 8, Livello.DIFFICILE, 5)
        Crucipuzzle(Aperta(partita.scrivi("ABCDEFGHIJ".take(partita.schema.rimaste.size))), Impostazioni(mano = Mano.SINISTRA))
    }

    /** Il primo gradino dell'aiuto è già sulla griglia, insieme a una parola segnata dall'app. */
    @Test fun crucipuzzleAiuto() = fotografa("crucipuzzle-aiuto") {
        val partita = crucipuzzle(Tema.GEOGRAFIA, 12, Livello.DIFFICILE, 7).aiuta(9).aiuta(9).aiuta(12)
        Crucipuzzle(Aperta(partita))
    }

    @Test fun crucipuzzleRisolto() = fotografa("crucipuzzle-risolto") {
        Crucipuzzle(Aperta(crucipuzzle(Tema.STORIA, 10, Livello.MEDIO, 99), Fine(Esito.FINITA, 312_000, 2)))
    }

    @Test fun crucipuzzleSoluzione() = fotografa("crucipuzzle-soluzione", Penna.NERA) {
        Crucipuzzle(Aperta(crucipuzzle(Tema.CINEMA, 12, Livello.DIFFICILE, 6), Fine(Esito.CHIUSA, 312_000, 0)))
    }

    @Test fun crucipuzzleAperti() = fotografa("crucipuzzle-aperti") {
        SchermataAperte(Gioco.CRUCIPUZZLE, crucipuzzleAperti, false, {}, {}, {})
    }

    @Test fun crucipuzzleNuovoEstremo() = fotografa("estremo-nuovo") {
        SchermataNuovoCrucipuzzle(NuovaPartita(SceltaCrucipuzzle(Tema.CUCINA, 12, Livello.ESTREMO)), {}, {}, {}, {})
    }

    @Test fun estremoVuoto() = fotografa("estremo-vuoto") { Crucipuzzle(Aperta(crucipuzzle(Tema.NATURA, 8, Livello.ESTREMO, 0))) }

    /** Quasi alla fine, con la griglia che ha più parole, qualcuna in più e una lettera appena cerchiata. */
    @Test fun estremoSuggerito() {
        var stato by mutableStateOf(estremoLungo.trovate(24).conFuori(4))
        fotografa("estremo-suggerito", prima = {
            stato = stato.suggeribili.last().let { stato.applica(MossaCrucipuzzle.Suggerisci(it)) }; waitForIdle()
        }) { Crucipuzzle(Aperta(stato), Impostazioni(cronometro = true)) }
    }

    @Test fun estremoInCorso() = fotografa("estremo-in-corso", Penna.ROSSA) {
        Crucipuzzle(Aperta(crucipuzzle(Tema.CUCINA, 12, Livello.ESTREMO, 11).conFuori(2)), Impostazioni(mano = Mano.SINISTRA))
    }

    @Test fun estremoDaConsegnare() = fotografa("estremo-consegna", prima = { tocca("Consegna") }) {
        Crucipuzzle(Aperta(crucipuzzle(Tema.CUCINA, 12, Livello.ESTREMO, 19)))
    }

    @Test fun estremoConsegnato() = fotografa("estremo-consegnato") {
        Crucipuzzle(Aperta(crucipuzzle(Tema.CUCINA, 12, Livello.ESTREMO, 19).conFuori(3), Fine(Esito.FINITA, 1_123_000, 1)))
    }

    /** Ne mancano tante: l'elenco scorre e il resto si vede tutto. */
    @Test fun estremoConsegnatoSubito() = fotografa("estremo-consegnato-subito", Penna.NERA) {
        Crucipuzzle(Aperta(estremoLungo.trovate(1).conFuori(2), Fine(Esito.FINITA, 3_723_000, 12)))
    }

    @Test fun estremoRisolto() = fotografa("estremo-risolto") {
        Crucipuzzle(Aperta(estremoFrase.trovate(99).conFuori(3), Fine(Esito.FINITA, 3_723_000, 2)))
    }

    @Test fun rivistaEstremo() = fotografa("rivista-estremo") {
        SchermataRivista(finite[2], crucipuzzle(Tema.CUCINA, 12, Livello.ESTREMO, 19).conFuori(3), Impostazioni(), {}, oggi)
    }

    @Test fun rivistaEstremoRisolto() = fotografa("rivista-estremo-risolto", Penna.ROSSA) {
        SchermataRivista(finite[2], estremoFrase.trovate(99), Impostazioni(), {}, oggi)
    }

    @Composable
    private fun Crociate(stato: Aperta<PartitaCrociate>, impostazioni: Impostazioni = Impostazioni()) =
        CrociateAperte(stato, impostazioni, {}, {}, {}, {}, tempo = { 1_123_000 })

    /** Apre la guida e, se serve, scorre fino a [fino]. */
    private fun ComposeContentTestRule.apriGuida(fino: String? = null) {
        onNodeWithContentDescription("Come si gioca").performClick()
        mainClock.advanceTimeBy(300)
        if (fino != null) onNodeWithText(fino, substring = true, useUnmergedTree = true).performScrollTo()
    }

    @Test fun guidaSudoku() = fotografa("guida-sudoku", prima = { apriGuida() }) { Sudoku(Aperta(inCorso), Impostazioni(cronometro = true)) }

    @Test fun guidaSudokuSotto() = fotografa("guida-sudoku-sotto", Penna.ROSSA, prima = { apriGuida("Figure rare") }) { Sudoku(Aperta(inCorso)) }

    @Test fun guidaCrucipuzzle() = fotografa("guida-crucipuzzle", prima = { apriGuida() }) {
        Crucipuzzle(Aperta(crucipuzzle(Tema.CUCINA, 8, Livello.FACILE, 3)))
    }

    @Test fun guidaEstremo() = fotografa("guida-estremo", prima = { apriGuida() }) { Crucipuzzle(Aperta(crucipuzzle(Tema.CUCINA, 8, Livello.ESTREMO, 3))) }

    @Test fun guidaEstremoSotto() = fotografa("guida-estremo-sotto", Penna.ROSSA, prima = { apriGuida("Senza elenco: le parole") }) {
        Crucipuzzle(Aperta(crucipuzzle(Tema.CUCINA, 8, Livello.ESTREMO, 3)))
    }

    @Test fun guidaCrociate() = fotografa("guida-crociate", prima = { apriGuida() }) { Crociate(Aperta(crociate(9, Livello.FACILE, 6))) }

    @Test fun guidaCrociateSotto() = fotografa("guida-crociate-sotto", Penna.NERA, prima = { apriGuida("Anche parole rare") }) {
        Crociate(Aperta(crociate(9, Livello.DIFFICILE, 6)))
    }

    @Test fun nuoveCrociate() = fotografa("crociate-nuove") {
        SchermataNuoveCrociate(NuovaPartita(SceltaCrociate(13, Livello.MEDIO)), {}, {}, {}, {})
    }

    @Test fun crociateNove() = fotografa("crociate-9") { Crociate(Aperta(crociate(9, Livello.FACILE, 6))) }

    @Test fun crociateUndici() = fotografa("crociate-11") {
        Crociate(Aperta(crociate(11, Livello.DIFFICILE, 20)), Impostazioni(cronometro = true))
    }

    /** Sul telefono si vede tutta la griglia, con le caselle più piccole. */
    @Test fun crociateTredici() = fotografa("crociate-13", Penna.ROSSA) {
        Crociate(Aperta(crociate(13, Livello.MEDIO, 30).applica(MossaCrociate.CambiaMatita)), Impostazioni(mano = Mano.SINISTRA))
    }

    /** Solo il telefono ha lo zoom e il foglio con le definizioni. */
    @Test fun crociateIngrandite() = fotografa(
        "crociate-zoom", prima = { onNodeWithContentDescription("Menu").performClick(); mainClock.advanceTimeBy(100); tocca("Ingrandisci la griglia") },
    ) { Crociate(Aperta(crociate(13, Livello.MEDIO, 30))) }

    @Test fun crociateMenu() = fotografa("crociate-menu", prima = { onNodeWithContentDescription("Menu").performClick() }) {
        Crociate(Aperta(crociate(13, Livello.MEDIO, 30)))
    }

    /** Due lettere e una parola scritte dagli aiuti, due sbagli trovati da Verifica, una definizione in più. */
    private val aiutata by lazy {
        val p = crociate(11, Livello.FACILE, 14)
        val s = p.schema
        val vuote = s.parole.indices.filter { i -> s.caselle[i].all { p.lettera(it) == null } }
        val ricca = vuote.maxBy { s.parole[it].altre.size * 100 + s.parole[it].p.length }
        val scritte = listOf(ricca, vuote.last()).flatMap { i -> s.caselle[i].take(1) }
        val mosse = listOf(MossaCrociate.Scegli(vuote.first { it != ricca }), MossaCrociate.SvelaParola) +
            scritte.flatMap { listOf(MossaCrociate.Scegli(s.parole.indices.first { i -> it in s.caselle[i] }), MossaCrociate.Tocca(it)) + MossaCrociate.Lettera('X') } +
            listOf(MossaCrociate.Scegli(ricca), MossaCrociate.AltraDefinizione, MossaCrociate.Successiva, MossaCrociate.SvelaLettera, MossaCrociate.Scegli(ricca))
        mosse.fold(p) { q, m -> q.applica(m) }.applica(MossaCrociate.Verifica(Ambito.TUTTO))
    }

    @Test fun crociateVerificate() = fotografa("crociate-verificate") { Crociate(Aperta(aiutata)) }

    @Test fun crociateVerifica() = fotografa("crociate-verifica", Penna.ROSSA, prima = { tocca("Verifica") }) { Crociate(Aperta(aiutata)) }

    @Test fun crociateAiuto() = fotografa("crociate-aiuto", prima = { tocca("Aiuto") }) {
        Crociate(Aperta(crociate(13, Livello.FACILE, 8)), Impostazioni(mano = Mano.SINISTRA))
    }

    @Test fun crociateElencoAiutato() = fotografa("crociate-elenco-aiutato", prima = { tocca("Elenco") }) { Crociate(Aperta(aiutata)) }

    @Test fun crociateSegnala() = fotografa(
        "crociate-segnala", prima = { onNodeWithContentDescription("Menu").performClick(); mainClock.advanceTimeBy(100); tocca("Segnala la definizione") },
    ) { Crociate(Aperta(piuLunga.applica(MossaCrociate.Scegli(piuLunga.lunga())))) }

    @Test fun crociateElenco() = fotografa("crociate-elenco", prima = { tocca("Elenco") }) {
        Crociate(Aperta(crociate(11, Livello.DIFFICILE, 20)))
    }

    /** La definizione più lunga, e la griglia piena con uno sbaglio segnato. */
    @Test fun crociateDefinizioneLunga() = fotografa("crociate-lunga") {
        val piena = piuLunga.schema.parole.indices.fold(piuLunga) { p, i -> p.scrivi(i) }
        val casella = piena.schema.bianche.last()
        val sbagliata = piena.applica(MossaCrociate.Tocca(casella)).applica(MossaCrociate.Lettera(if (piena.lettera(casella) == 'A') 'E' else 'A'))
        Crociate(Aperta(sbagliata.applica(MossaCrociate.Scegli(sbagliata.lunga()))), Impostazioni(erroriSubito = true))
    }

    @Test fun crociateRisolte() = fotografa("crociate-risolte") {
        Crociate(Aperta(crociate(11, Livello.MEDIO, 99).ripassata(), Fine(Esito.FINITA, 1_123_000, 0)))
    }

    @Test fun crociateSoluzione() = fotografa("crociate-soluzione", Penna.NERA) {
        Crociate(Aperta(crociate(13, Livello.FACILE, 25), Fine(Esito.CHIUSA, 1_123_000, 0)))
    }

    @Test fun crociateAperte() = fotografa("crociate-aperte") { SchermataAperte(Gioco.CROCIATE, crociateAperte, false, {}, {}, {}) }

    private fun ComposeContentTestRule.tocca(comando: String) { onAllNodesWithText(comando).fetchSemanticsNodes().let { if (it.isNotEmpty()) onAllNodesWithText(comando)[0].performClick() } }

    @Test fun impostazioni() = fotografa("impostazioni", Penna.ROSSA) {
        SchermataImpostazioni(Impostazioni(Penna.ROSSA), Aggiornamento.Fermo, {}, {}, StatoCopia.Ferma, AzioniCopia(), null, segnalate = 2, {}, {}, {})
    }

    @Test fun impostazioniDopoImportazione() = fotografa("impostazioni-importate", prima = { onNodeWithText("Importate dal file", substring = true).performScrollTo() }) {
        SchermataImpostazioni(
            Impostazioni(), Aggiornamento.Fermo, {}, {},
            StatoCopia.Detto("Importate dal file: 2 partite aperte, 14 partite finite, una definizione segnalata."), AzioniCopia(),
            LocalDate.of(2026, 11, 25).atTime(14, 20).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli(), segnalate = 0, {}, {}, {},
        )
    }

    @Test fun qualiTenere() = fotografa("quali-tenere", prima = { onNodeWithText("Medio, all’80%", substring = true).performClick() }) {
        fun aperta(i: Int, gioco: Gioco, livello: Livello, percento: Int, formato: String? = null, tema: Tema? = null) =
            PartitaSalvata("$gioco$i", gioco, livello, formato, tema?.name, "", "", percento, creata = 0, aggiornata = -i.toLong())
        val sudoku = List(7) { aperta(it, Gioco.SUDOKU, Livello.entries[it % 4], 95 - 15 * it) }
        val crucipuzzle = List(6) { aperta(it, Gioco.CRUCIPUZZLE, Livello.DIFFICILE, 90 - 8 * it, "12", Tema.entries[it]) }
        SchermataTroppe(Importazione.Troppe(sudoku + crucipuzzle, setOf("SUDOKU0", "SUDOKU3", "CRUCIPUZZLE1")), {}, {})
    }

    private val oggi = LocalDate.of(2026, 12, 31)
    private fun finita(
        giorniFa: Long, ora: Int, gioco: Gioco, livello: Livello, secondi: Int, formato: String? = null, tema: Tema? = null, aiuti: Int = 0,
        fuori: Int = 0, riapribile: Boolean = true, trovate: Int? = null, parole: Int? = null,
    ) = Finita(
        "$giorniFa $ora", gioco, livello, formato, tema?.name, secondi * 1000L, aiuti, fuori,
        oggi.minusDays(giorniFa).atTime(ora, 20).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli(), riapribile, trovate, parole,
    )
    private val finite = listOf(
        finita(0, 14, Gioco.CRUCIPUZZLE, Livello.MEDIO, 252, "10", Tema.NATURA, fuori = 3), finita(0, 9, Gioco.SUDOKU, Livello.DIFFICILE, 1307, aiuti = 2),
        finita(1, 23, Gioco.CRUCIPUZZLE, Livello.ESTREMO, 1123, "12", Tema.LETTERATURA, aiuti = 1, fuori = 3, trovate = 19, parole = 22),
        finita(1, 21, Gioco.CROCIATE, Livello.MEDIO, 1110, "11", aiuti = 1), finita(1, 12, Gioco.CRUCIPUZZLE, Livello.FACILE, 125, "8", Tema.CUCINA),
        finita(2, 22, Gioco.CROCIATE, Livello.DIFFICILE, 5420, "13", aiuti = 4),
        finita(2, 18, Gioco.CRUCIPUZZLE, Livello.DIFFICILE, 662, "12", aiuti = 1, fuori = 12, riapribile = false),
        finita(2, 8, Gioco.SUDOKU, Livello.ESPERTO, 3909, riapribile = false),
    )

    @Test fun cronologia() = fotografa("cronologia") { SchermataCronologia(finite, {}, {}, oggi) }

    @Test fun cronologiaVuota() = fotografa("cronologia-vuota") { SchermataCronologia(emptyList(), {}, {}, oggi) }

    @Test fun cronologiaInFondo() = fotografa("cronologia-in-fondo", prima = {
        onNode(hasScrollToIndexAction()).performScrollToIndex(finite.size + 3)
    }) { SchermataCronologia(finite, {}, {}, oggi) }

    @Test fun statistiche() = fotografa("statistiche") {
        fun riga(gioco: Gioco, livello: Livello, formato: String?, finite: Int, media: Int, migliore: Int, aiuti: Int) =
            Riepilogo(gioco, livello, formato, finite, finite * media * 1000L, migliore * 1000L, aiuti)
        SchermataStatistiche(
            listOf(
                riga(Gioco.CROCIATE, Livello.DIFFICILE, "13", 104, 4210, 3905, 131), riga(Gioco.CROCIATE, Livello.FACILE, "9", 12, 512, 301, 0),
                riga(Gioco.CROCIATE, Livello.MEDIO, "11", 8, 1210, 905, 7), riga(Gioco.SUDOKU, Livello.ESPERTO, null, 3, 4999, 3909, 22),
                riga(Gioco.SUDOKU, Livello.FACILE, null, 31, 402, 211, 1),
            ),
            emptyList(),
        ) {}
    }

    @Test fun statisticheEstremo() = fotografa("statistiche-estremo") {
        SchermataStatistiche(
            listOf(Riepilogo(Gioco.CRUCIPUZZLE, Livello.DIFFICILE, "12", 14, 14 * 902_000L, 611_000, 9)),
            List(3) { finita(it.toLong(), 8, Gioco.CRUCIPUZZLE, Livello.ESTREMO, 900, "8", trovate = 9 + it, parole = 11) } +
                List(12) { finita(it.toLong(), 9, Gioco.CRUCIPUZZLE, Livello.ESTREMO, 900, "12", aiuti = 1, trovate = 12 + it, parole = 25) },
        ) {}
    }

    @Test fun rivistaCrociate() = fotografa("rivista-crociate") {
        SchermataRivista(finite[5], crociate(9, Livello.MEDIO, 99), Impostazioni(), {}, oggi)
    }

    @Test fun rivistaCrociateGrandi() = fotografa("rivista-crociate-13", prima = {
        onNodeWithContentDescription("Griglia", substring = true).performTouchInput { click(Offset(width * 0.98f, height * 0.7f)) }
    }) { SchermataRivista(finite[5], crociate(13, Livello.DIFFICILE, 99), Impostazioni(), {}, oggi) }

    @Test fun rivistaCrucipuzzle() = fotografa("rivista-crucipuzzle", Penna.ROSSA) {
        val partita = crucipuzzle(Tema.MISTO, 12, Livello.DIFFICILE, 99).conFuori(5)
        SchermataRivista(finite[6], partita, Impostazioni(), {}, oggi)
    }

    @Test fun rivistaSudoku() = fotografa("rivista-sudoku") {
        SchermataRivista(finite[1], risolta, Impostazioni(), {}, oggi)
    }

    @Test fun rivistaRovinata() = fotografa("rivista-rovinata") { SchermataRivista(finite[1], null, Impostazioni(), {}, oggi) }

    @Test fun segnalate() = fotografa("segnalate") {
        SchermataSegnalate(
            listOf(
                Segnalazione("NEPAL", "Patria degli sherpa", 3), Segnalazione("ELETTORE", "Il principe che sceglieva l’imperatore, nel Sacro Romano Impero", 2),
                Segnalazione("CS", "Forze speciali, in breve", 1),
            ), {}, {},
        )
    }

    @Test fun nessunaSegnalata() = fotografa("segnalate-nessuna") { SchermataSegnalate(emptyList(), {}, {}) }

    /** Tutti gli stati di "Cerca aggiornamenti", uno sotto l'altro. */
    @Test fun aggiornamenti() = fotografa("aggiornamenti") {
        Pagina("Aggiornamenti", {}) {
            listOf(
                Aggiornamento.Fermo, Aggiornamento.Scarica("0.4.0", 45), Aggiornamento.Pronto("0.4.0", File("")),
                Aggiornamento.Fallito("GitHub non accetta più la chiave dell’app: la prossima versione va installata a mano."),
                Aggiornamento.GiaUltima, Aggiornamento.Assente,
            ).forEach { Spacer(Modifier.height(16.dp)); SezioneAggiornamenti(it) {} }
        }
    }

    @Test fun informazioni() = fotografa("informazioni") {
        SchermataInformazioni(
            listOf(TempoCreazione(Livello.MEDIO, 410, 13)), listOf(TempoCreazione(Livello.DIFFICILE, 25, 12)),
            listOf(TempoCreazione(Livello.ESPERTO, 340), TempoCreazione(Livello.FACILE, 12)),
        ) {}
    }

    companion object {
        private fun nuova(livello: Livello, seme: Int) = PartitaSudoku(generaSudoku(livello, Random(seme))!!)

        /** Riempie una parte delle caselle vuote con la cifra giusta. */
        private fun PartitaSudoku.riempi(quante: Int) = (0..80).filter { !data(it) }.shuffled(Random(5)).take(quante)
            .fold(this) { p, c -> p.scrivi(c, schema.giusta(c)) }

        private fun PartitaSudoku.scrivi(casella: Int, cifra: Int) = applica(Mossa.Seleziona(casella)).applica(Mossa.Cifra(cifra))

        private val inCorso = nuova(Livello.MEDIO, 4).applica(Mossa.RiempiNote).riempi(20).let { p ->
            p.applica(Mossa.Annulla).applica(Mossa.Seleziona((0..80).last { p.cifra(it) == 0 })).applica(Mossa.CambiaMatita)
        }
        /** Va avanti ad aiuti finché non serve quella tecnica, poi si ferma al gradino richiesto. */
        private fun conAiuto(tecnica: Tecnica, gradino: Gradino): PartitaSudoku {
            for (seme in 0..500) {
                var p = nuova(tecnica.livello, seme)
                while (!p.risolta) {
                    p = p.applica(Mossa.ChiediAiuto)
                    if (p.stato.aiuto!!.passo!!.tecnica == tecnica) return (0 until gradino.ordinal).fold(p) { q, _ -> q.applica(Mossa.AvanzaAiuto) }
                    p = p.applica(Mossa.AvanzaAiuto).applica(Mossa.AvanzaAiuto)
                }
            }
            error("Mai trovata: $tecnica")
        }

        private val risolta = nuova(Livello.ESPERTO, 4).riempi(81).let { it.copy(stato = it.stato.copy(selezione = null)) }
        private val pienaConErrore = nuova(Livello.DIFFICILE, 4).riempi(81).let { p ->
            val casella = (40..80).first { !p.data(it) }
            p.scrivi(casella, p.schema.giusta(casella) % 9 + 1)
        }
        private val esempi = Livello.entries.take(4).mapIndexed { i, l ->
            PartitaAperta("$i", Gioco.SUDOKU, l, 20 * i, nuova(l, i).riempi(10 * i))
        } + PartitaAperta("rovinata", Gioco.SUDOKU, Livello.MEDIO, 40, null)

        private val parole by lazy { runBlocking { ApplicationProvider.getApplicationContext<CrucidianoApp>().parole.await() } }

        /** Un crucipuzzle con le prime [trovate] parole già segnate. */
        private fun crucipuzzle(tema: Tema, lato: Int, livello: Livello, trovate: Int, seme: Int = 4) =
            PartitaCrucipuzzle(generaCrucipuzzle(parole, tema, lato, livello, Random(seme))!!).let { nuova ->
                nuova.schema.parole.take(trovate).map { it.caselle(lato) }
                    .fold(nuova) { p, c -> p.applica(MossaCrucipuzzle.Traccia(c.first(), c.last())) }
            }

        private fun PartitaCrucipuzzle.trovate(quante: Int) = schema.parole.shuffled(Random(3)).take(quante).map { it.caselle(lato) }
            .fold(this) { p, c -> p.applica(MossaCrucipuzzle.Traccia(c.first(), c.last())) }

        private val estremi by lazy { (0..40).map { crucipuzzle(Tema.MISTO, 12, Livello.ESTREMO, 0, it) } }
        private val estremoLungo by lazy { estremi.maxBy { it.schema.parole.size } }
        private val estremoFrase by lazy { estremi.maxBy { it.schema.chiave.testo.length } }

        /** Con le [quante] parole fuori elenco più lunghe. */
        private fun PartitaCrucipuzzle.conFuori(quante: Int) = parole.conosciute().let { note ->
            nascoste(note).entries.sortedByDescending { it.key.length }.take(quante).fold(this) { p, (_, mossa) -> p.applica(mossa, note) }
        }

        /** Tra molte griglie, quella con la chiave che occupa più spazio. */
        private val frasePiuLunga by lazy {
            (0..60).map { crucipuzzle(Tema.MISTO, 12, Livello.MEDIO, 9, it) }.maxBy { p -> p.schema.chiave.gruppi.let { it.sum() * 10 + it.size * 4 } }
        }

        /** Tra molte griglie, quella con più parole di 11 e 12 lettere: nell'elenco occupano più spazio. */
        private val paroleLunghe by lazy {
            (0..60).map { crucipuzzle(Tema.MISTO, 12, Livello.MEDIO, 5, it) }.maxBy { p -> p.schema.parole.count { it.p.length > 10 } }
        }

        private fun PartitaCrucipuzzle.scrivi(testo: String) =
            testo.fold(applica(MossaCrucipuzzle.ScegliChiave(0))) { p, c -> p.applica(MossaCrucipuzzle.Lettera(c)) }

        private fun PartitaCrucipuzzle.aiuta(parola: Int) =
            applica(MossaCrucipuzzle.ChiediAiuto(parola)).applica(MossaCrucipuzzle.AvanzaAiuto)

        private val crucipuzzleAperti by lazy {
            listOf(
                crucipuzzle(Tema.TECNOLOGIA, 12, Livello.DIFFICILE, 21), crucipuzzle(Tema.CUCINA, 8, Livello.FACILE, 99),
            ).mapIndexed { i, p -> PartitaAperta("c$i", Gioco.CRUCIPUZZLE, p.livello, p.percentuale, p) }
        }

        /** Un cruciverba con le prime [scritte] parole già scritte, l'ultima a matita, e la prima incompleta scelta. */
        private fun crociate(lato: Int, livello: Livello, scritte: Int, seme: Int = 4): PartitaCrociate {
            val nuova = PartitaCrociate(generaCrociate(parole.voci, lato, livello, Random(seme))!!)
            val sparse = nuova.schema.parole.indices.shuffled(Random(9)).take(scritte)
            val aPenna = sparse.dropLast(1).fold(nuova) { p, i -> p.scrivi(i) }
            val tutte = sparse.lastOrNull()?.let { aPenna.applica(MossaCrociate.CambiaMatita).scrivi(it).applica(MossaCrociate.CambiaMatita) } ?: aPenna
            return tutte.applica(MossaCrociate.Scegli(tutte.schema.parole.indices.firstOrNull { it > 8 && !tutte.completa(it) } ?: 0))
        }

        private fun PartitaCrociate.scrivi(parola: Int) =
            schema.caselle[parola].filter { lettera(it) == null }.fold(applica(MossaCrociate.Scegli(parola))) { p, _ ->
                p.applica(MossaCrociate.Lettera(schema.griglia[p.stato.casella]))
            }

        private fun PartitaCrociate.lunga() = schema.parole.indices.maxBy { schema.parole[it].siLegge().length }
        private val piuLunga by lazy { (0..40).map { crociate(11, Livello.DIFFICILE, 0, it) }.maxBy { it.schema.parole[it.lunga()].siLegge().length } }

        private val crociateAperte by lazy {
            listOf(crociate(13, Livello.MEDIO, 34), crociate(9, Livello.DIFFICILE, 0), crociate(11, Livello.FACILE, 15))
                .mapIndexed { i, p -> PartitaAperta("w$i", Gioco.CROCIATE, p.livello, p.percentuale, p) }
        }

        /** Per ogni gioco la partita con il testo più lungo, e altre quattro. */
        private val cinquePerGioco by lazy {
            val prime = listOf(crociate(13, Livello.DIFFICILE, 12), crucipuzzle(Tema.LETTERATURA, 12, Livello.DIFFICILE, 17), nuova(Livello.ESPERTO, 4))
            prime.zip(Gioco.entries).flatMap { (p, gioco) -> List(5) { PartitaAperta("$gioco$it", gioco, p.livello, p.percentuale, p) } }
        }

        fun casi(vararg formati: Formato) = formati.flatMap { f -> listOf(1f, 1.3f).map { arrayOf<Any>(f, it) } }
    }
}
