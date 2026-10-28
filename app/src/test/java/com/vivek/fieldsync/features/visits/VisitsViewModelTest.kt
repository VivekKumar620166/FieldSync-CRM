package com.vivek.fieldsync.features.visits

import app.cash.turbine.test
import com.vivek.fieldsync.core.model.SyncState
import com.vivek.fieldsync.core.model.VisitNote
import com.vivek.fieldsync.core.network.MockApiInterceptor
import com.vivek.fieldsync.features.visits.domain.repository.VisitRepository
import com.vivek.fieldsync.features.visits.domain.usecase.ObserveVisitsUseCase
import com.vivek.fieldsync.features.visits.domain.usecase.QueueVisitUseCase
import com.vivek.fieldsync.features.visits.domain.usecase.TriggerSyncUseCase
import com.vivek.fieldsync.features.visits.presentation.VisitSearchFilter
import com.vivek.fieldsync.features.visits.presentation.VisitsViewModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.runs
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
class VisitsViewModelTest {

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
    fun `queues offline visit clears form and toggles mock outage mode`() = runTest(testDispatcher) {
        val repo = mockk<VisitRepository>()
        val interceptor = MockApiInterceptor()
        every { repo.observeVisits() } returns flowOf(
            listOf(VisitNote("1", "MedCare", "Delhi", "Demo", null, "hash", 0, SyncState.PENDING, 1L)),
        )
        coEvery { repo.queueVisit(any(), any(), any()) } just runs

        val vm = VisitsViewModel(
            observeVisits = ObserveVisitsUseCase(repo),
            queueVisitUseCase = QueueVisitUseCase(repo),
            triggerSyncUseCase = TriggerSyncUseCase(repo),
            mockApiInterceptor = interceptor,
        )

        vm.onClientChange("MedCare")
        vm.onCityChange("Delhi")
        vm.onSummaryChange("Reviewed new SKU")
        vm.queueVisit()
        advanceUntilIdle()

        coVerify(exactly = 1) { repo.queueVisit("MedCare", "Delhi", "Reviewed new SKU") }

        vm.toggleOutageMode()
        vm.state.test {
            skipItems(1)
            val updated = awaitItem()
            assertTrue(updated.simulateOutage)
            assertEquals(1, updated.visits.size)
        }
    }

    @Test
    fun `filters visits by sync status chip and client search query`() = runTest(testDispatcher) {
        val repo = mockk<VisitRepository>()
        val interceptor = MockApiInterceptor()
        every { repo.observeVisits() } returns flowOf(
            listOf(
                VisitNote("1", "MedCare Clinic", "Delhi", "Cardio sample drop", null, "hash1", 0, SyncState.SYNCED, 1L),
                VisitNote("2", "Apex Pharma", "Bengaluru", "PO follow-up", null, "hash2", 2, SyncState.FAILED, 2L),
                VisitNote("3", "Sunrise Diagnostics", "Pune", "Cold-chain demo", null, "hash3", 0, SyncState.PENDING, 3L),
            ),
        )

        val vm = VisitsViewModel(
            observeVisits = ObserveVisitsUseCase(repo),
            queueVisitUseCase = QueueVisitUseCase(repo),
            triggerSyncUseCase = TriggerSyncUseCase(repo),
            mockApiInterceptor = interceptor,
        )

        vm.onFilterChange(VisitSearchFilter.FAILED)
        vm.state.test {
            val current = expectMostRecentItem().let { item ->
                if (item.visits.isEmpty()) awaitItem() else item
            }
            assertEquals(1, current.filteredVisits.size)
            assertEquals("Apex Pharma", current.filteredVisits.first().clientName)

            vm.onFilterChange(VisitSearchFilter.ALL)
            vm.onSearchQueryChange("pune")
            val byQuery = awaitItem()
            assertEquals(1, byQuery.filteredVisits.size)
            assertEquals("Sunrise Diagnostics", byQuery.filteredVisits.first().clientName)
        }
    }
}
