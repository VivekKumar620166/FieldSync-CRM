# FieldSync CRM

**Domain 4: Enterprise SaaS & Digital Pharma** | Multi-Module Gradle (`:app`, `:core:model`, `:core:sync`) + Offline-First Outbox SSOT + WorkManager

## Architecture

- **`:core:model` (Pure JVM Kotlin):** Immutable visit & `SyncState` (`PENDING / SYNCING / SYNCED / FAILED`) domain contracts.
- **`:core:sync` (Android Library):** Indexed Room `VisitOutboxDao`, `HiltWorker` (`OutboxSyncWorker`), and WorkManager exponential-backoff scheduler (`NETWORK_CONNECTED`).
- **`:app` (Compose + Hilt + Retrofit):** SHA-256 payload integrity hashing, `MockApiInterceptor` (`200 OK` vs `503 Retry` simulation), debug-only `Chucker` & `LeakCanary`, and R8 log stripping.

## Verification

```bash
./gradlew :core:model:test testDebugUnitTest lintDebug
```
