package com.vivek.fieldsync.core.model

enum class SyncState {
    PENDING,
    SYNCING,
    SYNCED,
    FAILED,
}

data class VisitNote(
    val id: String,
    val clientName: String,
    val clinicCity: String,
    val summary: String,
    val attachmentUri: String?,
    val payloadHashSha256: String,
    val retryCount: Int,
    val syncState: SyncState,
    val createdAtMs: Long,
)
