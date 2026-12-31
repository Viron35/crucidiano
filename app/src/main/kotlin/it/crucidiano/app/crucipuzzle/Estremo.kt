package it.crucidiano.app.crucipuzzle

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import it.crucidiano.app.aspetto.AMano
import it.crucidiano.app.aspetto.Colori
import it.crucidiano.app.aspetto.Etichetta
import it.crucidiano.app.aspetto.Filetto
import it.crucidiano.app.aspetto.LocalPenna
import it.crucidiano.app.aspetto.Stili
import it.crucidiano.app.aspetto.Testo
import it.crucidiano.app.impostazioni.Mano
import it.crucidiano.app.partita.Comandi
import it.crucidiano.app.partita.Comando
import it.crucidiano.app.partita.Riserva
import it.crucidiano.motori.crucipuzzle.PartitaCrucipuzzle

/** Al posto dell'elenco e della chiave, al livello Estremo: le parole trovate fin qui, e i due comandi. */
@Composable
internal fun ComandiEstremo(partita: PartitaCrucipuzzle, corpo: TextUnit, mano: Mano, onAiuto: () -> Unit, onConsegna: () -> Unit) = Column {
    Row(Modifier.padding(vertical = 8.dp), Arrangement.spacedBy(10.dp)) {
        Etichetta("La chiave", Modifier.alignByBaseline())
        Testo("Si svela solo se le trovi tutte", Stili.Corsivo.copy(fontSize = corpo * 1.05f), Modifier.alignByBaseline().weight(1f), Colori.Secondario)
    }
    Filetto()
    Column(Modifier.weight(1f).then(Riserva(120.dp)).verticalScroll(rememberScrollState()).padding(vertical = 6.dp)) {
        if (partita.stato.trovate.isEmpty()) {
            Testo("Le parole che trovi si scrivono qui.", Stili.Corsivo.copy(fontSize = corpo * 1.05f), colore = Colori.Secondario)
        }
        ParoleTrovate(partita, corpo)
        Etichetta(partita.schema.tema.nome, Modifier.padding(top = 8.dp))
    }
    Comandi(
        listOf(
            Comando("Aiuto", partita.suggeribili.isNotEmpty(), onClick = onAiuto),
            Comando("Consegna", partita.stato.trovate.isNotEmpty(), onClick = onConsegna),
        ),
        mano,
    )
}

/** Scritte a penna, nell'ordine in cui sono state trovate; in verde quelle in più. */
@Composable
internal fun ParoleTrovate(partita: PartitaCrucipuzzle, corpo: TextUnit) {
    val aMano = Stili.Corpo.copy(fontFamily = AMano, fontSize = corpo * 1.12f, lineHeight = 1.25.em)
    val penna = LocalPenna.current.colore
    if (partita.stato.trovate.isNotEmpty()) {
        Layout({ partita.stato.trovate.forEach { Testo(partita.schema.parole[it].testo, aMano, colore = penna) } }, Modifier, Colonne)
    }
    if (partita.stato.fuori.isNotEmpty()) Row(Modifier.padding(top = 8.dp), Arrangement.spacedBy(10.dp)) {
        Etichetta("In più", Modifier.alignByBaseline())
        Testo(partita.fuori.joinToString("   "), aMano, Modifier.alignByBaseline().weight(1f), Colori.Verde)
    }
}

/** "Mancavano ACINO, BOTTE e SPATOLA." Vuoto se non mancava niente. */
internal fun PartitaCrucipuzzle.mancavano(): String {
    val parole = mancanti.map { schema.parole[it].testo }
    return when (parole.size) {
        0 -> ""
        1 -> "Mancava ${parole.single()}."
        else -> "Mancavano ${parole.dropLast(1).joinToString(", ")} e ${parole.last()}."
    }
}
