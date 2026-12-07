# FieldSync-CRM — Multi-Module Offline-First Enterprise Outbox (Kotlin / Room / WorkManager)

A multi-module Android enterprise CRM application (`:core:model`, `:core:sync`, `:app`) built with **Kotlin, Jetpack Compose, Room, WorkManager, Hilt, Retrofit, and SHA-256 payload integrity** for reliable field-force sync in offline zones.

## Engineering Highlights
- **Multi-Module Architecture:** Pure Kotlin `:core:model` (`SyncState`, `VisitNote`), Room + `HiltWorker` `:core:sync` (`OutboxSyncWorker` with exponential backoff), and `:app` feature modules.
- **2 Clean Architecture Features:**
  - `features/visits`: Offline visit queueing, SHA-256 payload signing, live search + `VisitSearchFilter` (`ALL`/`PENDING`/`SYNCED`/`FAILED`), and `MockApiInterceptor` 503 outage simulation.
  - `features/sync_health`: Delivery SLA telemetry, `Re-queue Failed Visits`, `Purge Synced History`, and RFC-4180 escaped **Audit CSV Export**.
- **Strict Resource & Component Hygiene:** 100% `strings.xml` + shared `core/utils/components/`.

## Architecture

```mermaid
flowchart LR
    UI["Visits & SyncHealth Compose Tabs"] --> VM["VisitsViewModel / SyncHealthViewModel"]
    VM --> Repo["Repositories"]
    Repo --> Room["Room VisitOutboxDao (:core:sync)"]
    Room --> WM["WorkManager OutboxSyncWorker"]
    WM --> API["Retrofit + MockApiInterceptor"]
```

## Verification & CI
```bash
./gradlew :core:model:test testDebugUnitTest lintDebug
```
- **Test Suite:** `6` JUnit tests (`0` failures, `0` skipped) + `0` Android Lint errors.
