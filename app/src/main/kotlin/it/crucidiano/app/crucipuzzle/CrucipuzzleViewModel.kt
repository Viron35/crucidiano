package it.crucidiano.app.crucipuzzle

import android.os.SystemClock
import androidx.lifecycle.viewModelScope
import it.crucidiano.app.dati.ArchivioPartite
import it.crucidiano.app.dati.Esito
import it.crucidiano.app.partita.PartitaViewModel
import it.crucidiano.app.partita.Vibrazione
import it.crucidiano.motori.Archivio
import it.crucidiano.motori.crucipuzzle.Mossa
import it.crucidiano.motori.crucipuzzle.PartitaCrucipuzzle
import it.crucidiano.motori.crucipuzzle.conosciute
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.random.Random

class CrucipuzzleViewModel(
    id: String, archivio: ArchivioPartite, parole: suspend () -> Archivio, private val caso: Random = Random.Default,
    adesso: () -> Long = SystemClock::elapsedRealtime,
) : PartitaViewModel<PartitaCrucipuzzle>(id, archivio, adesso) {
    private var conosciute = emptySet<String>()

    init { viewModelScope.launch { conosciute = withContext(Dispatchers.Default) { parole().conosciute() } } }

    fun gioca(mossa: Mossa) {
        val prima = inCorso ?: return
        val dopo = prima.applica(mossa, conosciute)
        if (dopo == prima) return
        if (dopo.finita) {
            vibrazioni.trySend(Vibrazione.FINE)
            return concludi(dopo.ferma(), Esito.FINITA)
        }
        if (dopo.stato.trovate != prima.stato.trovate || dopo.stato.fuori != prima.stato.fuori) vibrazioni.trySend(Vibrazione.TROVATA)
        cambia(dopo)
    }

    /** Al livello Estremo: cerchia l'iniziale di una parola a caso tra quelle che mancano. */
    fun suggerisci() { inCorso?.suggeribili?.randomOrNull(caso)?.let { gioca(Mossa.Suggerisci(it)) } }

    /** Al livello Estremo si finisce quando si vuole: conta quante parole si sono trovate. */
    fun consegna() {
        val partita = inCorso ?: return
        vibrazioni.trySend(Vibrazione.FINE)
        concludi(partita.ferma(), Esito.FINITA)
    }

    fun mostraSoluzione() { inCorso?.let { concludi(it.ferma(), Esito.CHIUSA) } }

    /** A partita finita non resta niente di scelto o di aperto. */
    private fun PartitaCrucipuzzle.ferma() = copy(stato = stato.copy(prima = null, cursore = null, aiuto = null))
}
