package it.crucidiano.app.sudoku

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.keepScreenOn
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import it.crucidiano.app.aspetto.Colori
import it.crucidiano.app.aspetto.Etichetta
import it.crucidiano.app.aspetto.Intestazione
import it.crucidiano.app.aspetto.Stili
import it.crucidiano.app.aspetto.Testo
import it.crucidiano.app.dati.Esito
import it.crucidiano.app.impostazioni.Pagina
import it.crucidiano.app.partita.Avviso
import it.crucidiano.app.partita.Comandi
import it.crucidiano.app.partita.Comando
import it.crucidiano.app.partita.Domanda
import it.crucidiano.app.partita.FinePartita
import it.crucidiano.app.partita.Menu
import it.crucidiano.app.partita.PaginaDiGioco
import it.crucidiano.app.partita.PartitaIlleggibile
import it.crucidiano.app.partita.PennaOMatita
import it.crucidiano.motori.Livello
import it.crucidiano.motori.orologio
import it.crucidiano.motori.sudoku.Mossa
import kotlinx.coroutines.delay

/** Lega la partita al ciclo di vita: il tempo scorre e lo schermo resta acceso solo mentre si gioca. */
@Composable
fun SchermataSudoku(modello: SudokuViewModel, cronometro: Boolean, onNuova: (Livello) -> Unit, onPrima: () -> Unit) {
    val stato by modello.stato.collectAsStateWithLifecycle()
    val attivo by modello.attivo.collectAsStateWithLifecycle()
    val fallito by modello.salvataggioFallito.collectAsStateWithLifecycle()
    LifecycleResumeEffect(modello) {
        modello.riprendi()
        onPauseOrDispose { modello.ferma() }
    }
    when (val s = stato) {
        StatoSudoku.Lettura -> Unit
        StatoSudoku.Assente -> LaunchedEffect(Unit) { onPrima() }
        StatoSudoku.Illeggibile -> Pagina("Sudoku", onPrima) { PartitaIlleggibile(Modifier.padding(top = 20.dp)) }
        is StatoSudoku.Aperta -> Box(
            Modifier
                .fillMaxSize()
                .then(if (attivo && s.fine == null) Modifier.keepScreenOn() else Modifier)
                .pointerInput(Unit) {
                    awaitEachGesture {
                        awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                        modello.tocco()
                    }
                },
        ) {
            SudokuAperto(
                s, modello::gioca, modello::mostraSoluzione, { onNuova(s.partita.schema.livello) }, onPrima,
                tempo = if (cronometro) modello::tempo else null, salvataggioFallito = fallito,
            )
        }
    }
}

private enum class Foglio { MENU, SOLUZIONE }

@Composable
fun SudokuAperto(
    stato: StatoSudoku.Aperta,
    onMossa: (Mossa) -> Unit,
    onSoluzione: () -> Unit,
    onNuova: () -> Unit,
    onPrima: () -> Unit,
    tempo: (() -> Long)? = null,
    salvataggioFallito: Boolean = false,
) {
    val (partita, fine) = stato
    var foglio by rememberSaveable { mutableStateOf<Foglio?>(null) }
    Box(Modifier.fillMaxSize()) {
        Column(
            Modifier.align(Alignment.TopCenter).safeDrawingPadding().widthIn(max = 560.dp).fillMaxHeight()
                .padding(start = 8.dp, end = 8.dp, bottom = 8.dp),
            verticalArrangement = PaginaDiGioco,
        ) {
            Column {
                Intestazione("Sudoku", onPrima) {
                    Etichetta(partita.schema.livello.nome, Modifier.offset(x = (-12).dp, y = 3.dp))
                    Spacer(Modifier.weight(1f))
                    if (tempo != null && fine == null) Cronometro(tempo)
                    if (fine == null) TrePunti { foglio = Foglio.MENU }
                }
            }
            // Se lo spazio non basta si riduce prima il vuoto tra le parti, poi la griglia.
            GrigliaSudoku(
                partita, Modifier.weight(1f, fill = false).align(Alignment.CenterHorizontally).padding(top = 8.dp),
                soluzione = fine?.esito == Esito.CHIUSA,
            ) { onMossa(Mossa.Seleziona(it)) }
            if (fine != null) {
                FinePartita(fine, onNuova, onPrima)
            } else {
                Avviso(
                    when {
                        salvataggioFallito -> "Mossa non salvata: memoria piena?"
                        partita.vuote == 0 -> "Griglia piena, ma c’è almeno un errore"
                        else -> null
                    },
                    Modifier.padding(vertical = 4.dp),
                )
                Comandi(
                    listOf(
                        Comando("Annulla", partita.stato.annulla.isNotEmpty()) { onMossa(Mossa.Annulla) },
                        Comando("Ripeti", partita.stato.ripeti.isNotEmpty()) { onMossa(Mossa.Ripeti) },
                    ),
                )
                Column(Modifier.padding(top = 8.dp), Arrangement.spacedBy(8.dp)) {
                    PennaOMatita(partita.stato.matita) { onMossa(Mossa.CambiaMatita) }
                    Tastierino(partita, { onMossa(Mossa.Cifra(it)) }, { onMossa(Mossa.Cancella) })
                }
            }
        }
        when (foglio) {
            Foglio.MENU -> Menu(
                listOf(
                    "Riempi le note" to { onMossa(Mossa.RiempiNote) },
                    "Mostra soluzione" to { foglio = Foglio.SOLUZIONE },
                ),
                onChiudi = { foglio = null },
            )
            Foglio.SOLUZIONE -> Domanda(
                "Mostrare la soluzione?", "La partita si chiude e non entra nelle statistiche.",
                "Mostra soluzione", onSoluzione, onChiudi = { foglio = null },
            )
            null -> Unit
        }
    }
}

@Composable
private fun Cronometro(tempo: () -> Long) {
    var ora by remember { mutableLongStateOf(tempo()) }
    LaunchedEffect(tempo) {
        while (true) {
            ora = tempo()
            delay((1000 - ora % 1000).coerceAtLeast(100)) // da fermo non deve girare a vuoto
        }
    }
    Testo(orologio(ora), Stili.Tasto.copy(fontFeatureSettings = "tnum"), colore = Colori.Secondario)
}

@Composable
private fun TrePunti(onClick: () -> Unit) {
    val tocco = remember { MutableInteractionSource() }
    val premuto by tocco.collectIsPressedAsState()
    Box(
        Modifier
            .size(48.dp)
            .background(if (premuto) Colori.Selezione else Color.Transparent)
            .clickable(tocco, indication = null, role = Role.Button, onClick = onClick)
            .semantics { contentDescription = "Menu" },
        contentAlignment = Alignment.Center,
    ) { Testo("•••", Stili.Tasto) }
}
