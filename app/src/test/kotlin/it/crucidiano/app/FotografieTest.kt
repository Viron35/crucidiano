package it.crucidiano.app

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.semantics.SemanticsActions
import com.github.takahirom.roborazzi.captureRoboImage
import it.crucidiano.app.aspetto.LocalPenna
import it.crucidiano.app.aspetto.Penna
import it.crucidiano.app.aspetto.carta
import it.crucidiano.app.impostazioni.Impostazioni
import it.crucidiano.app.dati.Esito
import it.crucidiano.app.dati.PartitaAperta
import it.crucidiano.app.impostazioni.SchermataImpostazioni
import it.crucidiano.app.impostazioni.TempoCreazione
import it.crucidiano.app.informazioni.SchermataInformazioni
import it.crucidiano.app.partita.Fine
import it.crucidiano.app.partita.SchermataAperte
import it.crucidiano.app.prima.PrimaPagina
import it.crucidiano.app.prima.Uscite
import it.crucidiano.app.sudoku.NuovoSudoku
import it.crucidiano.app.sudoku.SchermataNuovoSudoku
import it.crucidiano.app.sudoku.StatoSudoku.Aperta
import it.crucidiano.app.sudoku.SudokuAperto
import it.crucidiano.motori.Gioco
import it.crucidiano.motori.Livello
import it.crucidiano.motori.sudoku.Mossa
import it.crucidiano.motori.sudoku.PartitaSudoku
import it.crucidiano.motori.sudoku.generaSudoku
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.GraphicsMode
import kotlin.random.Random

/** I quattro formati della specifica, in dp e densità reali. */
enum class Formato(val qualificatori: String) {
    S24_S25_S26("w360dp-h780dp-port-480dpi"),
    S26_ULTRA("w384dp-h832dp-port-600dpi"),
    TAB_VERTICALE("w753dp-h1205dp-port-340dpi"),
    TAB_ORIZZONTALE("w1205dp-h753dp-land-340dpi"),
}

/** Criterio C7: fotografie di ogni schermata, anche con il carattere di sistema al 130%. */
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class FotografieTest(private val formato: Formato, private val carattere: Float) {
    @get:Rule val regola = createComposeRule()

    @Composable
    private fun Sudoku(stato: Aperta, tempo: (() -> Long)? = null) = SudokuAperto(stato, {}, {}, {}, {}, tempo)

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
        assertTrue("Nessun testo trovato", testi.size > 3)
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

    @Test fun primaPaginaInCorso() = fotografa("prima-in-corso") { PrimaPagina(esempi.take(3), Uscite()) }

    @Test fun nuovoSudoku() = fotografa("nuovo") { SchermataNuovoSudoku(NuovoSudoku(Livello.MEDIO), {}, {}, {}, {}) }

    @Test fun nuovoInCorso() = fotografa("nuovo-in-corso", prima = { mainClock.advanceTimeBy(1_100) }) {
        SchermataNuovoSudoku(NuovoSudoku(Livello.ESPERTO, inCorso = true), {}, {}, {}, {})
    }

    @Test fun sudokuInCorso() = fotografa("sudoku") { Sudoku(Aperta(inCorso), tempo = { 751_000 }) }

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

    @Test fun sudokuAperti() = fotografa("aperti") { SchermataAperte(esempi, true, {}, {}, {}) }

    @Test fun sudokuDaChiudere() = fotografa(
        "aperti-domanda", prima = { onAllNodesWithText("Chiudi")[0].performClick() },
    ) { SchermataAperte(esempi.take(2), false, {}, {}, {}) }

    @Test fun impostazioni() = fotografa("impostazioni", Penna.ROSSA) {
        SchermataImpostazioni(Impostazioni(Penna.ROSSA), {}, {}, {}, {}, {})
    }

    @Test fun informazioni() = fotografa("informazioni") {
        SchermataInformazioni(listOf(TempoCreazione(Livello.ESPERTO, 340), TempoCreazione(Livello.FACILE, 12))) {}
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
        private val risolta = nuova(Livello.ESPERTO, 4).riempi(81).let { it.copy(stato = it.stato.copy(selezione = null)) }
        private val pienaConErrore = nuova(Livello.DIFFICILE, 4).riempi(81).let { p ->
            val casella = (40..80).first { !p.data(it) }
            p.scrivi(casella, p.schema.giusta(casella) % 9 + 1)
        }
        private val esempi = Livello.entries.mapIndexed { i, l ->
            PartitaAperta("$i", Gioco.SUDOKU, l, 20 * i, nuova(l, i).riempi(10 * i))
        } + PartitaAperta("rovinata", Gioco.SUDOKU, Livello.MEDIO, 40, null)

        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0} {1}")
        fun casi() = Formato.entries.flatMap { f -> listOf(1f, 1.3f).map { arrayOf<Any>(f, it) } }
    }
}
