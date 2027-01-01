package it.crucidiano.motori.crociate

import it.crucidiano.motori.Livello
import it.crucidiano.motori.Voce
import kotlin.math.abs
import kotlin.random.Random

/**
 * Crea un cruciverba: disegna le nere e prova a riempirle; se non ci riesce in fretta cambia disegno. Le parole uscite
 * da poco tornano di rado, e con un'altra definizione finché ce n'è una: [recenti] dice quali sono state usate per ogni
 * risposta. Le definizioni [segnalate] non escono mai, e una parola che ha solo quelle non si usa più.
 * Entrano solo parole con una definizione adatta al livello, e di più quelle che ne hanno una proprio sua.
 * Restituisce `null` solo se [interrotto].
 */
fun generaCrociate(
    voci: List<Voce>, lato: Int, livello: Livello, caso: Random,
    recenti: Map<String, List<String>> = emptyMap(), segnalate: Map<String, Set<String>> = emptyMap(),
    interrotto: () -> Boolean = { false },
): SchemaCrociate? {
    val lessico = Lessico(risposte(voci.mapNotNull { it.senza(segnalate[it.risposta].orEmpty()) }, livello), lato)
    while (!interrotto()) {
        val nera = Disegno(lato, lessico, caso).prova() ?: continue
        val spazi = spazi(lato) { nera[it] }
        val rare = when (livello) { Livello.FACILE -> 0; Livello.MEDIO -> spazi.size / 10; else -> spazi.size }
        val risposte = Riempimento(lessico, spazi, rare, caso) { it.gradimento(livello) - RIPETIZIONE * recenti[it.lettere].orEmpty().size }.prova() ?: continue
        val griglia = CharArray(lato * lato) { SchemaCrociate.NERA }
        spazi.zip(risposte) { spazio, risposta -> spazio.caselle.forEachIndexed { i, casella -> griglia[casella] = risposta.lettere[i] } }
        val scelte = Definizioni(livello, recenti, altroLivello = spazi.size * 3 / 10, caso)
        val parole = numera(lato, spazi).zip(risposte) { (n, spazio), risposta ->
            val inizio = spazio.caselle.first()
            scelte.per(risposta).let { (d, altre) ->
                Parola(n, spazio.verso, inizio / lato, inizio % lato, risposta.lettere, d.quante, d.testo, altre.map { it.testo })
            }
        }
        // VENTRE e ADDOME hanno tutti e due solo «Pancia»: insieme non possono stare.
        if (scelte.altroLivello < 0 || parole.distinctBy { it.def }.size < parole.size) continue
        return SchemaCrociate(livello = livello, lato = lato, griglia = griglia.concatToString(), parole = parole)
    }
    return null
}

/** Quanto pesa ogni volta che una parola è già uscita di recente. */
private const val RIPETIZIONE = 4.0

/** Quanto pesa una definizione fuori livello o, nel Facile, una parola non nota a tutti; e quanto vale una d'ingegno. */
private const val MENO_ADATTA = 4.0
private const val INGEGNO = 2.0

/** I livelli delle definizioni che si possono leggere in uno schema. Le altre restano come aiuto. */
private val Livello.adatti get() = if (this == Livello.DIFFICILE) Livello.MEDIO..Livello.DIFFICILE else Livello.FACILE..Livello.MEDIO

private fun Risposta.gradimento(livello: Livello): Double {
    val suo = voci.any { livello in it.definizioni }
    val nota = livello != Livello.FACILE || notaATutti
    val ingegnosa = livello == Livello.DIFFICILE && voci.any { it.ingegno.isNotEmpty() }
    return (if (suo) 0.0 else -MENO_ADATTA) + (if (nota) 0.0 else -MENO_ADATTA) + (if (ingegnosa) INGEGNO else 0.0)
}

/** La voce senza le definizioni [segnalate], o `null` se non ne resta nessuna. */
private fun Voce.senza(segnalate: Set<String>): Voce? = if (segnalate.isEmpty()) this else {
    val restano = definizioni.mapValues { (_, testi) -> testi - segnalate }.filterValues { it.isNotEmpty() }
    if (restano.isEmpty()) null else copy(definizioni = restano)
}

/** Le risposte che possono entrare in uno schema di questo livello. */
private fun risposte(voci: List<Voce>, livello: Livello): List<Risposta> =
    voci.groupBy { it.risposta }.map { (lettere, voci) -> Risposta(lettere, voci) }
        .filter { r -> (livello != Livello.FACILE || !r.rara) && r.voci.any { v -> v.definizioni.keys.any { it in livello.adatti } } }

private class Definizione(val livello: Livello, val testo: String, val quante: Int, val ingegnosa: Boolean)

/** Sceglie le definizioni di uno schema: nuove se si può, del suo livello tranne [altroLivello] al massimo. Se resta sotto zero, lo schema non va bene. */
private class Definizioni(
    private val livello: Livello, private val recenti: Map<String, List<String>>, altroLivello: Int, private val caso: Random,
) {
    var altroLivello = altroLivello
        private set
    private val usate = mutableSetOf<String>()

    /** La definizione da mostrare e fino a tre di riserva. */
    fun per(risposta: Risposta): Pair<Definizione, List<Definizione>> {
        val tutte = risposta.voci
            .flatMap { v -> v.definizioni.flatMap { (l, testi) -> testi.map { Definizione(l, it, v.testo.split(' ', '-').size, it in v.ingegno) } } }
            .distinctBy { it.testo }.shuffled(caso).sortedWith(compareBy({ abs(it.livello.ordinal - livello.ordinal) }, { !it.ingegnosa }))
        val adatte = tutte.filter { it.livello in livello.adatti }
        val nuove = adatte.filter { it.testo !in usate && it.testo !in recenti[risposta.lettere].orEmpty() }
        val scelta = nuove.firstOrNull()?.takeIf { it.livello == livello || altroLivello > 0 } ?: adatte.first()
        if (scelta.livello != livello) altroLivello--
        usate += scelta.testo
        return scelta to tutte.filter { it != scelta && it.quante == scelta.quante }.take(3)
    }
}
