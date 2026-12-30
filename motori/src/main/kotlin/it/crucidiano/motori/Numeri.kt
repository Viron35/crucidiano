package it.crucidiano.motori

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
