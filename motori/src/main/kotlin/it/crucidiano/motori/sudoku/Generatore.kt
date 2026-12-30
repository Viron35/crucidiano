package it.crucidiano.motori.sudoku

import it.crucidiano.motori.Livello
import kotlin.random.Random

/** Quante caselle date avere: è una scelta di aspetto, la difficoltà la decide il risolutore. */
private val DATE = mapOf(
    Livello.FACILE to 36..42,
    Livello.MEDIO to 30..35,
    Livello.DIFFICILE to 26..30,
    Livello.ESPERTO to 23..28,
)

/**
 * Crea uno schema che richiede davvero il [livello]: si risolve con le sue tecniche e non con quelle inferiori.
 * Con lo stesso [caso] nasce lo stesso schema. Restituisce `null` solo se [interrotto] diventa vero.
 */
fun generaSudoku(livello: Livello, caso: Random, interrotto: () -> Boolean = { false }): SchemaSudoku? {
    val quante = DATE.getValue(livello)
    while (true) {
        val soluzione = grigliaPiena(caso)
        val date = soluzione.copyOf()
        // Facile e Medio variano il numero di date; ai livelli alti si toglie tutto il possibile.
        val obiettivo = if (livello <= Livello.MEDIO) quante.random(caso) else quante.first
        var n = 81
        for (casella in (0..40).shuffled(caso)) {
            if (interrotto()) return null
            val coppia = setOf(casella, 80 - casella)
            if (n - coppia.size < obiettivo) continue
            coppia.forEach { date[it] = 0 }
            // Se si arriva in fondo con la logica, la soluzione è unica.
            if (Risolutore(date).run { prosegui(livello); risolto }) n -= coppia.size
            else coppia.forEach { date[it] = soluzione[it] }
        }
        if (n in quante && Risolutore.livello(date) == livello) {
            return SchemaSudoku(livello = livello, date = date.testo(), soluzione = soluzione.testo())
        }
    }
}

private fun grigliaPiena(caso: Random): IntArray {
    val griglia = IntArray(81)
    fun riempi(): Boolean {
        var scelta = -1
        var libere = emptyList<Int>()
        for (c in 0..80) if (griglia[c] == 0) {
            val possibili = (1..9).filter { d -> Tavola.vicine[c].none { griglia[it] == d } }
            if (scelta < 0 || possibili.size < libere.size) { scelta = c; libere = possibili }
        }
        if (scelta < 0) return true
        for (d in libere.shuffled(caso)) {
            griglia[scelta] = d
            if (riempi()) return true
        }
        griglia[scelta] = 0
        return false
    }
    // La prima riga a caso dà varietà e toglie lavoro alla ricerca.
    (1..9).shuffled(caso).forEachIndexed { i, d -> griglia[i] = d }
    riempi()
    return griglia
}

internal fun IntArray.testo() = joinToString("") { if (it == 0) "." else it.toString() }
internal fun String.griglia() = IntArray(81) { if (this[it] == '.') 0 else this[it].digitToInt() }
