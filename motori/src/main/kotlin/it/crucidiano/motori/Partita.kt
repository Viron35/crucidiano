package it.crucidiano.motori

/** Ciò che serve per salvare ed elencare una partita, uguale nei tre giochi. */
interface Partita {
    val gioco: Gioco
    val livello: Livello
    /** La misura della griglia, per i giochi che ne hanno più di una. */
    val lato: Int? get() = null
    val tema: String? get() = null
    /** Quanto manca alla fine, da 0 a 100. */
    val percentuale: Int
    val aiuti: Int

    /** Vedi [Formato]. */
    fun schemaInTesto(): String
    fun statoInTesto(): String
}
