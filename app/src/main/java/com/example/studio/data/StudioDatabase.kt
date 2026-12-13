package com.example.studio.data

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import android.content.Context
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "draft_projects")
data class DraftProjectEntity(
    @PrimaryKey val id: String,
    val title: String,
    val aspectRatioName: String,
    val updatedAtMs: Long,
    val durationMs: Long,
    val layerSummary: String,
    val previewText: String,
    val snapshotJson: String
)

@Dao
interface DraftProjectDao {
    @Query("SELECT * FROM draft_projects ORDER BY updatedAtMs DESC")
    fun observeAllDrafts(): Flow<List<DraftProjectEntity>>

    @Query("SELECT * FROM draft_projects ORDER BY updatedAtMs DESC")
    suspend fun getAllDraftsSnapshot(): List<DraftProjectEntity>

    @Query("SELECT * FROM draft_projects WHERE id = :id LIMIT 1")
    suspend fun getDraftById(id: String): DraftProjectEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDraft(draft: DraftProjectEntity)

    @Query("DELETE FROM draft_projects WHERE id = :id")
    suspend fun deleteDraftById(id: String)
}

@Database(entities = [DraftProjectEntity::class], version = 1, exportSchema = false)
abstract class StudioDatabase : RoomDatabase() {
    abstract fun draftProjectDao(): DraftProjectDao

    companion object {
        @Volatile
        private var instance: StudioDatabase? = null

        fun getInstance(context: Context): StudioDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    StudioDatabase::class.java,
                    "frocksmotion_studio.db"
                ).build().also { instance = it }
            }
        }
    }
}
