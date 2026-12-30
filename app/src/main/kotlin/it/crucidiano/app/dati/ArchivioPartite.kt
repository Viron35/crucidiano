package it.crucidiano.app.dati

import android.database.SQLException
import it.crucidiano.motori.Formato
import it.crucidiano.motori.Gioco
import it.crucidiano.motori.Livello
import it.crucidiano.motori.PartitaIlleggibile
import it.crucidiano.motori.sudoku.PartitaSudoku
import it.crucidiano.motori.sudoku.SchemaSudoku
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

/** Una partita da mostrare negli elenchi. [sudoku] è `null` se il salvataggio non si legge. */
data class PartitaAperta(
    val id: String, val gioco: Gioco, val livello: Livello, val percentuale: Int, val sudoku: PartitaSudoku?,
)

sealed interface Creazione {
    data class Riuscita(val id: String) : Creazione
    data object Troppe : Creazione
    data object Fallita : Creazione
}

/**
 * L'unico punto da cui si leggono e si scrivono le partite.
 * [salva] e [concludi] tornano subito: scrive una coda che vive quanto l'app e, per ogni partita, tiene solo l'ultimo
 * stato. Se la scrittura fallisce lo stato resta in coda e si ritenta alla mossa successiva.
 */
class ArchivioPartite(
    private val dao: PartiteDao,
    private val ambito: CoroutineScope,
    private val adesso: () -> Long = System::currentTimeMillis,
) {
    private class Attesa(val progresso: () -> Progresso, val conclusione: Conclusione? = null)

    private val attese = ConcurrentHashMap<String, Attesa>()
    private val turno = Mutex()
    private val _fallito = MutableStateFlow(false)

    /** Vero se l'ultimo salvataggio non è riuscito, per esempio a memoria piena. */
    val fallito: StateFlow<Boolean> = _fallito.asStateFlow()

    val aperte: Flow<List<PartitaAperta>> = dao.aperte()
        .map { salvate -> salvate.map { PartitaAperta(it.id, it.gioco, it.livello, it.percentuale, it.sudokuONull()) } }
        .flowOn(Dispatchers.Default)

    suspend fun crea(schema: SchemaSudoku): Creazione {
        val ora = adesso()
        val nuova = PartitaSalvata(
            id = UUID.randomUUID().toString(), gioco = Gioco.SUDOKU, livello = schema.livello,
            schema = Formato.scrivi(schema), stato = Formato.scrivi(PartitaSudoku(schema).stato),
            creata = ora, aggiornata = ora,
        )
        return try {
            if (dao.crea(nuova, MASSIMO)) Creazione.Riuscita(nuova.id) else Creazione.Troppe
        } catch (_: SQLException) {
            Creazione.Fallita
        }
    }

    fun salva(id: String, partita: PartitaSudoku, tempo: Long) = metti(id, Attesa(progresso(id, partita, tempo)))

    fun concludi(salvata: PartitaSalvata, partita: PartitaSudoku, tempo: Long, esito: Esito) = metti(
        salvata.id,
        Attesa(
            progresso(salvata.id, partita, tempo),
            salvata.conclusione(esito).copy(tempo = tempo, aiuti = partita.stato.aiuti),
        ),
    )

    /** Chiude una partita dall'elenco, senza averla finita. */
    suspend fun chiudi(id: String) {
        val salvata = leggi(id) ?: return
        turno.withLock {
            try {
                dao.concludi(salvata.conclusione(Esito.CHIUSA))
                attese.remove(id)
            } catch (_: SQLException) {
                _fallito.value = true
            }
        }
    }

    /** L'ultimo stato della partita, anche se la sua scrittura è ancora in coda. `null` se non è più aperta. */
    suspend fun leggi(id: String): PartitaSalvata? {
        scrivi(id)
        val attesa = attese[id] ?: return dao.leggi(id)
        if (attesa.conclusione != null) return null
        val p = attesa.progresso()
        return dao.leggi(id)?.copy(stato = p.stato, percentuale = p.percentuale, tempo = p.tempo, aiuti = p.aiuti)
    }

    /** La conversione in testo avviene nella coda, fuori dal thread principale. */
    private fun progresso(id: String, partita: PartitaSudoku, tempo: Long): () -> Progresso {
        val quando = adesso()
        return { Progresso(id, Formato.scrivi(partita.stato), partita.percentuale, tempo, partita.stato.aiuti, quando) }
    }

    private fun metti(id: String, attesa: Attesa) {
        // Una conclusione in coda non si sostituisce: la partita finita tornerebbe aperta.
        attese.merge(id, attesa) { prima, dopo -> if (prima.conclusione != null) prima else dopo }
        ambito.launch { scrivi(id) }
    }

    private suspend fun scrivi(id: String) = turno.withLock {
        val attesa = attese.remove(id) ?: return@withLock
        _fallito.value = try {
            if (attesa.conclusione != null) dao.concludi(attesa.conclusione) else dao.aggiorna(attesa.progresso())
            false
        } catch (_: SQLException) {
            attese.putIfAbsent(id, attesa) // se intanto è arrivato uno stato più nuovo, vale quello
            true
        }
    }

    private fun PartitaSalvata.conclusione(esito: Esito) =
        Conclusione(id, gioco, livello, formato, esito, tempo, aiuti, adesso())

    private fun PartitaSalvata.sudokuONull() = try { sudoku() } catch (_: PartitaIlleggibile) { null }

    companion object {
        /** Partite aperte per ogni gioco. */
        const val MASSIMO = 5
    }
}

/** Lancia [PartitaIlleggibile] se il testo è rovinato. */
fun PartitaSalvata.sudoku() = PartitaSudoku(Formato.leggiSchemaSudoku(schema), Formato.leggiStatoSudoku(stato))
