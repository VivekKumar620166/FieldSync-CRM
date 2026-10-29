package com.vivek.fieldsync.features.sync_health.data.repository

import com.vivek.fieldsync.core.model.VisitNote
import com.vivek.fieldsync.core.sync.OutboxSyncScheduler
import com.vivek.fieldsync.features.sync_health.data.datasource.SyncHealthLocalDataSource
import com.vivek.fieldsync.features.sync_health.domain.entity.SyncHealthSummary
import com.vivek.fieldsync.features.sync_health.domain.repository.SyncHealthRepository
import com.vivek.fieldsync.features.sync_health.domain.usecase.ComputeSyncHealthUseCase
import com.vivek.fieldsync.features.visits.data.model.VisitOutboxMapper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SyncHealthRepositoryImpl @Inject constructor(
    private val local: SyncHealthLocalDataSource,
    private val computeHealth: ComputeSyncHealthUseCase,
    private val syncScheduler: OutboxSyncScheduler,
) : SyncHealthRepository {

    override fun observeHealthSummary(): Flow<SyncHealthSummary> =
        local.observeOutbox()
            .map { rows -> computeHealth(rows.map(VisitOutboxMapper::toDomain)) }
            .flowOn(Dispatchers.IO)

    override fun observeAllVisits(): Flow<List<VisitNote>> =
        local.observeOutbox()
            .map { rows -> rows.map(VisitOutboxMapper::toDomain) }
            .flowOn(Dispatchers.IO)

    override suspend fun retryAllFailed(): Int {
        val requeued = withContext(Dispatchers.IO) {
            local.retryFailedVisits()
        }
        if (requeued > 0) {
            syncScheduler.enqueueImmediateSync()
        }
        return requeued
    }

    override suspend fun purgeAllSynced(): Int = withContext(Dispatchers.IO) {
        local.purgeSyncedVisits()
    }
}
