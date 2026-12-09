package com.ourkode.tozocontrol.ui.settings

import android.content.pm.PackageManager
import android.os.Build
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import com.ourkode.tozocontrol.theme.LocalHapticEnabled
import com.ourkode.tozocontrol.theme.performIf
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ourkode.tozocontrol.data.AppThemeMode
import com.ourkode.tozocontrol.data.ColorPalette

@Composable
fun SettingsScreen(
    currentThemeMode: AppThemeMode,
    isDynamicColor: Boolean,
    currentPalette: ColorPalette,
    isHapticEnabled: Boolean,
    onThemeModeChange: (AppThemeMode) -> Unit,
    onDynamicColorChange: (Boolean) -> Unit,
    onPaletteChange: (ColorPalette) -> Unit,
    onHapticChange: (Boolean) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // ============================================================
        // 1. TOP BAR WITH ACCESSIBLE BACK BUTTON
        // ============================================================
        SettingsTopBar(onBackClick = onBackClick)

        HorizontalDivider(
            color = MaterialTheme.colorScheme.outline,
            thickness = 1.dp
        )

        // ============================================================
        // 2. ADAPTIVE RESPONSIVE SETTINGS CONTENT (TABLET / PHONE)
        // ============================================================
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .weight(1f),
            contentAlignment = Alignment.TopCenter
        ) {
            val isWideScreen = maxWidth >= 640.dp

            if (isWideScreen) {
                // Tablet & Landscape Foldable: 2-Column Balanced Studio Layout
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 24.dp, vertical = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        ThemeModeSection(
                            currentMode = currentThemeMode,
                            onModeSelected = onThemeModeChange
                        )
                        DynamicColorSection(
                            isDynamicColor = isDynamicColor,
                            onToggle = onDynamicColorChange
                        )
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        ColorPaletteSection(
                            selectedPalette = currentPalette,
                            enabled = !isDynamicColor || Build.VERSION.SDK_INT < Build.VERSION_CODES.S,
                            onPaletteSelected = onPaletteChange
                        )
                        HapticFeedbackSection(
                            isHapticEnabled = isHapticEnabled,
                            onToggle = onHapticChange
                        )
                        AboutAppSection()
                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }
            } else {
                // Phone Layout: Focused Vertical Stack with 560dp Max Measure
                Column(
                    modifier = Modifier
                        .widthIn(max = 560.dp)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    ThemeModeSection(
                        currentMode = currentThemeMode,
                        onModeSelected = onThemeModeChange
                    )
                    DynamicColorSection(
                        isDynamicColor = isDynamicColor,
                        onToggle = onDynamicColorChange
                    )
                    ColorPaletteSection(
                        selectedPalette = currentPalette,
                        enabled = !isDynamicColor || Build.VERSION.SDK_INT < Build.VERSION_CODES.S,
                        onPaletteSelected = onPaletteChange
                    )
                    HapticFeedbackSection(
                        isHapticEnabled = isHapticEnabled,
                        onToggle = onHapticChange
                    )
                    AboutAppSection()
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }
}

@Composable
private fun SettingsTopBar(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        BackIconButton(onClick = onBackClick)

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Display Settings",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "Theme, accent palette, and haptic feedback",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun BackIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(48.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .semantics {
                contentDescription = "Navigate back"
                role = Role.Button
            },
        contentAlignment = Alignment.Center
    ) {
        val strokeColor = MaterialTheme.colorScheme.onSurface
        Canvas(modifier = Modifier.size(20.dp)) {
            val strokeWidth = 2.dp.toPx()
            drawLine(
                color = strokeColor,
                start = Offset(size.width * 0.8f, size.height * 0.5f),
                end = Offset(size.width * 0.2f, size.height * 0.5f),
                strokeWidth = strokeWidth,
                cap = StrokeCap.Round
            )
            drawLine(
                color = strokeColor,
                start = Offset(size.width * 0.45f, size.height * 0.25f),
                end = Offset(size.width * 0.2f, size.height * 0.5f),
                strokeWidth = strokeWidth,
                cap = StrokeCap.Round
            )
            drawLine(
                color = strokeColor,
                start = Offset(size.width * 0.45f, size.height * 0.75f),
                end = Offset(size.width * 0.2f, size.height * 0.5f),
                strokeWidth = strokeWidth,
                cap = StrokeCap.Round
            )
        }
    }
}

@Composable
private fun ThemeModeItem(
    mode: AppThemeMode,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val hapticEnabled = LocalHapticEnabled.current

    val bg by animateColorAsState(
        targetValue = if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.08f) else MaterialTheme.colorScheme.surface,
        animationSpec = tween(180, easing = FastOutSlowInEasing),
        label = "theme_mode_bg_${mode.name}"
    )
    val borderCol by animateColorAsState(
        targetValue = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
        animationSpec = tween(180, easing = FastOutSlowInEasing),
        label = "theme_mode_border_${mode.name}"
    )

    val description = when (mode) {
        AppThemeMode.SYSTEM -> "Matches your Android system theme"
        AppThemeMode.LIGHT -> "Warm editorial canvas with high-contrast text"
        AppThemeMode.DARK -> "Studio dark charcoal background"
        AppThemeMode.AMOLED -> "True black (#000000) surface for OLED screens"
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(bg)
            .border(
                width = if (isSelected) 1.5.dp else 1.dp,
                color = borderCol,
                shape = RoundedCornerShape(8.dp)
            )
            .selectable(
                selected = isSelected,
                role = Role.RadioButton,
                onClick = {
                    haptic.performIf(hapticEnabled, HapticFeedbackType.LongPress)
                    onClick()
                }
            )
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        RadioButton(
            selected = isSelected,
            onClick = null,
            colors = RadioButtonDefaults.colors(
                selectedColor = MaterialTheme.colorScheme.primary,
                unselectedColor = MaterialTheme.colorScheme.onSurfaceVariant
            )
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = mode.label,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ThemeModeSection(
    currentMode: AppThemeMode,
    onModeSelected: (AppThemeMode) -> Unit
) {
    SectionCard(title = "Theme Mode", subtitle = "Choose light, dark, or pure black canvas") {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            AppThemeMode.entries.forEach { mode ->
                ThemeModeItem(
                    mode = mode,
                    isSelected = currentMode == mode,
                    onClick = { onModeSelected(mode) }
                )
            }
        }
    }
}

@Composable
private fun DynamicColorSection(
    isDynamicColor: Boolean,
    onToggle: (Boolean) -> Unit
) {
    val isSupported = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

    SectionCard(
        title = "Dynamic Color (Material You)",
        subtitle = "Derive app accents from your system wallpaper"
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 16.dp)) {
                Text(
                    text = if (isSupported) "Use Wallpaper Colors" else "Requires Android 12+",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = if (isSupported) {
                        "Extracts accent tones from your home wallpaper on Android 12+."
                    } else {
                        "Requires a device running Android 12 (API 31) or higher."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Switch(
                checked = isDynamicColor && isSupported,
                onCheckedChange = { if (isSupported) onToggle(it) },
                enabled = isSupported
            )
        }
    }
}

@Composable
private fun ColorPaletteItem(
    palette: ColorPalette,
    isSelected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val hapticEnabled = LocalHapticEnabled.current
    val previewColor = Color(palette.previewColor)

    val bg by animateColorAsState(
        targetValue = if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.08f) else MaterialTheme.colorScheme.surface,
        animationSpec = tween(180, easing = FastOutSlowInEasing),
        label = "palette_bg_${palette.name}"
    )
    val borderCol by animateColorAsState(
        targetValue = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
        animationSpec = tween(180, easing = FastOutSlowInEasing),
        label = "palette_border_${palette.name}"
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(bg)
            .border(
                width = if (isSelected) 1.5.dp else 1.dp,
                color = borderCol,
                shape = RoundedCornerShape(8.dp)
            )
            .selectable(
                selected = isSelected,
                enabled = enabled,
                role = Role.RadioButton,
                onClick = {
                    haptic.performIf(hapticEnabled, HapticFeedbackType.LongPress)
                    onClick()
                }
            )
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(CircleShape)
                .background(previewColor)
                .border(1.5.dp, MaterialTheme.colorScheme.outline, CircleShape)
        )

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = palette.label,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                color = if (enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
            )
        }

        AnimatedVisibility(
            visible = isSelected,
            enter = fadeIn(animationSpec = tween(150)) + expandHorizontally(animationSpec = tween(150)),
            exit = fadeOut(animationSpec = tween(100)) + shrinkHorizontally(animationSpec = tween(100))
        ) {
            Text(
                text = "Active",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun ColorPaletteSection(
    selectedPalette: ColorPalette,
    enabled: Boolean,
    onPaletteSelected: (ColorPalette) -> Unit
) {
    SectionCard(
        title = "Manual Color Palette",
        subtitle = if (enabled) {
            "Pick an accent palette when Dynamic Color is off"
        } else {
            "Turn off Dynamic Color above to pick a manual palette"
        }
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            ColorPalette.entries.forEach { palette ->
                ColorPaletteItem(
                    palette = palette,
                    isSelected = selectedPalette == palette && enabled,
                    enabled = enabled,
                    onClick = { onPaletteSelected(palette) }
                )
            }
        }
    }
}

@Composable
private fun HapticFeedbackSection(
    isHapticEnabled: Boolean,
    onToggle: (Boolean) -> Unit
) {
    SectionCard(
        title = "Haptic Feedback",
        subtitle = "Tactile response on sliders and controls"
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 16.dp)) {
                Text(
                    text = "Enable Haptics",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Triggers subtle vibration when adjusting equalizer bands and presets.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Switch(
                checked = isHapticEnabled,
                onCheckedChange = onToggle
            )
        }
    }
}

@Composable
private fun AboutAppSection() {
    val context = LocalContext.current
    val appVersion = androidx.compose.runtime.remember {
        try {
            val pInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.packageManager.getPackageInfo(context.packageName, PackageManager.PackageInfoFlags.of(0))
            } else {
                @Suppress("DEPRECATION")
                context.packageManager.getPackageInfo(context.packageName, 0)
            }
            pInfo.versionName ?: "1.0.0"
        } catch (_: Exception) {
            "1.0.0"
        }
    }
    SectionCard(
        title = "About",
        subtitle = "Direct earbud hardware control with zero tracking"
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "App Version",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "v$appVersion (AeroSound 3)",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f), thickness = 0.8.dp)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Tracking & Ads",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "None",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f), thickness = 0.8.dp)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "BLE Transport",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "Direct Local GATT",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
private fun SectionCard(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            content()
        }
    }
}
