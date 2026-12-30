package it.crucidiano.app.dati

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import androidx.room.Transaction
import androidx.room.Update
import it.crucidiano.motori.Gioco
import it.crucidiano.motori.Livello
import kotlinx.coroutines.flow.Flow

/** Una partita aperta. [schema] non cambia mai; il resto cambia a ogni mossa. Tempi in millisecondi. */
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

/** Una partita che non è più aperta. Solo quelle [Esito.FINITA] entrano nelle statistiche. */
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
)

@Dao
interface PartiteDao {
    @Query("SELECT * FROM partite ORDER BY aggiornata DESC")
    fun aperte(): Flow<List<PartitaSalvata>>

    @Query("SELECT * FROM partite WHERE id = :id")
    suspend fun leggi(id: String): PartitaSalvata?

    @Query("SELECT COUNT(*) FROM partite WHERE gioco = :gioco")
    suspend fun quante(gioco: Gioco): Int

    @Query("SELECT * FROM conclusioni ORDER BY quando DESC")
    suspend fun conclusioni(): List<Conclusione>

    @Insert suspend fun inserisci(partita: PartitaSalvata)

    /** Se la partita nel frattempo è stata chiusa non fa nulla: non può farla ricomparire. */
    @Update(entity = PartitaSalvata::class)
    suspend fun aggiorna(progresso: Progresso)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun registra(conclusione: Conclusione)

    @Query("DELETE FROM partite WHERE id = :id")
    suspend fun elimina(id: String)

    /** Falso se per quel gioco ci sono già [massimo] partite aperte. */
    @Transaction
    suspend fun crea(partita: PartitaSalvata, massimo: Int): Boolean {
        if (quante(partita.gioco) >= massimo) return false
        inserisci(partita)
        return true
    }

    @Transaction
    suspend fun concludi(conclusione: Conclusione) {
        registra(conclusione)
        elimina(conclusione.id)
    }
}

@Database(entities = [PartitaSalvata::class, Conclusione::class], version = 1)
abstract class BaseDati : RoomDatabase() {
    abstract fun partite(): PartiteDao
}
