package it.crucidiano.app.crucipuzzle

import android.os.SystemClock
import it.crucidiano.app.dati.ArchivioPartite
import it.crucidiano.app.dati.Esito
import it.crucidiano.app.partita.PartitaViewModel
import it.crucidiano.app.partita.Vibrazione
import it.crucidiano.motori.crucipuzzle.Mossa
import it.crucidiano.motori.crucipuzzle.PartitaCrucipuzzle

class CrucipuzzleViewModel(id: String, archivio: ArchivioPartite, adesso: () -> Long = SystemClock::elapsedRealtime) :
    PartitaViewModel<PartitaCrucipuzzle>(id, archivio, adesso) {

    fun gioca(mossa: Mossa) {
        val prima = inCorso ?: return
        val dopo = prima.applica(mossa)
        if (dopo == prima) return
        if (dopo.stato.trovate != prima.stato.trovate) vibrazioni.trySend(Vibrazione.TROVATA)
        cambia(dopo)
    }

    fun mostraSoluzione() { inCorso?.let { concludi(it.copy(stato = it.stato.copy(prima = null)), Esito.CHIUSA) } }
}
