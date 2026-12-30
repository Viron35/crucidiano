package it.crucidiano.app.crucipuzzle

import android.view.WindowInsetsController
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.systemGestures
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import it.crucidiano.app.aspetto.Disposizione
import it.crucidiano.app.aspetto.Etichetta
import it.crucidiano.app.aspetto.Filetto
import it.crucidiano.app.aspetto.Stili
import it.crucidiano.app.aspetto.Testo
import it.crucidiano.app.impostazioni.Impostazioni
import it.crucidiano.app.partita.Avviso
import it.crucidiano.app.partita.Domanda
import it.crucidiano.app.partita.FinePartita
import it.crucidiano.app.partita.IntestazionePartita
import it.crucidiano.app.partita.Menu
import it.crucidiano.app.partita.PaginaDiGioco
import it.crucidiano.app.partita.SchermataPartita
import it.crucidiano.app.partita.StatoPartita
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
        { with(stato.partita.schema) { onNuova(SceltaCrucipuzzle(tema, lato, livello)) } }, onPrima, modello::tempo, fallito,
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

private enum class Foglio { MENU, SOLUZIONE }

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
) {
    val (partita, fine) = stato
    var foglio by rememberSaveable { mutableStateOf<Foglio?>(null) }
    var segnate by remember { mutableStateOf(emptyList<Int>()) }
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val disposizione = Disposizione.per(maxWidth, maxHeight)
        val telefono = disposizione == Disposizione.TELEFONO
        val affiancato = disposizione == Disposizione.TABLET_ORIZZONTALE
        val margine = if (telefono) 8.dp else 20.dp
        val corpo = if (telefono) 15.sp else 20.sp
        PaginaDiGioco(
            disposizione, impostazioni.mano,
            Modifier.align(Alignment.TopCenter).safeDrawingPadding().widthIn(max = if (affiancato) 1200.dp else 660.dp)
                .padding(start = margine, end = margine, bottom = margine.coerceAtMost(14.dp)),
            intestazione = {
                IntestazionePartita(
                    "Crucipuzzle", partita, inCorso = fine == null, tempo.takeIf { impostazioni.cronometro }, onPrima,
                ) { foglio = Foglio.MENU }
            },
            sopra = { ParolaInCorso(partita, segnate, finita = fine != null, salvataggioFallito) },
            griglia = {
                GrigliaCrucipuzzle(
                    partita, soluzione = fine != null, giocabile = fine == null, onSegna = { segnate = it }, onMossa = onMossa,
                )
            },
            comandi = {
                if (fine != null) {
                    Column(Modifier.padding(top = 10.dp)) {
                        LaChiave(partita.schema.chiave, corpo, svelata = true)
                        FinePartita(fine, onNuova, onPrima, Modifier.weight(1f))
                    }
                } else {
                    Column {
                        LaChiave(partita.schema.chiave, corpo, svelata = false)
                        Filetto()
                        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(vertical = 8.dp)) {
                            Etichetta(partita.schema.tema.nome, Modifier.padding(bottom = 4.dp))
                            Elenco(partita, corpo)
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
            null -> Unit
        }
    }
}

/** Mentre si segna, le lettere sotto il dito; altrimenti a che punto si è. Alta sempre uguale. */
@Composable
private fun ParolaInCorso(partita: PartitaCrucipuzzle, segnate: List<Int>, finita: Boolean, salvataggioFallito: Boolean) {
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
                    partita.trovateTutte -> "Trovate tutte: ora leggi le lettere rimaste"
                    partita.stato.prima != null -> "Ora tocca l’ultima lettera della parola"
                    partita.stato.trovate.isEmpty() -> "Trascina dalla prima all’ultima lettera"
                    else -> partita.progresso()
                },
            )
        }
    }
}

/** A che punto è: "Nessuna parola su dodici", "Sette parole su dodici". */
fun PartitaCrucipuzzle.progresso(): String {
    val trovate = when (val quante = stato.trovate.size) {
        0 -> "Nessuna parola"
        1 -> "Una parola"
        else -> "${inLettere(quante).replaceFirstChar(Char::uppercaseChar)} parole"
    }
    return "$trovate su ${inLettere(schema.parole.size)}"
}

/** Cosa si leggerà nelle lettere rimaste. */
@Composable
private fun LaChiave(chiave: Chiave, corpo: TextUnit, svelata: Boolean) = Column(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
    val centrato = if (svelata) TextAlign.Center else TextAlign.Start
    Etichetta("La chiave", if (svelata) Modifier.align(Alignment.CenterHorizontally) else Modifier)
    if (svelata) {
        Testo(chiave.testo, Stili.Titolo.copy(fontSize = 25.sp, textAlign = centrato), Modifier.fillMaxWidth().padding(vertical = 4.dp))
        Testo(chiave.indizio, Stili.Corpo.copy(fontSize = corpo, textAlign = centrato), Modifier.fillMaxWidth())
    } else {
        val parole = chiave.testo.split(' ', '’').count { it.isNotEmpty() }
        val lettere = "${lettere(chiave.testo).length} lettere"
        Testo(
            "${chiave.indizio} (${if (parole > 1) "$parole parole, " else ""}$lettere)",
            Stili.Corpo.copy(fontSize = corpo * 1.1f, fontWeight = FontWeight.Medium), Modifier.padding(top = 2.dp),
        )
    }
}
