package it.crucidiano.app.partita

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import it.crucidiano.app.aspetto.Colori
import it.crucidiano.app.aspetto.Filetto
import it.crucidiano.app.aspetto.Pulsante
import it.crucidiano.app.aspetto.Stili
import it.crucidiano.app.aspetto.Testo
import it.crucidiano.app.crociate.MiniaturaCrociate
import it.crucidiano.app.crucipuzzle.MiniaturaCrucipuzzle
import it.crucidiano.app.crucipuzzle.progresso
import it.crucidiano.app.dati.PartitaAperta
import it.crucidiano.app.impostazioni.Pagina
import it.crucidiano.app.sudoku.MiniaturaSudoku
import it.crucidiano.motori.Gioco
import it.crucidiano.motori.alla
import it.crucidiano.motori.crociate.PartitaCrociate
import it.crucidiano.motori.crucipuzzle.PartitaCrucipuzzle
import it.crucidiano.motori.sudoku.PartitaSudoku

@Composable
fun PartitaIlleggibile(modifier: Modifier = Modifier) = Testo(
    "Questa partita si è rovinata e non si può aprire. Resta conservata finché non la chiudi.", Stili.Corpo, modifier,
)

/** L'elenco delle partite aperte di un gioco. Con [perNuova] serve a fare posto alla sesta. */
@Composable
fun SchermataAperte(
    gioco: Gioco, aperte: List<PartitaAperta>, perNuova: Boolean, onRiprendi: (String) -> Unit, onChiudi: (String) -> Unit,
    onIndietro: () -> Unit,
) {
    var daChiudere by rememberSaveable { mutableStateOf<String?>(null) }
    Box(Modifier.fillMaxSize()) {
        Pagina(when (gioco) {
            Gioco.CROCIATE -> "Parole crociate aperte"
            Gioco.CRUCIPUZZLE -> "Crucipuzzle aperti"
            Gioco.SUDOKU -> "Sudoku aperti"
        }, onIndietro) {
            val testo = when {
                aperte.isEmpty() -> "Nessuna partita aperta."
                perNuova -> "Hai già cinque partite aperte. Chiudine una per cominciarne un’altra."
                else -> null
            }
            if (testo != null) Testo(testo, Stili.Corpo.copy(fontSize = 17.sp), Modifier.padding(top = 18.dp, bottom = 6.dp))
            aperte.forEachIndexed { i, partita ->
                if (i > 0 || perNuova) Filetto()
                Row(Modifier.fillMaxWidth().padding(vertical = 16.dp), Arrangement.spacedBy(16.dp)) {
                    val aperta = partita.partita
                    when (aperta) {
                        is PartitaCrociate -> MiniaturaCrociate(aperta, Modifier.size(112.dp))
                        is PartitaSudoku -> MiniaturaSudoku(aperta, Modifier.size(112.dp))
                        is PartitaCrucipuzzle -> MiniaturaCrucipuzzle(aperta, Modifier.size(112.dp))
                    }
                    Column(Modifier.weight(1f)) {
                        Testo(
                            when (aperta) {
                                is PartitaCrociate -> "${partita.livello.nome} ${aperta.lato}×${aperta.lato}"
                                is PartitaCrucipuzzle -> "${aperta.schema.tema.nome} ${aperta.lato}×${aperta.lato}"
                                else -> partita.livello.nome
                            },
                            Stili.Titolo.copy(fontSize = 23.sp),
                        )
                        val punto = when {
                            aperta is PartitaCrucipuzzle -> "Livello ${aperta.livello.nome.lowercase()}. ${aperta.progresso()}"
                            partita.percentuale == 0 -> "Ancora tutto da riempire"
                            else -> "Completato ${alla(partita.percentuale)} per cento"
                        }
                        if (aperta == null) PartitaIlleggibile(Modifier.padding(vertical = 8.dp))
                        else Testo(punto, Stili.Corpo, Modifier.padding(top = 4.dp, bottom = 12.dp), Colori.Secondario)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (aperta != null) {
                                Pulsante("Riprendi", { onRiprendi(partita.id) }, Modifier.weight(1f), principale = !perNuova)
                            }
                            Pulsante("Chiudi", { daChiudere = partita.id }, Modifier.weight(1f), principale = perNuova)
                        }
                    }
                }
            }
        }
        daChiudere?.let { id ->
            Domanda(
                "Chiudere la partita?", "Non si potrà più riaprire e non entra nelle statistiche.",
                "Chiudi la partita", { onChiudi(id) }, onChiudi = { daChiudere = null },
            )
        }
    }
}
