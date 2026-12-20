package com.ourkode.tozocontrol.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.Immutable
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import com.ourkode.tozocontrol.data.AppThemeMode

// ============================================================
// CompositionLocal and Helper for Global Haptic Feedback Control
// ============================================================
val LocalHapticEnabled = compositionLocalOf { true }

/**
 * Focus mode strips telemetry strips, preview plots, helper captions and
 * selected-state colour fills so the app stays quiet and function-first.
 */
val LocalFocusMode = compositionLocalOf { false }

fun HapticFeedback.performIf(
    enabled: Boolean,
    type: HapticFeedbackType = HapticFeedbackType.TextHandleMove
) {
    if (enabled) {
        performHapticFeedback(type)
    }
}

// ============================================================
// Dispatch Waybill surface tokens exposed to composables
// ============================================================
val LocalWaybillColors = compositionLocalOf { PaperWaybill }

@Immutable
object WaybillTheme {
    val colors: WaybillColors
        @Composable
        get() = LocalWaybillColors.current
}

@Composable
fun waybillColorsFor(themeMode: AppThemeMode, amoledEnabled: Boolean): WaybillColors {
    val isSystemDark = isSystemInDarkTheme()
    val isDark = when (themeMode) {
        AppThemeMode.SYSTEM -> isSystemDark
        AppThemeMode.LIGHT -> false
        AppThemeMode.DARK -> true
    }
    val isAmoled = amoledEnabled && isDark
    return when {
        isAmoled -> AmoledWaybill
        isDark -> CarbonWaybill
        else -> PaperWaybill
    }
}

@Composable
fun TOZOControlTheme(
    themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    amoledEnabled: Boolean = false,
    hapticEnabled: Boolean = true,
    focusModeEnabled: Boolean = false,
    content: @Composable () -> Unit
) {
    val isSystemDark = isSystemInDarkTheme()
    val isDark = when (themeMode) {
        AppThemeMode.SYSTEM -> isSystemDark
        AppThemeMode.LIGHT -> false
        AppThemeMode.DARK -> true
    }
    val isAmoled = amoledEnabled && isDark

    val scheme = when {
        isAmoled -> AmoledColorScheme
        isDark -> CarbonColorScheme
        else -> PaperColorScheme
    }
    val colors = when {
        isAmoled -> AmoledWaybill
        isDark -> CarbonWaybill
        else -> PaperWaybill
    }

    CompositionLocalProvider(
        LocalHapticEnabled provides hapticEnabled,
        LocalFocusMode provides focusModeEnabled,
        LocalWaybillColors provides colors
    ) {
        MaterialTheme(
            colorScheme = scheme,
            typography = Typography,
            content = content
        )
    }
}
