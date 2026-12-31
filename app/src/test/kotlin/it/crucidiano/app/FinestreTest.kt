package it.crucidiano.app

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.width
import androidx.test.core.app.ApplicationProvider
import it.crucidiano.app.aspetto.carta
import it.crucidiano.app.crociate.CrociateAperte
import it.crucidiano.app.crucipuzzle.CrucipuzzleAperto
import it.crucidiano.app.impostazioni.Impostazioni
import it.crucidiano.app.partita.StatoPartita.Aperta
import it.crucidiano.app.sudoku.SudokuAperto
import it.crucidiano.motori.Gioco
import it.crucidiano.motori.Livello
import it.crucidiano.motori.crociate.PartitaCrociate
import it.crucidiano.motori.crociate.generaCrociate
import it.crucidiano.motori.crucipuzzle.PartitaCrucipuzzle
import it.crucidiano.motori.crucipuzzle.Tema
import it.crucidiano.motori.crucipuzzle.generaCrucipuzzle
import it.crucidiano.motori.sudoku.PartitaSudoku
import it.crucidiano.motori.sudoku.generaSudoku
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import kotlin.random.Random

/**
 * Schermo diviso e finestre a comparsa dei Samsung. Sul tablet si gioca anche in mezza finestra; nelle più piccole la griglia
 * può non starci, ma l'app non si chiude e la partita resta.
 */
@RunWith(ParameterizedRobolectricTestRunner::class)
class FinestreTest(private val finestra: String, private val gioco: Gioco, private val griglia: Int) {
    @get:Rule val regola = createComposeRule()

    @Test fun `la partita si apre in ogni finestra`() {
        RuntimeEnvironment.setQualifiers("$finestra-320dpi")
        val parole by lazy { runBlocking { ApplicationProvider.getApplicationContext<CrucidianoApp>().parole.await() } }
        val caso = Random(1)
        val partita: @Composable () -> Unit = when (gioco) {
            Gioco.SUDOKU -> PartitaSudoku(generaSudoku(Livello.FACILE, caso)!!)
                .let { { SudokuAperto(Aperta(it), Impostazioni(), {}, {}, {}, {}, tempo = { 0 }) } }
            Gioco.CROCIATE -> PartitaCrociate(generaCrociate(parole.voci, 13, Livello.FACILE, caso)!!)
                .let { { CrociateAperte(Aperta(it), Impostazioni(), {}, {}, {}, {}, tempo = { 0 }) } }
            Gioco.CRUCIPUZZLE -> PartitaCrucipuzzle(generaCrucipuzzle(parole, Tema.CUCINA, 12, Livello.FACILE, caso)!!)
                .let { { CrucipuzzleAperto(Aperta(it), Impostazioni(), {}, {}, {}, {}, tempo = { 0 }) } }
        }
        regola.setContent { Box(Modifier.fillMaxSize().carta()) { partita() } }
        val larga = regola.onNodeWithContentDescription("Griglia", substring = true).getUnclippedBoundsInRoot().width
        assertTrue("Griglia di $larga", larga >= griglia.dp)
    }

    companion object {
        /** Tablet diviso nei due orientamenti e a un terzo, mezzo telefono, e la finestra più bassa che Android permette. */
        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0} {1}")
        fun casi() = listOf(
            "w598dp-h753dp-port" to 300, "w753dp-h590dp-land" to 300, "w400dp-h753dp-port" to 300,
            "w360dp-h370dp-port" to 0, "w620dp-h220dp-land" to 0,
        ).flatMap { (finestra, griglia) -> Gioco.entries.map { arrayOf<Any>(finestra, it, griglia) } }
    }
}
