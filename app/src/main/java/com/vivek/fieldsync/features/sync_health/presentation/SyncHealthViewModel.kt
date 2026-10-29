package com.vivek.fieldsync.features.sync_health.presentation

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vivek.fieldsync.BuildConfig
import com.vivek.fieldsync.core.model.VisitNote
import com.vivek.fieldsync.features.sync_health.domain.entity.SyncHealthSummary
import com.vivek.fieldsync.features.sync_health.domain.usecase.ExportAuditCsvUseCase
import com.vivek.fieldsync.features.sync_health.domain.usecase.ObserveAuditVisitsUseCase
import com.vivek.fieldsync.features.sync_health.domain.usecase.ObserveSyncHealthUseCase
import com.vivek.fieldsync.features.sync_health.domain.usecase.PurgeSyncedVisitsUseCase
import com.vivek.fieldsync.features.sync_health.domain.usecase.RetryFailedVisitsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface SyncHealthActionNotice {
    data object None : SyncHealthActionNotice
    data class Requeued(val count: Int) : SyncHealthActionNotice
    data class Purged(val count: Int) : SyncHealthActionNotice
}

@Immutable
data class SyncHealthUiState(
    val summary: SyncHealthSummary = SyncHealthSummary(),
    val auditCsvPreview: String = "",
    val notice: SyncHealthActionNotice = SyncHealthActionNotice.None,
)

@HiltViewModel
class SyncHealthViewModel @Inject constructor(
    observeSyncHealth: ObserveSyncHealthUseCase,
    observeAuditVisits: ObserveAuditVisitsUseCase,
    private val retryFailedVisits: RetryFailedVisitsUseCase,
    private val purgeSyncedVisits: PurgeSyncedVisitsUseCase,
    private val exportAuditCsv: ExportAuditCsvUseCase,
) : ViewModel() {

    private val auditVisitsSnapshot = MutableStateFlow<List<VisitNote>>(emptyList())
    private val csvPreview = MutableStateFlow("")
    private val notice = MutableStateFlow<SyncHealthActionNotice>(SyncHealthActionNotice.None)

    val state: StateFlow<SyncHealthUiState> = combine(
        observeSyncHealth(),
        observeAuditVisits(),
        csvPreview,
        notice,
    ) { summary, visits, preview, actionNotice ->
        auditVisitsSnapshot.value = visits
        SyncHealthUiState(
            summary = summary,
            auditCsvPreview = preview,
            notice = actionNotice,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(BuildConfig.STATE_SUBSCRIPTION_TIMEOUT_MS),
        initialValue = SyncHealthUiState(),
    )

    fun onRetryFailed() {
        viewModelScope.launch {
            val requeued = retryFailedVisits()
            notice.value = SyncHealthActionNotice.Requeued(requeued)
        }
    }

    fun onPurgeSynced() {
        viewModelScope.launch {
            val purged = purgeSyncedVisits()
            notice.value = SyncHealthActionNotice.Purged(purged)
        }
    }

    fun onGenerateCsv(headerLine: String) {
        csvPreview.value = exportAuditCsv(headerLine, auditVisitsSnapshot.value)
    }
}
