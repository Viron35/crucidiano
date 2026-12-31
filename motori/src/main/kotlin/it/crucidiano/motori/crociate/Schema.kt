package it.crucidiano.motori.crociate

import it.crucidiano.motori.Livello
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient

/** In orizzontale o in verticale. */
enum class Verso(val nome: String) {
    O("Orizzontale"), V("Verticale");

    val altro get() = if (this == O) V else O

    /** La casella numero [posto] di una riga, se orizzontale, o di una colonna. */
    fun casella(lato: Int, fila: Int, posto: Int) = if (this == O) fila * lato + posto else posto * lato + fila
}

/** Una parola dello schema: comincia a riga [r] e colonna [c], dove si legge il numero [n]. */
@Serializable
data class Parola(
    val n: Int, val dir: Verso, val r: Int, val c: Int, val p: String,
    /** Di quante parole è fatta la risposta: BIG BEN sono 2. */
    val quante: Int,
    val def: String,
    /** Altre definizioni, per quando si chiede aiuto. */
    val altre: List<String> = emptyList(),
) {
    fun caselle(lato: Int) = p.indices.map { if (dir == Verso.O) r * lato + c + it else (r + it) * lato + c }
}

/** Lo schema non cambia mai dopo la creazione. Le [parole] sono prima le orizzontali e poi le verticali, per numero. */
@Serializable
data class SchemaCrociate(
    val v: Int = 1,
    val gioco: String = "crociate",
    val livello: Livello,
    val lato: Int,
    /** Le lettere, riga per riga, con [NERA] al posto delle caselle nere. */
    val griglia: String,
    val parole: List<Parola>,
) {
    /** Le caselle di ogni parola. */
    @Transient val caselle: List<List<Int>> = parole.map { it.caselle(lato) }
    /** Per ogni verso e ogni casella, la parola che ci passa. */
    @Transient private val passano: List<Map<Int, Int>> = Verso.entries.map { verso ->
        parole.indices.filter { parole[it].dir == verso }.flatMap { p -> caselle[p].map { it to p } }.toMap()
    }
    @Transient val bianche: List<Int> = griglia.indices.filter { griglia[it] != NERA }
    /** I numeri stampati nelle caselle in cui comincia una parola. */
    @Transient val numeri: Map<Int, Int> = parole.indices.associate { caselle[it].first() to parole[it].n }

    init {
        require(lato in MISURE && griglia.length == lato * lato && griglia.all { it in 'A'..'Z' || it == NERA }) { "Griglia non valida" }
        val attese = numera(lato, spazi(lato) { griglia[it] == NERA })
        require(parole.map { Triple(it.n, it.dir, it.r * lato + it.c) } == attese.map { (n, s) -> Triple(n, s.verso, s.caselle.first()) }) { "Parole non valide" }
        attese.zip(parole) { (_, spazio), parola -> require(spazio.caselle.map { griglia[it] }.joinToString("") == parola.p) { "Fuori posto: ${parola.p}" } }
        require(bianche.all { c -> Verso.entries.any { parola(c, it) != null } }) { "Una casella non è in nessuna parola" }
    }

    fun parola(casella: Int, verso: Verso): Int? = passano[verso.ordinal][casella]

    companion object {
        const val NERA = '#'
        val MISURE = listOf(9, 11, 13)
    }
}

/** Dà un numero a ogni spazio: conta le caselle in cui ne comincia almeno uno, in ordine di lettura. */
internal fun numera(lato: Int, spazi: List<Spazio>): List<Pair<Int, Spazio>> {
    val inizi = spazi.map { it.caselle.first() }.distinct().sorted()
    return spazi.map { inizi.indexOf(it.caselle.first()) + 1 to it }
}
