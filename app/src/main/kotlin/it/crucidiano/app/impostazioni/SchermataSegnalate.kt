package it.crucidiano.app.impostazioni

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import it.crucidiano.app.aspetto.Colori
import it.crucidiano.app.aspetto.Etichetta
import it.crucidiano.app.aspetto.Filetto
import it.crucidiano.app.aspetto.Stili
import it.crucidiano.app.aspetto.Testo
import it.crucidiano.app.aspetto.Voce
import it.crucidiano.app.dati.Segnalazione

/** Le definizioni che non escono più, dall'ultima segnalata. Ognuna si può riammettere. */
@Composable
fun SchermataSegnalate(segnalate: List<Segnalazione>, onRiammetti: (Segnalazione) -> Unit, onIndietro: () -> Unit) =
    Pagina("Definizioni segnalate", onIndietro) {
        Testo(
            if (segnalate.isEmpty()) {
                "Nessuna, per ora. Quando in un cruciverba trovi una definizione sbagliata, tienila premuta per segnalarla."
            } else {
                "Non escono più nelle nuove partite. “Riammetti” le fa tornare."
            },
            Stili.Corpo, Modifier.padding(vertical = 16.dp), Colori.Secondario,
        )
        for (s in segnalate) {
            Filetto()
            Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), Arrangement.spacedBy(12.dp), Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Etichetta(s.risposta)
                    Testo(s.definizione, Stili.Corpo)
                }
                Voce("Riammetti", { onRiammetti(s) }, Modifier.semantics { contentDescription = "Riammetti ${s.definizione}" }.padding(horizontal = 8.dp))
            }
        }
        if (segnalate.isNotEmpty()) Filetto()
    }
