package it.crucidiano.app.navigazione

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import it.crucidiano.app.aspetto.LocalPenna
import it.crucidiano.app.aspetto.carta
import it.crucidiano.app.impostazioni.ImpostazioniViewModel
import it.crucidiano.app.impostazioni.SchermataImpostazioni
import it.crucidiano.app.informazioni.SchermataInformazioni
import it.crucidiano.app.prima.PrimaPagina
import kotlinx.serialization.Serializable

@Serializable internal data object Prima : NavKey
@Serializable internal data object Scelte : NavKey
@Serializable internal data object Informazioni : NavKey

@Composable
fun Crucidiano(impostazioni: ImpostazioniViewModel) {
    val stato by impostazioni.stato.collectAsStateWithLifecycle()
    Box(Modifier.fillMaxSize().carta()) {
        val scelte = stato ?: return@Box
        CompositionLocalProvider(LocalPenna provides scelte.penna) {
            val percorso = rememberNavBackStack(Prima)
            // Due tocchi veloci non devono aprire due volte la stessa schermata.
            val vai = { dove: NavKey -> if (percorso.last() != dove) percorso.add(dove) }
            val indietro: () -> Unit = { if (percorso.size > 1) percorso.removeAt(percorso.lastIndex) }
            val dissolvenza = fadeIn(tween(150)) togetherWith fadeOut(tween(150))
            NavDisplay(
                backStack = percorso,
                onBack = indietro,
                transitionSpec = { dissolvenza },
                popTransitionSpec = { dissolvenza },
                predictivePopTransitionSpec = { dissolvenza },
                entryProvider = entryProvider {
                    entry<Prima> { PrimaPagina(onImpostazioni = { vai(Scelte) }) }
                    entry<Scelte> {
                        SchermataImpostazioni(
                            scelte, impostazioni::cambiaPenna, impostazioni::cambiaMano,
                            onInformazioni = { vai(Informazioni) }, onIndietro = indietro,
                        )
                    }
                    entry<Informazioni> { SchermataInformazioni(indietro) }
                },
            )
        }
    }
}
