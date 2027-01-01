package it.crucidiano.strumenti

import it.crucidiano.motori.Livello
import it.crucidiano.motori.crociate.SchemaCrociate
import it.crucidiano.motori.crociate.Verso
import it.crucidiano.motori.crociate.generaCrociate
import it.crucidiano.motori.lettere
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.stream.IntStream
import kotlin.random.Random

class CrociateTest {
    private val voci = contenuti.voci
    private val perRisposta = voci.groupBy { it.risposta }
    private val rare = perRisposta.filterValues { v -> v.all { it.notorieta == 3 } }.keys

    private fun genera(lato: Int, livello: Livello, seme: Int, recenti: Map<String, List<String>> = emptyMap(), segnalate: Map<String, Set<String>> = emptyMap()): SchemaCrociate {
        var giri = 0
        return generaCrociate(voci, lato, livello, Random(seme), recenti, segnalate) { ++giri > 400 }
            ?: throw AssertionError("Non riesce: $lato $livello, seme $seme")
    }

    /** Criteri W1 e W2, controllati senza usare il codice del generatore. */
    @Test
    fun centoSchemiPerFormatoELivelloSonoCorretti() {
        val quote = mutableListOf<String>()
        for (lato in listOf(9, 11, 13)) for (livello in listOf(Livello.FACILE, Livello.MEDIO, Livello.DIFFICILE)) {
            val schemi = arrayOfNulls<SchemaCrociate>(100)
            IntStream.range(0, 100).parallel().forEach { seme -> schemi[seme] = genera(lato, livello, seme).also { controlla(it, "$lato $livello, seme $seme") } }
            val parole = schemi.flatMap { it!!.parole }
            val corte = parole.count { it.p.length == 2 } * 100.0 / parole.size
            assertTrue("$lato $livello: $corte% di 2 lettere", corte <= 12.5) // W3
            assertEquals("cento schemi diversi", 100, schemi.map { it!!.griglia }.toSet().size)
            quote += "$lato $livello $corte"
        }
        println(quote.joinToString("\n"))
    }

    private fun controlla(s: SchemaCrociate, dove: String) {
        val n = s.lato
        val righe = s.griglia.chunked(n)
        assertEquals(dove, n, righe.size)
        fun nera(r: Int, c: Int) = righe[r][c] == '#'
        val caselle = (0 until n).flatMap { r -> (0 until n).map { c -> r to c } }
        val nere = caselle.count { (r, c) -> nera(r, c) }
        assertTrue("$dove: $nere nere", nere * 100 <= 22 * n * n)
        for ((r, c) in caselle) {
            assertEquals("$dove: simmetria in $r,$c", nera(r, c), nera(n - 1 - r, n - 1 - c))
            if (r < n - 1 && c < n - 1) assertTrue("$dove: blocco nero in $r,$c", !(nera(r, c) && nera(r + 1, c) && nera(r, c + 1) && nera(r + 1, c + 1)))
        }
        // Tutte le bianche si raggiungono da una qualsiasi.
        val raggiunte = mutableSetOf(caselle.first { (r, c) -> !nera(r, c) })
        val coda = ArrayDeque(raggiunte)
        while (coda.isNotEmpty()) {
            val (r, c) = coda.removeFirst()
            for (v in listOf(r - 1 to c, r + 1 to c, r to c - 1, r to c + 1)) {
                if (v.first in 0 until n && v.second in 0 until n && !nera(v.first, v.second) && raggiunte.add(v)) coda += v
            }
        }
        assertEquals("$dove: collegate", n * n - nere, raggiunte.size)
        // Le sequenze che si leggono sono proprio le parole dichiarate, e sono tutte nell'archivio.
        val colonne = (0 until n).map { c -> righe.map { it[c] }.joinToString("") }
        val lette = listOf(Verso.O to righe, Verso.V to colonne).flatMap { (verso, linee) ->
            linee.flatMapIndexed { i, linea -> Regex("[A-Z]{2,}").findAll(linea).map { Triple(verso, if (verso == Verso.O) i to it.range.first else it.range.first to i, it.value) } }
        }
        assertEquals(dove, lette.toSet(), s.parole.map { Triple(it.dir, it.r to it.c, it.p) }.toSet())
        assertTrue("$dove: ogni bianca in una parola", caselle.all { (r, c) -> nera(r, c) || s.parole.any { r * n + c in it.caselle(n) } })
        val risposte = s.parole.map { it.p }
        assertEquals("$dove: parole ripetute", risposte.size, risposte.toSet().size)
        assertEquals("$dove: GATTO e GATTI", risposte.count { it.length >= 4 }, risposte.filter { it.length >= 4 }.map { it.dropLast(1) + it.length }.toSet().size)
        assertTrue("$dove: di 2 lettere", risposte.count { it.length == 2 } * 100 <= 20 * risposte.size)
        // Numerazione e definizioni.
        val inizi = s.parole.map { it.r * n + it.c }.distinct().sorted()
        for (p in s.parole) {
            val voce = perRisposta[p.p]?.firstOrNull { v -> v.definizioni.values.any { p.def in it } } ?: throw AssertionError("$dove: ${p.p}, ${p.def}")
            assertEquals("$dove: ${p.p}", inizi.indexOf(p.r * n + p.c) + 1, p.n)
            assertEquals("$dove: ${p.p}", voce.testo.count { it == ' ' || it == '-' } + 1, p.quante)
            assertTrue("$dove: ${p.p}", p.def !in p.altre && p.altre.all { a -> perRisposta.getValue(p.p).any { v -> v.definizioni.values.any { a in it } } })
        }
        assertEquals("$dove: definizioni uguali", s.parole.size, s.parole.map { it.def }.toSet().size)
        val delLivello = s.parole.count { p -> perRisposta.getValue(p.p).any { p.def in it.definizioni[s.livello].orEmpty() } }
        assertTrue("$dove: $delLivello definizioni del livello su ${s.parole.size}", delLivello * 10 >= s.parole.size * 7)
        // Nessuno legge una definizione lontana dal suo livello: difficile nel Facile o nel Medio, facile nel Difficile.
        val lontano = if (s.livello == Livello.DIFFICILE) Livello.FACILE else Livello.DIFFICILE
        for (p in s.parole) assertTrue("$dove: ${p.p}, ${p.def}", perRisposta.getValue(p.p).any { v -> (v.definizioni - lontano).values.any { p.def in it } })
        // Le parole rare: nessuna nel Facile, poche nel Medio, mai due che si incrociano.
        val rareQui = s.parole.filter { it.p in rare }
        assertTrue("$dove: ${rareQui.size} rare", rareQui.size <= when (s.livello) { Livello.FACILE -> 0; Livello.MEDIO -> s.parole.size / 10; else -> s.parole.size })
        for (a in rareQui) for (b in rareQui) assertTrue("$dove: ${a.p} incrocia ${b.p}", a === b || a.caselle(n).none { it in b.caselle(n) })
    }

    @Test
    fun loStessoSemeDaLoStessoSchema() = assertEquals(genera(11, Livello.MEDIO, 5), genera(11, Livello.MEDIO, 5))

    /** Venti partite di fila: le definizioni già viste tornano solo quando la parola non ne ha altre adatte. */
    @Test
    fun leDefinizioniRecentiSiEvitano() {
        val recenti = mutableMapOf<String, MutableList<String>>()
        var ripetute = 0
        var tutte = 0
        repeat(20) { seme ->
            val s = genera(11, Livello.FACILE, seme, recenti).also { controlla(it, "partita $seme") }
            for (p in s.parole) {
                tutte++
                if (p.def in recenti[p.p].orEmpty()) ripetute++
                recenti.getOrPut(p.p) { mutableListOf() } += p.def
            }
        }
        assertTrue("$ripetute su $tutte", ripetute * 100 <= 3 * tutte)
    }

    /** Criterio W4, con le definizioni di dieci schemi. Le parole dei primi due le perdono tutte: non devono più uscire. */
    @Test
    fun leDefinizioniSegnalateNonTornano() {
        val schemi = (0 until 10).map { genera(11, Livello.MEDIO, it).parole }
        val senza = schemi.take(2).flatten().map { it.p }.toSet()
        val segnalate = schemi.flatten().groupBy({ it.p }, { it.def }).mapValues { (p, uscite) ->
            if (p in senza) perRisposta.getValue(p).flatMap { it.definizioni.values.flatten() }.toSet() else uscite.toSet()
        }
        IntStream.range(0, 200).parallel().forEach { seme ->
            val s = genera(listOf(9, 11, 13)[seme % 3], Livello.entries[seme % 2], seme, segnalate = segnalate)
            for (p in s.parole) assertTrue("${p.p}, seme $seme", p.p !in senza && (p.altre + p.def).none { it in segnalate[p.p].orEmpty() })
        }
    }

    /** Nel Difficile, se una parola ha definizioni dei due tipi, esce prima quella d'ingegno. */
    @Test
    fun lIngegnoVienePrima() {
        val parole = (0 until 100).flatMap { genera(11, Livello.DIFFICILE, it).parole }
        val conEntrambe = parole.filter { p -> perRisposta.getValue(p.p).any { it.ingegno.isNotEmpty() && it.definizioni.getValue(Livello.DIFFICILE).size > it.ingegno.size } }
        assertTrue("${conEntrambe.size}", conEntrambe.size >= 5)
        for (p in conEntrambe) assertTrue("${p.p}: ${p.def}", perRisposta.getValue(p.p).any { p.def in it.ingegno })
    }

    /** Con una definizione sola a testa, due parole con la stessa non possono stare insieme. */
    @Test
    fun dueDefinizioniUgualiNonStannoInsieme() {
        val poche = voci.map { v -> v.copy(definizioni = mapOf(Livello.FACILE to listOf("Definizione ${v.risposta.hashCode().mod(600)}"))) }
        repeat(10) { seme ->
            val definizioni = generaCrociate(poche, 9, Livello.FACILE, Random(seme))!!.parole.map { it.def }
            assertEquals(definizioni.size, definizioni.toSet().size)
        }
    }

    @Test
    fun siPuoInterrompere() = assertNull(generaCrociate(voci, 13, Livello.FACILE, Random(1)) { true })

    @Test
    fun leRisposteDiPiuParoleLoDicono() {
        val parole = (0 until 15).flatMap { genera(13, Livello.FACILE, it).parole }
        val tante = parole.filter { it.quante > 1 }
        assertTrue(tante.isNotEmpty())
        for (p in tante) assertTrue(p.p, perRisposta.getValue(p.p).any { it.testo.any { c -> c == ' ' || c == '-' } && lettere(it.testo) == p.p })
    }
}
