package com.example.data.database

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

// --- Room Entity ---

@Entity(tableName = "draft_history")
data class DraftHistoryItem(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val allies: String, // Comma-separated hero names, e.g., "Aamon, Chou"
    val enemies: String, // Comma-separated hero names, e.g., "Miya, Tigreal"
    val analysisResult: String, // Generated text markdown
    val timestamp: Long = System.currentTimeMillis()
)

// --- Room DAO ---

@Dao
interface DraftHistoryDao {
    @Query("SELECT * FROM draft_history ORDER BY timestamp DESC")
    fun getAllHistory(): Flow<List<DraftHistoryItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDraft(item: DraftHistoryItem)

    @Delete
    suspend fun deleteDraft(item: DraftHistoryItem)

    @Query("DELETE FROM draft_history WHERE id = :id")
    suspend fun deleteDraftById(id: Int)
}

// --- Room Database ---

@Database(entities = [DraftHistoryItem::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun draftHistoryDao(): DraftHistoryDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "mlbb_companion_db"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}

// --- Repository Pattern ---

class DraftHistoryRepository(private val dao: DraftHistoryDao) {
    val allHistory: Flow<List<DraftHistoryItem>> = dao.getAllHistory()

    suspend fun insert(item: DraftHistoryItem) {
        dao.insertDraft(item)
    }

    suspend fun delete(item: DraftHistoryItem) {
        dao.deleteDraft(item)
    }

    suspend fun deleteById(id: Int) {
        dao.deleteDraftById(id)
    }
}
