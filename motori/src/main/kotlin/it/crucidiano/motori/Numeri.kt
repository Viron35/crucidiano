package it.crucidiano.motori

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private val unita = listOf(
    "zero", "uno", "due", "tre", "quattro", "cinque", "sei", "sette", "otto", "nove", "dieci", "undici", "dodici",
    "tredici", "quattordici", "quindici", "sedici", "diciassette", "diciotto", "diciannove",
)
private val decine = listOf("", "", "venti", "trenta", "quaranta", "cinquanta", "sessanta", "settanta", "ottanta", "novanta")

/** Da 0 a 99, come si scrivono in un articolo: ventuno, ventotto, ventitré. */
fun inLettere(n: Int): String {
    require(n in 0..99)
    if (n < 20) return unita[n]
    val decina = decine[n / 10]
    return when (val resto = n % 10) {
        0 -> decina
        1, 8 -> decina.dropLast(1) + unita[resto]
        3 -> decina + "tré"
        else -> decina + unita[resto]
    }
}

/** "al 45", ma "all’80", "all’8", "all’11": come si dice una percentuale. */
fun alla(percento: Int) = if (percento in setOf(1, 8, 11) || percento in 80..89) "all’$percento" else "al $percento"

/** Un tempo di gioco come si direbbe a voce: "12 minuti e 31 secondi", "1 ora e 5 minuti". */
fun durata(millisecondi: Long): String {
    fun conta(n: Long, uno: String, tanti: String) = if (n == 1L) "1 $uno" else "$n $tanti"
    val secondi = millisecondi / 1000
    val (ore, minuti, resto) = listOf(secondi / 3600, secondi / 60 % 60, secondi % 60)
    val parti = when {
        ore > 0 -> listOf(conta(ore, "ora", "ore"), conta(minuti, "minuto", "minuti").takeIf { minuti > 0 })
        minuti > 0 -> listOf(conta(minuti, "minuto", "minuti"), conta(resto, "secondo", "secondi").takeIf { resto > 0 })
        else -> listOf(conta(resto, "secondo", "secondi"))
    }
    return parti.filterNotNull().joinToString(" e ")
}

/** Il cronometro sullo schermo: 0:05, 12:31, 1:05:09. */
fun orologio(millisecondi: Long): String {
    val secondi = millisecondi / 1000
    val coda = (secondi % 60).toString().padStart(2, '0')
    val minuti = secondi / 60 % 60
    return if (secondi < 3600) "$minuti:$coda" else "${secondi / 3600}:${minuti.toString().padStart(2, '0')}:$coda"
}

/** Il giorno come si legge in un elenco: "Oggi", "Ieri", "Martedì 29 dicembre". L'anno si dice solo se non è questo. */
fun giorno(quale: LocalDate, oggi: LocalDate): String = when (quale) {
    oggi -> "Oggi"
    oggi.minusDays(1) -> "Ieri"
    else -> DateTimeFormatter.ofPattern(if (quale.year == oggi.year) "EEEE d MMMM" else "EEEE d MMMM yyyy", Locale.ITALIAN)
        .format(quale).replaceFirstChar(Char::uppercaseChar)
}
