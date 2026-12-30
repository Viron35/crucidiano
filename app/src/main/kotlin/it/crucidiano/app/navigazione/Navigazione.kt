package it.crucidiano.app.navigazione

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import it.crucidiano.app.CrucidianoApp
import it.crucidiano.app.aggiornamento.AggiornamentoViewModel
import it.crucidiano.app.aggiornamento.ApriInstallatore
import it.crucidiano.app.aspetto.LocalPenna
import it.crucidiano.app.aspetto.carta
import it.crucidiano.app.dati.ArchivioPartite
import it.crucidiano.app.dati.Creazione
import it.crucidiano.app.impostazioni.ImpostazioniViewModel
import it.crucidiano.app.impostazioni.SchermataImpostazioni
import it.crucidiano.app.informazioni.SchermataInformazioni
import it.crucidiano.app.partita.PartiteViewModel
import it.crucidiano.app.partita.SchermataAperte
import it.crucidiano.app.prima.PrimaPagina
import it.crucidiano.app.prima.Uscite
import it.crucidiano.app.sudoku.NuovoSudokuViewModel
import it.crucidiano.app.sudoku.SchermataNuovoSudoku
import it.crucidiano.app.sudoku.SchermataSudoku
import it.crucidiano.app.sudoku.SudokuViewModel
import it.crucidiano.motori.Gioco
import it.crucidiano.motori.Livello
import kotlinx.serialization.Serializable

@Serializable internal data object Prima : NavKey
@Serializable internal data object Scelte : NavKey
@Serializable internal data object Informazioni : NavKey

/** Con [subito] la creazione parte senza chiedere il livello. */
@Serializable internal data class NuovoSudoku(val subito: Livello? = null) : NavKey
@Serializable internal data class SudokuAperti(val perNuova: Boolean = false) : NavKey
@Serializable internal data class Sudoku(val id: String) : NavKey

@Composable
fun Crucidiano(app: CrucidianoApp, impostazioni: ImpostazioniViewModel, partite: PartiteViewModel) {
    val stato by impostazioni.stato.collectAsStateWithLifecycle()
    Box(Modifier.fillMaxSize().carta()) {
        val scelte = stato ?: return@Box
        CompositionLocalProvider(LocalPenna provides scelte.penna) {
            val percorso = rememberNavBackStack(Prima)
            val indietro: () -> Unit = { if (percorso.size > 1) percorso.removeAt(percorso.lastIndex) }
            val dissolvenza = fadeIn(tween(150)) togetherWith fadeOut(tween(150))
            NavDisplay(
                backStack = percorso,
                onBack = indietro,
                entryDecorators = listOf(
                    rememberSaveableStateHolderNavEntryDecorator(),
                    rememberViewModelStoreNavEntryDecorator(), // ogni partita ha il suo ViewModel, finché resta nel percorso
                ),
                transitionSpec = { dissolvenza },
                popTransitionSpec = { dissolvenza },
                predictivePopTransitionSpec = { dissolvenza },
                entryProvider = entryProvider {
                    // Le partite aperte si leggono solo qui e nell'elenco: durante il gioco cambiano a ogni mossa.
                    entry<Prima> {
                        val aperte = partite.aperte.collectAsStateWithLifecycle().value ?: return@entry
                        PrimaPagina(
                            aperte,
                            Uscite(
                                nuova = {
                                    val pieno = aperte.count { a -> a.gioco == it } >= ArchivioPartite.MASSIMO
                                    percorso.vai(if (pieno) SudokuAperti(perNuova = true) else NuovoSudoku())
                                },
                                riprendi = { percorso.vai(Sudoku(it.id)) },
                                aperte = { percorso.vai(SudokuAperti()) },
                                impostazioni = { percorso.vai(Scelte) },
                            ),
                        )
                    }
                    entry<Scelte> {
                        val modello = viewModel { AggiornamentoViewModel(app.aggiornatore) }
                        val aggiornamento by modello.stato.collectAsStateWithLifecycle()
                        ApriInstallatore(modello)
                        SchermataImpostazioni(
                            scelte, aggiornamento, impostazioni::cambia, modello::avanti,
                            onInformazioni = { percorso.vai(Informazioni) }, onIndietro = indietro,
                        )
                    }
                    entry<Informazioni> {
                        val creazioni by impostazioni.creazioni.collectAsStateWithLifecycle(emptyList())
                        SchermataInformazioni(creazioni, indietro)
                    }
                    entry<NuovoSudoku> { chiave ->
                        val modello = viewModel { NuovoSudokuViewModel(chiave.subito, app.partite, app.impostazioni) }
                        val nuovo by modello.stato.collectAsStateWithLifecycle()
                        LaunchedEffect(nuovo.esito) {
                            when (val esito = nuovo.esito) {
                                is Creazione.Riuscita -> percorso.dallaPrima(Sudoku(esito.id))
                                Creazione.Troppe -> percorso.dallaPrima(SudokuAperti(perNuova = true))
                                Creazione.Fallita, null -> Unit
                            }
                        }
                        SchermataNuovoSudoku(nuovo, modello::scegli, modello::inizia, modello::annulla, indietro)
                    }
                    entry<SudokuAperti> { chiave ->
                        val tutte = partite.aperte.collectAsStateWithLifecycle().value ?: return@entry
                        val aperte = tutte.filter { it.gioco == Gioco.SUDOKU }
                        LaunchedEffect(aperte.size) {
                            if (chiave.perNuova && aperte.size < ArchivioPartite.MASSIMO) percorso.dallaPrima(NuovoSudoku())
                        }
                        SchermataAperte(
                            aperte, chiave.perNuova, { percorso.dallaPrima(Sudoku(it)) }, partite::chiudi, indietro,
                        )
                    }
                    entry<Sudoku> { chiave ->
                        SchermataSudoku(
                            viewModel { SudokuViewModel(chiave.id, app.partite) }, scelte,
                            onNuova = { percorso.dallaPrima(NuovoSudoku(subito = it)) }, onPrima = { percorso.dallaPrima() },
                        )
                    }
                },
            )
        }
    }
}

/** Due tocchi veloci non devono aprire due volte la stessa schermata. */
private fun NavBackStack<NavKey>.vai(dove: NavKey) { if (last() != dove) add(dove) }

/** Da qui Indietro porta sempre in prima pagina. */
private fun NavBackStack<NavKey>.dallaPrima(vararg dove: NavKey) {
    val nuovo = listOf(Prima) + dove
    if (toList() == nuovo) return
    nuovo.forEachIndexed { i, chiave -> if (i < size) { if (this[i] != chiave) this[i] = chiave } else add(chiave) }
    while (size > nuovo.size) removeAt(lastIndex)
}
