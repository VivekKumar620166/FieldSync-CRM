package com.vivek.fieldsync.features.visits.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vivek.fieldsync.R
import com.vivek.fieldsync.core.utils.components.SyncCard
import com.vivek.fieldsync.core.utils.components.SyncFilterChipStrip
import com.vivek.fieldsync.core.utils.components.SyncPrimaryButton
import com.vivek.fieldsync.core.utils.components.SyncSearchField
import com.vivek.fieldsync.core.utils.components.SyncSecondaryButton
import com.vivek.fieldsync.core.utils.components.SyncTextField
import com.vivek.fieldsync.core.utils.theme.FieldTokens
import com.vivek.fieldsync.features.visits.presentation.widgets.VisitOutboxRow

@Composable
fun VisitsRoute(viewModel: VisitsViewModel) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    VisitsScreen(
        state = state,
        onClientChange = viewModel::onClientChange,
        onCityChange = viewModel::onCityChange,
        onSummaryChange = viewModel::onSummaryChange,
        onSearchQueryChange = viewModel::onSearchQueryChange,
        onFilterChange = viewModel::onFilterChange,
        onQueueVisit = viewModel::queueVisit,
        onTriggerSync = viewModel::triggerSync,
        onToggleOutage = viewModel::toggleOutageMode,
    )
}

@Composable
fun VisitsScreen(
    state: VisitsUiState,
    onClientChange: (String) -> Unit,
    onCityChange: (String) -> Unit,
    onSummaryChange: (String) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onFilterChange: (VisitSearchFilter) -> Unit,
    onQueueVisit: () -> Unit,
    onTriggerSync: () -> Unit,
    onToggleOutage: () -> Unit,
) {
    val colors = FieldTokens.colors
    val dimens = FieldTokens.dimens
    val filterOptions = listOf(
        VisitSearchFilter.ALL to stringResource(R.string.filter_all),
        VisitSearchFilter.PENDING to stringResource(R.string.filter_pending),
        VisitSearchFilter.SYNCED to stringResource(R.string.filter_synced),
        VisitSearchFilter.FAILED to stringResource(R.string.filter_failed),
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(dimens.spaceLg),
        verticalArrangement = Arrangement.spacedBy(dimens.spaceMd),
    ) {
        item(key = "mock_status") {
            SyncCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(if (state.simulateOutage) R.string.mock_mode_failing else R.string.mock_mode_healthy),
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (state.simulateOutage) colors.failedRed else colors.syncedGreen,
                    )
                    SyncSecondaryButton(
                        text = stringResource(R.string.cta_toggle_fail_mode),
                        onClick = onToggleOutage,
                        fillWidth = false,
                    )
                }
            }
        }

        item(key = "visit_form") {
            SyncCard {
                SyncTextField(
                    value = state.clientName,
                    onValueChange = onClientChange,
                    label = stringResource(R.string.field_client_label),
                )
                Spacer(modifier = Modifier.height(dimens.spaceSm))
                SyncTextField(
                    value = state.clinicCity,
                    onValueChange = onCityChange,
                    label = stringResource(R.string.field_city_label),
                )
                Spacer(modifier = Modifier.height(dimens.spaceSm))
                SyncTextField(
                    value = state.summary,
                    onValueChange = onSummaryChange,
                    label = stringResource(R.string.field_summary_label),
                )
                Spacer(modifier = Modifier.height(dimens.spaceMd))
                SyncPrimaryButton(
                    text = stringResource(R.string.cta_queue_visit),
                    onClick = onQueueVisit,
                )
                Spacer(modifier = Modifier.height(dimens.spaceSm))
                SyncSecondaryButton(
                    text = stringResource(R.string.cta_force_sync),
                    onClick = onTriggerSync,
                )
            }
        }

        item(key = "outbox_filters") {
            SyncSearchField(
                query = state.searchQuery,
                onQueryChange = onSearchQueryChange,
                placeholder = stringResource(R.string.field_search_label),
            )
            Spacer(modifier = Modifier.height(dimens.spaceSm))
            SyncFilterChipStrip(
                options = filterOptions,
                selected = state.activeFilter,
                onSelect = onFilterChange,
            )
        }

        if (state.filteredVisits.isEmpty()) {
            item(key = "outbox_empty") {
                Text(
                    text = stringResource(if (state.visits.isEmpty()) R.string.outbox_empty else R.string.outbox_filtered_empty),
                    color = colors.textSecondary,
                )
            }
        } else {
            items(state.filteredVisits, key = { it.id }) { visit ->
                VisitOutboxRow(visit = visit)
            }
        }
    }
}
