package it.crucidiano.app.informazioni

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import it.crucidiano.app.BuildConfig
import it.crucidiano.app.R
import it.crucidiano.app.aspetto.Colori
import it.crucidiano.app.aspetto.Filetto
import it.crucidiano.app.aspetto.Stili
import it.crucidiano.app.aspetto.Testo
import it.crucidiano.app.aspetto.Voce
import it.crucidiano.app.impostazioni.Pagina
import it.crucidiano.app.impostazioni.TempoCreazione
import java.util.Locale

private val licenze = listOf(
    "Old Standard TT" to R.raw.licenza_oldstandard,
    "Source Serif 4" to R.raw.licenza_sourceserif,
    "Kalam" to R.raw.licenza_kalam,
)

private fun secondi(millisecondi: Long) = String.format(Locale.ITALIAN, "%.2f secondi", millisecondi / 1000.0)

@Composable
fun SchermataInformazioni(
    crociate: List<TempoCreazione>, crucipuzzle: List<TempoCreazione>, sudoku: List<TempoCreazione>, onIndietro: () -> Unit,
) = Pagina("Informazioni", onIndietro) {
    Spacer(Modifier.height(16.dp))
    Testo("Crucidiano, versione ${BuildConfig.VERSION_NAME}", Stili.Tasto)
    Testo(
        "Partite e impostazioni restano su questo dispositivo. L’app si collega a internet solo quando tocchi “Cerca " +
            "aggiornamenti”, e solo per leggere da GitHub.",
        Stili.Corpo, Modifier.padding(top = 6.dp),
    )
    if ((crociate + crucipuzzle + sudoku).isNotEmpty()) {
        Testo("Tempi di creazione", Stili.Titolo.copy(fontSize = 23.sp), Modifier.padding(top = 24.dp))
        Testo(
            "Quanto ci ha messo questo dispositivo a comporre gli ultimi schemi.",
            Stili.Corpo, Modifier.padding(vertical = 6.dp), Colori.Secondario,
        )
        crociate.forEach { Testo("Parole crociate ${it.lato}×${it.lato}, ${it.livello.nome.lowercase()}: ${secondi(it.durata)}", Stili.Corpo) }
        crucipuzzle.forEach { Testo("Crucipuzzle ${it.lato}×${it.lato}, ${it.livello.nome.lowercase()}: ${secondi(it.durata)}", Stili.Corpo) }
        sudoku.forEach { Testo("Sudoku, ${it.livello.nome.lowercase()}: ${secondi(it.durata)}", Stili.Corpo) }
    }
    Testo("Caratteri", Stili.Titolo.copy(fontSize = 23.sp), Modifier.padding(top = 24.dp))
    Testo(
        "Tutti e tre sono liberi, con licenza SIL Open Font License 1.1. Tocca un nome per leggerla.",
        Stili.Corpo, Modifier.padding(top = 6.dp, bottom = 10.dp), Colori.Secondario,
    )
    var aperta by rememberSaveable { mutableStateOf<String?>(null) }
    val risorse = LocalResources.current
    licenze.forEach { (nome, file) ->
        Filetto()
        Voce(nome, { aperta = nome.takeIf { it != aperta } }, Modifier.fillMaxWidth())
        if (aperta == nome) {
            val testo = remember(file) { risorse.openRawResource(file).bufferedReader().use { it.readText() } }
            Testo(testo, Stili.Corpo.copy(fontSize = 13.sp), Modifier.padding(bottom = 14.dp), Colori.Secondario)
        }
    }
    Filetto()
}
