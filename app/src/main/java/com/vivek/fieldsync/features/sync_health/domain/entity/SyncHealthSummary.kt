package com.vivek.fieldsync.features.sync_health.domain.entity

data class SyncHealthSummary(
    val totalVisits: Int = 0,
    val pendingCount: Int = 0,
    val syncedCount: Int = 0,
    val failedCount: Int = 0,
    val cumulativeRetries: Int = 0,
    val successRatePct: Int = 100,
)
