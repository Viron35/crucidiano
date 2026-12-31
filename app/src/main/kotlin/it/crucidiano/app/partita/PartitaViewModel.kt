package it.crucidiano.app.partita

import android.os.SystemClock
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import it.crucidiano.app.dati.ArchivioPartite
import it.crucidiano.app.dati.Esito
import it.crucidiano.app.dati.PartitaSalvata
import it.crucidiano.app.dati.partita
import it.crucidiano.motori.Cronometro
import it.crucidiano.motori.Partita
import it.crucidiano.motori.PartitaIlleggibile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

sealed interface StatoPartita<out P> {
    data object Lettura : StatoPartita<Nothing>
    /** La partita non è più aperta, per esempio perché è finita prima che Android chiudesse l'app. */
    data object Assente : StatoPartita<Nothing>
    data object Illeggibile : StatoPartita<Nothing>
    data class Aperta<P>(val partita: P, val fine: Fine? = null) : StatoPartita<P>
}

/** Cosa si sente sotto il dito. */
enum class Vibrazione { CONFLITTO, TROVATA, FINE }

/** Lettura, salvataggio, tempo e fine di una partita: uguali nei tre giochi. Le mosse le aggiunge ogni gioco. */
abstract class PartitaViewModel<P : Partita>(
    private val id: String,
    private val archivio: ArchivioPartite,
    private val adesso: () -> Long = SystemClock::elapsedRealtime,
) : ViewModel() {
    private val _stato = MutableStateFlow<StatoPartita<P>>(StatoPartita.Lettura)
    val stato: StateFlow<StatoPartita<P>> = _stato.asStateFlow()

    /** Falso dopo cinque minuti senza tocchi: lo schermo può spegnersi. */
    val attivo: StateFlow<Boolean> get() = _attivo
    private val _attivo = MutableStateFlow(true)
    val salvataggioFallito: StateFlow<Boolean> = archivio.fallito
    val vibrazioni = Channel<Vibrazione>(Channel.CONFLATED)

    private var salvata: PartitaSalvata? = null
    private var cronometro = Cronometro()
    private var inPrimoPiano = false
    private var legge = false
    private var attesaPausa: Job? = null

    init {
        viewModelScope.launch {
            val letta = archivio.leggi(id)
            _stato.value = if (letta == null) StatoPartita.Assente else try {
                @Suppress("UNCHECKED_CAST") // il gioco è lo stesso della schermata che apre la partita
                val partita = withContext(Dispatchers.Default) { letta.partita() } as P
                salvata = letta
                cronometro = Cronometro(letta.tempo)
                if (inPrimoPiano) riprendi()
                StatoPartita.Aperta(partita)
            } catch (_: PartitaIlleggibile) {
                StatoPartita.Illeggibile
            }
        }
    }

    /** La partita, finché si può giocare. */
    protected val inCorso: P? get() = (_stato.value as? StatoPartita.Aperta)?.takeIf { it.fine == null }?.partita

    fun tempo() = cronometro.tempo(adesso())

    protected fun cambia(partita: P) {
        _stato.value = StatoPartita.Aperta(partita)
        salva()
    }

    /** [mostrata] è la partita come resta sullo schermo. */
    protected fun concludi(mostrata: P, esito: Esito) {
        val salvata = salvata ?: return
        ferma(salva = false)
        val fine = Fine(esito, tempo(), mostrata.aiuti)
        _stato.value = StatoPartita.Aperta(mostrata, fine)
        archivio.concludi(salvata, mostrata, fine.tempo, esito)
    }

    private fun salva() {
        val partita = inCorso ?: return
        archivio.salva(id, partita, tempo())
    }

    /** Lo schermo della partita torna in primo piano. */
    fun riprendi() {
        inPrimoPiano = true
        if (salvata == null || _stato.value.let { it is StatoPartita.Aperta && it.fine != null }) return
        if (!legge) cronometro = cronometro.riprendi(adesso())
        aspettaPausa()
    }

    /** Mentre si legge la guida il tempo sta fermo. */
    fun leggeGuida(si: Boolean) {
        if (si == legge || inCorso == null) return
        legge = si
        cronometro = if (si) cronometro.ferma(adesso()) else if (inPrimoPiano) cronometro.riprendi(adesso()) else cronometro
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
