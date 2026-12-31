package it.crucidiano.app.navigazione

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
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
import androidx.compose.runtime.produceState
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
import it.crucidiano.app.BuildConfig
import it.crucidiano.app.CrucidianoApp
import it.crucidiano.app.aggiornamento.AggiornamentoViewModel
import it.crucidiano.app.aggiornamento.ApriInstallatore
import it.crucidiano.app.aspetto.LocalAnimazioni
import it.crucidiano.app.aspetto.LocalPenna
import it.crucidiano.app.aspetto.carta
import it.crucidiano.app.copia.CopiaViewModel
import it.crucidiano.app.copia.SchermataTroppe
import it.crucidiano.app.copia.StatoCopia
import it.crucidiano.app.copia.azioniCopia
import it.crucidiano.app.crociate.CrociateViewModel
import it.crucidiano.app.crociate.SceltaCrociate
import it.crucidiano.app.crociate.SchermataCrociate
import it.crucidiano.app.crociate.SchermataNuoveCrociate
import it.crucidiano.app.crociate.nuoveCrociate
import it.crucidiano.app.crucipuzzle.CrucipuzzleViewModel
import it.crucidiano.app.crucipuzzle.SceltaCrucipuzzle
import it.crucidiano.app.crucipuzzle.SchermataCrucipuzzle
import it.crucidiano.app.crucipuzzle.SchermataNuovoCrucipuzzle
import it.crucidiano.app.crucipuzzle.nuovoCrucipuzzle
import it.crucidiano.app.dati.ArchivioPartite
import it.crucidiano.app.dati.Creazione
import it.crucidiano.app.finite.SchermataCronologia
import it.crucidiano.app.finite.SchermataRivista
import it.crucidiano.app.finite.SchermataStatistiche
import it.crucidiano.app.impostazioni.ImpostazioniViewModel
import it.crucidiano.app.impostazioni.SchermataImpostazioni
import it.crucidiano.app.impostazioni.SchermataSegnalate
import it.crucidiano.app.informazioni.SchermataInformazioni
import it.crucidiano.app.partita.PartiteViewModel
import it.crucidiano.app.partita.SchermataAperte
import it.crucidiano.app.prima.PrimaPagina
import it.crucidiano.app.prima.Uscite
import it.crucidiano.app.sudoku.SchermataNuovoSudoku
import it.crucidiano.app.sudoku.SchermataSudoku
import it.crucidiano.app.sudoku.SudokuViewModel
import it.crucidiano.app.sudoku.nuovoSudoku
import it.crucidiano.motori.Gioco
import it.crucidiano.motori.Livello
import it.crucidiano.motori.Partita
import kotlinx.serialization.Serializable

@Serializable internal data object Prima : NavKey
@Serializable internal data object Scelte : NavKey
@Serializable internal data object Informazioni : NavKey
@Serializable internal data object Segnalate : NavKey
@Serializable internal data object Cronologia : NavKey
@Serializable internal data object Statistiche : NavKey
@Serializable internal data class Rivista(val id: String) : NavKey

/** Con [subito] la creazione parte senza chiedere nulla. */
@Serializable internal data class NuoveCrociate(val subito: SceltaCrociate? = null) : NavKey
@Serializable internal data class NuovoSudoku(val subito: Livello? = null) : NavKey
@Serializable internal data class NuovoCrucipuzzle(val subito: SceltaCrucipuzzle? = null) : NavKey
@Serializable internal data class Crociate(val id: String) : NavKey
@Serializable internal data class Sudoku(val id: String) : NavKey
@Serializable internal data class Crucipuzzle(val id: String) : NavKey
@Serializable internal data class Aperte(val gioco: Gioco, val perNuova: Boolean = false) : NavKey

private fun nuova(gioco: Gioco): NavKey = when (gioco) {
    Gioco.CROCIATE -> NuoveCrociate()
    Gioco.CRUCIPUZZLE -> NuovoCrucipuzzle()
    Gioco.SUDOKU -> NuovoSudoku()
}

private fun partita(gioco: Gioco, id: String): NavKey = when (gioco) {
    Gioco.CROCIATE -> Crociate(id)
    Gioco.CRUCIPUZZLE -> Crucipuzzle(id)
    Gioco.SUDOKU -> Sudoku(id)
}

@Composable
fun Crucidiano(app: CrucidianoApp, impostazioni: ImpostazioniViewModel, partite: PartiteViewModel) {
    val stato by impostazioni.stato.collectAsStateWithLifecycle()
    Box(Modifier.fillMaxSize().carta()) {
        val scelte = stato ?: return@Box
        CompositionLocalProvider(LocalPenna provides scelte.penna, LocalAnimazioni provides scelte.animazioni) {
            val percorso = rememberNavBackStack(Prima)
            val indietro: () -> Unit = { if (percorso.size > 1) percorso.removeAt(percorso.lastIndex) }
            val dissolvenza =
                if (scelte.animazioni) fadeIn(tween(150)) togetherWith fadeOut(tween(150)) else EnterTransition.None togetherWith ExitTransition.None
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
                                    percorso.vai(if (pieno) Aperte(it, perNuova = true) else nuova(it))
                                },
                                riprendi = { percorso.vai(partita(it.gioco, it.id)) },
                                aperte = { percorso.vai(Aperte(it)) },
                                cronologia = { percorso.vai(Cronologia) },
                                statistiche = { percorso.vai(Statistiche) },
                                impostazioni = { percorso.vai(Scelte) },
                            ),
                        )
                    }
                    entry<Scelte> {
                        val modello = viewModel { AggiornamentoViewModel(app.aggiornatore) }
                        val aggiornamento by modello.stato.collectAsStateWithLifecycle()
                        ApriInstallatore(modello)
                        val segnalate by partite.segnalate.collectAsStateWithLifecycle()
                        val copia = viewModel { CopiaViewModel(app.partite, app.impostazioni, app.cartellaCopia, BuildConfig.VERSION_CODE) }
                        val statoCopia by copia.stato.collectAsStateWithLifecycle()
                        val ultimaCopia by copia.ultima.collectAsStateWithLifecycle(null)
                        val azioniCopia = azioniCopia(copia)
                        (statoCopia as? StatoCopia.Scegli)?.let {
                            return@entry SchermataTroppe(it.troppe, copia::scegli, copia::annulla)
                        }
                        SchermataImpostazioni(
                            scelte, aggiornamento, impostazioni::cambia, modello::avanti, statoCopia, azioniCopia, ultimaCopia,
                            segnalate?.size ?: 0, onSegnalate = { percorso.vai(Segnalate) },
                            onInformazioni = { percorso.vai(Informazioni) }, onIndietro = indietro,
                        )
                    }
                    entry<Segnalate> {
                        val segnalate by partite.segnalate.collectAsStateWithLifecycle()
                        segnalate?.let { SchermataSegnalate(it, partite::riammetti, indietro) }
                    }
                    entry<Cronologia> {
                        val finite by partite.finite.collectAsStateWithLifecycle()
                        finite?.let { SchermataCronologia(it, { id -> percorso.vai(Rivista(id)) }, indietro) }
                    }
                    entry<Statistiche> {
                        val statistiche by partite.statistiche.collectAsStateWithLifecycle()
                        val finite by partite.finite.collectAsStateWithLifecycle()
                        statistiche?.let { s -> finite?.let { SchermataStatistiche(s, it, indietro) } }
                    }
                    entry<Rivista> { chiave ->
                        val finite by partite.finite.collectAsStateWithLifecycle()
                        val finita = finite?.find { it.id == chiave.id }
                        val letta by produceState<Result<Partita?>?>(null, chiave) { value = Result.success(app.partite.rivedi(chiave.id)) }
                        if (finita != null) letta?.let { SchermataRivista(finita, it.getOrNull(), scelte, indietro) }
                    }
                    entry<Informazioni> {
                        val crociate by impostazioni.creazioniCrociate.collectAsStateWithLifecycle(emptyList())
                        val sudoku by impostazioni.creazioniSudoku.collectAsStateWithLifecycle(emptyList())
                        val crucipuzzle by impostazioni.creazioniCrucipuzzle.collectAsStateWithLifecycle(emptyList())
                        SchermataInformazioni(crociate, crucipuzzle, sudoku, indietro)
                    }
                    entry<NuoveCrociate> { chiave ->
                        val modello = viewModel {
                            app.parole.start() // mentre si sceglie il formato, l'archivio è già in lettura
                            nuoveCrociate(chiave.subito, app.partite, app.impostazioni, app.parole::await)
                        }
                        val stato by modello.stato.collectAsStateWithLifecycle()
                        DopoLaCreazione(stato.esito, Gioco.CROCIATE, percorso)
                        SchermataNuoveCrociate(stato, modello::scegli, modello::inizia, modello::annulla, indietro)
                    }
                    entry<NuovoSudoku> { chiave ->
                        val modello = viewModel { nuovoSudoku(chiave.subito, app.partite, app.impostazioni) }
                        val stato by modello.stato.collectAsStateWithLifecycle()
                        DopoLaCreazione(stato.esito, Gioco.SUDOKU, percorso)
                        SchermataNuovoSudoku(stato, modello::scegli, modello::inizia, modello::annulla, indietro)
                    }
                    entry<NuovoCrucipuzzle> { chiave ->
                        val modello = viewModel {
                            app.parole.start() // mentre si sceglie il tema, l'archivio è già in lettura
                            nuovoCrucipuzzle(chiave.subito, app.partite, app.impostazioni, app.parole::await)
                        }
                        val stato by modello.stato.collectAsStateWithLifecycle()
                        DopoLaCreazione(stato.esito, Gioco.CRUCIPUZZLE, percorso)
                        SchermataNuovoCrucipuzzle(stato, modello::scegli, modello::inizia, modello::annulla, indietro)
                    }
                    entry<Aperte> { chiave ->
                        val tutte = partite.aperte.collectAsStateWithLifecycle().value ?: return@entry
                        val aperte = tutte.filter { it.gioco == chiave.gioco }
                        LaunchedEffect(aperte.size) {
                            if (chiave.perNuova && aperte.size < ArchivioPartite.MASSIMO) percorso.dallaPrima(nuova(chiave.gioco))
                        }
                        SchermataAperte(
                            chiave.gioco, aperte, chiave.perNuova, { percorso.dallaPrima(partita(chiave.gioco, it)) },
                            partite::chiudi, indietro,
                        )
                    }
                    entry<Crociate> { chiave ->
                        SchermataCrociate(
                            viewModel { CrociateViewModel(chiave.id, app.partite) }, scelte,
                            onNuova = { percorso.dallaPrima(NuoveCrociate(subito = it)) }, onPrima = { percorso.dallaPrima() },
                        )
                    }
                    entry<Sudoku> { chiave ->
                        SchermataSudoku(
                            viewModel { SudokuViewModel(chiave.id, app.partite) }, scelte,
                            onNuova = { percorso.dallaPrima(NuovoSudoku(subito = it)) }, onPrima = { percorso.dallaPrima() },
                        )
                    }
                    entry<Crucipuzzle> { chiave ->
                        SchermataCrucipuzzle(
                            viewModel { CrucipuzzleViewModel(chiave.id, app.partite, app.parole::await) }, scelte,
                            onNuova = { percorso.dallaPrima(NuovoCrucipuzzle(subito = it)) }, onPrima = { percorso.dallaPrima() },
                        )
                    }
                },
            )
        }
    }
}

/** Creata la partita ci si entra; se nel frattempo sono già cinque, si sceglie quale chiudere. */
@Composable
private fun DopoLaCreazione(esito: Creazione?, gioco: Gioco, percorso: NavBackStack<NavKey>) = LaunchedEffect(esito) {
    when (esito) {
        is Creazione.Riuscita -> percorso.dallaPrima(partita(gioco, esito.id))
        Creazione.Troppe -> percorso.dallaPrima(Aperte(gioco, perNuova = true))
        Creazione.Fallita, null -> Unit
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
