package it.crucidiano.motori.crucipuzzle

import it.crucidiano.motori.Archivio
import it.crucidiano.motori.Formato
import it.crucidiano.motori.Gioco
import it.crucidiano.motori.Livello
import it.crucidiano.motori.Partita
import it.crucidiano.motori.lettere
import kotlinx.serialization.Serializable
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.roundToInt

/** Da che lettera a che lettera si legge una parola nella griglia. */
@Serializable
data class Tratto(val da: Int, val a: Int)

/** Le parole sono indicate dal loro posto nell'elenco. Quelle [trovate] sono nell'ordine in cui sono state trovate. */
@Serializable
data class StatoCrucipuzzle(
    val v: Int = 3,
    val trovate: Set<Int> = emptySet(),
    /** La prima lettera toccata, quando si segna una parola con due tocchi. */
    val prima: Int? = null,
    /** Ciò che si è scritto della chiave, con uno spazio per ogni casella vuota prima dell'ultima lettera. */
    val chiave: String = "",
    /** La casella della chiave in cui si scrive. C'è solo finché la tastiera è aperta. */
    val cursore: Int? = null,
    /** La parola di cui si sta guardando l'aiuto. */
    val aiuto: Int? = null,
    /** Le parole di cui l'app ha mostrato almeno la prima lettera. */
    val aiutate: Set<Int> = emptySet(),
    /** Quelle, tra le [aiutate], che l'app ha segnato per intero. */
    val svelate: Set<Int> = emptySet(),
    /** Le parole trovate che in elenco non ci sono, nell'ordine in cui sono state trovate. Per finire non servono. */
    val fuori: List<Tratto> = emptyList(),
)

/** Sotto questa lunghezza una parola fuori elenco non vale: di tre lettere, una griglia grande ne ha più di cento. */
const val MINIMA_FUORI = 4

/** Le parole che valgono anche se non sono in elenco. Quelle con spazi e apostrofi restano fuori. */
fun Archivio.conosciute(): Set<String> =
    voci.filter { it.risposta.length == it.testo.length && it.risposta.length >= MINIMA_FUORI }.mapTo(HashSet(riconosciute)) { it.risposta }

sealed interface Mossa {
    /** Il primo tocco sceglie una lettera, il secondo chiude la parola. */
    data class Tocca(val casella: Int) : Mossa
    /** Un trascinamento dalla prima all'ultima lettera, o viceversa. */
    data class Traccia(val da: Int, val a: Int) : Mossa
    /** Sceglie una casella della chiave e apre la tastiera. */
    data class ScegliChiave(val posto: Int) : Mossa
    data class Lettera(val lettera: Char) : Mossa
    /** Svuota la casella della chiave; se è già vuota, torna indietro e svuota la precedente. */
    data object Cancella : Mossa
    data object ChiudiTastiera : Mossa
    /** Apre l'aiuto su una parola dell'elenco. Finché non si va avanti non costa niente. */
    data class ChiediAiuto(val parola: Int) : Mossa
    /** Prima mostra la lettera iniziale, poi segna la parola intera. */
    data object AvanzaAiuto : Mossa
    data object ChiudiAiuto : Mossa
    /** Senza elenco: cerchia la lettera iniziale di una delle [PartitaCrucipuzzle.suggeribili], senza dire quale parola è. */
    data class Suggerisci(val parola: Int) : Mossa
}

data class PartitaCrucipuzzle(
    val schema: SchemaCrucipuzzle, val stato: StatoCrucipuzzle = StatoCrucipuzzle(),
) : Partita {
    override val gioco get() = Gioco.CRUCIPUZZLE
    override val livello get() = schema.livello
    override val lato get() = schema.lato
    override val tema get() = schema.tema.name
    /** I due gradini dell'aiuto sulla stessa parola contano come uno. */
    override val aiuti get() = stato.aiutate.size
    override fun schemaInTesto() = Formato.scrivi(schema)
    override fun statoInTesto() = Formato.scrivi(stato)

    /** Le parole trovate che in elenco non ci sono. */
    val fuori: List<String> get() = stato.fuori.map { letta(tratto(lato, it.da, it.a).orEmpty()) }
    private fun letta(caselle: List<Int>) = caselle.map { schema.griglia[it] }.joinToString("")

    val trovateTutte get() = stato.trovate.size == schema.parole.size

    /** La lettera scritta in una casella della chiave, o null se è vuota. */
    fun scritta(posto: Int): Char? = stato.chiave.getOrNull(posto)?.takeIf { it != ' ' }
    val chiavePiena get() = schema.rimaste.indices.all { scritta(it) != null }
    val chiaveGiusta get() = stato.chiave == lettere(schema.chiave.testo)

    /** Al livello Estremo le parole si scoprono da soli, e la chiave non si scrive: è il premio di chi le trova tutte. */
    val senzaElenco get() = livello == Livello.ESTREMO

    val finita get() = trovateTutte && (senzaElenco || chiaveGiusta)

    /** La chiave da scrivere conta come una parola in più: senza, la partita non è finita. */
    override val percentuale
        get() = if (senzaElenco) stato.trovate.size * 100 / schema.parole.size
        else (stato.trovate.size + if (chiaveGiusta) 1 else 0) * 100 / (schema.parole.size + 1)

    /** Le parole che mancano, dal loro posto nell'elenco. */
    val mancanti: List<Int> get() = schema.parole.indices.filter { it !in stato.trovate }

    /** Senza elenco, le parole di cui si può ancora cerchiare l'iniziale: non quelle che cominciano dove c'è già un cerchio. */
    val suggeribili: List<Int>
        get() {
            if (!senzaElenco) return emptyList()
            fun inizio(parola: Int) = schema.parole[parola].let { it.r to it.c }
            val cerchi = (stato.aiutate - stato.trovate).mapTo(HashSet(), ::inizio)
            return mancanti.filter { inizio(it) !in cerchi }
        }

    /** Una parola segnata che non è in elenco vale solo se è tra le [conosciute]. */
    fun applica(mossa: Mossa, conosciute: Set<String> = emptySet()): PartitaCrucipuzzle = when (mossa) {
        // Toccare la griglia toglie l'aiuto: serve per andare a cercare la parola.
        is Mossa.Traccia -> con(aiuto = null).traccia(mossa.da, mossa.a, conosciute)
        is Mossa.Tocca -> con(aiuto = null).tocca(mossa.casella, conosciute)
        is Mossa.ScegliChiave -> if (senzaElenco) this else con(cursore = mossa.posto, aiuto = null)
        is Mossa.Lettera -> stato.cursore?.let { scrivi(it, mossa.lettera).con(cursore = dopo(it)) } ?: this
        Mossa.Cancella -> when (val qui = stato.cursore) {
            null -> this
            else -> (if (scritta(qui) != null) qui else (qui - 1).coerceAtLeast(0)).let { scrivi(it, ' ').con(cursore = it) }
        }
        Mossa.ChiudiTastiera -> con(cursore = null)
        is Mossa.ChiediAiuto -> if (senzaElenco || mossa.parola in stato.trovate) this else con(cursore = null, aiuto = mossa.parola)
        Mossa.AvanzaAiuto -> when (val parola = stato.aiuto) {
            null -> this
            !in stato.aiutate -> copy(stato = stato.copy(aiutate = stato.aiutate + parola))
            else -> copy(
                stato = stato.copy(trovate = stato.trovate + parola, svelate = stato.svelate + parola, prima = null, aiuto = null),
            )
        }
        Mossa.ChiudiAiuto -> con(aiuto = null)
        is Mossa.Suggerisci -> if (mossa.parola !in suggeribili) this else copy(stato = stato.copy(aiutate = stato.aiutate + mossa.parola))
    }

    private fun con(cursore: Int? = stato.cursore, aiuto: Int? = stato.aiuto) =
        copy(stato = stato.copy(cursore = cursore, aiuto = aiuto))

    private fun scrivi(posto: Int, lettera: Char) = copy(
        stato = stato.copy(
            chiave = schema.rimaste.indices.map { if (it == posto) lettera else scritta(it) ?: ' ' }.joinToString("").trimEnd(),
        ),
    )

    /** Dove si scrive dopo: la prossima casella vuota; se più avanti sono tutte piene, quella accanto. */
    private fun dopo(posto: Int): Int {
        val ultima = schema.rimaste.lastIndex
        return (posto + 1..ultima).firstOrNull { scritta(it) == null } ?: (posto + 1).coerceAtMost(ultima)
    }

    private fun tocca(casella: Int, conosciute: Set<String>): PartitaCrucipuzzle {
        val prima = stato.prima
        return when {
            prima == casella -> copy(stato = stato.copy(prima = null))
            prima == null || tratto(schema.lato, prima, casella) == null -> copy(stato = stato.copy(prima = casella))
            else -> traccia(prima, casella, conosciute)
        }
    }

    private fun traccia(da: Int, a: Int, conosciute: Set<String>): PartitaCrucipuzzle {
        val segnate = tratto(schema.lato, da, a).orEmpty()
        val libera = copy(stato = stato.copy(prima = null))
        val trovata = schema.parole.indexOfFirst { n -> n.caselle(schema.lato).let { it == segnate || it == segnate.reversed() } }
        if (trovata >= 0) return libera.copy(stato = libera.stato.copy(trovate = stato.trovate + trovata))
        // Un pezzo di una parola dell'elenco non è una scoperta, come ARTE dentro PARTENZA.
        if (segnate.size < MINIMA_FUORI || schema.parole.any { it.caselle(schema.lato).containsAll(segnate) }) return libera
        // Se si legge nei due versi, come ROMA e AMOR, vale il verso del dito.
        val letta = letta(segnate)
        val nuova = when {
            letta in conosciute -> if (letta in fuori) null else Tratto(da, a)
            letta.reversed() in conosciute -> if (letta.reversed() in fuori) null else Tratto(a, da)
            else -> null
        }
        return libera.copy(stato = libera.stato.copy(fuori = stato.fuori + listOfNotNull(nuova)))
    }
}

/** Le caselle da [da] ad [a] comprese, se stanno sulla stessa riga, colonna o diagonale. */
fun tratto(lato: Int, da: Int, a: Int): List<Int>? {
    val dr = a / lato - da / lato
    val dc = a % lato - da % lato
    val passi = maxOf(abs(dr), abs(dc))
    if (passi == 0) return listOf(da)
    if (dr != 0 && dc != 0 && abs(dr) != abs(dc)) return null
    return (0..passi).map { da + it * (dr / passi * lato + dc / passi) }
}

/**
 * La casella in cui finisce un trascinamento cominciato in [da], con il dito in ([x], [y]) misurato in caselle.
 * Sceglie la più vicina delle 8 direzioni e, lungo quella, il punto più vicino al dito.
 */
fun aggancia(lato: Int, da: Int, x: Float, y: Float): Int {
    val r = da / lato
    val c = da % lato
    val dx = x - (c + 0.5f)
    val dy = y - (r + 0.5f)
    if (maxOf(abs(dx), abs(dy)) < 0.5f) return da
    val ottavo = (atan2(dy, dx) / (PI / 4)).roundToInt().mod(8)
    val dir = listOf(Direzione.E, Direzione.SE, Direzione.S, Direzione.SO, Direzione.O, Direzione.NO, Direzione.N, Direzione.NE)[ottavo]
    val lunghezza = if (dir.diagonale) (abs(dx) + abs(dy)) / 2 else maxOf(abs(dx), abs(dy))
    fun posto(da: Int, verso: Int) = when (verso) { 1 -> lato - 1 - da; -1 -> da; else -> lato }
    val passi = minOf(lunghezza.roundToInt(), posto(r, dir.dr), posto(c, dir.dc))
    return da + passi * (dir.dr * lato + dir.dc)
}
