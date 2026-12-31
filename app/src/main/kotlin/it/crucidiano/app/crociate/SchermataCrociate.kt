package it.crucidiano.app.crociate

import androidx.compose.animation.core.animate
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import it.crucidiano.app.aspetto.Disposizione
import it.crucidiano.app.dati.Esito
import it.crucidiano.app.impostazioni.Impostazioni
import it.crucidiano.app.partita.Avviso
import it.crucidiano.app.partita.Comandi
import it.crucidiano.app.partita.Comando
import it.crucidiano.app.partita.Domanda
import it.crucidiano.app.partita.FinePartita
import it.crucidiano.app.partita.FoglioDalBasso
import it.crucidiano.app.partita.IntestazionePartita
import it.crucidiano.app.partita.Menu
import it.crucidiano.app.partita.PaginaDiGioco
import it.crucidiano.app.partita.Riserva
import it.crucidiano.app.partita.SchermataPartita
import it.crucidiano.app.partita.StatoPartita
import it.crucidiano.app.partita.Tastiera
import it.crucidiano.motori.crociate.Mossa
import it.crucidiano.motori.crociate.PartitaCrociate
import kotlinx.coroutines.launch

@Composable
fun SchermataCrociate(
    modello: CrociateViewModel, impostazioni: Impostazioni, onNuova: (SceltaCrociate) -> Unit, onPrima: () -> Unit,
) = SchermataPartita(modello, "Parole crociate", impostazioni, onPrima) { stato, fallito ->
    CrociateAperte(
        stato, impostazioni, modello::gioca, modello::mostraSoluzione,
        { with(stato.partita.schema) { onNuova(SceltaCrociate(lato, livello)) } }, onPrima, modello::tempo, fallito,
    )
}

private enum class Foglio { MENU, SOLUZIONE, DEFINIZIONI }

@Composable
fun CrociateAperte(
    stato: StatoPartita.Aperta<PartitaCrociate>,
    impostazioni: Impostazioni,
    onMossa: (Mossa) -> Unit,
    onSoluzione: () -> Unit,
    onNuova: () -> Unit,
    onPrima: () -> Unit,
    tempo: () -> Long,
    salvataggioFallito: Boolean = false,
) {
    val (partita, fine) = stato
    val schema = partita.schema
    var foglio by rememberSaveable { mutableStateOf<Foglio?>(null) }
    var vista by remember { mutableStateOf(Vista(schema.lato)) }
    val ambito = rememberCoroutineScope()
    suspend fun vai(dove: Vista) {
        val da = vista
        if (dove != da) animate(0f, 1f, animationSpec = tween(180)) { quanto, _ -> vista = da.verso(dove, quanto) }
    }
    LaunchedEffect(partita.corrente, partita.stato.casella) {
        if (!vista.intera) vai(vista.segui(schema.caselle[partita.corrente], partita.stato.casella))
    }
    LaunchedEffect(fine != null) { if (fine != null) vai(Vista(schema.lato)) }
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val disposizione = Disposizione.per(maxWidth, maxHeight)
        val telefono = disposizione == Disposizione.TELEFONO
        val affiancato = disposizione == Disposizione.TABLET_ORIZZONTALE
        val margine = if (telefono) 8.dp else 20.dp
        // Si ingrandisce solo dove le caselle sono troppo piccole per il dito: il 13×13 sul telefono.
        val casella = (maxWidth - margine * 2) / schema.lato
        val massima = if (telefono && casella < 30.dp) 48.dp / casella else 1f
        PaginaDiGioco(
            disposizione, impostazioni.mano,
            Modifier.align(Alignment.TopCenter).safeDrawingPadding().widthIn(max = if (affiancato) 1200.dp else 660.dp)
                .padding(start = margine, end = margine, bottom = margine.coerceAtMost(14.dp)),
            intestazione = {
                IntestazionePartita(
                    "Parole crociate", partita, inCorso = fine == null, tempo.takeIf { impostazioni.cronometro }, onPrima,
                ) { foglio = Foglio.MENU }
            },
            griglia = {
                GrigliaCrociate(
                    partita, vista, massima, sbagliate = if (impostazioni.erroriSubito) partita.errori else emptySet(),
                    soluzione = fine?.esito == Esito.CHIUSA, giocabile = fine == null, onVista = { cambia -> vista = vista.cambia() },
                    onCasella = { onMossa(Mossa.Tocca(it)) },
                )
            },
            comandi = {
                if (fine != null) FinePartita(fine, onNuova, onPrima) else Column {
                    BarraDefinizione(
                        partita, if (telefono) 17.5.sp else 20.sp, onMossa, { foglio = Foglio.DEFINIZIONI }.takeIf { telefono },
                        Modifier.padding(top = if (affiancato) 0.dp else 8.dp),
                    )
                    if (telefono) Spacer(Modifier.weight(1f))
                    Avviso(avviso(partita, salvataggioFallito), Modifier.padding(vertical = 3.dp))
                    if (telefono) Spacer(Modifier.weight(1f))
                    else ElenchiAffiancati(partita, { onMossa(Mossa.Scegli(it)) }, Modifier.weight(1f).then(Riserva(230.dp)))
                    Comandi(
                        listOfNotNull(
                            Comando("Annulla", partita.stato.annulla.isNotEmpty()) { onMossa(Mossa.Annulla) },
                            Comando("Ripeti", partita.stato.ripeti.isNotEmpty()) { onMossa(Mossa.Ripeti) },
                            Comando("Elenco", true) { foglio = Foglio.DEFINIZIONI }.takeIf { telefono },
                            Comando(if (vista.intera) "Zoom" else "Intera", true) {
                                ambito.launch {
                                    vai(if (vista.intera) vista.ingrandita(massima, schema.caselle[partita.corrente], partita.stato.casella) else Vista(schema.lato))
                                }
                            }.takeIf { massima > 1f },
                        ),
                        impostazioni.mano,
                    )
                    if (telefono) Spacer(Modifier.weight(1f))
                    Tastiera(
                        impostazioni.mano, if (telefono) 48.dp else 58.dp, "Matita", { onMossa(Mossa.CambiaMatita) },
                        { onMossa(Mossa.Lettera(it)) }, { onMossa(Mossa.Cancella) }, Modifier.padding(top = 8.dp),
                        altroAttivo = partita.stato.matita,
                    )
                }
            },
        )
        when (foglio) {
            Foglio.MENU -> Menu(listOf("Mostra soluzione" to { foglio = Foglio.SOLUZIONE }), onChiudi = { foglio = null })
            Foglio.SOLUZIONE -> Domanda(
                "Mostrare la soluzione?", "La partita si chiude e non entra nelle statistiche.",
                "Mostra soluzione", onSoluzione, onChiudi = { foglio = null },
            )
            Foglio.DEFINIZIONI -> FoglioDalBasso("Definizioni", onChiudi = { foglio = null }) { m ->
                ElencoDefinizioni(partita, { onMossa(Mossa.Scegli(it)); foglio = null }, m.padding(horizontal = 8.dp))
            }
            null -> Unit
        }
    }
}

private fun avviso(partita: PartitaCrociate, salvataggioFallito: Boolean): String? = when {
    salvataggioFallito -> "Mossa non salvata: memoria piena?"
    partita.piena -> "Griglia piena, ma c’è almeno un errore"
    else -> null
}
