package it.crucidiano.app.finite

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import it.crucidiano.app.aspetto.Colori
import it.crucidiano.app.aspetto.Disposizione
import it.crucidiano.app.aspetto.Stili
import it.crucidiano.app.aspetto.Testo
import it.crucidiano.app.crociate.ElenchiAffiancati
import it.crucidiano.app.crociate.ElencoDefinizioni
import it.crucidiano.app.crociate.GrigliaCrociate
import it.crucidiano.app.crociate.Vista
import it.crucidiano.app.crucipuzzle.CrucipuzzleRivisto
import it.crucidiano.app.crucipuzzle.GrigliaCrucipuzzle
import it.crucidiano.app.dati.Finita
import it.crucidiano.app.impostazioni.Impostazioni
import it.crucidiano.app.impostazioni.Pagina
import it.crucidiano.app.partita.Avviso
import it.crucidiano.app.partita.IntestazionePartita
import it.crucidiano.app.partita.PaginaDiGioco
import it.crucidiano.app.partita.Riserva
import it.crucidiano.app.sudoku.GrigliaSudoku
import it.crucidiano.motori.Partita
import it.crucidiano.motori.crociate.Mossa
import it.crucidiano.motori.crociate.PartitaCrociate
import it.crucidiano.motori.crucipuzzle.PartitaCrucipuzzle
import it.crucidiano.motori.durata
import it.crucidiano.motori.sudoku.PartitaSudoku
import java.time.LocalDate

/** Una partita finita, com'era alla fine. Non si gioca: nelle parole crociate si toccano solo caselle e definizioni, per leggerle. */
@Composable
fun SchermataRivista(
    finita: Finita, partita: Partita?, impostazioni: Impostazioni, onIndietro: () -> Unit, oggi: LocalDate = LocalDate.now(),
) {
    if (partita == null) return Pagina(finita.gioco.nome, onIndietro) {
        Testo("Questa partita si è rovinata e non si può rivedere. Resta nelle statistiche.", Stili.Corpo, Modifier.padding(top = 20.dp))
    }
    var crociate by remember(partita) { mutableStateOf(partita as? PartitaCrociate) }
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val disposizione = Disposizione.per(maxWidth, maxHeight)
        val telefono = disposizione == Disposizione.TELEFONO
        val affiancato = disposizione == Disposizione.TABLET_ORIZZONTALE
        val margine = if (telefono) 8.dp else 20.dp
        PaginaDiGioco(
            // Accanto a un sudoku non c'è niente da leggere: la griglia resta al centro.
            if (partita is PartitaSudoku) Disposizione.TABLET_VERTICALE else disposizione, impostazioni.mano,
            Modifier.align(Alignment.TopCenter).safeDrawingPadding().widthIn(max = if (affiancato) 1200.dp else 660.dp)
                .padding(start = margine, end = margine, bottom = margine),
            intestazione = { IntestazionePartita(finita.gioco.nome, partita, inCorso = false, null, onIndietro, {}, {}) },
            sopra = {
                Column(Modifier.fillMaxWidth().padding(bottom = 6.dp)) {
                    Avviso(giornoEOra(finita.quando, oggi))
                    val note = listOf(durata(finita.tempo)) + finita.note().ifEmpty { listOf("senza aiuti") }
                    Testo(note.joinToString(" · "), Stili.Corpo.copy(textAlign = TextAlign.Center), Modifier.fillMaxWidth(), Colori.Secondario)
                }
            },
            griglia = {
                when (partita) {
                    is PartitaCrociate -> crociate?.let { c ->
                        GrigliaCrociate(
                            c, Vista(c.lato), massima = 1f, sbagliate = emptySet(), soluzione = false, giocabile = true, onVista = {},
                            onCasella = { crociate = c.applica(Mossa.Tocca(it)) },
                        )
                    }
                    is PartitaCrucipuzzle -> GrigliaCrucipuzzle(partita, soluzione = true, giocabile = false)
                    is PartitaSudoku -> GrigliaSudoku(
                        partita.copy(stato = partita.stato.copy(selezione = null, attiva = null)), impostazioni, selezione = false,
                    ) {}
                }
            },
            comandi = {
                val sotto = Modifier.then(Riserva(230.dp)).padding(top = if (affiancato) 0.dp else 8.dp)
                when (partita) {
                    is PartitaCrociate -> crociate?.let { c ->
                        val scegli = { parola: Int -> crociate = c.applica(Mossa.Scegli(parola)) }
                        if (telefono) ElencoDefinizioni(c, scegli, sotto, barrate = false) else ElenchiAffiancati(c, scegli, sotto, barrate = false)
                    }
                    is PartitaCrucipuzzle -> CrucipuzzleRivisto(partita, if (telefono) 15.sp else 20.sp, sotto)
                }
            },
        )
    }
}
