package it.crucidiano.motori.crociate

import it.crucidiano.motori.Formato
import it.crucidiano.motori.Gioco
import it.crucidiano.motori.Partita
import kotlinx.serialization.Serializable

/** Una casella cambiata da una mossa: contenuto di prima e di dopo. */
@Serializable
data class Modifica(val c: Int, val da: Char, val a: Char)

/** Ciò che il giocatore ha fatto. C'è sempre una casella scelta, e quindi una parola corrente. */
@Serializable
data class StatoCrociate(
    val v: Int = 2,
    /** Una lettera per casella della griglia: maiuscola a penna, minuscola a matita, [VUOTA] se non c'è. */
    val scritte: String,
    val casella: Int,
    val verso: Verso,
    val matita: Boolean = false,
    val annulla: List<Modifica> = emptyList(),
    val ripeti: List<Modifica> = emptyList(),
    /** Le caselle trovate sbagliate da Verifica. Il segno sparisce quando la casella cambia. */
    val sbagliate: Set<Int> = emptySet(),
    /** Quante ne ha trovate l'ultima verifica; `null` se dopo è successo altro. */
    val esito: Int? = null,
    /** Le caselle scritte dagli aiuti: sono stampate e non si modificano. */
    val svelate: Set<Int> = emptySet(),
    /** Le definizioni che si vedono di una parola, se non c'è solo quella iniziale: 0 è lei, poi quelle di riserva. */
    val viste: Map<Int, List<Int>> = emptyMap(),
    /** Per ogni parola, le definizioni segnalate: non tornano più. */
    val segnalate: Map<Int, List<Int>> = emptyMap(),
    /** Quanti aiuti sono stati chiesti. */
    val aiuti: Int = 0,
) {
    companion object {
        const val VUOTA = '.'
    }
}

/** Quanto controlla una verifica. */
enum class Ambito { CASELLA, PAROLA, TUTTO }

sealed interface Mossa {
    /** Sceglie una casella; se lo era già, cambia direzione. */
    data class Tocca(val casella: Int) : Mossa
    data object CambiaVerso : Mossa
    /** Va su una parola, indicata dal suo posto nello schema: nella prima casella vuota, se c'è. */
    data class Scegli(val parola: Int) : Mossa
    data object Precedente : Mossa
    data object Successiva : Mossa
    data class Lettera(val lettera: Char) : Mossa
    /** Svuota la casella; se è già vuota, torna indietro e svuota la precedente. */
    data object Cancella : Mossa
    data object CambiaMatita : Mossa
    data object Annulla : Mossa
    data object Ripeti : Mossa
    data class Verifica(val dove: Ambito) : Mossa
    /** Tre aiuti, dal più leggero: un'altra definizione della parola, la lettera della casella, tutta la parola. */
    data object AltraDefinizione : Mossa
    data object SvelaLettera : Mossa
    data object SvelaParola : Mossa
    /** Toglie la definizione che si sta leggendo e, se ce n'è un'altra, la sostituisce. */
    data object Segnala : Mossa
}

data class PartitaCrociate(val schema: SchemaCrociate, val stato: StatoCrociate = iniziale(schema)) : Partita {
    override val gioco get() = Gioco.CROCIATE
    override val livello get() = schema.livello
    override val lato get() = schema.lato
    override val aiuti get() = stato.aiuti
    override fun schemaInTesto() = Formato.scrivi(schema)
    override fun statoInTesto() = Formato.scrivi(stato)

    /** La lettera scritta, sempre maiuscola, o `null` se la casella è vuota o nera. */
    fun lettera(casella: Int): Char? = stato.scritte[casella].takeIf { it.isLetter() }?.uppercaseChar()
    fun aMatita(casella: Int) = stato.scritte[casella].isLowerCase()

    fun fissa(casella: Int) = casella in stato.svelate

    /** Il posto nello schema della parola che si sta scrivendo. */
    val corrente: Int get() = schema.parola(stato.casella, stato.verso)!!
    fun completa(parola: Int) = schema.caselle[parola].all { lettera(it) != null }
    val complete get() = schema.parole.indices.count(::completa)

    val piena get() = schema.bianche.all { lettera(it) != null }
    /** Le caselle con una lettera che non è quella della soluzione. */
    val errori: Set<Int> get() = schema.bianche.filterTo(mutableSetOf()) { lettera(it) != null && lettera(it) != schema.griglia[it] }
    val risolta get() = piena && errori.isEmpty()

    /** Quanta parte delle caselle bianche è stata riempita, da 0 a 100. */
    override val percentuale get() = schema.bianche.count { lettera(it) != null } * 100 / schema.bianche.size

    /** Le definizioni di una parola che si possono leggere. L'ultima è quella da mostrare per prima. */
    fun definizioni(parola: Int): List<String> = viste(parola).map { definizione(parola, it) }
    private fun viste(parola: Int) = stato.viste[parola] ?: listOf(0)
    private fun segnalate(parola: Int) = stato.segnalate[parola].orEmpty()
    private fun definizione(parola: Int, quale: Int) = schema.parole[parola].let { if (quale == 0) it.def else it.altre[quale - 1] }

    /** La prossima definizione della parola corrente mai vista, se ce n'è ancora una. */
    private val riserva: Int?
        get() = (0..schema.parole[corrente].altre.size).firstOrNull { it !in viste(corrente) && it !in segnalate(corrente) }

    /** Se una verifica o un aiuto, adesso, cambierebbe qualcosa. */
    fun serve(mossa: Mossa): Boolean = when (mossa) {
        is Mossa.Verifica -> caselle(mossa.dove).any { lettera(it) != null && !fissa(it) }
        Mossa.AltraDefinizione -> riserva != null
        Mossa.SvelaLettera -> !fissa(stato.casella)
        Mossa.SvelaParola -> schema.caselle[corrente].any { !fissa(it) }
        Mossa.Segnala -> viste(corrente).last() !in segnalate(corrente)
        else -> true
    }

    private fun caselle(dove: Ambito) = when (dove) {
        Ambito.CASELLA -> listOf(stato.casella)
        Ambito.PAROLA -> schema.caselle[corrente]
        Ambito.TUTTO -> schema.bianche
    }

    fun applica(mossa: Mossa): PartitaCrociate = when {
        !serve(mossa) -> this
        stato.esito == null -> esegui(mossa)
        else -> copy(stato = stato.copy(esito = null)).esegui(mossa)
    }

    private fun esegui(mossa: Mossa): PartitaCrociate = when (mossa) {
        is Mossa.Tocca -> when {
            schema.griglia[mossa.casella] == SchemaCrociate.NERA -> this
            mossa.casella == stato.casella -> esegui(Mossa.CambiaVerso)
            else -> vai(mossa.casella, stato.verso)
        }
        Mossa.CambiaVerso -> vai(stato.casella, stato.verso.altro)
        is Mossa.Scegli -> scegli(mossa.parola)
        Mossa.Precedente -> scegli((corrente - 1).mod(schema.parole.size))
        Mossa.Successiva -> scegli((corrente + 1).mod(schema.parole.size))
        is Mossa.Lettera -> scrivi(stato.casella, if (stato.matita) mossa.lettera.lowercaseChar() else mossa.lettera).avanti()
        Mossa.Cancella -> if (lettera(stato.casella) != null && !fissa(stato.casella)) scrivi(stato.casella, StatoCrociate.VUOTA) else {
            val caselle = schema.caselle[corrente]
            val prima = caselle[(caselle.indexOf(stato.casella) - 1).coerceAtLeast(0)]
            scrivi(prima, StatoCrociate.VUOTA).vai(prima, stato.verso)
        }
        Mossa.CambiaMatita -> copy(stato = stato.copy(matita = !stato.matita))
        Mossa.Annulla -> stato.annulla.lastOrNull()?.let { m ->
            metti(m.c, m.da, stato.annulla.dropLast(1), stato.ripeti + m).vai(m.c, stato.verso)
        } ?: this
        Mossa.Ripeti -> stato.ripeti.lastOrNull()?.let { m ->
            metti(m.c, m.a, stato.annulla + m, stato.ripeti.dropLast(1)).vai(m.c, stato.verso)
        } ?: this
        is Mossa.Verifica -> caselle(mossa.dove).filter { it in errori }.let { trovate ->
            copy(stato = stato.copy(sbagliate = stato.sbagliate + trovate, esito = trovate.size))
        }
        Mossa.AltraDefinizione -> mostra(viste(corrente) + listOfNotNull(riserva)).let { it.copy(stato = it.stato.copy(aiuti = stato.aiuti + 1)) }
        Mossa.SvelaLettera -> svela(listOf(stato.casella)).avanti()
        Mossa.SvelaParola -> svela(schema.caselle[corrente])
        Mossa.Segnala -> {
            val questa = viste(corrente).last()
            val restano = viste(corrente) - questa + listOfNotNull(riserva)
            copy(stato = stato.copy(segnalate = stato.segnalate + (corrente to segnalate(corrente) + questa)))
                .mostra(restano.ifEmpty { listOf(questa) }) // senza definizione non si potrebbe giocare
        }
    }

    private fun mostra(definizioni: List<Int>) = copy(stato = stato.copy(viste = stato.viste + (corrente to definizioni)))

    /** Scrive le lettere giuste. Non passa da Annulla, e lì dentro non deve restare nulla di quelle caselle. */
    private fun svela(caselle: List<Int>): PartitaCrociate {
        val nuove = caselle.filterNot(::fissa).toSet()
        return copy(
            stato = stato.copy(
                scritte = stato.scritte.mapIndexed { c, segno -> if (c in nuove) schema.griglia[c] else segno }.joinToString(""),
                svelate = stato.svelate + nuove, sbagliate = stato.sbagliate - nuove, aiuti = stato.aiuti + 1,
                annulla = stato.annulla.filter { it.c !in nuove }, ripeti = stato.ripeti.filter { it.c !in nuove },
            ),
        )
    }

    /** Quando è finita, ciò che era a matita diventa a penna. */
    fun ripassata() = copy(stato = stato.copy(scritte = stato.scritte.uppercase()))

    /** Sceglie una casella nel [verso] chiesto, o nell'altro se lì non c'è una parola. */
    private fun vai(casella: Int, verso: Verso) =
        copy(stato = stato.copy(casella = casella, verso = if (schema.parola(casella, verso) != null) verso else verso.altro))

    private fun scegli(parola: Int) = schema.caselle[parola].let { caselle ->
        vai(caselle.firstOrNull { lettera(it) == null } ?: caselle.first(), schema.parole[parola].dir)
    }

    /** Alla prossima casella vuota della parola, ricominciando dall'inizio; se non ce ne sono resta dov'è. */
    private fun avanti(): PartitaCrociate {
        val caselle = schema.caselle[corrente]
        val qui = caselle.indexOf(stato.casella)
        return (caselle.drop(qui + 1) + caselle.take(qui)).firstOrNull { lettera(it) == null }?.let { vai(it, stato.verso) } ?: this
    }

    private fun scrivi(casella: Int, segno: Char): PartitaCrociate {
        val prima = stato.scritte[casella]
        return if (prima == segno || fissa(casella)) this else metti(casella, segno, stato.annulla + Modifica(casella, prima, segno), emptyList())
    }

    private fun metti(casella: Int, segno: Char, annulla: List<Modifica>, ripeti: List<Modifica>) = copy(
        stato = stato.copy(
            scritte = stato.scritte.replaceRange(casella, casella + 1, "$segno"), sbagliate = stato.sbagliate - casella,
            annulla = annulla, ripeti = ripeti,
        ),
    )
}

/** Tutto vuoto, con la prima parola già scelta. */
private fun iniziale(schema: SchemaCrociate) = StatoCrociate(
    scritte = schema.griglia.map { if (it == SchemaCrociate.NERA) it else StatoCrociate.VUOTA }.joinToString(""),
    casella = schema.caselle.first().first(), verso = schema.parole.first().dir,
)
