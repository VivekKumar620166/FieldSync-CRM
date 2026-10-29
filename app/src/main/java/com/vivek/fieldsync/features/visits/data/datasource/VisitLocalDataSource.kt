package com.vivek.fieldsync.features.visits.data.datasource

import com.vivek.fieldsync.core.sync.local.VisitOutboxDao
import com.vivek.fieldsync.core.sync.local.VisitOutboxEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

interface VisitLocalDataSource {
    fun observeAll(): Flow<List<VisitOutboxEntity>>
    suspend fun insertVisit(entity: VisitOutboxEntity)
}

@Singleton
class RoomVisitLocalDataSource @Inject constructor(
    private val outboxDao: VisitOutboxDao,
) : VisitLocalDataSource {
    override fun observeAll(): Flow<List<VisitOutboxEntity>> = outboxDao.observeAll()

    override suspend fun insertVisit(entity: VisitOutboxEntity) {
        outboxDao.upsert(entity)
    }
}
