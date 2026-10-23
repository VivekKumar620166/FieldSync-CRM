package com.vivek.fieldsync.features.sync_health

import app.cash.turbine.test
import com.vivek.fieldsync.core.model.SyncState
import com.vivek.fieldsync.core.model.VisitNote
import com.vivek.fieldsync.features.sync_health.domain.repository.SyncHealthRepository
import com.vivek.fieldsync.features.sync_health.domain.usecase.ComputeSyncHealthUseCase
import com.vivek.fieldsync.features.sync_health.domain.usecase.ExportAuditCsvUseCase
import com.vivek.fieldsync.features.sync_health.domain.usecase.ObserveAuditVisitsUseCase
import com.vivek.fieldsync.features.sync_health.domain.usecase.ObserveSyncHealthUseCase
import com.vivek.fieldsync.features.sync_health.domain.usecase.PurgeSyncedVisitsUseCase
import com.vivek.fieldsync.features.sync_health.domain.usecase.RetryFailedVisitsUseCase
import com.vivek.fieldsync.features.sync_health.presentation.SyncHealthActionNotice
import com.vivek.fieldsync.features.sync_health.presentation.SyncHealthViewModel
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SyncHealthAndFilterTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `computes SLA delivery rate and exports RFC-4180 escaped audit CSV`() {
        val visits = listOf(
            VisitNote("v1", "Apollo \"North\"", "Delhi", "Sample", null, "abcdef1234567890", 0, SyncState.SYNCED, 1L),
            VisitNote("v2", "Fortis", "Noida", "Quote", null, "fedcba6543210000", 2, SyncState.FAILED, 2L),
            VisitNote("v3", "Max Care", "Gurugram", "Followup", null, "9988776655443322", 1, SyncState.PENDING, 3L),
            VisitNote("v4", "Medanta", "Gurugram", "Demo", null, "1122334455667788", 0, SyncState.SYNCED, 4L),
        )
        val summary = ComputeSyncHealthUseCase()(visits)
        assertEquals(4, summary.totalVisits)
        assertEquals(2, summary.syncedCount)
        assertEquals(1, summary.pendingCount)
        assertEquals(1, summary.failedCount)
        assertEquals(3, summary.cumulativeRetries)
        assertEquals(50, summary.successRatePct)

        val csv = ExportAuditCsvUseCase()(
            "id,client_name,clinic_city,sync_state,retry_count,sha256_prefix",
            visits,
        )
        assertTrue(csv.contains("\"Apollo \"\"North\"\"\""))
        assertTrue(csv.contains("abcdef123456"))
    }

    @Test
    fun `viewmodel retries failed visits, purges synced history, and builds csv preview`() = runTest(testDispatcher) {
        val visits = listOf(
            VisitNote("v1", "Apollo", "Delhi", "Note", null, "abcdef123456", 0, SyncState.SYNCED, 1L),
            VisitNote("v2", "Fortis", "Noida", "Note", null, "998877665544", 3, SyncState.FAILED, 2L),
        )
        val summary = ComputeSyncHealthUseCase()(visits)
        val repo = mockk<SyncHealthRepository>()
        every { repo.observeHealthSummary() } returns flowOf(summary)
        every { repo.observeAllVisits() } returns flowOf(visits)
        coEvery { repo.retryAllFailed() } returns 1
        coEvery { repo.purgeAllSynced() } returns 1

        val vm = SyncHealthViewModel(
            observeSyncHealth = ObserveSyncHealthUseCase(repo),
            observeAuditVisits = ObserveAuditVisitsUseCase(repo),
            retryFailedVisits = RetryFailedVisitsUseCase(repo),
            purgeSyncedVisits = PurgeSyncedVisitsUseCase(repo),
            exportAuditCsv = ExportAuditCsvUseCase(),
        )

        vm.state.test {
            val initial = expectMostRecentItem().let { item ->
                if (item.summary.totalVisits == 0) awaitItem() else item
            }
            assertEquals(2, initial.summary.totalVisits)

            vm.onRetryFailed()
            advanceUntilIdle()
            val afterRetry = expectMostRecentItem()
            assertEquals(SyncHealthActionNotice.Requeued(1), afterRetry.notice)

            vm.onGenerateCsv("id,client")
            val afterCsv = awaitItem()
            assertTrue(afterCsv.auditCsvPreview.contains("v1,\"Apollo\""))

            vm.onPurgeSynced()
            advanceUntilIdle()
            val afterPurge = expectMostRecentItem()
            assertEquals(SyncHealthActionNotice.Purged(1), afterPurge.notice)
        }
    }
}
