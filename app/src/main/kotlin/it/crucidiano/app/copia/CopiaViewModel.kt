package it.crucidiano.app.copia

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import it.crucidiano.app.dati.ArchivioPartite
import it.crucidiano.app.dati.Contenuto
import it.crucidiano.app.dati.Importazione
import it.crucidiano.app.finite.quando
import it.crucidiano.app.impostazioni.ArchivioImpostazioni
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream

sealed interface StatoCopia {
    data object Ferma : StatoCopia
    data object Lavora : StatoCopia
    /** Com'è andata, in una frase. */
    data class Detto(val testo: String) : StatoCopia
    /** Prima di importare [file] bisogna dire quali partite tenere. */
    data class Scegli(val file: Contenuto, val troppe: Importazione.Troppe) : StatoCopia
}

/** Le partite in un file: salvarlo, condividerlo, importarlo. [cartella] tiene quello da condividere. */
class CopiaViewModel(
    private val archivio: ArchivioPartite, private val impostazioni: ArchivioImpostazioni, private val cartella: File,
    private val versione: Int, private val adesso: () -> Long = System::currentTimeMillis,
) : ViewModel() {
    private val _stato = MutableStateFlow<StatoCopia>(StatoCopia.Ferma)
    val stato: StateFlow<StatoCopia> = _stato.asStateFlow()
    val daCondividere = Channel<File>(Channel.CONFLATED)

    /** Quando si è preparato l'ultimo file, `null` se mai. */
    val ultima: Flow<Long?> = impostazioni.ultimaCopia

    fun nome() = FileCopia.nome(quando(adesso()).toLocalDate())

    fun salva(apri: () -> OutputStream?) = lavora("Non sono riuscito a scrivere il file. C’è abbastanza spazio?") {
        val contenuto = scrivi(apri)
        val (aperte, finite) = contenuto.partite.size to contenuto.finite
        StatoCopia.Detto("Salvato: ${conta(aperte, "partita aperta", "partite aperte")} e ${conta(finite, "finita", "finite")}.")
    }

    fun condividi() = lavora("Non sono riuscito a preparare il file. C’è abbastanza spazio?") {
        cartella.deleteRecursively()
        cartella.mkdirs()
        val file = File(cartella, nome())
        scrivi(file::outputStream)
        daCondividere.send(file)
        StatoCopia.Ferma
    }

    fun importa(apri: () -> InputStream?) = lavora("Non sono riuscito a leggere il file.") {
        val letto = withContext(Dispatchers.IO) { (apri() ?: throw IOException()).use { FileCopia.leggi(it, versione) } }
        when (letto) {
            is Lettura.Riuscita -> unisci(letto.contenuto, tenute = null)
            Lettura.Recente -> StatoCopia.Detto("Questo file viene da una versione più nuova dell’app. Aggiorna questa, qui sotto, e riprova. Non è cambiato nulla.")
            Lettura.Rovinata -> StatoCopia.Detto("Non è un file di Crucidiano, oppure è rovinato. Non è cambiato nulla.")
        }
    }

    fun scegli(tenute: Set<String>) {
        val scelta = _stato.value as? StatoCopia.Scegli ?: return
        lavora("") { unisci(scelta.file, tenute) }
    }

    fun annulla() { _stato.value = StatoCopia.Ferma }

    private suspend fun unisci(file: Contenuto, tenute: Set<String>?) = when (val esito = archivio.importa(file, tenute)) {
        is Importazione.Troppe -> StatoCopia.Scegli(file, esito)
        Importazione.Fallita -> StatoCopia.Detto("Non sono riuscito a salvare. C’è abbastanza spazio? Non è cambiato nulla.")
        is Importazione.Riuscita -> {
            val nuove = listOfNotNull(
                conta(esito.aperte, "partita aperta", "partite aperte").takeIf { esito.aperte > 0 },
                conta(esito.finite, "partita finita", "partite finite").takeIf { esito.finite > 0 },
                conta(esito.segnalate, "definizione segnalata", "definizioni segnalate").takeIf { esito.segnalate > 0 },
            )
            StatoCopia.Detto(if (nuove.isEmpty()) "Fatto: nel file non c’era niente di nuovo." else "Importate dal file: ${nuove.joinToString()}.")
        }
    }

    private suspend fun scrivi(apri: () -> OutputStream?): Contenuto = withContext(Dispatchers.IO) {
        archivio.esporta().also { c -> (apri() ?: throw IOException()).use { it.write(FileCopia.scrivi(c, versione).toByteArray()) } }
            .also { impostazioni.copiato(adesso()) }
    }

    private fun lavora(seFallisce: String, azione: suspend () -> StatoCopia) {
        if (_stato.value == StatoCopia.Lavora) return
        _stato.value = StatoCopia.Lavora
        viewModelScope.launch {
            _stato.value = try {
                azione()
            } catch (_: IOException) {
                StatoCopia.Detto(seFallisce)
            } catch (_: SecurityException) { // il file scelto non si può più leggere
                StatoCopia.Detto(seFallisce)
            }
        }
    }

    private fun conta(n: Int, una: String, tante: String) = if (n == 1) "una $una" else "$n $tante"
}
