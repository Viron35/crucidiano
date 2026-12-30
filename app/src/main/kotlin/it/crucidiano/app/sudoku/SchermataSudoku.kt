package it.crucidiano.app.sudoku

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.keepScreenOn
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import it.crucidiano.app.aspetto.Colori
import it.crucidiano.app.aspetto.Disposizione
import it.crucidiano.app.aspetto.Etichetta
import it.crucidiano.app.aspetto.Intestazione
import it.crucidiano.app.aspetto.Stili
import it.crucidiano.app.aspetto.Testo
import it.crucidiano.app.dati.Esito
import it.crucidiano.app.impostazioni.Impostazioni
import it.crucidiano.app.impostazioni.Mano
import it.crucidiano.app.impostazioni.Pagina
import it.crucidiano.app.partita.Avviso
import it.crucidiano.app.partita.Comandi
import it.crucidiano.app.partita.Comando
import it.crucidiano.app.partita.Domanda
import it.crucidiano.app.partita.FinePartita
import it.crucidiano.app.partita.Menu
import it.crucidiano.app.partita.PaginaDiGioco
import it.crucidiano.app.partita.PannelloAiuto
import it.crucidiano.app.partita.PartitaIlleggibile
import it.crucidiano.app.partita.PennaOMatita
import it.crucidiano.motori.Livello
import it.crucidiano.motori.inLettere
import it.crucidiano.motori.orologio
import it.crucidiano.motori.sudoku.Aiuto
import it.crucidiano.motori.sudoku.Gradino
import it.crucidiano.motori.sudoku.Mossa
import it.crucidiano.motori.sudoku.PartitaSudoku
import it.crucidiano.motori.sudoku.spiega
import kotlinx.coroutines.delay

/** Lega la partita al ciclo di vita: il tempo scorre e lo schermo resta acceso solo mentre si gioca. */
@Composable
fun SchermataSudoku(modello: SudokuViewModel, impostazioni: Impostazioni, onNuova: (Livello) -> Unit, onPrima: () -> Unit) {
    val stato by modello.stato.collectAsStateWithLifecycle()
    val attivo by modello.attivo.collectAsStateWithLifecycle()
    val fallito by modello.salvataggioFallito.collectAsStateWithLifecycle()
    LifecycleResumeEffect(modello) {
        modello.riprendi()
        onPauseOrDispose { modello.ferma() }
    }
    val vibra by rememberUpdatedState(impostazioni.vibrazione)
    val dito = LocalHapticFeedback.current
    LaunchedEffect(modello) {
        for (v in modello.vibrazioni) if (vibra) {
            dito.performHapticFeedback(if (v == Vibrazione.FINE) HapticFeedbackType.Confirm else HapticFeedbackType.Reject)
        }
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
                s, impostazioni, modello::gioca, modello::mostraSoluzione, { onNuova(s.partita.schema.livello) }, onPrima,
                tempo = modello::tempo, salvataggioFallito = fallito,
            )
        }
    }
}

private enum class Foglio { MENU, SOLUZIONE }

@Composable
fun SudokuAperto(
    stato: StatoSudoku.Aperta,
    impostazioni: Impostazioni,
    onMossa: (Mossa) -> Unit,
    onSoluzione: () -> Unit,
    onNuova: () -> Unit,
    onPrima: () -> Unit,
    tempo: () -> Long,
    salvataggioFallito: Boolean = false,
) {
    val (partita, fine) = stato
    val mano = impostazioni.mano
    val aiuto = partita.stato.aiuto?.takeIf { it.aperto && fine == null }
    var foglio by rememberSaveable { mutableStateOf<Foglio?>(null) }
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val disposizione = Disposizione.per(maxWidth, maxHeight)
        val affiancato = disposizione == Disposizione.TABLET_ORIZZONTALE
        // Affiancato, l'aiuto ha un posto suo; altrimenti prende quello dei comandi e si toglie toccando la griglia.
        val copre = aiuto != null && !affiancato
        val telefono = disposizione == Disposizione.TELEFONO
        val altezza = if (disposizione == Disposizione.TABLET_VERTICALE) 66.dp else 54.dp
        val corpo = if (telefono) 16.sp else 17.sp
        val margine = if (telefono) 8.dp else 20.dp
        BackHandler(copre) { onMossa(Mossa.ChiudiAiuto) }
        val avviso = @Composable { Avviso(avviso(partita, salvataggioFallito), Modifier.padding(vertical = 4.dp)) }

        PaginaDiGioco(
            disposizione, mano,
            Modifier.align(Alignment.TopCenter).safeDrawingPadding().widthIn(max = if (affiancato) 1200.dp else 660.dp)
                .padding(start = margine, end = margine, bottom = margine.coerceAtMost(14.dp)),
            intestazione = {
                Column {
                    Intestazione("Sudoku", onPrima) {
                        Etichetta(partita.schema.livello.nome, Modifier.offset(x = (-12).dp, y = 3.dp))
                        Spacer(Modifier.weight(1f))
                        if (impostazioni.cronometro && fine == null) Cronometro(tempo)
                        if (fine == null) TrePunti { foglio = Foglio.MENU }
                    }
                }
            },
            griglia = {
                // Mentre si legge un aiuto la casella scelta prima distrae, a meno che l'aiuto non l'abbia appena scritta.
                val passo = aiuto?.passo?.takeIf { copre }
                val estranea = passo != null && (aiuto.gradino != Gradino.MOSSA || passo.scrivi == null)
                GrigliaSudoku(partita, impostazioni, soluzione = fine?.esito == Esito.CHIUSA, selezione = !estranea) {
                    if (copre) onMossa(Mossa.ChiudiAiuto)
                    onMossa(Mossa.Seleziona(it))
                }
            },
            comandi = {
                if (fine != null) FinePartita(fine, onNuova, onPrima) else Column {
                    // Tra una parte e l'altra il vuoto si divide in parti uguali.
                    if (affiancato) {
                        Box(Modifier.weight(1f), contentAlignment = Alignment.BottomCenter) {
                            if (aiuto == null) avviso() else AiutoSudoku(partita, aiuto, mano, corpo, onMossa)
                        }
                        Spacer(Modifier.padding(top = 14.dp))
                    } else {
                        Spacer(Modifier.weight(1f))
                        avviso()
                        Spacer(Modifier.weight(1f))
                    }
                    Comandi(
                        listOf(
                            Comando("Annulla", partita.stato.annulla.isNotEmpty()) { onMossa(Mossa.Annulla) },
                            Comando("Ripeti", partita.stato.ripeti.isNotEmpty()) { onMossa(Mossa.Ripeti) },
                            Comando("Verifica", true) { onMossa(Mossa.Verifica) },
                            Comando("Aiuto", true) { onMossa(Mossa.ChiediAiuto) },
                        ),
                        mano,
                    )
                    if (!affiancato) Spacer(Modifier.weight(1f))
                    Column(Modifier.padding(top = if (affiancato) 14.dp else 8.dp), Arrangement.spacedBy(8.dp)) {
                        PennaOMatita(partita.stato.matita, mano) { onMossa(Mossa.CambiaMatita) }
                        Tastierino(partita, mano, quadrato = affiancato, altezza, impostazioni.vibrazione, onMossa)
                    }
                }
            },
            davanti = if (aiuto != null && copre) {
                { AiutoSudoku(partita, aiuto, mano, corpo, onMossa, Modifier.padding(top = 12.dp)) }
            } else {
                null
            },
        )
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

private fun avviso(partita: PartitaSudoku, salvataggioFallito: Boolean): String? {
    val s = partita.stato
    val sbagliate = s.sbagliate?.size
    return when {
        salvataggioFallito -> "Mossa non salvata: memoria piena?"
        sbagliate == 0 -> "Nessun errore"
        sbagliate == 1 -> "Una casella sbagliata"
        sbagliate != null -> "${inLettere(sbagliate).replaceFirstChar(Char::uppercaseChar)} caselle sbagliate"
        partita.vuote == 0 -> "Griglia piena, ma c’è almeno un errore"
        s.attiva != null -> "Tocca le caselle in cui va ${if (s.attiva == 1 || s.attiva == 8) "l’" else "il "}${s.attiva}"
        s.selezione == null -> "Tieni premuta una cifra per scriverla più volte"
        else -> null
    }
}

@Composable
private fun AiutoSudoku(
    partita: PartitaSudoku, aiuto: Aiuto, mano: Mano, corpo: TextUnit, onMossa: (Mossa) -> Unit,
    modifier: Modifier = Modifier,
) {
    val spiegazione = partita.spiega(aiuto)
    val errore = aiuto.passo == null
    PannelloAiuto(
        occhiello = if (errore) "Aiuto" else "Aiuto, ${aiuto.gradino.ordinal + 1} di ${Gradino.entries.size}",
        spiegazione.titolo, spiegazione.testo,
        avanti = when {
            errore -> "Verifica"
            aiuto.gradino == Gradino.DOVE -> "Perché?"
            aiuto.gradino == Gradino.PERCHE -> "Fai la mossa"
            else -> "Un altro aiuto"
        },
        mano,
        onAvanti = {
            onMossa(
                when {
                    errore -> Mossa.Verifica
                    aiuto.gradino == Gradino.MOSSA -> Mossa.ChiediAiuto
                    else -> Mossa.AvanzaAiuto
                },
            )
        },
        onChiudi = { onMossa(Mossa.ChiudiAiuto) }, modifier, corpo,
    )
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
