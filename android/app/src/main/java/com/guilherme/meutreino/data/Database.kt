package com.guilherme.meutreino.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Delete
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

// ---------- Entidades ----------

@Entity(tableName = "treinos")
data class Treino(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nome: String,              // Ex.: "Treino A"
    val tipo: String,              // Ex.: "Costas/bíceps"
    val anotacoes: String = ""     // Anotações gerais do dia/treino
)

@Entity(
    tableName = "exercicios",
    foreignKeys = [
        ForeignKey(
            entity = Treino::class,
            parentColumns = ["id"],
            childColumns = ["treinoId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class Exercicio(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val treinoId: Long,
    val nome: String,              // Ex.: "Remada baixa aberta"
    val series: Int,               // Ex.: 3
    val repeticoes: Int,           // Ex.: 10  -> mostra "3/10"
    val anotacoes: String = "",    // Dicas, execução, lembretes
    val ordem: Int = 0
)

@Entity(
    tableName = "pesos",
    foreignKeys = [
        ForeignKey(
            entity = Exercicio::class,
            parentColumns = ["id"],
            childColumns = ["exercicioId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class PesoHistorico(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val exercicioId: Long,
    val pesoKg: Double,            // Ex.: 41.0, 47.3
    val dataMillis: Long,          // Data do registro
    val observacao: String = ""    // Ex.: "hard", "cada braço"
)

// ---------- DAO ----------

@Dao
interface TreinoDao {
    @Query("SELECT * FROM treinos ORDER BY nome ASC")
    fun listarTreinos(): Flow<List<Treino>>

    @Query("SELECT * FROM treinos WHERE id = :id")
    suspend fun buscarTreino(id: Long): Treino?

    @Query("SELECT COUNT(*) FROM treinos")
    suspend fun contarTreinos(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun inserirTreino(treino: Treino): Long

    @Update
    suspend fun atualizarTreino(treino: Treino)

    @Delete
    suspend fun excluirTreino(treino: Treino)

    @Query("SELECT * FROM exercicios WHERE treinoId = :treinoId ORDER BY ordem ASC, id ASC")
    fun listarExercicios(treinoId: Long): Flow<List<Exercicio>>

    @Query("SELECT * FROM exercicios WHERE id = :id")
    suspend fun buscarExercicio(id: Long): Exercicio?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun inserirExercicio(exercicio: Exercicio): Long

    @Update
    suspend fun atualizarExercicio(exercicio: Exercicio)

    @Delete
    suspend fun excluirExercicio(exercicio: Exercicio)

    @Query("SELECT * FROM pesos WHERE exercicioId = :exercicioId ORDER BY dataMillis DESC, id DESC")
    fun listarPesos(exercicioId: Long): Flow<List<PesoHistorico>>

    @Query("SELECT * FROM pesos WHERE exercicioId = :exercicioId ORDER BY dataMillis DESC, id DESC LIMIT 1")
    suspend fun ultimoPeso(exercicioId: Long): PesoHistorico?

    @Insert
    suspend fun inserirPeso(peso: PesoHistorico): Long

    @Delete
    suspend fun excluirPeso(peso: PesoHistorico)
}

// ---------- Banco ----------

@Database(
    entities = [Treino::class, Exercicio::class, PesoHistorico::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun treinoDao(): TreinoDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "meu_treino.db"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
