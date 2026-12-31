package it.crucidiano.motori

import java.text.Normalizer

/** Le sole lettere, maiuscole e senza accenti, come entrano in una griglia: "Più là" diventa "PIULA". */
fun lettere(testo: String): String =
    if (testo.all { it in 'A'..'Z' }) testo
    else Normalizer.normalize(testo.uppercase(), Normalizer.Form.NFD).filter { it in 'A'..'Z' }

/** Una parola dell'archivio. [testo] ha spazi e accenti; [notorieta] va da 1, nota a tutti, a 3. [materia] può essere vuota. */
data class Voce(
    val materia: String, val testo: String, val notorieta: Int,
    /** Per ogni livello, da Facile a Difficile. Può mancare. */
    val definizioni: Map<Livello, List<String>>,
) {
    val risposta = lettere(testo)
}

/** Ciò che si legge nelle lettere rimaste di un crucipuzzle, con quello che aiuta a indovinarlo. */
data class Frase(val testo: String, val indizio: String)

/**
 * Tutti i contenuti dell'app. Li prepara il modulo `strumenti` dai file di `contenuti`, in un testo solo: tre parti
 * separate da una riga vuota, una voce per riga, i campi divisi da tabulazioni.
 */
data class Archivio(val voci: List<Voce>, val frasi: List<Frase>, val vietate: List<String>) {

    fun inTesto(): String = listOf(
        voci.joinToString("\n") { v ->
            val definizioni = v.definizioni.entries.flatMap { (livello, testi) -> testi.map { "${livello.ordinal}$it" } }
            (listOf(v.materia, v.testo, "${v.notorieta}") + definizioni).joinToString("\t")
        },
        frasi.joinToString("\n") { "${it.testo}\t${it.indizio}" },
        vietate.joinToString("\n"),
    ).joinToString("\n\n")

    companion object {
        fun leggi(testo: String): Archivio {
            val (voci, frasi, vietate) = testo.split("\n\n").map { it.split('\n') }
            return Archivio(
                voci.map { riga ->
                    val campi = riga.split('\t')
                    Voce(
                        campi[0], campi[1], campi[2].toInt(),
                        campi.drop(3).groupBy({ Livello.entries[it[0].digitToInt()] }, { it.substring(1) }),
                    )
                },
                frasi.map { riga -> riga.split('\t').let { Frase(it[0], it[1]) } },
                vietate,
            )
        }
    }
}
