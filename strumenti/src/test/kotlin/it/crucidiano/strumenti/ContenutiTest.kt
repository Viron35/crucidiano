package it.crucidiano.strumenti

import it.crucidiano.motori.Archivio
import it.crucidiano.motori.Tipo
import it.crucidiano.motori.crucipuzzle.conosciute
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class ContenutiTest {
    @get:Rule val cartella = TemporaryFolder()

    @Test
    fun iContenutiVeriSonoValidiEArrivanoInteriNellApp() {
        assertTrue(contenuti.voci.size > 58_000 && contenuti.frasi.size > 400 && contenuti.vietate.isNotEmpty())
        assertEquals(contenuti, Archivio.leggi(contenuti.inTesto()))
    }

    /** Gli inglesismi e le abbreviazioni italiane sì, le parole che un italiano non usa e i pezzi di parola no. */
    @Test
    fun leParoleSoloInglesiEIPezziDiParolaNonCiSono() {
        val risposte = contenuti.voci.map { it.risposta }.toSet()
        for (p in listOf("LOST", "RAIN", "WHO", "CAR", "CUT", "OLD", "OTO", "IPO", "ONE")) assertTrue(p, p !in risposte)
        for (p in listOf("BUSINESS", "RELAX", "WEEKEND", "FILM", "BAR", "TENENTE", "TEN", "ECC", "OBLO")) assertTrue(p, p in risposte)
        assertTrue(contenuti.voci.none { it.materia == "inglese" })
    }

    /** Ciò che è stato scartato, con il suo motivo, non deve rientrare con un file nuovo. */
    @Test
    fun leParoleScartateNonRientrano() {
        val scartate = File("../contenuti/scartate.tsv").readLines().drop(1).map { it.substringBefore('\t') }
        assertTrue(scartate.size > 400)
        assertEquals(emptySet<String>(), (contenuti.voci.map { it.risposta } + contenuti.riconosciute).toSet().intersect(scartate.toSet()))
    }

    /** Le regole dell'utente: sostantivi, nomi propri, aggettivi e infiniti. Verbi coniugati, avverbi e pronomi no. */
    @Test
    fun leParoleSoloDelCrucipuzzleRispettanoLeRegole() {
        val note = contenuti.conosciute()
        for (p in listOf("MARESCIALLO", "TEMPERATURA", "INGHILTERRA", "MICHELA", "MERAVIGLIOSO", "FESTEGGIARE", "ARRUGGINITA")) assertTrue(p, p in note)
        for (p in listOf("SONO", "VEDO", "APRE", "DICE", "CORREVO", "AVEVANO", "SCUSATEMI", "AVERLO", "VELOCEMENTE", "QUELLI", "DELLA", "VOLER")) {
            assertTrue(p, p !in note)
        }
        val sole = contenuti.voci.filter { it.definizioni.isEmpty() }
        assertTrue("${sole.size}", sole.size > 3_500 && contenuti.riconosciute.size > 10_000)
        assertEquals("i sostantivi sono i più numerosi", Tipo.SOSTANTIVO, sole.groupBy { it.tipo }.maxBy { it.value.size }.key)
    }

    @Test
    fun leRegoleDelleDefinizioni() {
        for (buona in listOf("Nel 146 a.C.", "Studio di Monsters & Co.", "Il segno della croce...", "Regista di E.T.", "Una voce")) {
            assertNull(buona, difetto("PIU", buona))
        }
        assertEquals("punto finale", difetto("PIU", "Una frase con il punto."))
        assertEquals("definizione più lunga di 70 caratteri", difetto("PIU", "a".repeat(71)))
        assertEquals("contiene la risposta", difetto("ARTE", "Si mette da parte"))
        assertNull("le parole di due lettere stanno quasi ovunque", difetto("RE", "Sovrano di tre regni"))
    }

    /** Un contenuto sbagliato deve fermare la compilazione, dicendo dov'è. */
    @Test
    fun ogniErroreVieneSegnalatoConLaRiga() {
        val parole = cartella.newFolder("parole")
        parole.resolve("a.tsv").writeText(
            """
            risposta	testo	notorietà	materia	livello	tipo	definizione
            CITTA	CITTÀ	1	storia	1		Ha un sindaco
            CITTA	CITTÀ	1	storia	2		Ha un sindaco
            CITTA	CITTÀ	2	storia	2		Roma lo è
            LOST	LOST	1	inglese	1		Perso, a Londra
            TEN	ten.	1	storia	1		Ha due stellette
            CASA	CASE	1	storia	1		Ci si abita
            MARE	MARE	1	stelle	1		È salato
            LAGO	LAGO	4	storia	7		È dolce
            FIUME	FIUME	1	storia	1	
            MONTE	MONTE	1	storia	1		L'apostrofo è sbagliato
            ISOLA	ISOLA	1	storia	2	ingegno	È in mezzo
            CAPO	CAPO	1	storia	3	bello	Comanda

            """.trimIndent(),
        )
        cartella.root.resolve("chiavi.tsv").writeText("frase\tindizio\nTroppo corta\tProva\nChi va piano va sano\t\nChi va piano, va sano\tProverbio\n")
        cartella.root.resolve("vietate.tsv").writeText("parola\nano\n")
        cartella.root.resolve("crucipuzzle.tsv").writeText(
            """
            testo	notorietà	materia	tipo
            PERLA	1	generale	sostantivo
            PERLA	1	generale	sostantivo
            CORREVO	1	sport	verbo
            BELLO	1		aggettivo
            BENE	1	generale	avverbio
            CANE SCIOLTO	1	natura	sostantivo
            TEMPO	5	natura	sostantivo

            """.trimIndent(),
        )
        cartella.root.resolve("riconosciute.tsv").writeText("parola\nPERLA\nBLU\nBRILLANTE\n")
        val problemi = assertThrows(ContenutiNonValidi::class.java) { leggiContenuti(cartella.root) }.problemi
        val attesi = listOf(
            "a.tsv:3: definizione doppia", "a.tsv:4: testo o notorietà", "a.tsv:5: materia sconosciuta: inglese", "a.tsv:6: ten.: serve in maiuscolo e senza punti", "a.tsv:7: CASA non corrisponde", "a.tsv:8: materia sconosciuta: stelle",
            "a.tsv:9: notorietà 4", "a.tsv:9: livello 7", "a.tsv:10: servono 7 colonne", "a.tsv:11: carattere sbagliato", "a.tsv:12: tipo ingegno", "a.tsv:13: tipo bello",
            "chiavi.tsv:2: 11 lettere", "chiavi.tsv:3: manca", "chiavi.tsv:4: frase doppia", "vietate.tsv:2: servono almeno 4",
            "crucipuzzle.tsv:3: PERLA c'è già", "crucipuzzle.tsv:4: CORREVO: i verbi", "crucipuzzle.tsv:5: materia", "crucipuzzle.tsv:6: tipo sconosciuto: avverbio",
            "crucipuzzle.tsv:7: CANE SCIOLTO: serve", "crucipuzzle.tsv:8: notorietà 5", "riconosciute.tsv:2: PERLA c'è già", "riconosciute.tsv:3: BLU: servono",
        )
        for (a in attesi) assertTrue("$a\n$problemi", problemi.any { it.startsWith(a) })
        assertEquals("$problemi", attesi.size, problemi.size)
    }
}
