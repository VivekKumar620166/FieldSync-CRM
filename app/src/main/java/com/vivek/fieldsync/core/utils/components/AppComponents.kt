package com.vivek.fieldsync.core.utils.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import com.vivek.fieldsync.core.utils.theme.FieldTokens

@Composable
fun SyncCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = FieldTokens.colors
    val dimens = FieldTokens.dimens
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(dimens.radiusCard),
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        border = BorderStroke(dimens.borderStroke, colors.border),
    ) {
        Column(modifier = Modifier.padding(dimens.spaceLg), content = content)
    }
}

@Composable
fun SyncStatusBadge(
    text: String,
    bgColor: Color,
    fgColor: Color,
    modifier: Modifier = Modifier,
) {
    val dimens = FieldTokens.dimens
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(dimens.radiusChip))
            .background(bgColor)
            .padding(horizontal = dimens.spaceSm, vertical = dimens.spaceXs),
    ) {
        Text(
            text = text,
            color = fgColor,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
fun SyncTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
) {
    val dimens = FieldTokens.dimens
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = true,
        shape = RoundedCornerShape(dimens.radiusCard),
        modifier = modifier.fillMaxWidth(),
    )
}

@Composable
fun SyncPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val colors = FieldTokens.colors
    val dimens = FieldTokens.dimens
    Button(
        onClick = onClick,
        enabled = enabled,
        colors = ButtonDefaults.buttonColors(
            containerColor = colors.accentBlue,
            contentColor = colors.textOnAccent,
        ),
        shape = RoundedCornerShape(dimens.radiusChip),
        modifier = modifier.fillMaxWidth(),
    ) {
        Text(text = text, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun SyncSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    fillWidth: Boolean = true,
) {
    val colors = FieldTokens.colors
    val dimens = FieldTokens.dimens
    OutlinedButton(
        onClick = onClick,
        shape = RoundedCornerShape(dimens.radiusChip),
        border = BorderStroke(dimens.borderStroke, colors.border),
        modifier = if (fillWidth) modifier.fillMaxWidth() else modifier,
    ) {
        Text(text = text)
    }
}

@Composable
fun SyncSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
) {
    val dimens = FieldTokens.dimens
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        placeholder = { Text(placeholder) },
        singleLine = true,
        shape = RoundedCornerShape(dimens.radiusCard),
        modifier = modifier.fillMaxWidth(),
    )
}

@Composable
fun <T> SyncFilterChipStrip(
    options: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
) {
    val dimens = FieldTokens.dimens
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(dimens.spaceSm),
    ) {
        items(options, key = { it.second }) { (option, label) ->
            FilterChip(
                selected = option == selected,
                onClick = { onSelect(option) },
                label = { Text(label) },
                shape = RoundedCornerShape(dimens.radiusChip),
            )
        }
    }
}

@Composable
fun SyncMetricRow(
    label: String,
    value: String,
    valueColor: Color = FieldTokens.colors.accentBlue,
    modifier: Modifier = Modifier,
) {
    val colors = FieldTokens.colors
    val dimens = FieldTokens.dimens
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = dimens.spaceXs),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.textSecondary,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = valueColor,
        )
    }
}
