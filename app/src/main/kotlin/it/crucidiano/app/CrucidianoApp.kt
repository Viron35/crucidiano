package it.crucidiano.app

import android.app.Application
import android.content.Context
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.preferencesDataStore
import it.crucidiano.app.impostazioni.ArchivioImpostazioni

// Se il file si rovina si torna alle scelte iniziali: senza, l'app non si aprirebbe più.
private val Context.preferenze by preferencesDataStore(
    "impostazioni", ReplaceFileCorruptionHandler { emptyPreferences() },
)

/** Tiene gli oggetti che vivono quanto l'app, collegati a mano. */
class CrucidianoApp : Application() {
    val impostazioni by lazy { ArchivioImpostazioni(preferenze) }
}
