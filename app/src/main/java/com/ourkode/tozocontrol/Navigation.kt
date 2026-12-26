package com.ourkode.tozocontrol

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.ourkode.tozocontrol.data.AppAppearance
import com.ourkode.tozocontrol.data.AppInterfaceStyle
import com.ourkode.tozocontrol.data.AppSettings
import com.ourkode.tozocontrol.data.AppThemeMode
import com.ourkode.tozocontrol.data.OtaUiState
import com.ourkode.tozocontrol.data.ReleaseInfo
import com.ourkode.tozocontrol.theme.LocalFocusMode
import com.ourkode.tozocontrol.theme.LocalHapticEnabled
import com.ourkode.tozocontrol.theme.LocalInterfaceStyle
import com.ourkode.tozocontrol.theme.UiIcon
import com.ourkode.tozocontrol.theme.UiVectorIcon
import com.ourkode.tozocontrol.theme.WaybillLabelStyle
import com.ourkode.tozocontrol.theme.WaybillTheme
import com.ourkode.tozocontrol.theme.animateWaybillColor
import com.ourkode.tozocontrol.theme.performIf
import com.ourkode.tozocontrol.theme.rememberMotionEnabled
import com.ourkode.tozocontrol.ui.main.MainDestination
import com.ourkode.tozocontrol.ui.main.MainScreen
import com.ourkode.tozocontrol.ui.main.MainScreenViewModel
import com.ourkode.tozocontrol.ui.main.rememberMainScreenController
import com.ourkode.tozocontrol.ui.settings.SettingsAboutScreen
import com.ourkode.tozocontrol.ui.settings.SettingsAppearanceScreen
import com.ourkode.tozocontrol.ui.settings.SettingsBehaviorScreen
import com.ourkode.tozocontrol.ui.settings.SettingsDebugScreen
import com.ourkode.tozocontrol.ui.settings.SettingsScreen
import com.ourkode.tozocontrol.ui.settings.SettingsUpdatesScreen
import java.io.File

private data class TopDestination(
    val key: NavKey,
    val label: String,
    val m3Label: String,
    val deckLabel: String,
    val deckRailLabel: String,
    val icon: UiIcon
)

private val TOP_DESTINATIONS = listOf(
    TopDestination(Main, "CONTROLS", "Controls", "CONTROLS", "CTRL", UiIcon.CONTROLS),
    TopDestination(Equalizer, "EQUALIZER", "Equalizer", "EQ", "EQ", UiIcon.EQUALIZER),
    TopDestination(Settings, "SETTINGS", "Settings", "SETTINGS", "SET", UiIcon.SETTINGS)
)

private fun NavKey.isSettingsRoute(): Boolean = this == Settings ||
    this == SettingsAppearance ||
    this == SettingsBehavior ||
    this == SettingsUpdates ||
    this == SettingsDebug ||
    this == SettingsAbout

@Composable
fun MainNavigation(
    appSettings: AppSettings,
    otaState: OtaUiState = OtaUiState.Idle,
    onInterfaceStyleChange: (AppInterfaceStyle) -> Unit = {},
    onThemeModeChange: (AppThemeMode) -> Unit,
    onAppearanceChange: (AppAppearance) -> Unit = {},
    onDynamicColorChange: (Boolean) -> Unit = {},
    onAmoledChange: (Boolean) -> Unit,
    onHapticChange: (Boolean) -> Unit,
    onFocusModeChange: (Boolean) -> Unit,
    onSimulationChange: (Boolean) -> Unit,
    onCheckUpdate: () -> Unit = {},
    onDownloadUpdate: (ReleaseInfo) -> Unit = {},
    onCancelUpdate: () -> Unit = {},
    onInstallUpdate: (File) -> Unit = {},
    onDiscardUpdate: () -> Unit = {},
    onDismissUpdateResult: () -> Unit = {},
    canRequestPackageInstalls: () -> Boolean = { true },
    onOpenInstallPermission: () -> Unit = {},
    onOpenAppSettings: () -> Unit = {},
    onOpenReleasePage: (String) -> Unit = {}
) {
    val backStack = rememberNavBackStack(Main)
    val viewModel: MainScreenViewModel = viewModel()
    val controller = rememberMainScreenController(viewModel)
    val wb = WaybillTheme.colors
    val interfaceStyle = LocalInterfaceStyle.current

    LaunchedEffect(appSettings.debugSimulationEnabled) {
        viewModel.setSimulationEnabled(appSettings.debugSimulationEnabled)
    }

    fun navigateTop(key: NavKey) {
        if (backStack.lastOrNull() == key) return
        backStack.clear()
        backStack.add(Main)
        if (key != Main) {
            backStack.add(key)
        }
    }

    fun pushRoute(key: NavKey) {
        if (backStack.lastOrNull() != key) {
            backStack.add(key)
        }
    }

    fun navigateBack() {
        if (backStack.size > 1) {
            backStack.removeLastOrNull()
        } else if (backStack.lastOrNull() != Main) {
            navigateTop(Main)
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize().background(wb.paper)) {
        val useRail = maxWidth >= 600.dp
        val showTwoPane = maxWidth >= 840.dp
        val currentKey = backStack.lastOrNull() ?: Main
        val activeTopKey = if (currentKey.isSettingsRoute()) Settings else currentKey

        val navEntries = entryProvider {
            entry<Main> {
                MainScreen(
                    destination = MainDestination.CONTROLS,
                    showWorkspace = showTwoPane,
                    onNavigate = { navigateTop(it) },
                    modifier = Modifier.fillMaxSize(),
                    viewModel = viewModel,
                    controller = controller
                )
            }
            entry<Equalizer> {
                MainScreen(
                    destination = if (showTwoPane) MainDestination.CONTROLS else MainDestination.EQUALIZER,
                    showWorkspace = showTwoPane,
                    onNavigate = { navigateTop(it) },
                    modifier = Modifier.fillMaxSize(),
                    viewModel = viewModel,
                    controller = controller
                )
            }
            entry<Settings> {
                SettingsScreen(
                    settings = appSettings,
                    otaState = otaState,
                    onOpenSection = { pushRoute(it) },
                    modifier = Modifier.fillMaxSize()
                )
            }
            entry<SettingsAppearance> {
                SettingsAppearanceScreen(
                    settings = appSettings,
                    onInterfaceStyleChange = onInterfaceStyleChange,
                    onThemeModeChange = onThemeModeChange,
                    onAppearanceChange = onAppearanceChange,
                    onDynamicColorChange = onDynamicColorChange,
                    onAmoledChange = onAmoledChange,
                    onBack = { navigateBack() },
                    modifier = Modifier.fillMaxSize()
                )
            }
            entry<SettingsBehavior> {
                SettingsBehaviorScreen(
                    settings = appSettings,
                    onFocusModeChange = onFocusModeChange,
                    onHapticChange = onHapticChange,
                    onBack = { navigateBack() },
                    modifier = Modifier.fillMaxSize()
                )
            }
            entry<SettingsUpdates> {
                SettingsUpdatesScreen(
                    otaState = otaState,
                    onCheckUpdate = onCheckUpdate,
                    onDownloadUpdate = onDownloadUpdate,
                    onCancelUpdate = onCancelUpdate,
                    onInstallUpdate = onInstallUpdate,
                    onDiscardUpdate = onDiscardUpdate,
                    onDismissUpdateResult = onDismissUpdateResult,
                    canRequestPackageInstalls = canRequestPackageInstalls,
                    onOpenInstallPermission = onOpenInstallPermission,
                    onOpenAppSettings = onOpenAppSettings,
                    onOpenReleasePage = onOpenReleasePage,
                    onBack = { navigateBack() },
                    modifier = Modifier.fillMaxSize()
                )
            }
            entry<SettingsDebug> {
                SettingsDebugScreen(
                    settings = appSettings,
                    onSimulationChange = onSimulationChange,
                    onBack = { navigateBack() },
                    modifier = Modifier.fillMaxSize()
                )
            }
            entry<SettingsAbout> {
                SettingsAboutScreen(
                    onBack = { navigateBack() },
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        if (useRail) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .background(wb.paper)
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .displayCutoutPadding()
            ) {
                when (interfaceStyle) {
                    AppInterfaceStyle.MATERIAL3 -> Material3Rail(
                        currentKey = activeTopKey,
                        onSelect = { navigateTop(it) }
                    )
                    AppInterfaceStyle.DECK -> DeckRail(
                        currentKey = activeTopKey,
                        onSelect = { navigateTop(it) }
                    )
                    AppInterfaceStyle.WAYBILL -> {
                        WaybillRail(
                            currentKey = activeTopKey,
                            onSelect = { navigateTop(it) }
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .width(1.dp)
                                .background(wb.ink)
                        )
                    }
                }
                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    NavDisplay(
                        backStack = backStack,
                        onBack = { navigateBack() },
                        entryProvider = navEntries
                    )
                }
            }
        } else if (interfaceStyle == AppInterfaceStyle.DECK) {
            // Floating inset machined dock overlays the padded content bottom
            Box(modifier = Modifier.fillMaxSize().background(wb.paper)) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                ) {
                    NavDisplay(
                        backStack = backStack,
                        onBack = { navigateBack() },
                        entryProvider = navEntries
                    )
                }
                DeckFloatingDock(
                    currentKey = activeTopKey,
                    onSelect = { navigateTop(it) },
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                )
            }
        } else {
            Column(modifier = Modifier.fillMaxSize().background(wb.paper)) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .statusBarsPadding()
                ) {
                    NavDisplay(
                        backStack = backStack,
                        onBack = { navigateBack() },
                        entryProvider = navEntries
                    )
                }
                when (interfaceStyle) {
                    AppInterfaceStyle.MATERIAL3 -> Material3BottomBar(
                        currentKey = activeTopKey,
                        onSelect = { navigateTop(it) }
                    )
                    else -> WaybillBottomBar(
                        currentKey = activeTopKey,
                        onSelect = { navigateTop(it) }
                    )
                }
            }
        }
    }
}

// ============================================================
// Style 1: Dispatch Waybill Navigation Shell
// ============================================================

@Composable
private fun WaybillBottomBar(
    currentKey: NavKey,
    onSelect: (NavKey) -> Unit
) {
    val wb = WaybillTheme.colors
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(wb.paper)
    ) {
        HorizontalDivider(color = wb.ink, thickness = 2.dp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .height(IntrinsicSize.Min)
                .selectableGroup()
        ) {
            TOP_DESTINATIONS.forEach { destination ->
                WaybillNavCell(
                    destination = destination,
                    isSelected = currentKey == destination.key,
                    horizontal = true,
                    onClick = { onSelect(destination.key) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun WaybillRail(
    currentKey: NavKey,
    onSelect: (NavKey) -> Unit
) {
    val wb = WaybillTheme.colors
    Column(
        modifier = Modifier
            .width(92.dp)
            .fillMaxHeight()
            .background(wb.paper)
            .padding(top = 12.dp)
            .selectableGroup()
    ) {
        TOP_DESTINATIONS.forEach { destination ->
            WaybillNavCell(
                destination = destination,
                isSelected = currentKey == destination.key,
                horizontal = false,
                onClick = { onSelect(destination.key) },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun WaybillNavCell(
    destination: TopDestination,
    isSelected: Boolean,
    horizontal: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val wb = WaybillTheme.colors
    val haptic = LocalHapticFeedback.current
    val hapticEnabled = LocalHapticEnabled.current
    val motionEnabled = rememberMotionEnabled()
    val fg by animateWaybillColor(
        targetValue = if (isSelected) wb.paper else wb.muted,
        motionEnabled = motionEnabled,
        durationMillis = 150,
        label = "navFg"
    )
    val bg by animateWaybillColor(
        targetValue = if (isSelected) wb.ink else wb.paper,
        motionEnabled = motionEnabled,
        durationMillis = 150,
        label = "navBg"
    )

    Column(
        modifier = modifier
            .then(if (horizontal) Modifier.fillMaxHeight() else Modifier)
            .defaultMinSize(minHeight = 64.dp)
            .background(bg)
            .selectable(
                selected = isSelected,
                role = Role.Tab,
                onClick = {
                    haptic.performIf(hapticEnabled, HapticFeedbackType.LongPress)
                    onClick()
                }
            )
            .semantics {
                contentDescription = "${destination.m3Label} screen"
            }
            .padding(horizontal = 6.dp, vertical = 9.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        UiVectorIcon(
            icon = destination.icon,
            color = fg,
            squareCaps = true,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.height(5.dp))
        Text(
            text = destination.label,
            style = WaybillLabelStyle.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                letterSpacing = 0.5.sp
            ),
            color = fg,
            maxLines = 1
        )
    }
}

// ============================================================
// Style 2: Material 3 Navigation Shell (pill indicator)
// ============================================================

@Composable
private fun Material3BottomBar(
    currentKey: NavKey,
    onSelect: (NavKey) -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val hapticEnabled = LocalHapticEnabled.current
    val focusMode = LocalFocusMode.current
    val scheme = MaterialTheme.colorScheme
    val itemColors = NavigationBarItemDefaults.colors(
        selectedIconColor = if (focusMode) scheme.onBackground else scheme.onSecondaryContainer,
        selectedTextColor = if (focusMode) scheme.onBackground else scheme.onSurface,
        indicatorColor = if (focusMode) scheme.surfaceContainerHighest else scheme.secondaryContainer,
        unselectedIconColor = scheme.onSurfaceVariant,
        unselectedTextColor = scheme.onSurfaceVariant
    )
    NavigationBar(containerColor = scheme.surfaceContainer) {
        TOP_DESTINATIONS.forEach { dest ->
            val selected = currentKey == dest.key
            NavigationBarItem(
                selected = selected,
                onClick = {
                    haptic.performIf(hapticEnabled, HapticFeedbackType.LongPress)
                    onSelect(dest.key)
                },
                colors = itemColors,
                icon = {
                    UiVectorIcon(
                        icon = dest.icon,
                        color = if (selected) itemColors.selectedIconColor else itemColors.unselectedIconColor,
                        squareCaps = false,
                        modifier = Modifier.size(22.dp)
                    )
                },
                label = {
                    Text(
                        text = dest.m3Label,
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1
                    )
                }
            )
        }
    }
}

@Composable
private fun Material3Rail(
    currentKey: NavKey,
    onSelect: (NavKey) -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val hapticEnabled = LocalHapticEnabled.current
    val focusMode = LocalFocusMode.current
    val scheme = MaterialTheme.colorScheme
    val itemColors = NavigationRailItemDefaults.colors(
        selectedIconColor = if (focusMode) scheme.onBackground else scheme.onSecondaryContainer,
        selectedTextColor = if (focusMode) scheme.onBackground else scheme.onSurface,
        indicatorColor = if (focusMode) scheme.surfaceContainerHighest else scheme.secondaryContainer,
        unselectedIconColor = scheme.onSurfaceVariant,
        unselectedTextColor = scheme.onSurfaceVariant
    )
    NavigationRail(containerColor = scheme.surfaceContainer) {
        Spacer(modifier = Modifier.height(12.dp))
        TOP_DESTINATIONS.forEach { dest ->
            val selected = currentKey == dest.key
            NavigationRailItem(
                selected = selected,
                onClick = {
                    haptic.performIf(hapticEnabled, HapticFeedbackType.LongPress)
                    onSelect(dest.key)
                },
                colors = itemColors,
                icon = {
                    UiVectorIcon(
                        icon = dest.icon,
                        color = if (selected) itemColors.selectedIconColor else itemColors.unselectedIconColor,
                        squareCaps = false,
                        modifier = Modifier.size(22.dp)
                    )
                },
                label = {
                    Text(
                        text = dest.m3Label,
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1
                    )
                }
            )
        }
    }
}

// ============================================================
// Style 3: Studio Deck Floating Dock & Slim Rail
// ============================================================

@Composable
private fun DeckFloatingDock(
    currentKey: NavKey,
    onSelect: (NavKey) -> Unit,
    modifier: Modifier = Modifier
) {
    val wb = WaybillTheme.colors
    val focusMode = LocalFocusMode.current
    val haptic = LocalHapticFeedback.current
    val hapticEnabled = LocalHapticEnabled.current
    val dockShape = RoundedCornerShape(6.dp)
    val accent = if (focusMode) wb.ink else wb.red

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(dockShape)
            .background(wb.paperTint)
            .border(1.dp, wb.ink, dockShape)
            .padding(4.dp)
            .selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        TOP_DESTINATIONS.forEach { dest ->
            val selected = currentKey == dest.key
            Column(
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = 56.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(if (selected) wb.ink else wb.paperTint)
                    .selectable(
                        selected = selected,
                        role = Role.Tab,
                        onClick = {
                            haptic.performIf(hapticEnabled, HapticFeedbackType.LongPress)
                            onSelect(dest.key)
                        }
                    )
                    .semantics { contentDescription = "${dest.m3Label} deck" },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.5f)
                        .height(3.dp)
                        .background(if (selected) accent else wb.paperTint)
                )
                Spacer(modifier = Modifier.height(5.dp))
                UiVectorIcon(
                    icon = dest.icon,
                    color = if (selected) wb.paper else wb.muted,
                    squareCaps = true,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = dest.deckLabel,
                    style = WaybillLabelStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.4.sp),
                    color = if (selected) wb.paper else wb.muted,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun DeckRail(
    currentKey: NavKey,
    onSelect: (NavKey) -> Unit
) {
    val wb = WaybillTheme.colors
    val focusMode = LocalFocusMode.current
    val haptic = LocalHapticFeedback.current
    val hapticEnabled = LocalHapticEnabled.current
    val accent = if (focusMode) wb.ink else wb.red

    Column(
        modifier = Modifier
            .width(84.dp)
            .fillMaxHeight()
            .background(wb.paperTint)
            .padding(6.dp)
            .selectableGroup(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        TOP_DESTINATIONS.forEach { dest ->
            val selected = currentKey == dest.key
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 64.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(if (selected) wb.ink else wb.paper)
                    .border(1.dp, if (selected) accent else wb.hairline, RoundedCornerShape(4.dp))
                    .selectable(
                        selected = selected,
                        role = Role.Tab,
                        onClick = {
                            haptic.performIf(hapticEnabled, HapticFeedbackType.LongPress)
                            onSelect(dest.key)
                        }
                    ),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                UiVectorIcon(
                    icon = dest.icon,
                    color = if (selected) wb.paper else wb.muted,
                    squareCaps = true,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = dest.deckRailLabel,
                    style = WaybillLabelStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.4.sp),
                    color = if (selected) wb.paper else wb.muted,
                    maxLines = 1
                )
            }
        }
    }
}
