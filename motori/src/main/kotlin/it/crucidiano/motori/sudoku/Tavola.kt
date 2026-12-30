package it.crucidiano.motori.sudoku

/**
 * Geometria del sudoku. Le caselle vanno da 0 a 80, riga per riga.
 * Le zone sono 27: righe da 0 a 8, colonne da 9 a 17, riquadri da 18 a 26.
 */
object Tavola {
    fun riga(casella: Int) = casella / 9
    fun colonna(casella: Int) = casella % 9
    fun riquadro(casella: Int) = casella / 27 * 3 + casella % 9 / 3

    val zone: List<IntArray> =
        List(9) { r -> IntArray(9) { r * 9 + it } } +
            List(9) { c -> IntArray(9) { it * 9 + c } } +
            List(9) { q -> IntArray(9) { q / 3 * 27 + q % 3 * 3 + it / 3 * 9 + it % 3 } }

    /** Le altre 20 caselle che condividono riga, colonna o riquadro. */
    val vicine: List<IntArray> = List(81) { a -> (0..80).filter { siVedono(a, it) }.toIntArray() }

    fun siVedono(a: Int, b: Int) =
        a != b && (riga(a) == riga(b) || colonna(a) == colonna(b) || riquadro(a) == riquadro(b))
}
