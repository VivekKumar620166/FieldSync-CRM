package com.vivek.fieldsync.features.visits.domain.usecase

import com.vivek.fieldsync.core.model.VisitNote
import com.vivek.fieldsync.features.visits.domain.repository.VisitRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveVisitsUseCase @Inject constructor(
    private val repository: VisitRepository,
) {
    operator fun invoke(): Flow<List<VisitNote>> = repository.observeVisits()
}

class QueueVisitUseCase @Inject constructor(
    private val repository: VisitRepository,
) {
    suspend operator fun invoke(clientName: String, clinicCity: String, summary: String) {
        repository.queueVisit(clientName, clinicCity, summary)
    }
}

class TriggerSyncUseCase @Inject constructor(
    private val repository: VisitRepository,
) {
    operator fun invoke() = repository.triggerSyncNow()
}
