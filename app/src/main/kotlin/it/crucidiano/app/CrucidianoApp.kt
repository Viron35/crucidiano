package it.crucidiano.app

import android.app.Application
import android.content.Context
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.preferencesDataStore
import androidx.room.Room
import it.crucidiano.app.aggiornamento.Aggiornatore
import it.crucidiano.app.dati.ArchivioPartite
import it.crucidiano.app.dati.BaseDati
import it.crucidiano.app.impostazioni.ArchivioImpostazioni
import it.crucidiano.motori.Archivio
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import java.io.File

// Se il file si rovina si torna alle scelte iniziali: senza, l'app non si aprirebbe più.
private val Context.preferenze by preferencesDataStore(
    "impostazioni", ReplaceFileCorruptionHandler { emptyPreferences() },
)

/** Tiene gli oggetti che vivono quanto l'app, collegati a mano. */
class CrucidianoApp : Application() {
    private val ambito = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    val impostazioni by lazy { ArchivioImpostazioni(preferenze) }
    val aggiornatore by lazy {
        Aggiornatore(File(cacheDir, "aggiornamento"), BuildConfig.CHIAVE_AGGIORNAMENTI, BuildConfig.VERSION_NAME)
    }
    /** Il file delle partite da condividere, finché non se ne prepara un altro. */
    val cartellaCopia by lazy { File(cacheDir, "copia") }
    /** Tutte le parole. La lettura parte alla prima richiesta, in disparte, e il risultato resta in memoria. */
    val parole: Deferred<Archivio> = ambito.async(start = CoroutineStart.LAZY) {
        assets.open("archivio.txt").bufferedReader().use { Archivio.leggi(it.readText()) }
    }
    val partite by lazy {
        val base = Room.databaseBuilder(this, BaseDati::class.java, "crucidiano.db").build()
        ArchivioPartite(base.partite(), ambito)
    }
}
