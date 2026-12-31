package it.crucidiano.app.sudoku

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import it.crucidiano.app.aspetto.Colori
import it.crucidiano.app.aspetto.Scelta
import it.crucidiano.app.aspetto.Stili
import it.crucidiano.app.aspetto.Testo
import it.crucidiano.app.dati.ArchivioPartite
import it.crucidiano.app.impostazioni.ArchivioImpostazioni
import it.crucidiano.app.impostazioni.Pagina
import it.crucidiano.app.partita.Inizia
import it.crucidiano.app.partita.NuovaPartita
import it.crucidiano.app.partita.NuovaPartitaViewModel
import it.crucidiano.motori.Livello
import it.crucidiano.motori.sudoku.PartitaSudoku
import it.crucidiano.motori.sudoku.SchemaSudoku
import it.crucidiano.motori.sudoku.generaSudoku
import kotlinx.coroutines.flow.first
import kotlin.random.Random

fun nuovoSudoku(
    subito: Livello?, archivio: ArchivioPartite, impostazioni: ArchivioImpostazioni,
    genera: (Livello, Random, () -> Boolean) -> SchemaSudoku? = ::generaSudoku,
) = NuovaPartitaViewModel(
    subito, archivio,
    ultima = { impostazioni.livelloSudoku.first() },
    genera = { livello, interrotto -> genera(livello, Random.Default, interrotto)?.let(::PartitaSudoku) },
    annota = { livello, _, durata -> impostazioni.sudokuCreato(livello, durata) },
)

internal val spiegazioni = mapOf(
    Livello.FACILE to "Guarda un riquadro alla volta: la cifra giusta si trova sempre lì.",
    Livello.MEDIO to "Bisogna incrociare anche righe e colonne.",
    Livello.DIFFICILE to "Servono le note, per escludere cifre a coppie.",
    Livello.ESPERTO to "Figure rare da riconoscere. Sempre con la logica, mai tirando a indovinare.",
)

@Composable
fun SchermataNuovoSudoku(
    stato: NuovaPartita<Livello>, onScegli: (Livello) -> Unit, onInizia: () -> Unit, onAnnulla: () -> Unit, onIndietro: () -> Unit,
) = Pagina("Nuovo sudoku", onIndietro) {
    Column(Modifier.padding(top = 18.dp).selectableGroup(), Arrangement.spacedBy(10.dp)) {
        Livello.entries.forEach { livello ->
            Scelta(livello == stato.scelta, { onScegli(livello) }, Modifier.fillMaxWidth(), Alignment.Start) {
                Testo(livello.nome, Stili.Titolo.copy(fontSize = 21.sp), Modifier.padding(horizontal = 8.dp))
                Testo(
                    spiegazioni.getValue(livello), Stili.Corpo, Modifier.padding(start = 8.dp, end = 8.dp, top = 4.dp),
                    Colori.Secondario,
                )
            }
        }
    }
    Inizia(stato, onInizia, onAnnulla)
}
