package it.crucidiano.app.impostazioni

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import it.crucidiano.app.aspetto.Penna
import it.crucidiano.app.crociate.SceltaCrociate
import it.crucidiano.app.crucipuzzle.SceltaCrucipuzzle
import it.crucidiano.motori.Livello
import it.crucidiano.motori.crociate.SchemaCrociate
import it.crucidiano.motori.crucipuzzle.SchemaCrucipuzzle
import it.crucidiano.motori.crucipuzzle.Tema
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** La mano che tocca: decide da che lato stanno tastiera e comandi. Nell'ordine in cui si vedono. */
enum class Mano(val nome: String) { SINISTRA("Sinistra"), DESTRA("Destra") }

data class Impostazioni(
    val penna: Penna = Penna.BLU,
    val mano: Mano = Mano.DESTRA,
    val cronometro: Boolean = false,
    val vibrazione: Boolean = true,
    val animazioni: Boolean = true,
    /** Gli sbagli si segnano appena scritti, senza chiedere Verifica. */
    val erroriSubito: Boolean = false,
    /** Riga, colonna e riquadro della casella scelta. */
    val zona: Boolean = true,
    val cifreUguali: Boolean = true,
)

/** Quanto è durata la creazione di uno schema, in millisecondi. Si legge in "Informazioni". */
data class TempoCreazione(val livello: Livello, val durata: Long, val lato: Int? = null)

class ArchivioImpostazioni(private val dati: DataStore<Preferences>) {
    val impostazioni: Flow<Impostazioni> = dati.data.map { it.impostazioni() }

    private fun Preferences.impostazioni() = Impostazioni().let { iniziali ->
        Impostazioni(
            this[PENNA].voce(iniziali.penna), this[MANO].voce(iniziali.mano), this[CRONOMETRO] ?: iniziali.cronometro,
            this[VIBRAZIONE] ?: iniziali.vibrazione, this[ANIMAZIONI] ?: iniziali.animazioni, this[ERRORI_SUBITO] ?: iniziali.erroriSubito,
            this[ZONA] ?: iniziali.zona, this[CIFRE_UGUALI] ?: iniziali.cifreUguali,
        )
    }

    /** L'ultimo livello scelto, già selezionato alla partita successiva. */
    val livelloSudoku: Flow<Livello> = dati.data.map { it[LIVELLO_SUDOKU].voce(Livello.FACILE) }

    val ultimeCrociate: Flow<SceltaCrociate> = dati.data.map { p ->
        SceltaCrociate(
            lato = p[CROCIATE_LATO]?.takeIf { it in SchemaCrociate.MISURE } ?: SchemaCrociate.MISURE.first(),
            livello = p[CROCIATE_LIVELLO].voce(Livello.FACILE).coerceAtMost(Livello.DIFFICILE),
        )
    }

    val ultimoCrucipuzzle: Flow<SceltaCrucipuzzle> = dati.data.map { p ->
        SceltaCrucipuzzle(
            tema = if (p[CRUCIPUZZLE_TEMA] == A_SORPRESA) null else p[CRUCIPUZZLE_TEMA].voce(Tema.MISTO),
            lato = p[CRUCIPUZZLE_LATO]?.takeIf { it in SchemaCrucipuzzle.MISURE } ?: SchemaCrucipuzzle.MISURE.first(),
            livello = p[CRUCIPUZZLE_LIVELLO].voce(Livello.FACILE).takeIf { it != Livello.ESPERTO } ?: Livello.DIFFICILE,
        )
    }

    /** Le chiavi degli ultimi crucipuzzle, da non ripetere subito. */
    val chiaviRecenti: Flow<Set<String>> = dati.data.map { it[CRUCIPUZZLE_CHIAVI].orEmpty().lines().toSet() }

    /** Le ultime creazioni, dalla più recente: "livello durata" e, tranne nel sudoku, anche il lato. */
    val creazioniSudoku: Flow<List<TempoCreazione>> = creazioni(CREAZIONI)
    val creazioniCrucipuzzle: Flow<List<TempoCreazione>> = creazioni(CRUCIPUZZLE_CREAZIONI)
    val creazioniCrociate: Flow<List<TempoCreazione>> = creazioni(CROCIATE_CREAZIONI)

    private fun creazioni(dove: Preferences.Key<String>) = dati.data.map { p ->
        p[dove].orEmpty().lines().mapNotNull { riga ->
            val campi = riga.split(' ').takeIf { it.size >= 2 } ?: return@mapNotNull null
            TempoCreazione(
                campi[0].voce(Livello.FACILE), campi[1].toLongOrNull() ?: return@mapNotNull null, campi.getOrNull(2)?.toIntOrNull(),
            )
        }
    }

    /** Mette [riga] in cima e tiene le ultime [quante]. */
    private fun MutablePreferences.aggiungi(dove: Preferences.Key<String>, riga: String, quante: Int) {
        this[dove] = (listOf(riga) + this[dove].orEmpty().lines()).take(quante).joinToString("\n").trim()
    }

    /** [modifica] riceve i valori appena letti: due cambi ravvicinati non si cancellano a vicenda. */
    suspend fun cambia(modifica: (Impostazioni) -> Impostazioni) {
        dati.edit { p ->
            val nuove = modifica(p.impostazioni())
            p[PENNA] = nuove.penna.name
            p[MANO] = nuove.mano.name
            p[CRONOMETRO] = nuove.cronometro
            p[VIBRAZIONE] = nuove.vibrazione
            p[ANIMAZIONI] = nuove.animazioni
            p[ERRORI_SUBITO] = nuove.erroriSubito
            p[ZONA] = nuove.zona
            p[CIFRE_UGUALI] = nuove.cifreUguali
        }
    }

    /** Quando si è salvato o condiviso l'ultimo file con le partite. */
    val ultimaCopia: Flow<Long?> = dati.data.map { it[COPIA] }

    suspend fun copiato(quando: Long) { dati.edit { it[COPIA] = quando } }

    suspend fun sudokuCreato(livello: Livello, durata: Long) {
        dati.edit { p ->
            p[LIVELLO_SUDOKU] = livello.name
            p.aggiungi(CREAZIONI, "${livello.name} $durata", 8)
        }
    }

    suspend fun crociateCreate(scelta: SceltaCrociate, durata: Long) {
        dati.edit { p ->
            p[CROCIATE_LATO] = scelta.lato
            p[CROCIATE_LIVELLO] = scelta.livello.name
            p.aggiungi(CROCIATE_CREAZIONI, "${scelta.livello.name} $durata ${scelta.lato}", 8)
        }
    }

    suspend fun crucipuzzleCreato(scelta: SceltaCrucipuzzle, chiave: String, durata: Long) {
        dati.edit { p ->
            p[CRUCIPUZZLE_TEMA] = scelta.tema?.name ?: A_SORPRESA
            p[CRUCIPUZZLE_LATO] = scelta.lato
            p[CRUCIPUZZLE_LIVELLO] = scelta.livello.name
            p.aggiungi(CRUCIPUZZLE_CHIAVI, chiave, 150)
            p.aggiungi(CRUCIPUZZLE_CREAZIONI, "${scelta.livello.name} $durata ${scelta.lato}", 8)
        }
    }

    private companion object {
        val PENNA = stringPreferencesKey("penna")
        val MANO = stringPreferencesKey("mano")
        val CRONOMETRO = booleanPreferencesKey("cronometro")
        val VIBRAZIONE = booleanPreferencesKey("vibrazione")
        val ANIMAZIONI = booleanPreferencesKey("animazioni")
        val ERRORI_SUBITO = booleanPreferencesKey("errori_subito")
        val ZONA = booleanPreferencesKey("sudoku_zona")
        val CIFRE_UGUALI = booleanPreferencesKey("sudoku_cifre_uguali")
        val LIVELLO_SUDOKU = stringPreferencesKey("sudoku_livello")
        val CREAZIONI = stringPreferencesKey("sudoku_creazioni")
        val CROCIATE_LATO = intPreferencesKey("crociate_lato")
        val CROCIATE_LIVELLO = stringPreferencesKey("crociate_livello")
        val CROCIATE_CREAZIONI = stringPreferencesKey("crociate_creazioni")
        val CRUCIPUZZLE_TEMA = stringPreferencesKey("crucipuzzle_tema")
        val CRUCIPUZZLE_LATO = intPreferencesKey("crucipuzzle_lato")
        val CRUCIPUZZLE_LIVELLO = stringPreferencesKey("crucipuzzle_livello")
        val CRUCIPUZZLE_CHIAVI = stringPreferencesKey("crucipuzzle_chiavi")
        val CRUCIPUZZLE_CREAZIONI = stringPreferencesKey("crucipuzzle_creazioni")
        val COPIA = longPreferencesKey("ultima_copia")
        const val A_SORPRESA = "A_SORPRESA"

        /** Un valore sconosciuto, per esempio di una versione futura, torna a quello iniziale. */
        inline fun <reified T : Enum<T>> String?.voce(iniziale: T): T =
            enumValues<T>().firstOrNull { it.name == this } ?: iniziale
    }
}

class ImpostazioniViewModel(private val archivio: ArchivioImpostazioni) : ViewModel() {
    /** `null` finché la lettura non è finita: evita un lampo con la penna sbagliata. */
    val stato: StateFlow<Impostazioni?> =
        archivio.impostazioni.stateIn(viewModelScope, SharingStarted.Eagerly, null)

    fun cambia(modifica: (Impostazioni) -> Impostazioni) { viewModelScope.launch { archivio.cambia(modifica) } }

    val creazioniCrociate: Flow<List<TempoCreazione>> = archivio.creazioniCrociate
    val creazioniSudoku: Flow<List<TempoCreazione>> = archivio.creazioniSudoku
    val creazioniCrucipuzzle: Flow<List<TempoCreazione>> = archivio.creazioniCrucipuzzle
}
