package it.crucidiano.app

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import it.crucidiano.app.aspetto.Penna
import it.crucidiano.app.impostazioni.ArchivioImpostazioni
import it.crucidiano.app.impostazioni.Impostazioni
import it.crucidiano.app.impostazioni.Mano
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class ImpostazioniTest {
    @get:Rule val cartella = TemporaryFolder()

    /** Apre l'archivio come farebbe un avvio dell'app, poi lo chiude. */
    private fun <T> avvio(azione: suspend (ArchivioImpostazioni) -> T): T = runBlocking {
        val lavoro = Job()
        val dati = PreferenceDataStoreFactory.create(scope = CoroutineScope(Dispatchers.IO + lavoro)) {
            cartella.root.resolve("impostazioni.preferences_pb")
        }
        azione(ArchivioImpostazioni(dati)).also { lavoro.cancelAndJoin() }
    }

    @Test fun `al primo avvio valgono penna blu e mano destra`() {
        assertEquals(Impostazioni(Penna.BLU, Mano.DESTRA), avvio { it.impostazioni.first() })
    }

    @Test fun `le scelte restano dopo la chiusura`() {
        val scelte = Impostazioni(
            Penna.ROSSA, Mano.SINISTRA, cronometro = true, vibrazione = false, animazioni = false, erroriSubito = true, zona = false,
            cifreUguali = false,
        )
        avvio { it.cambia { scelte } }
        assertEquals(scelte, avvio { it.impostazioni.first() })
        avvio { it.cambia { i -> i.copy(vibrazione = true) } }
        assertEquals("il resto non cambia", scelte.copy(vibrazione = true), avvio { it.impostazioni.first() })
    }

    @Test fun `un valore sconosciuto torna a quello iniziale`() = runBlocking {
        val lavoro = Job()
        val dati = PreferenceDataStoreFactory.create(scope = CoroutineScope(Dispatchers.IO + lavoro)) {
            cartella.root.resolve("altro.preferences_pb")
        }
        dati.edit { it[stringPreferencesKey("penna")] = "VERDE" }
        assertEquals(Penna.BLU, ArchivioImpostazioni(dati).impostazioni.first().penna)
        lavoro.cancelAndJoin()
    }
}
