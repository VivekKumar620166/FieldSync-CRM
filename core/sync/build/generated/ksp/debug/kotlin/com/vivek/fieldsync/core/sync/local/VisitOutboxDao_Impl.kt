package com.vivek.fieldsync.core.sync.local

import androidx.room.EntityInsertAdapter
import androidx.room.RoomDatabase
import androidx.room.coroutines.createFlow
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.getTotalChangedRows
import androidx.room.util.performSuspending
import androidx.sqlite.SQLiteStatement
import javax.`annotation`.processing.Generated
import kotlin.Int
import kotlin.Long
import kotlin.String
import kotlin.Suppress
import kotlin.Unit
import kotlin.collections.List
import kotlin.collections.MutableList
import kotlin.collections.mutableListOf
import kotlin.reflect.KClass
import kotlinx.coroutines.flow.Flow

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class VisitOutboxDao_Impl(
  __db: RoomDatabase,
) : VisitOutboxDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfVisitOutboxEntity: EntityInsertAdapter<VisitOutboxEntity>
  init {
    this.__db = __db
    this.__insertAdapterOfVisitOutboxEntity = object : EntityInsertAdapter<VisitOutboxEntity>() {
      protected override fun createQuery(): String =
          "INSERT OR REPLACE INTO `visit_outbox` (`id`,`clientName`,`clinicCity`,`summary`,`attachmentUri`,`payloadHashSha256`,`retryCount`,`syncState`,`createdAtMs`) VALUES (?,?,?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: VisitOutboxEntity) {
        statement.bindText(1, entity.id)
        statement.bindText(2, entity.clientName)
        statement.bindText(3, entity.clinicCity)
        statement.bindText(4, entity.summary)
        val _tmpAttachmentUri: String? = entity.attachmentUri
        if (_tmpAttachmentUri == null) {
          statement.bindNull(5)
        } else {
          statement.bindText(5, _tmpAttachmentUri)
        }
        statement.bindText(6, entity.payloadHashSha256)
        statement.bindLong(7, entity.retryCount.toLong())
        statement.bindText(8, entity.syncState)
        statement.bindLong(9, entity.createdAtMs)
      }
    }
  }

  public override suspend fun upsert(entity: VisitOutboxEntity): Unit = performSuspending(__db,
      false, true) { _connection ->
    __insertAdapterOfVisitOutboxEntity.insert(_connection, entity)
  }

  public override fun observeAll(): Flow<List<VisitOutboxEntity>> {
    val _sql: String = "SELECT * FROM visit_outbox ORDER BY createdAtMs DESC"
    return createFlow(__db, false, arrayOf("visit_outbox")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfClientName: Int = getColumnIndexOrThrow(_stmt, "clientName")
        val _columnIndexOfClinicCity: Int = getColumnIndexOrThrow(_stmt, "clinicCity")
        val _columnIndexOfSummary: Int = getColumnIndexOrThrow(_stmt, "summary")
        val _columnIndexOfAttachmentUri: Int = getColumnIndexOrThrow(_stmt, "attachmentUri")
        val _columnIndexOfPayloadHashSha256: Int = getColumnIndexOrThrow(_stmt, "payloadHashSha256")
        val _columnIndexOfRetryCount: Int = getColumnIndexOrThrow(_stmt, "retryCount")
        val _columnIndexOfSyncState: Int = getColumnIndexOrThrow(_stmt, "syncState")
        val _columnIndexOfCreatedAtMs: Int = getColumnIndexOrThrow(_stmt, "createdAtMs")
        val _result: MutableList<VisitOutboxEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: VisitOutboxEntity
          val _tmpId: String
          _tmpId = _stmt.getText(_columnIndexOfId)
          val _tmpClientName: String
          _tmpClientName = _stmt.getText(_columnIndexOfClientName)
          val _tmpClinicCity: String
          _tmpClinicCity = _stmt.getText(_columnIndexOfClinicCity)
          val _tmpSummary: String
          _tmpSummary = _stmt.getText(_columnIndexOfSummary)
          val _tmpAttachmentUri: String?
          if (_stmt.isNull(_columnIndexOfAttachmentUri)) {
            _tmpAttachmentUri = null
          } else {
            _tmpAttachmentUri = _stmt.getText(_columnIndexOfAttachmentUri)
          }
          val _tmpPayloadHashSha256: String
          _tmpPayloadHashSha256 = _stmt.getText(_columnIndexOfPayloadHashSha256)
          val _tmpRetryCount: Int
          _tmpRetryCount = _stmt.getLong(_columnIndexOfRetryCount).toInt()
          val _tmpSyncState: String
          _tmpSyncState = _stmt.getText(_columnIndexOfSyncState)
          val _tmpCreatedAtMs: Long
          _tmpCreatedAtMs = _stmt.getLong(_columnIndexOfCreatedAtMs)
          _item =
              VisitOutboxEntity(_tmpId,_tmpClientName,_tmpClinicCity,_tmpSummary,_tmpAttachmentUri,_tmpPayloadHashSha256,_tmpRetryCount,_tmpSyncState,_tmpCreatedAtMs)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun fetchPendingBatch(): List<VisitOutboxEntity> {
    val _sql: String =
        "SELECT * FROM visit_outbox WHERE syncState IN ('PENDING', 'FAILED') ORDER BY createdAtMs ASC"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfClientName: Int = getColumnIndexOrThrow(_stmt, "clientName")
        val _columnIndexOfClinicCity: Int = getColumnIndexOrThrow(_stmt, "clinicCity")
        val _columnIndexOfSummary: Int = getColumnIndexOrThrow(_stmt, "summary")
        val _columnIndexOfAttachmentUri: Int = getColumnIndexOrThrow(_stmt, "attachmentUri")
        val _columnIndexOfPayloadHashSha256: Int = getColumnIndexOrThrow(_stmt, "payloadHashSha256")
        val _columnIndexOfRetryCount: Int = getColumnIndexOrThrow(_stmt, "retryCount")
        val _columnIndexOfSyncState: Int = getColumnIndexOrThrow(_stmt, "syncState")
        val _columnIndexOfCreatedAtMs: Int = getColumnIndexOrThrow(_stmt, "createdAtMs")
        val _result: MutableList<VisitOutboxEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: VisitOutboxEntity
          val _tmpId: String
          _tmpId = _stmt.getText(_columnIndexOfId)
          val _tmpClientName: String
          _tmpClientName = _stmt.getText(_columnIndexOfClientName)
          val _tmpClinicCity: String
          _tmpClinicCity = _stmt.getText(_columnIndexOfClinicCity)
          val _tmpSummary: String
          _tmpSummary = _stmt.getText(_columnIndexOfSummary)
          val _tmpAttachmentUri: String?
          if (_stmt.isNull(_columnIndexOfAttachmentUri)) {
            _tmpAttachmentUri = null
          } else {
            _tmpAttachmentUri = _stmt.getText(_columnIndexOfAttachmentUri)
          }
          val _tmpPayloadHashSha256: String
          _tmpPayloadHashSha256 = _stmt.getText(_columnIndexOfPayloadHashSha256)
          val _tmpRetryCount: Int
          _tmpRetryCount = _stmt.getLong(_columnIndexOfRetryCount).toInt()
          val _tmpSyncState: String
          _tmpSyncState = _stmt.getText(_columnIndexOfSyncState)
          val _tmpCreatedAtMs: Long
          _tmpCreatedAtMs = _stmt.getLong(_columnIndexOfCreatedAtMs)
          _item =
              VisitOutboxEntity(_tmpId,_tmpClientName,_tmpClinicCity,_tmpSummary,_tmpAttachmentUri,_tmpPayloadHashSha256,_tmpRetryCount,_tmpSyncState,_tmpCreatedAtMs)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun updateStatus(
    id: String,
    state: String,
    retries: Int,
  ) {
    val _sql: String = "UPDATE visit_outbox SET syncState = ?, retryCount = ? WHERE id = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, state)
        _argIndex = 2
        _stmt.bindLong(_argIndex, retries.toLong())
        _argIndex = 3
        _stmt.bindText(_argIndex, id)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun retryFailedVisits(): Int {
    val _sql: String = "UPDATE visit_outbox SET syncState = 'PENDING' WHERE syncState = 'FAILED'"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        _stmt.step()
        getTotalChangedRows(_connection)
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun purgeSyncedVisits(): Int {
    val _sql: String = "DELETE FROM visit_outbox WHERE syncState = 'SYNCED'"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        _stmt.step()
        getTotalChangedRows(_connection)
      } finally {
        _stmt.close()
      }
    }
  }

  public companion object {
    public fun getRequiredConverters(): List<KClass<*>> = emptyList()
  }
}
