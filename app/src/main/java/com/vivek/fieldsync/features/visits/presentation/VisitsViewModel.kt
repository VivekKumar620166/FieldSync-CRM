package com.vivek.fieldsync.features.visits.presentation

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vivek.fieldsync.BuildConfig
import com.vivek.fieldsync.core.model.SyncState
import com.vivek.fieldsync.core.model.VisitNote
import com.vivek.fieldsync.core.network.MockApiInterceptor
import com.vivek.fieldsync.core.utils.constants.FieldConstants
import com.vivek.fieldsync.features.visits.domain.usecase.ObserveVisitsUseCase
import com.vivek.fieldsync.features.visits.domain.usecase.QueueVisitUseCase
import com.vivek.fieldsync.features.visits.domain.usecase.TriggerSyncUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class VisitSearchFilter {
    ALL,
    PENDING,
    SYNCED,
    FAILED,
}

@Immutable
data class VisitsUiState(
    val clientName: String = "",
    val clinicCity: String = "",
    val summary: String = "",
    val searchQuery: String = "",
    val activeFilter: VisitSearchFilter = VisitSearchFilter.ALL,
    val simulateOutage: Boolean = false,
    val visits: ImmutableList<VisitNote> = persistentListOf(),
    val filteredVisits: ImmutableList<VisitNote> = persistentListOf(),
)

@HiltViewModel
class VisitsViewModel @Inject constructor(
    observeVisits: ObserveVisitsUseCase,
    private val queueVisitUseCase: QueueVisitUseCase,
    private val triggerSyncUseCase: TriggerSyncUseCase,
    private val mockApiInterceptor: MockApiInterceptor,
) : ViewModel() {

    private val clientName = MutableStateFlow("")
    private val clinicCity = MutableStateFlow("")
    private val summary = MutableStateFlow("")
    private val searchQuery = MutableStateFlow("")
    private val activeFilter = MutableStateFlow(VisitSearchFilter.ALL)

    private val formState = combine(
        clientName,
        clinicCity,
        summary,
        searchQuery,
        activeFilter,
    ) { client, city, note, query, filter ->
        FormSnapshot(client, city, note, query, filter)
    }

    val state: StateFlow<VisitsUiState> = combine(
        formState,
        mockApiInterceptor.simulateOutage,
        observeVisits(),
    ) { form, outage, visits ->
        val trimmedQuery = form.query.trim().lowercase()
        val filtered = visits.filter { visit ->
            val matchesFilter = when (form.filter) {
                VisitSearchFilter.ALL -> true
                VisitSearchFilter.PENDING -> visit.syncState == SyncState.PENDING || visit.syncState == SyncState.SYNCING
                VisitSearchFilter.SYNCED -> visit.syncState == SyncState.SYNCED
                VisitSearchFilter.FAILED -> visit.syncState == SyncState.FAILED
            }
            val matchesQuery = trimmedQuery.isEmpty() ||
                visit.clientName.lowercase().contains(trimmedQuery) ||
                visit.clinicCity.lowercase().contains(trimmedQuery) ||
                visit.summary.lowercase().contains(trimmedQuery)
            matchesFilter && matchesQuery
        }
        VisitsUiState(
            clientName = form.client,
            clinicCity = form.city,
            summary = form.note,
            searchQuery = form.query,
            activeFilter = form.filter,
            simulateOutage = outage,
            visits = visits.toImmutableList(),
            filteredVisits = filtered.toImmutableList(),
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(BuildConfig.STATE_SUBSCRIPTION_TIMEOUT_MS),
        initialValue = VisitsUiState(),
    )

    fun onClientChange(value: String) {
        clientName.value = value
    }

    fun onCityChange(value: String) {
        clinicCity.value = value
    }

    fun onSummaryChange(value: String) {
        summary.value = value
    }

    fun onSearchQueryChange(value: String) {
        searchQuery.value = value
    }

    fun onFilterChange(filter: VisitSearchFilter) {
        activeFilter.value = filter
    }

    fun queueVisit() {
        val c = clientName.value.trim()
        val s = summary.value.trim()
        if (c.isEmpty() || s.isEmpty()) return
        viewModelScope.launch {
            queueVisitUseCase(c, clinicCity.value.ifBlank { FieldConstants.DEFAULT_CITY_FALLBACK }, s)
            clientName.value = ""
            clinicCity.value = ""
            summary.value = ""
        }
    }

    fun triggerSync() {
        triggerSyncUseCase()
    }

    fun toggleOutageMode() {
        mockApiInterceptor.setSimulateOutage(!mockApiInterceptor.simulateOutage.value)
    }

    private data class FormSnapshot(
        val client: String,
        val city: String,
        val note: String,
        val query: String,
        val filter: VisitSearchFilter,
    )
}
