package com.vivek.fieldsync.core.sync.local

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Index
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import com.vivek.fieldsync.core.model.SyncState
import com.vivek.fieldsync.core.model.VisitNote
import kotlinx.coroutines.flow.Flow

@Entity(
    tableName = "visit_outbox",
    indices = [Index(value = ["syncState", "createdAtMs"])],
)
data class VisitOutboxEntity(
    @PrimaryKey val id: String,
    val clientName: String,
    val clinicCity: String,
    val summary: String,
    val attachmentUri: String?,
    val payloadHashSha256: String,
    val retryCount: Int,
    val syncState: String,
    val createdAtMs: Long,
) {
    fun toDomain(): VisitNote = VisitNote(
        id = id,
        clientName = clientName,
        clinicCity = clinicCity,
        summary = summary,
        attachmentUri = attachmentUri,
        payloadHashSha256 = payloadHashSha256,
        retryCount = retryCount,
        syncState = SyncState.valueOf(syncState),
        createdAtMs = createdAtMs,
    )
}

@Dao
interface VisitOutboxDao {
    @Query("SELECT * FROM visit_outbox ORDER BY createdAtMs DESC")
    fun observeAll(): Flow<List<VisitOutboxEntity>>

    @Query("SELECT * FROM visit_outbox WHERE syncState IN ('PENDING', 'FAILED') ORDER BY createdAtMs ASC")
    suspend fun fetchPendingBatch(): List<VisitOutboxEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: VisitOutboxEntity)

    @Query("UPDATE visit_outbox SET syncState = :state, retryCount = :retries WHERE id = :id")
    suspend fun updateStatus(id: String, state: String, retries: Int)

    @Query("UPDATE visit_outbox SET syncState = 'PENDING' WHERE syncState = 'FAILED'")
    suspend fun retryFailedVisits(): Int

    @Query("DELETE FROM visit_outbox WHERE syncState = 'SYNCED'")
    suspend fun purgeSyncedVisits(): Int
}

@Database(entities = [VisitOutboxEntity::class], version = 1, exportSchema = false)
abstract class FieldSyncDatabase : RoomDatabase() {
    abstract fun outboxDao(): VisitOutboxDao
}
