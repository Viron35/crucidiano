package it.crucidiano.app.dati

import androidx.room.AutoMigration
import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Delete
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import androidx.room.Transaction
import it.crucidiano.motori.Gioco
import it.crucidiano.motori.Livello
import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.Serializable

/** Una partita aperta. [schema] non cambia mai; il resto cambia a ogni mossa. Tempi in millisecondi. */
@Serializable
@Entity(tableName = "partite")
data class PartitaSalvata(
    @PrimaryKey val id: String,
    val gioco: Gioco,
    val livello: Livello,
    val formato: String? = null,
    val tema: String? = null,
    val schema: String,
    val stato: String,
    val percentuale: Int = 0,
    val tempo: Long = 0,
    val aiuti: Int = 0,
    val creata: Long,
    val aggiornata: Long,
)

/** La parte di [PartitaSalvata] che cambia giocando. */
data class Progresso(
    val id: String, val stato: String, val percentuale: Int, val tempo: Long, val aiuti: Int, val aggiornata: Long,
)

enum class Esito { FINITA, CHIUSA }

/**
 * Una partita che non è più aperta. Solo quelle [Esito.FINITA] entrano nelle statistiche, e conservano [schema] e [stato]
 * per rivederle. Quelle finite prima della 0.8.2 non li hanno, e nemmeno il [tema].
 */
@Serializable
@Entity(tableName = "conclusioni")
data class Conclusione(
    @PrimaryKey val id: String,
    val gioco: Gioco,
    val livello: Livello,
    val formato: String?,
    val esito: Esito,
    val tempo: Long,
    val aiuti: Int,
    val quando: Long,
    val tema: String? = null,
    /** Le parole trovate fuori elenco, in un crucipuzzle. */
    @ColumnInfo(defaultValue = "0") val fuori: Int = 0,
    val schema: String? = null,
    val stato: String? = null,
    /** Al livello Estremo del crucipuzzle, quante [parole] c'erano e quante ne sono state [trovate]. */
    val trovate: Int? = null,
    val parole: Int? = null,
)

/** Una definizione già vista in un cruciverba. Restano solo quelle delle ultime partite, per non ripeterle subito. */
@Entity(tableName = "uscite")
data class Uscita(val risposta: String, val definizione: String, val partita: String, @PrimaryKey(autoGenerate = true) val id: Long = 0)

/** Una definizione che chi gioca non vuole più vedere. */
@Serializable
@Entity(tableName = "segnalazioni", primaryKeys = ["risposta", "definizione"])
data class Segnalazione(val risposta: String, val definizione: String, val quando: Long)

/** Una riga della cronologia: una partita finita, senza lo schema. [riapribile] se lo conserva. */
data class Finita(
    val id: String, val gioco: Gioco, val livello: Livello, val formato: String?, val tema: String?, val tempo: Long,
    val aiuti: Int, val fuori: Int, val quando: Long, val riapribile: Boolean, val trovate: Int? = null, val parole: Int? = null,
)

/** Una riga delle statistiche. [tempo] è la somma, [migliore] il più basso. Il livello Estremo ne ha di sue, senza tempi. */
data class Riepilogo(
    val gioco: Gioco, val livello: Livello, val formato: String?, val finite: Int, val tempo: Long, val migliore: Long, val aiuti: Int,
)

@Dao
interface PartiteDao {
    @Query("SELECT * FROM partite ORDER BY aggiornata DESC")
    fun aperte(): Flow<List<PartitaSalvata>>

    @Query("SELECT * FROM partite WHERE id = :id")
    suspend fun leggi(id: String): PartitaSalvata?

    @Query("SELECT COUNT(*) FROM partite WHERE gioco = :gioco")
    suspend fun quante(gioco: Gioco): Int

    @Query("SELECT * FROM partite")
    suspend fun tutte(): List<PartitaSalvata>

    @Query("SELECT * FROM conclusioni ORDER BY quando DESC")
    suspend fun conclusioni(): List<Conclusione>

    @Query("SELECT * FROM conclusioni WHERE id = :id")
    suspend fun conclusione(id: String): Conclusione?

    @Query(
        "SELECT id, gioco, livello, formato, tema, tempo, aiuti, fuori, quando, stato IS NOT NULL AS riapribile, trovate, parole " +
            "FROM conclusioni WHERE esito = 'FINITA' ORDER BY quando DESC",
    )
    fun finite(): Flow<List<Finita>>

    @Query(
        "SELECT gioco, livello, formato, COUNT(*) AS finite, SUM(tempo) AS tempo, MIN(tempo) AS migliore, SUM(aiuti) AS aiuti " +
            "FROM conclusioni WHERE esito = 'FINITA' AND livello != 'ESTREMO' GROUP BY gioco, livello, formato",
    )
    fun riepiloghi(): Flow<List<Riepilogo>>

    @Insert suspend fun inserisci(partita: PartitaSalvata)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun metti(partite: List<PartitaSalvata>)

    /** Se la partita nel frattempo è stata chiusa non fa nulla: non può farla ricomparire. */
    suspend fun aggiorna(p: Progresso) = aggiorna(p.id, p.stato, p.percentuale, p.tempo, p.aiuti, p.aggiornata)

    /** Aprire una partita senza toccarla non la rende la più recente: unendo due dispositivi vincerebbe su quella giocata davvero. */
    @Query(
        "UPDATE partite SET stato = :stato, percentuale = :percentuale, tempo = :tempo, aiuti = :aiuti, " +
            "aggiornata = CASE WHEN stato = :stato THEN aggiornata ELSE :aggiornata END WHERE id = :id",
    )
    suspend fun aggiorna(id: String, stato: String, percentuale: Int, tempo: Long, aiuti: Int, aggiornata: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun registra(conclusioni: List<Conclusione>)

    @Query("DELETE FROM partite WHERE id = :id")
    suspend fun elimina(id: String)

    @Query("DELETE FROM conclusioni WHERE id = :id")
    suspend fun dimenticaConclusione(id: String)

    @Query("SELECT * FROM uscite")
    suspend fun uscite(): List<Uscita>

    @Insert suspend fun annota(uscite: List<Uscita>)

    @Query("DELETE FROM uscite WHERE partita NOT IN (SELECT partita FROM uscite GROUP BY partita ORDER BY MAX(id) DESC LIMIT :partite)")
    suspend fun dimentica(partite: Int)

    @Query("SELECT * FROM segnalazioni ORDER BY quando DESC")
    fun segnalazioni(): Flow<List<Segnalazione>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun segnala(segnalazioni: List<Segnalazione>)

    @Delete suspend fun riammetti(segnalazione: Segnalazione)

    /** Falso se per quel gioco ci sono già [massimo] partite aperte. Le [uscite] si ricordano per [ricorda] partite. */
    @Transaction
    suspend fun crea(partita: PartitaSalvata, massimo: Int, uscite: List<Uscita> = emptyList(), ricorda: Int = 0): Boolean {
        if (quante(partita.gioco) >= massimo) return false
        inserisci(partita)
        if (uscite.isNotEmpty()) {
            annota(uscite)
            dimentica(ricorda)
        }
        return true
    }

    @Transaction
    suspend fun concludi(conclusione: Conclusione) {
        registra(listOf(conclusione))
        elimina(conclusione.id)
    }

    /** Porta il database da [qui] a [dopo], tutto insieme o per niente. Scrive solo ciò che cambia. */
    @Transaction
    suspend fun sostituisci(qui: Contenuto, dopo: Contenuto) {
        fun <T> List<T>.senza(altri: List<T>) = altri.toHashSet().let { noti -> filter { it !in noti } }
        val aperte = dopo.partite.mapTo(HashSet()) { it.id }
        val concluse = dopo.conclusioni.mapTo(HashSet()) { it.id }
        qui.partite.forEach { if (it.id !in aperte) elimina(it.id) }
        qui.conclusioni.forEach { if (it.id !in concluse) dimenticaConclusione(it.id) }
        metti(dopo.partite.senza(qui.partite))
        registra(dopo.conclusioni.senza(qui.conclusioni))
        segnala(dopo.segnalazioni.senza(qui.segnalazioni))
    }
}

/**
 * Versioni: 1 dalla 0.2.0; 2 dalla 0.6.0, con la tabella `uscite`; 3 dalla 0.8.0, con `segnalazioni`; 4 dalla 0.8.2, con le partite finite da rivedere;
 * 5 dalla 1.2.0, con le parole trovate al livello Estremo.
 */
@Database(
    entities = [PartitaSalvata::class, Conclusione::class, Uscita::class, Segnalazione::class], version = 5,
    autoMigrations = [AutoMigration(from = 1, to = 2), AutoMigration(from = 2, to = 3), AutoMigration(from = 3, to = 4), AutoMigration(from = 4, to = 5)],
)
abstract class BaseDati : RoomDatabase() {
    abstract fun partite(): PartiteDao
}
