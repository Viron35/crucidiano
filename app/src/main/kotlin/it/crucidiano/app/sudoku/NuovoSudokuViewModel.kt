package it.crucidiano.app.sudoku

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import it.crucidiano.app.dati.ArchivioPartite
import it.crucidiano.app.dati.Creazione
import it.crucidiano.app.impostazioni.ArchivioImpostazioni
import it.crucidiano.motori.Livello
import it.crucidiano.motori.sudoku.SchemaSudoku
import it.crucidiano.motori.sudoku.generaSudoku
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.random.Random
import kotlin.time.measureTimedValue

data class NuovoSudoku(
    val livello: Livello? = null, // null finché non si legge l'ultimo scelto
    val inCorso: Boolean = false,
    val esito: Creazione? = null,
)

/** Sceglie il livello e crea lo schema. Con [subito] la creazione parte da sola, come dopo una partita finita. */
class NuovoSudokuViewModel(
    subito: Livello?,
    private val archivio: ArchivioPartite,
    private val impostazioni: ArchivioImpostazioni,
    private val genera: (Livello, Random, () -> Boolean) -> SchemaSudoku? = ::generaSudoku,
) : ViewModel() {
    private val _stato = MutableStateFlow(NuovoSudoku(subito))
    val stato: StateFlow<NuovoSudoku> = _stato.asStateFlow()
    private var lavoro: Job? = null

    init {
        if (subito != null) inizia() else viewModelScope.launch { scegli(impostazioni.livelloSudoku.first()) }
    }

    fun scegli(livello: Livello) { if (!_stato.value.inCorso) _stato.value = NuovoSudoku(livello) }

    fun inizia() {
        val livello = _stato.value.livello ?: return
        if (_stato.value.inCorso || _stato.value.esito is Creazione.Riuscita) return
        _stato.value = NuovoSudoku(livello, inCorso = true)
        lavoro = viewModelScope.launch {
            val (schema, durata) = withContext(Dispatchers.Default) {
                measureTimedValue { genera(livello, Random.Default) { !isActive } }
            }
            // Da qui la partita esiste tutta intera oppure non esiste: se si interrompe prima, non resta nulla.
            val esito = archivio.crea(schema ?: return@launch)
            if (esito is Creazione.Riuscita) impostazioni.sudokuCreato(livello, durata.inWholeMilliseconds)
            _stato.value = NuovoSudoku(livello, esito = esito)
        }
    }

    fun annulla() {
        lavoro?.cancel()
        _stato.value = NuovoSudoku(_stato.value.livello)
    }
}
