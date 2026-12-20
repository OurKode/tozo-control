package com.ourkode.tozocontrol.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

// ============================================================
// Dispatch Waybill — thermal courier waybill palette
// Paper ground, carbon ink, stamp red, routing blue.
// ============================================================

@Immutable
data class WaybillColors(
    val paper: Color,
    val paperTint: Color,
    val ink: Color,
    val muted: Color,
    val rule: Color,
    val hairline: Color,
    val red: Color,
    val onRed: Color,
    val redText: Color,
    val blue: Color,
    val onBlue: Color,
    val green: Color,
    val amber: Color,
    val error: Color,
    val offline: Color
)

val PaperWaybill = WaybillColors(
    paper = Color(0xFFEFEEE8),
    paperTint = Color(0xFFE4E2D9),
    ink = Color(0xFF141513),
    muted = Color(0xFF55584F),
    rule = Color(0xFF141513),
    hairline = Color(0xFFBCBAB2),
    red = Color(0xFFD6331F),
    onRed = Color(0xFFFFFFFF),
    redText = Color(0xFFB32612),
    blue = Color(0xFF2B4FD8),
    onBlue = Color(0xFFFFFFFF),
    green = Color(0xFF0E7A4B),
    amber = Color(0xFF8A5A00),
    error = Color(0xFFB32612),
    offline = Color(0xFF5F625B)
)

val CarbonWaybill = WaybillColors(
    paper = Color(0xFF16181A),
    paperTint = Color(0xFF1F2222),
    ink = Color(0xFFE8E6DE),
    muted = Color(0xFFA6A79F),
    rule = Color(0xFFD8D6CE),
    hairline = Color(0xFF343736),
    red = Color(0xFFD6331F),
    onRed = Color(0xFFFFFFFF),
    redText = Color(0xFFFF7A66),
    blue = Color(0xFF8CA6FF),
    onBlue = Color(0xFF10193C),
    green = Color(0xFF4CC38A),
    amber = Color(0xFFF2A93B),
    error = Color(0xFFFF6B5E),
    offline = Color(0xFF9B9C95)
)

val AmoledWaybill = CarbonWaybill.copy(
    paper = Color(0xFF000000),
    paperTint = Color(0xFF0D0E0E),
    hairline = Color(0xFF242625),
    rule = Color(0xFFE8E6DE)
)

// ============================================================
// Material 3 color roles, mapped onto the waybill palette
// ============================================================

val PaperColorScheme: ColorScheme = lightColorScheme(
    primary = PaperWaybill.ink,
    onPrimary = PaperWaybill.paper,
    primaryContainer = PaperWaybill.paperTint,
    onPrimaryContainer = PaperWaybill.ink,
    secondary = PaperWaybill.blue,
    onSecondary = PaperWaybill.onBlue,
    secondaryContainer = Color(0xFFDDE3FB),
    onSecondaryContainer = Color(0xFF1B2F86),
    tertiary = PaperWaybill.redText,
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFF5DCD7),
    onTertiaryContainer = Color(0xFF6B1308),
    background = PaperWaybill.paper,
    onBackground = PaperWaybill.ink,
    surface = PaperWaybill.paper,
    onSurface = PaperWaybill.ink,
    surfaceVariant = PaperWaybill.paperTint,
    onSurfaceVariant = PaperWaybill.muted,
    surfaceTint = PaperWaybill.paper,
    inverseSurface = PaperWaybill.ink,
    inverseOnSurface = PaperWaybill.paper,
    error = PaperWaybill.error,
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFF5DCD7),
    onErrorContainer = Color(0xFF6B1308),
    outline = Color(0xFF5E6159),
    outlineVariant = PaperWaybill.hairline,
    surfaceBright = PaperWaybill.paper,
    surfaceDim = PaperWaybill.paperTint,
    surfaceContainerLowest = PaperWaybill.paper,
    surfaceContainerLow = PaperWaybill.paper,
    surfaceContainer = PaperWaybill.paper,
    surfaceContainerHigh = PaperWaybill.paperTint,
    surfaceContainerHighest = PaperWaybill.paperTint,
    scrim = PaperWaybill.ink
)

val CarbonColorScheme: ColorScheme = darkColorScheme(
    primary = CarbonWaybill.ink,
    onPrimary = CarbonWaybill.paper,
    primaryContainer = CarbonWaybill.paperTint,
    onPrimaryContainer = CarbonWaybill.ink,
    secondary = CarbonWaybill.blue,
    onSecondary = CarbonWaybill.onBlue,
    secondaryContainer = Color(0xFF1E2A52),
    onSecondaryContainer = Color(0xFFC9D5FF),
    tertiary = CarbonWaybill.redText,
    onTertiary = Color(0xFF3A0E07),
    tertiaryContainer = Color(0xFF4E1A11),
    onTertiaryContainer = Color(0xFFFFD5CD),
    background = CarbonWaybill.paper,
    onBackground = CarbonWaybill.ink,
    surface = CarbonWaybill.paper,
    onSurface = CarbonWaybill.ink,
    surfaceVariant = CarbonWaybill.paperTint,
    onSurfaceVariant = CarbonWaybill.muted,
    surfaceTint = CarbonWaybill.paper,
    inverseSurface = CarbonWaybill.ink,
    inverseOnSurface = CarbonWaybill.paper,
    error = CarbonWaybill.error,
    onError = Color(0xFF3A0B06),
    errorContainer = Color(0xFF4E1A11),
    onErrorContainer = Color(0xFFFFD5CD),
    outline = Color(0xFF8B8D86),
    outlineVariant = CarbonWaybill.hairline,
    surfaceBright = CarbonWaybill.paperTint,
    surfaceDim = CarbonWaybill.paper,
    surfaceContainerLowest = CarbonWaybill.paper,
    surfaceContainerLow = CarbonWaybill.paper,
    surfaceContainer = CarbonWaybill.paper,
    surfaceContainerHigh = CarbonWaybill.paperTint,
    surfaceContainerHighest = CarbonWaybill.paperTint,
    scrim = Color(0xFF000000)
)

val AmoledColorScheme: ColorScheme = CarbonColorScheme.copy(
    primary = AmoledWaybill.ink,
    onPrimary = AmoledWaybill.paper,
    primaryContainer = AmoledWaybill.paperTint,
    onPrimaryContainer = AmoledWaybill.ink,
    background = AmoledWaybill.paper,
    onBackground = AmoledWaybill.ink,
    surface = AmoledWaybill.paper,
    onSurface = AmoledWaybill.ink,
    surfaceVariant = AmoledWaybill.paperTint,
    onSurfaceVariant = AmoledWaybill.muted,
    surfaceTint = AmoledWaybill.paper,
    inverseSurface = AmoledWaybill.ink,
    inverseOnSurface = AmoledWaybill.paper,
    outline = Color(0xFF8B8D86),
    outlineVariant = AmoledWaybill.hairline,
    surfaceBright = AmoledWaybill.paperTint,
    surfaceDim = AmoledWaybill.paper,
    surfaceContainerLowest = AmoledWaybill.paper,
    surfaceContainerLow = AmoledWaybill.paper,
    surfaceContainer = AmoledWaybill.paper,
    surfaceContainerHigh = AmoledWaybill.paperTint,
    surfaceContainerHighest = AmoledWaybill.paperTint
)

// Pure black AMOLED variant for any dark scheme
fun ColorScheme.toAmoled(): ColorScheme = this.copy(
    background = Color(0xFF000000),
    surface = Color(0xFF000000),
    surfaceVariant = Color(0xFF0D0E0E),
    outlineVariant = Color(0xFF242625),
    surfaceContainerLowest = Color(0xFF000000),
    surfaceContainerLow = Color(0xFF000000),
    surfaceContainer = Color(0xFF000000),
    surfaceContainerHigh = Color(0xFF0D0E0E),
    surfaceContainerHighest = Color(0xFF0D0E0E)
)
