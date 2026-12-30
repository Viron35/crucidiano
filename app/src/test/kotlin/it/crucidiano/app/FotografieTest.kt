package it.crucidiano.app

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.semantics.SemanticsActions
import com.github.takahirom.roborazzi.captureRoboImage
import it.crucidiano.app.aspetto.LocalPenna
import it.crucidiano.app.aspetto.Penna
import it.crucidiano.app.aspetto.carta
import it.crucidiano.app.impostazioni.Impostazioni
import it.crucidiano.app.impostazioni.SchermataImpostazioni
import it.crucidiano.app.informazioni.SchermataInformazioni
import it.crucidiano.app.prima.PrimaPagina
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.GraphicsMode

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

    private fun fotografa(nome: String, penna: Penna = Penna.BLU, contenuto: @Composable () -> Unit) {
        RuntimeEnvironment.setQualifiers(formato.qualificatori)
        RuntimeEnvironment.setFontScale(carattere)
        regola.setContent {
            CompositionLocalProvider(LocalPenna provides penna) {
                Box(Modifier.fillMaxSize().carta()) { contenuto() }
            }
        }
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

    @Test fun primaPagina() = fotografa("prima") { PrimaPagina {} }

    @Test fun impostazioni() = fotografa("impostazioni", Penna.ROSSA) {
        SchermataImpostazioni(Impostazioni(Penna.ROSSA), {}, {}, {}, {})
    }

    @Test fun informazioni() = fotografa("informazioni") { SchermataInformazioni {} }

    companion object {
        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0} {1}")
        fun casi() = Formato.entries.flatMap { f -> listOf(1f, 1.3f).map { arrayOf<Any>(f, it) } }
    }
}
