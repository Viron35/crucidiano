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
        if (dopo.finita) {
            vibrazioni.trySend(Vibrazione.FINE)
            return concludi(dopo.ferma(), Esito.FINITA)
        }
        if (dopo.stato.trovate != prima.stato.trovate) vibrazioni.trySend(Vibrazione.TROVATA)
        cambia(dopo)
    }

    fun mostraSoluzione() { inCorso?.let { concludi(it.ferma(), Esito.CHIUSA) } }

    /** A partita finita non resta niente di scelto o di aperto. */
    private fun PartitaCrucipuzzle.ferma() = copy(stato = stato.copy(prima = null, cursore = null, aiuto = null))
}
