package com.example.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "downloads")
data class VideoDownloadEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val sourceUrl: String,
    val quality: String,
    val format: String,
    val category: String,
    val status: String = DownloadStatus.QUEUED.name,
    val fileSizeMb: Long = 0L,
    val systemDownloadId: Long? = null,
    val createdAtMillis: Long = System.currentTimeMillis()
) {
    val parsedStatus: DownloadStatus
        get() = DownloadStatus.fromRaw(status)
}

@Dao
interface DownloadDao {
    @Query("SELECT * FROM downloads ORDER BY createdAtMillis DESC")
    fun observeAll(): Flow<List<VideoDownloadEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: VideoDownloadEntity): Long

    @Query("UPDATE downloads SET status = :status WHERE id = :id")
    suspend fun updateStatus(id: Long, status: String)

    @Query("DELETE FROM downloads WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Database(entities = [VideoDownloadEntity::class], version = 1, exportSchema = false)
abstract class VidPulseDatabase : RoomDatabase() {
    abstract fun downloadDao(): DownloadDao

    companion object {
        @Volatile
        private var INSTANCE: VidPulseDatabase? = null

        fun getInstance(context: Context): VidPulseDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    VidPulseDatabase::class.java,
                    "vidpulse_local.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}

class LocalDownloadRepository(private val dao: DownloadDao) {
    val allDownloads: Flow<List<VideoDownloadEntity>> = dao.observeAll()

    suspend fun insert(item: VideoDownloadEntity): Long = dao.insert(item)

    suspend fun updateStatus(id: Long, status: DownloadStatus) = dao.updateStatus(id, status.name)

    suspend fun deleteById(id: Long) = dao.deleteById(id)
}
