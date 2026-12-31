package it.crucidiano.app.crociate

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import it.crucidiano.app.aspetto.Colori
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
import it.crucidiano.motori.crociate.PartitaCrociate
import it.crucidiano.motori.crociate.SchemaCrociate
import it.crucidiano.motori.crociate.generaCrociate
import kotlinx.coroutines.flow.first
import kotlinx.serialization.Serializable
import kotlin.random.Random

@Serializable
data class SceltaCrociate(val lato: Int, val livello: Livello)

fun nuoveCrociate(
    subito: SceltaCrociate?, archivio: ArchivioPartite, impostazioni: ArchivioImpostazioni, parole: suspend () -> Archivio,
) = NuovaPartitaViewModel(
    subito, archivio,
    ultima = { impostazioni.ultimeCrociate.first() },
    genera = { scelta, interrotto ->
        generaCrociate(
            parole().voci, scelta.lato, scelta.livello, Random.Default,
            archivio.definizioniRecenti(), archivio.definizioniSegnalate(), interrotto,
        )?.let(::PartitaCrociate)
    },
    annota = { scelta, _, durata -> impostazioni.crociateCreate(scelta, durata) },
)

private val formati = mapOf(9 to "Una partita breve.", 11 to "Una partita media.", 13 to "Una partita lunga. Sul telefono la griglia si può ingrandire.")
internal val livelli = mapOf(
    Livello.FACILE to "Parole conosciute e definizioni dirette.",
    Livello.MEDIO to "Qualche parola rara e definizioni meno scontate.",
    Livello.DIFFICILE to "Anche parole rare, con le definizioni più astute.",
)

@Composable
fun SchermataNuoveCrociate(
    stato: NuovaPartita<SceltaCrociate>, onScegli: (SceltaCrociate) -> Unit, onInizia: () -> Unit, onAnnulla: () -> Unit,
    onIndietro: () -> Unit,
) = Pagina("Nuove parole crociate", onIndietro) {
    val scelta = stato.scelta ?: return@Pagina
    Titolo("Formato")
    Scelte(SchemaCrociate.MISURE, scelta.lato, { onScegli(scelta.copy(lato = it)) }) { Testo("$it×$it", Stili.Tasto) }
    Spiegazione(formati.getValue(scelta.lato))
    Titolo("Livello")
    Scelte(livelli.keys.toList(), scelta.livello, { onScegli(scelta.copy(livello = it)) }) { Testo(it.nome, Stili.Tasto) }
    Spiegazione(livelli.getValue(scelta.livello))
    Inizia(stato, onInizia, onAnnulla)
}

@Composable
private fun Titolo(testo: String) = Testo(testo, Stili.Titolo.copy(fontSize = 21.sp), Modifier.padding(top = 18.dp, bottom = 8.dp))

@Composable
private fun Spiegazione(testo: String) = Testo(testo, Stili.Corpo, Modifier.padding(top = 8.dp), Colori.Secondario)
