package it.crucidiano.app

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import com.github.takahirom.roborazzi.captureRoboImage
import it.crucidiano.app.aspetto.LocalAnimazioni
import it.crucidiano.app.aspetto.Penna
import it.crucidiano.app.aspetto.carta
import it.crucidiano.app.dati.Esito
import it.crucidiano.app.impostazioni.Impostazioni
import it.crucidiano.app.partita.Fine
import it.crucidiano.app.partita.FinePartita
import it.crucidiano.app.partita.StatoPartita.Aperta
import it.crucidiano.app.sudoku.SudokuAperto
import it.crucidiano.motori.Livello
import it.crucidiano.motori.sudoku.Mossa
import it.crucidiano.motori.sudoku.PartitaSudoku
import it.crucidiano.motori.sudoku.generaSudoku
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import kotlin.random.Random

/** Le animazioni della specifica, punto 10.3. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-port-480dpi")
class AnimazioniTest {
    @get:Rule val regola = createComposeRule()

    private val vuota = PartitaSudoku(generaSudoku(Livello.FACILE, Random(1))!!)
    private val libere = (0..80).filter { !vuota.data(it) }
    private fun PartitaSudoku.scrivi(i: Int) =
        libere[i].let { applica(Mossa.Seleziona(it)).applica(Mossa.Cifra(schema.giusta(it))) }

    /** Quanti punti della casella hanno il colore della penna. Il bordo di quella scelta resta fuori. */
    private fun inchiostro(i: Int): Int {
        val foto = regola.onNodeWithContentDescription("Griglia", substring = true).captureToImage().asAndroidBitmap()
        val passo = foto.width / 9
        val (x, y) = libere[i] % 9 * passo to libere[i] / 9 * passo
        val bordo = passo / 8
        return (x + bordo until x + passo - bordo).sumOf { px ->
            (y + bordo until y + passo - bordo).count { py -> foto.getPixel(px, py) == Penna.BLU.colore.toArgb() }
        }
    }

    @Test fun `una cifra si scrive da sinistra a destra, e chi scrive in fretta non aspetta`() {
        val partita = mutableStateOf(vuota.scrivi(0))
        regola.mainClock.autoAdvance = false
        regola.setContent {
            Box(Modifier.fillMaxSize().carta()) { SudokuAperto(Aperta(partita.value), Impostazioni(), {}, {}, {}, {}, tempo = { 0 }) }
        }
        regola.mainClock.advanceTimeByFrame()
        assertTrue("All'apertura è già scritta", inchiostro(0) > 100)

        partita.value = partita.value.scrivi(1)
        regola.mainClock.advanceTimeByFrame()
        assertTrue("Non compare tutta insieme", inchiostro(1) < 20)
        val intera = inchiostro(0) // senza il grassetto della casella scelta
        regola.mainClock.advanceTimeBy(80)
        val meta = inchiostro(1)
        regola.onRoot().captureRoboImage("build/fotografie/animazione-cifra.png")
        assertEquals("Le altre restano ferme", intera, inchiostro(0))

        partita.value = partita.value.scrivi(2) // prima che la precedente sia finita
        repeat(2) { regola.mainClock.advanceTimeByFrame() }
        assertTrue("La precedente si completa subito", inchiostro(1) > meta)
        assertEquals("Le altre restano ferme", intera, inchiostro(0))
        regola.mainClock.advanceTimeBy(200)
        assertTrue(inchiostro(2) > 100)
    }

    @Test fun `il timbro scende una volta sola`() {
        val ripristino = StateRestorationTester(regola)
        regola.mainClock.autoAdvance = false
        ripristino.setContent {
            Box(Modifier.fillMaxSize().carta()) { FinePartita(Fine(Esito.FINITA, 751_000, 0), {}, {}) }
        }
        regola.mainClock.advanceTimeByFrame()
        assertEquals(0, timbro())
        regola.mainClock.advanceTimeBy(200)
        regola.onRoot().captureRoboImage("build/fotografie/animazione-timbro.png")
        regola.mainClock.advanceTimeBy(200)
        val posato = timbro()
        assertTrue(posato > 100)
        ripristino.emulateSavedInstanceStateRestore()
        regola.mainClock.advanceTimeByFrame()
        assertEquals("Ruotando il tablet è già lì", posato, timbro())
    }

    @Test fun `spente nelle impostazioni, una cifra compare subito`() {
        val partita = mutableStateOf(vuota.scrivi(0))
        regola.mainClock.autoAdvance = false
        regola.setContent {
            CompositionLocalProvider(LocalAnimazioni provides false) {
                Box(Modifier.fillMaxSize().carta()) { SudokuAperto(Aperta(partita.value), Impostazioni(), {}, {}, {}, {}, tempo = { 0 }) }
            }
        }
        regola.mainClock.advanceTimeByFrame()
        partita.value = partita.value.scrivi(1)
        regola.mainClock.advanceTimeByFrame()
        val subito = inchiostro(1)
        assertTrue(subito > 100)
        regola.mainClock.advanceTimeBy(300)
        assertEquals("Niente cambia dopo", subito, inchiostro(1))
    }

    @Test fun `spente nelle impostazioni, il timbro e gia sulla carta`() {
        regola.mainClock.autoAdvance = false
        regola.setContent {
            CompositionLocalProvider(LocalAnimazioni provides false) {
                Box(Modifier.fillMaxSize().carta()) { FinePartita(Fine(Esito.FINITA, 751_000, 0), {}, {}) }
            }
        }
        regola.mainClock.advanceTimeByFrame()
        val subito = timbro()
        assertTrue(subito > 100)
        regola.mainClock.advanceTimeBy(400)
        assertEquals("Niente cambia dopo", subito, timbro())
    }

    /** Quanti punti del timbro hanno il colore della penna. */
    private fun timbro() = regola.onNodeWithText("RISOLTO").captureToImage().asAndroidBitmap().let { foto ->
        (0 until foto.width).sumOf { x -> (0 until foto.height).count { y -> foto.getPixel(x, y) == Penna.BLU.colore.toArgb() } }
    }
}
