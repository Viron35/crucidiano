package it.crucidiano.app.partita

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.keepScreenOn
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import it.crucidiano.app.aspetto.Colori
import it.crucidiano.app.aspetto.Etichetta
import it.crucidiano.app.aspetto.Intestazione
import it.crucidiano.app.aspetto.Stili
import it.crucidiano.app.aspetto.Testo
import it.crucidiano.app.aspetto.fissi
import it.crucidiano.app.impostazioni.Impostazioni
import it.crucidiano.app.impostazioni.Pagina
import it.crucidiano.motori.Partita
import it.crucidiano.motori.orologio
import kotlinx.coroutines.delay

/**
 * Lega una partita al ciclo di vita: il tempo scorre e lo schermo resta acceso solo mentre si gioca.
 * [contenuto] riceve la partita aperta e se l'ultimo salvataggio è fallito.
 */
@Composable
fun <P : Partita> SchermataPartita(
    modello: PartitaViewModel<P>, titolo: String, impostazioni: Impostazioni, onPrima: () -> Unit,
    contenuto: @Composable (StatoPartita.Aperta<P>, Boolean) -> Unit,
) {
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
            dito.performHapticFeedback(if (v == Vibrazione.CONFLITTO) HapticFeedbackType.Reject else HapticFeedbackType.Confirm)
        }
    }
    when (val s = stato) {
        StatoPartita.Lettura -> Unit
        StatoPartita.Assente -> LaunchedEffect(Unit) { onPrima() }
        StatoPartita.Illeggibile -> Pagina(titolo, onPrima) { PartitaIlleggibile(Modifier.padding(top = 20.dp)) }
        is StatoPartita.Aperta -> Box(
            Modifier
                .fillMaxSize()
                .then(if (attivo && s.fine == null) Modifier.keepScreenOn() else Modifier)
                .pointerInput(Unit) {
                    awaitEachGesture {
                        awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                        modello.tocco()
                    }
                },
        ) { contenuto(s, fallito) }
    }
}

/** L'intestazione di una partita: livello, cronometro se richiesto e, finché si gioca, il menu. */
@Composable
fun IntestazionePartita(
    titolo: String, partita: Partita, inCorso: Boolean, tempo: (() -> Long)?, onIndietro: () -> Unit, onGuida: () -> Unit, onMenu: (() -> Unit)?,
) = Column {
    Intestazione(titolo, onIndietro, corpo = 22.sp) { // più grande, accanto a "Parole crociate" non ci starebbe il livello
        Etichetta(partita.livello.nome, Modifier.weight(1f).offset(y = 3.dp).seCiSta(primaDi = 12.dp))
        if (inCorso) {
            tempo?.let { Cronometro(it) }
            Interrogativo(onGuida)
            onMenu?.let { TrePunti(it) }
        }
    }
}

/**
 * Comincia un poco prima del suo posto, [primaDi]. Con il carattere grande e il cronometro acceso il livello può non
 * starci: allora non si vede, invece di spezzarsi.
 */
private fun Modifier.seCiSta(primaDi: Dp) = layout { contenuto, vincoli ->
    val libera = vincoli.maxWidth + primaDi.roundToPx()
    val ciSta = contenuto.maxIntrinsicWidth(vincoli.maxHeight) <= libera
    val posato = contenuto.measure(Constraints(maxWidth = libera))
    layout(vincoli.maxWidth, if (ciSta) posato.height else 0) { if (ciSta) posato.place(-primaDi.roundToPx(), 0) }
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

/** Il pulsante della guida: un punto interrogativo cerchiato. */
@Composable
private fun Interrogativo(onClick: () -> Unit) {
    val tocco = remember { MutableInteractionSource() }
    val premuto by tocco.collectIsPressedAsState()
    Box(
        Modifier
            .size(48.dp)
            .background(if (premuto) Colori.Selezione else Color.Transparent)
            .clickable(tocco, indication = null, role = Role.Button, onClick = onClick)
            .semantics { contentDescription = "Come si gioca" },
        contentAlignment = Alignment.Center,
    ) {
        Box(Modifier.size(23.dp).border(1.5.dp, Colori.Inchiostro, CircleShape), contentAlignment = Alignment.Center) {
            Testo("?", Stili.Tasto.copy(fontSize = 15.dp.fissi(), lineHeight = 1.em, fontWeight = FontWeight.Bold))
        }
    }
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
