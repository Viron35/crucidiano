package it.crucidiano.motori.sudoku

import it.crucidiano.motori.Livello
import kotlinx.serialization.Serializable

/** Lo schema non cambia mai dopo la creazione. */
@Serializable
data class SchemaSudoku(
    val v: Int = 1,
    val gioco: String = "sudoku",
    val livello: Livello,
    val date: String,
    val soluzione: String,
) {
    init {
        require(date.length == 81 && date.all { it in '1'..'9' || it == '.' }) { "Caselle date non valide" }
        require(soluzione.length == 81 && soluzione.all { it in '1'..'9' }) { "Soluzione non valida" }
        require(date.indices.all { date[it] == '.' || date[it] == soluzione[it] }) { "Date e soluzione non coincidono" }
    }

    fun data(casella: Int) = if (date[casella] == '.') 0 else date[casella].digitToInt()
    fun giusta(casella: Int) = soluzione[casella].digitToInt()
}

/** Una casella cambiata da una mossa: contenuto di prima e di dopo. */
@Serializable
data class Modifica(val c: Int, val da: Int, val a: Int)

/**
 * Tutto ciò che il giocatore ha fatto. Il contenuto di una casella è un numero solo:
 * la cifra a penna nei 4 bit bassi, le note in quelli sopra. Vedi [cifra] e [note].
 */
@Serializable
data class StatoSudoku(
    val v: Int = 1,
    val caselle: List<Int> = List(81) { 0 },
    val selezione: Int? = null,
    val matita: Boolean = false,
    val annulla: List<List<Modifica>> = emptyList(),
    val ripeti: List<List<Modifica>> = emptyList(),
) {
    init {
        require(caselle.size == 81) { "Stato non valido" }
    }
}

sealed interface Mossa {
    data class Seleziona(val casella: Int) : Mossa
    data class Cifra(val cifra: Int) : Mossa
    data object Cancella : Mossa
    data object CambiaMatita : Mossa
    data object RiempiNote : Mossa
    data object Annulla : Mossa
    data object Ripeti : Mossa
}

/** Schema e stato insieme: è ciò che si vede sullo schermo. */
data class PartitaSudoku(val schema: SchemaSudoku, val stato: StatoSudoku = StatoSudoku()) {
    /** La cifra visibile, data o scritta a penna; 0 se non c'è. */
    fun cifra(casella: Int) = schema.data(casella).takeIf { it != 0 } ?: (stato.caselle[casella] and 15)
    fun note(casella: Int): List<Int> = (stato.caselle[casella] shr 4).cifre()
    fun data(casella: Int) = schema.data(casella) != 0

    val vuote: Int get() = (0..80).count { cifra(it) == 0 }
    val risolta: Boolean get() = (0..80).all { cifra(it) == schema.giusta(it) }

    /** Quanta parte delle caselle da riempire è stata riempita, da 0 a 100. */
    val percentuale: Int
        get() {
            val daRiempire = schema.date.count { it == '.' }
            return (daRiempire - vuote) * 100 / daRiempire
        }

    /** Quante volte la cifra deve ancora comparire. */
    fun mancanti(cifra: Int) = (9 - (0..80).count { cifra(it) == cifra }).coerceAtLeast(0)

    /** Le caselle con la stessa cifra di un'altra in riga, colonna o riquadro. */
    val conflitti: Set<Int>
        get() = (0..80).filterTo(mutableSetOf()) { c ->
            cifra(c) != 0 && Tavola.vicine[c].any { cifra(it) == cifra(c) }
        }

    fun applica(mossa: Mossa): PartitaSudoku = copy(
        stato = when (mossa) {
            is Mossa.Seleziona -> stato.copy(selezione = mossa.casella)
            Mossa.CambiaMatita -> stato.copy(matita = !stato.matita)
            is Mossa.Cifra -> modifica(if (stato.matita) segna(mossa.cifra) else scrivi(mossa.cifra))
            Mossa.Cancella -> modifica(cancella())
            Mossa.RiempiNote -> modifica(riempiNote())
            Mossa.Annulla -> stato.annulla.lastOrNull()?.let { ultima ->
                stato.copy(
                    caselle = stato.caselle.con(ultima) { it.da },
                    annulla = stato.annulla.dropLast(1), ripeti = stato.ripeti.plusElement(ultima),
                )
            } ?: stato
            Mossa.Ripeti -> stato.ripeti.lastOrNull()?.let { ultima ->
                stato.copy(
                    caselle = stato.caselle.con(ultima) { it.a },
                    annulla = stato.annulla.plusElement(ultima), ripeti = stato.ripeti.dropLast(1),
                )
            } ?: stato
        },
    )

    private val modificabile get() = stato.selezione?.takeIf { !data(it) }

    /** A penna: sostituisce ciò che c'è e toglie la stessa nota da riga, colonna e riquadro. */
    private fun scrivi(cifra: Int): List<Modifica> {
        val casella = modificabile ?: return emptyList()
        val nota = bit(cifra) shl 4
        return listOf(Modifica(casella, stato.caselle[casella], cifra)) +
            Tavola.vicine[casella].map { Modifica(it, stato.caselle[it], stato.caselle[it] and nota.inv()) }
    }

    /** A matita: mette o toglie una nota. Una cifra a penna va prima cancellata. */
    private fun segna(cifra: Int): List<Modifica> {
        val casella = modificabile?.takeIf { cifra(it) == 0 } ?: return emptyList()
        val prima = stato.caselle[casella]
        return listOf(Modifica(casella, prima, prima xor (bit(cifra) shl 4)))
    }

    private fun cancella() = modificabile?.let { listOf(Modifica(it, stato.caselle[it], 0)) }.orEmpty()

    private fun riempiNote() = (0..80).filter { cifra(it) == 0 }.map { c ->
        val escluse = Tavola.vicine[c].fold(0) { m, v -> if (cifra(v) == 0) m else m or bit(cifra(v)) }
        Modifica(c, stato.caselle[c], (escluse.inv() and 0b111111111) shl 4)
    }

    private fun modifica(modifiche: List<Modifica>): StatoSudoku {
        val vere = modifiche.filter { it.da != it.a }
        if (vere.isEmpty()) return stato
        return stato.copy(
            caselle = stato.caselle.con(vere) { it.a }, annulla = stato.annulla.plusElement(vere), ripeti = emptyList(),
        )
    }
}

private inline fun List<Int>.con(modifiche: List<Modifica>, valore: (Modifica) -> Int): List<Int> =
    toMutableList().also { nuove -> modifiche.forEach { nuove[it.c] = valore(it) } }
