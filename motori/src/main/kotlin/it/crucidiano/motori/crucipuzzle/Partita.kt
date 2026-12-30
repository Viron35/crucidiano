package it.crucidiano.motori.crucipuzzle

import it.crucidiano.motori.Formato
import it.crucidiano.motori.Gioco
import it.crucidiano.motori.Partita
import kotlinx.serialization.Serializable
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.roundToInt

/** Le parole [trovate], con il loro posto nell'elenco e nell'ordine in cui sono state trovate. */
@Serializable
data class StatoCrucipuzzle(
    val v: Int = 1,
    val trovate: Set<Int> = emptySet(),
    /** La prima lettera toccata, quando si segna una parola con due tocchi. */
    val prima: Int? = null,
)

sealed interface Mossa {
    /** Il primo tocco sceglie una lettera, il secondo chiude la parola. */
    data class Tocca(val casella: Int) : Mossa
    /** Un trascinamento dalla prima all'ultima lettera, o viceversa. */
    data class Traccia(val da: Int, val a: Int) : Mossa
}

data class PartitaCrucipuzzle(
    val schema: SchemaCrucipuzzle, val stato: StatoCrucipuzzle = StatoCrucipuzzle(),
) : Partita {
    override val gioco get() = Gioco.CRUCIPUZZLE
    override val livello get() = schema.livello
    override val lato get() = schema.lato
    override val tema get() = schema.tema.name
    override val aiuti get() = 0
    override fun schemaInTesto() = Formato.scrivi(schema)
    override fun statoInTesto() = Formato.scrivi(stato)

    val trovateTutte get() = stato.trovate.size == schema.parole.size

    /** La chiave conta come una parola in più: senza, la partita non è finita. */
    override val percentuale get() = stato.trovate.size * 100 / (schema.parole.size + 1)

    fun applica(mossa: Mossa): PartitaCrucipuzzle = when (mossa) {
        is Mossa.Traccia -> traccia(mossa.da, mossa.a)
        is Mossa.Tocca -> {
            val prima = stato.prima
            when {
                prima == mossa.casella -> copy(stato = stato.copy(prima = null))
                prima == null || tratto(schema.lato, prima, mossa.casella) == null ->
                    copy(stato = stato.copy(prima = mossa.casella))
                else -> traccia(prima, mossa.casella)
            }
        }
    }

    private fun traccia(da: Int, a: Int): PartitaCrucipuzzle {
        val segnate = tratto(schema.lato, da, a).orEmpty()
        val trovata = schema.parole.indexOfFirst { n -> n.caselle(schema.lato).let { it == segnate || it == segnate.reversed() } }
        return copy(stato = stato.copy(trovate = if (trovata < 0) stato.trovate else stato.trovate + trovata, prima = null))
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
