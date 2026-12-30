package it.crucidiano.motori.sudoku

import it.crucidiano.motori.Formato
import it.crucidiano.motori.Gioco
import it.crucidiano.motori.Livello
import it.crucidiano.motori.Partita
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

/** L'aiuto chiesto per ultimo. Senza [passo] vuol dire che prima c'è un errore da correggere. */
@Serializable
data class Aiuto(val passo: Passo?, val gradino: Gradino = Gradino.DOVE, val aperto: Boolean = true)

/** Dove guardare, perché, e la mossa già eseguita. */
enum class Gradino { DOVE, PERCHE, MOSSA }

/**
 * Tutto ciò che il giocatore ha fatto. Il contenuto di una casella è un numero solo:
 * la cifra a penna nei 4 bit bassi, le note in quelli sopra. Vedi [cifra] e [note].
 */
@Serializable
data class StatoSudoku(
    val v: Int = 2,
    val caselle: List<Int> = List(81) { 0 },
    val selezione: Int? = null,
    val matita: Boolean = false,
    val annulla: List<List<Modifica>> = emptyList(),
    val ripeti: List<List<Modifica>> = emptyList(),
    /** La cifra tenuta attiva: ogni casella toccata la riceve. */
    val attiva: Int? = null,
    /** Le caselle segnate da Verifica. Vuoto: verificato, nessun errore. `null`: da verificare. */
    val sbagliate: Set<Int>? = null,
    /** Le caselle scritte dagli aiuti: sono stampate e non si modificano. */
    val stampate: Set<Int> = emptySet(),
    /** Le cifre che gli aiuti hanno escluso da ogni casella, come maschera. Senza, l'aiuto si ripeterebbe. */
    val escluse: List<Int> = List(81) { 0 },
    /** Quanti aiuti sono stati chiesti. I tre gradini dello stesso aiuto contano una volta sola. */
    val aiuti: Int = 0,
    val aiuto: Aiuto? = null,
) {
    init {
        require(caselle.size == 81 && escluse.size == 81) { "Stato non valido" }
    }
}

sealed interface Mossa {
    data class Seleziona(val casella: Int) : Mossa
    data class Cifra(val cifra: Int) : Mossa
    /** Pressione lunga: tiene attiva la cifra, o la rilascia se lo era già. */
    data class Tieni(val cifra: Int) : Mossa
    data object Cancella : Mossa
    data object CambiaMatita : Mossa
    data object RiempiNote : Mossa
    data object Annulla : Mossa
    data object Ripeti : Mossa
    data object Verifica : Mossa
    data object ChiediAiuto : Mossa
    /** Il gradino successivo dell'aiuto aperto. */
    data object AvanzaAiuto : Mossa
    data object ChiudiAiuto : Mossa
}

/** Schema e stato insieme: è ciò che si vede sullo schermo. */
data class PartitaSudoku(val schema: SchemaSudoku, val stato: StatoSudoku = StatoSudoku()) : Partita {
    override val gioco get() = Gioco.SUDOKU
    override val livello get() = schema.livello
    override val aiuti get() = stato.aiuti
    override fun schemaInTesto() = Formato.scrivi(schema)
    override fun statoInTesto() = Formato.scrivi(stato)

    /** La cifra visibile, data o scritta a penna; 0 se non c'è. */
    fun cifra(casella: Int) = schema.data(casella).takeIf { it != 0 } ?: (stato.caselle[casella] and 15)
    fun note(casella: Int): List<Int> = (stato.caselle[casella] shr 4).cifre()
    fun data(casella: Int) = schema.data(casella) != 0
    fun fissa(casella: Int) = data(casella) || casella in stato.stampate

    /** Le cifre ancora possibili secondo le regole e gli aiuti già ricevuti, senza guardare le note. */
    fun candidati(casella: Int): List<Int> = maschera(casella).cifre()
    private fun maschera(casella: Int): Int {
        if (cifra(casella) != 0) return 0
        val viste = Tavola.vicine[casella].fold(0) { m, v -> if (cifra(v) == 0) m else m or bit(cifra(v)) }
        return TUTTE and (viste or stato.escluse[casella]).inv()
    }

    val vuote: Int get() = (0..80).count { cifra(it) == 0 }
    val risolta: Boolean get() = (0..80).all { cifra(it) == schema.giusta(it) }

    /** Quanta parte delle caselle da riempire è stata riempita, da 0 a 100. */
    override val percentuale: Int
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

    /** Le cifre scritte dal giocatore che non sono quelle della soluzione. */
    val errori: Set<Int>
        get() = (0..80).filterTo(mutableSetOf()) { cifra(it) != 0 && cifra(it) != schema.giusta(it) }

    fun applica(mossa: Mossa): PartitaSudoku = copy(
        stato = when (mossa) {
            is Mossa.Seleziona -> copy(stato = stato.copy(selezione = mossa.casella))
                .let { if (stato.attiva == null) it.stato else it.inserisci(stato.attiva) }
            is Mossa.Tieni -> stato.copy(attiva = mossa.cifra.takeIf { it != stato.attiva })
            is Mossa.Cifra -> when (stato.attiva) {
                null -> inserisci(mossa.cifra)
                mossa.cifra -> stato.copy(attiva = null)
                else -> stato.copy(attiva = mossa.cifra)
            }
            Mossa.CambiaMatita -> stato.copy(matita = !stato.matita)
            Mossa.Cancella -> modifica(cancella())
            Mossa.RiempiNote -> modifica(riempiNote())
            Mossa.Annulla -> scorri(indietro = true)
            Mossa.Ripeti -> scorri(indietro = false)
            Mossa.Verifica -> stato.copy(sbagliate = errori, aiuto = null)
            Mossa.ChiediAiuto -> chiediAiuto()
            Mossa.AvanzaAiuto -> avanzaAiuto()
            Mossa.ChiudiAiuto -> stato.copy(
                aiuto = stato.aiuto?.takeIf { it.passo != null && it.gradino != Gradino.MOSSA }?.copy(aperto = false),
            )
        },
    )

    private val modificabile get() = stato.selezione?.takeIf { !fissa(it) }

    private fun inserisci(cifra: Int) = modifica(if (stato.matita) segna(cifra) else scrivi(cifra))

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

    private fun riempiNote() =
        (0..80).filter { cifra(it) == 0 }.map { Modifica(it, stato.caselle[it], maschera(it) shl 4) }

    private fun modifica(modifiche: List<Modifica>): StatoSudoku {
        val vere = modifiche.filter { it.da != it.a }
        if (vere.isEmpty()) return stato
        return stato.con(vere) { it.a }.copy(annulla = stato.annulla.plusElement(vere), ripeti = emptyList())
    }

    /** Va fino al primo cambiamento visibile: se un aiuto ha già coperto una mossa, il tocco sembrerebbe perso. */
    private fun scorri(indietro: Boolean): StatoSudoku {
        var s = stato
        while (true) {
            val ultima = (if (indietro) s.annulla else s.ripeti).lastOrNull() ?: return s
            val dopo = s.con(ultima) { s.senzaEscluse(it.c, if (indietro) it.da else it.a) }
            val cambiata = dopo.caselle != s.caselle
            s = if (indietro) {
                dopo.copy(annulla = s.annulla.dropLast(1), ripeti = s.ripeti.plusElement(ultima))
            } else {
                dopo.copy(annulla = s.annulla.plusElement(ultima), ripeti = s.ripeti.dropLast(1))
            }
            if (cambiata) return s
        }
    }

    private fun chiediAiuto(): StatoSudoku {
        if (errori.isNotEmpty()) return stato.copy(aiuto = Aiuto(passo = null))
        val corrente = stato.aiuto?.takeIf { it.passo != null && it.gradino != Gradino.MOSSA }
        // Chi ha letto il perché e ha tolto da sé le note vuole il passo successivo, non lo stesso.
        val fatto = corrente?.passo?.takeIf { corrente.gradino == Gradino.PERCHE && giaTolte(it) }
        if (corrente != null && fatto == null) return stato.copy(aiuto = corrente.copy(aperto = true))
        val base = if (fatto == null) stato else stato.escludi(fatto.togli)
        val passo = copy(stato = base).prossimoPasso() ?: return stato
        return base.copy(aiuto = Aiuto(passo), aiuti = base.aiuti + 1, sbagliate = null)
    }

    /** Il ragionamento più semplice disponibile adesso. Ha senso solo se non ci sono errori. */
    private fun prossimoPasso() = Risolutore(IntArray(81) { cifra(it) }, stato.escluse).prossimo()

    private fun giaTolte(passo: Passo) = passo.togli.isNotEmpty() &&
        passo.togli.all { note(it.casella).isNotEmpty() && it.cifra !in note(it.casella) }

    private fun avanzaAiuto(): StatoSudoku {
        val aiuto = stato.aiuto ?: return stato
        val passo = aiuto.passo ?: return stato
        return when (aiuto.gradino) {
            Gradino.DOVE -> stato.copy(aiuto = aiuto.copy(gradino = Gradino.PERCHE))
            Gradino.PERCHE -> esegui(passo).copy(aiuto = aiuto.copy(gradino = Gradino.MOSSA), sbagliate = null)
            Gradino.MOSSA -> stato
        }
    }

    /** La mossa di un aiuto: non passa da Annulla. */
    private fun esegui(passo: Passo): StatoSudoku {
        passo.scrivi?.let { (casella, cifra) ->
            return stato.copy(
                caselle = stato.caselle.toMutableList().also { it[casella] = cifra },
                stampate = stato.stampate + casella, selezione = casella,
            ).escludi(Tavola.vicine[casella].map { Segno(it, cifra) })
        }
        // Chi non usa le note deve comunque vedere che cosa resta possibile.
        val nuove = stato.caselle.toMutableList()
        for ((casella) in passo.togli) if (nuove[casella] == 0) nuove[casella] = maschera(casella) shl 4
        return stato.copy(caselle = nuove).escludi(passo.togli)
    }
}

private const val TUTTE = 0b111111111

/** Toglie i segni dalle note e se li ricorda. */
private fun StatoSudoku.escludi(segni: List<Segno>): StatoSudoku {
    val nuove = caselle.toMutableList()
    val fuori = escluse.toMutableList()
    for ((casella, cifra) in segni) {
        nuove[casella] = nuove[casella] and (bit(cifra) shl 4).inv()
        fuori[casella] = fuori[casella] or bit(cifra)
    }
    return copy(caselle = nuove, escluse = fuori)
}

/** Le note escluse da un aiuto non tornano con Annulla e Ripeti. Una cifra a penna resta com'è. */
private fun StatoSudoku.senzaEscluse(casella: Int, contenuto: Int) =
    if (contenuto and 15 != 0) contenuto else contenuto and (escluse[casella] shl 4).inv()

/** Cambia le caselle, tranne quelle stampate, e toglie i segni e gli aiuti che non valgono più. */
private inline fun StatoSudoku.con(modifiche: List<Modifica>, valore: (Modifica) -> Int): StatoSudoku {
    val nuove = caselle.toMutableList()
    for (m in modifiche) if (m.c !in stampate) nuove[m.c] = valore(m)
    val cambiate = (0..80).filter { nuove[it] != caselle[it] }
    if (cambiate.isEmpty()) return this
    val cifre = cambiate.any { nuove[it] and 15 != caselle[it] and 15 }
    return copy(
        caselle = nuove,
        sbagliate = sbagliate?.minus(cambiate.toSet())?.ifEmpty { null },
        aiuto = aiuto?.takeIf { !cifre && it.gradino != Gradino.MOSSA },
    )
}
