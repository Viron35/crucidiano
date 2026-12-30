package it.crucidiano.app.sudoku

import android.os.SystemClock
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import it.crucidiano.app.dati.ArchivioPartite
import it.crucidiano.app.dati.Esito
import it.crucidiano.app.dati.PartitaSalvata
import it.crucidiano.app.dati.sudoku
import it.crucidiano.app.partita.Fine
import it.crucidiano.motori.Cronometro
import it.crucidiano.motori.PartitaIlleggibile
import it.crucidiano.motori.sudoku.Mossa
import it.crucidiano.motori.sudoku.PartitaSudoku
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

sealed interface StatoSudoku {
    data object Lettura : StatoSudoku
    /** La partita non è più aperta, per esempio perché è finita prima che Android chiudesse l'app. */
    data object Assente : StatoSudoku
    data object Illeggibile : StatoSudoku
    data class Aperta(val partita: PartitaSudoku, val fine: Fine? = null) : StatoSudoku
}

/** Cosa si sente sotto il dito. */
enum class Vibrazione { CONFLITTO, FINE }

class SudokuViewModel(
    private val id: String,
    private val archivio: ArchivioPartite,
    private val adesso: () -> Long = SystemClock::elapsedRealtime,
) : ViewModel() {
    private val _stato = MutableStateFlow<StatoSudoku>(StatoSudoku.Lettura)
    val stato: StateFlow<StatoSudoku> = _stato.asStateFlow()

    /** Falso dopo cinque minuti senza tocchi: lo schermo può spegnersi. */
    val attivo: StateFlow<Boolean> get() = _attivo
    private val _attivo = MutableStateFlow(true)
    val salvataggioFallito: StateFlow<Boolean> = archivio.fallito
    val vibrazioni = Channel<Vibrazione>(Channel.CONFLATED)

    private var salvata: PartitaSalvata? = null
    private var cronometro = Cronometro()
    private var inPrimoPiano = false
    private var attesaPausa: Job? = null

    init {
        viewModelScope.launch {
            val letta = archivio.leggi(id)
            _stato.value = if (letta == null) StatoSudoku.Assente else try {
                val partita = withContext(Dispatchers.Default) { letta.sudoku() }
                salvata = letta
                cronometro = Cronometro(letta.tempo)
                if (inPrimoPiano) riprendi()
                StatoSudoku.Aperta(partita)
            } catch (_: PartitaIlleggibile) {
                StatoSudoku.Illeggibile
            }
        }
    }

    private val inCorso get() = (_stato.value as? StatoSudoku.Aperta)?.takeIf { it.fine == null }?.partita

    fun tempo() = cronometro.tempo(adesso())

    fun gioca(mossa: Mossa) {
        val prima = inCorso ?: return
        val dopo = prima.applica(mossa)
        if (dopo == prima) return
        if (dopo.risolta) {
            vibrazioni.trySend(Vibrazione.FINE)
            return concludi(dopo, Esito.FINITA)
        }
        val scrive = mossa is Mossa.Cifra || mossa is Mossa.Seleziona // con una cifra attiva anche scegliere scrive
        if (scrive && !prima.conflitti.containsAll(dopo.conflitti)) vibrazioni.trySend(Vibrazione.CONFLITTO)
        _stato.value = StatoSudoku.Aperta(dopo)
        salva()
    }

    fun mostraSoluzione() { inCorso?.let { concludi(it, Esito.CHIUSA) } }

    private fun concludi(partita: PartitaSudoku, esito: Esito) {
        val salvata = salvata ?: return
        ferma(salva = false)
        val fine = Fine(esito, tempo(), partita.stato.aiuti)
        val ferma = partita.stato.copy(selezione = null, attiva = null, aiuto = null, sbagliate = null)
        _stato.value = StatoSudoku.Aperta(partita.copy(stato = ferma), fine)
        archivio.concludi(salvata, partita, fine.tempo, esito)
    }

    private fun salva() {
        val partita = inCorso ?: return
        archivio.salva(id, partita, tempo())
    }

    /** Lo schermo della partita torna in primo piano. */
    fun riprendi() {
        inPrimoPiano = true
        if (salvata == null || _stato.value.let { it is StatoSudoku.Aperta && it.fine != null }) return
        cronometro = cronometro.riprendi(adesso())
        aspettaPausa()
    }

    fun ferma(salva: Boolean = true) {
        inPrimoPiano = false
        attesaPausa?.cancel()
        cronometro = cronometro.ferma(adesso())
        if (salva) salva()
    }

    /** Ogni tocco sullo schermo, anche fuori dalla griglia. */
    fun tocco() {
        if (inCorso == null) return
        cronometro = cronometro.tocco(adesso())
        aspettaPausa()
    }

    private fun aspettaPausa() {
        _attivo.value = true
        attesaPausa?.cancel()
        attesaPausa = viewModelScope.launch {
            delay(Cronometro.PAUSA)
            _attivo.value = false
        }
    }
}
