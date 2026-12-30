package it.crucidiano.app.sudoku

import it.crucidiano.app.impostazioni.Impostazioni
import it.crucidiano.motori.sudoku.Gradino
import it.crucidiano.motori.sudoku.PartitaSudoku
import it.crucidiano.motori.sudoku.Passo
import it.crucidiano.motori.sudoku.Tavola
import it.crucidiano.motori.sudoku.Tecnica
import it.crucidiano.motori.sudoku.dove

/**
 * Che cosa risalta sulla griglia: [ombra] è il fondo leggero, [forte] quello più scuro, [cifra] si scrive in grassetto.
 * [ragionamento] è il passo di cui mostrare i candidati, quando un aiuto spiega perché.
 */
class Risalto(
    val ombra: Set<Int> = emptySet(), val forte: Set<Int> = emptySet(), val cifra: Int = 0, val ragionamento: Passo? = null,
)

fun risalto(partita: PartitaSudoku, impostazioni: Impostazioni): Risalto {
    val stato = partita.stato
    fun uguali(cifra: Int) = if (cifra == 0) emptySet() else (0..80).filter { partita.cifra(it) == cifra }.toSet()
    fun caselle(zone: List<Int>) = zone.flatMap { Tavola.zone[it].asList() }.toSet()

    val aiuto = stato.aiuto?.takeIf { it.aperto }
    val passo = aiuto?.passo
    if (passo == null) {
        val cifra = if (impostazioni.cifreUguali) stato.attiva ?: stato.selezione?.let(partita::cifra) ?: 0 else 0
        val zona = stato.selezione?.takeIf { impostazioni.zona }?.let { Tavola.vicine[it].toSet() + it }
        return Risalto(zona.orEmpty(), uguali(cifra), cifra)
    }
    return when (aiuto.gradino) {
        Gradino.DOVE -> Risalto(forte = caselle(passo.dove))
        Gradino.PERCHE -> {
            val zone = caselle(passo.zone.ifEmpty { passo.dove })
            when (passo.tecnica) {
                Tecnica.ULTIMA_CASELLA -> Risalto(zone)
                // La casella non si indica: si vede da sé, guardando dove sono già le cifre uguali.
                Tecnica.SINGOLO_NASCOSTO_RIQUADRO, Tecnica.SINGOLO_NASCOSTO_LINEA ->
                    Risalto(zone, uguali(passo.cifre[0]), passo.cifre[0])
                else -> Risalto(zone, passo.caselle.toSet(), ragionamento = passo.takeIf { it.scrivi == null })
            }
        }
        Gradino.MOSSA -> Risalto(forte = passo.togli.map { it.casella }.toSet())
    }
}
