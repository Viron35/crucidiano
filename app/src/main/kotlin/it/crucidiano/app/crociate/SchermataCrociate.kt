package it.crucidiano.app.crociate

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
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
import it.crucidiano.app.aspetto.durata
import it.crucidiano.app.dati.Esito
import it.crucidiano.app.impostazioni.Impostazioni
import it.crucidiano.app.partita.Avviso
import it.crucidiano.app.partita.Comandi
import it.crucidiano.app.partita.Comando
import it.crucidiano.app.partita.Domanda
import it.crucidiano.app.partita.FinePartita
import it.crucidiano.app.partita.FoglioDalBasso
import it.crucidiano.app.partita.Guida
import it.crucidiano.app.partita.IntestazionePartita
import it.crucidiano.app.partita.Menu
import it.crucidiano.app.partita.PaginaDiGioco
import it.crucidiano.app.partita.Riserva
import it.crucidiano.app.partita.SchermataPartita
import it.crucidiano.app.partita.StatoPartita
import it.crucidiano.app.partita.Tastiera
import it.crucidiano.app.partita.altezzaTastiera
import it.crucidiano.motori.Gioco
import it.crucidiano.motori.crociate.Ambito
import it.crucidiano.motori.crociate.Mossa
import it.crucidiano.motori.crociate.PartitaCrociate
import it.crucidiano.motori.inLettere
import kotlinx.coroutines.launch

@Composable
fun SchermataCrociate(
    modello: CrociateViewModel, impostazioni: Impostazioni, onNuova: (SceltaCrociate) -> Unit, onPrima: () -> Unit,
) = SchermataPartita(modello, "Parole crociate", impostazioni, onPrima) { stato, fallito ->
    CrociateAperte(
        stato, impostazioni, modello::gioca, modello::mostraSoluzione,
        { with(stato.partita.schema) { onNuova(SceltaCrociate(lato, livello)) } }, onPrima, modello::tempo, fallito, modello::leggeGuida,
        modello::segnala,
    )
}

private enum class Foglio { MENU, SOLUZIONE, DEFINIZIONI, SEGNALA, GUIDA }

/** Che cosa si sta scegliendo nella fila dei comandi. */
private enum class Scelta(val domanda: String) {
    VERIFICA("Che cosa controllo?"), AIUTO("Gli aiuti restano scritti e si contano")
}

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
    onGuida: (Boolean) -> Unit = {},
    onSegnala: () -> Unit = {},
) {
    val (partita, fine) = stato
    val schema = partita.schema
    var foglio by rememberSaveable { mutableStateOf<Foglio?>(null) }
    LaunchedEffect(foglio == Foglio.GUIDA) { onGuida(foglio == Foglio.GUIDA) }
    var scelta by rememberSaveable { mutableStateOf<Scelta?>(null) }
    BackHandler(scelta != null && fine == null) { scelta = null }
    var vista by remember { mutableStateOf(Vista(schema.lato)) }
    val ambito = rememberCoroutineScope()
    val durata = durata(180)
    suspend fun vai(dove: Vista) {
        val da = vista
        if (dove != da) animate(0f, 1f, animationSpec = tween(durata)) { quanto, _ -> vista = da.verso(dove, quanto) }
    }
    LaunchedEffect(partita.corrente, partita.stato.casella) {
        if (!vista.intera) vai(vista.segui(schema.caselle[partita.corrente], partita.stato.casella))
    }
    LaunchedEffect(fine != null) { if (fine != null) vai(Vista(schema.lato)) }
    // Verifica e Aiuto trasformano la fila dei comandi: la griglia e la definizione restano in vista.
    fun chiede(testo: String, mossa: Mossa, descrizione: String) =
        Comando(testo, partita.serve(mossa), descrizione) { scelta = null; onMossa(mossa) }
    val lascia = Comando("Chiudi", true) { scelta = null }
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val disposizione = Disposizione.per(maxWidth, maxHeight)
        val telefono = disposizione == Disposizione.TELEFONO
        val affiancato = disposizione == Disposizione.TABLET_ORIZZONTALE
        val margine = if (telefono) 8.dp else 20.dp
        // Si ingrandisce solo dove le caselle sono troppo piccole per il dito: il 13×13 sul telefono.
        val casella = (maxWidth - margine * 2) / schema.lato
        val massima = if (telefono && casella < 30.dp) 48.dp / casella else 1f
        val tasto = if (telefono) 48.dp else if (affiancato) 52.dp else 58.dp
        val tastiera = @Composable { m: Modifier ->
            Tastiera(
                impostazioni.mano, tasto, "Matita", { onMossa(Mossa.CambiaMatita) },
                { scelta = null; onMossa(Mossa.Lettera(it)) }, { scelta = null; onMossa(Mossa.Cancella) }, m,
                altroAttivo = partita.stato.matita,
            )
        }
        PaginaDiGioco(
            disposizione, impostazioni.mano,
            Modifier.align(Alignment.TopCenter).safeDrawingPadding().widthIn(max = if (affiancato) 1200.dp else 660.dp)
                .padding(start = margine, end = margine, bottom = margine.coerceAtMost(14.dp)),
            intestazione = {
                IntestazionePartita(
                    "Parole crociate", partita, inCorso = fine == null, tempo.takeIf { impostazioni.cronometro }, onPrima,
                    { foglio = Foglio.GUIDA },
                ) { foglio = Foglio.MENU }
            },
            griglia = {
                GrigliaCrociate(
                    partita, vista, massima, sbagliate = when {
                        fine != null -> emptySet() // la soluzione scrive la lettera giusta: barrarla confonderebbe
                        impostazioni.erroriSubito -> partita.errori
                        else -> partita.stato.sbagliate
                    },
                    soluzione = fine?.esito == Esito.CHIUSA, giocabile = fine == null, onVista = { cambia -> vista = vista.cambia() },
                    onCasella = { onMossa(Mossa.Tocca(it)) },
                )
            },
            comandi = {
                if (fine != null) FinePartita(fine, onNuova, onPrima) else Column {
                    BarraDefinizione(
                        partita, if (telefono) 17.5.sp else 20.sp, onMossa, { foglio = Foglio.DEFINIZIONI }.takeIf { telefono },
                        { foglio = Foglio.SEGNALA }.takeIf { partita.serve(Mossa.Segnala) },
                        impostazioni.vibrazione, Modifier.padding(top = if (affiancato) 0.dp else 8.dp),
                    )
                    if (telefono) Spacer(Modifier.weight(1f))
                    Avviso(scelta?.domanda ?: avviso(partita, salvataggioFallito), Modifier.padding(vertical = 3.dp))
                    if (telefono) Spacer(Modifier.weight(1f))
                    else ElenchiAffiancati(
                        partita, { onMossa(Mossa.Scegli(it)) },
                        Modifier.weight(1f).then(Riserva(230.dp)).padding(bottom = if (affiancato) 10.dp else 0.dp),
                    )
                    Comandi(
                        when (scelta) {
                            null -> listOfNotNull(
                                Comando("Annulla", partita.stato.annulla.isNotEmpty()) { onMossa(Mossa.Annulla) },
                                Comando("Ripeti", partita.stato.ripeti.isNotEmpty()) { onMossa(Mossa.Ripeti) },
                                Comando("Verifica", true) { scelta = Scelta.VERIFICA },
                                Comando("Aiuto", true) { scelta = Scelta.AIUTO },
                                Comando("Elenco", true) { foglio = Foglio.DEFINIZIONI }.takeIf { telefono },
                            )
                            Scelta.VERIFICA -> listOf(
                                chiede("Casella", Mossa.Verifica(Ambito.CASELLA), "Controlla la casella"),
                                chiede("Parola", Mossa.Verifica(Ambito.PAROLA), "Controlla la parola"),
                                chiede("Tutto", Mossa.Verifica(Ambito.TUTTO), "Controlla tutto"),
                                lascia,
                            )
                            Scelta.AIUTO -> listOf(
                                chiede("Definizione", Mossa.AltraDefinizione, "Un’altra definizione"),
                                chiede("Lettera", Mossa.SvelaLettera, "Scrivi la lettera"),
                                chiede("Parola", Mossa.SvelaParola, "Scrivi la parola"),
                                lascia,
                            )
                        },
                        impostazioni.mano, aMisura = true,
                    )
                    if (telefono) Spacer(Modifier.weight(1f))
                    if (!affiancato) tastiera(Modifier.padding(top = 8.dp))
                }
            },
            // A partita finita il posto resta, così la griglia non cambia misura.
            sotto = { if (fine == null) tastiera(Modifier) else Spacer(Modifier.height(altezzaTastiera(tasto))) },
        )
        when (foglio) {
            Foglio.MENU -> Menu(
                listOfNotNull(
                    ((if (vista.intera) "Ingrandisci la griglia" else "Griglia intera") to {
                        ambito.launch {
                            vai(if (vista.intera) vista.ingrandita(massima, schema.caselle[partita.corrente], partita.stato.casella) else Vista(schema.lato))
                        }
                        Unit
                    }).takeIf { massima > 1f },
                    ("Segnala la definizione" to { foglio = Foglio.SEGNALA }).takeIf { partita.serve(Mossa.Segnala) },
                    "Mostra soluzione" to { foglio = Foglio.SOLUZIONE },
                ),
                onChiudi = { foglio = null },
            )
            Foglio.SEGNALA -> Domanda(
                "Segnalare la definizione?",
                "“${partita.definizioni(partita.corrente).last()}” non uscirà più nelle nuove partite. " +
                    "Qui, se c’è, ne compare un’altra. Puoi ripensarci dalle impostazioni.",
                "Segnala", onSegnala, onChiudi = { foglio = null },
            )
            Foglio.SOLUZIONE -> Domanda(
                "Mostrare la soluzione?", "La partita si chiude e non entra nelle statistiche.",
                "Mostra soluzione", onSoluzione, onChiudi = { foglio = null },
            )
            Foglio.DEFINIZIONI -> FoglioDalBasso("Definizioni", onChiudi = { foglio = null }) { m ->
                ElencoDefinizioni(partita, { onMossa(Mossa.Scegli(it)); foglio = null }, m.padding(horizontal = 8.dp))
            }
            Foglio.GUIDA -> Guida(Gioco.CROCIATE, partita.livello, telefono) { foglio = null }
            null -> Unit
        }
    }
}

private fun avviso(partita: PartitaCrociate, salvataggioFallito: Boolean): String? = when {
    salvataggioFallito -> "Mossa non salvata: memoria piena?"
    partita.stato.esito != null -> when (val quante = partita.stato.esito) {
        0 -> "Nessun errore"
        1 -> "Una lettera sbagliata"
        else -> "${quante?.let(::inLettere)?.replaceFirstChar(Char::uppercaseChar)} lettere sbagliate"
    }
    partita.piena -> "Griglia piena, ma c’è almeno un errore"
    !partita.serve(Mossa.Segnala) -> "Definizione segnalata: non ce n’è un’altra"
    else -> null
}
