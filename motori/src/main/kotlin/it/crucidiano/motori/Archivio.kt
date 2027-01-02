package it.crucidiano.motori

import java.text.Normalizer

/** Le sole lettere, maiuscole e senza accenti, come entrano in una griglia: "Più là" diventa "PIULA". */
fun lettere(testo: String): String =
    if (testo.all { it in 'A'..'Z' }) testo
    else Normalizer.normalize(testo.uppercase(), Normalizer.Form.NFD).filter { it in 'A'..'Z' }

/** Che cos'è una parola, in ordine di preferenza nel crucipuzzle. I verbi sono solo all'infinito. */
enum class Tipo { SOSTANTIVO, PROPRIO, AGGETTIVO, VERBO }

/** Una parola dell'archivio. [testo] ha spazi e accenti; [notorieta] va da 1, nota a tutti, a 3. [materia] può essere vuota. */
data class Voce(
    val materia: String, val testo: String, val notorieta: Int,
    /** Per ogni livello, da Facile a Difficile. Può mancare; le parole solo del crucipuzzle non ne hanno. */
    val definizioni: Map<Livello, List<String>>,
    /** Le definizioni difficili che giocano con le parole; le altre chiedono una conoscenza, o non si sa. */
    val ingegno: Set<String> = emptySet(),
    /** È scritto solo per le parole solo del crucipuzzle. Le altre valgono come sostantivi: quelle con una materia lo sono quasi tutte. */
    val tipo: Tipo = Tipo.SOSTANTIVO,
) {
    val risposta = lettere(testo)
}

/** Ciò che si legge nelle lettere rimaste di un crucipuzzle, con quello che aiuta a indovinarlo. */
data class Frase(val testo: String, val indizio: String)

/**
 * Tutti i contenuti dell'app. Li prepara il modulo `strumenti` dai file di `contenuti`, in un testo solo: quattro parti
 * separate da una riga vuota, una voce per riga, i campi divisi da tabulazioni. Davanti a ogni definizione c'è il livello, o [INGEGNO];
 * dopo la notorietà c'è il tipo, se non è un sostantivo.
 */
data class Archivio(
    val voci: List<Voce>, val frasi: List<Frase>, val vietate: List<String>,
    /** Parole che il crucipuzzle riconosce e non nasconde mai. */
    val riconosciute: List<String> = emptyList(),
) {

    fun inTesto(): String = listOf(
        voci.joinToString("\n") { v ->
            val definizioni = v.definizioni.entries.flatMap { (livello, testi) -> testi.map { (if (it in v.ingegno) INGEGNO else '0' + livello.ordinal) + it } }
            (listOf(v.materia, v.testo, "${v.notorieta}" + (if (v.tipo == Tipo.SOSTANTIVO) "" else v.tipo.ordinal)) + definizioni).joinToString("\t")
        },
        frasi.joinToString("\n") { "${it.testo}\t${it.indizio}" },
        vietate.joinToString("\n"),
        riconosciute.joinToString("\n"),
    ).joinToString("\n\n")

    companion object {
        private const val INGEGNO = 'i'

        fun leggi(testo: String): Archivio {
            val (voci, frasi, vietate, riconosciute) = testo.split("\n\n").map { it.split('\n') }
            return Archivio(
                voci.map { riga ->
                    val campi = riga.split('\t')
                    val definizioni = campi.drop(3)
                    Voce(
                        campi[0], campi[1], campi[2][0] - '0',
                        definizioni.groupBy({ if (it[0] == INGEGNO) Livello.DIFFICILE else Livello.entries[it[0] - '0'] }, { it.substring(1) }),
                        definizioni.filter { it[0] == INGEGNO }.map { it.substring(1) }.toSet(),
                        campi[2].getOrNull(1)?.let { Tipo.entries[it - '0'] } ?: Tipo.SOSTANTIVO,
                    )
                },
                frasi.map { riga -> riga.split('\t').let { Frase(it[0], it[1]) } },
                vietate, riconosciute.filter { it.isNotEmpty() },
            )
        }
    }
}
