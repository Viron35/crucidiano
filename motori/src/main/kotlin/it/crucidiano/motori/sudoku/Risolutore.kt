package it.crucidiano.motori.sudoku

import it.crucidiano.motori.Livello
import kotlinx.serialization.Serializable

/** Dalla più semplice alla più difficile: è l'ordine in cui si cercano. I nomi finiscono nei salvataggi. */
enum class Tecnica(val livello: Livello) {
    ULTIMA_CASELLA(Livello.FACILE),
    SINGOLO_NASCOSTO_RIQUADRO(Livello.FACILE),
    SINGOLO_NASCOSTO_LINEA(Livello.MEDIO),
    SINGOLO_NUDO(Livello.MEDIO),
    CANDIDATI_BLOCCATI(Livello.DIFFICILE),
    COPPIA_NUDA(Livello.DIFFICILE),
    COPPIA_NASCOSTA(Livello.DIFFICILE),
    TERNA_NUDA(Livello.ESPERTO),
    TERNA_NASCOSTA(Livello.ESPERTO),
    X_WING(Livello.ESPERTO),
    SKYSCRAPER(Livello.ESPERTO),
    XY_WING(Livello.ESPERTO),
    SWORDFISH(Livello.ESPERTO),
    QUATERNA_NUDA(Livello.ESPERTO),
    QUATERNA_NASCOSTA(Livello.ESPERTO),
}

@Serializable
data class Segno(val casella: Int, val cifra: Int)

/**
 * Un ragionamento: su [cifre], guardando [caselle] dentro [zone], si può scrivere [scrivi] oppure escludere [togli].
 * Contiene ciò che serve sia ad assegnare il livello sia a spiegare un aiuto.
 */
@Serializable
data class Passo(
    val tecnica: Tecnica,
    val cifre: List<Int>,
    val caselle: List<Int>,
    val zone: List<Int>,
    val scrivi: Segno? = null,
    val togli: List<Segno> = emptyList(),
)

/**
 * Risolve come una persona: sempre la tecnica più semplice disponibile, mai a tentativi.
 * [escluse] sono le cifre già scartate in ogni casella, come maschera.
 */
class Risolutore(date: IntArray, escluse: List<Int> = emptyList()) {
    private val cifre = IntArray(81)
    private val candidati = IntArray(81) { TUTTE }
    private var vuote = 81

    init {
        for (c in 0..80) if (date[c] != 0) scrivi(c, date[c])
        escluse.forEachIndexed { c, maschera -> candidati[c] = candidati[c] and maschera.inv() }
    }

    val risolto get() = vuote == 0
    fun cifra(casella: Int) = cifre[casella]
    fun candidati(casella: Int) = candidati[casella].cifre()

    fun applica(passo: Passo) {
        passo.scrivi?.let { scrivi(it.casella, it.cifra) }
        passo.togli.forEach { candidati[it.casella] = candidati[it.casella] and bit(it.cifra).inv() }
    }

    /** Applica passi finché ce ne sono, senza superare [massimo]. Restituisce quelli usati. */
    fun prosegui(massimo: Livello = Livello.ESPERTO): List<Passo> = buildList {
        while (!risolto) {
            val passo = prossimo(massimo) ?: break
            applica(passo)
            add(passo)
        }
    }

    fun prossimo(massimo: Livello = Livello.ESPERTO): Passo? {
        for (tecnica in Tecnica.entries) {
            if (tecnica.livello > massimo) return null
            cerca(tecnica)?.let { return it }
        }
        return null
    }

    /** Cerca una sola tecnica, anche se ce ne sono di più semplici. */
    fun cerca(tecnica: Tecnica): Passo? = when (tecnica) {
        Tecnica.ULTIMA_CASELLA -> ultimaCasella()
        Tecnica.SINGOLO_NASCOSTO_RIQUADRO -> singoloNascosto(18..26, tecnica)
        Tecnica.SINGOLO_NASCOSTO_LINEA -> singoloNascosto(0..17, tecnica)
        Tecnica.SINGOLO_NUDO -> singoloNudo()
        Tecnica.CANDIDATI_BLOCCATI -> candidatiBloccati()
        Tecnica.COPPIA_NUDA -> gruppoNudo(2, tecnica)
        Tecnica.TERNA_NUDA -> gruppoNudo(3, tecnica)
        Tecnica.QUATERNA_NUDA -> gruppoNudo(4, tecnica)
        Tecnica.COPPIA_NASCOSTA -> gruppoNascosto(2, tecnica)
        Tecnica.TERNA_NASCOSTA -> gruppoNascosto(3, tecnica)
        Tecnica.QUATERNA_NASCOSTA -> gruppoNascosto(4, tecnica)
        Tecnica.X_WING -> pesce(2, tecnica)
        Tecnica.SWORDFISH -> pesce(3, tecnica)
        Tecnica.SKYSCRAPER -> skyscraper()
        Tecnica.XY_WING -> xyWing()
    }

    private fun scrivi(casella: Int, cifra: Int) {
        cifre[casella] = cifra
        candidati[casella] = 0
        vuote--
        for (v in Tavola.vicine[casella]) candidati[v] = candidati[v] and bit(cifra).inv()
    }

    private fun puo(casella: Int, cifra: Int) = candidati[casella] and bit(cifra) != 0

    /** Quali posti (0-8) della zona ammettono la cifra, come maschera. */
    private fun posti(zona: Int, cifra: Int): Int {
        val caselle = Tavola.zone[zona]
        var posti = 0
        for (i in 0..8) if (puo(caselle[i], cifra)) posti = posti or (1 shl i)
        return posti
    }

    private fun ultimaCasella(): Passo? {
        for (z in 0..26) {
            val vuota = Tavola.zone[z].singleOrNull { cifre[it] == 0 } ?: continue
            val cifra = candidati[vuota].cifre().singleOrNull() ?: continue
            return Passo(Tecnica.ULTIMA_CASELLA, listOf(cifra), listOf(vuota), listOf(z), Segno(vuota, cifra))
        }
        return null
    }

    private fun singoloNascosto(zone: IntRange, tecnica: Tecnica): Passo? {
        for (z in zone) for (cifra in 1..9) {
            val posti = posti(z, cifra)
            if (posti.countOneBits() != 1) continue
            val casella = Tavola.zone[z][posti.countTrailingZeroBits()]
            return Passo(tecnica, listOf(cifra), listOf(casella), listOf(z), Segno(casella, cifra))
        }
        return null
    }

    private fun singoloNudo(): Passo? {
        for (c in 0..80) if (candidati[c].countOneBits() == 1) {
            val cifra = candidati[c].cifre().single()
            return Passo(Tecnica.SINGOLO_NUDO, listOf(cifra), listOf(c), emptyList(), Segno(c, cifra))
        }
        return null
    }

    /** In una zona la cifra sta solo dove questa incrocia un'altra zona: nel resto dell'altra non può stare. */
    private fun candidatiBloccati(): Passo? {
        for (z in 26 downTo 0) for (cifra in 1..9) {
            val caselle = Tavola.zone[z].filter { puo(it, cifra) }
            if (caselle.size !in 2..3) continue
            val altre = if (z >= 18) {
                listOf(Tavola.riga(caselle[0]), 9 + Tavola.colonna(caselle[0]))
            } else {
                listOf(18 + Tavola.riquadro(caselle[0]))
            }
            for (altra in altre) {
                if (!caselle.all { it in Tavola.zone[altra] }) continue
                val togli = Tavola.zone[altra].filter { it !in caselle && puo(it, cifra) }.map { Segno(it, cifra) }
                if (togli.isNotEmpty()) {
                    return Passo(Tecnica.CANDIDATI_BLOCCATI, listOf(cifra), caselle, listOf(z, altra), togli = togli)
                }
            }
        }
        return null
    }

    /** [n] caselle di una zona che ammettono in tutto solo [n] cifre: quelle cifre non stanno altrove nella zona. */
    private fun gruppoNudo(n: Int, tecnica: Tecnica): Passo? {
        for (z in 0..26) {
            val adatte = Tavola.zone[z].filter { candidati[it].countOneBits() in 2..n }
            combinazioni(adatte, n) { gruppo ->
                val unione = gruppo.fold(0) { m, c -> m or candidati[c] }
                if (unione.countOneBits() != n) return@combinazioni
                val togli = Tavola.zone[z].filter { it !in gruppo }.flatMap { segni(it, candidati[it] and unione) }
                if (togli.isNotEmpty()) return Passo(tecnica, unione.cifre(), gruppo.toList(), listOf(z), togli = togli)
            }
        }
        return null
    }

    /** [n] cifre che in una zona stanno solo in [n] caselle: in quelle caselle non c'è posto per altro. */
    private fun gruppoNascosto(n: Int, tecnica: Tecnica): Passo? {
        for (z in 0..26) {
            val posti = IntArray(10) { if (it == 0) 0 else posti(z, it) }
            val adatte = (1..9).filter { posti[it].countOneBits() in 1..n }
            combinazioni(adatte, n) { gruppo ->
                val unione = gruppo.fold(0) { m, d -> m or posti[d] }
                if (unione.countOneBits() != n) return@combinazioni
                val caselle = (0..8).filter { unione and (1 shl it) != 0 }.map { Tavola.zone[z][it] }
                val tenute = gruppo.fold(0) { m, d -> m or bit(d) }
                val togli = caselle.flatMap { segni(it, candidati[it] and tenute.inv()) }
                if (togli.isNotEmpty()) return Passo(tecnica, gruppo.toList(), caselle, listOf(z), togli = togli)
            }
        }
        return null
    }

    /** X-Wing (2) e Swordfish (3): in [n] righe la cifra sta solo in [n] colonne, o viceversa. */
    private fun pesce(n: Int, tecnica: Tecnica): Passo? {
        for (cifra in 1..9) for (base in listOf(0, 9)) {
            val posti = IntArray(9) { posti(base + it, cifra) }
            val adatte = (0..8).filter { posti[it].countOneBits() in 2..n }
            combinazioni(adatte, n) { gruppo ->
                val unione = gruppo.fold(0) { m, l -> m or posti[l] }
                if (unione.countOneBits() != n) return@combinazioni
                val traverse = (0..8).filter { unione and (1 shl it) != 0 }.map { 9 - base + it }
                val figura = gruppo.flatMap { l -> Tavola.zone[base + l].filter { puo(it, cifra) } }
                val togli = traverse.flatMap { t -> Tavola.zone[t].filter { it !in figura && puo(it, cifra) } }
                    .map { Segno(it, cifra) }
                if (togli.isNotEmpty()) {
                    return Passo(tecnica, listOf(cifra), figura, gruppo.map { base + it } + traverse, togli = togli)
                }
            }
        }
        return null
    }

    /** Due righe (o colonne) con due soli posti, uno allineato: la cifra sta in almeno uno degli altri due. */
    private fun skyscraper(): Passo? {
        for (cifra in 1..9) for (base in listOf(0, 9)) {
            val linee = (0..8).filter { posti(base + it, cifra).countOneBits() == 2 }
            combinazioni(linee, 2) { (a, b) ->
                val pa = posti(base + a, cifra)
                val pb = posti(base + b, cifra)
                val comune = pa and pb
                if (comune.countOneBits() != 1) return@combinazioni
                val cimaA = Tavola.zone[base + a][(pa xor comune).countTrailingZeroBits()]
                val cimaB = Tavola.zone[base + b][(pb xor comune).countTrailingZeroBits()]
                val piede = comune.countTrailingZeroBits()
                val togli = vistiDa(cimaA, cimaB, cifra)
                if (togli.isNotEmpty()) {
                    val piedi = listOf(Tavola.zone[base + a][piede], Tavola.zone[base + b][piede])
                    return Passo(
                        Tecnica.SKYSCRAPER, listOf(cifra), listOf(cimaA, cimaB) + piedi,
                        listOf(base + a, base + b, 9 - base + piede), togli = togli,
                    )
                }
            }
        }
        return null
    }

    /** Perno {x,y} che vede {x,z} e {y,z}: comunque vada, z sta in una delle due ali. */
    private fun xyWing(): Passo? {
        for (perno in 0..80) {
            if (candidati[perno].countOneBits() != 2) continue
            val ali = Tavola.vicine[perno].filter {
                candidati[it].countOneBits() == 2 && (candidati[it] and candidati[perno]).countOneBits() == 1
            }
            combinazioni(ali, 2) { (a, b) ->
                val z = candidati[a] and candidati[b]
                if (z.countOneBits() != 1 || z and candidati[perno] != 0) return@combinazioni
                val cifra = z.cifre().single()
                val togli = vistiDa(a, b, cifra)
                if (togli.isNotEmpty()) {
                    val cifre = candidati[perno].cifre() + cifra
                    return Passo(Tecnica.XY_WING, cifre, listOf(perno, a, b), emptyList(), togli = togli)
                }
            }
        }
        return null
    }

    private fun vistiDa(a: Int, b: Int, cifra: Int) =
        Tavola.vicine[a].filter { puo(it, cifra) && Tavola.siVedono(it, b) }.map { Segno(it, cifra) }

    private fun segni(casella: Int, maschera: Int) = maschera.cifre().map { Segno(casella, it) }

    companion object {
        private const val TUTTE = 0b111111111

        /** Il livello di uno schema, o `null` se le tecniche conosciute non bastano. */
        fun livello(date: IntArray): Livello? {
            val risolutore = Risolutore(date)
            val passi = risolutore.prosegui()
            return if (risolutore.risolto) passi.maxOf { it.tecnica.livello } else null
        }
    }
}

internal fun bit(cifra: Int) = 1 shl (cifra - 1)
internal fun Int.cifre(): List<Int> = (1..9).filter { this and bit(it) != 0 }

/** Tutti i gruppi di [n] elementi, in ordine. È inline per poter uscire dalla ricerca al primo risultato. */
private inline fun combinazioni(elementi: List<Int>, n: Int, azione: (IntArray) -> Unit) {
    if (elementi.size < n) return
    val indici = IntArray(n) { it }
    while (true) {
        azione(IntArray(n) { elementi[indici[it]] })
        var i = n - 1
        while (i >= 0 && indici[i] == elementi.size - n + i) i--
        if (i < 0) return
        indici[i]++
        for (j in i + 1 until n) indici[j] = indici[j - 1] + 1
    }
}
