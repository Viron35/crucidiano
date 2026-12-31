package it.crucidiano.app.crucipuzzle

import android.view.WindowInsetsController
import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.systemGestures
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import it.crucidiano.app.aspetto.Colori
import it.crucidiano.app.aspetto.Disposizione
import it.crucidiano.app.aspetto.Etichetta
import it.crucidiano.app.aspetto.Filetto
import it.crucidiano.app.aspetto.Stili
import it.crucidiano.app.aspetto.Testo
import it.crucidiano.app.impostazioni.Impostazioni
import it.crucidiano.app.impostazioni.Mano
import it.crucidiano.app.partita.Avviso
import it.crucidiano.app.partita.Consegna
import it.crucidiano.app.partita.Domanda
import it.crucidiano.app.partita.FinePartita
import it.crucidiano.app.partita.Guida
import it.crucidiano.app.partita.IntestazionePartita
import it.crucidiano.app.partita.Menu
import it.crucidiano.app.partita.PaginaDiGioco
import it.crucidiano.app.partita.PannelloAiuto
import it.crucidiano.app.partita.Riserva
import it.crucidiano.app.partita.SchermataPartita
import it.crucidiano.app.partita.StatoPartita
import it.crucidiano.app.partita.Tastiera
import it.crucidiano.motori.Gioco
import it.crucidiano.motori.crucipuzzle.Chiave
import it.crucidiano.motori.crucipuzzle.Mossa
import it.crucidiano.motori.crucipuzzle.PartitaCrucipuzzle
import it.crucidiano.motori.inLettere
import it.crucidiano.motori.lettere

@Composable
fun SchermataCrucipuzzle(
    modello: CrucipuzzleViewModel, impostazioni: Impostazioni, onNuova: (SceltaCrucipuzzle) -> Unit, onPrima: () -> Unit,
) = SchermataPartita(modello, "Crucipuzzle", impostazioni, onPrima) { stato, fallito ->
    if (stato.fine == null) BordiLiberi()
    CrucipuzzleAperto(
        stato, impostazioni, modello::gioca, modello::mostraSoluzione,
        { with(stato.partita.schema) { onNuova(SceltaCrucipuzzle(tema, lato, livello)) } }, onPrima, modello::tempo, fallito, modello::leggeGuida,
        modello::suggerisci, modello::consegna,
    )
}

/**
 * Con i gesti di Android, trascinare dal bordo vuol dire Indietro. Le app possono escludere solo 200 dp di altezza, meno
 * della griglia, a meno di nascondere la barra di navigazione: qui si nasconde finché si gioca. Con i tre pulsanti il
 * problema non esiste e la barra resta.
 */
@Composable
private fun BordiLiberi() {
    val finestra = LocalActivity.current?.window ?: return
    val bordo = WindowInsets.systemGestures.getLeft(LocalDensity.current, LayoutDirection.Ltr)
    val gesti = remember { bordo > 0 } // dopo aver nascosto la barra la misura cambia
    DisposableEffect(finestra, gesti) {
        val barre = finestra.insetsController
        if (gesti) {
            barre?.systemBarsBehavior = WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            barre?.hide(android.view.WindowInsets.Type.navigationBars())
        }
        onDispose { if (gesti) barre?.show(android.view.WindowInsets.Type.navigationBars()) }
    }
}

private enum class Foglio { MENU, SOLUZIONE, GUIDA, CONSEGNA }

@Composable
fun CrucipuzzleAperto(
    stato: StatoPartita.Aperta<PartitaCrucipuzzle>,
    impostazioni: Impostazioni,
    onMossa: (Mossa) -> Unit,
    onSoluzione: () -> Unit,
    onNuova: () -> Unit,
    onPrima: () -> Unit,
    tempo: () -> Long,
    salvataggioFallito: Boolean = false,
    onGuida: (Boolean) -> Unit = {},
    onSuggerisci: () -> Unit = {},
    onConsegna: () -> Unit = {},
) {
    val (partita, fine) = stato
    var foglio by rememberSaveable { mutableStateOf<Foglio?>(null) }
    LaunchedEffect(foglio == Foglio.GUIDA) { onGuida(foglio == Foglio.GUIDA) }
    var segnate by remember { mutableStateOf(emptyList<Int>()) }
    // L'ultima parola fuori elenco si annuncia finché non si tocca di nuovo la griglia.
    val fuori = partita.fuori
    val iniziali = remember { fuori.size }
    var annunciata by remember(fuori.size) { mutableStateOf(fuori.size == iniziali) }
    // Lo stesso per una lettera appena cerchiata, al livello Estremo.
    val aiutate = partita.stato.aiutate.size
    val giaAiutate = remember { aiutate }
    var suggerita by remember(aiutate) { mutableStateOf(partita.senzaElenco && aiutate != giaAiutate) }
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val disposizione = Disposizione.per(maxWidth, maxHeight)
        val telefono = disposizione == Disposizione.TELEFONO
        val affiancato = disposizione == Disposizione.TABLET_ORIZZONTALE
        val margine = if (telefono) 8.dp else 20.dp
        val corpo = if (telefono) 15.sp else 20.sp
        val tasti = if (telefono) 48.dp else 58.dp
        val tastiera = tasti * 3 + 12.dp
        BackHandler(fine == null && partita.stato.cursore != null) { onMossa(Mossa.ChiudiTastiera) }
        BackHandler(fine == null && partita.stato.aiuto != null) { onMossa(Mossa.ChiudiAiuto) }
        PaginaDiGioco(
            disposizione, impostazioni.mano,
            Modifier.align(Alignment.TopCenter).safeDrawingPadding().widthIn(max = if (affiancato) 1200.dp else 660.dp)
                .padding(start = margine, end = margine, bottom = margine.coerceAtMost(14.dp)),
            intestazione = {
                IntestazionePartita(
                    "Crucipuzzle", partita, inCorso = fine == null, tempo.takeIf { impostazioni.cronometro }, onPrima,
                    { foglio = Foglio.GUIDA }, { foglio = Foglio.MENU }.takeIf { !partita.senzaElenco },
                )
            },
            sopra = {
                ParolaInCorso(partita, segnate, fuori.lastOrNull().takeIf { !annunciata }, suggerita, finita = fine != null, salvataggioFallito)
            },
            griglia = {
                GrigliaCrucipuzzle(
                    partita, soluzione = fine != null, giocabile = fine == null, onMossa = onMossa,
                    onSegna = { segnate = it; if (it.isNotEmpty()) { annunciata = true; suggerita = false } },
                )
            },
            comandi = {
                if (fine != null) {
                    Column(Modifier.padding(top = 10.dp)) {
                        if (!partita.senzaElenco || partita.trovateTutte) ChiaveSvelata(partita.schema.chiave, corpo)
                        FinePartita(
                            fine, onNuova, onPrima, Modifier.weight(1f), fuori.size,
                            if (partita.senzaElenco) Consegna(partita.trovateTutte, partita.risultato(), partita.mancavano()) else null,
                        )
                    }
                } else if (partita.senzaElenco) {
                    ComandiEstremo(partita, corpo, impostazioni.mano, onSuggerisci) { foglio = Foglio.CONSEGNA }
                } else {
                    val scrive = partita.stato.cursore != null
                    val aiuto = partita.stato.aiuto
                    val elenco = @Composable { m: Modifier -> ParoleDaTrovare(partita, corpo, { onMossa(Mossa.ChiediAiuto(it)) }, m) }
                    val sotto = @Composable { m: Modifier ->
                        if (aiuto != null) AiutoCrucipuzzle(partita, aiuto, impostazioni.mano, if (telefono) 16.sp else 17.sp, onMossa, m)
                        else Tastiera(
                            impostazioni.mano, tasti, "Elenco", { onMossa(Mossa.ChiudiTastiera) },
                            { onMossa(Mossa.Lettera(it)) }, { onMossa(Mossa.Cancella) }, m,
                        )
                    }
                    Column {
                        ChiaveDaScrivere(partita, corpo, if (telefono) 30.dp else 42.dp, onMossa)
                        // Tastiera e aiuto prendono il posto dell'elenco; affiancati alla griglia, c'è spazio per tutti e due.
                        // La griglia tiene conto della tastiera anche quando è chiusa: così non cambia mai misura.
                        Column(Modifier.weight(1f).then(Riserva(tastiera))) {
                            if (affiancato || !scrive && aiuto == null) elenco(Modifier.weight(1f))
                            else if (scrive) Spacer(Modifier.weight(1f))
                            if (scrive) sotto(Modifier)
                            else if (aiuto != null) sotto(if (affiancato) Modifier.height(tastiera + 30.dp) else Modifier)
                        }
                    }
                }
            },
        )
        when (foglio) {
            Foglio.MENU -> Menu(listOf("Mostra soluzione" to { foglio = Foglio.SOLUZIONE }), onChiudi = { foglio = null })
            Foglio.SOLUZIONE -> Domanda(
                "Mostrare la soluzione?", "La partita si chiude e non entra nelle statistiche.",
                "Mostra soluzione", onSoluzione, onChiudi = { foglio = null },
            )
            Foglio.GUIDA -> Guida(Gioco.CRUCIPUZZLE, partita.livello, telefono) { foglio = null }
            Foglio.CONSEGNA -> Domanda(
                "Consegnare?", "${partita.progresso()}. La partita finisce e vedi quelle che mancano, ma non la chiave.",
                "Consegna", onConsegna, onChiudi = { foglio = null },
            )
            null -> Unit
        }
    }
}

/** Mentre si segna, le lettere sotto il dito; altrimenti a che punto si è. Alta sempre uguale. */
@Composable
private fun ParolaInCorso(
    partita: PartitaCrucipuzzle, segnate: List<Int>, fuori: String?, suggerita: Boolean, finita: Boolean, salvataggioFallito: Boolean,
) {
    Box(Modifier.fillMaxWidth().heightIn(min = 34.dp), contentAlignment = Alignment.Center) {
        if (segnate.isNotEmpty()) {
            Testo(
                segnate.map { partita.schema.griglia[it] }.joinToString(""),
                Stili.Tasto.copy(fontSize = 21.sp, letterSpacing = 0.12.em, lineHeight = 1.1.em),
            )
        } else {
            Avviso(
                when {
                    salvataggioFallito -> "Mossa non salvata: memoria piena?"
                    finita -> null
                    suggerita -> "Una parola comincia dalla lettera cerchiata"
                    fuori != null -> if (partita.senzaElenco) "$fuori: una parola in più" else "$fuori: non era in elenco"
                    partita.stato.prima != null -> "Ora tocca l’ultima lettera della parola"
                    partita.chiavePiena && !partita.chiaveGiusta -> "La chiave non è giusta"
                    partita.trovateTutte -> "Trovate tutte: ora scrivi la chiave"
                    partita.chiaveGiusta -> "Chiave giusta. ${partita.progresso()}"
                    partita.stato.trovate.isEmpty() -> "Trascina dalla prima all’ultima lettera"
                    else -> partita.progresso()
                },
            )
        }
    }
}

/** A che punto è: "Nessuna parola su dodici", "Sette parole su dodici", "Manca solo la chiave". */
fun PartitaCrucipuzzle.progresso(): String {
    if (trovateTutte) return "Manca solo la chiave"
    val trovate = when (val quante = stato.trovate.size) {
        0 -> "Nessuna parola"
        1 -> "Una parola"
        else -> "${inLettere(quante).replaceFirstChar(Char::uppercaseChar)} parole"
    }
    return "$trovate su ${inLettere(schema.parole.size)}"
}

/** Com'è finita al livello Estremo: "Tutte e ventiquattro le parole", "Diciannove parole su ventiquattro". */
internal fun PartitaCrucipuzzle.risultato() = if (trovateTutte) "Tutte e ${inLettere(schema.parole.size)} le parole" else progresso()

/** L'indizio e le caselle in cui scrivere ciò che si legge nelle lettere rimaste. */
@Composable
private fun ChiaveDaScrivere(partita: PartitaCrucipuzzle, corpo: TextUnit, caselle: Dp, onMossa: (Mossa) -> Unit) =
    Column(Modifier.fillMaxWidth().padding(top = 6.dp, bottom = 8.dp)) {
        Row(Modifier.padding(bottom = 5.dp), Arrangement.spacedBy(10.dp)) {
            Etichetta("La chiave", Modifier.alignByBaseline())
            Testo(
                partita.schema.chiave.indizio, Stili.Corpo.copy(fontSize = corpo * 1.1f, fontWeight = FontWeight.Medium),
                Modifier.alignByBaseline().weight(1f),
            )
        }
        CaselleChiave(partita, caselle, onMossa)
    }

@Composable
private fun ChiaveSvelata(chiave: Chiave, corpo: TextUnit) = Column(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
    val centrato = TextAlign.Center
    Etichetta("La chiave", Modifier.align(Alignment.CenterHorizontally))
    Testo(chiave.testo, Stili.Titolo.copy(fontSize = 25.sp, textAlign = centrato), Modifier.fillMaxWidth().padding(vertical = 4.dp))
    Testo(chiave.indizio, Stili.Corpo.copy(fontSize = corpo, textAlign = centrato), Modifier.fillMaxWidth())
}

@Composable
private fun ParoleDaTrovare(partita: PartitaCrucipuzzle, corpo: TextUnit, onAiuto: (Int) -> Unit, modifier: Modifier) = Column(modifier) {
    Filetto()
    Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(top = 5.dp)) {
        Elenco(partita, corpo, onAiuto)
        FuoriElenco(partita, corpo)
        // In fondo, perché con molte parole lo spazio in vista deve andare tutto a loro.
        Row(Modifier.padding(top = 5.dp), Arrangement.spacedBy(12.dp)) {
            Etichetta(partita.schema.tema.nome, Modifier.alignByBaseline())
            if (!partita.trovateTutte) Testo(
                "Tocca una parola per un aiuto", Stili.Corsivo.copy(fontSize = corpo * 0.95f, textAlign = TextAlign.End),
                Modifier.alignByBaseline().weight(1f), Colori.Secondario,
            )
        }
    }
}

@Composable
private fun FuoriElenco(partita: PartitaCrucipuzzle, corpo: TextUnit) {
    if (partita.stato.fuori.isNotEmpty()) Row(Modifier.padding(top = 8.dp), Arrangement.spacedBy(10.dp)) {
        Etichetta("Fuori elenco", Modifier.alignByBaseline())
        Testo(partita.fuori.joinToString("  "), Stili.Corpo.copy(fontSize = corpo), Modifier.alignByBaseline().weight(1f), Colori.Verde)
    }
}

/** Ciò che accompagna la griglia di una partita finita: la chiave e le parole. */
@Composable
fun CrucipuzzleRivisto(partita: PartitaCrucipuzzle, corpo: TextUnit, modifier: Modifier) = Column(modifier.verticalScroll(rememberScrollState())) {
    if (!partita.senzaElenco || partita.trovateTutte) ChiaveSvelata(partita.schema.chiave, corpo)
    if (partita.senzaElenco) {
        val centrato = Stili.Corpo.copy(fontSize = corpo * 1.1f, textAlign = TextAlign.Center)
        Testo(partita.risultato(), centrato.copy(fontWeight = FontWeight.SemiBold), Modifier.fillMaxWidth().padding(bottom = 8.dp))
        Filetto(Modifier.padding(bottom = 5.dp))
        ParoleTrovate(partita, corpo)
        if (!partita.trovateTutte) Testo(partita.mancavano(), Stili.Corpo.copy(fontSize = corpo), Modifier.padding(top = 10.dp), Colori.Secondario)
    } else {
        Filetto(Modifier.padding(bottom = 5.dp))
        Elenco(partita, corpo, onAiuto = {})
        FuoriElenco(partita, corpo)
    }
    Etichetta(partita.schema.tema.nome, Modifier.padding(top = 8.dp))
}

/** I due gradini dell'aiuto su una parola: dove comincia, poi la parola intera. */
@Composable
private fun AiutoCrucipuzzle(
    partita: PartitaCrucipuzzle, parola: Int, mano: Mano, corpo: TextUnit, onMossa: (Mossa) -> Unit, modifier: Modifier,
) {
    val cominciato = parola in partita.stato.aiutate
    PannelloAiuto(
        "Aiuto", partita.schema.parole[parola].testo,
        if (cominciato) "La prima lettera è cerchiata nella griglia." else "Posso cerchiare la sua prima lettera nella griglia.",
        if (cominciato) "Tutta la parola" else "Prima lettera", mano,
        { onMossa(Mossa.AvanzaAiuto) }, { onMossa(Mossa.ChiudiAiuto) }, modifier, corpo,
    )
}
