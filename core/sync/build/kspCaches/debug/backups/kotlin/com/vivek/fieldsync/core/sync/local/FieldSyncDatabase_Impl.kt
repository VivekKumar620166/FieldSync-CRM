package com.vivek.fieldsync.core.sync.local

import androidx.room.InvalidationTracker
import androidx.room.RoomOpenDelegate
import androidx.room.migration.AutoMigrationSpec
import androidx.room.migration.Migration
import androidx.room.util.TableInfo
import androidx.room.util.TableInfo.Companion.read
import androidx.room.util.dropFtsSyncTriggers
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL
import javax.`annotation`.processing.Generated
import kotlin.Lazy
import kotlin.String
import kotlin.Suppress
import kotlin.collections.List
import kotlin.collections.Map
import kotlin.collections.MutableList
import kotlin.collections.MutableMap
import kotlin.collections.MutableSet
import kotlin.collections.Set
import kotlin.collections.mutableListOf
import kotlin.collections.mutableMapOf
import kotlin.collections.mutableSetOf
import kotlin.reflect.KClass

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class FieldSyncDatabase_Impl : FieldSyncDatabase() {
  private val _visitOutboxDao: Lazy<VisitOutboxDao> = lazy {
    VisitOutboxDao_Impl(this)
  }

  protected override fun createOpenDelegate(): RoomOpenDelegate {
    val _openDelegate: RoomOpenDelegate = object : RoomOpenDelegate(1,
        "4269d3568f3ccd7baa20832ae62a7b22", "c62b97262843d03323ac045385ab3f51") {
      public override fun createAllTables(connection: SQLiteConnection) {
        connection.execSQL("CREATE TABLE IF NOT EXISTS `visit_outbox` (`id` TEXT NOT NULL, `clientName` TEXT NOT NULL, `clinicCity` TEXT NOT NULL, `summary` TEXT NOT NULL, `attachmentUri` TEXT, `payloadHashSha256` TEXT NOT NULL, `retryCount` INTEGER NOT NULL, `syncState` TEXT NOT NULL, `createdAtMs` INTEGER NOT NULL, PRIMARY KEY(`id`))")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_visit_outbox_syncState_createdAtMs` ON `visit_outbox` (`syncState`, `createdAtMs`)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)")
        connection.execSQL("INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, '4269d3568f3ccd7baa20832ae62a7b22')")
      }

      public override fun dropAllTables(connection: SQLiteConnection) {
        connection.execSQL("DROP TABLE IF EXISTS `visit_outbox`")
      }

      public override fun onCreate(connection: SQLiteConnection) {
      }

      public override fun onOpen(connection: SQLiteConnection) {
        internalInitInvalidationTracker(connection)
      }

      public override fun onPreMigrate(connection: SQLiteConnection) {
        dropFtsSyncTriggers(connection)
      }

      public override fun onPostMigrate(connection: SQLiteConnection) {
      }

      public override fun onValidateSchema(connection: SQLiteConnection):
          RoomOpenDelegate.ValidationResult {
        val _columnsVisitOutbox: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsVisitOutbox.put("id", TableInfo.Column("id", "TEXT", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsVisitOutbox.put("clientName", TableInfo.Column("clientName", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsVisitOutbox.put("clinicCity", TableInfo.Column("clinicCity", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsVisitOutbox.put("summary", TableInfo.Column("summary", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsVisitOutbox.put("attachmentUri", TableInfo.Column("attachmentUri", "TEXT", false, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsVisitOutbox.put("payloadHashSha256", TableInfo.Column("payloadHashSha256", "TEXT",
            true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsVisitOutbox.put("retryCount", TableInfo.Column("retryCount", "INTEGER", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsVisitOutbox.put("syncState", TableInfo.Column("syncState", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsVisitOutbox.put("createdAtMs", TableInfo.Column("createdAtMs", "INTEGER", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysVisitOutbox: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesVisitOutbox: MutableSet<TableInfo.Index> = mutableSetOf()
        _indicesVisitOutbox.add(TableInfo.Index("index_visit_outbox_syncState_createdAtMs", false,
            listOf("syncState", "createdAtMs"), listOf("ASC", "ASC")))
        val _infoVisitOutbox: TableInfo = TableInfo("visit_outbox", _columnsVisitOutbox,
            _foreignKeysVisitOutbox, _indicesVisitOutbox)
        val _existingVisitOutbox: TableInfo = read(connection, "visit_outbox")
        if (!_infoVisitOutbox.equals(_existingVisitOutbox)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |visit_outbox(com.vivek.fieldsync.core.sync.local.VisitOutboxEntity).
              | Expected:
              |""".trimMargin() + _infoVisitOutbox + """
              |
              | Found:
              |""".trimMargin() + _existingVisitOutbox)
        }
        return RoomOpenDelegate.ValidationResult(true, null)
      }
    }
    return _openDelegate
  }

  protected override fun createInvalidationTracker(): InvalidationTracker {
    val _shadowTablesMap: MutableMap<String, String> = mutableMapOf()
    val _viewTables: MutableMap<String, Set<String>> = mutableMapOf()
    return InvalidationTracker(this, _shadowTablesMap, _viewTables, "visit_outbox")
  }

  public override fun clearAllTables() {
    super.performClear(false, "visit_outbox")
  }

  protected override fun getRequiredTypeConverterClasses(): Map<KClass<*>, List<KClass<*>>> {
    val _typeConvertersMap: MutableMap<KClass<*>, List<KClass<*>>> = mutableMapOf()
    _typeConvertersMap.put(VisitOutboxDao::class, VisitOutboxDao_Impl.getRequiredConverters())
    return _typeConvertersMap
  }

  public override fun getRequiredAutoMigrationSpecClasses(): Set<KClass<out AutoMigrationSpec>> {
    val _autoMigrationSpecsSet: MutableSet<KClass<out AutoMigrationSpec>> = mutableSetOf()
    return _autoMigrationSpecsSet
  }

  public override
      fun createAutoMigrations(autoMigrationSpecs: Map<KClass<out AutoMigrationSpec>, AutoMigrationSpec>):
      List<Migration> {
    val _autoMigrations: MutableList<Migration> = mutableListOf()
    return _autoMigrations
  }

  public override fun outboxDao(): VisitOutboxDao = _visitOutboxDao.value
}
