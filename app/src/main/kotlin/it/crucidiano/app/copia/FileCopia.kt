package it.crucidiano.app.copia

import it.crucidiano.app.dati.Contenuto
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.decodeFromJsonElement
import kotlinx.serialization.json.encodeToJsonElement
import kotlinx.serialization.json.int
import kotlinx.serialization.json.put
import java.io.InputStream
import java.security.MessageDigest
import java.time.LocalDate

sealed interface Lettura {
    data class Riuscita(val contenuto: Contenuto) : Lettura
    /** Il file viene da una versione dell'app più nuova di questa. */
    data object Recente : Lettura
    /** Non è un file di Crucidiano, oppure è rovinato. */
    data object Rovinata : Lettura
}

/**
 * Il file con le partite: `{"app":"crucidiano","v":1,"versione":900,"impronta":"…","dati":{…}}`. L'[impronta] fa
 * scoprire un file troncato o modificato. `versione` è quella dell'app che lo ha scritto.
 */
object FileCopia {
    private const val V = 1
    private const val INIZIO = """{"app":"crucidiano","""
    private val json = Json { encodeDefaults = true }

    fun nome(oggi: LocalDate) = "crucidiano-$oggi.json"

    fun scrivi(contenuto: Contenuto, versione: Int): String {
        val dati = json.encodeToJsonElement(contenuto)
        return buildJsonObject {
            put("app", "crucidiano"); put("v", V); put("versione", versione); put("impronta", impronta(V, versione, dati)); put("dati", dati)
        }.toString()
    }

    /** Si sceglie tra tutti i file del dispositivo: se non comincia come dovrebbe non si legge oltre, potrebbe essere un film. */
    fun leggi(file: InputStream, versione: Int): Lettura {
        if (file.readNBytes(INIZIO.length).decodeToString() != INIZIO) return Lettura.Rovinata
        return leggi(INIZIO + file.readBytes().decodeToString(), versione)
    }

    private fun leggi(testo: String, versione: Int): Lettura = try {
        val tutto = json.parseToJsonElement(testo) as JsonObject
        val dati = tutto.getValue("dati")
        fun numero(nome: String) = (tutto.getValue(nome) as JsonPrimitive).int
        val (v, scrittoDa) = numero("v") to numero("versione")
        when {
            v > V || scrittoDa > versione -> Lettura.Recente
            (tutto.getValue("impronta") as JsonPrimitive).content != impronta(v, scrittoDa, dati) -> Lettura.Rovinata
            else -> Lettura.Riuscita(json.decodeFromJsonElement<Contenuto>(dati))
        }
    } catch (_: SerializationException) { Lettura.Rovinata
    } catch (_: IllegalArgumentException) { Lettura.Rovinata
    } catch (_: NoSuchElementException) { Lettura.Rovinata
    } catch (_: ClassCastException) { Lettura.Rovinata }

    private fun impronta(v: Int, versione: Int, dati: JsonElement) =
        MessageDigest.getInstance("SHA-256").digest("$v $versione $dati".toByteArray()).joinToString("") { "%02x".format(it) }
}
