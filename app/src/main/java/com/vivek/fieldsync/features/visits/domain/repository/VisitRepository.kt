package com.vivek.fieldsync.features.visits.domain.repository

import com.vivek.fieldsync.core.model.VisitNote
import kotlinx.coroutines.flow.Flow

interface VisitRepository {
    fun observeVisits(): Flow<List<VisitNote>>
    suspend fun queueVisit(clientName: String, clinicCity: String, summary: String)
    fun triggerSyncNow()
}
