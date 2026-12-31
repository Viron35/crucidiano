package it.crucidiano.motori.crociate

import kotlin.math.exp
import kotlin.math.ln
import kotlin.random.Random

/**
 * Dispone le caselle nere: simmetriche rispetto al centro, senza blocchi 2×2, con le bianche tutte collegate e ognuna
 * in almeno una parola. Parte da una griglia bianca e cambia una coppia di caselle per volta, accettando sempre meno i
 * passi indietro, finché il disegno rispetta tutte le quote.
 */
internal class Disegno(private val lato: Int, lessico: Lessico, private val caso: Random) {
    private val totale = lato * lato
    private val nera = BooleanArray(totale)
    /** Quante parole esistono per ogni lunghezza, in logaritmo. */
    private val abbondanza = List(lato + 1) { ln(lessico[it].risposte.size + 0.01) }
    private val inOrizzontale = BooleanArray(totale)

    /** Le caselle nere, o `null` se non trova un disegno abbastanza bello. */
    fun prova(): BooleanArray? {
        var costo = costo()
        repeat(PASSI) { passo ->
            if (costo == 0.0) return nera
            val casella = caso.nextInt(totale)
            scambia(casella)
            val nuovo = if (nera[casella] && (blocco(casella) || !collegate())) VIETATO else costo()
            val pazienza = 6.0 * (1 - passo.toDouble() / PASSI) + 0.3
            if (nuovo <= costo || caso.nextDouble() < exp((costo - nuovo) / pazienza)) costo = nuovo else scambia(casella)
        }
        return null
    }

    private fun scambia(casella: Int) {
        val opposta = totale - 1 - casella
        nera[casella] = !nera[casella]
        if (opposta != casella) nera[opposta] = !nera[opposta]
    }

    /** Quanto manca alle quote: zero quando sono tutte rispettate. */
    private fun costo(): Double {
        var parole = 0
        var corte = 0
        var sole = 0
        var incroci = 0
        var facilita = 0.0
        for (verso in Verso.entries) for (fila in 0 until lato) {
            var lunga = 0
            for (posto in 0..lato) {
                if (posto < lato && !nera[verso.casella(lato, fila, posto)]) { lunga++; continue }
                if (lunga >= 2) { parole++; facilita += abbondanza[lunga] }
                if (lunga == 2) corte++
                if (lunga == 1) sole++
                for (p in posto - lunga until posto) {
                    val casella = verso.casella(lato, fila, p)
                    if (verso == Verso.O) inOrizzontale[casella] = lunga >= 2
                    else if (inOrizzontale[casella]) { if (lunga >= 2) incroci++ }
                    else if (lunga < 2) return VIETATO
                }
                lunga = 0
            }
        }
        val nere = nera.count { it }
        fun oltre(quante: Int, su: Int, quota: Double) = (quante.toDouble() / su - quota).coerceAtLeast(0.0)
        return 300 * oltre(nere, totale, NERE) + 150 * oltre(corte, parole, CORTE) + 150 * oltre(sole, totale - nere, SOLE) +
            (FACILITA * lato - facilita + INCROCIO * incroci).coerceAtLeast(0.0)
    }

    /** Vero se la casella fa parte di un quadrato 2×2 tutto nero. */
    private fun blocco(casella: Int): Boolean = listOf(0, 1, lato, lato + 1).any { spostamento ->
        val angolo = casella - spostamento
        angolo >= 0 && angolo % lato < lato - 1 && angolo / lato < lato - 1 &&
            nera[angolo] && nera[angolo + 1] && nera[angolo + lato] && nera[angolo + lato + 1]
    }

    private fun collegate(): Boolean {
        val viste = nera.copyOf()
        val coda = ArrayDeque<Int>()
        fun vai(casella: Int) { if (!viste[casella]) { viste[casella] = true; coda += casella } }
        vai(viste.indexOf(false))
        while (coda.isNotEmpty()) {
            val c = coda.removeLast()
            if (c % lato > 0) vai(c - 1)
            if (c % lato < lato - 1) vai(c + 1)
            if (c >= lato) vai(c - lato)
            if (c < totale - lato) vai(c + lato)
        }
        return viste.all { it }
    }

    private companion object {
        const val PASSI = 6000
        const val VIETATO = 1e9

        // Le quote, misurate in docs/research/parole-crociate.md, punto 8.
        /** Caselle nere, sul totale. */
        const val NERE = 0.18
        /** Parole di 2 lettere, sul totale delle parole. */
        const val CORTE = 0.125
        /** Caselle bianche in una parola sola, sul totale delle bianche. */
        const val SOLE = 0.08
        /**
         * Quanto deve essere facile da riempire, per ogni casella di lato. È il logaritmo del numero di soluzioni
         * attese: tante quante sono le combinazioni di parole, per la probabilità che gli incroci coincidano.
         */
        const val FACILITA = 5.5
        /** Due lettere a caso dell'italiano sono uguali circa 7 volte e mezza su 100. */
        val INCROCIO = -ln(0.075)
    }
}
