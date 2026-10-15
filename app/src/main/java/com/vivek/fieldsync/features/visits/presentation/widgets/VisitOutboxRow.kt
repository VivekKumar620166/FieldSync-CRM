package com.vivek.fieldsync.features.visits.presentation.widgets

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.vivek.fieldsync.R
import com.vivek.fieldsync.core.model.SyncState
import com.vivek.fieldsync.core.model.VisitNote
import com.vivek.fieldsync.core.utils.components.SyncCard
import com.vivek.fieldsync.core.utils.components.SyncStatusBadge
import com.vivek.fieldsync.core.utils.theme.FieldTokens

@Composable
fun VisitOutboxRow(visit: VisitNote) {
    val colors = FieldTokens.colors
    val (bg, fg) = when (visit.syncState) {
        SyncState.SYNCED -> colors.syncedGreenBg to colors.syncedGreen
        SyncState.PENDING, SyncState.SYNCING -> colors.pendingAmberBg to colors.pendingAmber
        SyncState.FAILED -> colors.failedRedBg to colors.failedRed
    }

    SyncCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.visit_client_city_format, visit.clientName, visit.clinicCity),
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = visit.summary,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary,
                )
            }
            SyncStatusBadge(
                text = stringResource(R.string.visit_retry_badge_format, visit.syncState.name, visit.retryCount),
                bgColor = bg,
                fgColor = fg,
            )
        }
    }
}
