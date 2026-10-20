package com.vivek.fieldsync.features.sync_health.data.datasource

import com.vivek.fieldsync.core.sync.local.VisitOutboxDao
import com.vivek.fieldsync.core.sync.local.VisitOutboxEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

interface SyncHealthLocalDataSource {
    fun observeOutbox(): Flow<List<VisitOutboxEntity>>
    suspend fun retryFailedVisits(): Int
    suspend fun purgeSyncedVisits(): Int
}

@Singleton
class RoomSyncHealthLocalDataSource @Inject constructor(
    private val outboxDao: VisitOutboxDao,
) : SyncHealthLocalDataSource {
    override fun observeOutbox(): Flow<List<VisitOutboxEntity>> = outboxDao.observeAll()

    override suspend fun retryFailedVisits(): Int = outboxDao.retryFailedVisits()

    override suspend fun purgeSyncedVisits(): Int = outboxDao.purgeSyncedVisits()
}
