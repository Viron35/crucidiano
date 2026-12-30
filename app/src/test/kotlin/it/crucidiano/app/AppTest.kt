package it.crucidiano.app

import android.Manifest
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp-port-480dpi")
class AppTest {
    @get:Rule val regola = createAndroidComposeRule<MainActivity>()

    private fun tocca(testo: String) = regola.onNodeWithText(testo).performScrollTo().performClick()

    /** Criterio C6: senza questo permesso Android impedisce qualsiasi connessione. */
    @Test fun `il manifest non chiede internet e non consente copie nel cloud`() {
        val app = regola.activity
        val pacchetto = app.packageManager.getPackageInfo(app.packageName, PackageManager.GET_PERMISSIONS)
        assertFalse(Manifest.permission.INTERNET in pacchetto.requestedPermissions.orEmpty())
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
}
