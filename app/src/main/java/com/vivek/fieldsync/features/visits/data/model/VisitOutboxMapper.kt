package com.vivek.fieldsync.features.visits.data.model

import com.vivek.fieldsync.core.model.SyncState
import com.vivek.fieldsync.core.model.VisitNote
import com.vivek.fieldsync.core.sync.local.VisitOutboxEntity

object VisitOutboxMapper {
    fun toEntity(
        id: String,
        clientName: String,
        clinicCity: String,
        summary: String,
        payloadHashSha256: String,
        createdAtMs: Long,
    ): VisitOutboxEntity = VisitOutboxEntity(
        id = id,
        clientName = clientName.trim(),
        clinicCity = clinicCity.trim(),
        summary = summary.trim(),
        attachmentUri = null,
        payloadHashSha256 = payloadHashSha256,
        retryCount = 0,
        syncState = SyncState.PENDING.name,
        createdAtMs = createdAtMs,
    )

    fun toDomain(row: VisitOutboxEntity): VisitNote = row.toDomain()
}
