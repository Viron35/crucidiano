package it.crucidiano.app.partita

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import it.crucidiano.app.aspetto.Pulsante
import it.crucidiano.app.aspetto.Stili
import it.crucidiano.app.aspetto.Testo
import it.crucidiano.app.dati.ArchivioPartite
import it.crucidiano.app.dati.Creazione
import it.crucidiano.motori.Partita
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.time.measureTimedValue

/** [S] sono le scelte del gioco: il livello nel sudoku, anche tema e misura nel crucipuzzle. */
data class NuovaPartita<S>(
    val scelta: S? = null, // null finché non si legge l'ultima
    val inCorso: Boolean = false,
    val esito: Creazione? = null,
)

/**
 * Sceglie e crea lo schema, uguale per tutti i giochi. Con [subito] la creazione parte da sola, come dopo una partita
 * finita. [genera] gira in disparte e restituisce `null` se interrotta; [annota] riceve anche quanto ci ha messo.
 */
class NuovaPartitaViewModel<S : Any>(
    subito: S?,
    private val archivio: ArchivioPartite,
    ultima: suspend () -> S,
    private val genera: suspend (S, interrotto: () -> Boolean) -> Partita?,
    private val annota: suspend (S, Partita, Long) -> Unit,
) : ViewModel() {
    private val _stato = MutableStateFlow(NuovaPartita(subito))
    val stato: StateFlow<NuovaPartita<S>> = _stato.asStateFlow()
    private var lavoro: Job? = null

    init {
        if (subito != null) inizia() else viewModelScope.launch { scegli(ultima()) }
    }

    fun scegli(scelta: S) { if (!_stato.value.inCorso) _stato.value = NuovaPartita(scelta) }

    fun inizia() {
        val scelta = _stato.value.scelta ?: return
        if (_stato.value.inCorso || _stato.value.esito is Creazione.Riuscita) return
        _stato.value = NuovaPartita(scelta, inCorso = true)
        lavoro = viewModelScope.launch {
            val (partita, durata) = withContext(Dispatchers.Default) { measureTimedValue { genera(scelta) { !isActive } } }
            // Da qui la partita esiste tutta intera oppure non esiste: se si interrompe prima, non resta nulla.
            val esito = archivio.crea(partita ?: return@launch)
            if (esito is Creazione.Riuscita) annota(scelta, partita, durata.inWholeMilliseconds)
            _stato.value = NuovaPartita(scelta, esito = esito)
        }
    }

    fun annulla() {
        lavoro?.cancel()
        _stato.value = NuovaPartita(_stato.value.scelta)
    }
}

/** Il fondo di ogni pagina "Nuova partita": il pulsante, l'attesa o il motivo per cui non è riuscita. */
@Composable
fun Inizia(stato: NuovaPartita<*>, onInizia: () -> Unit, onAnnulla: () -> Unit) = Column(
    Modifier.fillMaxWidth().padding(top = 22.dp).heightIn(min = 48.dp),
    Arrangement.spacedBy(14.dp), Alignment.CenterHorizontally,
) {
    if (stato.inCorso) {
        var lunga by remember { mutableStateOf(false) }
        LaunchedEffect(Unit) { delay(1000); lunga = true }
        Testo("Sto componendo lo schema", Stili.Corsivo.copy(fontSize = 18.sp), Modifier.padding(vertical = 12.dp))
        if (lunga) Pulsante("Annulla", onAnnulla, Modifier.fillMaxWidth())
    } else {
        Pulsante("Inizia", onInizia, Modifier.fillMaxWidth(), principale = true)
        if (stato.esito == Creazione.Fallita) {
            Testo(
                "Non riesco a salvare la partita: la memoria del dispositivo è piena.",
                Stili.Corpo.copy(textAlign = TextAlign.Center),
            )
        }
    }
}
