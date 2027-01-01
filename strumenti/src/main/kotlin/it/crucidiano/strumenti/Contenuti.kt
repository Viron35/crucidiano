package it.crucidiano.strumenti

import it.crucidiano.motori.Archivio
import it.crucidiano.motori.Frase
import it.crucidiano.motori.Livello
import it.crucidiano.motori.Voce
import it.crucidiano.motori.crucipuzzle.Tema
import it.crucidiano.motori.lettere
import java.io.File
import kotlin.system.exitProcess

/** Le materie dell'archivio: i temi del crucipuzzle, due che valgono solo per il tema misto e nessuna, per le sole parole crociate. */
private val materie = Tema.entries.minus(Tema.MISTO).map { it.name.lowercase() } + listOf("generale", "italiano", "")

/** Com'è una definizione difficile. Nelle parole più vecchie non è scritto. */
private val tipi = listOf("ingegno", "conoscenza")

class ContenutiNonValidi(val problemi: List<String>) : Exception(problemi.joinToString("\n"))

/** Legge e controlla i file di [cartella]. Raccoglie tutti i problemi prima di fermarsi. */
fun leggiContenuti(cartella: File): Archivio {
    val problemi = mutableListOf<String>()
    val archivio = Archivio(
        cartella.resolve("parole").listFiles { f -> f.extension == "tsv" }!!.sorted().flatMap { parole(it, problemi) },
        frasi(cartella.resolve("chiavi.tsv"), problemi),
        vietate(cartella.resolve("vietate.tsv"), problemi),
    )
    if (problemi.isNotEmpty()) throw ContenutiNonValidi(problemi)
    return archivio
}

private class Riga(val dove: String, val campi: List<String>)

/** Le righe di un file a colonne, senza l'intestazione. */
private fun righe(file: File, colonne: Int, problemi: MutableList<String>): List<Riga> =
    file.readText().removeSuffix("\n").split('\n').mapIndexed { i, r -> Riga("${file.name}:${i + 1}", r.split('\t')) }.drop(1)
        .filter { r ->
            val difetto = when {
                r.campi.size != colonne -> "servono $colonne colonne, ce ne sono ${r.campi.size}"
                r.campi.any { it != it.trim() || "  " in it } -> "spazi di troppo"
                r.campi.any { c -> c.any { it in "'\"\uFFFD\r" } } -> "carattere sbagliato: servono ’ e «»"
                else -> null
            }
            if (difetto != null) problemi += "${r.dove}: $difetto"
            difetto == null
        }

private fun parole(file: File, problemi: MutableList<String>): List<Voce> {
    val viste = mutableSetOf<Triple<String, String, String>>()
    return righe(file, 7, problemi).groupBy { it.campi[3] to it.campi[0] }.mapNotNull { (chiave, righe) ->
        val (materia, risposta) = chiave
        val (_, testo, notorieta) = righe.first().campi
        for (r in righe) {
            fun controlla(vero: Boolean, difetto: String) { if (!vero) problemi += "${r.dove}: $difetto" }
            controlla(materia in materie, "materia sconosciuta: $materia")
            controlla(risposta.length >= 2 && risposta == lettere(testo), "$risposta non corrisponde a $testo")
            controlla(testo == testo.uppercase() && '.' !in testo, "$testo: serve in maiuscolo e senza punti")
            controlla(r.campi[1] == testo && r.campi[2] == notorieta, "testo o notorietà diversi dalle altre righe di $risposta")
            controlla(notorieta in listOf("1", "2", "3"), "notorietà $notorieta")
            controlla(r.campi[4] in listOf("1", "2", "3"), "livello ${r.campi[4]}")
            controlla(r.campi[5] == "" || r.campi[4] == "3" && r.campi[5] in tipi, "tipo ${r.campi[5]}: solo al livello 3, $tipi")
            controlla(viste.add(Triple(materia, risposta, r.campi[6])), "definizione doppia")
            difetto(risposta, r.campi[6])?.let { controlla(false, "$it: ${r.campi[6]}") }
        }
        if (problemi.isNotEmpty()) null else Voce(
            materia, testo, notorieta.toInt(), righe.groupBy({ Livello.entries[it.campi[4].toInt() - 1] }, { it.campi[6] }),
            righe.filter { it.campi[5] == "ingegno" }.map { it.campi[6] }.toSet(),
        )
    }
}

/** Le regole di una definizione che si possono controllare da sole (SPEC, punto 9.3). */
fun difetto(risposta: String, definizione: String): String? = when {
    definizione.isEmpty() -> "definizione vuota"
    definizione.length > 70 -> "definizione più lunga di 70 caratteri"
    // Restano i puntini e le abbreviazioni: "nel 146 a.C.", "Monsters & Co."
    definizione.endsWith('.') && !Regex(""".*(\.\.\.|(^|\W)([A-Za-z]\.)+|\bCo\.)""").matches(definizione) -> "punto finale"
    risposta.length > 2 && definizione.split(Regex("[^\\p{L}\\p{M}]+")).any { risposta in lettere(it) } -> "contiene la risposta"
    else -> null
}

private fun frasi(file: File, problemi: MutableList<String>): List<Frase> {
    val viste = mutableSetOf<String>()
    return righe(file, 2, problemi).map { r ->
        val (testo, indizio) = r.campi
        val n = lettere(testo).length
        if (n !in 12..25) problemi += "${r.dove}: $n lettere, servono da 12 a 25"
        if (indizio.isEmpty()) problemi += "${r.dove}: manca l'indizio"
        if (!viste.add(lettere(testo))) problemi += "${r.dove}: frase doppia"
        Frase(testo, indizio)
    }
}

private fun vietate(file: File, problemi: MutableList<String>): List<String> = righe(file, 1, problemi).map { r ->
    val parola = r.campi.single()
    if (parola.length < 4 || parola != lettere(parola)) problemi += "${r.dove}: servono almeno 4 lettere maiuscole"
    parola
}

/** Uso: cartella dei contenuti, cartella in cui scrivere l'archivio dell'app. */
fun main(argomenti: Array<String>) {
    val (contenuti, uscita) = argomenti.map(::File)
    try {
        uscita.mkdirs()
        uscita.resolve("archivio.txt").writeText(leggiContenuti(contenuti).inTesto())
    } catch (e: ContenutiNonValidi) {
        System.err.println("Contenuti non validi, ${e.problemi.size} problemi:\n" + e.problemi.take(50).joinToString("\n"))
        exitProcess(1)
    }
}
