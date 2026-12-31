package it.crucidiano.app.finite

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import it.crucidiano.app.aspetto.Colori
import it.crucidiano.app.aspetto.Filetto
import it.crucidiano.app.aspetto.Stili
import it.crucidiano.app.aspetto.Testo
import it.crucidiano.app.dati.Riepilogo
import it.crucidiano.app.impostazioni.Pagina
import it.crucidiano.motori.Gioco
import it.crucidiano.motori.durata
import it.crucidiano.motori.orologio

/** Per ogni gioco una tabella, con una riga per ogni formato e livello già finito almeno una volta. */
@Composable
fun SchermataStatistiche(righe: List<Riepilogo>, onIndietro: () -> Unit) = Pagina("Statistiche", onIndietro) {
    // Con il carattere grande nome e numeri non stanno su una riga sola: il nome va sopra.
    val grande = LocalDensity.current.fontScale > 1.1f
    for (gioco in Gioco.entries) {
        Testo(gioco.nome, Stili.Titolo.copy(fontSize = 23.sp), Modifier.padding(top = 20.dp, bottom = 8.dp))
        val sue = righe.filter { it.gioco == gioco }.sortedWith(compareBy({ it.formato?.toIntOrNull() ?: 0 }, { it.livello }))
        if (sue.isEmpty()) {
            Filetto()
            Testo("Ancora nessuna partita finita.", Stili.Corpo, Modifier.padding(top = 10.dp), Colori.Secondario)
        } else {
            Row(Modifier.fillMaxWidth().padding(bottom = 4.dp).clearAndSetSemantics {}) { // ogni riga si legge già per intero
                if (!grande) Spacer(Modifier.weight(NOME))
                Numero("FINITE", STRETTA, titolo = true)
                Numero("MEDIA", LARGA, titolo = true)
                Numero("RECORD", LARGA, titolo = true)
                Numero("AIUTI", STRETTA, titolo = true)
            }
            Filetto()
            sue.forEachIndexed { i, r ->
                if (i > 0) Spacer(Modifier.fillMaxWidth().height(1.dp).background(Colori.FiloTenue))
                val che = listOfNotNull(r.formato?.let { "$it×$it" }, r.livello.nome.lowercase()).joinToString(" ").replaceFirstChar(Char::uppercaseChar)
                val media = r.tempo / r.finite
                Column(
                    Modifier.fillMaxWidth().clearAndSetSemantics {
                        contentDescription = "$che: finite ${r.finite}, tempo medio ${durata(media)}, il migliore ${durata(r.migliore)}, aiuti ${r.aiuti}"
                    }.padding(vertical = 7.dp),
                ) {
                    if (grande) Testo(che, Stili.Corpo)
                    Row {
                        if (!grande) Testo(che, Stili.Corpo, Modifier.weight(NOME))
                        Numero("${r.finite}", STRETTA)
                        Numero(orologio(media), LARGA)
                        Numero(orologio(r.migliore), LARGA)
                        Numero("${r.aiuti}", STRETTA)
                    }
                }
            }
        }
    }
    Testo(
        "“Media” e “record” sono i tempi. Contano solo le partite finite: non quelle chiuse prima, né quelle con la soluzione mostrata.",
        Stili.Corpo, Modifier.padding(top = 22.dp), Colori.Secondario,
    )
}

@Composable
private fun RowScope.Numero(testo: String, peso: Float, titolo: Boolean = false) = Testo(
    testo, (if (titolo) Stili.Etichetta.copy(fontSize = 11.sp) else Stili.Corpo.copy(fontFeatureSettings = "tnum")).copy(textAlign = TextAlign.End),
    Modifier.weight(peso), if (titolo) Colori.Secondario else Colori.Inchiostro,
)

private const val NOME = 1.7f
private const val LARGA = 1f
private const val STRETTA = 0.77f
