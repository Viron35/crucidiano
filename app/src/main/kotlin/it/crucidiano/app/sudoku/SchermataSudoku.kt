package it.crucidiano.app.sudoku

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import it.crucidiano.app.aspetto.Disposizione
import it.crucidiano.app.dati.Esito
import it.crucidiano.app.impostazioni.Impostazioni
import it.crucidiano.app.impostazioni.Mano
import it.crucidiano.app.partita.Avviso
import it.crucidiano.app.partita.Comandi
import it.crucidiano.app.partita.Comando
import it.crucidiano.app.partita.Domanda
import it.crucidiano.app.partita.FinePartita
import it.crucidiano.app.partita.Guida
import it.crucidiano.app.partita.IntestazionePartita
import it.crucidiano.app.partita.Menu
import it.crucidiano.app.partita.PaginaDiGioco
import it.crucidiano.app.partita.PannelloAiuto
import it.crucidiano.app.partita.PennaOMatita
import it.crucidiano.app.partita.SchermataPartita
import it.crucidiano.app.partita.StatoPartita
import it.crucidiano.motori.Gioco
import it.crucidiano.motori.Livello
import it.crucidiano.motori.inLettere
import it.crucidiano.motori.sudoku.Aiuto
import it.crucidiano.motori.sudoku.Gradino
import it.crucidiano.motori.sudoku.Mossa
import it.crucidiano.motori.sudoku.PartitaSudoku
import it.crucidiano.motori.sudoku.spiega

@Composable
fun SchermataSudoku(modello: SudokuViewModel, impostazioni: Impostazioni, onNuova: (Livello) -> Unit, onPrima: () -> Unit) =
    SchermataPartita(modello, "Sudoku", impostazioni, onPrima) { stato, fallito ->
        SudokuAperto(
            stato, impostazioni, modello::gioca, modello::mostraSoluzione, { onNuova(stato.partita.livello) }, onPrima,
            tempo = modello::tempo, salvataggioFallito = fallito, onGuida = modello::leggeGuida,
        )
    }

private enum class Foglio { MENU, SOLUZIONE, GUIDA }

@Composable
fun SudokuAperto(
    stato: StatoPartita.Aperta<PartitaSudoku>,
    impostazioni: Impostazioni,
    onMossa: (Mossa) -> Unit,
    onSoluzione: () -> Unit,
    onNuova: () -> Unit,
    onPrima: () -> Unit,
    tempo: () -> Long,
    salvataggioFallito: Boolean = false,
    onGuida: (Boolean) -> Unit = {},
) {
    val (partita, fine) = stato
    val mano = impostazioni.mano
    val aiuto = partita.stato.aiuto?.takeIf { it.aperto && fine == null }
    var foglio by rememberSaveable { mutableStateOf<Foglio?>(null) }
    LaunchedEffect(foglio == Foglio.GUIDA) { onGuida(foglio == Foglio.GUIDA) }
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
                IntestazionePartita(
                    "Sudoku", partita, inCorso = fine == null, tempo.takeIf { impostazioni.cronometro }, onPrima,
                    { foglio = Foglio.GUIDA },
                ) { foglio = Foglio.MENU }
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
            Foglio.GUIDA -> Guida(Gioco.SUDOKU, partita.livello, telefono) { foglio = null }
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
