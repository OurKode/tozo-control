package com.ourkode.tozocontrol.ui.settings

import android.os.Build
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.navigation3.runtime.NavKey
import com.ourkode.tozocontrol.SettingsAbout
import com.ourkode.tozocontrol.SettingsAppearance
import com.ourkode.tozocontrol.SettingsBehavior
import com.ourkode.tozocontrol.SettingsDebug
import com.ourkode.tozocontrol.SettingsUpdates
import com.ourkode.tozocontrol.data.AppAppearance
import com.ourkode.tozocontrol.data.AppInterfaceStyle
import com.ourkode.tozocontrol.data.AppSettings
import com.ourkode.tozocontrol.data.AppThemeMode
import com.ourkode.tozocontrol.data.OtaUiState
import com.ourkode.tozocontrol.data.ReleaseInfo
import com.ourkode.tozocontrol.data.SimulationProvider
import com.ourkode.tozocontrol.data.formatByteSize
import com.ourkode.tozocontrol.data.readAppVersionInfo
import com.ourkode.tozocontrol.theme.LocalFocusMode
import com.ourkode.tozocontrol.theme.LocalHapticEnabled
import com.ourkode.tozocontrol.theme.LocalInterfaceStyle
import com.ourkode.tozocontrol.theme.TelemetryLabelStyle
import com.ourkode.tozocontrol.theme.UiIcon
import com.ourkode.tozocontrol.theme.UiVectorIcon
import com.ourkode.tozocontrol.theme.WaybillLabelStyle
import com.ourkode.tozocontrol.theme.WaybillSwitch
import com.ourkode.tozocontrol.theme.WaybillTheme
import com.ourkode.tozocontrol.theme.performIf
import com.ourkode.tozocontrol.theme.resolveWaybillColors
import java.io.File

// ============================================================
// Settings Hub (clean category index, never a long crowded dump)
// ============================================================

@Composable
fun SettingsScreen(
    settings: AppSettings,
    otaState: OtaUiState,
    onOpenSection: (NavKey) -> Unit,
    modifier: Modifier = Modifier
) {
    val style = LocalInterfaceStyle.current
    val version = appVersion()
    val focusMode = LocalFocusMode.current
    val isDynamicActive = style == AppInterfaceStyle.MATERIAL3 &&
        settings.dynamicColorEnabled &&
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

    val appearanceSummary = buildString {
        append(settings.interfaceStyle.label)
        append(" · ")
        append(settings.themeMode.label)
        append(" · ")
        append(if (isDynamicActive) "Dynamic" else settings.appearance.label)
    }
    val behaviorSummary = "Haptics ${if (settings.hapticEnabled) "on" else "off"} · Focus ${if (settings.focusModeEnabled) "on" else "off"}"
    val (updatesSummary, updatesStamp, updatesColor) = summarizeOta(otaState, version)

    SettingsPageFrame(
        title = "Settings",
        subtitle = if (focusMode) null else "Organized by category. Tap a section to adjust.",
        onBack = null,
        modifier = modifier
    ) {
        SettingsCategoryGroup {
            SettingsHubRow(
                icon = UiIcon.APPEARANCE,
                title = "Appearance",
                summary = appearanceSummary,
                onClick = { onOpenSection(SettingsAppearance) }
            )
            SettingsGroupDivider()
            SettingsHubRow(
                icon = UiIcon.BEHAVIOR,
                title = "Controls & Feel",
                summary = behaviorSummary,
                onClick = { onOpenSection(SettingsBehavior) }
            )
            SettingsGroupDivider()
            SettingsHubRow(
                icon = UiIcon.UPDATES,
                title = "Updates",
                summary = updatesSummary,
                badgeText = updatesStamp,
                badgeColor = updatesColor,
                onClick = { onOpenSection(SettingsUpdates) }
            )
            if (SimulationProvider.SUPPORTED) {
                SettingsGroupDivider()
                SettingsHubRow(
                    icon = UiIcon.DEBUG,
                    title = "Debug",
                    summary = if (settings.debugSimulationEnabled) "Simulator active" else "Simulator off",
                    onClick = { onOpenSection(SettingsDebug) }
                )
            }
            SettingsGroupDivider()
            SettingsHubRow(
                icon = UiIcon.ABOUT,
                title = "About",
                summary = "v$version · AeroSound 3 · GPL-3.0",
                onClick = { onOpenSection(SettingsAbout) }
            )
        }
    }
}

// ============================================================
// Sub-page 1: Appearance (Interface Style + Theme + Edition)
// ============================================================

@Composable
fun SettingsAppearanceScreen(
    settings: AppSettings,
    onInterfaceStyleChange: (AppInterfaceStyle) -> Unit,
    onThemeModeChange: (AppThemeMode) -> Unit,
    onAppearanceChange: (AppAppearance) -> Unit,
    onDynamicColorChange: (Boolean) -> Unit,
    onAmoledChange: (Boolean) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val wb = WaybillTheme.colors
    val style = LocalInterfaceStyle.current
    val focusMode = LocalFocusMode.current
    val isSystemDark = isSystemInDarkTheme()
    val previewDark = when (settings.themeMode) {
        AppThemeMode.SYSTEM -> isSystemDark
        AppThemeMode.LIGHT -> false
        AppThemeMode.DARK -> true
    }
    val previewAmoled = settings.amoledEnabled && previewDark
    val dynamicSupported = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    val dynamicApplies = style == AppInterfaceStyle.MATERIAL3 &&
        settings.dynamicColorEnabled &&
        dynamicSupported

    SettingsPageFrame(
        title = "Appearance",
        subtitle = if (focusMode) null else "Switch the whole layout, theme polarity, or color stock.",
        onBack = onBack,
        modifier = modifier
    ) {
        // 1. Whole-app Interface Style with structural wireframe previews
        SettingsSectionLabel("Interface style")
        Column(
            modifier = Modifier.fillMaxWidth().selectableGroup(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            AppInterfaceStyle.entries.forEach { option ->
                InterfaceStylePreviewCard(
                    option = option,
                    isSelected = settings.interfaceStyle == option,
                    onClick = { onInterfaceStyleChange(option) }
                )
            }
        }

        // 2. Theme Mode segmented row (System / Light / Dark)
        SettingsSectionLabel("Theme mode")
        SegmentedChoiceBar(
            options = AppThemeMode.entries.map { it to it.label },
            selected = settings.themeMode,
            onSelect = onThemeModeChange
        )

        // 3. Display Options (AMOLED + Dynamic Color when M3)
        SettingsSectionLabel("Display")
        SettingsCategoryGroup {
            val amoledAvailable = settings.themeMode != AppThemeMode.LIGHT
            SettingsSwitchRow(
                title = "AMOLED true black",
                description = if (amoledAvailable) {
                    "Use #000000 background in dark mode"
                } else {
                    "Available in Dark or System dark mode"
                },
                checked = settings.amoledEnabled && amoledAvailable,
                enabled = amoledAvailable,
                onToggle = onAmoledChange
            )
            if (style == AppInterfaceStyle.MATERIAL3 && dynamicSupported) {
                SettingsGroupDivider()
                SettingsSwitchRow(
                    title = "Dynamic Color",
                    description = "Pull Material You colors from your Android wallpaper",
                    checked = settings.dynamicColorEnabled,
                    enabled = true,
                    onToggle = onDynamicColorChange
                )
            }
        }

        // 4. Color Edition swatches (compact 2-column grid)
        SettingsSectionLabel(
            text = "Color edition",
            trailing = if (dynamicApplies) "OVERRIDDEN BY DYNAMIC" else settings.appearance.label.uppercase()
        )
        if (dynamicApplies) {
            Text(
                text = "Turn off Dynamic Color above to pick a manual edition.",
                style = MaterialTheme.typography.bodySmall,
                color = wb.muted
            )
        }
        Column(
            modifier = Modifier.fillMaxWidth().selectableGroup(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AppAppearance.entries.chunked(2).forEach { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    pair.forEach { edition ->
                        val preview = resolveWaybillColors(edition, previewDark, previewAmoled)
                        EditionSwatchTile(
                            edition = edition,
                            swatchPaper = preview.paper,
                            swatchInk = preview.ink,
                            swatchPrimary = preview.red,
                            swatchSecondary = preview.blue,
                            selected = settings.appearance == edition && !dynamicApplies,
                            enabled = !dynamicApplies,
                            onClick = { onAppearanceChange(edition) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (pair.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

// ============================================================
// Sub-page 2: Controls & Feel (Focus Mode + Haptics)
// ============================================================

@Composable
fun SettingsBehaviorScreen(
    settings: AppSettings,
    onFocusModeChange: (Boolean) -> Unit,
    onHapticChange: (Boolean) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val focusMode = LocalFocusMode.current
    SettingsPageFrame(
        title = "Controls & Feel",
        subtitle = if (focusMode) null else "Calm display density and tactile feedback.",
        onBack = onBack,
        modifier = modifier
    ) {
        SettingsCategoryGroup {
            SettingsSwitchRow(
                title = "Focus Mode",
                description = "Hide telemetry strips, preview plots, helper captions, and color fills",
                checked = settings.focusModeEnabled,
                enabled = true,
                onToggle = onFocusModeChange
            )
            SettingsGroupDivider()
            SettingsSwitchRow(
                title = "Haptic feedback",
                description = "Subtle vibration when switching modes or stepping EQ bands",
                checked = settings.hapticEnabled,
                enabled = true,
                onToggle = onHapticChange
            )
        }
    }
}

// ============================================================
// Sub-page 3: Updates (GitHub Releases OTA)
// ============================================================

@Composable
fun SettingsUpdatesScreen(
    otaState: OtaUiState,
    onCheckUpdate: () -> Unit,
    onDownloadUpdate: (ReleaseInfo) -> Unit,
    onCancelUpdate: () -> Unit,
    onInstallUpdate: (File) -> Unit,
    onDiscardUpdate: () -> Unit,
    onDismissUpdateResult: () -> Unit,
    canRequestPackageInstalls: () -> Boolean,
    onOpenInstallPermission: () -> Unit,
    onOpenAppSettings: () -> Unit = {},
    onOpenReleasePage: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val wb = WaybillTheme.colors
    val style = LocalInterfaceStyle.current
    val focusMode = LocalFocusMode.current
    val currentVersion = appVersion()
    var installPermissionGranted by remember(otaState) { mutableStateOf(canRequestPackageInstalls()) }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        installPermissionGranted = canRequestPackageInstalls()
    }

    val activeAccent = if (focusMode) wb.ink else wb.blue
    val primaryFill = if (focusMode) wb.ink else wb.red
    val primaryOnFill = if (focusMode) wb.paper else wb.onRed
    val buttonShape = MaterialTheme.shapes.small

    val (_, stampText, stampColor) = summarizeOta(otaState, currentVersion)

    SettingsPageFrame(
        title = "Updates",
        subtitle = if (focusMode) null else "On-demand APK updates from GitHub Releases.",
        onBack = onBack,
        trailingStamp = stampText,
        trailingStampColor = stampColor,
        modifier = modifier
    ) {
        SettingsCategoryGroup {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (style == AppInterfaceStyle.MATERIAL3) "Installed version" else "INSTALLED",
                    style = if (style == AppInterfaceStyle.MATERIAL3) MaterialTheme.typography.bodyMedium else TelemetryLabelStyle,
                    color = wb.muted
                )
                Text(
                    text = "v$currentVersion",
                    style = TelemetryLabelStyle.copy(fontWeight = FontWeight.Bold),
                    color = wb.ink
                )
            }
            SettingsGroupDivider()
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                when (otaState) {
                    is OtaUiState.Idle -> {
                        Text(
                            text = "Check OurKode/tozo-control on GitHub for a newer release. Requests run only when you tap.",
                            style = MaterialTheme.typography.bodySmall,
                            color = wb.muted
                        )
                        StyledOutlinedButton(
                            label = if (style == AppInterfaceStyle.MATERIAL3) "Check for updates" else "CHECK UPDATE",
                            shape = buttonShape,
                            onClick = onCheckUpdate,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    is OtaUiState.Checking -> {
                        Text(
                            text = "Checking GitHub Releases for a newer version...",
                            style = MaterialTheme.typography.bodySmall,
                            color = wb.ink
                        )
                        LinearProgressIndicator(
                            modifier = Modifier.fillMaxWidth().height(4.dp),
                            color = activeAccent,
                            trackColor = wb.hairline,
                            strokeCap = if (style == AppInterfaceStyle.MATERIAL3) StrokeCap.Round else StrokeCap.Square
                        )
                        StyledOutlinedButton(
                            label = if (style == AppInterfaceStyle.MATERIAL3) "Checking..." else "CHECKING...",
                            shape = buttonShape,
                            enabled = false,
                            onClick = {},
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    is OtaUiState.UpToDate -> {
                        Text(
                            text = "v${otaState.currentVersion} matches the latest published GitHub release.",
                            style = MaterialTheme.typography.bodySmall,
                            color = wb.ink
                        )
                        ResponsiveButtonPair(
                            primary = { mod ->
                                StyledOutlinedButton(
                                    label = if (style == AppInterfaceStyle.MATERIAL3) "Check again" else "CHECK AGAIN",
                                    shape = buttonShape,
                                    onClick = onCheckUpdate,
                                    modifier = mod
                                )
                            },
                            secondary = { mod ->
                                StyledOutlinedButton(
                                    label = if (style == AppInterfaceStyle.MATERIAL3) "Dismiss" else "DISMISS",
                                    shape = buttonShape,
                                    onClick = onDismissUpdateResult,
                                    modifier = mod
                                )
                            }
                        )
                    }
                    is OtaUiState.UpdateAvailable -> {
                        val release = otaState.release
                        val meta = buildList {
                            if (release.publishedAt.isNotBlank()) add(release.publishedAt)
                            if (release.asset.sizeBytes > 0L) add(formatByteSize(release.asset.sizeBytes))
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "v${release.version}",
                                style = MaterialTheme.typography.titleLarge,
                                color = wb.ink
                            )
                            if (meta.isNotEmpty()) {
                                Text(
                                    text = meta.joinToString(" · "),
                                    style = WaybillLabelStyle,
                                    color = wb.muted,
                                    maxLines = 1
                                )
                            }
                        }
                        if (release.body.isNotBlank()) {
                            Text(
                                text = release.body,
                                style = MaterialTheme.typography.bodySmall,
                                color = wb.muted,
                                maxLines = 8,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        ResponsiveButtonPair(
                            primary = { mod ->
                                StyledFilledButton(
                                    label = if (style == AppInterfaceStyle.MATERIAL3) "Download APK" else "DOWNLOAD APK",
                                    containerColor = primaryFill,
                                    contentColor = primaryOnFill,
                                    shape = buttonShape,
                                    onClick = { onDownloadUpdate(release) },
                                    modifier = mod
                                )
                            },
                            secondary = { mod ->
                                StyledOutlinedButton(
                                    label = if (style == AppInterfaceStyle.MATERIAL3) "Release page" else "RELEASE PAGE",
                                    shape = buttonShape,
                                    onClick = { onOpenReleasePage(release.htmlUrl) },
                                    modifier = mod
                                )
                            }
                        )
                    }
                    is OtaUiState.Downloading -> {
                        val total = otaState.totalBytes
                        val downloaded = otaState.downloadedBytes
                        val progressText = if (total > 0L) {
                            "${formatByteSize(downloaded)} / ${formatByteSize(total)}"
                        } else {
                            formatByteSize(downloaded)
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Downloading v${otaState.release.version}",
                                style = MaterialTheme.typography.titleSmall,
                                color = wb.ink
                            )
                            Text(
                                text = progressText,
                                style = TelemetryLabelStyle,
                                color = wb.muted,
                                maxLines = 1
                            )
                        }
                        if (total > 0L) {
                            val fraction = (downloaded.toFloat() / total.toFloat()).coerceIn(0f, 1f)
                            val barShape = if (style == AppInterfaceStyle.MATERIAL3) CircleShape else RectangleShape
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(barShape)
                                    .background(wb.hairline)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(fraction)
                                        .fillMaxHeight()
                                        .clip(barShape)
                                        .background(activeAccent)
                                )
                            }
                        } else {
                            LinearProgressIndicator(
                                modifier = Modifier.fillMaxWidth().height(6.dp),
                                color = activeAccent,
                                trackColor = wb.hairline,
                                strokeCap = if (style == AppInterfaceStyle.MATERIAL3) StrokeCap.Round else StrokeCap.Square
                            )
                        }
                        StyledOutlinedButton(
                            label = if (style == AppInterfaceStyle.MATERIAL3) "Cancel" else "CANCEL",
                            shape = buttonShape,
                            onClick = onCancelUpdate,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    is OtaUiState.Verifying -> {
                        Text(
                            text = "Verifying v${otaState.release.version} size, checksum, package ID, and signing key...",
                            style = MaterialTheme.typography.bodySmall,
                            color = wb.ink
                        )
                        LinearProgressIndicator(
                            modifier = Modifier.fillMaxWidth().height(4.dp),
                            color = activeAccent,
                            trackColor = wb.hairline,
                            strokeCap = if (style == AppInterfaceStyle.MATERIAL3) StrokeCap.Round else StrokeCap.Square
                        )
                        StyledOutlinedButton(
                            label = if (style == AppInterfaceStyle.MATERIAL3) "Cancel" else "CANCEL",
                            shape = buttonShape,
                            onClick = onCancelUpdate,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    is OtaUiState.ReadyToInstall -> {
                        Text(
                            text = if (installPermissionGranted) {
                                "v${otaState.release.version} is verified and ready to install."
                            } else {
                                "Allow installs from TOZO Control in Android settings, then return here."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = wb.ink
                        )
                        ResponsiveButtonPair(
                            primary = { mod ->
                                StyledFilledButton(
                                    label = if (installPermissionGranted) {
                                        if (style == AppInterfaceStyle.MATERIAL3) "Install APK" else "INSTALL APK"
                                    } else {
                                        if (style == AppInterfaceStyle.MATERIAL3) "Allow installs" else "ALLOW INSTALLS"
                                    },
                                    containerColor = primaryFill,
                                    contentColor = primaryOnFill,
                                    shape = buttonShape,
                                    onClick = {
                                        if (installPermissionGranted) {
                                            onInstallUpdate(otaState.apkFile)
                                        } else {
                                            onOpenInstallPermission()
                                        }
                                    },
                                    modifier = mod
                                )
                            },
                            secondary = { mod ->
                                StyledOutlinedButton(
                                    label = if (style == AppInterfaceStyle.MATERIAL3) "Discard" else "DISCARD",
                                    shape = buttonShape,
                                    onClick = onDiscardUpdate,
                                    modifier = mod
                                )
                            }
                        )
                    }
                    is OtaUiState.Error -> {
                        val retryRelease = otaState.release
                        Text(
                            text = otaState.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = wb.error
                        )
                        ResponsiveButtonPair(
                            primary = { mod ->
                                if (otaState.openAppSettings) {
                                    StyledFilledButton(
                                        label = if (style == AppInterfaceStyle.MATERIAL3) "App info" else "APP INFO",
                                        containerColor = primaryFill,
                                        contentColor = primaryOnFill,
                                        shape = buttonShape,
                                        onClick = onOpenAppSettings,
                                        modifier = mod
                                    )
                                } else {
                                    StyledOutlinedButton(
                                        label = if (style == AppInterfaceStyle.MATERIAL3) "Retry" else "RETRY",
                                        shape = buttonShape,
                                        onClick = {
                                            if (retryRelease != null) {
                                                onDownloadUpdate(retryRelease)
                                            } else {
                                                onCheckUpdate()
                                            }
                                        },
                                        modifier = mod
                                    )
                                }
                            },
                            secondary = { mod ->
                                when {
                                    otaState.openAppSettings -> {
                                        StyledOutlinedButton(
                                            label = if (style == AppInterfaceStyle.MATERIAL3) "Retry" else "RETRY",
                                            shape = buttonShape,
                                            onClick = {
                                                if (retryRelease != null) {
                                                    onDownloadUpdate(retryRelease)
                                                } else {
                                                    onCheckUpdate()
                                                }
                                            },
                                            modifier = mod
                                        )
                                    }
                                    retryRelease != null -> {
                                        StyledOutlinedButton(
                                            label = if (style == AppInterfaceStyle.MATERIAL3) "Release page" else "RELEASE PAGE",
                                            shape = buttonShape,
                                            onClick = { onOpenReleasePage(retryRelease.htmlUrl) },
                                            modifier = mod
                                        )
                                    }
                                    else -> {
                                        StyledOutlinedButton(
                                            label = if (style == AppInterfaceStyle.MATERIAL3) "Dismiss" else "DISMISS",
                                            shape = buttonShape,
                                            onClick = onDismissUpdateResult,
                                            modifier = mod
                                        )
                                    }
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

// ============================================================
// Sub-page 4: Debug (debug builds only)
// ============================================================

@Composable
fun SettingsDebugScreen(
    settings: AppSettings,
    onSimulationChange: (Boolean) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    SettingsPageFrame(
        title = "Debug",
        subtitle = "Compiled out of release builds.",
        onBack = onBack,
        modifier = modifier
    ) {
        if (SimulationProvider.SUPPORTED) {
            SettingsCategoryGroup {
                SettingsSwitchRow(
                    title = "Simulate Earbud",
                    description = "Fake a linked AeroSound 3 with telemetry, noise modes, EQ, and touch state",
                    checked = settings.debugSimulationEnabled,
                    enabled = true,
                    onToggle = onSimulationChange
                )
            }
        }
    }
}

// ============================================================
// Sub-page 5: About
// ============================================================

@Composable
fun SettingsAboutScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val wb = WaybillTheme.colors
    val version = appVersion()
    var showLicenseDialog by remember { mutableStateOf(false) }

    SettingsPageFrame(
        title = "About",
        subtitle = "Open-source companion for TOZO AeroSound 3.",
        onBack = onBack,
        modifier = modifier
    ) {
        SettingsCategoryGroup {
            SettingsMetaRow("App version", "v$version")
            SettingsGroupDivider()
            SettingsMetaRow("Device target", "AeroSound 3")
            SettingsGroupDivider()
            SettingsMetaRow("Tracking & ads", "None")
            SettingsGroupDivider()
            SettingsMetaRow("BLE transport", "Direct local GATT")
            SettingsGroupDivider()
            SettingsMetaRow(
                label = "License",
                value = "GPL-3.0",
                onClick = { showLicenseDialog = true }
            )
        }
        Text(
            text = "Unofficial community project. Not affiliated with, authorized, or endorsed by TOZO Inc. TOZO is a trademark of its owner.",
            style = MaterialTheme.typography.bodySmall,
            color = wb.muted
        )
    }

    if (showLicenseDialog) {
        AlertDialog(
            onDismissRequest = { showLicenseDialog = false },
            shape = MaterialTheme.shapes.large,
            containerColor = if (LocalInterfaceStyle.current == AppInterfaceStyle.MATERIAL3) {
                MaterialTheme.colorScheme.surfaceContainerHigh
            } else {
                wb.paper
            },
            titleContentColor = wb.ink,
            textContentColor = wb.ink,
            title = {
                Text(
                    text = "License & Source",
                    style = MaterialTheme.typography.titleMedium,
                    color = wb.ink
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "GNU General Public License v3.0. Free software with no warranty; you may redistribute and modify it under GPL-3.0 terms.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = wb.ink
                    )
                    Text(
                        text = "Source, issues, and BLE protocol notes: github.com/OurKode/tozo-control",
                        style = MaterialTheme.typography.bodyMedium,
                        color = wb.muted
                    )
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
                    shape = MaterialTheme.shapes.small
                ) {
                    Text("Close", style = MaterialTheme.typography.labelLarge, color = wb.ink)
                }
            }
        )
    }
}

// ============================================================
// Style-aware Settings Primitives
// ============================================================

@Composable
private fun SettingsPageFrame(
    title: String,
    subtitle: String?,
    onBack: (() -> Unit)?,
    trailingStamp: String? = null,
    trailingStampColor: Color? = null,
    modifier: Modifier = Modifier,
    content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit
) {
    val wb = WaybillTheme.colors
    val style = LocalInterfaceStyle.current
    val focusMode = LocalFocusMode.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(wb.paper)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    if (onBack != null) {
                        val haptic = LocalHapticFeedback.current
                        val hapticEnabled = LocalHapticEnabled.current
                        val backShape = when (style) {
                            AppInterfaceStyle.WAYBILL -> RectangleShape
                            AppInterfaceStyle.MATERIAL3 -> CircleShape
                            AppInterfaceStyle.DECK -> RoundedCornerShape(4.dp)
                        }
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(backShape)
                                .background(
                                    if (style == AppInterfaceStyle.MATERIAL3) {
                                        MaterialTheme.colorScheme.surfaceContainerHigh
                                    } else {
                                        wb.paperTint
                                    }
                                )
                                .then(
                                    if (style != AppInterfaceStyle.MATERIAL3) {
                                        Modifier.border(1.dp, wb.ink, backShape)
                                    } else {
                                        Modifier
                                    }
                                )
                                .clickable(role = Role.Button) {
                                    haptic.performIf(hapticEnabled, HapticFeedbackType.LongPress)
                                    onBack()
                                }
                                .semantics { contentDescription = "Back to Settings" },
                            contentAlignment = Alignment.Center
                        ) {
                            UiVectorIcon(
                                icon = UiIcon.BACK,
                                color = wb.ink,
                                modifier = Modifier.size(20.dp),
                                squareCaps = style != AppInterfaceStyle.MATERIAL3
                            )
                        }
                    }
                    Text(
                        text = if (style == AppInterfaceStyle.MATERIAL3) title else title.uppercase(),
                        style = if (focusMode) MaterialTheme.typography.headlineMedium else MaterialTheme.typography.displayLarge,
                        color = wb.ink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (trailingStamp != null) {
                    val col = trailingStampColor ?: wb.muted
                    val stampShape = if (style == AppInterfaceStyle.MATERIAL3) CircleShape else RectangleShape
                    Text(
                        text = trailingStamp,
                        style = WaybillLabelStyle.copy(fontWeight = FontWeight.Bold),
                        color = col,
                        modifier = Modifier
                            .clip(stampShape)
                            .border(1.dp, col, stampShape)
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = wb.muted
                )
            }
        }
        content()
        if (style == AppInterfaceStyle.DECK) {
            Spacer(modifier = Modifier.navigationBarsPadding().height(88.dp))
        } else {
            Spacer(modifier = Modifier.height(28.dp))
        }
    }
}

@Composable
private fun SettingsCategoryGroup(
    content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit
) {
    val wb = WaybillTheme.colors
    val style = LocalInterfaceStyle.current
    val shape = when (style) {
        AppInterfaceStyle.WAYBILL -> RectangleShape
        AppInterfaceStyle.MATERIAL3 -> RoundedCornerShape(22.dp)
        AppInterfaceStyle.DECK -> RoundedCornerShape(4.dp)
    }
    val bg = when (style) {
        AppInterfaceStyle.WAYBILL -> wb.paper
        AppInterfaceStyle.MATERIAL3 -> MaterialTheme.colorScheme.surfaceContainerLow
        AppInterfaceStyle.DECK -> wb.paperTint
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(bg)
            .then(
                if (style != AppInterfaceStyle.MATERIAL3) {
                    Modifier.border(1.dp, wb.ink, shape)
                } else {
                    Modifier
                }
            )
    ) {
        content()
    }
}

@Composable
private fun SettingsGroupDivider() {
    val wb = WaybillTheme.colors
    val style = LocalInterfaceStyle.current
    HorizontalDivider(
        color = wb.hairline.copy(alpha = if (style == AppInterfaceStyle.MATERIAL3) 0.55f else 1f),
        thickness = 1.dp,
        modifier = if (style == AppInterfaceStyle.MATERIAL3) Modifier.padding(horizontal = 16.dp) else Modifier
    )
}

@Composable
private fun SettingsSectionLabel(
    text: String,
    trailing: String? = null
) {
    val wb = WaybillTheme.colors
    val style = LocalInterfaceStyle.current
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = if (style == AppInterfaceStyle.MATERIAL3) text else text.uppercase(),
            style = if (style == AppInterfaceStyle.MATERIAL3) {
                MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold)
            } else {
                WaybillLabelStyle.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.0.sp)
            },
            color = if (style == AppInterfaceStyle.MATERIAL3) MaterialTheme.colorScheme.onSurface else wb.ink
        )
        if (trailing != null) {
            Text(
                text = trailing,
                style = WaybillLabelStyle,
                color = wb.muted,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun SettingsHubRow(
    icon: UiIcon,
    title: String,
    summary: String,
    badgeText: String? = null,
    badgeColor: Color? = null,
    onClick: () -> Unit
) {
    val wb = WaybillTheme.colors
    val style = LocalInterfaceStyle.current
    val haptic = LocalHapticFeedback.current
    val hapticEnabled = LocalHapticEnabled.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 68.dp)
            .clickable(role = Role.Button) {
                haptic.performIf(hapticEnabled, HapticFeedbackType.LongPress)
                onClick()
            }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        val iconBg = when (style) {
            AppInterfaceStyle.MATERIAL3 -> MaterialTheme.colorScheme.surfaceContainerHigh
            AppInterfaceStyle.DECK -> wb.paper
            AppInterfaceStyle.WAYBILL -> wb.paperTint
        }
        val iconShape = when (style) {
            AppInterfaceStyle.MATERIAL3 -> CircleShape
            AppInterfaceStyle.DECK -> RoundedCornerShape(4.dp)
            AppInterfaceStyle.WAYBILL -> RectangleShape
        }
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(iconShape)
                .background(iconBg)
                .then(
                    if (style != AppInterfaceStyle.MATERIAL3) {
                        Modifier.border(1.dp, wb.hairline, iconShape)
                    } else {
                        Modifier
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            UiVectorIcon(
                icon = icon,
                color = wb.ink,
                modifier = Modifier.size(20.dp),
                squareCaps = style != AppInterfaceStyle.MATERIAL3
            )
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = if (style == AppInterfaceStyle.MATERIAL3) title else title.uppercase(),
                style = MaterialTheme.typography.titleMedium,
                color = wb.ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = summary,
                style = MaterialTheme.typography.bodySmall,
                color = wb.muted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        if (badgeText != null) {
            Text(
                text = badgeText,
                style = WaybillLabelStyle.copy(fontWeight = FontWeight.Bold, fontSize = 10.sp),
                color = badgeColor ?: wb.muted,
                maxLines = 1
            )
        }
        UiVectorIcon(
            icon = UiIcon.CHEVRON_RIGHT,
            color = wb.muted,
            modifier = Modifier.size(18.dp),
            squareCaps = style != AppInterfaceStyle.MATERIAL3
        )
    }
}

@Composable
private fun InterfaceStylePreviewCard(
    option: AppInterfaceStyle,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val wb = WaybillTheme.colors
    val style = LocalInterfaceStyle.current
    val focusMode = LocalFocusMode.current
    val haptic = LocalHapticFeedback.current
    val hapticEnabled = LocalHapticEnabled.current
    val shape = when (style) {
        AppInterfaceStyle.MATERIAL3 -> RoundedCornerShape(20.dp)
        AppInterfaceStyle.DECK -> RoundedCornerShape(4.dp)
        AppInterfaceStyle.WAYBILL -> RectangleShape
    }
    val accent = if (focusMode) wb.ink else wb.red
    val bg = when {
        isSelected && style == AppInterfaceStyle.MATERIAL3 -> MaterialTheme.colorScheme.secondaryContainer
        isSelected -> wb.ink
        style == AppInterfaceStyle.MATERIAL3 -> MaterialTheme.colorScheme.surfaceContainerLow
        style == AppInterfaceStyle.DECK -> wb.paperTint
        else -> wb.paper
    }
    val titleColor = when {
        isSelected && style == AppInterfaceStyle.MATERIAL3 -> MaterialTheme.colorScheme.onSecondaryContainer
        isSelected -> wb.paper
        else -> wb.ink
    }
    val descColor = when {
        isSelected && style == AppInterfaceStyle.MATERIAL3 -> MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f)
        isSelected -> wb.paper.copy(alpha = 0.8f)
        else -> wb.muted
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 82.dp)
            .clip(shape)
            .background(bg)
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                color = if (isSelected) accent else if (style == AppInterfaceStyle.MATERIAL3) wb.hairline else wb.ink,
                shape = shape
            )
            .selectable(
                selected = isSelected,
                role = Role.RadioButton,
                onClick = {
                    haptic.performIf(hapticEnabled, HapticFeedbackType.LongPress)
                    onClick()
                }
            )
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        StyleWireframeThumb(
            option = option,
            paper = wb.paper,
            tint = wb.paperTint,
            ink = wb.ink,
            accent = accent,
            modifier = Modifier.size(width = 58.dp, height = 66.dp)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = if (style == AppInterfaceStyle.MATERIAL3) option.label else option.label.uppercase(),
                style = MaterialTheme.typography.titleMedium,
                color = titleColor
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = option.summary,
                style = MaterialTheme.typography.bodySmall,
                color = descColor
            )
        }
        Text(
            text = if (isSelected) "ACTIVE" else "USE",
            style = WaybillLabelStyle.copy(fontWeight = FontWeight.Bold),
            color = if (isSelected) titleColor else descColor,
            maxLines = 1
        )
    }
}

/**
 * Miniature layout schematic showing how each interface style actually rearranges
 * cards, meters, noise controls, and navigation.
 */
@Composable
private fun StyleWireframeThumb(
    option: AppInterfaceStyle,
    paper: Color,
    tint: Color,
    ink: Color,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val s = 1.dp.toPx()
        when (option) {
            AppInterfaceStyle.WAYBILL -> {
                drawRect(paper, size = size)
                drawRect(ink, size = size, style = Stroke(s))
                // Header rule
                drawLine(ink, Offset(0f, h * 0.16f), Offset(w, h * 0.16f), s)
                // 4-cell ruled strip
                drawLine(ink, Offset(0f, h * 0.36f), Offset(w, h * 0.36f), s)
                listOf(0.30f, 0.54f, 0.77f).forEach {
                    drawLine(ink, Offset(w * it, h * 0.16f), Offset(w * it, h * 0.36f), s)
                }
                // 5-cell noise bar with red active cell
                drawRect(accent, Offset(w * 0.24f, h * 0.45f), Size(w * 0.17f, h * 0.16f))
                drawRect(ink, Offset(w * 0.08f, h * 0.45f), Size(w * 0.84f, h * 0.16f), style = Stroke(s))
                // Solid-ink bottom tab
                drawRect(ink, Offset(0f, h * 0.82f), Size(w * 0.34f, h * 0.18f))
                drawLine(ink, Offset(0f, h * 0.82f), Offset(w, h * 0.82f), s)
            }
            AppInterfaceStyle.MATERIAL3 -> {
                drawRoundRect(paper, cornerRadius = CornerRadius(6.dp.toPx()), size = size)
                drawRoundRect(ink, cornerRadius = CornerRadius(6.dp.toPx()), size = size, style = Stroke(s))
                // Rounded hero card
                drawRoundRect(tint, Offset(w * 0.10f, h * 0.12f), Size(w * 0.80f, h * 0.28f), CornerRadius(5.dp.toPx()))
                // 2 hero noise cards
                drawRoundRect(accent, Offset(w * 0.10f, h * 0.46f), Size(w * 0.38f, h * 0.20f), CornerRadius(4.dp.toPx()))
                drawRoundRect(tint, Offset(w * 0.52f, h * 0.46f), Size(w * 0.38f, h * 0.20f), CornerRadius(4.dp.toPx()))
                // Pill indicator nav bar
                drawRect(tint, Offset(s, h * 0.80f), Size(w - s * 2, h * 0.18f))
                drawRoundRect(accent, Offset(w * 0.12f, h * 0.85f), Size(w * 0.22f, h * 0.08f), CornerRadius(4.dp.toPx()))
            }
            AppInterfaceStyle.DECK -> {
                drawRoundRect(paper, cornerRadius = CornerRadius(2.dp.toPx()), size = size)
                drawRoundRect(ink, cornerRadius = CornerRadius(2.dp.toPx()), size = size, style = Stroke(s))
                // Dual gauge wells
                drawRect(tint, Offset(w * 0.10f, h * 0.12f), Size(w * 0.38f, h * 0.24f))
                drawRect(tint, Offset(w * 0.52f, h * 0.12f), Size(w * 0.38f, h * 0.24f))
                drawRect(ink, Offset(w * 0.15f, h * 0.28f), Size(w * 0.28f, h * 0.04f))
                drawRect(ink, Offset(w * 0.57f, h * 0.28f), Size(w * 0.20f, h * 0.04f))
                // 5-key rocker strip
                repeat(5) { i ->
                    val x = w * (0.10f + i * 0.165f)
                    drawRect(if (i == 1) ink else tint, Offset(x, h * 0.44f), Size(w * 0.14f, h * 0.22f))
                    drawRect(if (i == 1) accent else ink, Offset(x + 1f, h * 0.44f), Size(w * 0.12f, h * 0.05f))
                }
                // Floating inset dock
                drawRoundRect(tint, Offset(w * 0.12f, h * 0.78f), Size(w * 0.76f, h * 0.15f), CornerRadius(2.dp.toPx()))
                drawRoundRect(ink, Offset(w * 0.12f, h * 0.78f), Size(w * 0.76f, h * 0.15f), CornerRadius(2.dp.toPx()), style = Stroke(s))
                drawRect(accent, Offset(w * 0.18f, h * 0.78f), Size(w * 0.18f, h * 0.04f))
            }
        }
    }
}

@Composable
private fun <T> SegmentedChoiceBar(
    options: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit
) {
    val wb = WaybillTheme.colors
    val style = LocalInterfaceStyle.current
    val haptic = LocalHapticFeedback.current
    val hapticEnabled = LocalHapticEnabled.current
    val shape = when (style) {
        AppInterfaceStyle.MATERIAL3 -> CircleShape
        AppInterfaceStyle.DECK -> RoundedCornerShape(4.dp)
        AppInterfaceStyle.WAYBILL -> RectangleShape
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(if (style == AppInterfaceStyle.MATERIAL3) MaterialTheme.colorScheme.surfaceContainerHigh else wb.paper)
            .then(
                if (style != AppInterfaceStyle.MATERIAL3) Modifier.border(1.dp, wb.ink, shape) else Modifier
            )
            .padding(if (style == AppInterfaceStyle.MATERIAL3) 4.dp else 0.dp)
            .selectableGroup()
    ) {
        options.forEach { (value, label) ->
            val active = value == selected
            Box(
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = 48.dp)
                    .clip(shape)
                    .background(
                        when {
                            active && style == AppInterfaceStyle.MATERIAL3 -> MaterialTheme.colorScheme.surface
                            active -> wb.ink
                            else -> Color.Transparent
                        }
                    )
                    .selectable(
                        selected = active,
                        role = Role.RadioButton,
                        onClick = {
                            haptic.performIf(hapticEnabled, HapticFeedbackType.LongPress)
                            onSelect(value)
                        }
                    )
                    .padding(horizontal = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (style == AppInterfaceStyle.MATERIAL3) label else label.uppercase(),
                    style = MaterialTheme.typography.labelLarge,
                    color = when {
                        active && style == AppInterfaceStyle.MATERIAL3 -> MaterialTheme.colorScheme.onSurface
                        active -> wb.paper
                        else -> wb.muted
                    },
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun EditionSwatchTile(
    edition: AppAppearance,
    swatchPaper: Color,
    swatchInk: Color,
    swatchPrimary: Color,
    swatchSecondary: Color,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val wb = WaybillTheme.colors
    val style = LocalInterfaceStyle.current
    val haptic = LocalHapticFeedback.current
    val hapticEnabled = LocalHapticEnabled.current
    val shape = when (style) {
        AppInterfaceStyle.MATERIAL3 -> RoundedCornerShape(16.dp)
        AppInterfaceStyle.DECK -> RoundedCornerShape(4.dp)
        AppInterfaceStyle.WAYBILL -> RectangleShape
    }
    val bg = when {
        selected -> wb.ink
        style == AppInterfaceStyle.MATERIAL3 -> MaterialTheme.colorScheme.surfaceContainerLow
        style == AppInterfaceStyle.DECK -> wb.paperTint
        else -> wb.paper
    }
    val fg = when {
        !enabled -> wb.muted
        selected -> wb.paper
        else -> wb.ink
    }

    Row(
        modifier = modifier
            .defaultMinSize(minHeight = 56.dp)
            .clip(shape)
            .background(bg)
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) wb.ink else wb.hairline,
                shape = shape
            )
            .selectable(
                selected = selected,
                enabled = enabled,
                role = Role.RadioButton,
                onClick = {
                    haptic.performIf(hapticEnabled, HapticFeedbackType.LongPress)
                    onClick()
                }
            )
            .padding(horizontal = 10.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Column(
            modifier = Modifier
                .size(24.dp)
                .border(1.dp, if (selected) wb.paper else swatchInk)
        ) {
            Box(Modifier.fillMaxWidth().weight(1.25f).background(swatchPaper))
            Row(Modifier.fillMaxWidth().weight(1f)) {
                Box(Modifier.weight(1f).fillMaxHeight().background(swatchPrimary))
                Box(Modifier.weight(1f).fillMaxHeight().background(swatchSecondary))
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = if (style == AppInterfaceStyle.MATERIAL3) edition.label else edition.label.uppercase(),
                style = MaterialTheme.typography.titleSmall,
                color = fg,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (selected) {
                Text(
                    text = if (style == AppInterfaceStyle.MATERIAL3) "Active" else "ACTIVE",
                    style = WaybillLabelStyle.copy(fontSize = 10.sp),
                    color = wb.paper.copy(alpha = 0.8f),
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun SettingsSwitchRow(
    title: String,
    description: String,
    checked: Boolean,
    enabled: Boolean,
    onToggle: (Boolean) -> Unit
) {
    val wb = WaybillTheme.colors
    val style = LocalInterfaceStyle.current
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
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(
                text = if (style == AppInterfaceStyle.MATERIAL3) title else title.uppercase(),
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
        if (style == AppInterfaceStyle.MATERIAL3) {
            Switch(
                checked = checked,
                enabled = enabled,
                onCheckedChange = null,
                colors = SwitchDefaults.colors(
                    checkedTrackColor = if (focusMode) wb.ink else wb.red,
                    checkedThumbColor = if (focusMode) wb.paper else wb.onRed
                )
            )
        } else {
            WaybillSwitch(
                checked = checked,
                enabled = enabled,
                checkedTrackColor = if (focusMode) wb.ink else wb.red,
                checkedThumbColor = if (focusMode) wb.paper else wb.onRed,
                onCheckedChange = null
            )
        }
    }
}

@Composable
private fun SettingsMetaRow(
    label: String,
    value: String,
    onClick: (() -> Unit)? = null
) {
    val wb = WaybillTheme.colors
    val style = LocalInterfaceStyle.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 52.dp)
            .then(
                if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick) else Modifier
            )
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = if (style == AppInterfaceStyle.MATERIAL3) label else label.uppercase(),
            style = if (style == AppInterfaceStyle.MATERIAL3) MaterialTheme.typography.bodyMedium else WaybillLabelStyle,
            color = wb.muted,
            modifier = Modifier.weight(1f).padding(end = 12.dp)
        )
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = if (style == AppInterfaceStyle.MATERIAL3) value else value.uppercase(),
                style = WaybillLabelStyle.copy(fontWeight = FontWeight.Bold),
                color = if (onClick != null) wb.blue else wb.ink,
                maxLines = 1
            )
            if (onClick != null) {
                UiVectorIcon(
                    icon = UiIcon.CHEVRON_RIGHT,
                    color = wb.blue,
                    modifier = Modifier.size(16.dp),
                    squareCaps = style != AppInterfaceStyle.MATERIAL3
                )
            }
        }
    }
}

@Composable
private fun ResponsiveButtonPair(
    primary: @Composable (Modifier) -> Unit,
    secondary: @Composable (Modifier) -> Unit
) {
    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        if (maxWidth >= 280.dp) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                primary(Modifier.weight(1f))
                secondary(Modifier.weight(1f))
            }
        } else {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                primary(Modifier.fillMaxWidth())
                secondary(Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
private fun StyledFilledButton(
    label: String,
    containerColor: Color,
    contentColor: Color,
    shape: androidx.compose.ui.graphics.Shape,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val hapticEnabled = LocalHapticEnabled.current
    Button(
        onClick = {
            haptic.performIf(hapticEnabled, HapticFeedbackType.LongPress)
            onClick()
        },
        shape = shape,
        elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp, 0.dp, 0.dp),
        colors = ButtonDefaults.buttonColors(containerColor = containerColor, contentColor = contentColor),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
        modifier = modifier.defaultMinSize(minHeight = 48.dp)
    ) {
        Text(text = label, style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun StyledOutlinedButton(
    label: String,
    shape: androidx.compose.ui.graphics.Shape,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val wb = WaybillTheme.colors
    val haptic = LocalHapticFeedback.current
    val hapticEnabled = LocalHapticEnabled.current
    OutlinedButton(
        onClick = {
            haptic.performIf(hapticEnabled, HapticFeedbackType.LongPress)
            onClick()
        },
        enabled = enabled,
        shape = shape,
        border = BorderStroke(1.dp, if (enabled) wb.ink else wb.hairline),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = Color.Transparent,
            contentColor = wb.ink,
            disabledContentColor = wb.muted
        ),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
        modifier = modifier.defaultMinSize(minHeight = 48.dp)
    ) {
        Text(text = label, style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun summarizeOta(otaState: OtaUiState, version: String): Triple<String, String, Color> {
    val wb = WaybillTheme.colors
    val focusMode = LocalFocusMode.current
    val accent = if (focusMode) wb.ink else wb.blue
    return when (otaState) {
        is OtaUiState.Idle -> Triple("v$version · Tap to check GitHub", "READY", wb.muted)
        is OtaUiState.Checking -> Triple("Checking GitHub Releases...", "CHECKING", wb.amber)
        is OtaUiState.UpToDate -> Triple("v${otaState.currentVersion} is up to date", "CURRENT", wb.green)
        is OtaUiState.UpdateAvailable -> Triple("New release v${otaState.release.version} available", "NEW", accent)
        is OtaUiState.Downloading -> Triple("Downloading v${otaState.release.version}...", "LOADING", accent)
        is OtaUiState.Verifying -> Triple("Verifying v${otaState.release.version}...", "VERIFY", wb.amber)
        is OtaUiState.ReadyToInstall -> Triple("v${otaState.release.version} ready to install", "READY", wb.green)
        is OtaUiState.Error -> Triple(otaState.message, "ERROR", wb.error)
    }
}

@Composable
private fun appVersion(): String {
    val context = LocalContext.current
    return remember(context) { readAppVersionInfo(context).versionName }
}
