package it.crucidiano.app.crucipuzzle

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import it.crucidiano.app.aspetto.Colori
import it.crucidiano.app.aspetto.Scelta
import it.crucidiano.app.aspetto.Scelte
import it.crucidiano.app.aspetto.Stili
import it.crucidiano.app.aspetto.Testo
import it.crucidiano.app.dati.ArchivioPartite
import it.crucidiano.app.impostazioni.ArchivioImpostazioni
import it.crucidiano.app.impostazioni.Pagina
import it.crucidiano.app.partita.Inizia
import it.crucidiano.app.partita.NuovaPartita
import it.crucidiano.app.partita.NuovaPartitaViewModel
import it.crucidiano.motori.Archivio
import it.crucidiano.motori.Livello
import it.crucidiano.motori.crucipuzzle.PartitaCrucipuzzle
import it.crucidiano.motori.crucipuzzle.SchemaCrucipuzzle
import it.crucidiano.motori.crucipuzzle.Tema
import it.crucidiano.motori.crucipuzzle.generaCrucipuzzle
import kotlinx.coroutines.flow.first
import kotlinx.serialization.Serializable
import kotlin.random.Random

/** Senza [tema] ne sceglie uno a caso ogni volta: è "A sorpresa". */
@Serializable
data class SceltaCrucipuzzle(val tema: Tema?, val lato: Int, val livello: Livello)

fun nuovoCrucipuzzle(
    subito: SceltaCrucipuzzle?, archivio: ArchivioPartite, impostazioni: ArchivioImpostazioni, parole: suspend () -> Archivio,
) = NuovaPartitaViewModel(
    subito, archivio,
    ultima = { impostazioni.ultimoCrucipuzzle.first() },
    genera = { scelta, interrotto ->
        val tema = scelta.tema ?: Tema.entries.minus(Tema.MISTO).random()
        generaCrucipuzzle(
            parole(), tema, scelta.lato, scelta.livello, Random.Default, impostazioni.chiaviRecenti.first(), interrotto,
        )?.let(::PartitaCrucipuzzle)
    },
    annota = { scelta, partita, durata ->
        impostazioni.crucipuzzleCreato(scelta, (partita as PartitaCrucipuzzle).schema.chiave.testo, durata)
    },
)

internal val spiegazioni = mapOf(
    Livello.FACILE to "Le parole si leggono verso destra o verso il basso.",
    Livello.MEDIO to "Anche in diagonale, sempre verso destra.",
    Livello.DIFFICILE to "In tutte le direzioni, anche al contrario.",
    Livello.ESTREMO to "Senza elenco: le parole le scopri tu, in tutte le direzioni. Più ne trovi, meglio è.",
)

@Composable
fun SchermataNuovoCrucipuzzle(
    stato: NuovaPartita<SceltaCrucipuzzle>, onScegli: (SceltaCrucipuzzle) -> Unit, onInizia: () -> Unit, onAnnulla: () -> Unit,
    onIndietro: () -> Unit,
) = Pagina("Nuovo crucipuzzle", onIndietro) {
    val scelta = stato.scelta ?: return@Pagina
    Titolo("Tema")
    BoxWithConstraints {
        val colonne = if (maxWidth / LocalDensity.current.fontScale < 300.dp) 2 else 3 // "Letteratura" ci deve stare intera
        Column(Modifier.selectableGroup(), Arrangement.spacedBy(8.dp)) {
            (listOf(Tema.MISTO, null) + (Tema.entries - Tema.MISTO)).chunked(colonne).forEach { riga ->
                Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(8.dp)) {
                    riga.forEach { tema ->
                        Scelta(tema == scelta.tema, { onScegli(scelta.copy(tema = tema)) }, Modifier.weight(1f)) {
                            Testo(tema?.nome ?: "A sorpresa", Stili.Tasto)
                        }
                    }
                    repeat(colonne - riga.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
    }
    Titolo("Misura")
    Scelte(SchemaCrucipuzzle.MISURE, scelta.lato, { onScegli(scelta.copy(lato = it)) }) { Testo("$it×$it", Stili.Tasto) }
    Titolo("Livello")
    BoxWithConstraints {
        val colonne = if (maxWidth / LocalDensity.current.fontScale < 300.dp) 2 else 4 // "Difficile" ci deve stare intera
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            for (fila in spiegazioni.keys.chunked(colonne)) {
                Scelte(fila, scelta.livello, { onScegli(scelta.copy(livello = it)) }) { Testo(it.nome, Stili.Tasto) }
            }
        }
    }
    Testo(spiegazioni.getValue(scelta.livello), Stili.Corpo, Modifier.padding(top = 8.dp), Colori.Secondario)
    Inizia(stato, onInizia, onAnnulla)
}

@Composable
private fun Titolo(testo: String) =
    Testo(testo, Stili.Titolo.copy(fontSize = 21.sp), Modifier.padding(top = 14.dp, bottom = 8.dp))
