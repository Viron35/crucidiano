package it.crucidiano.motori.crucipuzzle

import it.crucidiano.motori.Livello
import it.crucidiano.motori.lettere
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient

/**
 * Da dove vengono le parole. [MISTO] le prende da tutte le materie dell'archivio, anche da quelle che non sono un tema.
 * Le parole senza materia servono alle parole crociate; qui valgono solo come parole fuori elenco.
 */
enum class Tema(val nome: String) {
    ARTE("Arte"), CINEMA("Cinema"), CIVICA("Civica"), CUCINA("Cucina"), CULTURA("Cultura"), GEOGRAFIA("Geografia"),
    LETTERATURA("Letteratura"), MATEMATICA("Matematica"), MITOLOGIA("Mitologia"), MUSICA("Musica"), NATURA("Natura"),
    SCIENZE("Scienze"), SPORT("Sport"), STORIA("Storia"), TECNOLOGIA("Tecnologia"), MISTO("Misto");

    fun comprende(materia: String) = (this == MISTO && materia.isNotEmpty()) || name.equals(materia, ignoreCase = true)
}

/** Come sulla bussola: E verso destra, S verso il basso. Prima quelle del livello Facile, poi le altre del Medio. */
enum class Direzione(val dr: Int, val dc: Int) {
    E(0, 1), S(1, 0), SE(1, 1), NE(-1, 1), O(0, -1), N(-1, 0), NO(-1, -1), SO(1, -1);

    val diagonale get() = dr != 0 && dc != 0
}

/** Le direzioni in cui sono scritte le parole di un livello. */
val Livello.direzioni: List<Direzione>
    get() = Direzione.entries.take(when (this) { Livello.FACILE -> 2; Livello.MEDIO -> 4; else -> 8 })

/** Una parola dell'elenco: [p] sono le sue lettere nella griglia, a partire da riga [r] e colonna [c]. */
@Serializable
data class Nascosta(val testo: String, val p: String, val r: Int, val c: Int, val dir: Direzione) {
    fun caselle(lato: Int) = p.indices.map { (r + dir.dr * it) * lato + c + dir.dc * it }
}

@Serializable
data class Chiave(val testo: String, val indizio: String) {
    /** Quante lettere ha ogni parola della chiave, nell'ordine. */
    val gruppi: List<Int> get() = testo.split(Regex("""[^\p{L}]+""")).map { lettere(it).length }.filter { it > 0 }
}

/** Lo schema non cambia mai dopo la creazione. */
@Serializable
data class SchemaCrucipuzzle(
    val v: Int = 1,
    val gioco: String = "crucipuzzle",
    val livello: Livello,
    val tema: Tema,
    val lato: Int,
    val griglia: String,
    val parole: List<Nascosta>,
    val chiave: Chiave,
) {
    /** Le caselle che nessuna parola copre, in ordine di lettura: formano la chiave. */
    @Transient
    val rimaste: List<Int> = parole.flatMapTo(mutableSetOf()) { it.caselle(lato) }.let { coperte -> griglia.indices.filter { it !in coperte } }

    init {
        require(lato in MISURE && griglia.length == lato * lato) { "Griglia non valida" }
        for (n in parole) {
            val (ultimaR, ultimaC) = n.r + n.dir.dr * (n.p.length - 1) to n.c + n.dir.dc * (n.p.length - 1)
            require(listOf(n.r, n.c, ultimaR, ultimaC).all { it in 0 until lato }) { "Fuori dalla griglia: ${n.p}" }
            require(n.caselle(lato).map { griglia[it] }.joinToString("") == n.p) { "Fuori posto: ${n.p}" }
        }
        require(rimaste.map { griglia[it] }.joinToString("") == lettere(chiave.testo)) { "La chiave non torna" }
    }

    companion object {
        val MISURE = listOf(8, 10, 12)
    }
}
