package com.ourkode.tozocontrol.theme

import android.os.Build
import android.view.HapticFeedbackConstants
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography as M3Typography
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ourkode.tozocontrol.data.AppAppearance
import com.ourkode.tozocontrol.data.AppInterfaceStyle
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

/**
 * Active whole-app interface architecture (Waybill, Material 3, or Studio Deck).
 */
val LocalInterfaceStyle = compositionLocalOf { AppInterfaceStyle.WAYBILL }

fun HapticFeedback.performIf(
    enabled: Boolean,
    type: HapticFeedbackType = HapticFeedbackType.TextHandleMove
) {
    if (enabled) {
        performHapticFeedback(type)
    }
}

// ============================================================
// Dispatch Waybill / Multi-Style surface tokens exposed to composables
// ============================================================
val LocalWaybillColors = compositionLocalOf { PaperWaybill }

@Immutable
object WaybillTheme {
    val colors: WaybillColors
        @Composable
        get() = LocalWaybillColors.current
}

// Clean Material 3 sans-serif typography ramp (system Roboto, zero bundled font files)
val Material3Typography = M3Typography(
    displayLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 30.sp,
        lineHeight = 36.sp,
        letterSpacing = (-0.25).sp
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 24.sp,
        lineHeight = 30.sp,
        letterSpacing = 0.sp
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 26.sp,
        letterSpacing = 0.sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp,
        lineHeight = 22.sp,
        letterSpacing = 0.1.sp
    ),
    titleSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.1.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp,
        letterSpacing = 0.15.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 19.sp,
        letterSpacing = 0.15.sp
    ),
    bodySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 17.sp,
        letterSpacing = 0.2.sp
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.1.sp
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.3.sp
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.3.sp
    )
)

private val WaybillShapes = Shapes(
    extraSmall = RoundedCornerShape(0.dp),
    small = RoundedCornerShape(0.dp),
    medium = RoundedCornerShape(0.dp),
    large = RoundedCornerShape(0.dp),
    extraLarge = RoundedCornerShape(0.dp)
)

private val Material3Shapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

private val DeckShapes = Shapes(
    extraSmall = RoundedCornerShape(2.dp),
    small = RoundedCornerShape(4.dp),
    medium = RoundedCornerShape(6.dp),
    large = RoundedCornerShape(8.dp),
    extraLarge = RoundedCornerShape(10.dp)
)

@Composable
fun waybillColorsFor(
    themeMode: AppThemeMode,
    amoledEnabled: Boolean,
    appearance: AppAppearance = AppAppearance.WAYBILL
): WaybillColors {
    val isSystemDark = isSystemInDarkTheme()
    val isDark = when (themeMode) {
        AppThemeMode.SYSTEM -> isSystemDark
        AppThemeMode.LIGHT -> false
        AppThemeMode.DARK -> true
    }
    return resolveWaybillColors(
        appearance = appearance,
        isDark = isDark,
        isAmoled = amoledEnabled && isDark
    )
}

private fun WaybillColors.overlayDynamic(scheme: ColorScheme, isDark: Boolean, isAmoled: Boolean): WaybillColors {
    val ground = if (isDark && isAmoled) Color(0xFF000000) else scheme.background
    val tint = if (isDark && isAmoled) Color(0xFF0D0E0E) else scheme.surfaceContainerHigh
    return copy(
        paper = ground,
        paperTint = tint,
        ink = scheme.onBackground,
        muted = scheme.onSurfaceVariant,
        rule = scheme.outline,
        hairline = scheme.outlineVariant,
        red = scheme.primary,
        onRed = scheme.onPrimary,
        redText = scheme.primary,
        blue = scheme.tertiary,
        onBlue = scheme.onTertiary,
        error = scheme.error
    )
}

@Composable
fun TOZOControlTheme(
    themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    interfaceStyle: AppInterfaceStyle = AppInterfaceStyle.WAYBILL,
    appearance: AppAppearance = AppAppearance.WAYBILL,
    dynamicColorEnabled: Boolean = false,
    amoledEnabled: Boolean = false,
    hapticEnabled: Boolean = true,
    focusModeEnabled: Boolean = false,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val isSystemDark = isSystemInDarkTheme()
    val isDark = when (themeMode) {
        AppThemeMode.SYSTEM -> isSystemDark
        AppThemeMode.LIGHT -> false
        AppThemeMode.DARK -> true
    }
    val isAmoled = amoledEnabled && isDark
    val useDynamic = interfaceStyle == AppInterfaceStyle.MATERIAL3 &&
        dynamicColorEnabled &&
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

    val baseScheme = if (useDynamic) {
        val dynamic = if (isDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        if (isAmoled) dynamic.toAmoled() else dynamic
    } else {
        resolveColorScheme(
            appearance = appearance,
            isDark = isDark,
            isAmoled = isAmoled
        )
    }

    val baseWaybill = resolveWaybillColors(
        appearance = appearance,
        isDark = isDark,
        isAmoled = isAmoled
    )
    val colors = if (useDynamic) {
        baseWaybill.overlayDynamic(baseScheme, isDark, isAmoled)
    } else {
        baseWaybill
    }

    val typography = when (interfaceStyle) {
        AppInterfaceStyle.MATERIAL3 -> Material3Typography
        AppInterfaceStyle.WAYBILL, AppInterfaceStyle.DECK -> Typography
    }
    val shapes = when (interfaceStyle) {
        AppInterfaceStyle.WAYBILL -> WaybillShapes
        AppInterfaceStyle.MATERIAL3 -> Material3Shapes
        AppInterfaceStyle.DECK -> DeckShapes
    }

    val view = LocalView.current
    val resolvedHaptic = remember(view) {
        object : HapticFeedback {
            override fun performHapticFeedback(hapticFeedbackType: HapticFeedbackType) {
                val constant = when (hapticFeedbackType) {
                    // Map LongPress (unsupported HEAVY_CLICK fallback on many OEMs) to native CLICK
                    HapticFeedbackType.LongPress -> HapticFeedbackConstants.VIRTUAL_KEY
                    // Map TextHandleMove (often ignored_unsupported) to native TICK
                    HapticFeedbackType.TextHandleMove -> {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                            HapticFeedbackConstants.SEGMENT_TICK
                        } else {
                            HapticFeedbackConstants.CLOCK_TICK
                        }
                    }
                    else -> HapticFeedbackConstants.VIRTUAL_KEY
                }
                view.performHapticFeedback(constant)
            }
        }
    }

    CompositionLocalProvider(
        LocalHapticFeedback provides resolvedHaptic,
        LocalHapticEnabled provides hapticEnabled,
        LocalFocusMode provides focusModeEnabled,
        LocalInterfaceStyle provides interfaceStyle,
        LocalWaybillColors provides colors
    ) {
        MaterialTheme(
            colorScheme = baseScheme,
            typography = typography,
            shapes = shapes,
            content = content
        )
    }
}
