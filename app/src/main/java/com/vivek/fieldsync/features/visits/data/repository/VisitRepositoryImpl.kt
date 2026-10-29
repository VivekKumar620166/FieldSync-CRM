package com.vivek.fieldsync.features.visits.data.repository

import com.vivek.fieldsync.core.model.VisitNote
import com.vivek.fieldsync.core.security.PayloadIntegrity
import com.vivek.fieldsync.core.utils.constants.FieldConstants
import com.vivek.fieldsync.features.visits.data.datasource.VisitLocalDataSource
import com.vivek.fieldsync.features.visits.data.datasource.VisitRemoteDataSource
import com.vivek.fieldsync.features.visits.data.model.VisitOutboxMapper
import com.vivek.fieldsync.features.visits.domain.repository.VisitRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class VisitRepositoryImpl @Inject constructor(
    private val local: VisitLocalDataSource,
    private val remote: VisitRemoteDataSource,
    private val integrity: PayloadIntegrity,
) : VisitRepository {

    override fun observeVisits(): Flow<List<VisitNote>> =
        local.observeAll()
            .map { rows -> rows.map(VisitOutboxMapper::toDomain) }
            .flowOn(Dispatchers.IO)

    override suspend fun queueVisit(clientName: String, clinicCity: String, summary: String) {
        val now = System.currentTimeMillis()
        val digest = integrity.sha256Hex(
            "$clientName${FieldConstants.PAYLOAD_DELIMITER}$clinicCity${FieldConstants.PAYLOAD_DELIMITER}$summary${FieldConstants.PAYLOAD_DELIMITER}$now",
        )
        val entity = VisitOutboxMapper.toEntity(
            id = UUID.randomUUID().toString(),
            clientName = clientName,
            clinicCity = clinicCity,
            summary = summary,
            payloadHashSha256 = digest,
            createdAtMs = now,
        )
        withContext(Dispatchers.IO) {
            local.insertVisit(entity)
        }
        remote.enqueueOutboxSync()
    }

    override fun triggerSyncNow() {
        remote.enqueueOutboxSync()
    }
}
