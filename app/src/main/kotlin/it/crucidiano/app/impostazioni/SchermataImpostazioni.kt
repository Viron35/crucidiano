package it.crucidiano.app.impostazioni

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import it.crucidiano.app.aggiornamento.Aggiornamento
import it.crucidiano.app.aggiornamento.SezioneAggiornamenti
import it.crucidiano.app.aspetto.AMano
import it.crucidiano.app.aspetto.Colori
import it.crucidiano.app.aspetto.Filetto
import it.crucidiano.app.aspetto.Intestazione
import it.crucidiano.app.aspetto.Miniatura
import it.crucidiano.app.aspetto.Penna
import it.crucidiano.app.aspetto.Scelte
import it.crucidiano.app.aspetto.Spunta
import it.crucidiano.app.aspetto.Stili
import it.crucidiano.app.aspetto.Testo
import it.crucidiano.app.aspetto.Voce
import it.crucidiano.app.copia.AzioniCopia
import it.crucidiano.app.copia.SezioneCopia
import it.crucidiano.app.copia.StatoCopia

@Composable
fun SchermataImpostazioni(
    stato: Impostazioni,
    aggiornamento: Aggiornamento,
    onCambia: ((Impostazioni) -> Impostazioni) -> Unit,
    onAggiorna: () -> Unit,
    copia: StatoCopia,
    azioniCopia: AzioniCopia,
    ultimaCopia: Long?,
    segnalate: Int,
    onSegnalate: () -> Unit,
    onInformazioni: () -> Unit,
    onIndietro: () -> Unit,
) = Pagina("Impostazioni", onIndietro) {
    Sezione("Penna")
    Scelte(Penna.entries, stato.penna, { scelta -> onCambia { it.copy(penna = scelta) } }) { penna ->
        Testo("Aa", Stili.Titolo.copy(fontFamily = AMano, fontSize = 28.sp), colore = penna.colore)
        Testo(penna.nome, Stili.Tasto)
    }
    Spacer(Modifier.height(14.dp))
    Miniatura(listOf("PEN!MA"), 40.dp)
    Testo(
        "Vale anche per le partite già iniziate. Il tratto diagonale segna un errore e ha sempre un colore diverso dalla penna.",
        Stili.Corpo, Modifier.padding(top = 10.dp), Colori.Secondario,
    )
    Spacer(Modifier.height(20.dp))
    Filetto()

    Sezione("Mano")
    Scelte(Mano.entries, stato.mano, { scelta -> onCambia { it.copy(mano = scelta) } }) { Testo(it.nome, Stili.Tasto) }
    Testo(
        "Sul tablet in orizzontale i comandi stanno dal lato che scegli. Altrove si specchia il loro ordine.",
        Stili.Corpo, Modifier.padding(top = 10.dp), Colori.Secondario,
    )
    Spacer(Modifier.height(20.dp))
    Filetto()

    Sezione("Partita")
    Spunta("Cronometro visibile", stato.cronometro) { si -> onCambia { it.copy(cronometro = si) } }
    Testo(
        "Il tempo si registra comunque e si legge a fine partita.", Stili.Corpo, Modifier.padding(start = 40.dp), Colori.Secondario,
    )
    Spunta("Vibrazione", stato.vibrazione) { si -> onCambia { it.copy(vibrazione = si) } }
    Spunta("Animazioni", stato.animazioni) { si -> onCambia { it.copy(animazioni = si) } }
    Testo(
        "La penna che scrive, gli ovali, il timbro, il passaggio tra le pagine. Se sono spente in Android, qui non si accendono.",
        Stili.Corpo, Modifier.padding(start = 40.dp), Colori.Secondario,
    )
    Spunta("Errori segnati subito", stato.erroriSubito) { si -> onCambia { it.copy(erroriSubito = si) } }
    Testo(
        "Altrimenti li segna solo il comando Verifica.", Stili.Corpo, Modifier.padding(start = 40.dp), Colori.Secondario,
    )
    Spacer(Modifier.height(20.dp))
    Filetto()

    Sezione("Sudoku")
    Spunta("Evidenzia riga, colonna e riquadro", stato.zona) { si -> onCambia { it.copy(zona = si) } }
    Spunta("Evidenzia le cifre uguali", stato.cifreUguali) { si -> onCambia { it.copy(cifreUguali = si) } }
    Spacer(Modifier.height(20.dp))
    Filetto()

    Sezione("Copia delle partite")
    SezioneCopia(copia, azioniCopia, ultimaCopia)
    Spacer(Modifier.height(20.dp))
    Filetto()

    Sezione("Aggiornamenti")
    SezioneAggiornamenti(aggiornamento, onAggiorna)
    Spacer(Modifier.height(20.dp))
    Filetto()
    Voce(if (segnalate == 0) "Definizioni segnalate" else "Definizioni segnalate: $segnalate", onSegnalate, Modifier.fillMaxWidth())
    Filetto()
    Voce("Informazioni e licenze", onInformazioni, Modifier.fillMaxWidth())
    Filetto()
}

/** Colonna leggibile: a tutta larghezza sul telefono, giustezza da libro sul tablet. */
@Composable
fun Pagina(titolo: String, onIndietro: () -> Unit, contenuto: @Composable ColumnScope.() -> Unit) = PaginaFissa(titolo, onIndietro) {
    Column(Modifier.verticalScroll(rememberScrollState()).padding(bottom = 24.dp), content = contenuto)
}

/** La stessa pagina, per un contenuto che scorre da solo. */
@Composable
fun PaginaFissa(titolo: String, onIndietro: () -> Unit, contenuto: @Composable ColumnScope.() -> Unit) {
    Box(Modifier.fillMaxSize().safeDrawingPadding(), contentAlignment = Alignment.TopCenter) {
        Column(Modifier.widthIn(max = 620.dp).fillMaxWidth().padding(horizontal = 16.dp)) {
            Intestazione(titolo, onIndietro)
            contenuto()
        }
    }
}

@Composable
private fun Sezione(titolo: String) {
    Testo(titolo, Stili.Titolo.copy(fontSize = 23.sp), Modifier.padding(top = 18.dp, bottom = 10.dp))
}
