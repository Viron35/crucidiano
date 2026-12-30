package it.crucidiano.app.aggiornamento

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import it.crucidiano.app.BuildConfig
import it.crucidiano.app.aspetto.Colori
import it.crucidiano.app.aspetto.Pulsante
import it.crucidiano.app.aspetto.Stili
import it.crucidiano.app.aspetto.Testo
import java.io.File

/** Apre l'installatore appena un file è pronto; se intanto l'app è finita dietro, quando torna davanti. */
@Composable
fun ApriInstallatore(modello: AggiornamentoViewModel) {
    val contesto = LocalContext.current
    val ciclo = LocalLifecycleOwner.current.lifecycle
    LaunchedEffect(modello, ciclo) {
        ciclo.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            for (file in modello.daInstallare) contesto.startActivity(installa(contesto, file))
        }
    }
}

/** L'installatore di Android accetta solo un APK con la stessa firma e una versione più recente. */
internal fun installa(contesto: Context, file: File): Intent = Intent(Intent.ACTION_VIEW)
    .setDataAndType(
        FileProvider.getUriForFile(contesto, "${contesto.packageName}.aggiornamento", file),
        "application/vnd.android.package-archive",
    )
    .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)

@Composable
fun SezioneAggiornamenti(stato: Aggiornamento, onAvanti: () -> Unit) {
    Testo("Hai la versione ${BuildConfig.VERSION_NAME}.", Stili.Corpo, Modifier.padding(bottom = 10.dp))
    if (stato == Aggiornamento.Assente) {
        Testo("Questa copia è stata compilata senza la chiave per cercare aggiornamenti.", Stili.Corpo, colore = Colori.Secondario)
        return
    }
    val lavora = stato == Aggiornamento.Cerca || stato is Aggiornamento.Scarica
    Pulsante(
        if (stato is Aggiornamento.Pronto) "Installa la ${stato.versione}" else "Cerca aggiornamenti",
        onAvanti, Modifier.fillMaxWidth(), principale = stato is Aggiornamento.Pronto, attivo = !lavora,
    )
    Testo(
        when (stato) {
            Aggiornamento.Cerca -> "Cerco…"
            Aggiornamento.GiaUltima -> "È già la più recente."
            is Aggiornamento.Scarica -> "Scarico la ${stato.versione}: ${stato.percento}%"
            is Aggiornamento.Pronto -> "Scaricata. Android chiede conferma prima di installarla e, la prima volta, il permesso di " +
                "installare app da Crucidiano. Le partite restano."
            is Aggiornamento.Fallito -> stato.motivo
            else -> "Se ce n’è una nuova la scarica e apre l’installazione. L’app usa internet solo qui, e solo per GitHub."
        },
        Stili.Corpo, Modifier.padding(top = 10.dp).semantics { liveRegion = LiveRegionMode.Polite }, Colori.Secondario,
    )
}
