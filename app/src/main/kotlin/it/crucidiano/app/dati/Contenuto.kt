package it.crucidiano.app.dati

import kotlinx.serialization.Serializable

/** Tutto ciò che si porta in un file, per conservarlo o passarlo a un altro dispositivo. */
@Serializable
data class Contenuto(
    val partite: List<PartitaSalvata> = emptyList(), val conclusioni: List<Conclusione> = emptyList(),
    val segnalazioni: List<Segnalazione> = emptyList(),
) {
    val finite get() = conclusioni.count { it.esito == Esito.FINITA }
}

sealed interface Importazione {
    /** Quante partite aperte nuove o più avanti, quante finite e quante definizioni segnalate non c'erano. */
    data class Riuscita(val aperte: Int, val finite: Int, val segnalate: Int) : Importazione
    /** Le partite aperte dei giochi che ne avrebbero troppe, dall'ultima giocata. Di queste, [qui] ci sono già. */
    data class Troppe(val partite: List<PartitaSalvata>, val qui: Set<String>) : Importazione
    data object Fallita : Importazione
}

/**
 * Le regole di unione della specifica, punto 7. Una partita ha lo stesso id su tutti i dispositivi. L'esito non dipende da
 * quale dei due importa: scambiandosi i file, alla fine hanno le stesse partite.
 */
fun Contenuto.unisci(altro: Contenuto): Contenuto {
    val aperte = (partite + altro.partite).groupBy { it.id }
    val concluse = (conclusioni + altro.conclusioni).groupBy { it.id }
    val restano = mutableListOf<PartitaSalvata>()
    val chiudono = mutableListOf<Conclusione>()
    for (id in aperte.keys + concluse.keys) {
        val aperta = aperte[id]?.maxBy { it.aggiornata }
        val (finite, chiuse) = concluse[id].orEmpty().partition { it.esito == Esito.FINITA }
        // Finita su tutti e due conta una volta: vale la prima, meglio se si può rivedere.
        val finita = finite.minWithOrNull(compareBy({ it.stato == null }, { it.quando }))
        val chiusa = chiuse.maxByOrNull { it.quando }
        when {
            finita != null -> chiudono += finita
            aperta != null && (chiusa == null || aperta.aggiornata > chiusa.quando) -> restano += aperta
            chiusa != null -> chiudono += chiusa
        }
    }
    return Contenuto(restano, chiudono, (segnalazioni + altro.segnalazioni).distinctBy { it.risposta to it.definizione })
}
