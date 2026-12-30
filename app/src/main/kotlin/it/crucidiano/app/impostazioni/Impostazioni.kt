package it.crucidiano.app.impostazioni

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import it.crucidiano.app.aspetto.Penna
import it.crucidiano.motori.Livello
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** La mano che tocca: decide da che lato stanno tastiera e comandi. Nell'ordine in cui si vedono. */
enum class Mano(val nome: String) { SINISTRA("Sinistra"), DESTRA("Destra") }

data class Impostazioni(
    val penna: Penna = Penna.BLU,
    val mano: Mano = Mano.DESTRA,
    val cronometro: Boolean = false,
    val vibrazione: Boolean = true,
    /** Gli sbagli si segnano appena scritti, senza chiedere Verifica. */
    val erroriSubito: Boolean = false,
    /** Riga, colonna e riquadro della casella scelta. */
    val zona: Boolean = true,
    val cifreUguali: Boolean = true,
)

/** Quanto è durata la creazione di uno schema, in millisecondi. Si legge in "Informazioni". */
data class TempoCreazione(val livello: Livello, val durata: Long)

class ArchivioImpostazioni(private val dati: DataStore<Preferences>) {
    val impostazioni: Flow<Impostazioni> = dati.data.map { it.impostazioni() }

    private fun Preferences.impostazioni() = Impostazioni().let { iniziali ->
        Impostazioni(
            this[PENNA].voce(iniziali.penna), this[MANO].voce(iniziali.mano), this[CRONOMETRO] ?: iniziali.cronometro,
            this[VIBRAZIONE] ?: iniziali.vibrazione, this[ERRORI_SUBITO] ?: iniziali.erroriSubito,
            this[ZONA] ?: iniziali.zona, this[CIFRE_UGUALI] ?: iniziali.cifreUguali,
        )
    }

    /** L'ultimo livello scelto, già selezionato alla partita successiva. */
    val livelloSudoku: Flow<Livello> = dati.data.map { it[LIVELLO_SUDOKU].voce(Livello.FACILE) }

    /** Le ultime creazioni di sudoku, dalla più recente. */
    val creazioni: Flow<List<TempoCreazione>> = dati.data.map { p ->
        p[CREAZIONI].orEmpty().lines().mapNotNull { riga ->
            val (livello, durata) = riga.split(' ').takeIf { it.size == 2 } ?: return@mapNotNull null
            TempoCreazione(livello.voce(Livello.FACILE), durata.toLongOrNull() ?: return@mapNotNull null)
        }
    }

    /** [modifica] riceve i valori appena letti: due cambi ravvicinati non si cancellano a vicenda. */
    suspend fun cambia(modifica: (Impostazioni) -> Impostazioni) {
        dati.edit { p ->
            val nuove = modifica(p.impostazioni())
            p[PENNA] = nuove.penna.name
            p[MANO] = nuove.mano.name
            p[CRONOMETRO] = nuove.cronometro
            p[VIBRAZIONE] = nuove.vibrazione
            p[ERRORI_SUBITO] = nuove.erroriSubito
            p[ZONA] = nuove.zona
            p[CIFRE_UGUALI] = nuove.cifreUguali
        }
    }

    suspend fun sudokuCreato(livello: Livello, durata: Long) {
        dati.edit { p ->
            p[LIVELLO_SUDOKU] = livello.name
            p[CREAZIONI] = (listOf("${livello.name} $durata") + p[CREAZIONI].orEmpty().lines()).take(8).joinToString("\n").trim()
        }
    }

    private companion object {
        val PENNA = stringPreferencesKey("penna")
        val MANO = stringPreferencesKey("mano")
        val CRONOMETRO = booleanPreferencesKey("cronometro")
        val VIBRAZIONE = booleanPreferencesKey("vibrazione")
        val ERRORI_SUBITO = booleanPreferencesKey("errori_subito")
        val ZONA = booleanPreferencesKey("sudoku_zona")
        val CIFRE_UGUALI = booleanPreferencesKey("sudoku_cifre_uguali")
        val LIVELLO_SUDOKU = stringPreferencesKey("sudoku_livello")
        val CREAZIONI = stringPreferencesKey("sudoku_creazioni")

        /** Un valore sconosciuto, per esempio di una versione futura, torna a quello iniziale. */
        inline fun <reified T : Enum<T>> String?.voce(iniziale: T): T =
            enumValues<T>().firstOrNull { it.name == this } ?: iniziale
    }
}

class ImpostazioniViewModel(private val archivio: ArchivioImpostazioni) : ViewModel() {
    /** `null` finché la lettura non è finita: evita un lampo con la penna sbagliata. */
    val stato: StateFlow<Impostazioni?> =
        archivio.impostazioni.stateIn(viewModelScope, SharingStarted.Eagerly, null)

    fun cambia(modifica: (Impostazioni) -> Impostazioni) { viewModelScope.launch { archivio.cambia(modifica) } }

    val creazioni: Flow<List<TempoCreazione>> = archivio.creazioni
}
