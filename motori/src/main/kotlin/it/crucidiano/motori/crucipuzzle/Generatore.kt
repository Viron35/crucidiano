package it.crucidiano.motori.crucipuzzle

import it.crucidiano.motori.Archivio
import it.crucidiano.motori.Frase
import it.crucidiano.motori.Livello
import it.crucidiano.motori.Voce
import it.crucidiano.motori.lettere
import kotlin.random.Random

/**
 * Crea un crucipuzzle: nasconde le parole finché restano poche caselle libere, poi cerca una chiave lunga esattamente
 * quanto quelle. Se qualcosa non torna ricomincia da capo. [evita] sono chiavi uscite da poco, da non ripetere finché
 * ce ne sono altre. Restituisce `null` solo se [interrotto]. Al livello Estremo l'elenco non si vede: le parole sono
 * tutte tra quelle che si possono scoprire da soli.
 */
fun generaCrucipuzzle(
    archivio: Archivio, tema: Tema, lato: Int, livello: Livello, caso: Random,
    evita: Set<String> = emptySet(), interrotto: () -> Boolean = { false },
): SchemaCrucipuzzle? {
    val voci = archivio.voci.filter { tema.comprende(it.materia) }
    val raccolta = Raccolta(
        voci.filter { it.risposta.length in 3..lato && it.risposta != it.risposta.reversed() && (livello != Livello.ESTREMO || it.scopribile) }
            .distinctBy { it.risposta },
    )
    val chiavi = (if (lato == 8) paroleChiave(voci, livello) else archivio.frasi).let { tutte ->
        val per = { frasi: List<Frase> -> frasi.groupBy { lettere(it.testo).length } }
        // Una lunghezza senza più chiavi nuove riprende le vecchie.
        per(tutte) + per(tutte.filter { it.testo !in evita })
    }
    while (!interrotto()) {
        val tentativo = Tentativo(raccolta, chiavi, lato, livello, caso)
        val chiave = tentativo.componi() ?: continue
        if (tentativo.vietata(archivio.vietate)) continue
        return SchemaCrucipuzzle(
            livello = livello, tema = tema, lato = lato, griglia = tentativo.griglia.concatToString(),
            parole = tentativo.parole.sortedBy { it.p }, chiave = Chiave(chiave.testo, chiave.indizio),
        )
    }
    return null
}

/** Una parola sola, non troppo corta e conosciuta da tanti. */
private val Voce.scopribile get() = risposta.length == testo.length && risposta.length >= MINIMA_FUORI && notorieta <= 2

/** Nella griglia piccola la chiave è una parola del tema, con una definizione adatta al livello. */
private fun paroleChiave(voci: List<Voce>, livello: Livello): List<Frase> {
    val definite = livello.coerceAtMost(Livello.DIFFICILE)
    return voci.filter { it.risposta.length in 4..10 && it.notorieta <= definite.ordinal + 1 }
        .flatMap { v -> v.definizioni[definite].orEmpty().map { Frase(v.testo, it) } }
}

/** Le parole ordinate per lunghezza e per lettera in ogni posizione: trova in fretta quelle che entrano in uno spazio. */
private class Raccolta(val voci: List<Voce>) {
    private val perLunghezza = voci.groupBy { it.risposta.length }
    private val perLettera = voci.flatMap { v -> v.risposta.mapIndexed { i, l -> Triple(v.risposta.length, i, l) to v } }
        .groupBy({ it.first }, { it.second })

    /** [spazio] contiene le lettere già scritte, [LIBERA] nelle altre caselle. */
    fun adatte(spazio: CharArray): List<Voce> {
        val scritte = spazio.indices.filter { spazio[it] != LIBERA }
        val base = scritte.map { perLettera[Triple(spazio.size, it, spazio[it])].orEmpty() }.minByOrNull { it.size }
            ?: return perLunghezza[spazio.size].orEmpty()
        return base.filter { v -> scritte.all { v.risposta[it] == spazio[it] } }
    }
}

/** Tra due parole a caso la più conosciuta: le rare escono ancora, ma meno. Se lo sono allo stesso modo, decide il tipo. */
private fun List<Voce>.unaNota(caso: Random): Voce = minOf(random(caso), random(caso), compareBy({ it.notorieta }, { it.tipo }))

private const val LIBERA = ' '

private class Tentativo(
    private val raccolta: Raccolta, private val chiavi: Map<Int, List<Frase>>, private val lato: Int, livello: Livello,
    private val caso: Random,
) {
    private val direzioni = livello.direzioni
    val griglia = CharArray(lato * lato) { LIBERA }
    val parole = mutableListOf<Nascosta>()

    fun componi(): Frase? {
        parolePrincipali()
        // Mirare alla lunghezza di una chiave a caso fa uscire tutte le chiavi con la stessa frequenza.
        riempi(finoA = lettere(chiavi.values.flatten().random(caso).testo).length)
        val libere = griglia.indices.filter { griglia[it] == LIBERA }
        val chiave = chiavi[libere.size].orEmpty().filter { !legata(lettere(it.testo)) }.randomOrNull(caso) ?: return null
        lettere(chiave.testo).forEachIndexed { i, l -> griglia[libere[i]] = l }
        return chiave.takeIf { parole.all { p -> letture(p.p).count() == 1 } }
    }

    /** Le prime parole vanno dove incrociano di più quelle già scritte. */
    private fun parolePrincipali() {
        repeat(400) {
            if (parole.size >= lato * 9 / 10) return
            val voce = raccolta.voci.unaNota(caso)
            val p = voce.risposta
            if (legata(p)) return@repeat
            posti(p.length)
                .filter { (r, c, dir) -> entra(p, r, c, dir) }
                .maxByOrNull { (r, c, dir) ->
                    3 * spazio(p.length, r, c, dir).count { it != LIBERA } + 2 * caso.nextDouble() + 2 * vantaggio(dir)
                }
                ?.let { (r, c, dir) -> scrivi(voce, r, c, dir) }
        }
    }

    /** Riempie i buchi: per ogni casella libera cerca una parola che ci passi sopra. */
    private fun riempi(finoA: Int) {
        val senzaParole = mutableSetOf<Int>()
        while (griglia.count { it == LIBERA } > finoA) {
            val casella = griglia.indices.filter { griglia[it] == LIBERA && it !in senzaParole }.randomOrNull(caso) ?: return
            val scelta = direzioni.shuffled(caso).flatMap { proposte(casella, it) }.maxByOrNull { it.punti }
            if (scelta == null) senzaParole += casella else with(scelta) { scrivi(voce, r, c, dir) }
        }
    }

    private class Proposta(val voce: Voce, val r: Int, val c: Int, val dir: Direzione, val punti: Double)

    /** Alcune parole che passano per [casella] in quella direzione, le più lunghe per prime: oltre le 7 lettere l'elenco si accorcia. */
    private fun proposte(casella: Int, dir: Direzione): List<Proposta> {
        val quante = 40 / direzioni.size + 2 // ogni direzione ha la sua parte
        val trovate = mutableListOf<Proposta>()
        for (n in minOf(lato, 7) downTo 3) for (prima in 0 until n) {
            if (trovate.size == quante) return trovate
            val r = casella / lato - dir.dr * prima
            val c = casella % lato - dir.dc * prima
            if (!dentro(r, c) || !dentro(r + dir.dr * (n - 1), c + dir.dc * (n - 1))) continue
            val spazio = spazio(n, r, c, dir)
            val adatte = raccolta.adatte(spazio)
            val voce = (0 until minOf(6, adatte.size)).firstNotNullOfOrNull { adatte.unaNota(caso).takeIf { !legata(it.risposta) } }
                ?: continue
            trovate += Proposta(voce, r, c, dir, spazio.count { it == LIBERA } + caso.nextDouble() + vantaggio(dir))
        }
        return trovate
    }

    /** Vicino ai bordi le diagonali sono corte: senza un aiuto uscirebbero poco. */
    private fun vantaggio(dir: Direzione) = if (dir.diagonale) 0.4 else 0.0

    /** Vero se la parola ne contiene una già scritta o ne fa parte, in un verso o nell'altro. */
    private fun legata(p: String) = parole.any { (_, q) ->
        val inverso = q.reversed()
        p in q || q in p || p in inverso || inverso in p
    }

    private fun dentro(r: Int, c: Int) = r in 0 until lato && c in 0 until lato

    private fun posti(n: Int, direzioni: List<Direzione> = this.direzioni) = sequence {
        for (r in 0 until lato) for (c in 0 until lato) for (dir in direzioni) {
            if (dentro(r + dir.dr * (n - 1), c + dir.dc * (n - 1))) yield(Triple(r, c, dir))
        }
    }

    private fun spazio(n: Int, r: Int, c: Int, dir: Direzione) =
        CharArray(n) { griglia[(r + dir.dr * it) * lato + c + dir.dc * it] }

    private fun entra(p: String, r: Int, c: Int, dir: Direzione): Boolean {
        val spazio = spazio(p.length, r, c, dir)
        return spazio.indices.all { spazio[it] == LIBERA || spazio[it] == p[it] } && LIBERA in spazio
    }

    private fun scrivi(voce: Voce, r: Int, c: Int, dir: Direzione) {
        val nuova = Nascosta(voce.testo, voce.risposta, r, c, dir)
        nuova.caselle(lato).forEachIndexed { i, casella -> griglia[casella] = nuova.p[i] }
        parole += nuova
    }

    /** Tutti i punti della griglia in cui si legge [p], nelle 8 direzioni. */
    private fun letture(p: String) = posti(p.length, Direzione.entries).filter { (r, c, dir) ->
        p.indices.all { griglia[(r + dir.dr * it) * lato + c + dir.dc * it] == p[it] }
    }

    /** Vero se da qualche parte si legge una parola vietata, a meno che faccia parte di una dell'elenco, come in PENELOPE. */
    fun vietata(vietate: List<String>) = vietate.any { v ->
        letture(v).any { (r, c, dir) ->
            val caselle = Nascosta(v, v, r, c, dir).caselle(lato)
            parole.none { it.caselle(lato).containsAll(caselle) }
        }
    }
}
