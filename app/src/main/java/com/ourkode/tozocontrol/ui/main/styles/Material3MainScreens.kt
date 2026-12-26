package com.ourkode.tozocontrol.ui.main.styles

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation3.runtime.NavKey
import com.ourkode.tozocontrol.Equalizer
import com.ourkode.tozocontrol.data.NoiseMode
import com.ourkode.tozocontrol.theme.LocalFocusMode
import com.ourkode.tozocontrol.theme.LocalHapticEnabled
import com.ourkode.tozocontrol.theme.UiIcon
import com.ourkode.tozocontrol.theme.UiVectorIcon
import com.ourkode.tozocontrol.theme.WaybillTheme
import com.ourkode.tozocontrol.theme.performIf
import com.ourkode.tozocontrol.ui.main.ControlsCallbacks
import com.ourkode.tozocontrol.ui.main.ControlsUiState
import com.ourkode.tozocontrol.ui.main.EqCallbacks
import com.ourkode.tozocontrol.ui.main.EqUiState
import com.ourkode.tozocontrol.ui.main.FREQ_LABELS
import com.ourkode.tozocontrol.ui.main.MainDestination
import com.ourkode.tozocontrol.ui.main.MainScreenController
import com.ourkode.tozocontrol.ui.main.PRESET_NAMES
import com.ourkode.tozocontrol.ui.main.SHARED_NOISE_MODES
import com.ourkode.tozocontrol.ui.main.SharedResetDspDialog
import com.ourkode.tozocontrol.ui.main.SharedTouchActionPickerDialog
import com.ourkode.tozocontrol.ui.main.SharedTouchEditTarget
import com.ourkode.tozocontrol.ui.main.formatSharedDb
import com.ourkode.tozocontrol.ui.main.rememberControlsState
import com.ourkode.tozocontrol.ui.main.rememberEqState
import com.ourkode.tozocontrol.ui.main.touchRowsFor
import kotlin.math.roundToInt

@Composable
fun Material3MainHost(
    controller: MainScreenController,
    destination: MainDestination,
    showWorkspace: Boolean,
    onNavigate: (NavKey) -> Unit,
    modifier: Modifier = Modifier
) {
    val (controlsState, controlsCallbacks) = rememberControlsState(
        controller = controller,
        onOpenEqualizer = { onNavigate(Equalizer) }
    )
    val (eqState, eqCallbacks) = rememberEqState(controller)
    val scheme = MaterialTheme.colorScheme

    when {
        showWorkspace -> {
            Row(
                modifier = modifier
                    .fillMaxSize()
                    .background(scheme.background)
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState())
                        .padding(vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    M3ControlsContent(
                        state = controlsState,
                        callbacks = controlsCallbacks,
                        showEqSummary = false
                    )
                }
                Column(
                    modifier = Modifier
                        .weight(1.1f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState())
                        .padding(vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    M3TopTitle(title = "Equalizer", subtitle = eqState.activePreset)
                    M3EqualizerContent(state = eqState, callbacks = eqCallbacks)
                }
            }
        }
        destination == MainDestination.EQUALIZER -> {
            Column(
                modifier = modifier
                    .fillMaxSize()
                    .background(scheme.background)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                M3TopTitle(title = "Equalizer", subtitle = eqState.activePreset)
                M3EqualizerContent(state = eqState, callbacks = eqCallbacks)
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
        else -> {
            Column(
                modifier = modifier
                    .fillMaxSize()
                    .background(scheme.background)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                M3ControlsContent(
                    state = controlsState,
                    callbacks = controlsCallbacks,
                    showEqSummary = true
                )
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun M3TopTitle(title: String, subtitle: String) {
    val focusMode = LocalFocusMode.current
    val scheme = MaterialTheme.colorScheme
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = title,
            style = MaterialTheme.typography.displayLarge,
            color = scheme.onBackground
        )
        if (!focusMode) {
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = scheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun M3ControlsContent(
    state: ControlsUiState,
    callbacks: ControlsCallbacks,
    showEqSummary: Boolean
) {
    val scheme = MaterialTheme.colorScheme
    val wb = WaybillTheme.colors
    val focusMode = LocalFocusMode.current
    val haptic = LocalHapticFeedback.current
    val hapticEnabled = LocalHapticEnabled.current
    var showResetConfirm by remember { mutableStateOf(false) }

    // Hero Device Card
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        color = if (focusMode) scheme.surfaceContainerLow else scheme.surfaceContainerHigh
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                    Text(
                        text = state.deviceName,
                        style = MaterialTheme.typography.headlineMedium,
                        color = scheme.onSurface
                    )
                    val meta = when {
                        state.isConnected && state.firmwareVersion.isNotBlank() && state.firmwareVersion != "--" ->
                            "FW ${state.firmwareVersion}"
                        state.isConnecting -> "Searching for earbuds..."
                        !state.isBtActive -> "Bluetooth is turned off"
                        else -> "Not connected"
                    }
                    Text(
                        text = meta,
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant
                    )
                }

                val statusLabel = when {
                    state.isConnected -> "Connected"
                    state.isConnecting -> "Linking"
                    !state.isBtActive -> "BT Off"
                    else -> "Offline"
                }
                val statusColor = when {
                    state.isConnected -> wb.green
                    state.isConnecting -> wb.amber
                    !state.isBtActive -> wb.error
                    else -> wb.offline
                }
                Surface(
                    shape = CircleShape,
                    color = scheme.surfaceContainerHighest
                ) {
                    Text(
                        text = statusLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = statusColor,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            // Twin prominent L/R battery cards stay visible in both normal and Focus Mode
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                M3BatteryCard(
                    code = "L",
                    side = "Left",
                    percent = state.batteryLeft,
                    isConnected = state.isConnected,
                    modifier = Modifier.weight(1f)
                )
                M3BatteryCard(
                    code = "R",
                    side = "Right",
                    percent = state.batteryRight,
                    isConnected = state.isConnected,
                    modifier = Modifier.weight(1f)
                )
            }

            val actionLabel = when {
                !state.isBtActive -> "Open Bluetooth Settings"
                state.isConnected -> "Disconnect"
                state.isConnecting -> "Cancel Linking"
                else -> "Connect Earbuds"
            }
            if (state.isConnected || state.isConnecting) {
                FilledTonalButton(
                    onClick = {
                        haptic.performIf(hapticEnabled, HapticFeedbackType.LongPress)
                        callbacks.onConnectAction()
                    },
                    shape = CircleShape,
                    modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp)
                ) {
                    Text(actionLabel, style = MaterialTheme.typography.labelLarge)
                }
            } else {
                Button(
                    onClick = {
                        haptic.performIf(hapticEnabled, HapticFeedbackType.LongPress)
                        callbacks.onConnectAction()
                    },
                    shape = CircleShape,
                    modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp)
                ) {
                    Text(actionLabel, style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }

    // Asymmetric 2+3 Noise Control Cards
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .selectableGroup(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = "Noise control",
            style = MaterialTheme.typography.titleMedium,
            color = scheme.onBackground,
            modifier = Modifier.padding(horizontal = 4.dp)
        )
        val anc = SHARED_NOISE_MODES.first { it.mode == NoiseMode.ANC }
        val pass = SHARED_NOISE_MODES.first { it.mode == NoiseMode.TRANSPARENCY }
        val secondary = SHARED_NOISE_MODES.filter {
            it.mode != NoiseMode.ANC && it.mode != NoiseMode.TRANSPARENCY
        }
        val noiseEnabled = state.isConnected && !state.isNoisePending

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            M3NoiseHeroCard(
                icon = anc.icon,
                title = anc.fullName,
                subtitle = if (focusMode) null else anc.description,
                selected = state.isConnected && state.currentNoiseMode == anc.mode,
                enabled = noiseEnabled,
                onClick = { callbacks.onSelectNoiseMode(anc.mode) },
                modifier = Modifier.weight(1f).fillMaxHeight()
            )
            M3NoiseHeroCard(
                icon = pass.icon,
                title = pass.fullName,
                subtitle = if (focusMode) null else pass.description,
                selected = state.isConnected && state.currentNoiseMode == pass.mode,
                enabled = noiseEnabled,
                onClick = { callbacks.onSelectNoiseMode(pass.mode) },
                modifier = Modifier.weight(1f).fillMaxHeight()
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            secondary.forEach { item ->
                M3NoiseCompactCard(
                    icon = item.icon,
                    title = item.fullName,
                    selected = state.isConnected && state.currentNoiseMode == item.mode,
                    enabled = noiseEnabled,
                    onClick = { callbacks.onSelectNoiseMode(item.mode) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }

    // Game Mode Rounded Card
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = scheme.surfaceContainerLow
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f).padding(end = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = if (state.isGameMode && state.isConnected && !focusMode) {
                        wb.red
                    } else {
                        scheme.surfaceContainerHigh
                    },
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        UiVectorIcon(
                            icon = UiIcon.GAME,
                            color = if (state.isGameMode && state.isConnected && !focusMode) {
                                wb.onRed
                            } else {
                                scheme.onSurface
                            },
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Column {
                    Text(
                        text = "Game Mode",
                        style = MaterialTheme.typography.titleMedium,
                        color = if (state.isConnected) scheme.onSurface else scheme.onSurfaceVariant
                    )
                    if (!focusMode) {
                        Text(
                            text = if (state.isGameModePending) "Updating..." else "45 ms low-latency buffer",
                            style = MaterialTheme.typography.bodySmall,
                            color = scheme.onSurfaceVariant
                        )
                    }
                }
            }
            Switch(
                checked = state.isGameMode,
                enabled = state.isConnected && !state.isGameModePending,
                onCheckedChange = {
                    haptic.performIf(hapticEnabled, HapticFeedbackType.LongPress)
                    callbacks.onToggleGameMode(it)
                },
                colors = SwitchDefaults.colors(
                    checkedTrackColor = if (focusMode) scheme.onBackground else wb.red,
                    checkedThumbColor = if (focusMode) scheme.background else wb.onRed
                )
            )
        }
    }

    // EQ Summary Card
    if (showEqSummary) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            color = scheme.surfaceContainerLow
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                        Text(
                            text = "Equalizer",
                            style = MaterialTheme.typography.bodySmall,
                            color = scheme.onSurfaceVariant
                        )
                        Text(
                            text = state.activePreset,
                            style = MaterialTheme.typography.titleMedium,
                            color = scheme.onSurface
                        )
                    }
                    FilledTonalButton(
                        onClick = {
                            haptic.performIf(hapticEnabled, HapticFeedbackType.LongPress)
                            callbacks.onOpenEqualizer()
                        },
                        shape = CircleShape,
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                    ) {
                        Text("Open EQ", style = MaterialTheme.typography.labelLarge)
                    }
                }
                if (!focusMode) {
                    M3MiniBarPreview(gains = state.eqGains)
                }
            }
        }
    }

    // Touch Controls Card
    M3TouchControlsCard(
        touchConfig = state.touchConfig,
        isConnected = state.isConnected,
        onUpdateConfig = callbacks.onUpdateTouchConfig
    )

    // Device Actions
    OutlinedButton(
        onClick = {
            haptic.performIf(hapticEnabled, HapticFeedbackType.LongPress)
            showResetConfirm = true
        },
        enabled = state.isConnected,
        shape = CircleShape,
        modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp)
    ) {
        Text("Reset DSP to Flat", style = MaterialTheme.typography.labelLarge)
    }

    if (showResetConfirm) {
        SharedResetDspDialog(
            onConfirm = {
                showResetConfirm = false
                callbacks.onResetDsp()
            },
            onDismiss = { showResetConfirm = false }
        )
    }
}

@Composable
private fun M3BatteryCard(
    code: String,
    side: String,
    percent: Int,
    isConnected: Boolean,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val wb = WaybillTheme.colors
    val focusMode = LocalFocusMode.current
    val hasReading = isConnected && percent >= 0
    val fill = if (hasReading) (percent / 100f).coerceIn(0f, 1f) else 0f
    val barColor = when {
        !hasReading -> scheme.outlineVariant
        percent <= 20 -> wb.error
        focusMode -> scheme.onSurface
        percent <= 40 -> wb.amber
        else -> wb.green
    }
    val statusText = when {
        !hasReading -> "Offline"
        percent <= 20 -> "Low"
        percent <= 40 -> "Fair"
        else -> "Good"
    }
    val statusTextColor = when {
        !hasReading -> scheme.onSurfaceVariant
        percent <= 20 -> wb.error
        focusMode -> scheme.onSurfaceVariant
        percent <= 40 -> wb.amber
        else -> wb.green
    }

    Surface(
        modifier = modifier.semantics(mergeDescendants = true) {
            contentDescription = if (hasReading) {
                "$side earbud battery $percent percent, $statusText"
            } else {
                "$side earbud battery unavailable"
            }
        },
        shape = RoundedCornerShape(18.dp),
        color = scheme.surfaceContainerHighest,
        border = if (hasReading && percent <= 20) {
            androidx.compose.foundation.BorderStroke(1.dp, wb.error.copy(alpha = 0.7f))
        } else {
            null
        }
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = if (hasReading) scheme.onSurface else scheme.outlineVariant,
                        modifier = Modifier.size(24.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = code,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (hasReading) scheme.surface else scheme.onSurfaceVariant
                            )
                        }
                    }
                    Text(
                        text = side,
                        style = MaterialTheme.typography.labelLarge,
                        color = scheme.onSurface,
                        maxLines = 1
                    )
                }
                if (!focusMode) {
                    Text(
                        text = statusText,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = statusTextColor,
                        maxLines = 1
                    )
                }
            }

            Text(
                text = if (hasReading) "$percent%" else "--",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 26.sp,
                    lineHeight = 30.sp,
                    fontFeatureSettings = "tnum"
                ),
                color = if (hasReading) scheme.onSurface else scheme.onSurfaceVariant,
                maxLines = 1
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(CircleShape)
                    .background(scheme.onSurface.copy(alpha = 0.14f))
            ) {
                if (fill > 0f) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(fill)
                            .fillMaxHeight()
                            .clip(CircleShape)
                            .background(barColor)
                    )
                }
            }
        }
    }
}

@Composable
private fun M3NoiseHeroCard(
    icon: UiIcon,
    title: String,
    subtitle: String?,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val wb = WaybillTheme.colors
    val focusMode = LocalFocusMode.current
    val haptic = LocalHapticFeedback.current
    val hapticEnabled = LocalHapticEnabled.current

    val container = when {
        selected && focusMode -> scheme.onBackground
        selected -> wb.red
        else -> scheme.surfaceContainerLow
    }
    val content = when {
        selected && focusMode -> scheme.background
        selected -> wb.onRed
        enabled -> scheme.onSurface
        else -> scheme.onSurfaceVariant
    }

    Surface(
        modifier = modifier
            .defaultMinSize(minHeight = 96.dp)
            .clip(RoundedCornerShape(22.dp))
            .selectable(
                selected = selected,
                enabled = enabled,
                role = Role.RadioButton,
                onClick = {
                    haptic.performIf(hapticEnabled, HapticFeedbackType.LongPress)
                    onClick()
                }
            ),
        shape = RoundedCornerShape(22.dp),
        color = container
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            UiVectorIcon(
                icon = icon,
                color = content,
                modifier = Modifier.size(22.dp)
            )
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = content,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = content.copy(alpha = 0.82f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun M3NoiseCompactCard(
    icon: UiIcon,
    title: String,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val wb = WaybillTheme.colors
    val focusMode = LocalFocusMode.current
    val haptic = LocalHapticFeedback.current
    val hapticEnabled = LocalHapticEnabled.current

    val container = when {
        selected && focusMode -> scheme.onBackground
        selected -> wb.red
        else -> scheme.surfaceContainerLow
    }
    val content = when {
        selected && focusMode -> scheme.background
        selected -> wb.onRed
        enabled -> scheme.onSurface
        else -> scheme.onSurfaceVariant
    }

    Surface(
        modifier = modifier
            .defaultMinSize(minHeight = 68.dp)
            .clip(RoundedCornerShape(18.dp))
            .selectable(
                selected = selected,
                enabled = enabled,
                role = Role.RadioButton,
                onClick = {
                    haptic.performIf(hapticEnabled, HapticFeedbackType.LongPress)
                    onClick()
                }
            ),
        shape = RoundedCornerShape(18.dp),
        color = container
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            UiVectorIcon(icon = icon, color = content, modifier = Modifier.size(18.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = content,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun M3MiniBarPreview(gains: List<Float>) {
    val scheme = MaterialTheme.colorScheme
    val wb = WaybillTheme.colors
    androidx.compose.foundation.Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
    ) {
        val midY = size.height / 2f
        drawLine(
            color = scheme.outlineVariant,
            start = androidx.compose.ui.geometry.Offset(0f, midY),
            end = androidx.compose.ui.geometry.Offset(size.width, midY),
            strokeWidth = 1.dp.toPx()
        )
        val count = gains.take(10).size.coerceAtLeast(1)
        val slot = size.width / count
        val barW = (slot * 0.42f).coerceAtLeast(4.dp.toPx())
        gains.take(10).forEachIndexed { idx, gain ->
            val ratio = (gain / 10f).coerceIn(-1f, 1f)
            val cx = slot * idx + slot / 2f
            val h = (kotlin.math.abs(ratio) * (size.height * 0.42f)).coerceAtLeast(4.dp.toPx())
            val top = if (ratio >= 0f) midY - h else midY
            drawRoundRect(
                color = wb.red,
                topLeft = androidx.compose.ui.geometry.Offset(cx - barW / 2f, top),
                size = androidx.compose.ui.geometry.Size(barW, h),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(barW / 2f)
            )
        }
    }
}

@Composable
private fun M3TouchControlsCard(
    touchConfig: com.ourkode.tozocontrol.data.TouchConfig,
    isConnected: Boolean,
    onUpdateConfig: (com.ourkode.tozocontrol.data.TouchConfig) -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val haptic = LocalHapticFeedback.current
    val hapticEnabled = LocalHapticEnabled.current
    var selectedSide by remember { mutableIntStateOf(0) }
    var editing by remember { mutableStateOf<SharedTouchEditTarget?>(null) }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = scheme.surfaceContainerLow
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Touch controls",
                    style = MaterialTheme.typography.titleMedium,
                    color = scheme.onSurface
                )
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(scheme.surfaceContainerHighest)
                        .padding(3.dp)
                        .selectableGroup()
                ) {
                    listOf("Left", "Right").forEachIndexed { idx, label ->
                        val active = selectedSide == idx
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(if (active) scheme.surface else scheme.surfaceContainerHighest)
                                .selectable(
                                    selected = active,
                                    role = Role.RadioButton,
                                    onClick = {
                                        haptic.performIf(hapticEnabled, HapticFeedbackType.LongPress)
                                        selectedSide = idx
                                    }
                                )
                                .padding(horizontal = 14.dp, vertical = 7.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (active) scheme.onSurface else scheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            val rows = touchRowsFor(touchConfig, selectedSide, onUpdateConfig)
            rows.forEachIndexed { index, (gesture, action, applyAction) ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 52.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(
                            enabled = isConnected,
                            onClick = {
                                haptic.performIf(hapticEnabled, HapticFeedbackType.LongPress)
                                val sideName = if (selectedSide == 0) "Left" else "Right"
                                editing = SharedTouchEditTarget("$sideName $gesture", action, applyAction)
                            }
                        )
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = gesture,
                        style = MaterialTheme.typography.bodyLarge,
                        color = if (isConnected) scheme.onSurface else scheme.onSurfaceVariant
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = action.label,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isConnected) scheme.primary else scheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (isConnected) {
                            UiVectorIcon(
                                icon = UiIcon.CHEVRON_RIGHT,
                                color = scheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
                if (index < rows.lastIndex) {
                    HorizontalDivider(color = scheme.outlineVariant.copy(alpha = 0.5f))
                }
            }
        }
    }

    editing?.let { target ->
        SharedTouchActionPickerDialog(
            target = target,
            onDismiss = { editing = null }
        )
    }
}

@Composable
private fun M3EqualizerContent(
    state: EqUiState,
    callbacks: EqCallbacks
) {
    val scheme = MaterialTheme.colorScheme
    val wb = WaybillTheme.colors
    val focusMode = LocalFocusMode.current
    val haptic = LocalHapticFeedback.current
    val hapticEnabled = LocalHapticEnabled.current
    var selectedBand by remember { mutableIntStateOf(0) }
    val activeGain = state.eqGains.getOrElse(selectedBand) { 0f }
    val activeFreq = FREQ_LABELS.getOrElse(selectedBand) { "31" }
    val presetListState = rememberLazyListState()
    val activePresetIndex = PRESET_NAMES.indexOf(state.activePreset).coerceAtLeast(0)
    LaunchedEffect(state.activePreset) {
        presetListState.animateScrollToItem(activePresetIndex)
    }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = scheme.surfaceContainerLow
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = state.syncCaption,
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f).padding(end = 8.dp)
                )
                Surface(
                    shape = CircleShape,
                    color = scheme.surfaceContainerHighest
                ) {
                    Text(
                        text = state.syncLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = when {
                            state.isEqPending -> wb.amber
                            !state.isConnected -> wb.offline
                            state.isSynced -> wb.green
                            else -> wb.amber
                        },
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
        }

    // Preset Chips (auto-scrolls so the active preset stays visible)
    LazyRow(
        state = presetListState,
        modifier = Modifier.fillMaxWidth().selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(PRESET_NAMES) { preset ->
            val selected = preset == state.activePreset
            FilterChip(
                selected = selected,
                onClick = {
                    haptic.performIf(hapticEnabled, HapticFeedbackType.LongPress)
                    callbacks.onSelectPreset(preset)
                },
                label = {
                    Text(
                        text = preset,
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1
                    )
                },
                shape = CircleShape,
                colors = FilterChipDefaults.filterChipColors(
                    containerColor = scheme.surfaceContainerLow,
                    labelColor = scheme.onSurface,
                    selectedContainerColor = if (focusMode) scheme.onBackground else wb.red,
                    selectedLabelColor = if (focusMode) scheme.background else wb.onRed
                )
            )
        }
    }

    // 10-Band Vertical Rounded Bar Faders Card
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = scheme.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(216.dp)
            ) {
                // Background reference lines at +10 dB, 0 dB, and -10 dB (aligned with thumb travel)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .fillMaxHeight()
                        .padding(top = 10.dp, bottom = 30.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    HorizontalDivider(color = scheme.outlineVariant.copy(alpha = 0.4f), thickness = 1.dp)
                    HorizontalDivider(color = scheme.outlineVariant.copy(alpha = 0.85f), thickness = 1.dp)
                    HorizontalDivider(color = scheme.outlineVariant.copy(alpha = 0.4f), thickness = 1.dp)
                }
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    state.eqGains.forEachIndexed { index, gain ->
                        val isSelected = index == selectedBand
                        M3VerticalBandBar(
                            freqLabel = FREQ_LABELS.getOrElse(index) { "" },
                            gain = gain,
                            isSelected = isSelected,
                            onSelectAndSet = { newGain ->
                                selectedBand = index
                                callbacks.onUpdateGain(index, newGain)
                            },
                            modifier = Modifier.weight(1f).fillMaxHeight()
                        )
                    }
                }
            }

            // Selected band fine stepper pill bar
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = CircleShape,
                color = scheme.surfaceContainerHigh
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.padding(start = 6.dp)) {
                        Text(
                            text = if (activeFreq.endsWith("k")) "${activeFreq.removeSuffix("k")} kHz" else "$activeFreq Hz",
                            style = MaterialTheme.typography.labelSmall,
                            color = scheme.onSurfaceVariant
                        )
                        Text(
                            text = "${formatSharedDb(activeGain)} dB",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = scheme.onSurface
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilledTonalButton(
                            onClick = {
                                val next = ((activeGain - 0.5f).coerceIn(-10f, 10f) * 2).roundToInt() / 2f
                                haptic.performIf(hapticEnabled, HapticFeedbackType.TextHandleMove)
                                callbacks.onUpdateGain(selectedBand, next)
                            },
                            shape = CircleShape,
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = scheme.surfaceContainerHighest,
                                contentColor = scheme.onSurface
                            ),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                            modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                        ) { Text("-0.5") }
                        FilledTonalButton(
                            onClick = {
                                haptic.performIf(hapticEnabled, HapticFeedbackType.TextHandleMove)
                                callbacks.onUpdateGain(selectedBand, 0f)
                            },
                            shape = CircleShape,
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = scheme.surfaceContainerHighest,
                                contentColor = scheme.onSurface
                            ),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                            modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                        ) { Text("0") }
                        FilledTonalButton(
                            onClick = {
                                val next = ((activeGain + 0.5f).coerceIn(-10f, 10f) * 2).roundToInt() / 2f
                                haptic.performIf(hapticEnabled, HapticFeedbackType.TextHandleMove)
                                callbacks.onUpdateGain(selectedBand, next)
                            },
                            shape = CircleShape,
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = scheme.surfaceContainerHighest,
                                contentColor = scheme.onSurface
                            ),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                            modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                        ) { Text("+0.5") }
                    }
                }
            }
        }
    }

    // Actions Row
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        FilledTonalButton(
            onClick = {
                haptic.performIf(hapticEnabled, HapticFeedbackType.LongPress)
                callbacks.onResetFlat()
            },
            shape = CircleShape,
            modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp)
        ) {
            Text("Reset Flat", style = MaterialTheme.typography.labelLarge)
        }
        Button(
            onClick = {
                haptic.performIf(hapticEnabled, HapticFeedbackType.LongPress)
                callbacks.onApply()
            },
            enabled = state.isConnected && !state.isEqPending,
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(
                containerColor = if (focusMode) scheme.onBackground else wb.red,
                contentColor = if (focusMode) scheme.background else wb.onRed
            ),
            modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp)
        ) {
            Text(
                if (state.isEqPending) "Applying..." else "Apply EQ",
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}

@Composable
private fun M3VerticalBandBar(
    freqLabel: String,
    gain: Float,
    isSelected: Boolean,
    onSelectAndSet: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val wb = WaybillTheme.colors
    val focusMode = LocalFocusMode.current
    val haptic = LocalHapticFeedback.current
    val hapticEnabled = LocalHapticEnabled.current
    val latestCallback by rememberUpdatedState(onSelectAndSet)
    val latestHapticEnabled by rememberUpdatedState(hapticEnabled)
    val accent = if (focusMode) scheme.onBackground else wb.red
    val trackColor = scheme.onSurface.copy(alpha = 0.16f)
    val fillColor = if (isSelected) accent else accent.copy(alpha = 0.72f)
    val thumbBg = scheme.surfaceContainerLow

    Column(
        modifier = modifier.semantics {
            contentDescription = "$freqLabel hertz band ${formatSharedDb(gain)} decibels"
        },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Canvas(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .pointerInput(freqLabel) {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        down.consume()
                        val pad = 10.dp.toPx()
                        val usable = (size.height - pad * 2f).coerceAtLeast(1f)
                        val mapped0 = (1f - ((down.position.y - pad) / usable)) * 20f - 10f
                        var lastNotch = ((mapped0.coerceIn(-10f, 10f) * 2).roundToInt() / 2f)
                        haptic.performIf(latestHapticEnabled, HapticFeedbackType.TextHandleMove)
                        latestCallback(lastNotch)
                        while (true) {
                            val event = awaitPointerEvent()
                            val change = event.changes.firstOrNull { it.id == down.id } ?: break
                            if (!change.pressed) break
                            change.consume()
                            val mapped = (1f - ((change.position.y - pad) / usable)) * 20f - 10f
                            val snapped = ((mapped.coerceIn(-10f, 10f) * 2).roundToInt() / 2f)
                            if (snapped != lastNotch) {
                                lastNotch = snapped
                                haptic.performIf(latestHapticEnabled, HapticFeedbackType.TextHandleMove)
                                latestCallback(snapped)
                            }
                        }
                    }
                }
        ) {
            val pad = 10.dp.toPx()
            val usableH = (size.height - pad * 2f).coerceAtLeast(1f)
            val cx = size.width / 2f
            val trackW = if (isSelected) 12.dp.toPx() else 8.dp.toPx()
            val trackRadius = CornerRadius(trackW / 2f, trackW / 2f)

            // Full visible pill track (-10 dB to +10 dB)
            drawRoundRect(
                color = trackColor,
                topLeft = Offset(cx - trackW / 2f, pad),
                size = Size(trackW, usableH),
                cornerRadius = trackRadius
            )
            if (isSelected) {
                drawRoundRect(
                    color = accent.copy(alpha = 0.6f),
                    topLeft = Offset(cx - trackW / 2f, pad),
                    size = Size(trackW, usableH),
                    cornerRadius = trackRadius,
                    style = Stroke(width = 1.dp.toPx())
                )
            }

            // Active bipolar fill bar between 0 dB center and exact thumb Y
            val ratio = ((gain + 10f) / 20f).coerceIn(0f, 1f)
            val midY = pad + usableH / 2f
            val thumbY = pad + usableH * (1f - ratio)
            val barTop = minOf(midY, thumbY)
            val barHeight = kotlin.math.abs(thumbY - midY)
            if (barHeight > 1f) {
                drawRoundRect(
                    color = fillColor,
                    topLeft = Offset(cx - trackW / 2f, barTop),
                    size = Size(trackW, barHeight),
                    cornerRadius = trackRadius
                )
            }

            // Exact mathematically centered thumb
            val thumbR = if (isSelected) 9.dp.toPx() else 7.dp.toPx()
            if (isSelected) {
                drawCircle(
                    color = accent,
                    radius = thumbR,
                    center = Offset(cx, thumbY)
                )
                drawCircle(
                    color = thumbBg,
                    radius = thumbR - 2.5.dp.toPx(),
                    center = Offset(cx, thumbY)
                )
                drawCircle(
                    color = accent,
                    radius = 2.8.dp.toPx(),
                    center = Offset(cx, thumbY)
                )
            } else {
                drawCircle(
                    color = accent,
                    radius = thumbR,
                    center = Offset(cx, thumbY)
                )
            }
        }
        Text(
            text = freqLabel,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 11.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
            ),
            color = if (isSelected) (if (focusMode) scheme.onBackground else wb.redText) else scheme.onSurfaceVariant,
            maxLines = 1,
            textAlign = TextAlign.Center
        )
    }
}
