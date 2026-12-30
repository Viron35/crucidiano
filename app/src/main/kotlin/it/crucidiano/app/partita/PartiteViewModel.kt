package it.crucidiano.app.partita

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import it.crucidiano.app.dati.ArchivioPartite
import it.crucidiano.app.dati.PartitaAperta
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Le partite aperte, dall'ultima usata: per la prima pagina e per l'elenco. */
class PartiteViewModel(private val archivio: ArchivioPartite) : ViewModel() {
    /** `null` finché la lettura non è finita. */
    val aperte: StateFlow<List<PartitaAperta>?> =
        archivio.aperte.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun chiudi(id: String) { viewModelScope.launch { archivio.chiudi(id) } }
}
