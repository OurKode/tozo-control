package com.ourkode.tozocontrol.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import com.ourkode.tozocontrol.data.AppAppearance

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
    surfaceContainerLow = lerp(PaperWaybill.paper, PaperWaybill.ink, 0.045f),
    surfaceContainer = lerp(PaperWaybill.paper, PaperWaybill.ink, 0.07f),
    surfaceContainerHigh = lerp(PaperWaybill.paper, PaperWaybill.ink, 0.10f),
    surfaceContainerHighest = lerp(PaperWaybill.paper, PaperWaybill.ink, 0.15f),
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
    surfaceContainerLow = lerp(CarbonWaybill.paper, CarbonWaybill.ink, 0.06f),
    surfaceContainer = lerp(CarbonWaybill.paper, CarbonWaybill.ink, 0.09f),
    surfaceContainerHigh = lerp(CarbonWaybill.paper, CarbonWaybill.ink, 0.13f),
    surfaceContainerHighest = lerp(CarbonWaybill.paper, CarbonWaybill.ink, 0.19f),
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
    surfaceContainerLow = Color(0xFF101214),
    surfaceContainer = Color(0xFF15181B),
    surfaceContainerHigh = Color(0xFF1C2024),
    surfaceContainerHighest = Color(0xFF282D33)
)

// Pure black AMOLED variant for any dark scheme
fun ColorScheme.toAmoled(): ColorScheme = this.copy(
    background = Color(0xFF000000),
    surface = Color(0xFF000000),
    surfaceVariant = Color(0xFF0D0E0E),
    outlineVariant = Color(0xFF242625),
    surfaceContainerLowest = Color(0xFF000000),
    surfaceContainerLow = Color(0xFF101214),
    surfaceContainer = Color(0xFF15181B),
    surfaceContainerHigh = Color(0xFF1C2024),
    surfaceContainerHighest = Color(0xFF282D33)
)

// ============================================================
// Curated Dispatch Waybill Editions
// Every Light and Dark token pair meets WCAG AA (>= 4.5:1).
// ============================================================

val BlueprintLightWaybill = WaybillColors(
    paper = Color(0xFFECF2F7),
    paperTint = Color(0xFFDFE9F2),
    ink = Color(0xFF0E1E2E),
    muted = Color(0xFF42566B),
    rule = Color(0xFF0E1E2E),
    hairline = Color(0xFFB4C6D8),
    red = Color(0xFF1450A3),
    onRed = Color(0xFFFFFFFF),
    redText = Color(0xFF124791),
    blue = Color(0xFFA83512),
    onBlue = Color(0xFFFFFFFF),
    green = Color(0xFF0A6B43),
    amber = Color(0xFF7A4D00),
    error = Color(0xFFA62412),
    offline = Color(0xFF4F5F6E)
)

val BlueprintDarkWaybill = WaybillColors(
    paper = Color(0xFF101720),
    paperTint = Color(0xFF18222E),
    ink = Color(0xFFE4EEF7),
    muted = Color(0xFF9EB2C6),
    rule = Color(0xFFC7D8E8),
    hairline = Color(0xFF2C3C4E),
    red = Color(0xFF1A5FBF),
    onRed = Color(0xFFFFFFFF),
    redText = Color(0xFF7DB4FF),
    blue = Color(0xFFFF946B),
    onBlue = Color(0xFF2B1108),
    green = Color(0xFF4FC892),
    amber = Color(0xFFF2B046),
    error = Color(0xFFFF786B),
    offline = Color(0xFF95A6B8)
)

val ArchiveLightWaybill = WaybillColors(
    paper = Color(0xFFF2ECE0),
    paperTint = Color(0xFFE6DECE),
    ink = Color(0xFF231D15),
    muted = Color(0xFF5A5043),
    rule = Color(0xFF231D15),
    hairline = Color(0xFFC6BAA4),
    red = Color(0xFF9E3410),
    onRed = Color(0xFFFFFFFF),
    redText = Color(0xFF8B2B0B),
    blue = Color(0xFF15565E),
    onBlue = Color(0xFFFFFFFF),
    green = Color(0xFF1E6338),
    amber = Color(0xFF784A00),
    error = Color(0xFF9E2315),
    offline = Color(0xFF5C5347)
)

val ArchiveDarkWaybill = WaybillColors(
    paper = Color(0xFF191511),
    paperTint = Color(0xFF231D17),
    ink = Color(0xFFEFE7D8),
    muted = Color(0xFFB3A692),
    rule = Color(0xFFDDD3C1),
    hairline = Color(0xFF3B3228),
    red = Color(0xFFB03E17),
    onRed = Color(0xFFFFFFFF),
    redText = Color(0xFFFF9975),
    blue = Color(0xFF6CC6D0),
    onBlue = Color(0xFF0D2225),
    green = Color(0xFF63C784),
    amber = Color(0xFFF0B14A),
    error = Color(0xFFFF8170),
    offline = Color(0xFFA89C8A)
)

val StudioLightWaybill = WaybillColors(
    paper = Color(0xFFEEF0ED),
    paperTint = Color(0xFFE0E4DE),
    ink = Color(0xFF131614),
    muted = Color(0xFF4B524D),
    rule = Color(0xFF131614),
    hairline = Color(0xFFB9C0B7),
    red = Color(0xFF0D6B44),
    onRed = Color(0xFFFFFFFF),
    redText = Color(0xFF0A5938),
    blue = Color(0xFF7D4D00),
    onBlue = Color(0xFFFFFFFF),
    green = Color(0xFF0D6B44),
    amber = Color(0xFF7D4D00),
    error = Color(0xFFA82414),
    offline = Color(0xFF525954)
)

val StudioDarkWaybill = WaybillColors(
    paper = Color(0xFF121514),
    paperTint = Color(0xFF1A1F1D),
    ink = Color(0xFFE4EAE6),
    muted = Color(0xFF9BA69F),
    rule = Color(0xFFCDD6D0),
    hairline = Color(0xFF2F3633),
    red = Color(0xFF0F754B),
    onRed = Color(0xFFFFFFFF),
    redText = Color(0xFF5BD89D),
    blue = Color(0xFFF2B44E),
    onBlue = Color(0xFF291B04),
    green = Color(0xFF5BD89D),
    amber = Color(0xFFF2B44E),
    error = Color(0xFFFF7666),
    offline = Color(0xFF96A19A)
)

val MonographLightWaybill = WaybillColors(
    paper = Color(0xFFF3F3F1),
    paperTint = Color(0xFFE6E6E2),
    ink = Color(0xFF121211),
    muted = Color(0xFF52524E),
    rule = Color(0xFF121211),
    hairline = Color(0xFFBFBFBA),
    red = Color(0xFF1C1C1B),
    onRed = Color(0xFFFFFFFF),
    redText = Color(0xFF1C1C1B),
    blue = Color(0xFF3B444B),
    onBlue = Color(0xFFFFFFFF),
    green = Color(0xFF126340),
    amber = Color(0xFF784F00),
    error = Color(0xFFA62414),
    offline = Color(0xFF575752)
)

val MonographDarkWaybill = WaybillColors(
    paper = Color(0xFF151515),
    paperTint = Color(0xFF202020),
    ink = Color(0xFFEBEBE8),
    muted = Color(0xFFA5A5A0),
    rule = Color(0xFFDCDCD8),
    hairline = Color(0xFF363634),
    red = Color(0xFFEBEBE8),
    onRed = Color(0xFF121211),
    redText = Color(0xFFEBEBE8),
    blue = Color(0xFFC0C8CE),
    onBlue = Color(0xFF141618),
    green = Color(0xFF58C791),
    amber = Color(0xFFF0B046),
    error = Color(0xFFFF786A),
    offline = Color(0xFF9B9B96)
)

private fun buildLightColorScheme(wb: WaybillColors): ColorScheme = lightColorScheme(
    primary = wb.ink,
    onPrimary = wb.paper,
    primaryContainer = wb.paperTint,
    onPrimaryContainer = wb.ink,
    secondary = wb.blue,
    onSecondary = wb.onBlue,
    secondaryContainer = wb.paperTint,
    onSecondaryContainer = wb.ink,
    tertiary = wb.redText,
    onTertiary = wb.onRed,
    tertiaryContainer = wb.paperTint,
    onTertiaryContainer = wb.ink,
    background = wb.paper,
    onBackground = wb.ink,
    surface = wb.paper,
    onSurface = wb.ink,
    surfaceVariant = wb.paperTint,
    onSurfaceVariant = wb.muted,
    surfaceTint = wb.paper,
    inverseSurface = wb.ink,
    inverseOnSurface = wb.paper,
    error = wb.error,
    onError = Color(0xFFFFFFFF),
    errorContainer = wb.paperTint,
    onErrorContainer = wb.error,
    outline = wb.muted,
    outlineVariant = wb.hairline,
    surfaceBright = wb.paper,
    surfaceDim = wb.paperTint,
    surfaceContainerLowest = wb.paper,
    surfaceContainerLow = lerp(wb.paper, wb.ink, 0.045f),
    surfaceContainer = lerp(wb.paper, wb.ink, 0.07f),
    surfaceContainerHigh = lerp(wb.paper, wb.ink, 0.10f),
    surfaceContainerHighest = lerp(wb.paper, wb.ink, 0.15f),
    scrim = wb.ink
)

private fun buildDarkColorScheme(wb: WaybillColors): ColorScheme = darkColorScheme(
    primary = wb.ink,
    onPrimary = wb.paper,
    primaryContainer = wb.paperTint,
    onPrimaryContainer = wb.ink,
    secondary = wb.blue,
    onSecondary = wb.onBlue,
    secondaryContainer = wb.paperTint,
    onSecondaryContainer = wb.ink,
    tertiary = wb.redText,
    onTertiary = wb.onRed,
    tertiaryContainer = wb.paperTint,
    onTertiaryContainer = wb.ink,
    background = wb.paper,
    onBackground = wb.ink,
    surface = wb.paper,
    onSurface = wb.ink,
    surfaceVariant = wb.paperTint,
    onSurfaceVariant = wb.muted,
    surfaceTint = wb.paper,
    inverseSurface = wb.ink,
    inverseOnSurface = wb.paper,
    error = wb.error,
    onError = Color(0xFF1A0503),
    errorContainer = wb.paperTint,
    onErrorContainer = wb.error,
    outline = wb.muted,
    outlineVariant = wb.hairline,
    surfaceBright = wb.paperTint,
    surfaceDim = wb.paper,
    surfaceContainerLowest = wb.paper,
    surfaceContainerLow = lerp(wb.paper, wb.ink, 0.06f),
    surfaceContainer = lerp(wb.paper, wb.ink, 0.09f),
    surfaceContainerHigh = lerp(wb.paper, wb.ink, 0.13f),
    surfaceContainerHighest = lerp(wb.paper, wb.ink, 0.19f),
    scrim = Color(0xFF000000)
)

fun resolveWaybillColors(
    appearance: AppAppearance,
    isDark: Boolean,
    isAmoled: Boolean
): WaybillColors {
    val base = when (appearance) {
        AppAppearance.WAYBILL -> if (isDark) CarbonWaybill else PaperWaybill
        AppAppearance.BLUEPRINT -> if (isDark) BlueprintDarkWaybill else BlueprintLightWaybill
        AppAppearance.ARCHIVE -> if (isDark) ArchiveDarkWaybill else ArchiveLightWaybill
        AppAppearance.STUDIO -> if (isDark) StudioDarkWaybill else StudioLightWaybill
        AppAppearance.MONOGRAPH -> if (isDark) MonographDarkWaybill else MonographLightWaybill
    }
    return if (isDark && isAmoled) {
        if (appearance == AppAppearance.WAYBILL) {
            AmoledWaybill
        } else {
            base.copy(
                paper = Color(0xFF000000),
                paperTint = Color(0xFF0D0E0E),
                hairline = Color(0xFF242625),
                rule = base.ink
            )
        }
    } else {
        base
    }
}

fun resolveColorScheme(
    appearance: AppAppearance,
    isDark: Boolean,
    isAmoled: Boolean
): ColorScheme {
    if (appearance == AppAppearance.WAYBILL) {
        return when {
            isDark && isAmoled -> AmoledColorScheme
            isDark -> CarbonColorScheme
            else -> PaperColorScheme
        }
    }
    val wb = resolveWaybillColors(appearance, isDark, isAmoled)
    val base = if (isDark) buildDarkColorScheme(wb) else buildLightColorScheme(wb)
    return if (isDark && isAmoled) base.toAmoled() else base
}
