package it.crucidiano.app

import android.content.Context
import android.os.Looper
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import it.crucidiano.app.dati.ArchivioPartite
import it.crucidiano.app.dati.BaseDati
import it.crucidiano.app.impostazioni.ArchivioImpostazioni
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import org.junit.After
import org.junit.Rule
import org.junit.rules.TemporaryFolder
import org.robolectric.Shadows.shadowOf

/** Partite e impostazioni vere ma provvisorie, per provare i ViewModel. */
abstract class ConArchivio {
    @get:Rule val cartella = TemporaryFolder()
    protected val base = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext<Context>(), BaseDati::class.java).build()
    private val ambito = CoroutineScope(Job() + Dispatchers.IO)
    protected val archivio = ArchivioPartite(base.partite(), ambito)
    protected val impostazioni by lazy {
        ArchivioImpostazioni(PreferenceDataStoreFactory.create(scope = ambito) { cartella.newFolder().resolve("p.preferences_pb") })
    }

    @After fun chiudi() = base.close()

    /** Fa girare il thread principale finché la condizione non è vera. */
    protected fun aspetta(cosa: String, condizione: () -> Boolean) {
        repeat(500) { shadowOf(Looper.getMainLooper()).idle(); if (condizione()) return; Thread.sleep(10) }
        throw AssertionError("Mai successo: $cosa")
    }
}
