package com.ourkode.tozocontrol.ui.main.styles

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import com.ourkode.tozocontrol.theme.LocalFocusMode
import com.ourkode.tozocontrol.theme.LocalHapticEnabled
import com.ourkode.tozocontrol.theme.TelemetryLabelStyle
import com.ourkode.tozocontrol.theme.TelemetryValueStyle
import com.ourkode.tozocontrol.theme.WaybillLabelStyle
import com.ourkode.tozocontrol.theme.WaybillTheme
import com.ourkode.tozocontrol.theme.WaybillValueStyle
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
import com.ourkode.tozocontrol.ui.main.formatBatteryLabel
import com.ourkode.tozocontrol.ui.main.formatSharedDb
import com.ourkode.tozocontrol.ui.main.rememberControlsState
import com.ourkode.tozocontrol.ui.main.rememberEqState
import com.ourkode.tozocontrol.ui.main.touchRowsFor
import kotlin.math.roundToInt

private val DECK_RADIUS = RoundedCornerShape(4.dp)

@Composable
fun DeckMainHost(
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
    val wb = WaybillTheme.colors

    when {
        showWorkspace -> {
            Column(modifier = modifier.fillMaxSize().background(wb.paper)) {
                DeckHeaderBar(
                    title = "TOZO DECK",
                    isConnected = controlsState.isConnected,
                    isConnecting = controlsState.isConnecting,
                    isBtActive = controlsState.isBtActive,
                    firmwareVersion = controlsState.firmwareVersion
                )
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        DeckControlsContent(controlsState, controlsCallbacks, showEqSummary = false)
                    }
                    Column(
                        modifier = Modifier
                            .weight(1.25f)
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        DeckEqualizerContent(eqState, eqCallbacks)
                    }
                }
            }
        }
        destination == MainDestination.EQUALIZER -> {
            Column(
                modifier = modifier
                    .fillMaxSize()
                    .background(wb.paper)
                    .verticalScroll(rememberScrollState())
            ) {
                DeckHeaderBar(
                    title = "EQ RACK",
                    isConnected = controlsState.isConnected,
                    isConnecting = controlsState.isConnecting,
                    isBtActive = controlsState.isBtActive,
                    firmwareVersion = controlsState.firmwareVersion
                )
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    DeckEqualizerContent(eqState, eqCallbacks)
                }
                Spacer(modifier = Modifier.navigationBarsPadding().height(88.dp))
            }
        }
        else -> {
            Column(
                modifier = modifier
                    .fillMaxSize()
                    .background(wb.paper)
                    .verticalScroll(rememberScrollState())
            ) {
                DeckHeaderBar(
                    title = "TOZO DECK",
                    isConnected = controlsState.isConnected,
                    isConnecting = controlsState.isConnecting,
                    isBtActive = controlsState.isBtActive,
                    firmwareVersion = controlsState.firmwareVersion
                )
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    DeckControlsContent(controlsState, controlsCallbacks, showEqSummary = true)
                }
                Spacer(modifier = Modifier.navigationBarsPadding().height(88.dp))
            }
        }
    }
}

@Composable
private fun DeckHeaderBar(
    title: String,
    isConnected: Boolean,
    isConnecting: Boolean,
    isBtActive: Boolean,
    firmwareVersion: String
) {
    val wb = WaybillTheme.colors
    val focusMode = LocalFocusMode.current
    val statusColor = when {
        isConnected -> wb.green
        isConnecting -> wb.amber
        !isBtActive -> wb.error
        else -> wb.offline
    }
    val statusLabel = when {
        isConnected -> "LINKED"
        isConnecting -> "LINKING"
        !isBtActive -> "BT OFF"
        else -> "STANDBY"
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(wb.paperTint)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(6.dp)
                    .height(14.dp)
                    .background(if (focusMode) wb.ink else statusColor)
            )
            Text(
                text = title,
                style = WaybillLabelStyle.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp),
                color = wb.ink
            )
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (!focusMode && isConnected && firmwareVersion.isNotBlank() && firmwareVersion != "--") {
                Text(
                    text = "FW $firmwareVersion",
                    style = WaybillLabelStyle,
                    color = wb.muted
                )
            }
            Text(
                text = statusLabel,
                style = WaybillLabelStyle.copy(fontWeight = FontWeight.Bold),
                color = if (focusMode) wb.ink else statusColor
            )
        }
    }
    Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(wb.ink))
}

@Composable
private fun DeckControlsContent(
    state: ControlsUiState,
    callbacks: ControlsCallbacks,
    showEqSummary: Boolean
) {
    val wb = WaybillTheme.colors
    val focusMode = LocalFocusMode.current
    val haptic = LocalHapticFeedback.current
    val hapticEnabled = LocalHapticEnabled.current
    var showResetConfirm by remember { mutableStateOf(false) }
    val activeAccent = if (focusMode) wb.ink else wb.red
    val onActiveAccent = if (focusMode) wb.paper else wb.onRed

    // Split Instrument Battery Meters + Action Bar
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(DECK_RADIUS)
            .background(wb.paperTint)
            .border(1.dp, wb.ink, DECK_RADIUS)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (!focusMode) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                DeckBatteryMeter("CH-L", state.batteryLeft, Modifier.weight(1f))
                DeckBatteryMeter("CH-R", state.batteryRight, Modifier.weight(1f))
            }
        } else {
            Text(
                text = "L ${formatBatteryLabel(state.batteryLeft)} · R ${formatBatteryLabel(state.batteryRight)}",
                style = TelemetryLabelStyle,
                color = wb.muted
            )
        }

        val actionLabel = when {
            !state.isBtActive -> "OPEN BLUETOOTH"
            state.isConnected -> "DISCONNECT UNIT"
            state.isConnecting -> "CANCEL LINK"
            else -> "CONNECT UNIT"
        }
        Button(
            onClick = {
                haptic.performIf(hapticEnabled, HapticFeedbackType.LongPress)
                callbacks.onConnectAction()
            },
            shape = DECK_RADIUS,
            elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp, 0.dp, 0.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (state.isConnected) wb.paper else wb.ink,
                contentColor = if (state.isConnected) wb.ink else wb.paper
            ),
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 48.dp)
                .border(1.dp, wb.ink, DECK_RADIUS)
        ) {
            Text(actionLabel, style = MaterialTheme.typography.labelLarge, maxLines = 1)
        }
    }

    // Numbered 5-Key Noise Rocker Bank
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(DECK_RADIUS)
            .background(wb.paperTint)
            .border(1.dp, wb.ink, DECK_RADIUS)
            .padding(10.dp)
            .selectableGroup(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("ANC ROCKER BANK", style = WaybillLabelStyle.copy(fontWeight = FontWeight.Bold), color = wb.muted)
            if (!focusMode) {
                Text(
                    text = if (state.isNoisePending) "BUSY" else state.currentNoiseMode.name,
                    style = WaybillLabelStyle,
                    color = if (state.isNoisePending) wb.amber else wb.ink
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            SHARED_NOISE_MODES.forEach { item ->
                val isSelected = state.isConnected && state.currentNoiseMode == item.mode
                val enabled = state.isConnected && !state.isNoisePending
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 64.dp)
                        .clip(DECK_RADIUS)
                        .background(if (isSelected) wb.ink else wb.paper)
                        .border(1.dp, if (isSelected) activeAccent else wb.hairline, DECK_RADIUS)
                        .selectable(
                            selected = isSelected,
                            enabled = enabled,
                            role = Role.RadioButton,
                            onClick = {
                                haptic.performIf(hapticEnabled, HapticFeedbackType.LongPress)
                                callbacks.onSelectNoiseMode(item.mode)
                            }
                        )
                        .semantics { contentDescription = "${item.fullName} noise mode" }
                        .padding(horizontal = 4.dp, vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.75f)
                            .height(4.dp)
                            .background(if (isSelected) activeAccent else wb.hairline)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = item.code,
                        style = WaybillLabelStyle.copy(fontSize = 11.sp),
                        color = if (isSelected) wb.paper.copy(alpha = 0.78f) else wb.muted,
                        maxLines = 1
                    )
                    Text(
                        text = item.shortLabel.take(4),
                        style = WaybillLabelStyle.copy(fontWeight = FontWeight.Bold, fontSize = 11.sp),
                        color = when {
                            isSelected -> wb.paper
                            enabled -> wb.ink
                            else -> wb.muted
                        },
                        maxLines = 1
                    )
                }
            }
        }
    }

    // Low-Latency Hardware Rocker Toggle
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(DECK_RADIUS)
            .background(wb.paperTint)
            .border(1.dp, wb.ink, DECK_RADIUS)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
            Text("LATENCY MODE", style = MaterialTheme.typography.titleMedium, color = wb.ink)
            if (!focusMode) {
                Text(
                    text = if (state.isGameModePending) "SWITCHING..." else "45 MS SYNC BUFFER",
                    style = WaybillLabelStyle,
                    color = wb.muted
                )
            }
        }
        Row(
            modifier = Modifier
                .clip(DECK_RADIUS)
                .border(1.dp, wb.ink, DECK_RADIUS)
                .selectableGroup()
        ) {
            listOf(false to "OFF", true to "ON").forEach { (targetOn, label) ->
                val active = state.isConnected && state.isGameMode == targetOn
                Box(
                    modifier = Modifier
                        .defaultMinSize(minWidth = 54.dp, minHeight = 48.dp)
                        .background(
                            when {
                                active && targetOn -> activeAccent
                                active -> wb.ink
                                else -> wb.paper
                            }
                        )
                        .selectable(
                            selected = active,
                            enabled = state.isConnected && !state.isGameModePending,
                            role = Role.RadioButton,
                            onClick = {
                                if (state.isGameMode != targetOn) {
                                    haptic.performIf(hapticEnabled, HapticFeedbackType.LongPress)
                                    callbacks.onToggleGameMode(targetOn)
                                }
                            }
                        )
                        .padding(horizontal = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        style = WaybillLabelStyle.copy(fontWeight = FontWeight.Bold),
                        color = when {
                            active && targetOn -> onActiveAccent
                            active -> wb.paper
                            else -> wb.muted
                        }
                    )
                }
            }
        }
    }

    // EQ Rack Module Summary
    if (showEqSummary) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(DECK_RADIUS)
                .background(wb.paperTint)
                .border(1.dp, wb.ink, DECK_RADIUS)
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                    Text("DSP EQ RACK", style = WaybillLabelStyle, color = wb.muted)
                    Text(state.activePreset.uppercase(), style = MaterialTheme.typography.titleMedium, color = wb.ink)
                }
                OutlinedButton(
                    onClick = {
                        haptic.performIf(hapticEnabled, HapticFeedbackType.LongPress)
                        callbacks.onOpenEqualizer()
                    },
                    shape = DECK_RADIUS,
                    border = BorderStroke(1.dp, wb.ink),
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                ) {
                    Text("OPEN RACK", style = MaterialTheme.typography.labelLarge)
                }
            }
            if (!focusMode) {
                val negBarColor = if (focusMode) wb.muted else wb.blue
                androidx.compose.foundation.Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .background(wb.paper)
                        .border(1.dp, wb.hairline, DECK_RADIUS)
                        .padding(horizontal = 8.dp, vertical = 5.dp)
                ) {
                    val midY = size.height / 2f
                    drawLine(
                        color = wb.muted,
                        start = androidx.compose.ui.geometry.Offset(0f, midY),
                        end = androidx.compose.ui.geometry.Offset(size.width, midY),
                        strokeWidth = 1.dp.toPx()
                    )
                    val count = state.eqGains.take(10).size.coerceAtLeast(1)
                    val gap = 4.dp.toPx()
                    val barW = ((size.width - gap * (count - 1)) / count).coerceAtLeast(2.dp.toPx())
                    state.eqGains.take(10).forEachIndexed { idx, g ->
                        val ratio = (g / 10f).coerceIn(-1f, 1f)
                        val x = idx * (barW + gap)
                        val h = (kotlin.math.abs(ratio) * (size.height * 0.45f)).coerceAtLeast(2.dp.toPx())
                        val top = if (ratio >= 0f) midY - h else midY
                        drawRect(
                            color = if (ratio >= 0f) activeAccent else negBarColor,
                            topLeft = androidx.compose.ui.geometry.Offset(x, top),
                            size = androidx.compose.ui.geometry.Size(barW, h)
                        )
                    }
                }
            }
        }
    }

    // 2x2 Touch Patchbay Grid (distinct spatial layout!)
    DeckTouchPatchbay(
        touchConfig = state.touchConfig,
        isConnected = state.isConnected,
        onUpdateConfig = callbacks.onUpdateTouchConfig
    )

    OutlinedButton(
        onClick = {
            haptic.performIf(hapticEnabled, HapticFeedbackType.LongPress)
            showResetConfirm = true
        },
        enabled = state.isConnected,
        shape = DECK_RADIUS,
        border = BorderStroke(1.dp, if (state.isConnected) wb.ink else wb.hairline),
        modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp)
    ) {
        Text("RESET DSP REGISTER", style = MaterialTheme.typography.labelLarge)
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
private fun DeckBatteryMeter(
    label: String,
    percent: Int,
    modifier: Modifier = Modifier
) {
    val wb = WaybillTheme.colors
    val focusMode = LocalFocusMode.current
    val segments = 10
    val filled = if (percent >= 0) ((percent / 100f) * segments).roundToInt().coerceIn(0, segments) else 0
    val activeColor = when {
        percent < 0 -> wb.hairline
        focusMode -> wb.ink
        percent <= 20 -> wb.error
        else -> wb.green
    }

    Column(
        modifier = modifier
            .clip(DECK_RADIUS)
            .background(wb.paper)
            .border(1.dp, wb.hairline, DECK_RADIUS)
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Text(label, style = WaybillLabelStyle, color = wb.muted)
            Text(
                text = formatBatteryLabel(percent),
                style = WaybillValueStyle,
                color = wb.ink
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth().height(8.dp),
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            repeat(segments) { idx ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .background(if (idx < filled) activeColor else wb.paperTint)
                )
            }
        }
    }
}

@Composable
private fun DeckTouchPatchbay(
    touchConfig: com.ourkode.tozocontrol.data.TouchConfig,
    isConnected: Boolean,
    onUpdateConfig: (com.ourkode.tozocontrol.data.TouchConfig) -> Unit
) {
    val wb = WaybillTheme.colors
    val haptic = LocalHapticFeedback.current
    val hapticEnabled = LocalHapticEnabled.current
    var side by remember { mutableIntStateOf(0) }
    var editing by remember { mutableStateOf<SharedTouchEditTarget?>(null) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(DECK_RADIUS)
            .background(wb.paperTint)
            .border(1.dp, wb.ink, DECK_RADIUS)
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("TOUCH PATCHBAY", style = WaybillLabelStyle.copy(fontWeight = FontWeight.Bold), color = wb.muted)
            Row(
                modifier = Modifier
                    .clip(DECK_RADIUS)
                    .border(1.dp, wb.ink, DECK_RADIUS)
                    .selectableGroup()
            ) {
                listOf(0 to "L", 1 to "R").forEach { (idx, ch) ->
                    val selected = side == idx
                    Box(
                        modifier = Modifier
                            .defaultMinSize(minWidth = 48.dp, minHeight = 40.dp)
                            .background(if (selected) wb.ink else wb.paper)
                            .selectable(
                                selected = selected,
                                role = Role.RadioButton,
                                onClick = {
                                    haptic.performIf(hapticEnabled, HapticFeedbackType.LongPress)
                                    side = idx
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = ch,
                            style = WaybillLabelStyle.copy(fontWeight = FontWeight.Bold),
                            color = if (selected) wb.paper else wb.ink
                        )
                    }
                }
            }
        }

        val rows = touchRowsFor(touchConfig, side, onUpdateConfig)
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            rows.chunked(2).forEach { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    pair.forEach { (gesture, action, apply) ->
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 62.dp)
                                .clip(DECK_RADIUS)
                                .background(wb.paper)
                                .border(1.dp, if (isConnected) wb.ink else wb.hairline, DECK_RADIUS)
                                .clickable(
                                    enabled = isConnected,
                                    onClick = {
                                        haptic.performIf(hapticEnabled, HapticFeedbackType.LongPress)
                                        val s = if (side == 0) "Left" else "Right"
                                        editing = SharedTouchEditTarget("$s $gesture", action, apply)
                                    }
                                )
                                .padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = gesture.uppercase(),
                                style = WaybillLabelStyle.copy(fontSize = 11.sp),
                                color = wb.muted,
                                maxLines = 1
                            )
                            Text(
                                text = action.label.uppercase(),
                                style = WaybillLabelStyle.copy(fontWeight = FontWeight.Bold),
                                color = if (isConnected) wb.ink else wb.muted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }

    editing?.let { target ->
        SharedTouchActionPickerDialog(target = target, onDismiss = { editing = null })
    }
}

@Composable
private fun DeckEqualizerContent(
    state: EqUiState,
    callbacks: EqCallbacks
) {
    val wb = WaybillTheme.colors
    val focusMode = LocalFocusMode.current
    val haptic = LocalHapticFeedback.current
    val hapticEnabled = LocalHapticEnabled.current
    var selectedBand by remember { mutableIntStateOf(0) }
    val activeGain = state.eqGains.getOrElse(selectedBand) { 0f }
    val activeFreq = FREQ_LABELS.getOrElse(selectedBand) { "31" }
    val activeAccent = if (focusMode) wb.ink else wb.red
    val onActiveAccent = if (focusMode) wb.paper else wb.onRed

    // Status Strip
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(DECK_RADIUS)
            .background(wb.paperTint)
            .border(1.dp, wb.ink, DECK_RADIUS)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = state.syncCaption,
            style = MaterialTheme.typography.bodySmall,
            color = wb.muted,
            modifier = Modifier.weight(1f).padding(end = 10.dp)
        )
        Text(
            text = state.syncLabel,
            style = WaybillLabelStyle.copy(fontWeight = FontWeight.Bold),
            color = when {
                state.isEqPending -> wb.amber
                !state.isConnected -> wb.offline
                state.isSynced -> wb.green
                else -> wb.amber
            }
        )
    }

    // 10-Channel Discrete LED Segment Rack
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(DECK_RADIUS)
            .background(wb.paperTint)
            .border(1.dp, wb.ink, DECK_RADIUS)
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "CH ${selectedBand + 1} · $activeFreq",
                style = TelemetryLabelStyle.copy(fontWeight = FontWeight.Bold),
                color = wb.ink
            )
            Text(
                text = "${formatSharedDb(activeGain)} dB",
                style = TelemetryValueStyle,
                color = if (focusMode) wb.ink else wb.redText
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(236.dp)
                .background(wb.paper)
                .border(1.dp, wb.hairline, DECK_RADIUS)
                .padding(horizontal = 6.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            state.eqGains.forEachIndexed { idx, gain ->
                DeckLedColumn(
                    freq = FREQ_LABELS.getOrElse(idx) { "" },
                    gain = gain,
                    isSelected = idx == selectedBand,
                    onSelectAndSet = { v ->
                        selectedBand = idx
                        callbacks.onUpdateGain(idx, v)
                    },
                    modifier = Modifier.weight(1f).fillMaxHeight()
                )
            }
        }

        // Fine stepper keybank
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            OutlinedButton(
                onClick = {
                    val v = ((activeGain - 0.5f).coerceIn(-10f, 10f) * 2).roundToInt() / 2f
                    haptic.performIf(hapticEnabled, HapticFeedbackType.TextHandleMove)
                    callbacks.onUpdateGain(selectedBand, v)
                },
                shape = DECK_RADIUS,
                border = BorderStroke(1.dp, wb.ink),
                contentPadding = PaddingValues(0.dp),
                modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp)
            ) { Text("-0.5 DB", style = WaybillLabelStyle.copy(fontWeight = FontWeight.Bold)) }
            OutlinedButton(
                onClick = {
                    haptic.performIf(hapticEnabled, HapticFeedbackType.TextHandleMove)
                    callbacks.onUpdateGain(selectedBand, 0f)
                },
                shape = DECK_RADIUS,
                border = BorderStroke(1.dp, wb.ink),
                contentPadding = PaddingValues(0.dp),
                modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp)
            ) { Text("ZERO", style = WaybillLabelStyle.copy(fontWeight = FontWeight.Bold)) }
            OutlinedButton(
                onClick = {
                    val v = ((activeGain + 0.5f).coerceIn(-10f, 10f) * 2).roundToInt() / 2f
                    haptic.performIf(hapticEnabled, HapticFeedbackType.TextHandleMove)
                    callbacks.onUpdateGain(selectedBand, v)
                },
                shape = DECK_RADIUS,
                border = BorderStroke(1.dp, wb.ink),
                contentPadding = PaddingValues(0.dp),
                modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp)
            ) { Text("+0.5 DB", style = WaybillLabelStyle.copy(fontWeight = FontWeight.Bold)) }
        }
    }

    // 2x3 Preset Key Matrix (zero horizontal scroll needed!)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(DECK_RADIUS)
            .background(wb.paperTint)
            .border(1.dp, wb.ink, DECK_RADIUS)
            .padding(10.dp)
            .selectableGroup(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text("PRESET MATRIX", style = WaybillLabelStyle.copy(fontWeight = FontWeight.Bold), color = wb.muted)
        PRESET_NAMES.chunked(2).forEach { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                pair.forEach { preset ->
                    val selected = preset == state.activePreset
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .clip(DECK_RADIUS)
                            .background(if (selected) wb.ink else wb.paper)
                            .border(1.dp, if (selected) activeAccent else wb.hairline, DECK_RADIUS)
                            .selectable(
                                selected = selected,
                                role = Role.RadioButton,
                                onClick = {
                                    haptic.performIf(hapticEnabled, HapticFeedbackType.LongPress)
                                    callbacks.onSelectPreset(preset)
                                }
                            )
                            .padding(horizontal = 8.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Text(
                            text = preset.uppercase(),
                            style = WaybillLabelStyle.copy(fontWeight = FontWeight.Bold),
                            color = if (selected) wb.paper else wb.ink,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }

    // Commit Row
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        OutlinedButton(
            onClick = {
                haptic.performIf(hapticEnabled, HapticFeedbackType.LongPress)
                callbacks.onResetFlat()
            },
            shape = DECK_RADIUS,
            border = BorderStroke(1.dp, wb.ink),
            modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp)
        ) {
            Text("RESET FLAT", style = MaterialTheme.typography.labelLarge)
        }
        Button(
            onClick = {
                haptic.performIf(hapticEnabled, HapticFeedbackType.LongPress)
                callbacks.onApply()
            },
            enabled = state.isConnected && !state.isEqPending,
            shape = DECK_RADIUS,
            elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp, 0.dp, 0.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = activeAccent,
                contentColor = onActiveAccent,
                disabledContainerColor = wb.paperTint,
                disabledContentColor = wb.muted
            ),
            modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp)
        ) {
            Text(
                text = if (state.isEqPending) "SENDING..." else "COMMIT EQ",
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}

@Composable
private fun DeckLedColumn(
    freq: String,
    gain: Float,
    isSelected: Boolean,
    onSelectAndSet: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val wb = WaybillTheme.colors
    val focusMode = LocalFocusMode.current
    val haptic = LocalHapticFeedback.current
    val hapticEnabled = LocalHapticEnabled.current
    val latest by rememberUpdatedState(onSelectAndSet)
    val latestHapticEnabled by rememberUpdatedState(hapticEnabled)
    val accent = if (focusMode) wb.ink else wb.red
    val negColor = if (focusMode) wb.muted else wb.blue
    val dimColor = wb.hairline.copy(alpha = 0.45f)

    Column(
        modifier = modifier.semantics {
            contentDescription = "$freq hertz channel ${formatSharedDb(gain)} decibels"
        },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(if (isSelected) wb.paperTint else wb.paper)
                .pointerInput(freq) {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        down.consume()
                        val h = size.height.coerceAtLeast(1)
                        val v0 = (1f - (down.position.y / h)) * 20f - 10f
                        var lastNotch = ((v0.coerceIn(-10f, 10f) * 2).roundToInt() / 2f)
                        haptic.performIf(latestHapticEnabled, HapticFeedbackType.TextHandleMove)
                        latest(lastNotch)
                        while (true) {
                            val event = awaitPointerEvent()
                            val change = event.changes.firstOrNull { it.id == down.id } ?: break
                            if (!change.pressed) break
                            change.consume()
                            val v = (1f - (change.position.y / h)) * 20f - 10f
                            val snapped = ((v.coerceIn(-10f, 10f) * 2).roundToInt() / 2f)
                            if (snapped != lastNotch) {
                                lastNotch = snapped
                                haptic.performIf(latestHapticEnabled, HapticFeedbackType.TextHandleMove)
                                latest(snapped)
                            }
                        }
                    }
                }
                .padding(horizontal = 2.dp, vertical = 2.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            // 10 positive segments (+1..+10 dB); half-lit bottom half shows .5 dB steps immediately
            for (level in 10 downTo 1) {
                val full = gain >= level - 0.05f
                val half = !full && gain >= level - 0.55f
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .background(if (full) accent else dimColor)
                ) {
                    if (half) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .fillMaxHeight(0.5f)
                                .background(accent)
                        )
                    }
                }
            }
            // Fixed 0 dB center datum line
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
                    .background(if (isSelected) wb.ink else wb.muted)
            )
            // 10 negative segments (-1..-10 dB); half-lit top half shows .5 dB steps immediately
            for (level in 1..10) {
                val full = gain <= -(level - 0.05f)
                val half = !full && gain <= -(level - 0.55f)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .background(if (full) negColor else dimColor)
                ) {
                    if (half) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .fillMaxWidth()
                                .fillMaxHeight(0.5f)
                                .background(negColor)
                        )
                    }
                }
            }
        }
        Text(
            text = freq,
            style = WaybillLabelStyle.copy(
                fontSize = 10.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
            ),
            color = if (isSelected) (if (focusMode) wb.ink else wb.redText) else wb.muted,
            maxLines = 1,
            textAlign = TextAlign.Center
        )
    }
}
