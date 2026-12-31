package it.crucidiano.motori.crociate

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
    private val salvata by lazy { Formato.leggi(Gioco.CROCIATE, file("crociate-schema-v1.json"), file("crociate-stato-v1.json")) as PartitaCrociate }
    private val nuova by lazy { PartitaCrociate(salvata.schema) }
    private fun PartitaCrociate.gioca(vararg mosse: Mossa) = mosse.fold(this) { p, m -> p.applica(m) }
    private fun PartitaCrociate.scrivi(testo: String) = testo.fold(this) { p, l -> p.applica(Mossa.Lettera(l)) }
    private val PartitaCrociate.parola get() = schema.parole[corrente]

    /** Una parola orizzontale incrociata da una verticale nella seconda casella. */
    private val incrocio by lazy {
        nuova.schema.parole.indices.first { p ->
            nuova.schema.parole[p].dir == Verso.O && nuova.schema.caselle[p].let { it.size >= 4 && nuova.schema.parola(it[1], Verso.V) != null }
        }
    }

    @Test
    fun siCominciaDallaPrimaParola() {
        assertEquals(0, nuova.corrente)
        assertEquals(nuova.schema.caselle[0][0], nuova.stato.casella)
        assertEquals(listOf(0, 0, false), listOf(nuova.percentuale, nuova.complete, nuova.risolta))
    }

    @Test
    fun toccareSceglieEToccareDiNuovoCambiaVerso() {
        val casella = nuova.schema.caselle[incrocio][1]
        val scelta = nuova.gioca(Mossa.Tocca(casella))
        assertEquals(casella to incrocio, scelta.stato.casella to scelta.corrente)
        val girata = scelta.gioca(Mossa.Tocca(casella))
        assertEquals(casella to Verso.V, girata.stato.casella to girata.parola.dir)
        assertEquals(scelta, girata.gioca(Mossa.CambiaVerso))
    }

    @Test
    fun unaCasellaInUnaParolaSolaNonCambiaVerso() {
        val schema = nuova.schema
        val sola = schema.bianche.first { schema.parola(it, Verso.O) == null }
        val scelta = nuova.gioca(Mossa.Tocca(sola))
        assertEquals(Verso.V, scelta.stato.verso)
        assertEquals(scelta, scelta.gioca(Mossa.Tocca(sola)))
        assertEquals("le nere non si toccano", nuova, nuova.gioca(Mossa.Tocca(schema.griglia.indexOf(SchemaCrociate.NERA))))
    }

    @Test
    fun dopoUnaLetteraSiVaAllaProssimaCasellaVuota() {
        val caselle = nuova.schema.caselle[incrocio]
        val terza = nuova.gioca(Mossa.Tocca(caselle[2]), Mossa.Lettera('X')) // la quarta
        assertEquals(caselle[3], terza.stato.casella)
        val prima = terza.gioca(Mossa.Tocca(caselle[1]), Mossa.Lettera('Y'))
        assertEquals("salta quella piena", caselle[3], prima.stato.casella)
        val piena = nuova.gioca(Mossa.Scegli(incrocio)).scrivi(nuova.schema.parole[incrocio].p)
        assertEquals("a parola piena resta dov'è", caselle.last(), piena.stato.casella)
        assertTrue(piena.completa(incrocio))
        val ultima = nuova.gioca(Mossa.Tocca(caselle.last()), Mossa.Lettera('Z'))
        assertEquals("dalla fine torna alla prima vuota", caselle[0], ultima.stato.casella)
    }

    @Test
    fun cancellaSvuotaPoiTornaIndietro() {
        val caselle = nuova.schema.caselle[incrocio]
        val due = nuova.gioca(Mossa.Scegli(incrocio)).scrivi("AB")
        assertEquals(caselle[2], due.stato.casella)
        val una = due.gioca(Mossa.Cancella)
        assertEquals(listOf('A', null), caselle.take(2).map(una::lettera))
        assertEquals(caselle[1], una.stato.casella)
        val zero = una.gioca(Mossa.Cancella)
        assertNull(zero.lettera(caselle[0]))
        assertEquals("all'inizio resta lì", zero, zero.gioca(Mossa.Cancella))
        val sopra = due.gioca(Mossa.Tocca(caselle[0]), Mossa.Cancella)
        assertEquals("svuota la sua e non si muove", listOf<Any?>(null, 'B', caselle[0]), listOf(sopra.lettera(caselle[0]), sopra.lettera(caselle[1]), sopra.stato.casella))
    }

    @Test
    fun leFreccePassanoDaTutteLeParoleInOrdine() {
        val parole = nuova.schema.parole
        assertEquals("prima le orizzontali, poi le verticali, per numero", parole.sortedWith(compareBy({ it.dir }, { it.n })), parole)
        var p = nuova
        for (atteso in parole.indices.drop(1) + 0) { p = p.gioca(Mossa.Successiva); assertEquals(atteso, p.corrente) }
        assertEquals(parole.lastIndex, p.gioca(Mossa.Precedente).corrente)
    }

    @Test
    fun scegliereUnaParolaPortaAllaPrimaCasellaVuota() {
        val caselle = nuova.schema.caselle[incrocio]
        val p = nuova.gioca(Mossa.Tocca(caselle[0]), Mossa.Lettera('A'), Mossa.Scegli(0), Mossa.Scegli(incrocio))
        assertEquals(caselle[1], p.stato.casella)
    }

    @Test
    fun laMatitaScriveLettereIncerte() {
        val casella = nuova.stato.casella
        val p = nuova.gioca(Mossa.CambiaMatita, Mossa.Lettera('Q'))
        assertEquals('Q', p.lettera(casella))
        assertTrue(p.aMatita(casella))
        val aPenna = p.gioca(Mossa.CambiaMatita, Mossa.Tocca(casella), Mossa.Lettera('Q'))
        assertFalse("la stessa lettera si ripassa a penna", aPenna.aMatita(casella))
        assertTrue(aPenna.gioca(Mossa.Annulla).aMatita(casella))
    }

    @Test
    fun annullaERipeti() {
        val tre = nuova.scrivi("ABC")
        val vuota = tre.gioca(Mossa.Annulla, Mossa.Annulla, Mossa.Annulla)
        assertEquals(nuova.stato.scritte, vuota.stato.scritte)
        assertEquals("si torna alla casella cambiata", nuova.stato.casella, vuota.stato.casella)
        assertEquals(vuota, vuota.gioca(Mossa.Annulla))
        val rifatta = vuota.gioca(Mossa.Ripeti, Mossa.Ripeti, Mossa.Ripeti)
        assertEquals(tre.stato.scritte, rifatta.stato.scritte)
        assertTrue("scrivere altro toglie il ripeti", vuota.scrivi("X").stato.ripeti.isEmpty())
        assertEquals("riscrivere uguale non conta", tre.stato.annulla, tre.gioca(Mossa.Tocca(nuova.stato.casella), Mossa.Lettera('A')).stato.annulla)
    }

    @Test
    fun finisceQuandoTutteLeLettereSonoGiuste() {
        val schema = nuova.schema
        val sbagliata = schema.parole.indices.fold(nuova.gioca(Mossa.CambiaMatita)) { p, i -> p.scriviTutta(i) }
            .gioca(Mossa.Tocca(schema.bianche[1]), Mossa.Lettera('Z'))
        assertEquals(listOf(true, false), listOf(sbagliata.piena, sbagliata.risolta))
        assertEquals(setOf(schema.bianche[1]), sbagliata.errori)
        val giusta = schema.parole.indices.fold(sbagliata) { p, i -> p.scriviTutta(i) }
        assertEquals(listOf(true, 100, schema.parole.size), listOf(giusta.risolta, giusta.percentuale, giusta.complete))
        assertTrue(schema.bianche.none(giusta.ripassata()::aMatita))
        assertTrue(giusta.ripassata().risolta)
    }

    private fun PartitaCrociate.scriviTutta(parola: Int) =
        schema.caselle[parola].foldIndexed(this) { i, p, c -> p.gioca(*(if (p.stato.casella == c) emptyArray() else arrayOf(Mossa.Tocca(c))), Mossa.Lettera(schema.parole[parola].p[i])) }

    /** Sbagliata apposta: una lettera diversa da quella giusta. */
    private fun PartitaCrociate.sbaglia(casella: Int) =
        gioca(Mossa.Tocca(casella).takeIf { stato.casella != casella } ?: Mossa.CambiaVerso, Mossa.Lettera(if (schema.griglia[casella] == 'A') 'E' else 'A'))

    @Test
    fun verificaSegnaSoloCioCheSiChiede() {
        val (prima, seconda) = nuova.schema.caselle[incrocio]
        val altrove = nuova.schema.bianche.last { it !in nuova.schema.caselle[incrocio] }
        val sbagliata = nuova.sbaglia(altrove).sbaglia(prima).sbaglia(seconda).gioca(Mossa.Scegli(incrocio), Mossa.Tocca(seconda))
            .let { if (it.corrente == incrocio) it else it.gioca(Mossa.CambiaVerso) }
        assertEquals(emptySet<Int>() to null, sbagliata.stato.sbagliate to sbagliata.stato.esito)

        val casella = sbagliata.gioca(Mossa.Verifica(Ambito.CASELLA))
        assertEquals(setOf(seconda) to 1, casella.stato.sbagliate to casella.stato.esito)
        val parola = sbagliata.gioca(Mossa.Verifica(Ambito.PAROLA))
        assertEquals(setOf(prima, seconda) to 2, parola.stato.sbagliate to parola.stato.esito)
        val tutto = sbagliata.gioca(Mossa.Verifica(Ambito.TUTTO))
        assertEquals(setOf(prima, seconda, altrove) to 3, tutto.stato.sbagliate to tutto.stato.esito)
        assertEquals("verificare non è un aiuto", 0, tutto.aiuti)

        val corretta = tutto.gioca(Mossa.Lettera(nuova.schema.griglia[seconda]))
        assertEquals("il segno va via con la lettera", setOf(prima, altrove) to null, corretta.stato.sbagliate to corretta.stato.esito)
        assertEquals("e con un tocco va via solo il conto", tutto.stato.sbagliate to null, tutto.gioca(Mossa.Successiva).stato.let { it.sbagliate to it.esito })
        assertEquals("annullando la lettera il segno non torna", setOf(prima, altrove), corretta.gioca(Mossa.Annulla).stato.sbagliate)
    }

    @Test
    fun doveNonCeNullaNonSiVerifica() {
        for (dove in Ambito.entries) {
            assertFalse(nuova.serve(Mossa.Verifica(dove)))
            assertEquals(nuova, nuova.gioca(Mossa.Verifica(dove)))
        }
        val giusta = nuova.gioca(Mossa.Lettera(nuova.schema.griglia[nuova.stato.casella]), Mossa.Verifica(Ambito.TUTTO))
        assertEquals(emptySet<Int>() to 0, giusta.stato.sbagliate to giusta.stato.esito)
    }

    @Test
    fun laLetteraSvelataEStampataENonSiTocca() {
        val (prima, seconda) = nuova.schema.caselle[incrocio]
        val giuste = nuova.schema.parole[incrocio].p
        val sbagliata = nuova.gioca(Mossa.Scegli(incrocio)).scrivi(if (giuste[0] == 'A') "E" else "A")
            .gioca(Mossa.Tocca(prima), Mossa.Verifica(Ambito.CASELLA))
        val aiutata = sbagliata.gioca(Mossa.SvelaLettera)
        assertEquals(giuste[0], aiutata.lettera(prima))
        assertTrue(aiutata.fissa(prima))
        assertEquals("passa alla prossima", seconda, aiutata.stato.casella)
        assertEquals(1 to emptySet<Int>(), aiutata.aiuti to aiutata.stato.sbagliate)
        assertEquals("annullare non la toglie, e non resta nulla da annullare", emptyList<Modifica>(), aiutata.stato.annulla)
        val riscritta = aiutata.gioca(Mossa.Tocca(prima), Mossa.Lettera('Z'))
        assertEquals("sopra non si scrive, ma si va avanti", giuste[0] to seconda, riscritta.lettera(prima) to riscritta.stato.casella)
        assertEquals("cancellando ci si passa sopra", giuste[0] to prima, aiutata.gioca(Mossa.Cancella).let { it.lettera(prima) to it.stato.casella })
        val sopra = aiutata.gioca(Mossa.Tocca(prima))
        assertFalse(sopra.serve(Mossa.SvelaLettera)); assertEquals(sopra, sopra.gioca(Mossa.SvelaLettera))
    }

    @Test
    fun laParolaSvelataContaUnAiutoELascaStareIlResto() {
        val fuori = nuova.schema.bianche.last { it !in nuova.schema.caselle[incrocio] }
        val prima = nuova.sbaglia(fuori).sbaglia(nuova.schema.caselle[incrocio][2])
        val aiutata = prima.gioca(Mossa.Scegli(incrocio), Mossa.SvelaParola)
        assertTrue(aiutata.completa(incrocio))
        assertEquals(nuova.schema.caselle[incrocio].toSet() to 1, aiutata.stato.svelate to aiutata.aiuti)
        assertEquals(listOf(fuori), aiutata.stato.annulla.map { it.c })
        assertNull(aiutata.gioca(Mossa.Annulla).lettera(fuori))
        assertFalse(aiutata.serve(Mossa.SvelaParola))
        val finita = nuova.schema.parole.indices.fold(nuova) { p, i -> p.gioca(Mossa.Scegli(i), Mossa.SvelaParola) }
        assertTrue("si può finire anche solo con gli aiuti", finita.risolta)
        assertEquals(finita, Formato.leggi(Gioco.CROCIATE, finita.schemaInTesto(), finita.statoInTesto()))
    }

    private val ricca by lazy { nuova.schema.parole.indices.first { nuova.schema.parole[it].altre.size >= 2 } }

    @Test
    fun leAltreDefinizioniFinisconoEContanoComeAiuti() {
        val parola = nuova.schema.parole[ricca]
        var p = nuova.gioca(Mossa.Scegli(ricca))
        assertEquals(listOf(parola.def), p.definizioni(ricca))
        parola.altre.forEachIndexed { i, altra ->
            assertTrue(p.serve(Mossa.AltraDefinizione))
            p = p.gioca(Mossa.AltraDefinizione)
            assertEquals(altra to i + 1, p.definizioni(ricca).last() to p.aiuti)
        }
        assertEquals(listOf(parola.def) + parola.altre, p.definizioni(ricca))
        assertFalse(p.serve(Mossa.AltraDefinizione)); assertEquals(p, p.gioca(Mossa.AltraDefinizione))
        assertEquals("le altre parole restano com'erano", listOf(nuova.schema.parole.last().def), p.definizioni(nuova.schema.parole.lastIndex))
    }

    @Test
    fun laDefinizioneSegnalataSiSostituisceFinoAllUltima() {
        val parola = nuova.schema.parole[ricca]
        val scelta = nuova.gioca(Mossa.Scegli(ricca))
        val una = scelta.gioca(Mossa.Segnala)
        assertEquals(listOf(parola.altre[0]) to 0, una.definizioni(ricca) to una.aiuti)
        assertEquals("quella segnalata non torna come aiuto", listOf(parola.altre[0], parola.altre[1]), una.gioca(Mossa.AltraDefinizione).definizioni(ricca))
        var tutte = scelta
        repeat(parola.altre.size + 1) { assertTrue(tutte.serve(Mossa.Segnala)); tutte = tutte.gioca(Mossa.Segnala) }
        assertEquals("l'ultima resta: senza non si gioca", listOf(parola.altre.last()), tutte.definizioni(ricca))
        assertFalse(tutte.serve(Mossa.Segnala)); assertFalse(tutte.serve(Mossa.AltraDefinizione))
        assertEquals(tutte, Formato.leggi(Gioco.CROCIATE, tutte.schemaInTesto(), tutte.statoInTesto()))
    }

    /** Partita salvata dalla 0.6.0: questi due file non si modificano mai. */
    @Test
    fun siLeggeLaVersione1() {
        assertEquals(Livello.MEDIO to 9, salvata.livello to salvata.lato)
        assertEquals(salvata, Formato.leggi(Gioco.CROCIATE, salvata.schemaInTesto(), salvata.statoInTesto()))
        val prima = salvata.schema.caselle[0]
        assertEquals("a penna, poi a matita", listOf(false, false, true), prima.take(3).map(salvata::aMatita))
        assertEquals(salvata.schema.parole[0].p.take(3), prima.take(3).map(salvata::lettera).joinToString(""))
        assertEquals(listOf(true, 3, 1), listOf(salvata.stato.matita, salvata.stato.annulla.size, salvata.stato.ripeti.size))
    }

    /** Partita salvata dalla 0.8.0, con verifica, aiuti e una definizione segnalata: nemmeno questo file si modifica. */
    @Test
    fun siLeggeLaVersione2() {
        val p = Formato.leggi(Gioco.CROCIATE, file("crociate-schema-v1.json"), file("crociate-stato-v2.json")) as PartitaCrociate
        assertEquals(p, Formato.leggi(Gioco.CROCIATE, p.schemaInTesto(), p.statoInTesto()))
        assertEquals(listOf(3, setOf(3), 1), listOf(p.aiuti, p.stato.sbagliate, p.stato.esito))
        assertEquals(setOf(60, 67, 69, 78), p.stato.svelate)
        assertTrue(p.completa(33))
        assertEquals("la prima è segnalata", p.schema.parole[34].altre.take(2), p.definizioni(34))
    }

    @Test
    fun iTestiRovinatiSonoSegnalati() {
        val schema = salvata.schemaInTesto()
        val stato = salvata.statoInTesto()
        val scritte = salvata.stato.scritte
        val schemi = listOf(
            "", schema.dropLast(9), schema.replace("\"v\":1", "\"v\":9"), schema.replace("\"crociate\"", "\"sudoku\""),
            schema.replace("\"griglia\":\"", "\"griglia\":\"A"), schema.replaceFirst("\"n\":1,", "\"n\":2,"),
            schema.replace(salvata.schema.griglia, salvata.schema.griglia.replaceFirst(salvata.schema.griglia[0], 'q')),
        )
        for (testo in schemi) assertThrows(testo.take(60), PartitaIlleggibile::class.java) { Formato.leggi(Gioco.CROCIATE, testo, stato) }
        val stati = listOf(
            stato.replace("\"v\":2", "\"v\":9"), stato.replace(scritte, scritte.drop(1)), stato.replace(scritte, scritte.replaceFirst('#', '.')),
            stato.replace("\"casella\":", "\"casella\":9"), stato.replaceFirst("\"c\":", "\"c\":9"), stato.replaceFirst("\"a\":\"", "\"a\":\"?"),
            stato.replace("\"svelate\":[]", "\"svelate\":[80]"), stato.replace("\"sbagliate\":[]", "\"sbagliate\":[99]"),
            stato.replace("\"viste\":{}", "\"viste\":{\"0\":[]}"), stato.replace("\"viste\":{}", "\"viste\":{\"99\":[0]}"),
            stato.replace("\"segnalate\":{}", "\"segnalate\":{\"0\":[9]}"),
        )
        for (testo in stati) assertThrows(testo.take(90), PartitaIlleggibile::class.java) { Formato.leggi(Gioco.CROCIATE, schema, testo) }
    }
}
