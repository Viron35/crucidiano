package it.crucidiano.app.impostazioni

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import it.crucidiano.app.aspetto.Penna
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** La mano che tocca: decide da che lato stanno tastiera e comandi. Nell'ordine in cui si vedono. */
enum class Mano(val nome: String) { SINISTRA("Sinistra"), DESTRA("Destra") }

data class Impostazioni(val penna: Penna = Penna.BLU, val mano: Mano = Mano.DESTRA)

class ArchivioImpostazioni(private val dati: DataStore<Preferences>) {
    val impostazioni: Flow<Impostazioni> = dati.data.map { p ->
        Impostazioni(penna = p[PENNA].voce(Penna.BLU), mano = p[MANO].voce(Mano.DESTRA))
    }

    suspend fun cambiaPenna(penna: Penna) = scrivi(PENNA, penna)
    suspend fun cambiaMano(mano: Mano) = scrivi(MANO, mano)

    private suspend fun scrivi(chiave: Preferences.Key<String>, valore: Enum<*>) {
        dati.edit { it[chiave] = valore.name }
    }

    private companion object {
        val PENNA = stringPreferencesKey("penna")
        val MANO = stringPreferencesKey("mano")

        /** Un valore sconosciuto, per esempio di una versione futura, torna a quello iniziale. */
        inline fun <reified T : Enum<T>> String?.voce(iniziale: T): T =
            enumValues<T>().firstOrNull { it.name == this } ?: iniziale
    }
}

class ImpostazioniViewModel(private val archivio: ArchivioImpostazioni) : ViewModel() {
    /** `null` finché la lettura non è finita: evita un lampo con la penna sbagliata. */
    val stato: StateFlow<Impostazioni?> =
        archivio.impostazioni.stateIn(viewModelScope, SharingStarted.Eagerly, null)

    fun cambiaPenna(penna: Penna) { viewModelScope.launch { archivio.cambiaPenna(penna) } }
    fun cambiaMano(mano: Mano) { viewModelScope.launch { archivio.cambiaMano(mano) } }
}
