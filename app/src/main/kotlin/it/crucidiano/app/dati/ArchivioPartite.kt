package it.crucidiano.app.dati

import android.database.SQLException
import it.crucidiano.motori.Formato
import it.crucidiano.motori.Gioco
import it.crucidiano.motori.Livello
import it.crucidiano.motori.Partita
import it.crucidiano.motori.PartitaIlleggibile
import it.crucidiano.motori.crociate.PartitaCrociate
import it.crucidiano.motori.crucipuzzle.PartitaCrucipuzzle
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

/** Una partita da mostrare negli elenchi. [partita] è `null` se il salvataggio non si legge. */
data class PartitaAperta(
    val id: String, val gioco: Gioco, val livello: Livello, val percentuale: Int, val partita: Partita?,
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
    private class Attesa(val progresso: () -> Progresso, val conclusione: (() -> Conclusione)? = null)

    private val attese = ConcurrentHashMap<String, Attesa>()
    private val turno = Mutex()
    private val _fallito = MutableStateFlow(false)

    /** Vero se l'ultimo salvataggio non è riuscito, per esempio a memoria piena. */
    val fallito: StateFlow<Boolean> = _fallito.asStateFlow()

    val aperte: Flow<List<PartitaAperta>> = dao.aperte()
        .map { salvate -> salvate.map { PartitaAperta(it.id, it.gioco, it.livello, it.percentuale, it.partitaONull()) } }
        .flowOn(Dispatchers.Default)

    suspend fun crea(partita: Partita): Creazione {
        val ora = adesso()
        val nuova = PartitaSalvata(
            id = UUID.randomUUID().toString(), gioco = partita.gioco, livello = partita.livello,
            formato = partita.lato?.toString(), tema = partita.tema,
            schema = partita.schemaInTesto(), stato = partita.statoInTesto(),
            creata = ora, aggiornata = ora,
        )
        return try {
            val uscite = (partita as? PartitaCrociate)?.schema?.parole.orEmpty().map { Uscita(it.p, it.def, nuova.id) }
            if (dao.crea(nuova, MASSIMO, uscite, RICORDATE)) Creazione.Riuscita(nuova.id) else Creazione.Troppe
        } catch (_: SQLException) {
            Creazione.Fallita
        }
    }

    /** Per ogni risposta, le definizioni uscite negli ultimi cruciverba. */
    suspend fun definizioniRecenti(): Map<String, List<String>> = dao.uscite().groupBy({ it.risposta }, { it.definizione })

    /** Le definizioni segnalate, dall'ultima. */
    val segnalazioni: Flow<List<Segnalazione>> = dao.segnalazioni()

    /** Per ogni risposta, le definizioni che non devono più uscire. */
    suspend fun definizioniSegnalate(): Map<String, Set<String>> =
        segnalazioni.first().groupBy({ it.risposta }, { it.definizione }).mapValues { it.value.toSet() }

    fun segnala(risposta: String, definizione: String) = prova { dao.segnala(listOf(Segnalazione(risposta, definizione, adesso()))) }
    fun riammetti(segnalazione: Segnalazione) = prova { dao.riammetti(segnalazione) }

    private fun prova(scrittura: suspend () -> Unit) {
        ambito.launch { try { scrittura() } catch (_: SQLException) { _fallito.value = true } }
    }

    /** Le partite finite, dall'ultima. */
    val finite: Flow<List<Finita>> = dao.finite()
    val statistiche: Flow<List<Riepilogo>> = dao.riepiloghi()

    /** Una partita finita com'era alla fine, da rivedere. `null` se non si legge. */
    suspend fun rivedi(id: String): Partita? {
        val finita = dao.conclusione(id)
        val schema = finita?.schema ?: return null
        val stato = finita.stato ?: return null
        return withContext(Dispatchers.Default) { try { Formato.leggi(finita.gioco, schema, stato) } catch (_: PartitaIlleggibile) { null } }
    }

    /** Tutto ciò che va in un file, anche l'ultima mossa. */
    suspend fun esporta(): Contenuto {
        attese.keys.forEach { scrivi(it) }
        return turno.withLock { contenuto() }
    }

    /**
     * Unisce le partite di un [file] a quelle di qui, tutte insieme o nessuna. Se per un gioco le aperte diventano più di
     * [MASSIMO] non cambia nulla finché non si dice quali tenere: le altre, se sono di qui, si chiudono.
     */
    suspend fun importa(file: Contenuto, tenute: Set<String>? = null): Importazione {
        attese.keys.forEach { scrivi(it) }
        return turno.withLock {
            try {
                val qui = contenuto()
                val unito = qui.unisci(file)
                val troppe = unito.partite.groupBy { it.gioco }.values.filter { it.size > MASSIMO }
                if (tenute == null && troppe.isNotEmpty() || troppe.any { p -> p.count { it.id in tenute.orEmpty() } > MASSIMO }) {
                    return@withLock Importazione.Troppe(troppe.flatten().sortedByDescending { it.aggiornata }, qui.partite.mapTo(HashSet()) { it.id })
                }
                val lasciate = troppe.flatten().filter { it.id !in tenute.orEmpty() }.toSet()
                val dopo = unito.copy(
                    partite = unito.partite.filter { it !in lasciate },
                    conclusioni = unito.conclusioni + qui.partite.filter { p -> lasciate.any { it.id == p.id } }.map { it.conclusione(Esito.CHIUSA) },
                )
                dao.sostituisci(qui, dopo)
                Importazione.Riuscita(
                    aperte = dopo.partite.count { it !in qui.partite }, finite = dopo.finite - qui.finite,
                    segnalate = dopo.segnalazioni.size - qui.segnalazioni.size,
                )
            } catch (_: SQLException) {
                Importazione.Fallita
            }
        }
    }

    private suspend fun contenuto() = Contenuto(dao.tutte(), dao.conclusioni(), dao.segnalazioni().first())

    fun salva(id: String, partita: Partita, tempo: Long) = metti(id, Attesa(progresso(id, partita, tempo)))

    /** Di una partita finita restano anche lo schema e lo stato, per rivederla. */
    fun concludi(salvata: PartitaSalvata, partita: Partita, tempo: Long, esito: Esito) {
        val crucipuzzle = partita as? PartitaCrucipuzzle
        val estremo = crucipuzzle?.takeIf { it.senzaElenco }
        val conclusione = salvata.conclusione(esito).copy(
            tempo = tempo, aiuti = partita.aiuti, fuori = crucipuzzle?.stato?.fuori.orEmpty().size,
            trovate = estremo?.stato?.trovate?.size, parole = estremo?.schema?.parole?.size,
        )
        metti(salvata.id, Attesa(progresso(salvata.id, partita, tempo)) {
            if (esito == Esito.FINITA) conclusione.copy(schema = salvata.schema, stato = partita.statoInTesto()) else conclusione
        })
    }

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
    private fun progresso(id: String, partita: Partita, tempo: Long): () -> Progresso {
        val quando = adesso()
        return { Progresso(id, partita.statoInTesto(), partita.percentuale, tempo, partita.aiuti, quando) }
    }

    private fun metti(id: String, attesa: Attesa) {
        // Una conclusione in coda non si sostituisce: la partita finita tornerebbe aperta.
        attese.merge(id, attesa) { prima, dopo -> if (prima.conclusione != null) prima else dopo }
        ambito.launch { scrivi(id) }
    }

    private suspend fun scrivi(id: String) = turno.withLock {
        val attesa = attese.remove(id) ?: return@withLock
        _fallito.value = try {
            if (attesa.conclusione != null) dao.concludi(attesa.conclusione()) else dao.aggiorna(attesa.progresso())
            false
        } catch (_: SQLException) {
            attese.putIfAbsent(id, attesa) // se intanto è arrivato uno stato più nuovo, vale quello
            true
        }
    }

    private fun PartitaSalvata.conclusione(esito: Esito) =
        Conclusione(id, gioco, livello, formato, esito, tempo, aiuti, adesso(), tema)

    private fun PartitaSalvata.partitaONull() = try { partita() } catch (_: PartitaIlleggibile) { null }

    companion object {
        /** Partite aperte per ogni gioco. */
        const val MASSIMO = 5
        /** Per quanti cruciverba una definizione non si ripete, se ce ne sono altre. */
        const val RICORDATE = 20
    }
}

/** Lancia [PartitaIlleggibile] se il testo è rovinato. */
fun PartitaSalvata.partita(): Partita = Formato.leggi(gioco, schema, stato)
