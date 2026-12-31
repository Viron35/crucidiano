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
import androidx.compose.runtime.remember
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
import it.crucidiano.app.dati.Finita
import it.crucidiano.app.dati.Riepilogo
import it.crucidiano.app.impostazioni.Pagina
import it.crucidiano.motori.Gioco
import it.crucidiano.motori.durata
import it.crucidiano.motori.orologio

/** Una riga: il nome, i quattro numeri e come si legge ad alta voce. */
private class Riga(val nome: String, val numeri: List<String>, val detta: String)

/** Per ogni gioco una tabella, con una riga per ogni formato e livello già finito almeno una volta. */
@Composable
fun SchermataStatistiche(righe: List<Riepilogo>, finite: List<Finita>, onIndietro: () -> Unit) = Pagina("Statistiche", onIndietro) {
    val estreme = remember(finite) { finite.estreme() }
    for (gioco in Gioco.entries) {
        Testo(gioco.nome, Stili.Titolo.copy(fontSize = 23.sp), Modifier.padding(top = 20.dp, bottom = 8.dp))
        val sue = righe.filter { it.gioco == gioco }.sortedWith(compareBy({ it.formato?.toIntOrNull() ?: 0 }, { it.livello }))
        val senzaElenco = estreme.takeIf { gioco == Gioco.CRUCIPUZZLE }.orEmpty()
        if (sue.isEmpty() && senzaElenco.isEmpty()) {
            Filetto()
            Testo("Ancora nessuna partita finita.", Stili.Corpo, Modifier.padding(top = 10.dp), Colori.Secondario)
        }
        if (sue.isNotEmpty()) Tabella(
            listOf("FINITE", "MEDIA", "RECORD", "AIUTI"),
            sue.map { r ->
                val che = listOfNotNull(r.formato?.let { "$it×$it" }, r.livello.nome.lowercase()).joinToString(" ").replaceFirstChar(Char::uppercaseChar)
                val media = r.tempo / r.finite
                Riga(
                    che, listOf("${r.finite}", orologio(media), orologio(r.migliore), "${r.aiuti}"),
                    "$che: finite ${r.finite}, tempo medio ${durata(media)}, il migliore ${durata(r.migliore)}, aiuti ${r.aiuti}",
                )
            },
        )
        if (senzaElenco.isNotEmpty()) Tabella(
            listOf("FINITE", "TUTTE", "RECORD", "AIUTI"),
            senzaElenco.map { e ->
                val che = "${e.formato}×${e.formato} estremo"
                Riga(
                    che, listOf("${e.finite}", "${e.tutte}", "${e.trovate} su ${e.parole}", "${e.aiuti}"),
                    "$che: finite ${e.finite}, con tutte le parole ${e.tutte}, il record è ${e.trovate} parole su ${e.parole}, aiuti ${e.aiuti}",
                )
            },
            if (sue.isEmpty()) Modifier else Modifier.padding(top = 16.dp),
        )
    }
    Testo(
        "“Media” e “record” sono i tempi. Contano solo le partite finite: non quelle chiuse prima, né quelle con la soluzione mostrata." +
            if (estreme.isEmpty()) "" else " Nel livello Estremo il record sono le parole trovate, e “tutte” è quante volte non ne mancava nessuna.",
        Stili.Corpo, Modifier.padding(top = 22.dp), Colori.Secondario,
    )
}

/** Le partite del livello Estremo con la stessa misura. Il record è la partita con più parole trovate, in proporzione. */
internal data class Estreme(val formato: String, val finite: Int, val tutte: Int, val trovate: Int, val parole: Int, val aiuti: Int)

internal fun List<Finita>.estreme(): List<Estreme> = filter { it.trovate != null && it.parole != null }
    .groupBy { it.formato.orEmpty() }.map { (formato, partite) ->
        val (trovate, parole) = partite.map { it.trovate!! to it.parole!! }.maxWith(compareBy({ (t, p) -> t.toFloat() / p }, { it.second }))
        Estreme(formato, partite.size, partite.count { it.trovate == it.parole }, trovate, parole, partite.sumOf { it.aiuti })
    }.sortedBy { it.formato.toIntOrNull() }

@Composable
private fun Tabella(titoli: List<String>, righe: List<Riga>, modifier: Modifier = Modifier) = Column(modifier) {
    // Con il carattere grande nome e numeri non stanno su una riga sola: il nome va sopra.
    val grande = LocalDensity.current.fontScale > 1.1f
    val pesi = listOf(STRETTA, LARGA, LARGA, STRETTA)
    Row(Modifier.fillMaxWidth().padding(bottom = 4.dp).clearAndSetSemantics {}) { // ogni riga si legge già per intero
        if (!grande) Spacer(Modifier.weight(NOME))
        titoli.forEachIndexed { i, titolo -> Numero(titolo, pesi[i], titolo = true) }
    }
    Filetto()
    righe.forEachIndexed { i, r ->
        if (i > 0) Spacer(Modifier.fillMaxWidth().height(1.dp).background(Colori.FiloTenue))
        Column(Modifier.fillMaxWidth().clearAndSetSemantics { contentDescription = r.detta }.padding(vertical = 7.dp)) {
            if (grande) Testo(r.nome, Stili.Corpo)
            Row {
                if (!grande) Testo(r.nome, Stili.Corpo, Modifier.weight(NOME))
                r.numeri.forEachIndexed { n, numero -> Numero(numero, pesi[n]) }
            }
        }
    }
}

@Composable
private fun RowScope.Numero(testo: String, peso: Float, titolo: Boolean = false) = Testo(
    testo, (if (titolo) Stili.Etichetta.copy(fontSize = 11.sp) else Stili.Corpo.copy(fontFeatureSettings = "tnum")).copy(textAlign = TextAlign.End),
    Modifier.weight(peso), if (titolo) Colori.Secondario else Colori.Inchiostro,
)

private const val NOME = 1.7f
private const val LARGA = 1f
private const val STRETTA = 0.77f
