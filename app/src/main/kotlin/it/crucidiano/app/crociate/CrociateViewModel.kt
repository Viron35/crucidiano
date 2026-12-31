package it.crucidiano.app.crociate

import android.os.SystemClock
import it.crucidiano.app.dati.ArchivioPartite
import it.crucidiano.app.dati.Esito
import it.crucidiano.app.partita.PartitaViewModel
import it.crucidiano.app.partita.Vibrazione
import it.crucidiano.motori.crociate.Mossa
import it.crucidiano.motori.crociate.PartitaCrociate

class CrociateViewModel(id: String, private val archivio: ArchivioPartite, adesso: () -> Long = SystemClock::elapsedRealtime) :
    PartitaViewModel<PartitaCrociate>(id, archivio, adesso) {

    fun gioca(mossa: Mossa) {
        val prima = inCorso ?: return
        val dopo = prima.applica(mossa)
        if (dopo == prima) return
        if (dopo.risolta) {
            vibrazioni.trySend(Vibrazione.FINE)
            return concludi(dopo.ripassata(), Esito.FINITA)
        }
        cambia(dopo)
    }

    /** La definizione che si sta leggendo non uscirà più. Qui, se si può, ne compare un'altra. */
    fun segnala() {
        val partita = inCorso?.takeIf { it.serve(Mossa.Segnala) } ?: return
        archivio.segnala(partita.schema.parole[partita.corrente].p, partita.definizioni(partita.corrente).last())
        gioca(Mossa.Segnala)
    }

    fun mostraSoluzione() { inCorso?.let { concludi(it, Esito.CHIUSA) } }
}
