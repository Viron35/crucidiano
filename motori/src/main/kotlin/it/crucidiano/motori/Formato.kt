package it.crucidiano.motori

import it.crucidiano.motori.sudoku.SchemaSudoku
import it.crucidiano.motori.sudoku.StatoSudoku
import kotlinx.serialization.json.Json

/** Una partita salvata che non si riesce a leggere. Non va mai cancellata da sola. */
class PartitaIlleggibile(causa: Throwable) : Exception("Partita illeggibile", causa)

/** Conversione in testo di schemi e stati. Ogni testo porta la versione `v`; le vecchie si leggono sempre. */
object Formato {
    private val json = Json { encodeDefaults = true }

    fun scrivi(schema: SchemaSudoku) = json.encodeToString(schema)
    fun scrivi(stato: StatoSudoku) = json.encodeToString(stato)

    fun leggiSchemaSudoku(testo: String): SchemaSudoku =
        leggi { json.decodeFromString<SchemaSudoku>(testo).also { require(it.v == 1 && it.gioco == "sudoku") } }

    fun leggiStatoSudoku(testo: String): StatoSudoku =
        leggi {
            json.decodeFromString<StatoSudoku>(testo).also { s ->
                require(s.v == 1 && (s.selezione ?: 0) in 0..80)
                require((s.annulla + s.ripeti).all { mossa -> mossa.all { it.c in 0..80 } })
            }
        }

    private inline fun <T> leggi(azione: () -> T): T =
        try { azione() } catch (e: IllegalArgumentException) { throw PartitaIlleggibile(e) }
}
