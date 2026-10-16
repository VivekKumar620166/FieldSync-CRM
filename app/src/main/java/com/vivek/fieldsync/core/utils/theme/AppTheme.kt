package com.vivek.fieldsync.core.utils.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.unit.Dp
import com.vivek.fieldsync.R

@Immutable
data class FieldPalette(
    val background: Color,
    val surface: Color,
    val border: Color,
    val accentBlue: Color,
    val syncedGreen: Color,
    val syncedGreenBg: Color,
    val pendingAmber: Color,
    val pendingAmberBg: Color,
    val failedRed: Color,
    val failedRedBg: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textOnAccent: Color,
)

@Immutable
data class FieldDimens(
    val spaceXs: Dp,
    val spaceSm: Dp,
    val spaceMd: Dp,
    val spaceLg: Dp,
    val radiusChip: Dp,
    val radiusCard: Dp,
    val borderStroke: Dp,
)

private val LocalFieldPalette = staticCompositionLocalOf<FieldPalette> { error("FieldPalette missing") }
private val LocalFieldDimens = staticCompositionLocalOf<FieldDimens> { error("FieldDimens missing") }

object FieldTokens {
    val colors: FieldPalette
        @Composable
        @ReadOnlyComposable
        get() = LocalFieldPalette.current

    val dimens: FieldDimens
        @Composable
        @ReadOnlyComposable
        get() = LocalFieldDimens.current
}

@Composable
fun FieldSyncTheme(content: @Composable () -> Unit) {
    val palette = FieldPalette(
        background = colorResource(R.color.bg_dark),
        surface = colorResource(R.color.surface_card),
        border = colorResource(R.color.border_subtle),
        accentBlue = colorResource(R.color.accent_blue),
        syncedGreen = colorResource(R.color.status_synced),
        syncedGreenBg = colorResource(R.color.status_synced_bg),
        pendingAmber = colorResource(R.color.status_pending),
        pendingAmberBg = colorResource(R.color.status_pending_bg),
        failedRed = colorResource(R.color.status_failed),
        failedRedBg = colorResource(R.color.status_failed_bg),
        textPrimary = colorResource(R.color.text_primary),
        textSecondary = colorResource(R.color.text_secondary),
        textOnAccent = colorResource(R.color.text_on_accent),
    )

    val dimens = FieldDimens(
        spaceXs = dimensionResource(R.dimen.space_xs),
        spaceSm = dimensionResource(R.dimen.space_sm),
        spaceMd = dimensionResource(R.dimen.space_md),
        spaceLg = dimensionResource(R.dimen.space_lg),
        radiusChip = dimensionResource(R.dimen.radius_chip),
        radiusCard = dimensionResource(R.dimen.radius_card),
        borderStroke = dimensionResource(R.dimen.border_stroke),
    )

    val scheme = darkColorScheme(
        primary = palette.accentBlue,
        secondary = palette.syncedGreen,
        background = palette.background,
        surface = palette.surface,
        onPrimary = palette.textOnAccent,
        onBackground = palette.textPrimary,
        onSurface = palette.textPrimary,
        error = palette.failedRed,
    )

    CompositionLocalProvider(LocalFieldPalette provides palette, LocalFieldDimens provides dimens) {
        MaterialTheme(colorScheme = scheme, content = content)
    }
}
