package it.crucidiano.app.sudoku

import android.os.SystemClock
import it.crucidiano.app.dati.ArchivioPartite
import it.crucidiano.app.dati.Esito
import it.crucidiano.app.partita.PartitaViewModel
import it.crucidiano.app.partita.Vibrazione
import it.crucidiano.motori.sudoku.Mossa
import it.crucidiano.motori.sudoku.PartitaSudoku

class SudokuViewModel(id: String, archivio: ArchivioPartite, adesso: () -> Long = SystemClock::elapsedRealtime) :
    PartitaViewModel<PartitaSudoku>(id, archivio, adesso) {

    fun gioca(mossa: Mossa) {
        val prima = inCorso ?: return
        val dopo = prima.applica(mossa)
        if (dopo == prima) return
        if (dopo.risolta) {
            vibrazioni.trySend(Vibrazione.FINE)
            return concludi(dopo.ferma(), Esito.FINITA)
        }
        val scrive = mossa is Mossa.Cifra || mossa is Mossa.Seleziona // con una cifra attiva anche scegliere scrive
        if (scrive && !prima.conflitti.containsAll(dopo.conflitti)) vibrazioni.trySend(Vibrazione.CONFLITTO)
        cambia(dopo)
    }

    fun mostraSoluzione() { inCorso?.let { concludi(it.ferma(), Esito.CHIUSA) } }

    /** Senza selezione, pannelli e segni: a partita finita resta solo la griglia. */
    private fun PartitaSudoku.ferma() =
        copy(stato = stato.copy(selezione = null, attiva = null, aiuto = null, sbagliate = null))
}
