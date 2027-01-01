package it.crucidiano.motori.crociate

import it.crucidiano.motori.Voce

/** Una risposta con tutte le sue voci: ROSE è il plurale di rosa, ma anche il vino. Vale la notorietà più alta. */
internal class Risposta(val lettere: String, val voci: List<Voce>) {
    val rara = voci.all { it.notorieta == 3 }
    val notaATutti = voci.any { it.notorieta == 1 }
}

/** Le risposte di una stessa lunghezza. Un insieme di risposte è una sequenza di bit, uno per ognuna. */
internal class Gruppo(val risposte: List<Risposta>) {
    val tutte = insieme { true }
    val rare = insieme { it.rara }
    /** Per posizione e lettera, le risposte che lì hanno quella lettera. */
    val con: List<List<LongArray>> = List(risposte.firstOrNull()?.lettere?.length ?: 0) { List(26) { LongArray(tutte.size) } }
        .also { con ->
            // Un giro solo: con sessantamila parole, guardarle tutte per ogni lettera si farebbe sentire.
            risposte.forEachIndexed { i, r -> r.lettere.forEachIndexed { posto, l -> con[posto][l - 'A'].let { it[i / 64] = it[i / 64] or (1L shl i % 64) } } }
        }
    private val perRadice = risposte.indices.groupBy { radice(it) }

    /** Le risposte che non possono stare con questa: lei stessa e, da 4 lettere in su, quelle uguali tranne l'ultima. */
    fun simili(risposta: Int): List<Int> = perRadice.getValue(radice(risposta))

    private fun radice(risposta: Int) = risposte[risposta].lettere.let { if (it.length >= 4) it.dropLast(1) else it }

    private fun insieme(condizione: (Risposta) -> Boolean) = LongArray((risposte.size + 63) / 64).also { bit ->
        risposte.forEachIndexed { i, r -> if (condizione(r)) bit[i / 64] = bit[i / 64] or (1L shl i % 64) }
    }
}

/** Le risposte divise per lunghezza, fino a [massima]. */
internal class Lessico(risposte: List<Risposta>, massima: Int) {
    private val gruppi = risposte.groupBy { it.lettere.length }.let { per -> List(massima + 1) { Gruppo(per[it].orEmpty()) } }

    operator fun get(lunghezza: Int) = gruppi[lunghezza]
}
