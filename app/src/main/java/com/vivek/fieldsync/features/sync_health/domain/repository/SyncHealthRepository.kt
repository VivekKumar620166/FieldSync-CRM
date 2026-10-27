package com.vivek.fieldsync.features.sync_health.domain.repository

import com.vivek.fieldsync.core.model.VisitNote
import com.vivek.fieldsync.features.sync_health.domain.entity.SyncHealthSummary
import kotlinx.coroutines.flow.Flow

interface SyncHealthRepository {
    fun observeHealthSummary(): Flow<SyncHealthSummary>
    fun observeAllVisits(): Flow<List<VisitNote>>
    suspend fun retryAllFailed(): Int
    suspend fun purgeAllSynced(): Int
}
