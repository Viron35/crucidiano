package it.crucidiano.motori

import it.crucidiano.motori.crociate.PartitaCrociate
import it.crucidiano.motori.crociate.SchemaCrociate
import it.crucidiano.motori.crociate.StatoCrociate
import it.crucidiano.motori.crucipuzzle.PartitaCrucipuzzle
import it.crucidiano.motori.crucipuzzle.SchemaCrucipuzzle
import it.crucidiano.motori.crucipuzzle.StatoCrucipuzzle
import it.crucidiano.motori.crucipuzzle.tratto
import it.crucidiano.motori.sudoku.PartitaSudoku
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
    fun scrivi(schema: SchemaCrucipuzzle) = json.encodeToString(schema)
    fun scrivi(stato: StatoCrucipuzzle) = json.encodeToString(stato)
    fun scrivi(schema: SchemaCrociate) = json.encodeToString(schema)
    fun scrivi(stato: StatoCrociate) = json.encodeToString(stato)

    /** Lancia [PartitaIlleggibile] se uno dei due testi è rovinato. */
    fun leggi(gioco: Gioco, schema: String, stato: String): Partita = when (gioco) {
        Gioco.SUDOKU -> PartitaSudoku(leggiSchemaSudoku(schema), leggiStatoSudoku(stato))
        Gioco.CRUCIPUZZLE -> leggi { crucipuzzle(schema, stato) }
        Gioco.CROCIATE -> leggi { crociate(schema, stato) }
    }

    private fun crociate(testoSchema: String, testoStato: String): PartitaCrociate {
        val schema = json.decodeFromString<SchemaCrociate>(testoSchema)
        val stato = json.decodeFromString<StatoCrociate>(testoStato)
        // La versione 1 (0.6.0) non aveva verifica, aiuti e segnalazioni: valgono quelli iniziali.
        require(schema.v == 1 && schema.gioco == "crociate" && stato.v in 1..2)
        fun ammesso(segno: Char) = segno in 'A'..'Z' || segno in 'a'..'z' || segno == StatoCrociate.VUOTA
        require(stato.scritte.length == schema.griglia.length)
        require(schema.griglia.indices.all { if (it in schema.bianche) ammesso(stato.scritte[it]) else stato.scritte[it] == SchemaCrociate.NERA })
        require((stato.annulla + stato.ripeti).all { it.c in schema.bianche && ammesso(it.da) && ammesso(it.a) })
        require(schema.parola(stato.casella, stato.verso) != null)
        require(stato.sbagliate.all { it in schema.bianche } && stato.svelate.all { it in schema.bianche && stato.scritte[it] == schema.griglia[it] })
        require((stato.viste + stato.segnalate).all { (parola, _) -> parola in schema.parole.indices } && stato.viste.values.none { it.isEmpty() })
        for (scelte in listOf(stato.viste, stato.segnalate)) require(scelte.all { (parola, quali) -> quali.all { it in 0..schema.parole[parola].altre.size } })
        return PartitaCrociate(schema, stato.copy(v = 2))
    }

    private fun crucipuzzle(testoSchema: String, testoStato: String): PartitaCrucipuzzle {
        val schema = json.decodeFromString<SchemaCrucipuzzle>(testoSchema)
        val stato = json.decodeFromString<StatoCrucipuzzle>(testoStato)
        // La versione 1 (0.4.0) non aveva la chiave da scrivere e gli aiuti, la 2 le parole fuori elenco: valgono quelli iniziali.
        require(schema.v == 1 && schema.gioco == "crucipuzzle" && stato.v in 1..3)
        val parole = stato.trovate + stato.aiutate + listOfNotNull(stato.aiuto)
        require(parole.all { it in schema.parole.indices } && (stato.prima ?: 0) in schema.griglia.indices)
        require(stato.svelate.all { it in stato.aiutate && it in stato.trovate })
        require(stato.chiave.length <= schema.rimaste.size && stato.chiave.all { it in 'A'..'Z' || it == ' ' })
        require((stato.cursore ?: 0) in schema.rimaste.indices)
        require(stato.fuori.all { it.da in schema.griglia.indices && it.a in schema.griglia.indices && tratto(schema.lato, it.da, it.a) != null })
        return PartitaCrucipuzzle(schema, stato.copy(v = 3, chiave = stato.chiave.trimEnd()))
    }

    fun leggiSchemaSudoku(testo: String): SchemaSudoku =
        leggi { json.decodeFromString<SchemaSudoku>(testo).also { require(it.v == 1 && it.gioco == "sudoku") } }

    fun leggiStatoSudoku(testo: String): StatoSudoku =
        leggi {
            // La versione 1 (0.2.0) non aveva cifra attiva, verifica e aiuti: valgono quelli iniziali.
            json.decodeFromString<StatoSudoku>(testo).also { s ->
                require(s.v in 1..2 && (s.selezione ?: 0) in 0..80 && (s.attiva ?: 1) in 1..9)
                require((s.annulla + s.ripeti).all { mossa -> mossa.all { it.c in 0..80 } })
                require((s.stampate + s.sbagliate.orEmpty()).all { it in 0..80 })
                s.aiuto?.passo?.let { p ->
                    val segni = p.togli + listOfNotNull(p.scrivi)
                    require((p.caselle + segni.map { it.casella }).all { it in 0..80 } && p.zone.all { it in 0..26 })
                    require((p.cifre + segni.map { it.cifra }).all { it in 1..9 })
                }
            }.copy(v = 2)
        }

    private inline fun <T> leggi(azione: () -> T): T =
        try { azione() } catch (e: IllegalArgumentException) { throw PartitaIlleggibile(e) }
}
