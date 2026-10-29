package com.vivek.fieldsync.features.sync_health.domain.usecase

import com.vivek.fieldsync.core.model.SyncState
import com.vivek.fieldsync.core.model.VisitNote
import com.vivek.fieldsync.features.sync_health.domain.entity.SyncHealthSummary
import com.vivek.fieldsync.features.sync_health.domain.repository.SyncHealthRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ComputeSyncHealthUseCase @Inject constructor() {
    operator fun invoke(visits: List<VisitNote>): SyncHealthSummary {
        if (visits.isEmpty()) return SyncHealthSummary()
        var pending = 0
        var synced = 0
        var failed = 0
        var retries = 0
        for (visit in visits) {
            retries += visit.retryCount
            when (visit.syncState) {
                SyncState.PENDING, SyncState.SYNCING -> pending++
                SyncState.SYNCED -> synced++
                SyncState.FAILED -> failed++
            }
        }
        val deliveryRate = (synced * 100) / visits.size
        return SyncHealthSummary(
            totalVisits = visits.size,
            pendingCount = pending,
            syncedCount = synced,
            failedCount = failed,
            cumulativeRetries = retries,
            successRatePct = deliveryRate,
        )
    }
}

class ExportAuditCsvUseCase @Inject constructor() {
    operator fun invoke(headerLine: String, visits: List<VisitNote>): String {
        val sb = StringBuilder(headerLine).append('\n')
        for (visit in visits) {
            val client = escapeCsv(visit.clientName)
            val city = escapeCsv(visit.clinicCity)
            val hashPrefix = visit.payloadHashSha256.take(12)
            sb.append(visit.id)
                .append(',')
                .append(client)
                .append(',')
                .append(city)
                .append(',')
                .append(visit.syncState.name)
                .append(',')
                .append(visit.retryCount)
                .append(',')
                .append(hashPrefix)
                .append('\n')
        }
        return sb.toString().trimEnd()
    }

    private fun escapeCsv(raw: String): String {
        val escaped = raw.replace("\"", "\"\"")
        return "\"$escaped\""
    }
}

class ObserveSyncHealthUseCase @Inject constructor(
    private val repository: SyncHealthRepository,
) {
    operator fun invoke(): Flow<SyncHealthSummary> = repository.observeHealthSummary()
}

class ObserveAuditVisitsUseCase @Inject constructor(
    private val repository: SyncHealthRepository,
) {
    operator fun invoke(): Flow<List<VisitNote>> = repository.observeAllVisits()
}

class RetryFailedVisitsUseCase @Inject constructor(
    private val repository: SyncHealthRepository,
) {
    suspend operator fun invoke(): Int = repository.retryAllFailed()
}

class PurgeSyncedVisitsUseCase @Inject constructor(
    private val repository: SyncHealthRepository,
) {
    suspend operator fun invoke(): Int = repository.purgeAllSynced()
}
