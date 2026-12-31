package it.crucidiano.motori.crucipuzzle

import it.crucidiano.motori.Formato
import it.crucidiano.motori.Gioco
import it.crucidiano.motori.Livello
import it.crucidiano.motori.PartitaIlleggibile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class PartitaTest {
    private fun file(nome: String) = javaClass.getResource("/$nome")!!.readText().trim()
    private val testoSchema = file("crucipuzzle-schema-v1.json")
    private val testoStato = file("crucipuzzle-stato-v1.json")
    private fun leggi(schema: String = testoSchema, stato: String = testoStato) =
        Formato.leggi(Gioco.CRUCIPUZZLE, schema, stato) as PartitaCrucipuzzle

    /** 8×8, cucina, difficile. In riga 0 si legge NOCE al contrario, nella prima colonna CHITARRA. */
    private val nuova = leggi(stato = Formato.scrivi(StatoCrucipuzzle()))
    private fun PartitaCrucipuzzle.nomi() = stato.trovate.map { schema.parole[it].testo }

    @Test
    fun siTrovaUnaParolaNeiDueVersi() {
        assertEquals(listOf("NOCE"), nuova.applica(Mossa.Traccia(7, 4)).nomi())
        assertEquals(listOf("NOCE"), nuova.applica(Mossa.Traccia(4, 7)).nomi())
        val due = nuova.applica(Mossa.Traccia(0, 56)).applica(Mossa.Traccia(7, 4))
        assertEquals("nell'ordine in cui si trovano", listOf("CHITARRA", "NOCE"), due.nomi())
        assertEquals("una seconda volta non cambia nulla", due, due.applica(Mossa.Traccia(56, 0)))
    }

    @Test
    fun unaSelezioneSbagliataNonLasciaTraccia() {
        for ((da, a) in listOf(7 to 5, 7 to 3, 0 to 0, 0 to 17, 3 to 59)) assertEquals("$da-$a", nuova, nuova.applica(Mossa.Traccia(da, a)))
    }

    @Test
    fun dueTocchiValgonoUnTrascinamento() {
        val primo = nuova.applica(Mossa.Tocca(7))
        assertEquals(7, primo.stato.prima)
        assertEquals(nuova.applica(Mossa.Traccia(7, 4)), primo.applica(Mossa.Tocca(4)))
        assertEquals("lo stesso tocco lascia la lettera", nuova, primo.applica(Mossa.Tocca(7)))
        assertEquals("un tocco fuori linea ricomincia da lì", 20, primo.applica(Mossa.Tocca(20)).stato.prima)
        assertEquals("in linea ma sbagliata", nuova, primo.applica(Mossa.Tocca(0)))
        assertNull("trascinare annulla il primo tocco", primo.applica(Mossa.Traccia(0, 56)).stato.prima)
    }

    private fun PartitaCrucipuzzle.trovaTutte() =
        schema.parole.fold(this) { p, n -> n.caselle(8).let { p.applica(Mossa.Traccia(it.first(), it.last())) } }
    private fun PartitaCrucipuzzle.scrivi(testo: String) = testo.fold(this) { p, c -> p.applica(Mossa.Lettera(c)) }

    @Test
    fun finisceConTutteLeParoleELaChiaveInQualsiasiOrdine() {
        val tutte = nuova.trovaTutte()
        assertEquals("BAGEL", tutte.schema.rimaste.map { tutte.schema.griglia[it] }.joinToString(""))
        assertEquals(listOf(0, 14 * 100 / 15), listOf(nuova.percentuale, tutte.percentuale))
        assertTrue(tutte.trovateTutte && !tutte.finita)
        val primaLeParole = tutte.applica(Mossa.ScegliChiave(0)).scrivi("BAGEL")
        val chiave = nuova.applica(Mossa.ScegliChiave(0)).scrivi("BAGEL")
        assertTrue(chiave.chiaveGiusta && !chiave.finita)
        assertEquals(1 * 100 / 15, chiave.percentuale)
        for (p in listOf(primaLeParole, chiave.trovaTutte())) {
            assertTrue(p.finita)
            assertEquals(100, p.percentuale)
        }
    }

    @Test
    fun laChiaveSiScriveSaltandoLeCasellePiene() {
        assertEquals("senza tastiera non si scrive", nuova, nuova.scrivi("A").applica(Mossa.Cancella))
        val meta = nuova.applica(Mossa.ScegliChiave(2)).scrivi("G")
        assertEquals(listOf(null, null, 'G', null, null), (0..4).map(meta::scritta))
        assertEquals(3, meta.stato.cursore)
        val inizio = meta.applica(Mossa.ScegliChiave(1)).scrivi("A")
        assertEquals("la G si salta", 3, inizio.stato.cursore)
        val piena = inizio.scrivi("ET").applica(Mossa.ScegliChiave(0)).scrivi("B")
        assertEquals("BAGET", piena.stato.chiave)
        assertTrue(piena.chiavePiena && !piena.chiaveGiusta)
        assertEquals("se è tutto pieno va accanto", 1, piena.stato.cursore)
        val corretta = piena.applica(Mossa.ScegliChiave(4)).scrivi("L")
        assertEquals("l'ultima resta ferma", 4, corretta.stato.cursore)
        assertTrue(corretta.chiaveGiusta)
        assertNull(corretta.applica(Mossa.ChiudiTastiera).stato.cursore)
    }

    @Test
    fun cancellaSvuotaETornaIndietro() {
        val piena = nuova.applica(Mossa.ScegliChiave(0)).scrivi("BAGEL")
        val una = piena.applica(Mossa.Cancella)
        assertEquals("BAGE" to 4, una.stato.run { chiave to cursore })
        val due = una.applica(Mossa.Cancella)
        assertEquals("BAG" to 3, due.stato.run { chiave to cursore })
        assertEquals("" to 0, (1..9).fold(due) { p, _ -> p.applica(Mossa.Cancella) }.stato.run { chiave to cursore })
        val buco = piena.applica(Mossa.ScegliChiave(1)).applica(Mossa.Cancella)
        assertEquals("B GEL" to 1, buco.stato.run { chiave to cursore })
        assertEquals("tolte tutte resta come nuova", "", piena.schema.rimaste.indices.fold(piena) { p, i ->
            p.applica(Mossa.ScegliChiave(i)).applica(Mossa.Cancella)
        }.stato.chiave)
    }

    @Test
    fun lAiutoMostraPrimaLInizialePoiLaParola() {
        val noce = nuova.schema.parole.indexOfFirst { it.testo == "NOCE" }
        val aperto = nuova.applica(Mossa.ScegliChiave(1)).applica(Mossa.ChiediAiuto(noce))
        assertEquals("aprirlo non costa e chiude la tastiera", listOf(0, null, noce), aperto.run { listOf(aiuti, stato.cursore, stato.aiuto) })
        assertEquals(nuova, aperto.applica(Mossa.ChiudiAiuto))
        val iniziale = aperto.applica(Mossa.AvanzaAiuto)
        assertEquals(listOf(1, setOf(noce), emptySet<Int>()), iniziale.run { listOf(aiuti, stato.aiutate, stato.trovate) })
        val intera = iniziale.applica(Mossa.AvanzaAiuto)
        assertEquals("i due gradini contano uno", 1, intera.aiuti)
        assertEquals(listOf(setOf(noce), setOf(noce), null), intera.stato.run { listOf(trovate, svelate, aiuto) })
        assertEquals("su una parola trovata non c'è aiuto", intera, intera.applica(Mossa.ChiediAiuto(noce)))

        val dopo = iniziale.applica(Mossa.Traccia(7, 4))
        assertEquals("trovata dopo l'iniziale: aiutata ma non svelata", listOf(1, listOf("NOCE"), emptySet<Int>(), null),
            dopo.run { listOf(aiuti, nomi(), stato.svelate, stato.aiuto) })
        assertNull("toccare la griglia toglie l'aiuto", aperto.applica(Mossa.Tocca(20)).stato.aiuto)
    }

    @Test
    fun lAiutoPuoFinireLaPartita() {
        val quasi = nuova.applica(Mossa.ScegliChiave(0)).scrivi("BAGEL").let { p ->
            p.schema.parole.drop(1).fold(p) { q, n -> n.caselle(8).let { q.applica(Mossa.Traccia(it.first(), it.last())) } }
        }
        assertFalse(quasi.finita)
        val finita = quasi.applica(Mossa.ChiediAiuto(0)).applica(Mossa.AvanzaAiuto).applica(Mossa.AvanzaAiuto)
        assertTrue(finita.finita)
        assertEquals(1, finita.aiuti)
    }

    /** Le parole conosciute qui sono inventate: contano solo le lettere che si leggono nella riga 3, TCICLVUR. */
    @Test
    fun unaParolaFuoriElencoSiSegnaSenzaContare() {
        val note = setOf("TCIC", "CICT", "LVUR", "TCI", "VIALE")
        fun PartitaCrucipuzzle.segna(da: Int, a: Int) = applica(Mossa.Traccia(da, a), note)
        val una = nuova.segna(24, 27)
        assertEquals(listOf("TCIC"), una.fuori)
        assertEquals("due tocchi valgono un trascinamento", una, nuova.applica(Mossa.Tocca(24), note).applica(Mossa.Tocca(27), note))
        assertEquals("una seconda volta non cambia nulla", una, una.segna(24, 27))
        assertEquals("al contrario è un'altra parola", listOf("TCIC", "CICT"), una.segna(27, 24).fuori)
        assertEquals("letta partendo dalla fine", listOf(Tratto(28, 31)), nuova.segna(31, 28).stato.fuori)
        assertEquals("tre lettere sono poche", nuova, nuova.segna(24, 26))
        assertEquals("è un pezzo di CAVIALE", nuova, nuova.segna(19, 23))
        assertEquals("sconosciuta", nuova, nuova.applica(Mossa.Traccia(24, 27)))
        assertEquals("non conta per finire", listOf(0, 0), una.run { listOf(percentuale, aiuti) })
        val finita = una.trovaTutte().applica(Mossa.ScegliChiave(0)).scrivi("BAGEL")
        assertTrue(finita.finita)
        assertEquals(listOf("TCIC"), finita.fuori)
    }

    private val estrema = leggi(testoSchema.replace("DIFFICILE", "ESTREMO"), Formato.scrivi(StatoCrucipuzzle()))

    @Test
    fun senzaElencoSiFinisceTrovandoleTutteELaChiaveNonSiScrive() {
        assertTrue(estrema.senzaElenco && !nuova.senzaElenco)
        assertEquals("la chiave non si tocca", estrema, estrema.applica(Mossa.ScegliChiave(0)).scrivi("BAGEL"))
        assertEquals("non c'è una parola da toccare", estrema, estrema.applica(Mossa.ChiediAiuto(0)).applica(Mossa.AvanzaAiuto))
        val una = estrema.applica(Mossa.Traccia(7, 4))
        assertEquals(listOf("NOCE") to 100 / 14, una.nomi() to una.percentuale)
        assertEquals((0..13).toList() - una.stato.trovate, una.mancanti)
        val tutte = estrema.trovaTutte()
        assertTrue(tutte.finita)
        assertEquals(100 to emptyList<Int>(), tutte.percentuale to tutte.mancanti)
        assertEquals(tutte, Formato.leggi(Gioco.CRUCIPUZZLE, tutte.schemaInTesto(), tutte.statoInTesto()))
    }

    @Test
    fun ilSuggerimentoCerchiaUnInizialeAllaVolta() {
        assertEquals("con l'elenco non serve", emptyList<Int>() to nuova, nuova.suggeribili to nuova.applica(Mossa.Suggerisci(0)))
        assertEquals((0..13).toList(), estrema.suggeribili)
        val noce = estrema.schema.parole.indexOfFirst { it.testo == "NOCE" }
        val una = estrema.applica(Mossa.Suggerisci(noce))
        assertEquals(listOf(1, setOf(noce), emptySet<Int>()), una.run { listOf(aiuti, stato.aiutate, stato.trovate) })
        assertEquals("già cerchiata", una, una.applica(Mossa.Suggerisci(noce)))
        fun inizio(i: Int) = una.schema.parole[i].caselle(8).first()
        assertEquals("un cerchio sopra un altro non direbbe niente", (0..13).filter { inizio(it) != inizio(noce) }, una.suggeribili)
        val trovata = una.applica(Mossa.Traccia(7, 4))
        assertEquals("trovata la parola, da lì ne può cominciare un'altra", (0..13).toList() - noce, trovata.suggeribili)
        assertEquals("trovata con un aiuto", listOf(1, listOf("NOCE")), listOf(trovata.aiuti, trovata.nomi()))
        assertEquals(trovata, trovata.applica(Mossa.Suggerisci(noce)))
        assertEquals(emptyList<Int>(), estrema.trovaTutte().suggeribili)
    }

    @Test
    fun laChiaveSiDivideInParole() {
        assertEquals(listOf(5), nuova.schema.chiave.gruppi)
        assertEquals(listOf(6, 1, 1, 4, 1, 1, 8), Chiave("Finché c’è vita, c’è speranza", "").gruppi)
    }

    @Test
    fun ilTrattoEsisteSoloInLineaRetta() {
        assertEquals(listOf(9), tratto(8, 9, 9))
        assertEquals(listOf(0, 9, 18), tratto(8, 0, 18))
        assertEquals(listOf(7, 14, 21), tratto(8, 7, 21))
        assertEquals(listOf(17, 16), tratto(8, 17, 16))
        assertNull(tratto(8, 0, 10))
        assertNull("la fine di una riga non continua nella successiva", tratto(8, 7, 8).takeIf { it?.size == 2 })
    }

    /** Il dito parte dal centro di una casella: in ogni direzione, anche con uno scarto, si arriva dove si vuole. */
    @Test
    fun ilTrascinamentoSiAggancia() {
        val lato = 12
        for (da in 0 until lato * lato) for (a in 0 until lato * lato) {
            val passi = (tratto(lato, da, a) ?: continue).size - 1
            for ((sx, sy) in listOf(0f to 0f, 0.3f to 0.1f, -0.3f to 0.2f, 0.1f to -0.3f, -0.2f to -0.3f)) {
                if (passi == 1 && (sx != 0f || sy != 0f)) continue // su due lettere uno scarto può cambiare direzione
                assertEquals("$da-$a $sx $sy", a, aggancia(lato, da, a % lato + 0.5f + sx, a / lato + 0.5f + sy))
            }
        }
        assertEquals("fuori dalla griglia si ferma al bordo", 11, aggancia(lato, 5, 40f, 0.5f))
        assertEquals("anche in diagonale", 135, aggancia(lato, 47, -5f, 15f))
        assertEquals("un tremolio non è un trascinamento", 5, aggancia(lato, 5, 5.8f, 0.2f))
    }

    /** Criterio C9: questi due file sono una partita salvata dalla 0.4.0 e non si modificano mai. */
    @Test
    fun siLeggeLaVersione1() {
        val letta = leggi()
        assertEquals(listOf(Livello.DIFFICILE, 8, "CUCINA"), listOf(letta.livello, letta.lato, letta.tema))
        assertEquals(listOf("VANIGLIA", "CHAI"), letta.nomi())
        assertEquals(49, letta.stato.prima)
        assertEquals(Chiave("BAGEL", "Panino col buco"), letta.schema.chiave)
        assertEquals(StatoCrucipuzzle(trovate = setOf(13, 4), prima = 49), letta.stato)
        assertEquals(testoSchema, letta.schemaInTesto())
    }

    /** Lo stato scritto dalla 0.5.0, con la chiave a metà, una parola aiutata e una svelata. Non si modifica mai. */
    @Test
    fun siLeggeLaVersione2() {
        val testo = file("crucipuzzle-stato-v2.json")
        val letta = leggi(stato = testo)
        assertEquals(listOf("CHITARRA", "NOCE"), letta.nomi())
        assertEquals(listOf(null, 'A', null, 'E', null), (0..4).map(letta::scritta))
        assertEquals(StatoCrucipuzzle(3, setOf(5, 9), 49, " A E", null, 0, setOf(9, 0), setOf(9)), letta.stato)
        for ((da, a) in listOf(
            "\" A E\"" to "\" A E  \"", "\" A E\"" to "\" a E\"", "\"cursore\":null" to "\"cursore\":5", "\"aiuto\":0" to "\"aiuto\":14",
            "\"svelate\":[9]" to "\"svelate\":[5]", "\"aiutate\":[9,0]" to "\"aiutate\":[9,-1]",
        )) {
            check(da in testo)
            assertThrows("$da $a", PartitaIlleggibile::class.java) { leggi(stato = testo.replace(da, a)) }
        }
    }

    /** Lo stato scritto dalla 0.8.2, con due parole fuori elenco. Non si modifica mai. */
    @Test
    fun siLeggeLaVersione3() {
        val testo = file("crucipuzzle-stato-v3.json")
        val letta = leggi(stato = testo)
        assertEquals(listOf("TCIC", "AADL"), letta.fuori)
        assertEquals(testo, letta.statoInTesto())
        for ((da, a) in listOf("\"a\":27" to "\"a\":64", "\"da\":24" to "\"da\":-1", "\"a\":27" to "\"a\":37")) {
            assertThrows("$da $a", PartitaIlleggibile::class.java) { leggi(stato = testo.replace(da, a)) }
        }
    }

    @Test
    fun iTestiRovinatiSonoSegnalati() {
        val schemi = listOf(
            "", testoSchema.dropLast(9), testoSchema.replace("\"v\":1", "\"v\":2"), testoSchema.replace("CICBECON", "CICBECOX"),
            testoSchema.replace("BAGEL", "BAGET"), testoSchema.replace("\"lato\":8", "\"lato\":7"),
            testoSchema.replace("\"r\":7,\"c\":7", "\"r\":7,\"c\":3"),
        )
        for (s in schemi) assertThrows(s, PartitaIlleggibile::class.java) { leggi(schema = s) }
        for (s in listOf("{", testoStato.replace("13", "14"), testoStato.replace("49", "64"), testoStato.replace("\"v\":1", "\"v\":9"))) {
            assertThrows(s, PartitaIlleggibile::class.java) { leggi(stato = s) }
        }
    }
}
