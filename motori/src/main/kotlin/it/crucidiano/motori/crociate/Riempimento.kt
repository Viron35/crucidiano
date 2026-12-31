package it.crucidiano.motori.crociate

import kotlin.math.ln
import kotlin.random.Random

/** Uno spazio da riempire, con le sue [caselle] in ordine. */
internal class Spazio(val verso: Verso, val caselle: List<Int>)

/** Tutte le sequenze di almeno due bianche: prima le orizzontali e poi le verticali, in ordine di lettura. */
internal fun spazi(lato: Int, nera: (Int) -> Boolean): List<Spazio> = Verso.entries.flatMap { verso ->
    (0 until lato).flatMap { fila ->
        val spazi = mutableListOf(mutableListOf<Int>())
        for (posto in 0 until lato) {
            val casella = verso.casella(lato, fila, posto)
            if (nera(casella)) spazi += mutableListOf<Int>() else spazi.last() += casella
        }
        spazi.filter { it.size >= 2 }.map { Spazio(verso, it) }
    }.sortedBy { it.caselle.first() }
}

/**
 * Riempie un disegno. Ogni volta sceglie lo spazio con meno parole possibili, ci mette una di quelle che lasciano più
 * scelta agli incroci e toglie subito dagli altri spazi ciò che non va più bene; se uno resta senza parole torna indietro.
 */
internal class Riempimento(
    lessico: Lessico, private val spazi: List<Spazio>, private val rareAmmesse: Int, private val caso: Random,
    /** Quanto è gradita una risposta: zero di solito, meno se è uscita da poco. */
    private val gradimento: (Risposta) -> Double,
) {
    /** La casella numero [posto] dello spazio [spazio]. */
    private class Incrocio(val spazio: Int, val posto: Int)

    private val gruppi = spazi.map { lessico[it.caselle.size] }
    /** Per ogni casella di ogni spazio, dove si trova nello spazio che la attraversa. */
    private val incroci: List<List<Incrocio?>> = Verso.entries.map { verso ->
        spazi.indices.filter { spazi[it].verso == verso }
            .flatMap { s -> spazi[s].caselle.mapIndexed { i, casella -> casella to Incrocio(s, i) } }.toMap()
    }.let { per -> spazi.map { spazio -> spazio.caselle.map { per[spazio.verso.altro.ordinal][it] } } }

    /** Le risposte ancora possibili in ogni spazio, e quante sono. Gli insiemi non si modificano: si sostituiscono. */
    private var possibili = Array(spazi.size) { gruppi[it].tutte }
    private var quante = IntArray(spazi.size) { gruppi[it].risposte.size }
    private val messa = arrayOfNulls<Int>(spazi.size)
    /** Uno spazio che ha già fatto tornare indietro viene riempito prima. */
    private val intoppi = IntArray(spazi.size) { 1 }
    private var prove = 0

    /** Una risposta per ogni spazio, o `null` se non ci riesce in fretta. */
    fun prova(): List<Risposta>? =
        if (quante.all { it > 0 } && propaga(spazi.indices.toList()) && riempi(rareAmmesse)) messa.mapIndexed { s, i -> gruppi[s].risposte[i!!] }
        else null

    private fun riempi(rare: Int): Boolean {
        val s = spazi.indices.filter { messa[it] == null }.minByOrNull { quante[it].toDouble() / intoppi[it] } ?: return true
        val primaPossibili = possibili
        val primaQuante = quante
        for (risposta in migliori(s)) {
            if (++prove > PROVE) break
            possibili = primaPossibili.copyOf()
            quante = primaQuante.copyOf()
            messa[s] = risposta
            val rara = gruppi[s].risposte[risposta].rara
            if (metti(s, risposta, rara, rare) && riempi(if (rara) rare - 1 else rare)) return true
        }
        messa[s] = null
        possibili = primaPossibili
        quante = primaQuante
        intoppi[s]++
        return false
    }

    /** Le risposte da provare in uno spazio: quelle che lasciano più scelta agli incroci, con un po' di caso. */
    private fun migliori(s: Int): List<Int> {
        val scelta = incroci[s].map { incrocio ->
            incrocio?.takeIf { messa[it.spazio] == null }
                ?.let { t -> DoubleArray(26) { l -> ln(inComune(possibili[t.spazio], gruppi[t.spazio].con[t.posto][l]) + 0.01) } }
        }
        return elementi(possibili[s]).map { i ->
            val risposta = gruppi[s].risposte[i]
            var voto = gradimento(risposta) + 4 * caso.nextDouble()
            for (k in scelta.indices) scelta[k]?.let { voto += it[risposta.lettere[k] - 'A'] }
            voto to i
        }.sortedByDescending { it.first }.take(TENTATIVI).map { it.second }
    }

    /** Scrive una risposta e toglie dagli altri spazi quelle che non possono più starci. */
    private fun metti(s: Int, risposta: Int, rara: Boolean, rare: Int): Boolean {
        restringi(s, LongArray(possibili[s].size).also { it[risposta / 64] = 1L shl risposta % 64 })
        val cambiati = mutableListOf(s)
        for (t in spazi.indices) if (messa[t] == null) {
            val nuove = possibili[t].copyOf()
            if (gruppi[t] === gruppi[s]) for (i in gruppi[s].simili(risposta)) nuove[i / 64] = nuove[i / 64] and (1L shl i % 64).inv()
            // Due parole rare non si incrociano: resterebbe una casella impossibile da indovinare.
            if (rara && (rare == 1 || incroci[s].any { it?.spazio == t })) togli(nuove, gruppi[t].rare)
            if (restringi(t, nuove)) cambiati += t
        }
        return cambiati.all { quante[it] > 0 } && propaga(cambiati)
    }

    /** Toglie le risposte rimaste senza un incrocio possibile. Falso se uno spazio resta vuoto. */
    private fun propaga(cambiati: List<Int>): Boolean {
        val coda = cambiati.toCollection(LinkedHashSet())
        while (coda.isNotEmpty()) {
            val s = coda.first().also { coda -= it }
            incroci[s].forEachIndexed { posto, incrocio ->
                val t = incrocio?.spazio?.takeIf { messa[it] == null } ?: return@forEachIndexed
                val nuove = possibili[t].copyOf()
                for (l in 0 until 26) if (!siToccano(possibili[s], gruppi[s].con[posto][l])) togli(nuove, gruppi[t].con[incrocio.posto][l])
                if (restringi(t, nuove)) coda += t
                if (quante[t] == 0) { intoppi[t]++; return false }
            }
        }
        return true
    }

    /** Vero se le risposte possibili sono diminuite. */
    private fun restringi(s: Int, nuove: LongArray): Boolean {
        val n = nuove.sumOf { it.countOneBits() }
        if (n == quante[s]) return false
        possibili[s] = nuove
        quante[s] = n
        return true
    }

    private fun togli(da: LongArray, cosa: LongArray) { for (i in da.indices) da[i] = da[i] and cosa[i].inv() }
    private fun siToccano(a: LongArray, b: LongArray): Boolean = a.indices.any { a[it] and b[it] != 0L }
    private fun inComune(a: LongArray, b: LongArray): Int = a.indices.sumOf { (a[it] and b[it]).countOneBits() }
    private fun elementi(insieme: LongArray): List<Int> = buildList {
        insieme.forEachIndexed { i, blocco ->
            var bit = blocco
            while (bit != 0L) { add(i * 64 + bit.countTrailingZeroBits()); bit = bit and (bit - 1) }
        }
    }

    private companion object {
        /** Quante parole si provano in uno spazio prima di tornare indietro, e in tutto prima di cambiare disegno. */
        const val TENTATIVI = 8
        const val PROVE = 600
    }
}
