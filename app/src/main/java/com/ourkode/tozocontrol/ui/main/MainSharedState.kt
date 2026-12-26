package com.ourkode.tozocontrol.ui.main

import android.bluetooth.BluetoothManager
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ourkode.tozocontrol.data.AppInterfaceStyle
import com.ourkode.tozocontrol.data.NoiseMode
import com.ourkode.tozocontrol.data.TouchAction
import com.ourkode.tozocontrol.data.TouchConfig
import com.ourkode.tozocontrol.theme.LocalFocusMode
import com.ourkode.tozocontrol.theme.LocalInterfaceStyle
import com.ourkode.tozocontrol.theme.UiIcon
import com.ourkode.tozocontrol.theme.WaybillLabelStyle
import com.ourkode.tozocontrol.theme.WaybillTheme
import java.util.Locale
import kotlin.math.abs

@Immutable
data class NoiseModeMeta(
    val mode: NoiseMode,
    val code: String,
    val shortLabel: String,
    val fullName: String,
    val description: String,
    val icon: UiIcon
)

val SHARED_NOISE_MODES = listOf(
    NoiseModeMeta(NoiseMode.NORMAL, "01", "NORMAL", "Normal", "Ambient microphones off", UiIcon.NORMAL),
    NoiseModeMeta(NoiseMode.ANC, "02", "ANC", "ANC", "Active noise cancellation", UiIcon.ANC),
    NoiseModeMeta(NoiseMode.TRANSPARENCY, "03", "PASS", "Transparency", "Let outside sound in", UiIcon.TRANSPARENCY),
    NoiseModeMeta(NoiseMode.REDUCE_WIND, "04", "WIND", "Wind", "Cuts wind roar", UiIcon.WIND),
    NoiseModeMeta(NoiseMode.LEISURE, "05", "LEISURE", "Leisure", "Light ambient reduction", UiIcon.LEISURE)
)

data class SharedTouchEditTarget(
    val title: String,
    val current: TouchAction,
    val apply: (TouchAction) -> Unit
)

val SHARED_TOUCH_ACTION_GROUPS = listOf(
    "OFF" to listOf(TouchAction.NONE),
    "PLAYBACK" to listOf(
        TouchAction.PLAY_PAUSE,
        TouchAction.NEXT_TRACK,
        TouchAction.PREV_TRACK,
        TouchAction.VOICE_ASSISTANT
    ),
    "VOLUME & MODES" to listOf(
        TouchAction.VOLUME_UP,
        TouchAction.VOLUME_DOWN,
        TouchAction.GAME_MODE,
        TouchAction.ANC_SWITCH
    )
)

@Immutable
data class ControlsUiState(
    val deviceName: String,
    val macAddress: String,
    val firmwareVersion: String,
    val batteryLeft: Int,
    val batteryRight: Int,
    val isConnected: Boolean,
    val isConnecting: Boolean,
    val isBtActive: Boolean,
    val statusText: String,
    val currentNoiseMode: NoiseMode,
    val isNoisePending: Boolean,
    val isGameMode: Boolean,
    val isGameModePending: Boolean,
    val activePreset: String,
    val eqGains: List<Float>,
    val isEqPending: Boolean,
    val touchConfig: TouchConfig
)

@Immutable
data class ControlsCallbacks(
    val onConnectAction: () -> Unit,
    val onSelectNoiseMode: (NoiseMode) -> Unit,
    val onToggleGameMode: (Boolean) -> Unit,
    val onOpenEqualizer: () -> Unit,
    val onUpdateTouchConfig: (TouchConfig) -> Unit,
    val onResetDsp: () -> Unit
)

@Immutable
data class EqUiState(
    val activePreset: String,
    val eqGains: List<Float>,
    val isConnected: Boolean,
    val isEqPending: Boolean,
    val isSynced: Boolean,
    val syncLabel: String,
    val syncCaption: String
)

@Immutable
data class EqCallbacks(
    val onSelectPreset: (String) -> Unit,
    val onUpdateGain: (Int, Float) -> Unit,
    val onResetFlat: () -> Unit,
    val onApply: () -> Unit
)

@Composable
fun rememberControlsState(
    controller: MainScreenController,
    onOpenEqualizer: () -> Unit
): Pair<ControlsUiState, ControlsCallbacks> {
    val vm = controller.viewModel
    val context = LocalContext.current

    val isConnected by vm.isConnected.collectAsStateWithLifecycle()
    val isConnecting by vm.isConnecting.collectAsStateWithLifecycle()
    val isBluetoothEnabled by vm.isBluetoothEnabled.collectAsStateWithLifecycle()
    val connectedDeviceName by vm.connectedDeviceName.collectAsStateWithLifecycle()
    val connectedDeviceAddress by vm.connectedDeviceAddress.collectAsStateWithLifecycle()
    val statusText by vm.statusText.collectAsStateWithLifecycle()
    val batteryLeft by vm.batteryLeft.collectAsStateWithLifecycle()
    val batteryRight by vm.batteryRight.collectAsStateWithLifecycle()
    val firmwareVersion by vm.firmwareVersion.collectAsStateWithLifecycle()
    val isGameMode by vm.isGameMode.collectAsStateWithLifecycle()
    val currentNoiseMode by vm.currentNoiseMode.collectAsStateWithLifecycle()
    val touchConfig by vm.touchConfig.collectAsStateWithLifecycle()
    val isNoisePending by vm.isNoisePending.collectAsStateWithLifecycle()
    val isGameModePending by vm.isGameModePending.collectAsStateWithLifecycle()
    val isEqPending by vm.isEqPending.collectAsStateWithLifecycle()

    val bluetoothManager = remember(context) {
        context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
    }
    val isBtActive = (bluetoothManager?.adapter?.isEnabled == true) || isBluetoothEnabled

    val state = ControlsUiState(
        deviceName = if (isConnected && connectedDeviceName.isNotBlank()) {
            connectedDeviceName
        } else {
            "TOZO AeroSound 3"
        },
        macAddress = connectedDeviceAddress,
        firmwareVersion = firmwareVersion,
        batteryLeft = batteryLeft,
        batteryRight = batteryRight,
        isConnected = isConnected,
        isConnecting = isConnecting,
        isBtActive = isBtActive,
        statusText = statusText,
        currentNoiseMode = currentNoiseMode,
        isNoisePending = isNoisePending,
        isGameMode = isGameMode,
        isGameModePending = isGameModePending,
        activePreset = controller.activePreset,
        eqGains = controller.eqGains,
        isEqPending = isEqPending,
        touchConfig = touchConfig
    )

    val callbacks = ControlsCallbacks(
        onConnectAction = {
            if (!isBtActive) {
                try {
                    context.startActivity(Intent(android.provider.Settings.ACTION_BLUETOOTH_SETTINGS))
                } catch (_: Exception) {
                    vm.connect()
                }
            } else if (isConnected || isConnecting) {
                vm.disconnect()
            } else {
                vm.connect()
            }
        },
        onSelectNoiseMode = { vm.setNoiseMode(it) },
        onToggleGameMode = { vm.setGameMode(it) },
        onOpenEqualizer = onOpenEqualizer,
        onUpdateTouchConfig = { vm.setTouchConfig(it) },
        onResetDsp = { controller.resetDsp() }
    )

    return state to callbacks
}

@Composable
fun rememberEqState(controller: MainScreenController): Pair<EqUiState, EqCallbacks> {
    val vm = controller.viewModel
    val isConnected by vm.isConnected.collectAsStateWithLifecycle()
    val isEqPending by vm.isEqPending.collectAsStateWithLifecycle()
    val currentEq by vm.currentEq.collectAsStateWithLifecycle()

    val isSynced = isConnected && currentEq.size == 10 &&
        currentEq.zip(controller.eqGains).all { (a, b) -> abs(a - b) < 0.05f }

    val syncLabel = when {
        isEqPending -> "SYNCING"
        !isConnected -> "OFFLINE"
        isSynced -> "SYNCED"
        else -> "UNSYNCED"
    }
    val syncCaption = when {
        isEqPending -> "Sending curve to earbud registers"
        !isConnected -> "Offline. Curve saved locally and applies on link."
        isSynced -> "Earbud DSP matches your local curve."
        else -> "Unsaved changes. Tap Apply to send to earbuds."
    }

    val state = EqUiState(
        activePreset = controller.activePreset,
        eqGains = controller.eqGains,
        isConnected = isConnected,
        isEqPending = isEqPending,
        isSynced = isSynced,
        syncLabel = syncLabel,
        syncCaption = syncCaption
    )
    val callbacks = EqCallbacks(
        onSelectPreset = { name -> controller.selectPreset(name, isConnected, isEqPending) },
        onUpdateGain = { index, value -> controller.updateGain(index, value) },
        onResetFlat = { controller.resetFlat(isConnected, isEqPending) },
        onApply = { controller.applyEq() }
    )
    return state to callbacks
}

fun formatSharedDb(value: Float): String {
    val v = if (value == 0f) 0f else value
    return String.format(Locale.US, "%s%.1f", if (v > 0f) "+" else "", v)
}

fun formatBatteryLabel(pct: Int): String = if (pct >= 0) "$pct%" else "--"

@Composable
fun touchRowsFor(
    touchConfig: TouchConfig,
    sideIndex: Int,
    onUpdate: (TouchConfig) -> Unit
): List<Triple<String, TouchAction, (TouchAction) -> Unit>> {
    return if (sideIndex == 0) {
        listOf(
            Triple("Single Tap", touchConfig.leftSingle) { onUpdate(touchConfig.copy(leftSingle = it)) },
            Triple("Double Tap", touchConfig.leftDouble) { onUpdate(touchConfig.copy(leftDouble = it)) },
            Triple("Triple Tap", touchConfig.leftTriple) { onUpdate(touchConfig.copy(leftTriple = it)) },
            Triple("Long Press", touchConfig.leftLong) { onUpdate(touchConfig.copy(leftLong = it)) }
        )
    } else {
        listOf(
            Triple("Single Tap", touchConfig.rightSingle) { onUpdate(touchConfig.copy(rightSingle = it)) },
            Triple("Double Tap", touchConfig.rightDouble) { onUpdate(touchConfig.copy(rightDouble = it)) },
            Triple("Triple Tap", touchConfig.rightTriple) { onUpdate(touchConfig.copy(rightTriple = it)) },
            Triple("Long Press", touchConfig.rightLong) { onUpdate(touchConfig.copy(rightLong = it)) }
        )
    }
}

@Composable
fun SharedTouchActionPickerDialog(
    target: SharedTouchEditTarget,
    onDismiss: () -> Unit
) {
    val wb = WaybillTheme.colors
    val focusMode = LocalFocusMode.current
    val style = LocalInterfaceStyle.current
    val dialogShape = MaterialTheme.shapes.large
    val buttonShape = MaterialTheme.shapes.small
    val headingStyle = if (style == AppInterfaceStyle.MATERIAL3) {
        MaterialTheme.typography.labelLarge
    } else {
        WaybillLabelStyle.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = dialogShape,
        containerColor = if (style == AppInterfaceStyle.MATERIAL3) MaterialTheme.colorScheme.surfaceContainerHigh else wb.paper,
        titleContentColor = wb.ink,
        textContentColor = wb.ink,
        title = {
            Text(
                text = if (style == AppInterfaceStyle.MATERIAL3) target.title else target.title.uppercase(),
                style = MaterialTheme.typography.titleMedium,
                color = wb.ink
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .selectableGroup()
            ) {
                Text(
                    text = "Current action: ${target.current.label}.",
                    style = MaterialTheme.typography.bodySmall,
                    color = wb.muted
                )
                SHARED_TOUCH_ACTION_GROUPS.forEach { (heading, actions) ->
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = if (style == AppInterfaceStyle.MATERIAL3) {
                            heading.lowercase().replaceFirstChar { it.uppercase() }
                        } else {
                            heading
                        },
                        style = headingStyle,
                        color = wb.muted
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    actions.forEachIndexed { index, action ->
                        val isCurrent = action == target.current
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 48.dp)
                                .selectable(
                                    selected = isCurrent,
                                    role = Role.RadioButton,
                                    onClick = {
                                        target.apply(action)
                                        onDismiss()
                                    }
                                )
                                .padding(horizontal = 8.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = action.label,
                                style = MaterialTheme.typography.bodyMedium,
                                color = wb.ink
                            )
                            Text(
                                text = if (isCurrent) {
                                    if (style == AppInterfaceStyle.MATERIAL3) "Current" else "CURRENT"
                                } else {
                                    "›"
                                },
                                style = headingStyle,
                                color = when {
                                    isCurrent && focusMode -> wb.ink
                                    isCurrent -> wb.redText
                                    else -> wb.muted
                                },
                                maxLines = 1
                            )
                        }
                        if (index < actions.lastIndex) {
                            HorizontalDivider(thickness = 1.dp, color = wb.hairline)
                        }
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss, shape = buttonShape) {
                Text(
                    text = if (style == AppInterfaceStyle.MATERIAL3) "Cancel" else "CANCEL",
                    style = MaterialTheme.typography.labelLarge,
                    color = wb.ink
                )
            }
        }
    )
}

@Composable
fun SharedResetDspDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val wb = WaybillTheme.colors
    val style = LocalInterfaceStyle.current
    val dialogShape = MaterialTheme.shapes.large
    val buttonShape = MaterialTheme.shapes.small

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = dialogShape,
        containerColor = if (style == AppInterfaceStyle.MATERIAL3) MaterialTheme.colorScheme.surfaceContainerHigh else wb.paper,
        titleContentColor = wb.ink,
        textContentColor = wb.ink,
        title = {
            Text(
                text = if (style == AppInterfaceStyle.MATERIAL3) "Reset DSP?" else "RESET DSP",
                style = MaterialTheme.typography.titleMedium,
                color = wb.ink
            )
        },
        text = {
            Text(
                text = "Flatten all 10 EQ bands to 0 dB and return to Reference Flat? This replaces the current curve.",
                style = MaterialTheme.typography.bodyMedium,
                color = wb.muted
            )
        },
        confirmButton = {
            TextButton(onClick = onConfirm, shape = buttonShape) {
                Text(
                    text = if (style == AppInterfaceStyle.MATERIAL3) "Reset" else "RESET DSP",
                    style = MaterialTheme.typography.labelLarge,
                    color = wb.error
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, shape = buttonShape) {
                Text(
                    text = if (style == AppInterfaceStyle.MATERIAL3) "Cancel" else "CANCEL",
                    style = MaterialTheme.typography.labelLarge,
                    color = wb.ink
                )
            }
        }
    )
}
