package com.vivek.fieldsync.features.sync_health.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vivek.fieldsync.R
import com.vivek.fieldsync.core.utils.components.SyncCard
import com.vivek.fieldsync.core.utils.components.SyncMetricRow
import com.vivek.fieldsync.core.utils.components.SyncPrimaryButton
import com.vivek.fieldsync.core.utils.components.SyncSecondaryButton
import com.vivek.fieldsync.core.utils.theme.FieldTokens

@Composable
fun SyncHealthRoute(viewModel: SyncHealthViewModel) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val csvHeader = stringResource(R.string.csv_header_line)
    SyncHealthScreen(
        state = state,
        onRetryFailed = viewModel::onRetryFailed,
        onPurgeSynced = viewModel::onPurgeSynced,
        onGenerateCsv = { viewModel.onGenerateCsv(csvHeader) },
    )
}

@Composable
fun SyncHealthScreen(
    state: SyncHealthUiState,
    onRetryFailed: () -> Unit,
    onPurgeSynced: () -> Unit,
    onGenerateCsv: () -> Unit,
) {
    val colors = FieldTokens.colors
    val dimens = FieldTokens.dimens
    val summary = state.summary

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(dimens.spaceLg),
        verticalArrangement = Arrangement.spacedBy(dimens.spaceMd),
    ) {
        item(key = "sla_telemetry") {
            SyncCard {
                Text(
                    text = stringResource(R.string.health_section_sla),
                    style = MaterialTheme.typography.titleMedium,
                )
                Spacer(modifier = Modifier.height(dimens.spaceSm))
                SyncMetricRow(
                    label = stringResource(R.string.health_total_label),
                    value = summary.totalVisits.toString(),
                    valueColor = colors.textPrimary,
                )
                SyncMetricRow(
                    label = stringResource(R.string.health_pending_label),
                    value = summary.pendingCount.toString(),
                    valueColor = colors.pendingAmber,
                )
                SyncMetricRow(
                    label = stringResource(R.string.health_synced_label),
                    value = summary.syncedCount.toString(),
                    valueColor = colors.syncedGreen,
                )
                SyncMetricRow(
                    label = stringResource(R.string.health_failed_label),
                    value = summary.failedCount.toString(),
                    valueColor = colors.failedRed,
                )
                SyncMetricRow(
                    label = stringResource(R.string.health_retries_label),
                    value = summary.cumulativeRetries.toString(),
                    valueColor = colors.textSecondary,
                )
                SyncMetricRow(
                    label = stringResource(R.string.health_success_rate_label),
                    value = stringResource(R.string.health_pct_format, summary.successRatePct),
                    valueColor = colors.accentBlue,
                )
            }
        }

        item(key = "health_actions") {
            SyncCard {
                SyncPrimaryButton(
                    text = stringResource(R.string.cta_retry_failed),
                    onClick = onRetryFailed,
                    enabled = summary.failedCount > 0,
                )
                Spacer(modifier = Modifier.height(dimens.spaceSm))
                SyncSecondaryButton(
                    text = stringResource(R.string.cta_purge_synced),
                    onClick = onPurgeSynced,
                )
                Spacer(modifier = Modifier.height(dimens.spaceSm))
                SyncSecondaryButton(
                    text = stringResource(R.string.cta_export_csv),
                    onClick = onGenerateCsv,
                )

                val noticeText = when (val notice = state.notice) {
                    SyncHealthActionNotice.None -> null
                    is SyncHealthActionNotice.Requeued -> stringResource(R.string.health_status_requeued_format, notice.count)
                    is SyncHealthActionNotice.Purged -> stringResource(R.string.health_status_purged_format, notice.count)
                }
                if (noticeText != null) {
                    Spacer(modifier = Modifier.height(dimens.spaceSm))
                    Text(
                        text = noticeText,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.accentBlue,
                    )
                }
            }
        }

        if (state.auditCsvPreview.isNotEmpty()) {
            item(key = "audit_csv_preview") {
                SyncCard {
                    Text(
                        text = stringResource(R.string.health_audit_preview_title),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Spacer(modifier = Modifier.height(dimens.spaceSm))
                    Text(
                        text = state.auditCsvPreview,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary,
                    )
                }
            }
        }
    }
}
