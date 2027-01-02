package it.crucidiano.strumenti

import it.crucidiano.motori.Livello
import it.crucidiano.motori.Tipo
import it.crucidiano.motori.crucipuzzle.Direzione
import it.crucidiano.motori.crucipuzzle.SchemaCrucipuzzle
import it.crucidiano.motori.crucipuzzle.Tema
import it.crucidiano.motori.crucipuzzle.generaCrucipuzzle
import it.crucidiano.motori.lettere
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import kotlin.random.Random

/** I test di Gradle partono dalla cartella del modulo. */
val contenuti by lazy { leggiContenuti(File("../contenuti")) }

private val versi = listOf(0 to 1, 1 to 0, 1 to 1, -1 to 1, 0 to -1, -1 to 0, -1 to -1, 1 to -1)
private val direzioni = mapOf(Livello.FACILE to 2, Livello.MEDIO to 4, Livello.DIFFICILE to 8, Livello.ESTREMO to 8)
private val livelli = direzioni.keys

/** Le caselle di ogni punto in cui si legge [p], cercato senza usare il codice del generatore. */
private fun SchemaCrucipuzzle.letture(p: String): List<List<Int>> = griglia.indices.flatMap { da ->
    versi.mapNotNull { (dr, dc) ->
        val posti = p.indices.map { (da / lato + dr * it) to (da % lato + dc * it) }
        posti.map { (r, c) -> r * lato + c }
            .takeIf { posti.all { (r, c) -> r in 0 until lato && c in 0 until lato } && it.indices.all { i -> griglia[it[i]] == p[i] } }
    }
}

class CrucipuzzleTest {
    /** Criterio P1, con un limite: chi non riesce in 60 tentativi sul telefono si farebbe notare. */
    private fun genera(tema: Tema, lato: Int, livello: Livello, seme: Int): SchemaCrucipuzzle {
        var giri = 0
        return generaCrucipuzzle(contenuti, tema, lato, livello, Random(seme)) { ++giri > 60 }
            ?: throw AssertionError("Non riesce: $tema $lato $livello, seme $seme")
    }

    /** Criteri P1, P2, P3 e P4 su tutte le combinazioni. */
    @Test
    fun ogniCombinazioneRiesceVentiVolteSuVentiEdECorretta() {
        val note = contenuti.voci.groupBy { it.risposta }
        val usate = mutableMapOf<Livello, MutableSet<Direzione>>()
        for (tema in Tema.entries) for (lato in listOf(8, 10, 12)) for (livello in livelli) repeat(20) { seme ->
            val s = genera(tema, lato, livello, seme)
            val dove = "$tema $lato $livello, seme $seme"
            val coperte = mutableSetOf<Int>()
            for (n in s.parole) {
                val lettura = s.letture(n.p).singleOrNull() ?: throw AssertionError("$dove: ${n.p} non compare una volta sola")
                assertEquals("$dove: ${n.p}", lettura, n.caselle(lato))
                assertTrue("$dove: ${n.p} va ${n.dir}", versi.indexOf(n.dir.dr to n.dir.dc) < direzioni.getValue(livello))
                assertTrue("$dove: ${n.p}", n.p.length >= 3 && n.p == lettere(n.testo))
                assertTrue("$dove: ${n.p} è di un altro tema", note.getValue(n.p).any { if (tema == Tema.MISTO) it.materia != "" else it.materia == tema.name.lowercase() })
                coperte += lettura
                usate.getOrPut(livello) { mutableSetOf() } += n.dir
            }
            for (a in s.parole) for (b in s.parole) assertTrue("$dove: ${a.p} in ${b.p}", a === b || (a.p !in b.p && a.p.reversed() !in b.p))
            val rimaste = s.griglia.indices.filter { it !in coperte }.map { s.griglia[it] }.joinToString("")
            assertEquals(dove, lettere(s.chiave.testo), rimaste)
            assertTrue("$dove: ${s.chiave}", rimaste.length in if (lato == 8) 4..10 else 12..25)
            assertTrue("$dove: indizio", s.chiave.indizio.isNotEmpty())
            assertEquals("$dove: ${s.chiave}", rimaste.length, s.chiave.gruppi.sum())
            for (v in contenuti.vietate) for (lettura in s.letture(v)) {
                assertTrue("$dove: $v", s.parole.any { it.caselle(lato).containsAll(lettura) })
            }
        }
        assertEquals("ogni livello usa tutte le sue direzioni", direzioni, usate.mapValues { it.value.size })
    }

    /** Senza l'elenco davanti si trovano solo parole che si conoscono: una sola, di almeno quattro lettere e non rara. */
    @Test
    fun alLivelloEstremoLeParoleSiPossonoScoprire() {
        val note = contenuti.voci.groupBy { it.risposta }
        val quante = listOf(8, 10, 12).map { lato ->
            Tema.entries.flatMap { tema ->
                (0 until 10).map { seme ->
                    val s = genera(tema, lato, Livello.ESTREMO, seme)
                    for (n in s.parole) assertTrue(
                        "$tema $lato, seme $seme: ${n.testo}",
                        n.p.length >= 4 && n.testo.length == n.p.length && note.getValue(n.p).any { tema.comprende(it.materia) && it.notorieta <= 2 },
                    )
                    s.parole.size
                }
            }.sorted().let { it[it.size / 2] }
        }
        listOf(12, 16, 24).zip(quante) { atteso, vero -> assertTrue("$quante", vero in atteso - 1..atteso + 1) }
    }

    /**
     * Le parole solo del crucipuzzle escono davvero, circa una su venti: sono quasi tutte lunghe, e i buchi si riempiono con quelle
     * fino a 7 lettere. Quelle solo riconosciute mai. Aggettivi e verbi sono pochi.
     */
    @Test
    fun leParoleSoloDelCrucipuzzleEsconoNelMisto() {
        val sole = contenuti.voci.filter { it.definizioni.isEmpty() }.associateBy { it.risposta }
        val riconosciute = contenuti.riconosciute.toSet()
        val uscite = livelli.flatMap { livello -> listOf(10, 12).flatMap { lato -> (0 until 25).flatMap { genera(Tema.MISTO, lato, livello, it).parole.map { n -> n.p } } } }
        val nuove = uscite.mapNotNull { sole[it] }
        val altre = nuove.count { it.tipo == Tipo.AGGETTIVO || it.tipo == Tipo.VERBO }
        assertTrue(uscite.none { it in riconosciute })
        assertTrue("${nuove.size} su ${uscite.size}", nuove.size * 1000 / uscite.size in 30..150)
        assertTrue("$altre su ${nuove.size}", altre in 1..nuove.size / 5)
    }

    @Test
    fun loStessoSemeDaLoStessoSchema() {
        assertEquals(genera(Tema.STORIA, 10, Livello.MEDIO, 7), genera(Tema.STORIA, 10, Livello.MEDIO, 7))
    }

    @Test
    fun ilNumeroDiParoleCresceConLaMisura() {
        val mediane = listOf(8, 10, 12).map { lato -> (0 until 30).map { genera(Tema.MISTO, lato, Livello.MEDIO, it).parole.size }.sorted()[15] }
        listOf(12, 15, 23).zip(mediane) { atteso, vero -> assertTrue("$mediane", vero in atteso - 1..atteso + 1) }
    }

    /** Le chiavi uscite da poco tornano solo quando non ce ne sono altre. */
    @Test
    fun leChiaviRecentiSiEvitano() {
        val evita = contenuti.frasi.shuffled(Random(1)).take(150).map { it.testo }.toSet()
        repeat(200) { seme ->
            val chiave = generaCrucipuzzle(contenuti, Tema.NATURA, 10, Livello.FACILE, Random(seme), evita)!!.chiave.testo
            assertTrue(chiave, chiave !in evita)
        }
        val tutte = contenuti.frasi.map { it.testo }.toSet()
        assertTrue(generaCrucipuzzle(contenuti, Tema.NATURA, 10, Livello.FACILE, Random(1), tutte)!!.chiave.testo in tutte)
    }

    @Test
    fun siPuoInterrompere() = assertNull(generaCrucipuzzle(contenuti, Tema.MISTO, 12, Livello.DIFFICILE, Random(1)) { true })
}
