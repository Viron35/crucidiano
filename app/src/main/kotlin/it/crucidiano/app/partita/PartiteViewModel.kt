package it.crucidiano.app.partita

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import it.crucidiano.app.dati.ArchivioPartite
import it.crucidiano.app.dati.Finita
import it.crucidiano.app.dati.PartitaAperta
import it.crucidiano.app.dati.Riepilogo
import it.crucidiano.app.dati.Segnalazione
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Le partite aperte, dall'ultima usata, per la prima pagina e per l'elenco; quelle finite, e le definizioni segnalate. */
class PartiteViewModel(private val archivio: ArchivioPartite) : ViewModel() {
    /** `null` finché la lettura non è finita. */
    val aperte: StateFlow<List<PartitaAperta>?> =
        archivio.aperte.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    /** Le definizioni segnalate, per rivederle e riammetterle. */
    val segnalate: StateFlow<List<Segnalazione>?> =
        archivio.segnalazioni.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val finite: StateFlow<List<Finita>?> =
        archivio.finite.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val statistiche: StateFlow<List<Riepilogo>?> =
        archivio.statistiche.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun riammetti(segnalazione: Segnalazione) = archivio.riammetti(segnalazione)

    fun chiudi(id: String) { viewModelScope.launch { archivio.chiudi(id) } }
}
