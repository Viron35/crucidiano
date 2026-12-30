package it.crucidiano.app.aggiornamento

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import org.json.JSONException
import org.json.JSONObject
import java.io.File
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URI
import java.security.MessageDigest

/** Un file APK pubblicato. L'[impronta] SHA-256 la calcola GitHub quando lo riceve. */
class Versione(val nome: String, val indirizzo: String, val byte: Long, val impronta: String?)

/** GitHub ha risposto, ma non come serve. */
class RispostaInattesa(val codice: Int) : IOException("Risposta $codice")
class FileRovinato : IOException("Il file non è quello pubblicato")

/**
 * L'unico punto dell'app che usa la rete, e solo quando glielo si chiede: legge l'ultima versione pubblicata su GitHub e la
 * scarica in [cartella]. La [chiave] può soltanto leggere quella repo; vuota nelle versioni compilate fuori da GitHub.
 */
class Aggiornatore(
    private val cartella: File, private val chiave: String, private val attuale: String,
    private val indirizzo: String = "https://api.github.com/repos/Viron35/crucidiano/releases/latest",
) {
    val disponibile get() = chiave.isNotEmpty()

    /** L'ultima versione, oppure null se quella installata non è più vecchia. */
    suspend fun cerca(): Versione? = withContext(Dispatchers.IO) {
        val risposta = apri(indirizzo, "application/vnd.github+json", conChiave = true)
        val testo = try {
            if (risposta.responseCode != 200) throw RispostaInattesa(risposta.responseCode)
            risposta.inputStream.bufferedReader().use { it.readText() }
        } finally {
            risposta.disconnect()
        }
        val json = try { JSONObject(testo) } catch (_: JSONException) { throw RispostaInattesa(200) }
        val nome = json.getString("tag_name").removePrefix("v")
        if (!piuNuova(nome, attuale)) {
            cartella.deleteRecursively() // l'APK appena installato non serve più
            return@withContext null
        }
        val file = json.getJSONArray("assets").run { (0 until length()).map(::getJSONObject) }
            .firstOrNull { it.getString("name").endsWith(".apk") } ?: throw RispostaInattesa(200)
        Versione(
            nome, file.getString("url"), file.getLong("size"),
            file.optString("digest").takeIf { it.startsWith("sha256:") }?.removePrefix("sha256:"),
        )
    }

    /** Scarica e controlla. Se il file c'è già, intero, non lo riscarica. */
    suspend fun scarica(versione: Versione, avanzamento: (Float) -> Unit): File = withContext(Dispatchers.IO) {
        val file = File(cartella, "crucidiano-${versione.nome}.apk")
        if (integro(file, versione)) return@withContext file
        cartella.deleteRecursively()
        cartella.mkdirs()
        val risposta = apriFile(versione.indirizzo)
        try {
            if (risposta.responseCode != 200) throw RispostaInattesa(risposta.responseCode)
            risposta.inputStream.use { da ->
                file.outputStream().use { a ->
                    val pezzo = ByteArray(64 * 1024)
                    var scaricati = 0L
                    while (true) {
                        ensureActive()
                        val letti = da.read(pezzo)
                        if (letti < 0) break
                        a.write(pezzo, 0, letti)
                        scaricati += letti
                        avanzamento((scaricati.toFloat() / versione.byte).coerceAtMost(1f))
                    }
                }
            }
        } finally {
            risposta.disconnect()
        }
        if (!integro(file, versione)) {
            file.delete()
            throw FileRovinato()
        }
        file
    }

    /** GitHub rimanda a un altro sito, che non deve ricevere la chiave: per questo il passaggio si fa a mano. */
    private fun apriFile(indirizzo: String): HttpURLConnection {
        val prima = apri(indirizzo, "application/octet-stream", conChiave = true)
        if (prima.responseCode !in 300..399) return prima
        val altrove = prima.getHeaderField("Location") ?: throw RispostaInattesa(prima.responseCode)
        prima.disconnect()
        return apri(altrove, "application/octet-stream", conChiave = false)
    }

    private fun apri(indirizzo: String, formato: String, conChiave: Boolean) =
        (URI(indirizzo).toURL().openConnection() as HttpURLConnection).apply {
            instanceFollowRedirects = false
            connectTimeout = 15_000
            readTimeout = 30_000
            setRequestProperty("Accept", formato)
            setRequestProperty("User-Agent", "Crucidiano") // quello di Android direbbe il modello del telefono
            if (conChiave) setRequestProperty("Authorization", "Bearer $chiave")
        }

    private fun integro(file: File, versione: Versione): Boolean {
        if (file.length() != versione.byte) return false
        if (versione.impronta == null) return true // Android controlla comunque la firma
        val conto = MessageDigest.getInstance("SHA-256")
        file.inputStream().use { da ->
            val pezzo = ByteArray(64 * 1024)
            while (true) { val letti = da.read(pezzo); if (letti < 0) break; conto.update(pezzo, 0, letti) }
        }
        return conto.digest().joinToString("") { "%02x".format(it) } == versione.impronta
    }
}

/** Confronta i numeri, non il testo: la 0.10.0 viene dopo la 0.9.0. */
internal fun piuNuova(proposta: String, attuale: String): Boolean {
    fun numeri(versione: String) = versione.split(".").map { it.toIntOrNull() ?: 0 }
    val (a, b) = numeri(proposta) to numeri(attuale)
    val diverso = (0 until maxOf(a.size, b.size)).firstOrNull { a.getOrElse(it) { 0 } != b.getOrElse(it) { 0 } } ?: return false
    return a.getOrElse(diverso) { 0 } > b.getOrElse(diverso) { 0 }
}
