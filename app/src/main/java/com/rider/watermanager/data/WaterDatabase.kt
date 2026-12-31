package com.rider.watermanager.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Index
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "complaints", indices = [Index("createdAt")])
data class ComplaintEntity(
    @PrimaryKey val id: String,
    val category: String,
    val description: String,
    val area: String,
    val status: String = "Submitted",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = createdAt,
    val remoteId: String? = null
)

@Entity(tableName = "community_reports", indices = [Index("createdAt")])
data class CommunityReportEntity(
    @PrimaryKey val id: String,
    val category: String,
    val description: String,
    val area: String,
    val confirmations: Int = 0,
    val verified: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val remoteId: String? = null
)

@Entity(tableName = "supply_events", indices = [Index("startsAt")])
data class SupplyEventEntity(
    @PrimaryKey val id: String,
    val area: String,
    val status: String,
    val startsAt: Long,
    val endsAt: Long,
    val note: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "sync_queue", indices = [Index("createdAt")])
data class SyncQueueEntity(
    @PrimaryKey val id: String,
    val kind: String,
    val category: String,
    val description: String,
    val area: String,
    val createdAt: Long = System.currentTimeMillis(),
    val attempts: Int = 0,
    val targetId: String? = null,
    val value: String? = null,
    val startsAt: Long? = null,
    val endsAt: Long? = null,
    val note: String? = null
)

@Entity(tableName = "app_settings")
data class AppSettingEntity(
    @PrimaryKey val key: String,
    val value: String
)

@Dao
interface WaterDao {
    @Query("SELECT * FROM complaints ORDER BY createdAt DESC")
    fun observeComplaints(): Flow<List<ComplaintEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveComplaint(item: ComplaintEntity)

    @Query("UPDATE complaints SET status = :status, updatedAt = :updatedAt WHERE id = :id")
    suspend fun updateComplaintStatus(id: String, status: String, updatedAt: Long = System.currentTimeMillis())

    @Query("SELECT * FROM community_reports ORDER BY createdAt DESC")
    fun observeReports(): Flow<List<CommunityReportEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveReport(item: CommunityReportEntity)

    @Query("UPDATE community_reports SET confirmations = confirmations + 1 WHERE id = :id")
    suspend fun confirmReport(id: String)

    @Query("UPDATE community_reports SET verified = :verified WHERE id = :id")
    suspend fun verifyReport(id: String, verified: Boolean)

    @Query("SELECT * FROM supply_events WHERE area = :area ORDER BY startsAt")
    fun observeSupply(area: String): Flow<List<SupplyEventEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveSupply(item: SupplyEventEntity)

    @Query("SELECT * FROM sync_queue ORDER BY createdAt LIMIT 50")
    suspend fun pendingSyncItems(): List<SyncQueueEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun enqueueSync(item: SyncQueueEntity)

    @Query("DELETE FROM sync_queue WHERE id = :id")
    suspend fun removeSync(id: String)

    @Query("UPDATE sync_queue SET attempts = attempts + 1 WHERE id = :id")
    suspend fun incrementSyncAttempt(id: String)

    @Transaction
    suspend fun saveComplaintAndQueue(item: ComplaintEntity, queueItem: SyncQueueEntity) {
        saveComplaint(item)
        enqueueSync(queueItem)
    }

    @Transaction
    suspend fun saveReportAndQueue(item: CommunityReportEntity, queueItem: SyncQueueEntity) {
        saveReport(item)
        enqueueSync(queueItem)
    }

    @Transaction
    suspend fun updateComplaintStatusAndQueue(id: String, status: String, queueItem: SyncQueueEntity) {
        updateComplaintStatus(id, status)
        enqueueSync(queueItem)
    }

    @Transaction
    suspend fun verifyReportAndQueue(id: String, verified: Boolean, queueItem: SyncQueueEntity) {
        verifyReport(id, verified)
        enqueueSync(queueItem)
    }

    @Transaction
    suspend fun confirmReportAndQueue(id: String, queueItem: SyncQueueEntity) {
        confirmReport(id)
        enqueueSync(queueItem)
    }

    @Transaction
    suspend fun saveSupplyAndQueue(item: SupplyEventEntity, queueItem: SyncQueueEntity) {
        saveSupply(item)
        enqueueSync(queueItem)
    }

    @Query("SELECT COUNT(*) FROM sync_queue")
    fun observePendingSyncCount(): Flow<Int>

    @Query("SELECT value FROM app_settings WHERE key = :key LIMIT 1")
    suspend fun getSetting(key: String): String?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveSetting(item: AppSettingEntity)
}

@Database(
    entities = [ComplaintEntity::class, CommunityReportEntity::class, SupplyEventEntity::class, AppSettingEntity::class, SyncQueueEntity::class],
    version = 3,
    exportSchema = true
)
abstract class WaterDatabase : RoomDatabase() {
    abstract fun waterDao(): WaterDao

    companion object {
        @Volatile private var INSTANCE: WaterDatabase? = null

        private val MIGRATION_1_2 = object : androidx.room.migration.Migration(1, 2) {
            override fun migrate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                db.execSQL("CREATE TABLE IF NOT EXISTS sync_queue (id TEXT NOT NULL PRIMARY KEY, kind TEXT NOT NULL, category TEXT NOT NULL, description TEXT NOT NULL, area TEXT NOT NULL, createdAt INTEGER NOT NULL, attempts INTEGER NOT NULL)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_sync_queue_createdAt ON sync_queue(createdAt)")
            }
        }

        private val MIGRATION_2_3 = object : androidx.room.migration.Migration(2, 3) {
            override fun migrate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE sync_queue ADD COLUMN targetId TEXT")
                db.execSQL("ALTER TABLE sync_queue ADD COLUMN value TEXT")
                db.execSQL("ALTER TABLE sync_queue ADD COLUMN startsAt INTEGER")
                db.execSQL("ALTER TABLE sync_queue ADD COLUMN endsAt INTEGER")
                db.execSQL("ALTER TABLE sync_queue ADD COLUMN note TEXT")
            }
        }

        fun get(context: Context): WaterDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    WaterDatabase::class.java,
                    "rider-water-manager.db"
                ).addMigrations(MIGRATION_1_2, MIGRATION_2_3).build().also { INSTANCE = it }
            }
    }
}
