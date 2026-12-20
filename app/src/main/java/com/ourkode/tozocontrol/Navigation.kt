package com.ourkode.tozocontrol

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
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
import com.ourkode.tozocontrol.data.AppSettings
import com.ourkode.tozocontrol.data.AppThemeMode
import com.ourkode.tozocontrol.theme.LocalHapticEnabled
import com.ourkode.tozocontrol.theme.WaybillLabelStyle
import com.ourkode.tozocontrol.theme.WaybillTheme
import com.ourkode.tozocontrol.theme.animateWaybillColor
import com.ourkode.tozocontrol.theme.performIf
import com.ourkode.tozocontrol.theme.rememberMotionEnabled
import com.ourkode.tozocontrol.ui.main.MainDestination
import com.ourkode.tozocontrol.ui.main.MainScreen
import com.ourkode.tozocontrol.ui.main.MainScreenViewModel
import com.ourkode.tozocontrol.ui.main.rememberMainScreenController
import com.ourkode.tozocontrol.ui.settings.SettingsScreen

private enum class WaybillNavIcon {
    CONTROLS,
    EQUALIZER,
    SETTINGS
}

private data class TopDestination(
    val key: NavKey,
    val label: String,
    val icon: WaybillNavIcon
)

private val TOP_DESTINATIONS = listOf(
    TopDestination(Main, "CONTROLS", WaybillNavIcon.CONTROLS),
    TopDestination(Equalizer, "EQUALIZER", WaybillNavIcon.EQUALIZER),
    TopDestination(Settings, "SETTINGS", WaybillNavIcon.SETTINGS)
)

@Composable
fun MainNavigation(
    appSettings: AppSettings,
    onThemeModeChange: (AppThemeMode) -> Unit,
    onAmoledChange: (Boolean) -> Unit,
    onHapticChange: (Boolean) -> Unit,
    onFocusModeChange: (Boolean) -> Unit,
    onSimulationChange: (Boolean) -> Unit
) {
    val backStack = rememberNavBackStack(Main)
    val viewModel: MainScreenViewModel = viewModel()
    val controller = rememberMainScreenController(viewModel)
    val wb = WaybillTheme.colors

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

    fun navigateBack() {
        if (backStack.size > 1) {
            backStack.removeLastOrNull()
        } else if (backStack.lastOrNull() != Main) {
            navigateTop(Main)
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize().background(wb.paper)) {
        // Rail needs 600dp; the side-by-side workspace only gets enough room for
        // both panes at expanded width (840dp) without clipping controls.
        val useRail = maxWidth >= 600.dp
        val showTwoPane = maxWidth >= 840.dp
        val currentKey = backStack.lastOrNull() ?: Main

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
                    currentThemeMode = appSettings.themeMode,
                    isAmoledEnabled = appSettings.amoledEnabled,
                    isHapticEnabled = appSettings.hapticEnabled,
                    isFocusModeEnabled = appSettings.focusModeEnabled,
                    isSimulationEnabled = appSettings.debugSimulationEnabled,
                    onThemeModeChange = onThemeModeChange,
                    onAmoledChange = onAmoledChange,
                    onHapticChange = onHapticChange,
                    onFocusModeChange = onFocusModeChange,
                    onSimulationChange = onSimulationChange,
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
                WaybillRail(
                    currentKey = currentKey,
                    onSelect = { navigateTop(it) }
                )
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .width(1.dp)
                        .background(wb.ink)
                )
                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    NavDisplay(
                        backStack = backStack,
                        onBack = { navigateBack() },
                        entryProvider = navEntries
                    )
                }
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
                WaybillBottomBar(
                    currentKey = currentKey,
                    onSelect = { navigateTop(it) }
                )
            }
        }
    }
}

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
                .height(androidx.compose.foundation.layout.IntrinsicSize.Min)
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
                contentDescription = "${destination.label.lowercase().replaceFirstChar { it.uppercase() }} screen"
            }
            .padding(horizontal = 6.dp, vertical = 9.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        WaybillNavIcon(
            type = destination.icon,
            color = fg,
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

@Composable
private fun WaybillNavIcon(
    type: WaybillNavIcon,
    color: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val stroke = 1.8.dp.toPx()
        when (type) {
            WaybillNavIcon.CONTROLS -> {
                // Three hard-edged fader rails with square outlined knobs on one 20dp grid.
                val w = size.width
                val h = size.height
                val ys = listOf(h * 0.22f, h * 0.5f, h * 0.78f)
                val knobs = listOf(w * 0.34f, w * 0.68f, w * 0.44f)
                val knobSize = 6.dp.toPx()
                ys.forEachIndexed { index, y ->
                    val kx = knobs[index]
                    val gap = knobSize / 2f
                    drawLine(
                        color = color,
                        start = Offset(w * 0.08f, y),
                        end = Offset((kx - gap).coerceAtLeast(w * 0.08f), y),
                        strokeWidth = stroke,
                        cap = StrokeCap.Square
                    )
                    drawLine(
                        color = color,
                        start = Offset((kx + gap).coerceAtMost(w * 0.92f), y),
                        end = Offset(w * 0.92f, y),
                        strokeWidth = stroke,
                        cap = StrokeCap.Square
                    )
                    drawRect(
                        color = color,
                        topLeft = Offset(kx - gap, y - gap),
                        size = Size(knobSize, knobSize),
                        style = Stroke(width = stroke)
                    )
                }
            }
            WaybillNavIcon.EQUALIZER -> {
                // Five squared fader bars drawn as equal-weight strokes.
                val w = size.width
                val h = size.height
                val xs = listOf(0.14f, 0.32f, 0.5f, 0.68f, 0.86f)
                val tops = listOf(0.42f, 0.18f, 0.52f, 0.32f, 0.46f)
                val bottom = h * 0.86f
                val barStroke = 2.4.dp.toPx()
                for (i in xs.indices) {
                    drawLine(
                        color = color,
                        start = Offset(w * xs[i], h * tops[i]),
                        end = Offset(w * xs[i], bottom),
                        strokeWidth = barStroke,
                        cap = StrokeCap.Square
                    )
                }
                drawLine(
                    color = color,
                    start = Offset(w * 0.08f, bottom),
                    end = Offset(w * 0.92f, bottom),
                    strokeWidth = stroke,
                    cap = StrokeCap.Square
                )
            }
            WaybillNavIcon.SETTINGS -> {
                // Squared cog: outlined body, four square teeth, outlined hub.
                val w = size.width
                val h = size.height
                val body = w * 0.62f
                val left = (w - body) / 2f
                val top = (h - body) / 2f
                drawRect(
                    color = color,
                    topLeft = Offset(left, top),
                    size = Size(body, body),
                    style = Stroke(width = stroke)
                )
                val tooth = 3.2.dp.toPx()
                val toothOffset = tooth / 2f
                val cx = w / 2f
                val cy = h / 2f
                drawRect(color, Offset(cx - toothOffset, top - toothOffset), Size(tooth, tooth))
                drawRect(color, Offset(cx - toothOffset, top + body - toothOffset), Size(tooth, tooth))
                drawRect(color, Offset(left - toothOffset, cy - toothOffset), Size(tooth, tooth))
                drawRect(color, Offset(left + body - toothOffset, cy - toothOffset), Size(tooth, tooth))
                val hub = 5.5.dp.toPx()
                drawRect(
                    color = color,
                    topLeft = Offset(cx - hub / 2f, cy - hub / 2f),
                    size = Size(hub, hub),
                    style = Stroke(width = stroke)
                )
            }
        }
    }
}
