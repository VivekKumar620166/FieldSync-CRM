package com.vivek.fieldsync.core.sync

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.vivek.fieldsync.core.model.SyncState
import com.vivek.fieldsync.core.sync.local.VisitOutboxDao
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

interface VisitUploadGateway {
    suspend fun uploadVisit(
        id: String,
        clientName: String,
        summary: String,
        payloadHashSha256: String,
    ): Boolean
}

@HiltWorker
class OutboxSyncWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted params: WorkerParameters,
    private val outboxDao: VisitOutboxDao,
    private val uploadGateway: VisitUploadGateway,
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val pending = outboxDao.fetchPendingBatch()
        if (pending.isEmpty()) return Result.success()

        var anyRetryNeeded = false
        for (item in pending) {
            outboxDao.updateStatus(item.id, SyncState.SYNCING.name, item.retryCount)
            val uploaded = runCatching {
                uploadGateway.uploadVisit(
                    id = item.id,
                    clientName = item.clientName,
                    summary = item.summary,
                    payloadHashSha256 = item.payloadHashSha256,
                )
            }.getOrDefault(false)

            if (uploaded) {
                outboxDao.updateStatus(item.id, SyncState.SYNCED.name, item.retryCount)
            } else {
                val nextRetry = item.retryCount + 1
                outboxDao.updateStatus(item.id, SyncState.FAILED.name, nextRetry)
                anyRetryNeeded = true
            }
        }
        return if (anyRetryNeeded) Result.retry() else Result.success()
    }
}

@Singleton
class OutboxSyncScheduler @Inject constructor(
    private val workManager: WorkManager,
) {
    fun enqueueImmediateSync(initialBackoffSeconds: Long = 15L) {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val request = OneTimeWorkRequestBuilder<OutboxSyncWorker>()
            .setConstraints(constraints)
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, initialBackoffSeconds, TimeUnit.SECONDS)
            .build()

        workManager.enqueueUniqueWork(UNIQUE_WORK_NAME, ExistingWorkPolicy.KEEP, request)
    }

    private companion object {
        const val UNIQUE_WORK_NAME = "fieldsync_outbox_upload"
    }
}
