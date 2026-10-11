package com.vivek.fieldsync.features.visits.data.datasource

import com.vivek.fieldsync.BuildConfig
import com.vivek.fieldsync.core.sync.OutboxSyncScheduler
import javax.inject.Inject
import javax.inject.Singleton

interface VisitRemoteDataSource {
    fun enqueueOutboxSync()
}

@Singleton
class WorkManagerVisitRemoteDataSource @Inject constructor(
    private val scheduler: OutboxSyncScheduler,
) : VisitRemoteDataSource {
    override fun enqueueOutboxSync() {
        scheduler.enqueueImmediateSync(BuildConfig.WORKMANAGER_BACKOFF_SECONDS)
    }
}
