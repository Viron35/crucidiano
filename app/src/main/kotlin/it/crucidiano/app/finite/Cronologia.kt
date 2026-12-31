package it.crucidiano.app.finite

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import it.crucidiano.app.aspetto.Colori
import it.crucidiano.app.aspetto.Etichetta
import it.crucidiano.app.aspetto.Filetto
import it.crucidiano.app.aspetto.Scelta
import it.crucidiano.app.aspetto.Stili
import it.crucidiano.app.aspetto.Testo
import it.crucidiano.app.aspetto.fissi
import it.crucidiano.app.dati.Finita
import it.crucidiano.app.impostazioni.PaginaFissa
import it.crucidiano.motori.Gioco
import it.crucidiano.motori.Livello
import it.crucidiano.motori.crucipuzzle.Tema
import it.crucidiano.motori.giorno
import it.crucidiano.motori.orologio
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/** Che partita è: "11×11, medio", "Natura 10×10, medio", "Difficile". Il tema manca nelle partite finite prima della 0.8.2. */
fun descrizione(gioco: Gioco, livello: Livello, formato: String?, tema: String?): String {
    val misura = formato?.let { "$it×$it" }
    val argomento = Tema.entries.find { it.name == tema }?.nome.takeIf { gioco == Gioco.CRUCIPUZZLE }
    val prima = listOfNotNull(argomento, misura).joinToString(" ")
    return if (prima.isEmpty()) livello.nome else "$prima, ${livello.nome.lowercase()}"
}

/** Cosa c'è da notare: "1 aiuto · 3 fuori elenco"; al livello Estremo "19 su 24 · 3 in più". */
internal fun Finita.note(): List<String> = listOfNotNull(
    trovate?.let { "$it\u00A0su\u00A0$parole" },
    if (aiuti == 1) "1\u00A0aiuto" else "$aiuti\u00A0aiuti".takeIf { aiuti > 0 },
    (if (trovate == null) "$fuori\u00A0fuori\u00A0elenco" else "$fuori\u00A0in\u00A0più").takeIf { fuori > 0 },
)

internal fun quando(millisecondi: Long): LocalDateTime = LocalDateTime.ofInstant(Instant.ofEpochMilli(millisecondi), ZoneId.systemDefault())

/** "Oggi alle 14:20", "Martedì 29 dicembre alle 9:05". */
internal fun giornoEOra(millisecondi: Long, oggi: LocalDate = LocalDate.now()): String =
    quando(millisecondi).let { "${giorno(it.toLocalDate(), oggi)} alle ${ORA.format(it)}" }

private val ORA = DateTimeFormatter.ofPattern("H:mm")

/** Tutte le partite finite, dall'ultima, raggruppate per giorno. */
@Composable
fun SchermataCronologia(finite: List<Finita>, onRivedi: (String) -> Unit, onIndietro: () -> Unit, oggi: LocalDate = LocalDate.now()) =
    PaginaFissa("Cronologia", onIndietro) {
        var gioco by rememberSaveable { mutableStateOf<Gioco?>(null) }
        Filtro(gioco) { gioco = it }
        val giorni = remember(finite, gioco) {
            finite.filter { gioco == null || it.gioco == gioco }.groupBy { quando(it.quando).toLocalDate() }
        }
        LazyColumn(Modifier.fillMaxWidth(), contentPadding = PaddingValues(bottom = 24.dp)) {
            if (giorni.isEmpty()) item {
                Testo(
                    if (finite.isEmpty()) "Qui compaiono le partite finite. Per ora nessuna." else "Nessuna partita finita di questo gioco.",
                    Stili.Corpo.copy(fontSize = 17.sp), Modifier.padding(top = 18.dp),
                )
            }
            for ((data, partite) in giorni) {
                item(data.toString()) {
                    Etichetta(giorno(data, oggi), Modifier.padding(top = 20.dp, bottom = 6.dp))
                    Filetto()
                }
                itemsIndexed(partite, { _, p -> p.id }) { i, partita ->
                    if (i > 0) Spacer(Modifier.fillMaxWidth().height(1.dp).background(Colori.FiloTenue))
                    Riga(partita) { onRivedi(partita.id) }
                }
            }
            if (giorni.values.any { p -> p.any { !it.riapribile } }) item {
                Testo(
                    "Quelle senza freccia sono finite prima della versione 0.8.2: lo schema non si conservava, e non si possono rivedere.",
                    Stili.Corpo, Modifier.padding(top = 18.dp), Colori.Secondario,
                )
            }
        }
    }

/** Una riga sola, o due se il carattere grande non lascia posto. */
@Composable
private fun Filtro(scelto: Gioco?, onScelta: (Gioco?) -> Unit) {
    val voci = listOf(null to "Tutte", Gioco.CROCIATE to "Crociate", Gioco.CRUCIPUZZLE to "Crucipuzzle", Gioco.SUDOKU to "Sudoku")
    Column(Modifier.fillMaxWidth().padding(top = 14.dp).selectableGroup(), Arrangement.spacedBy(8.dp)) {
        for (fila in voci.chunked(if (LocalDensity.current.fontScale > 1.1f) 2 else 4)) {
            Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(8.dp)) {
                for ((gioco, nome) in fila) {
                    Scelta(gioco == scelto, { onScelta(gioco) }, Modifier.weight(nome.length + 4f)) { Testo(nome, Stili.Tasto) }
                }
            }
        }
    }
}

@Composable
private fun Riga(partita: Finita, onClick: () -> Unit) {
    val tocco = remember { MutableInteractionSource() }
    val premuta by tocco.collectIsPressedAsState()
    Row(
        Modifier
            .fillMaxWidth()
            .background(if (premuta) Colori.Selezione else Color.Transparent)
            .then(if (partita.riapribile) Modifier.clickable(tocco, indication = null, onClickLabel = "Rivedi", role = Role.Button, onClick = onClick) else Modifier)
            .semantics(mergeDescendants = true) {}
            .heightIn(min = 48.dp).padding(vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Testo(partita.gioco.nome, Stili.Titolo.copy(fontSize = 20.sp))
            val che = descrizione(partita.gioco, partita.livello, partita.formato, partita.tema)
            Testo((listOf(che) + partita.note()).joinToString(" · "), Stili.Corpo, colore = Colori.Secondario)
        }
        Testo(orologio(partita.tempo), Stili.Tasto.copy(fontSize = 17.sp, fontFeatureSettings = "tnum"), Modifier.padding(start = 10.dp))
        // Senza freccia il posto resta, così i tempi sono incolonnati.
        Testo(
            if (partita.riapribile) "›" else "", Stili.Tasto.copy(fontSize = 24.dp.fissi(), textAlign = TextAlign.End),
            Modifier.width(20.dp).offset(y = (-2).dp),
        )
    }
}
