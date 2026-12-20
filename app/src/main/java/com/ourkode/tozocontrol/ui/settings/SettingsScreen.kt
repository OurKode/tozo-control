package com.ourkode.tozocontrol.ui.settings

import android.content.pm.PackageManager
import android.os.Build
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ourkode.tozocontrol.data.AppThemeMode
import com.ourkode.tozocontrol.data.SimulationProvider
import com.ourkode.tozocontrol.theme.LocalFocusMode
import com.ourkode.tozocontrol.theme.LocalHapticEnabled
import com.ourkode.tozocontrol.theme.WaybillLabelStyle
import com.ourkode.tozocontrol.theme.WaybillSwitch
import com.ourkode.tozocontrol.theme.WaybillTheme
import com.ourkode.tozocontrol.theme.animateWaybillColor
import com.ourkode.tozocontrol.theme.performIf
import com.ourkode.tozocontrol.theme.rememberMotionEnabled
import com.ourkode.tozocontrol.theme.waybillCollapseEnter
import com.ourkode.tozocontrol.theme.waybillCollapseExit

@Composable
fun SettingsScreen(
    currentThemeMode: AppThemeMode,
    isAmoledEnabled: Boolean,
    isHapticEnabled: Boolean,
    isFocusModeEnabled: Boolean,
    isSimulationEnabled: Boolean = false,
    onThemeModeChange: (AppThemeMode) -> Unit,
    onAmoledChange: (Boolean) -> Unit,
    onHapticChange: (Boolean) -> Unit,
    onFocusModeChange: (Boolean) -> Unit,
    onSimulationChange: (Boolean) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val wb = WaybillTheme.colors
    val focusMode = LocalFocusMode.current
    val motionEnabled = rememberMotionEnabled()
    var showLicenseDialog by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(wb.paper)
            .verticalScroll(rememberScrollState())
    ) {
        // Header block — top-level destination, no duplicate bar or back arrow
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 12.dp)
        ) {
            Text(
                text = "SETTINGS",
                style = if (focusMode) MaterialTheme.typography.headlineMedium else MaterialTheme.typography.displayLarge,
                color = wb.ink
            )
            AnimatedVisibility(
                visible = !focusMode,
                enter = waybillCollapseEnter(motionEnabled),
                exit = waybillCollapseExit(motionEnabled)
            ) {
                Column {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (SimulationProvider.SUPPORTED) {
                            "APPEARANCE · DEBUG · ABOUT"
                        } else {
                            "APPEARANCE · ABOUT"
                        },
                        style = WaybillLabelStyle,
                        color = wb.muted
                    )
                }
            }
        }

        SettingsSectionHeader("APPEARANCE")

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .border(1.dp, wb.ink)
                .selectableGroup()
        ) {
            AppThemeMode.entries.forEachIndexed { index, mode ->
                ThemeModeRow(
                    mode = mode,
                    isSelected = currentThemeMode == mode,
                    onClick = { onThemeModeChange(mode) }
                )
                if (index < AppThemeMode.entries.lastIndex) {
                    HorizontalDivider(color = wb.hairline, thickness = 1.dp)
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .border(1.dp, wb.ink)
        ) {
            val amoledAvailable = currentThemeMode != AppThemeMode.LIGHT
            ToggleRow(
                title = "AMOLED",
                description = if (amoledAvailable) {
                    "True black #000000 surface in dark mode"
                } else {
                    "Available in Dark or System dark theme"
                },
                checked = isAmoledEnabled && amoledAvailable,
                enabled = amoledAvailable,
                onToggle = onAmoledChange
            )
            HorizontalDivider(color = wb.hairline, thickness = 1.dp)
            ToggleRow(
                title = "FOCUS MODE",
                description = "Hide telemetry strip, previews, and helper captions",
                checked = isFocusModeEnabled,
                enabled = true,
                onToggle = onFocusModeChange
            )
            HorizontalDivider(color = wb.hairline, thickness = 1.dp)
            ToggleRow(
                title = "HAPTIC FEEDBACK",
                description = "Vibration on mode switches and EQ steps",
                checked = isHapticEnabled,
                enabled = true,
                onToggle = onHapticChange
            )
        }

        if (SimulationProvider.SUPPORTED) {
            Spacer(modifier = Modifier.height(20.dp))
            SettingsSectionHeader("DEBUG")
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .border(1.dp, wb.ink)
            ) {
                ToggleRow(
                    title = "SIMULATE EARBUD",
                    description = "Fake a linked AeroSound 3 with telemetry, noise, EQ, and touch state",
                    checked = isSimulationEnabled,
                    enabled = true,
                    onToggle = onSimulationChange
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        SettingsSectionHeader("ABOUT")

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .border(1.dp, wb.ink)
        ) {
            AboutRow(
                label = "APP VERSION",
                value = "v${appVersion()}"
            )
            HorizontalDivider(color = wb.hairline, thickness = 1.dp)
            AboutRow(label = "DEVICE TARGET", value = "AeroSound 3")
            HorizontalDivider(color = wb.hairline, thickness = 1.dp)
            AboutRow(label = "TRACKING & ADS", value = "NONE")
            HorizontalDivider(color = wb.hairline, thickness = 1.dp)
            AboutRow(label = "BLE TRANSPORT", value = "DIRECT LOCAL GATT")
            HorizontalDivider(color = wb.hairline, thickness = 1.dp)
            AboutRow(
                label = "LICENSE",
                value = "GPL-3.0",
                onClick = { showLicenseDialog = true }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Unofficial community project. Not affiliated with, authorized, or endorsed by TOZO Inc. TOZO is a trademark of its owner.",
            style = MaterialTheme.typography.bodySmall,
            color = wb.muted,
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        Spacer(modifier = Modifier.height(24.dp))
    }

    if (showLicenseDialog) {
        AlertDialog(
            onDismissRequest = { showLicenseDialog = false },
            shape = androidx.compose.ui.graphics.RectangleShape,
            containerColor = wb.paper,
            titleContentColor = wb.ink,
            textContentColor = wb.ink,
            title = {
                Text(
                    text = "LICENSE & SOURCE",
                    style = MaterialTheme.typography.titleMedium,
                    color = wb.ink
                )
            },
            text = {
                Column {
                    Text(
                        text = "GNU General Public License v3.0. This is free software with no warranty; you may redistribute and modify it under GPL-3.0 terms.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = wb.ink
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Source, issue tracker, and BLE protocol notes: github.com/OurKode/tozo-control",
                        style = MaterialTheme.typography.bodyMedium,
                        color = wb.muted
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Unofficial project, not affiliated with or endorsed by TOZO Inc.",
                        style = MaterialTheme.typography.bodySmall,
                        color = wb.muted
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = { showLicenseDialog = false },
                    shape = RectangleShape
                ) {
                    Text(
                        text = "CLOSE",
                        style = MaterialTheme.typography.labelLarge,
                        color = wb.ink
                    )
                }
            }
        )
    }
}

@Composable
private fun SettingsSectionHeader(title: String) {
    val wb = WaybillTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 9.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = WaybillLabelStyle.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.1.sp),
            color = wb.ink
        )
    }
}

@Composable
private fun ThemeModeRow(
    mode: AppThemeMode,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val wb = WaybillTheme.colors
    val haptic = LocalHapticFeedback.current
    val hapticEnabled = LocalHapticEnabled.current
    val motionEnabled = rememberMotionEnabled()
    val rowBg by animateWaybillColor(
        targetValue = if (isSelected) wb.ink else wb.paper,
        motionEnabled = motionEnabled,
        durationMillis = 170,
        label = "themeRowBg"
    )
    val titleColor by animateWaybillColor(
        targetValue = if (isSelected) wb.paper else wb.ink,
        motionEnabled = motionEnabled,
        durationMillis = 170,
        label = "themeRowTitle"
    )
    val descColor by animateWaybillColor(
        targetValue = if (isSelected) wb.paper.copy(alpha = 0.8f) else wb.muted,
        motionEnabled = motionEnabled,
        durationMillis = 170,
        label = "themeRowDesc"
    )

    val description = when (mode) {
        AppThemeMode.SYSTEM -> "Match the Android system theme"
        AppThemeMode.LIGHT -> "Thermal paper ground, carbon ink"
        AppThemeMode.DARK -> "Carbon ground, paper ink; AMOLED toggle supported"
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 60.dp)
            .background(rowBg)
            .selectable(
                selected = isSelected,
                role = Role.RadioButton,
                onClick = {
                    haptic.performIf(hapticEnabled, HapticFeedbackType.LongPress)
                    onClick()
                }
            )
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(
                text = mode.label.uppercase(),
                style = MaterialTheme.typography.titleMedium,
                color = titleColor
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = descColor
            )
        }
        if (isSelected) {
            Text(
                text = "ACTIVE",
                style = WaybillLabelStyle.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.9.sp),
                color = wb.paper,
                maxLines = 1
            )
        } else {
            Text(
                text = "SELECT",
                style = WaybillLabelStyle.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.9.sp),
                color = wb.muted,
                maxLines = 1,
                modifier = Modifier
                    .border(1.dp, wb.hairline)
                    .padding(horizontal = 5.dp, vertical = 2.dp)
            )
        }
    }
}

@Composable
private fun ToggleRow(
    title: String,
    description: String,
    checked: Boolean,
    enabled: Boolean,
    onToggle: (Boolean) -> Unit
) {
    val wb = WaybillTheme.colors
    val focusMode = LocalFocusMode.current
    val haptic = LocalHapticFeedback.current
    val hapticEnabled = LocalHapticEnabled.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 64.dp)
            .toggleable(
                value = checked,
                enabled = enabled,
                role = Role.Switch,
                onValueChange = { value ->
                    haptic.performIf(hapticEnabled, HapticFeedbackType.LongPress)
                    onToggle(value)
                }
            )
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = if (enabled) wb.ink else wb.muted
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = wb.muted
            )
        }
        WaybillSwitch(
            checked = checked,
            enabled = enabled,
            checkedTrackColor = if (focusMode) wb.ink else wb.red,
            checkedThumbColor = if (focusMode) wb.paper else wb.onRed,
            onCheckedChange = null
        )
    }
}

@Composable
private fun AboutRow(
    label: String,
    value: String,
    onClick: (() -> Unit)? = null
) {
    val wb = WaybillTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .then(
                if (onClick != null) {
                    Modifier.clickable(role = Role.Button, onClick = onClick)
                } else {
                    Modifier
                }
            )
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = WaybillLabelStyle.copy(letterSpacing = 0.8.sp),
            color = wb.muted,
            modifier = Modifier.weight(1f).padding(end = 12.dp)
        )
        Text(
            text = value,
            style = WaybillLabelStyle.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.6.sp),
            color = if (onClick != null) wb.blue else wb.ink,
            maxLines = 1
        )
        if (onClick != null) {
            Text(
                text = " ›",
                style = WaybillLabelStyle.copy(fontWeight = FontWeight.Bold),
                color = wb.blue,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun appVersion(): String {
    val context = LocalContext.current
    return remember {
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
}
