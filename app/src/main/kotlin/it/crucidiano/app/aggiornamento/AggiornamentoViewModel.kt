package it.crucidiano.app.aggiornamento

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File
import java.io.IOException

sealed interface Aggiornamento {
    /** Compilata senza chiave: non può cercare. */
    data object Assente : Aggiornamento
    data object Fermo : Aggiornamento
    data object Cerca : Aggiornamento
    data object GiaUltima : Aggiornamento
    data class Scarica(val versione: String, val percento: Int) : Aggiornamento
    data class Pronto(val versione: String, val file: File) : Aggiornamento
    data class Fallito(val motivo: String) : Aggiornamento
}

/** Un tocco cerca, scarica e apre l'installatore. Uscire dalla pagina interrompe tutto. */
class AggiornamentoViewModel(private val aggiornatore: Aggiornatore) : ViewModel() {
    private val _stato = MutableStateFlow(if (aggiornatore.disponibile) Aggiornamento.Fermo else Aggiornamento.Assente)
    val stato = _stato.asStateFlow()

    /** I file da aprire con l'installatore, una volta sola ciascuno. */
    val daInstallare = Channel<File>(Channel.CONFLATED)

    fun avanti() {
        when (val s = _stato.value) {
            is Aggiornamento.Pronto -> daInstallare.trySend(s.file)
            Aggiornamento.Assente, Aggiornamento.Cerca, is Aggiornamento.Scarica -> Unit
            Aggiornamento.Fermo, Aggiornamento.GiaUltima, is Aggiornamento.Fallito -> cerca()
        }
    }

    private fun cerca() {
        _stato.value = Aggiornamento.Cerca
        viewModelScope.launch {
            var trovata = false
            _stato.value = try {
                val nuova = aggiornatore.cerca()
                if (nuova == null) Aggiornamento.GiaUltima else {
                    trovata = true
                    _stato.value = Aggiornamento.Scarica(nuova.nome, 0)
                    val file = aggiornatore.scarica(nuova) {
                        _stato.value = Aggiornamento.Scarica(nuova.nome, (it * 100).toInt())
                    }
                    daInstallare.trySend(file)
                    Aggiornamento.Pronto(nuova.nome, file)
                }
            } catch (e: IOException) {
                Log.w("Crucidiano", "Aggiornamento non riuscito", e) // il messaggio a schermo riassume, qui resta il motivo preciso
                Aggiornamento.Fallito(motivo(e, trovata))
            }
        }
    }

    private fun motivo(e: IOException, trovata: Boolean) = when {
        e is FileRovinato -> "Il file è arrivato incompleto. Riprova."
        e is RispostaInattesa && e.codice in listOf(401, 403, 404) ->
            "GitHub non accetta più la chiave dell’app: la prossima versione va installata a mano."
        e is RispostaInattesa -> "GitHub ha risposto con un errore (${e.codice}). Riprova più tardi."
        trovata -> "Scaricamento interrotto: controlla la connessione e lo spazio libero."
        else -> "GitHub non si raggiunge: controlla la connessione."
    }
}
