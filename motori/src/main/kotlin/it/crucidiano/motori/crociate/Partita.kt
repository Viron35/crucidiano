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
    val v: Int = 1,
    /** Una lettera per casella della griglia: maiuscola a penna, minuscola a matita, [VUOTA] se non c'è. */
    val scritte: String,
    val casella: Int,
    val verso: Verso,
    val matita: Boolean = false,
    val annulla: List<Modifica> = emptyList(),
    val ripeti: List<Modifica> = emptyList(),
) {
    companion object {
        const val VUOTA = '.'
    }
}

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
}

data class PartitaCrociate(val schema: SchemaCrociate, val stato: StatoCrociate = iniziale(schema)) : Partita {
    override val gioco get() = Gioco.CROCIATE
    override val livello get() = schema.livello
    override val lato get() = schema.lato
    override val aiuti get() = 0
    override fun schemaInTesto() = Formato.scrivi(schema)
    override fun statoInTesto() = Formato.scrivi(stato)

    /** La lettera scritta, sempre maiuscola, o `null` se la casella è vuota o nera. */
    fun lettera(casella: Int): Char? = stato.scritte[casella].takeIf { it.isLetter() }?.uppercaseChar()
    fun aMatita(casella: Int) = stato.scritte[casella].isLowerCase()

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

    fun applica(mossa: Mossa): PartitaCrociate = when (mossa) {
        is Mossa.Tocca -> when {
            schema.griglia[mossa.casella] == SchemaCrociate.NERA -> this
            mossa.casella == stato.casella -> applica(Mossa.CambiaVerso)
            else -> vai(mossa.casella, stato.verso)
        }
        Mossa.CambiaVerso -> vai(stato.casella, stato.verso.altro)
        is Mossa.Scegli -> scegli(mossa.parola)
        Mossa.Precedente -> scegli((corrente - 1).mod(schema.parole.size))
        Mossa.Successiva -> scegli((corrente + 1).mod(schema.parole.size))
        is Mossa.Lettera -> scrivi(stato.casella, if (stato.matita) mossa.lettera.lowercaseChar() else mossa.lettera).avanti()
        Mossa.Cancella -> if (lettera(stato.casella) != null) scrivi(stato.casella, StatoCrociate.VUOTA) else {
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
        return if (prima == segno) this else metti(casella, segno, stato.annulla + Modifica(casella, prima, segno), emptyList())
    }

    private fun metti(casella: Int, segno: Char, annulla: List<Modifica>, ripeti: List<Modifica>) = copy(
        stato = stato.copy(scritte = stato.scritte.replaceRange(casella, casella + 1, "$segno"), annulla = annulla, ripeti = ripeti),
    )
}

/** Tutto vuoto, con la prima parola già scelta. */
private fun iniziale(schema: SchemaCrociate) = StatoCrociate(
    scritte = schema.griglia.map { if (it == SchemaCrociate.NERA) it else StatoCrociate.VUOTA }.joinToString(""),
    casella = schema.caselle.first().first(), verso = schema.parole.first().dir,
)
