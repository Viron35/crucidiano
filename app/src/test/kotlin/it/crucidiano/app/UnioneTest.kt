package it.crucidiano.app

import it.crucidiano.app.dati.Conclusione
import it.crucidiano.app.dati.Contenuto
import it.crucidiano.app.dati.Esito
import it.crucidiano.app.dati.PartitaSalvata
import it.crucidiano.app.dati.Segnalazione
import it.crucidiano.app.dati.unisci
import it.crucidiano.motori.Gioco
import it.crucidiano.motori.Livello
import org.junit.Assert.assertEquals
import org.junit.Test

/** Criterio E1: le righe della tabella di unione, specifica punto 7. Quelle su file rovinati e partite di troppo sono in [CopiaTest]. */
class UnioneTest {
    private fun aperta(id: String, giocata: Long, stato: String = "stato $giocata") =
        PartitaSalvata(id, Gioco.SUDOKU, Livello.MEDIO, schema = "schema", stato = stato, tempo = giocata, creata = 0, aggiornata = giocata)
    private fun conclusa(id: String, esito: Esito, quando: Long, stato: String? = "fine") =
        Conclusione(id, Gioco.SUDOKU, Livello.MEDIO, null, esito, tempo = quando, aiuti = 0, quando, schema = stato, stato = stato)
    private fun aperte(vararg p: PartitaSalvata) = Contenuto(partite = p.toList())
    private fun concluse(vararg c: Conclusione) = Contenuto(conclusioni = c.toList())

    /** Chi importa e chi esporta devono trovarsi con le stesse partite. */
    private fun unite(uno: Contenuto, altro: Contenuto): Contenuto {
        fun Contenuto.inOrdine() = Contenuto(partite.sortedBy { it.id }, conclusioni.sortedBy { it.id }, segnalazioni.sortedBy { it.definizione })
        val unione = uno.unisci(altro).inOrdine()
        assertEquals(unione, altro.unisci(uno).inOrdine())
        assertEquals("la seconda volta non cambia nulla", unione, unione.unisci(altro).inOrdine())
        return unione
    }

    @Test fun `presente solo nel file - si aggiunge`() {
        val finita = conclusa("c", Esito.FINITA, 5)
        assertEquals(
            Contenuto(listOf(aperta("a", 1), aperta("b", 2)), listOf(finita)),
            unite(aperte(aperta("a", 1)), Contenuto(listOf(aperta("b", 2)), listOf(finita))),
        )
    }

    @Test fun `aperta in entrambi - resta quella giocata dopo`() =
        assertEquals(aperte(aperta("a", 20)), unite(aperte(aperta("a", 10)), aperte(aperta("a", 20))))

    @Test fun `finita su uno e aperta sull'altro - finita, anche se l'altra e stata giocata dopo`() {
        val finita = conclusa("a", Esito.FINITA, 10)
        for (giocata in listOf(5L, 20L)) assertEquals(concluse(finita), unite(concluse(finita), aperte(aperta("a", giocata))))
    }

    @Test fun `chiusa su uno e continuata dopo sull'altro - resta aperta`() {
        val chiusa = conclusa("a", Esito.CHIUSA, 10, stato = null)
        assertEquals(aperte(aperta("a", 11)), unite(concluse(chiusa), aperte(aperta("a", 11))))
        assertEquals(concluse(chiusa), unite(concluse(chiusa), aperte(aperta("a", 10))))
    }

    @Test fun `finita in entrambi - conta una volta sola, la prima`() {
        val prima = conclusa("a", Esito.FINITA, 10)
        assertEquals(concluse(prima), unite(concluse(prima), concluse(conclusa("a", Esito.FINITA, 20))))
        val senzaSchema = conclusa("a", Esito.FINITA, 5, stato = null)
        assertEquals("meglio quella che si rivede", concluse(prima), unite(concluse(prima), concluse(senzaSchema)))
    }

    @Test fun `finita su uno e chiusa sull'altro - finita`() {
        val finita = conclusa("a", Esito.FINITA, 10)
        assertEquals(concluse(finita), unite(concluse(finita), concluse(conclusa("a", Esito.CHIUSA, 20, stato = null))))
    }

    @Test fun `le definizioni segnalate si sommano senza doppioni`() {
        val (una, due) = Segnalazione("ARTE", "Prima", 1) to Segnalazione("ARTE", "Seconda", 2)
        assertEquals(
            Contenuto(segnalazioni = listOf(una, due)), unite(Contenuto(segnalazioni = listOf(una)), Contenuto(segnalazioni = listOf(una, due))),
        )
    }
}
