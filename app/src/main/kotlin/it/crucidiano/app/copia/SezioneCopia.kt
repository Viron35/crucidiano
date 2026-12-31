package it.crucidiano.app.copia

import android.content.ClipData
import android.content.Context
import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts.CreateDocument
import androidx.activity.result.contract.ActivityResultContracts.OpenDocument
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import it.crucidiano.app.aspetto.Colori
import it.crucidiano.app.aspetto.Filetto
import it.crucidiano.app.aspetto.Pulsante
import it.crucidiano.app.aspetto.Spunta
import it.crucidiano.app.aspetto.Stili
import it.crucidiano.app.aspetto.Testo
import it.crucidiano.app.dati.ArchivioPartite
import it.crucidiano.app.dati.Importazione
import it.crucidiano.app.finite.descrizione
import it.crucidiano.app.finite.giornoEOra
import it.crucidiano.app.impostazioni.Pagina
import it.crucidiano.motori.alla
import java.io.File

class AzioniCopia(val salva: () -> Unit = {}, val condividi: () -> Unit = {}, val importa: () -> Unit = {})

/** Lega il [modello] alle schermate di Android che scelgono dove salvare, che cosa aprire e con chi condividere. */
@Composable
fun azioniCopia(modello: CopiaViewModel): AzioniCopia {
    val contesto = LocalContext.current
    val file = contesto.contentResolver
    val salva = rememberLauncherForActivityResult(CreateDocument(TIPO)) { dove -> dove?.let { modello.salva { file.openOutputStream(it, "wt") } } }
    // Un file ricevuto da un altro dispositivo può avere un tipo qualsiasi: si lasciano scegliere tutti.
    val apri = rememberLauncherForActivityResult(OpenDocument()) { quale -> quale?.let { modello.importa { file.openInputStream(it) } } }
    LaunchedEffect(modello) { for (f in modello.daCondividere) contesto.startActivity(condividi(contesto, f)) }
    return AzioniCopia({ salva.launch(modello.nome()) }, modello::condividi, { apri.launch(arrayOf("*/*")) })
}

private const val TIPO = "application/json"

internal fun condividi(contesto: Context, file: File): Intent {
    val uri = FileProvider.getUriForFile(contesto, "${contesto.packageName}.file", file)
    val invio = Intent(Intent.ACTION_SEND).setType(TIPO).putExtra(Intent.EXTRA_STREAM, uri).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    invio.clipData = ClipData.newRawUri(null, uri) // per l'anteprima e per il permesso di lettura
    return Intent.createChooser(invio, null)
}

@Composable
fun SezioneCopia(stato: StatoCopia, azioni: AzioniCopia, ultima: Long?) {
    val libera = stato != StatoCopia.Lavora
    Testo(
        "Un file con le partite aperte, quelle finite e le definizioni segnalate: per conservarle o per continuare su un altro dispositivo.",
        Stili.Corpo, Modifier.padding(bottom = 10.dp), Colori.Secondario,
    )
    if (ultima != null) Testo(
        "Ultimo file preparato: ${giornoEOra(ultima).replaceFirstChar(Char::lowercaseChar)}.", Stili.Corpo, Modifier.padding(bottom = 10.dp), Colori.Secondario,
    )
    Row(Modifier.fillMaxWidth().padding(bottom = 10.dp), Arrangement.spacedBy(10.dp)) {
        Pulsante("Salva in un file", azioni.salva, Modifier.weight(1f), attivo = libera)
        Pulsante("Condividi", azioni.condividi, Modifier.weight(1f), attivo = libera)
    }
    Pulsante("Importa da un file", azioni.importa, Modifier.fillMaxWidth(), attivo = libera)
    Testo(
        when (stato) {
            is StatoCopia.Detto -> stato.testo
            StatoCopia.Lavora -> "Un momento…"
            else -> "Importare aggiunge: le partite di qui restano, e di quelle in comune vale l’ultima giocata."
        },
        Stili.Corpo, Modifier.padding(top = 10.dp).semantics { liveRegion = LiveRegionMode.Polite }, Colori.Secondario,
    )
}

/** Con quelle del file le partite aperte sarebbero più di cinque: si sceglie quali tenere. In partenza, le ultime giocate. */
@Composable
fun SchermataTroppe(troppe: Importazione.Troppe, onImporta: (Set<String>) -> Unit, onAnnulla: () -> Unit) {
    val giochi = troppe.partite.groupBy { it.gioco }.toSortedMap()
    var tenute by rememberSaveable { mutableStateOf(giochi.values.flatMap { p -> p.take(ArchivioPartite.MASSIMO).map { it.id } }) }
    BackHandler(onBack = onAnnulla)
    Pagina("Quali tenere?", onAnnulla) {
        Testo(
            "Le partite aperte possono essere al massimo cinque per gioco. Quelle senza segno, se sono di questo dispositivo, " +
                "si chiudono; le altre restano solo nel file.",
            Stili.Corpo, Modifier.padding(top = 16.dp, bottom = 6.dp), Colori.Secondario,
        )
        for ((gioco, partite) in giochi) {
            Testo(gioco.nome, Stili.Titolo.copy(fontSize = 23.sp), Modifier.padding(top = 12.dp, bottom = 6.dp))
            Filetto()
            for (p in partite) {
                val dove = if (p.id in troppe.qui) "su questo dispositivo" else "dal file"
                Spunta("${descrizione(p.gioco, p.livello, p.formato, p.tema)}, ${alla(p.percentuale)}% · $dove", p.id in tenute) { si ->
                    tenute = if (si) tenute + p.id else tenute - p.id
                }
            }
            val scelte = partite.count { it.id in tenute }
            Testo("Scelte: $scelte di ${ArchivioPartite.MASSIMO}", Stili.Corpo, Modifier.padding(vertical = 6.dp), Colori.Secondario)
        }
        Pulsante(
            "Importa", { onImporta(tenute.toSet()) }, Modifier.fillMaxWidth().padding(top = 10.dp), principale = true,
            attivo = giochi.values.all { p -> p.count { it.id in tenute } <= ArchivioPartite.MASSIMO },
        )
    }
}
