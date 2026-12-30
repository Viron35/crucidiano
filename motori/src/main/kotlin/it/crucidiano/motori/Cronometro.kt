package it.crucidiano.motori

/**
 * Il tempo di gioco. Scorre solo tra [riprendi] e [ferma], e si ferma da solo dopo [PAUSA] senza tocchi.
 * Gli istanti sono millisecondi di un orologio che non torna indietro.
 */
data class Cronometro(private val accumulato: Long = 0, private val da: Long? = null, private val ultimoTocco: Long = 0) {
    fun riprendi(ora: Long) = Cronometro(tempo(ora), ora, ora)
    fun ferma(ora: Long) = Cronometro(tempo(ora))

    /** Un tocco dopo la pausa fa ripartire il tempo da adesso. */
    fun tocco(ora: Long) = if (da == null) this else if (scorre(ora)) copy(ultimoTocco = ora) else riprendi(ora)

    fun scorre(ora: Long) = da != null && ora < ultimoTocco + PAUSA
    fun tempo(ora: Long) = accumulato + if (da == null) 0 else minOf(ora, ultimoTocco + PAUSA) - da

    companion object {
        const val PAUSA = 5 * 60_000L
    }
}
