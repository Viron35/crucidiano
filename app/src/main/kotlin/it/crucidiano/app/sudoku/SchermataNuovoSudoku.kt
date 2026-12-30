package it.crucidiano.app.sudoku

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectableGroup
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
import it.crucidiano.app.aspetto.Colori
import it.crucidiano.app.aspetto.Pulsante
import it.crucidiano.app.aspetto.Scelta
import it.crucidiano.app.aspetto.Stili
import it.crucidiano.app.aspetto.Testo
import it.crucidiano.app.dati.Creazione
import it.crucidiano.app.impostazioni.Pagina
import it.crucidiano.motori.Livello
import kotlinx.coroutines.delay

private val spiegazioni = mapOf(
    Livello.FACILE to "Guarda un riquadro alla volta: la cifra giusta si trova sempre lì.",
    Livello.MEDIO to "Bisogna incrociare anche righe e colonne.",
    Livello.DIFFICILE to "Servono le note, per escludere cifre a coppie.",
    Livello.ESPERTO to "Figure rare da riconoscere. Sempre con la logica, mai tirando a indovinare.",
)

@Composable
fun SchermataNuovoSudoku(
    stato: NuovoSudoku, onScegli: (Livello) -> Unit, onInizia: () -> Unit, onAnnulla: () -> Unit, onIndietro: () -> Unit,
) = Pagina("Nuovo sudoku", onIndietro) {
    Column(Modifier.padding(top = 18.dp).selectableGroup(), Arrangement.spacedBy(10.dp)) {
        Livello.entries.forEach { livello ->
            Scelta(livello == stato.livello, { onScegli(livello) }, Modifier.fillMaxWidth(), Alignment.Start) {
                Testo(livello.nome, Stili.Titolo.copy(fontSize = 21.sp), Modifier.padding(horizontal = 8.dp))
                Testo(
                    spiegazioni.getValue(livello), Stili.Corpo, Modifier.padding(start = 8.dp, end = 8.dp, top = 4.dp),
                    Colori.Secondario,
                )
            }
        }
    }
    Column(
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
}
