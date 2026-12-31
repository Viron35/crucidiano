package it.crucidiano.motori.sudoku

import it.crucidiano.motori.Formato
import it.crucidiano.motori.Livello
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.stream.IntStream
import kotlin.random.Random

class AiutiTest {
    private fun PartitaSudoku.con(vararg mosse: Mossa) = mosse.fold(this) { p, m -> p.applica(m) }
    private fun PartitaSudoku.scrivi(casella: Int, cifra: Int) = con(Mossa.Seleziona(casella), Mossa.Cifra(cifra))
    private fun nuova(livello: Livello, seme: Int) = PartitaSudoku(generaSudoku(livello, Random(seme))!!)
    private val PartitaSudoku.testo get() = spiega(stato.aiuto!!).testo

    /** Criterio S3: posizioni note, una per tecnica, con la figura e il testo attesi. */
    @Test
    fun ogniTecnicaERiconosciutaESpiegata() {
        assertEquals(Tecnica.entries.toSet(), casi.map { it.tecnica }.toSet())
        for (caso in casi) {
            val passo = Risolutore(caso.cifre.griglia()).cerca(caso.tecnica)!!
            assertEquals("${caso.tecnica}", caso.figura, passo.caselle.joinToString(" ") { nome(it) })
            assertEquals("${caso.tecnica}", caso.effetto, passo.scrivi?.let { "${nome(it.casella)}=${it.cifra}" }
                ?: passo.togli.joinToString(" ") { "${nome(it.casella)}-${it.cifra}" })
            val partita = PartitaSudoku(SchemaSudoku(livello = Livello.ESPERTO, date = caso.cifre, soluzione = SOLUZIONE))
            assertEquals("${caso.tecnica}", caso.dove, partita.spiega(Aiuto(passo)).testo)
            assertEquals("${caso.tecnica}", caso.perche, partita.spiega(Aiuto(passo, Gradino.PERCHE)).testo)
        }
    }

    /** Criterio S4: 200 sudoku per livello risolti chiedendo solo aiuti, senza due aiuti uguali. */
    @Test
    fun conISoliAiutiSiArrivaInFondo() {
        for (livello in Livello.entries - Livello.ESTREMO) IntStream.range(0, 200).parallel().forEach { seme ->
            var p = nuova(livello, 1000 + seme)
            val visti = mutableSetOf<Passo>()
            while (!p.risolta) {
                val dove = "$livello, seme ${1000 + seme}, aiuto ${visti.size + 1}"
                p = p.applica(Mossa.ChiediAiuto)
                val passo = p.stato.aiuto!!.passo!!
                assertTrue("$dove: ripetuto $passo", visti.add(passo))
                controlla(p, passo, dove)
                p = p.con(Mossa.AvanzaAiuto, Mossa.AvanzaAiuto)
                assertEquals(dove, Gradino.MOSSA, p.stato.aiuto!!.gradino)
            }
            assertEquals(visti.size, p.stato.aiuti)
            assertTrue("gli aiuti non passano da Annulla", p.stato.annulla.isEmpty())
        }
    }

    private fun controlla(p: PartitaSudoku, passo: Passo, dove: String) {
        passo.scrivi?.let { assertEquals("$dove: $passo", p.schema.giusta(it.casella), it.cifra) }
        for (s in passo.togli) assertFalse("$dove: $passo", p.schema.giusta(s.casella) == s.cifra)
        for (gradino in Gradino.entries) {
            val testo = p.spiega(Aiuto(passo, gradino)).testo
            assertTrue("$dove: $testo", testo.length < 330 && testo.endsWith("."))
            assertFalse("$dove: $testo", Regex("la ottava|il [18]\\b|null|  ").containsMatchIn(testo))
        }
    }

    /** Partite a caso, con errori, note, annullamenti e aiuti mescolati. Il messaggio riporta il seme. */
    @Test
    fun aiutiEMosseConvivono() {
        IntStream.range(0, 400).parallel().forEach { seme ->
            val caso = Random(seme)
            var p = nuova(Livello.entries[seme % 4], seme)
            repeat(250) { n ->
                val prima = p
                val dove = "seme $seme, mossa $n"
                val mossa = when (caso.nextInt(20)) {
                    in 0..4 -> Mossa.Seleziona(caso.nextInt(81))
                    in 5..7 -> Mossa.Cifra(prima.stato.selezione?.takeIf { caso.nextInt(4) > 0 }?.let { p.schema.giusta(it) } ?: caso.nextInt(1, 10))
                    8 -> Mossa.Tieni(caso.nextInt(1, 10))
                    9 -> Mossa.CambiaMatita
                    10 -> Mossa.RiempiNote
                    11 -> Mossa.Cancella
                    12, 13 -> Mossa.Annulla
                    14 -> Mossa.Ripeti
                    15 -> Mossa.Verifica
                    16 -> Mossa.ChiudiAiuto
                    17 -> Mossa.ChiediAiuto
                    else -> Mossa.AvanzaAiuto
                }
                if (p.risolta) return@repeat
                p = p.applica(mossa)
                val s = p.stato
                for (c in prima.stato.stampate) assertEquals("$dove: stampata", p.schema.giusta(c), p.cifra(c))
                assertTrue(dove, s.stampate.containsAll(prima.stato.stampate) && s.aiuti >= prima.stato.aiuti)
                for (c in 0..80) if (p.data(c)) assertEquals("$dove: data", 0, s.caselle[c])
                if (mossa == Mossa.ChiediAiuto) {
                    assertTrue(dove, s.aiuto!!.aperto)
                    assertEquals(dove, p.errori.isEmpty(), s.aiuto.passo != null)
                    s.aiuto.passo?.let { controlla(p, it, dove) }
                }
                s.sbagliate?.let { assertTrue("$dove: segno su una casella giusta", p.errori.containsAll(it)) }
                assertEquals(dove, s, Formato.leggiStatoSudoku(Formato.scrivi(s)))
            }
            repeat(p.stato.annulla.size) { p = p.applica(Mossa.Annulla) }
            for (c in 0..80) if (!p.fissa(c)) assertEquals("seme $seme: annullato tutto", 0, p.cifra(c))
        }
    }

    @Test
    fun iTreGradiniContanoUnaVoltaSola() {
        var p = nuova(Livello.FACILE, 1).applica(Mossa.ChiediAiuto)
        val passo = p.stato.aiuto!!.passo!!
        p = p.con(Mossa.AvanzaAiuto, Mossa.ChiudiAiuto)
        assertFalse(p.stato.aiuto!!.aperto)
        p = p.applica(Mossa.ChiediAiuto)
        assertEquals(Aiuto(passo, Gradino.PERCHE), p.stato.aiuto)
        p = p.applica(Mossa.AvanzaAiuto)
        val (casella, cifra) = passo.scrivi!!
        assertEquals(listOf(1, cifra, casella), listOf(p.stato.aiuti, p.cifra(casella), p.stato.selezione))
        // La cifra stampata non si tocca.
        assertEquals(p, p.con(Mossa.Cifra(cifra % 9 + 1), Mossa.Cancella, Mossa.Annulla))
        assertNull(p.applica(Mossa.ChiudiAiuto).stato.aiuto)
        assertEquals(2, p.applica(Mossa.ChiediAiuto).stato.aiuti)
    }

    @Test
    fun conUnErroreLAiutoLoDiceESiFerma() {
        val p = nuova(Livello.FACILE, 1)
        val libera = (0..80).first { !p.data(it) }
        val sbagliata = p.scrivi(libera, p.schema.giusta(libera) % 9 + 1)
        val chiesto = sbagliata.applica(Mossa.ChiediAiuto)
        assertEquals(Aiuto(null), chiesto.stato.aiuto)
        assertEquals(0, chiesto.stato.aiuti)
        assertEquals(chiesto, chiesto.applica(Mossa.AvanzaAiuto))
        val verificata = chiesto.applica(Mossa.Verifica)
        assertNull(verificata.stato.aiuto)
        assertEquals(setOf(libera), verificata.stato.sbagliate)
        val corretta = verificata.scrivi(libera, p.schema.giusta(libera))
        assertNull(corretta.stato.sbagliate)
        assertNotNull(corretta.applica(Mossa.ChiediAiuto).stato.aiuto!!.passo)
    }

    @Test
    fun laVerificaSegnaSoloGliSbagliEIlSegnoSparisceQuandoLaCasellaCambia() {
        val p = nuova(Livello.MEDIO, 2)
        val (a, b, c) = (0..80).filter { !p.data(it) }
        assertEquals("nessun errore", emptySet<Int>(), p.scrivi(a, p.schema.giusta(a)).applica(Mossa.Verifica).stato.sbagliate)
        val verificata = p.scrivi(a, p.schema.giusta(a) % 9 + 1).scrivi(b, p.schema.giusta(b) % 9 + 1)
            .scrivi(c, p.schema.giusta(c)).applica(Mossa.Verifica)
        assertEquals(setOf(a, b), verificata.stato.sbagliate)
        assertEquals(setOf(b), verificata.con(Mossa.Seleziona(a), Mossa.Cancella).stato.sbagliate)
        assertEquals("annullare toglie il segno", setOf(a, b), verificata.applica(Mossa.Annulla).stato.sbagliate)
        assertEquals(setOf(a), verificata.con(Mossa.Annulla, Mossa.Annulla).stato.sbagliate)
    }

    /** Un aiuto che esclude scrive le note anche a chi non le usa, e non torna con Annulla. */
    @Test
    fun leEsclusioniRestano() {
        var p = nuova(Livello.ESPERTO, 3).applica(Mossa.RiempiNote).applica(Mossa.Annulla)
        while (true) {
            p = p.con(Mossa.ChiediAiuto, Mossa.AvanzaAiuto, Mossa.AvanzaAiuto)
            if (p.stato.aiuto!!.passo!!.togli.isNotEmpty()) break
        }
        val togli = p.stato.aiuto!!.passo!!.togli
        fun nessunaTornata(q: PartitaSudoku) = togli.none { it.cifra in q.note(it.casella) }
        assertTrue(togli.all { p.note(it.casella) == p.candidati(it.casella) && p.note(it.casella).isNotEmpty() })
        assertTrue(nessunaTornata(p))
        assertTrue(nessunaTornata(p.applica(Mossa.Ripeti)))
        assertTrue(nessunaTornata(p.con(Mossa.Ripeti, Mossa.Annulla)))
        assertTrue(nessunaTornata(p.applica(Mossa.RiempiNote)))
    }

    /** Letto il perché, si può fare la mossa da soli: l'aiuto dopo è un altro. */
    @Test
    fun chiTogliDaSeLeNoteRiceveIlPassoSuccessivo() {
        var p = nuova(Livello.ESPERTO, 3).applica(Mossa.RiempiNote)
        while (true) {
            p = p.con(Mossa.ChiediAiuto, Mossa.AvanzaAiuto)
            if (p.stato.aiuto!!.passo!!.togli.isNotEmpty()) break
            p = p.applica(Mossa.AvanzaAiuto)
        }
        val primo = p.stato.aiuto!!.passo!!
        val aiuti = p.stato.aiuti
        p = p.applica(Mossa.CambiaMatita)
        for ((i, s) in primo.togli.withIndex()) {
            assertEquals("ancora $i da togliere", primo, p.applica(Mossa.ChiediAiuto).stato.aiuto!!.passo)
            p = p.con(Mossa.Seleziona(s.casella), Mossa.Cifra(s.cifra))
        }
        p = p.applica(Mossa.ChiediAiuto)
        assertFalse(primo == p.stato.aiuto!!.passo)
        assertEquals(listOf(aiuti + 1, Gradino.DOVE), listOf(p.stato.aiuti, p.stato.aiuto!!.gradino))
    }

    @Test
    fun unaCifraSbagliataOCancellataChiudeLAiuto() {
        val p = nuova(Livello.DIFFICILE, 1).applica(Mossa.ChiediAiuto)
        val libera = (0..80).first { !p.data(it) }
        assertEquals("selezionare non lo chiude", p.stato.aiuto, p.applica(Mossa.Seleziona(libera)).stato.aiuto)
        assertEquals("le note non lo chiudono", p.stato.aiuto, p.con(Mossa.RiempiNote).stato.aiuto)
        assertNull(p.scrivi(libera, 5).stato.aiuto)
    }

    private class Caso(
        val tecnica: Tecnica, val cifre: String, val figura: String, val effetto: String, val dove: String, val perche: String,
    )

    private companion object {
        const val SOLUZIONE = "256789134719342856384561279971853642432196785568274913627438591893615427145927368"

        /** La stessa partita in tre momenti: ci si trovano quasi tutte le figure. */
        const val A = "2.6.8913..1...2...38..61.79...85.....321.678.....74...62.43..91...6...2..4592.3.8"
        const val B = "2.678913..1.342...384.61.79...85.....321.678.....74...62.43..91...6...2..4592.3.8"
        const val C = "256789134.1.3428..384561279...85.....321.678....274...62.43..91...6...2..4592.3.8"
        const val D = "256789134.1.342856384561279...853.42432196785...274..362.43..91..361.42714592.3.8"

        fun nome(casella: Int) = "r${casella / 9 + 1}c${casella % 9 + 1}"

        val casi = listOf(
            Caso(
                Tecnica.ULTIMA_CASELLA, B, "r3c4", "r3c4=5",
                "Guarda il riquadro in alto al centro: c’è una cifra da scrivere.",
                "Nel riquadro in alto al centro resta una casella sola: ci va la cifra che manca.",
            ),
            Caso(
                Tecnica.SINGOLO_NASCOSTO_RIQUADRO, A, "r2c4", "r2c4=3",
                "Guarda il riquadro in alto al centro: c’è una cifra da scrivere.",
                "Nel riquadro in alto al centro il 3 può stare in una casella sola: le altre sono occupate oppure " +
                    "hanno già un 3 in riga, colonna o riquadro.",
            ),
            Caso(
                Tecnica.SINGOLO_NASCOSTO_LINEA, A, "r1c9", "r1c9=4",
                "Guarda la prima riga: c’è una cifra da scrivere.",
                "Nella prima riga il 4 può stare in una casella sola: le altre sono occupate oppure hanno già un " +
                    "4 in riga, colonna o riquadro.",
            ),
            Caso(
                Tecnica.SINGOLO_NUDO, A, "r2c5", "r2c5=4",
                "Guarda il riquadro in alto al centro: c’è una cifra da scrivere.",
                "Nella casella in evidenza è possibile una cifra sola: le altre otto sono già nella sua riga, " +
                    "nella sua colonna o nel suo riquadro.",
            ),
            Caso(
                Tecnica.CANDIDATI_BLOCCATI, A, "r4c9 r6c9", "r4c7-2 r6c7-2",
                "Guarda la nona colonna: c’è qualcosa da escludere.",
                "Nella nona colonna il 2 può stare solo nelle due caselle in evidenza, entrambe nel riquadro al " +
                    "centro a destra. Uno di quei posti sarà suo: si può escludere dal resto di quel riquadro.",
            ),
            Caso(
                Tecnica.COPPIA_NUDA, A, "r1c2 r1c4", "r1c9-5",
                "Guarda la prima riga: c’è qualcosa da escludere.",
                "Nella prima riga ci sono due caselle che ammettono solo 5 e 7. Quelle cifre andranno lì, in " +
                    "qualche ordine: si possono escludere dalle altre caselle di quella riga.",
            ),
            Caso(
                Tecnica.COPPIA_NASCOSTA, A, "r2c4 r2c7", "r2c4-5 r2c4-7 r2c7-4 r2c7-5 r2c7-6",
                "Guarda la seconda riga: c’è qualcosa da escludere.",
                "Nella seconda riga le cifre 3 e 8 possono stare solo nelle due caselle in evidenza. Quei posti " +
                    "servono tutti a loro: ogni altra cifra si può escludere da lì.",
            ),
            Caso(
                Tecnica.TERNA_NUDA, A, "r1c9 r2c9 r5c9", "r4c9-4 r4c9-6 r6c9-5 r6c9-6 r8c9-4 r8c9-5",
                "Guarda la nona colonna: c’è qualcosa da escludere.",
                "Nella nona colonna ci sono tre caselle che ammettono solo 4, 5 e 6. Quelle cifre andranno lì, in " +
                    "qualche ordine: si possono escludere dalle altre caselle di quella colonna.",
            ),
            Caso(
                Tecnica.TERNA_NASCOSTA, A, "r2c1 r2c3 r2c4", "r2c1-4 r2c1-5 r2c3-4 r2c4-5",
                "Guarda la seconda riga: c’è qualcosa da escludere.",
                "Nella seconda riga le cifre 3, 7 e 9 possono stare solo nelle tre caselle in evidenza. Quei " +
                    "posti servono tutti a loro: ogni altra cifra si può escludere da lì.",
            ),
            Caso(
                Tecnica.X_WING, C, "r4c2 r6c2 r4c7 r6c7", "r4c8-6 r4c9-6 r6c8-6 r6c9-6",
                "Guarda la seconda e la settima colonna: c’è qualcosa da escludere.",
                "Nella seconda e nella settima colonna il 6 può stare solo in due righe, sempre le stesse. Le due " +
                    "colonne occupano così il suo posto in entrambe: si può escludere dal resto di quelle righe.",
            ),
            Caso(
                Tecnica.SKYSCRAPER, A, "r1c2 r2c8 r6c2 r6c8", "r1c9-5 r2c1-5",
                "Guarda la seconda e l’ottava colonna: c’è qualcosa da escludere.",
                "Nella seconda e nell’ottava colonna il 5 ha due soli posti per parte. Due di quei posti sono " +
                    "nella stessa riga, quindi non possono essere giusti entrambi: il 5 è per forza in almeno uno " +
                    "degli altri due. Si può escludere dalle caselle che li incrociano entrambi.",
            ),
            Caso(
                Tecnica.XY_WING, D, "r7c3 r2c3 r8c1", "r2c1-9",
                "Guarda la terza colonna e il riquadro in basso a sinistra: c’è qualcosa da escludere.",
                "La casella con 7 e 8 fa da perno. Se vale 7, quella con 7 e 9 diventa 9; se vale 8, lo diventa " +
                    "quella con 8 e 9. In ogni caso il 9 finisce in una delle due: si può escludere dalle caselle che " +
                    "le incrociano entrambe.",
            ),
            Caso(
                Tecnica.SWORDFISH, A, "r4c2 r6c2 r2c7 r4c7 r6c7 r2c9 r4c9 r6c9", "r2c8-6 r4c8-6 r6c8-6",
                "Guarda la seconda, la settima e la nona colonna: c’è qualcosa da escludere.",
                "Nella seconda, nella settima e nella nona colonna il 6 può stare solo in tre righe, sempre le " +
                    "stesse. Le tre colonne occupano così il suo posto in tutte e tre: si può escludere dal resto di " +
                    "quelle righe.",
            ),
            Caso(
                Tecnica.QUATERNA_NUDA, A, "r1c9 r2c9 r5c9 r8c9", "r4c9-4 r4c9-6 r6c9-5 r6c9-6",
                "Guarda la nona colonna: c’è qualcosa da escludere.",
                "Nella nona colonna ci sono quattro caselle che ammettono solo 4, 5, 6 e 7. Quelle cifre andranno " +
                    "lì, in qualche ordine: si possono escludere dalle altre caselle di quella colonna.",
            ),
            Caso(
                Tecnica.QUATERNA_NASCOSTA, A, "r2c1 r2c3 r2c4 r2c7", "r2c1-4 r2c1-5 r2c3-4 r2c4-5 r2c7-4 r2c7-5 r2c7-6",
                "Guarda la seconda riga: c’è qualcosa da escludere.",
                "Nella seconda riga le cifre 3, 7, 8 e 9 possono stare solo nelle quattro caselle in evidenza. " +
                    "Quei posti servono tutti a loro: ogni altra cifra si può escludere da lì.",
            ),
        )
    }
}
