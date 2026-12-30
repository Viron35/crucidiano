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
import it.crucidiano.app.aspetto.AMano
import it.crucidiano.app.aspetto.Colori
import it.crucidiano.app.aspetto.Filetto
import it.crucidiano.app.aspetto.Intestazione
import it.crucidiano.app.aspetto.Miniatura
import it.crucidiano.app.aspetto.Penna
import it.crucidiano.app.aspetto.Scelte
import it.crucidiano.app.aspetto.Stili
import it.crucidiano.app.aspetto.Testo
import it.crucidiano.app.aspetto.Voce

@Composable
fun SchermataImpostazioni(
    stato: Impostazioni,
    onPenna: (Penna) -> Unit,
    onMano: (Mano) -> Unit,
    onCronometro: (Boolean) -> Unit,
    onInformazioni: () -> Unit,
    onIndietro: () -> Unit,
) = Pagina("Impostazioni", onIndietro) {
    Sezione("Penna")
    Scelte(Penna.entries, stato.penna, onPenna) { penna ->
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
    Scelte(Mano.entries, stato.mano, onMano) { Testo(it.nome, Stili.Tasto) }
    Testo(
        "Tastiera e comandi si spostano dal lato che usi. Lo vedrai dalla prossima versione.",
        Stili.Corpo, Modifier.padding(top = 10.dp), Colori.Secondario,
    )
    Spacer(Modifier.height(20.dp))
    Filetto()

    Sezione("Cronometro")
    Scelte(listOf(false, true), stato.cronometro, onCronometro) {
        Testo(if (it) "Visibile" else "Nascosto", Stili.Tasto)
    }
    Testo(
        "Il tempo si registra comunque e si legge a fine partita.",
        Stili.Corpo, Modifier.padding(top = 10.dp), Colori.Secondario,
    )
    Spacer(Modifier.height(20.dp))
    Filetto()
    Voce("Informazioni e licenze", onInformazioni, Modifier.fillMaxWidth())
    Filetto()
}

/** Colonna leggibile: a tutta larghezza sul telefono, giustezza da libro sul tablet. */
@Composable
fun Pagina(titolo: String, onIndietro: () -> Unit, contenuto: @Composable ColumnScope.() -> Unit) {
    Box(Modifier.fillMaxSize().safeDrawingPadding(), contentAlignment = Alignment.TopCenter) {
        Column(Modifier.widthIn(max = 620.dp).fillMaxWidth().padding(horizontal = 16.dp)) {
            Intestazione(titolo, onIndietro)
            Column(Modifier.verticalScroll(rememberScrollState()).padding(bottom = 24.dp), content = contenuto)
        }
    }
}

@Composable
private fun Sezione(titolo: String) {
    Testo(titolo, Stili.Titolo.copy(fontSize = 23.sp), Modifier.padding(top = 18.dp, bottom = 10.dp))
}
