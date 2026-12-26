package com.ourkode.tozocontrol.ui.main

import android.bluetooth.BluetoothManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavKey
import com.ourkode.tozocontrol.Equalizer
import com.ourkode.tozocontrol.Settings
import com.ourkode.tozocontrol.data.AppInterfaceStyle
import com.ourkode.tozocontrol.data.NoiseMode
import com.ourkode.tozocontrol.data.TouchAction
import com.ourkode.tozocontrol.data.TouchConfig
import com.ourkode.tozocontrol.theme.*
import com.ourkode.tozocontrol.ui.main.styles.DeckMainHost
import com.ourkode.tozocontrol.ui.main.styles.Material3MainHost
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

// ============================================================
// Equalizer Constants & Sound Profiles
// ============================================================

val FREQ_LABELS = listOf("31", "62", "125", "250", "500", "1k", "2k", "4k", "8k", "16k")

val PRESET_MAP = mapOf(
    "Reference Flat" to listOf(0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f),
    "Harman Target" to listOf(3.5f, 3.0f, 1.5f, 0.0f, 0.0f, 1.5f, 3.0f, 1.5f, -0.5f, 1.0f),
    "Diffuse Field" to listOf(-1.5f, -1.0f, 0.0f, 0.0f, 0.0f, 2.0f, 3.5f, 2.5f, 1.0f, 1.5f),
    "Vocal Clarity" to listOf(-2.0f, -1.5f, -0.5f, 0.5f, 1.5f, 3.0f, 3.5f, 2.0f, -1.0f, 0.5f),
    "Warm Punch" to listOf(4.0f, 3.5f, 2.5f, 1.0f, 0.5f, 0.0f, 0.5f, 0.0f, -1.5f, 0.0f),
    // Backward compatibility aliases for stored settings and remote hardware sync
    "Flat" to listOf(0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f),
    "Bass +" to listOf(4.0f, 3.5f, 2.5f, 1.0f, 0.5f, 0.0f, 0.5f, 0.0f, -1.5f, 0.0f),
    "Bass Boost" to listOf(4.0f, 3.5f, 2.5f, 1.0f, 0.5f, 0.0f, 0.5f, 0.0f, -1.5f, 0.0f),
    "Treble +" to listOf(-1.5f, -1.0f, 0.0f, 0.0f, 0.0f, 2.0f, 3.5f, 2.5f, 1.0f, 1.5f),
    "Treble Boost" to listOf(-1.5f, -1.0f, 0.0f, 0.0f, 0.0f, 2.0f, 3.5f, 2.5f, 1.0f, 1.5f),
    "Vocal" to listOf(-2.0f, -1.5f, -0.5f, 0.5f, 1.5f, 3.0f, 3.5f, 2.0f, -1.0f, 0.5f),
    "Vocal Focus" to listOf(-2.0f, -1.5f, -0.5f, 0.5f, 1.5f, 3.0f, 3.5f, 2.0f, -1.0f, 0.5f),
    "Acoustic" to listOf(3.5f, 3.0f, 1.5f, 0.0f, 0.0f, 1.5f, 3.0f, 1.5f, -0.5f, 1.0f)
)

val PRESET_NAMES = listOf(
    "Reference Flat",
    "Harman Target",
    "Diffuse Field",
    "Vocal Clarity",
    "Warm Punch",
    "Custom"
)

enum class MainDestination {
    CONTROLS,
    EQUALIZER
}

private val NOISE_MODE_CELLS = listOf(
    Triple(NoiseMode.NORMAL, "NORMAL", "Normal"),
    Triple(NoiseMode.ANC, "ANC", "ANC"),
    Triple(NoiseMode.TRANSPARENCY, "PASS", "Transparency pass-through"),
    Triple(NoiseMode.REDUCE_WIND, "WIND", "Wind reduction"),
    Triple(NoiseMode.LEISURE, "LEISURE", "Leisure")
)

private val NoiseMode.shortCode: String
    get() = when (this) {
        NoiseMode.NORMAL -> "NORMAL"
        NoiseMode.ANC -> "ANC"
        NoiseMode.TRANSPARENCY -> "PASS"
        NoiseMode.REDUCE_WIND -> "WIND"
        NoiseMode.LEISURE -> "LEISURE"
    }

private val NoiseMode.fullName: String
    get() = when (this) {
        NoiseMode.NORMAL -> "Normal"
        NoiseMode.ANC -> "ANC"
        NoiseMode.TRANSPARENCY -> "Transparency"
        NoiseMode.REDUCE_WIND -> "Wind Reduction"
        NoiseMode.LEISURE -> "Leisure"
    }

private fun formatDb(value: Float): String {
    val v = if (value == 0f) 0f else value
    return String.format(Locale.US, "%s%.1f", if (v > 0f) "+" else "", v)
}

private fun formatFreq(freqLabel: String): String {
    return if (freqLabel.endsWith("k")) "${freqLabel.removeSuffix("k")} KHZ" else "$freqLabel HZ"
}

@Composable
private fun fittedSp(baseSp: Float, maxScale: Float): TextUnit {
    val fontScale = LocalDensity.current.fontScale.coerceAtLeast(1f)
    return (baseSp * minOf(1f, maxScale / fontScale)).sp
}

// ============================================================
// MainScreen entry points
// ============================================================

@Composable
fun MainScreen(
    destination: MainDestination = MainDestination.CONTROLS,
    showWorkspace: Boolean = false,
    onNavigate: (NavKey) -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: MainScreenViewModel = viewModel(),
    controller: MainScreenController? = null
) {
    val ctrl = controller ?: rememberMainScreenController(viewModel)
    val wb = WaybillTheme.colors

    when (LocalInterfaceStyle.current) {
        AppInterfaceStyle.MATERIAL3 -> {
            Material3MainHost(
                controller = ctrl,
                destination = destination,
                showWorkspace = showWorkspace,
                onNavigate = onNavigate,
                modifier = modifier
            )
        }
        AppInterfaceStyle.DECK -> {
            DeckMainHost(
                controller = ctrl,
                destination = destination,
                showWorkspace = showWorkspace,
                onNavigate = onNavigate,
                modifier = modifier
            )
        }
        AppInterfaceStyle.WAYBILL -> {
            when {
                showWorkspace -> {
                    WideWorkspace(
                        controller = ctrl,
                        modifier = modifier.background(wb.paper)
                    )
                }
                destination == MainDestination.EQUALIZER -> {
                    EqualizerScreen(
                        controller = ctrl,
                        modifier = modifier.background(wb.paper)
                    )
                }
                else -> {
                    ControlsScreen(
                        controller = ctrl,
                        onNavigate = onNavigate,
                        modifier = modifier.background(wb.paper)
                    )
                }
            }
        }
    }
}

// ============================================================
// Screens
// ============================================================

@Composable
private fun ControlsScreen(
    controller: MainScreenController,
    onNavigate: (NavKey) -> Unit,
    modifier: Modifier = Modifier
) {
    val wb = WaybillTheme.colors
    val focusMode = LocalFocusMode.current
    val motionEnabled = rememberMotionEnabled()
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        BrandBar()
        ControlsSections(
            controller = controller,
            showEqualizerSummary = true,
            onOpenEqualizer = { onNavigate(Equalizer) }
        )
        AnimatedVisibility(
            visible = !focusMode,
            enter = waybillCollapseEnter(motionEnabled),
            exit = waybillCollapseExit(motionEnabled)
        ) {
            AppFooter()
        }
        Spacer(modifier = Modifier.height(if (focusMode) 12.dp else 24.dp))
    }
}

@Composable
private fun EqualizerScreen(
    controller: MainScreenController,
    modifier: Modifier = Modifier
) {
    val focusMode = LocalFocusMode.current
    val motionEnabled = rememberMotionEnabled()
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(WaybillTheme.colors.paper)
            .verticalScroll(rememberScrollState())
    ) {
        BrandBar()
        EqualizerBody(
            controller = controller,
            modifier = Modifier.fillMaxWidth()
        )
        AnimatedVisibility(
            visible = !focusMode,
            enter = waybillCollapseEnter(motionEnabled),
            exit = waybillCollapseExit(motionEnabled)
        ) {
            AppFooter()
        }
        Spacer(modifier = Modifier.height(if (focusMode) 12.dp else 24.dp))
    }
}

@Composable
private fun WideWorkspace(
    controller: MainScreenController,
    modifier: Modifier = Modifier
) {
    val wb = WaybillTheme.colors
    val focusMode = LocalFocusMode.current
    val motionEnabled = rememberMotionEnabled()
    Column(modifier = modifier.fillMaxSize()) {
        BrandBar()
        Row(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .verticalScroll(rememberScrollState())
            ) {
                ControlsSections(
                    controller = controller,
                    showEqualizerSummary = false,
                    onOpenEqualizer = {}
                )
                AnimatedVisibility(
                    visible = !focusMode,
                    enter = waybillCollapseEnter(motionEnabled),
                    exit = waybillCollapseExit(motionEnabled)
                ) {
                    AppFooter()
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(1.dp)
                    .background(wb.ink)
            )
            Column(
                modifier = Modifier
                    .weight(1.2f)
                    .fillMaxHeight()
                    .verticalScroll(rememberScrollState())
            ) {
                EqualizerBody(
                    controller = controller,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

// ============================================================
// Shared chrome
// ============================================================

@Composable
private fun BrandBar(modifier: Modifier = Modifier) {
    val wb = WaybillTheme.colors
    val focusMode = LocalFocusMode.current
    val brandStyle = WaybillLabelStyle.copy(
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.3.sp
    )

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = "TOZO CONTROL",
            style = brandStyle,
            color = wb.ink,
            maxLines = 1,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        )
        HorizontalDivider(color = wb.ink, thickness = if (focusMode) 1.dp else 2.dp)
    }
}

@Composable
private fun InkRule(
    thickness: Dp = 1.dp,
    color: Color = WaybillTheme.colors.ink
) {
    HorizontalDivider(color = color, thickness = thickness)
}

@Composable
private fun AppFooter(modifier: Modifier = Modifier) {
    val wb = WaybillTheme.colors
    val context = LocalContext.current
    val appVersion = remember {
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

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "TOZO CONTROL · v$appVersion",
            style = WaybillLabelStyle.copy(fontWeight = FontWeight.Bold),
            color = wb.muted,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = "OPEN SOURCE BLE COMPANION · GPL-3.0 · UNOFFICIAL",
            style = WaybillLabelStyle.copy(letterSpacing = 0.5.sp),
            color = wb.muted,
            textAlign = TextAlign.Center
        )
    }
}

// ============================================================
// Controls destination sections
// ============================================================

@Composable
private fun ControlsSections(
    controller: MainScreenController,
    showEqualizerSummary: Boolean,
    onOpenEqualizer: () -> Unit,
    modifier: Modifier = Modifier
) {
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
    val focusMode = LocalFocusMode.current
    val motionEnabled = rememberMotionEnabled()

    Column(modifier = modifier.fillMaxWidth()) {
        DeviceBlock(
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
            onConnectClick = {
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
            }
        )

        InkRule(thickness = 2.dp)
        AnimatedVisibility(
            visible = !focusMode,
            enter = waybillCollapseEnter(motionEnabled),
            exit = waybillCollapseExit(motionEnabled)
        ) {
            WaybillStrip(
                isConnected = isConnected,
                isConnecting = isConnecting,
                isBtActive = isBtActive,
                currentNoiseMode = currentNoiseMode,
                batteryLeft = batteryLeft,
                batteryRight = batteryRight,
                isGameMode = isGameMode,
                isGameModePending = isGameModePending
            )
        }

        NoiseSection(
            currentMode = currentNoiseMode,
            isConnected = isConnected,
            isPending = isNoisePending,
            onSelectMode = { vm.setNoiseMode(it) }
        )

        GameModeSection(
            isGameMode = isGameMode,
            isConnected = isConnected,
            isPending = isGameModePending,
            onToggle = { vm.setGameMode(it) }
        )

        if (showEqualizerSummary) {
            EqualizerSummarySection(
                activePreset = controller.activePreset,
                eqGains = controller.eqGains,
                isConnected = isConnected,
                isPending = isEqPending,
                onOpenEqualizer = onOpenEqualizer
            )
        }

        TouchControlsSection(
            touchConfig = touchConfig,
            isConnected = isConnected,
            onUpdateConfig = { vm.setTouchConfig(it) }
        )

        DeviceActionsSection(
            isConnected = isConnected,
            onResetDsp = { controller.resetDsp() }
        )
    }
}

// ============================================================
// Device block + link stamp
// ============================================================

@Composable
private fun DeviceBlock(
    deviceName: String,
    macAddress: String,
    firmwareVersion: String,
    batteryLeft: Int,
    batteryRight: Int,
    isConnected: Boolean,
    isConnecting: Boolean,
    isBtActive: Boolean,
    statusText: String,
    onConnectClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val wb = WaybillTheme.colors
    val haptic = LocalHapticFeedback.current
    val hapticEnabled = LocalHapticEnabled.current
    val focusMode = LocalFocusMode.current

    val stampText = when {
        isConnected -> "LINKED"
        isConnecting -> "LINKING"
        !isBtActive -> "BT OFF"
        else -> "OFFLINE"
    }
    val stampColor = when {
        isConnected -> wb.green
        isConnecting -> wb.amber
        !isBtActive -> wb.error
        else -> wb.offline
    }
    val subtitle = when {
        focusMode -> {
            if (!isConnected) ""
            else if (batteryLeft > 0 || batteryRight > 0) {
                val l = if (batteryLeft > 0) "$batteryLeft%" else "--"
                val r = if (batteryRight > 0) "$batteryRight%" else "--"
                "L $l · R $r"
            } else {
                "CONNECTED"
            }
        }
        isConnected -> {
            val addr = if (macAddress.isNotBlank() && macAddress != "Auto-Discovery") {
                macAddress
            } else {
                "CONNECTED"
            }
            if (firmwareVersion.isNotBlank()) "$addr · FW $firmwareVersion" else addr
        }
        isConnecting -> statusText.ifBlank { "SCANNING" }
        !isBtActive -> "BLUETOOTH DISABLED"
        statusText.isNotBlank() && !statusText.equals("Disconnected", ignoreCase = true) &&
            !statusText.contains("Bluetooth is off", ignoreCase = true) -> statusText
        else -> "NOT LINKED"
    }.uppercase()

    val actionLabel = when {
        isConnected -> "DISCONNECT"
        !isBtActive -> "ENABLE BT"
        else -> "CONNECT"
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(
                start = 16.dp,
                end = 16.dp,
                top = if (focusMode) 10.dp else 14.dp,
                bottom = if (focusMode) 8.dp else 12.dp
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
            Text(
                text = deviceName.uppercase(),
                style = if (focusMode) MaterialTheme.typography.titleLarge else MaterialTheme.typography.headlineMedium,
                color = wb.ink,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            if (subtitle.isNotEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = subtitle,
                    style = WaybillLabelStyle,
                    color = wb.muted,
                    maxLines = if (focusMode) 1 else 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Column(horizontalAlignment = Alignment.End) {
            Box(
                modifier = Modifier
                    .border(2.dp, stampColor)
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = stampText,
                    style = WaybillLabelStyle.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.2.sp
                    ),
                    color = stampColor,
                    maxLines = 1
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedButton(
                onClick = {
                    haptic.performIf(hapticEnabled, HapticFeedbackType.LongPress)
                    onConnectClick()
                },
                shape = RectangleShape,
                border = BorderStroke(1.dp, wb.ink),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = wb.ink),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
            ) {
                if (isConnecting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(12.dp),
                        strokeWidth = 2.dp,
                        color = wb.ink
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("LINKING", style = MaterialTheme.typography.labelLarge)
                } else {
                    Text(actionLabel, style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

// ============================================================
// Waybill strip — fixed cells, restyle in place
// ============================================================

@Composable
private fun WaybillStrip(
    isConnected: Boolean,
    isConnecting: Boolean,
    isBtActive: Boolean,
    currentNoiseMode: NoiseMode,
    batteryLeft: Int,
    batteryRight: Int,
    isGameMode: Boolean,
    isGameModePending: Boolean,
    modifier: Modifier = Modifier
) {
    val wb = WaybillTheme.colors

    val linkValue: String
    val linkColor: Color
    val linkDescription: String
    when {
        isConnected -> {
            linkValue = currentNoiseMode.shortCode
            linkColor = wb.blue
            linkDescription = "Link status: linked, ${currentNoiseMode.fullName} mode active"
        }
        isConnecting -> {
            linkValue = "LINK…"
            linkColor = wb.amber
            linkDescription = "Link status: linking"
        }
        !isBtActive -> {
            linkValue = "NO BT"
            linkColor = wb.error
            linkDescription = "Link status: Bluetooth disabled"
        }
        else -> {
            linkValue = "OFF"
            linkColor = wb.offline
            linkDescription = "Link status: offline"
        }
    }

    val leftHasReading = isConnected && batteryLeft > 0
    val rightHasReading = isConnected && batteryRight > 0
    val leftColor = when {
        !leftHasReading -> wb.offline
        batteryLeft <= 20 -> wb.error
        batteryLeft <= 35 -> wb.amber
        else -> wb.ink
    }
    val rightColor = when {
        !rightHasReading -> wb.offline
        batteryRight <= 20 -> wb.error
        batteryRight <= 35 -> wb.amber
        else -> wb.ink
    }

    val gameValue = when {
        isConnected && isGameModePending -> "SYNC"
        isConnected && isGameMode -> "ON"
        else -> "OFF"
    }
    val gameColor = when {
        isConnected && isGameModePending -> wb.amber
        isConnected && isGameMode -> wb.redText
        else -> wb.offline
    }
    val motionEnabled = rememberMotionEnabled()
    val animatedLinkColor by animateWaybillColor(linkColor, motionEnabled, 180, "linkColor")
    val animatedLeftColor by animateWaybillColor(leftColor, motionEnabled, 180, "leftColor")
    val animatedRightColor by animateWaybillColor(rightColor, motionEnabled, 180, "rightColor")
    val animatedGameColor by animateWaybillColor(gameColor, motionEnabled, 180, "gameColor")

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
        ) {
            WaybillCell(
                label = "LINK/MODE",
                value = linkValue,
                valueColor = animatedLinkColor,
                unit = null,
                contentDescription = linkDescription,
                modifier = Modifier.weight(1.25f)
            )
            WaybillCellDivider()
            WaybillCell(
                label = "LEFT",
                value = if (leftHasReading) "$batteryLeft" else "--",
                valueColor = animatedLeftColor,
                unit = if (leftHasReading) "%" else null,
                contentDescription = if (leftHasReading) {
                    "Left earbud battery $batteryLeft percent"
                } else {
                    "Left earbud battery unavailable"
                },
                modifier = Modifier.weight(1f)
            )
            WaybillCellDivider()
            WaybillCell(
                label = "RIGHT",
                value = if (rightHasReading) "$batteryRight" else "--",
                valueColor = animatedRightColor,
                unit = if (rightHasReading) "%" else null,
                contentDescription = if (rightHasReading) {
                    "Right earbud battery $batteryRight percent"
                } else {
                    "Right earbud battery unavailable"
                },
                modifier = Modifier.weight(1f)
            )
            WaybillCellDivider()
            WaybillCell(
                label = "GAME",
                value = gameValue,
                valueColor = animatedGameColor,
                unit = null,
                contentDescription = when {
                    isConnected && isGameModePending -> "Game mode syncing"
                    isConnected && isGameMode -> "Game mode on"
                    else -> "Game mode off"
                },
                modifier = Modifier.weight(0.9f)
            )
        }
        HorizontalDivider(color = wb.ink, thickness = 2.dp)
    }
}

@Composable
private fun WaybillCellDivider() {
    Box(
        modifier = Modifier
            .width(1.dp)
            .fillMaxHeight()
            .background(WaybillTheme.colors.ink)
    )
}

@Composable
private fun WaybillCell(
    label: String,
    value: String,
    valueColor: Color,
    unit: String?,
    contentDescription: String,
    modifier: Modifier = Modifier
) {
    val wb = WaybillTheme.colors
    Column(
        modifier = modifier
            .fillMaxHeight()
            .background(wb.paper)
            .padding(horizontal = 10.dp, vertical = 9.dp)
            .semantics(mergeDescendants = true) {
                this.contentDescription = contentDescription
            }
    ) {
        Text(
            text = label,
            style = WaybillLabelStyle.copy(
                fontSize = fittedSp(11f, 1.12f),
                letterSpacing = 0.4.sp,
                lineHeight = 14.sp
            ),
            color = wb.muted,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Clip
        )
        Spacer(modifier = Modifier.height(3.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text = value,
                style = WaybillValueStyle.copy(
                    fontSize = fittedSp(22f, 1.0f),
                    lineHeight = 24.sp
                ),
                color = valueColor,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Clip
            )
            if (unit != null) {
                Text(
                    text = unit,
                    style = WaybillLabelStyle.copy(
                        fontSize = fittedSp(11f, 1.08f),
                        lineHeight = 13.sp
                    ),
                    color = wb.muted,
                    modifier = Modifier.padding(start = 1.dp, bottom = 2.dp),
                    maxLines = 1
                )
            }
        }
    }
}

// ============================================================
// Noise control — five-cell ruled grid
// ============================================================

@Composable
private fun NoiseSection(
    currentMode: NoiseMode,
    isConnected: Boolean,
    isPending: Boolean,
    onSelectMode: (NoiseMode) -> Unit,
    modifier: Modifier = Modifier
) {
    val wb = WaybillTheme.colors
    val haptic = LocalHapticFeedback.current
    val hapticEnabled = LocalHapticEnabled.current
    val focusMode = LocalFocusMode.current
    val motionEnabled = rememberMotionEnabled()

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = 16.dp,
                    end = 16.dp,
                    top = if (focusMode) 9.dp else 10.dp,
                    bottom = if (focusMode) 7.dp else 9.dp
                ),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "NOISE CONTROL",
                style = WaybillLabelStyle.copy(
                    fontWeight = if (focusMode) FontWeight.Medium else FontWeight.Bold,
                    letterSpacing = 1.1.sp
                ),
                color = if (focusMode) wb.muted else wb.ink
            )
            if (!focusMode) {
                val stateText = when {
                    isPending -> "SWITCHING"
                    !isConnected -> "OFFLINE"
                    else -> "ACTIVE: ${currentMode.shortCode}"
                }
                val stateColor = when {
                    isPending -> wb.amber
                    !isConnected -> wb.offline
                    else -> wb.redText
                }
                Text(
                    text = stateText,
                    style = WaybillLabelStyle.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp),
                    color = stateColor,
                    maxLines = 1
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .border(1.dp, wb.ink)
                .height(IntrinsicSize.Min)
                .selectableGroup()
        ) {
            NOISE_MODE_CELLS.forEachIndexed { index, (mode, shortLabel, fullLabel) ->
                val isSelected = isConnected && currentMode == mode
                val enabled = isConnected && !isPending
                val targetBg = when {
                    isSelected && focusMode -> wb.ink
                    isSelected -> wb.red
                    else -> wb.paper
                }
                val targetFg = when {
                    isSelected && focusMode -> wb.paper
                    isSelected -> wb.onRed
                    enabled -> wb.ink
                    else -> wb.muted
                }
                val bg by animateWaybillColor(targetBg, motionEnabled, 150, "noiseCellBg")
                val fg by animateWaybillColor(targetFg, motionEnabled, 150, "noiseCellFg")
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .defaultMinSize(minHeight = 56.dp)
                        .background(bg)
                        .selectable(
                            selected = isSelected,
                            enabled = enabled,
                            role = Role.RadioButton,
                            onClick = {
                                haptic.performIf(hapticEnabled, HapticFeedbackType.LongPress)
                                onSelectMode(mode)
                            }
                        )
                        .semantics {
                            contentDescription = "$fullLabel noise mode"
                        }
                        .padding(horizontal = 2.dp, vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = shortLabel,
                        style = WaybillLabelStyle.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = fittedSp(11f, 1.06f),
                            letterSpacing = 0.2.sp,
                            lineHeight = 14.sp
                        ),
                        color = fg,
                        maxLines = 1,
                        softWrap = false,
                        textAlign = TextAlign.Center
                    )
                }
                if (index < NOISE_MODE_CELLS.lastIndex) {
                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .fillMaxHeight()
                            .background(wb.ink)
                    )
                }
            }
        }
        if (!focusMode) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "NORMAL off · ANC cancels · PASS lets ambient in · WIND cuts roar · LEISURE relaxed ANC",
                style = WaybillLabelStyle.copy(fontSize = 11.sp, letterSpacing = 0.2.sp, lineHeight = 15.sp),
                color = wb.muted,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        InkRule()
    }
}

// ============================================================
// Game mode row
// ============================================================

@Composable
private fun GameModeSection(
    isGameMode: Boolean,
    isConnected: Boolean,
    isPending: Boolean,
    onToggle: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val wb = WaybillTheme.colors
    val haptic = LocalHapticFeedback.current
    val hapticEnabled = LocalHapticEnabled.current
    val focusMode = LocalFocusMode.current

    val subText = when {
        isPending -> "SYNCING…"
        !isConnected -> "CONNECT TO TOGGLE"
        isGameMode -> "LOW LATENCY · 45 MS BUFFER"
        else -> "STANDARD LATENCY"
    }
    val showSubText = !focusMode || isPending || !isConnected
    val subColor = when {
        isPending -> wb.amber
        else -> wb.muted
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .toggleable(
                    value = isGameMode && isConnected,
                    enabled = isConnected && !isPending,
                    role = Role.Switch,
                    onValueChange = { checked ->
                        haptic.performIf(hapticEnabled, HapticFeedbackType.LongPress)
                        onToggle(checked)
                    }
                )
                .padding(horizontal = 16.dp, vertical = if (focusMode) 6.dp else 10.dp)
                .defaultMinSize(minHeight = if (focusMode) 52.dp else 56.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                Text(
                    text = "GAME MODE",
                    style = if (focusMode) MaterialTheme.typography.titleMedium else MaterialTheme.typography.titleLarge,
                    color = wb.ink
                )
                if (showSubText) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = subText,
                        style = WaybillLabelStyle.copy(letterSpacing = 0.7.sp),
                        color = subColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            WaybillSwitch(
                checked = isGameMode && isConnected,
                enabled = isConnected && !isPending,
                checkedTrackColor = if (focusMode) wb.ink else wb.red,
                checkedThumbColor = if (focusMode) wb.paper else wb.onRed,
                onCheckedChange = null
            )
        }
        InkRule()
    }
}

// ============================================================
// Equalizer summary on Controls
// ============================================================

@Composable
private fun EqualizerSummarySection(
    activePreset: String,
    eqGains: List<Float>,
    isConnected: Boolean,
    isPending: Boolean,
    onOpenEqualizer: () -> Unit,
    modifier: Modifier = Modifier
) {
    val wb = WaybillTheme.colors
    val haptic = LocalHapticFeedback.current
    val hapticEnabled = LocalHapticEnabled.current
    val focusMode = LocalFocusMode.current
    val motionEnabled = rememberMotionEnabled()

    Column(modifier = modifier.fillMaxWidth()) {
        AnimatedContent(
            targetState = focusMode,
            transitionSpec = {
                if (motionEnabled) {
                    fadeIn(
                        animationSpec = tween(180, delayMillis = 30, easing = FastOutSlowInEasing)
                    ) togetherWith fadeOut(
                        animationSpec = tween(110, easing = FastOutSlowInEasing)
                    )
                } else {
                    fadeIn(animationSpec = snap()) togetherWith fadeOut(animationSpec = snap())
                }
            },
            label = "equalizerSummary"
        ) { focused ->
        if (focused) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 6.dp)
                    .defaultMinSize(minHeight = 56.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                    Text(
                        text = "EQUALIZER",
                        style = WaybillLabelStyle.copy(
                            fontWeight = FontWeight.Medium,
                            letterSpacing = 1.1.sp
                        ),
                        color = wb.muted
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = activePreset.uppercase(),
                        style = MaterialTheme.typography.titleMedium,
                        color = wb.ink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                OutlinedButton(
                    onClick = {
                        haptic.performIf(hapticEnabled, HapticFeedbackType.LongPress)
                        onOpenEqualizer()
                    },
                    shape = RectangleShape,
                    border = BorderStroke(1.dp, wb.ink),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = wb.ink),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                ) {
                    Text(
                        text = "OPEN EQ",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        } else {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 9.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "EQUALIZER",
                        style = WaybillLabelStyle.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.1.sp),
                        color = wb.ink
                    )
                    Text(
                        text = when {
                            isPending -> "SYNCING"
                            !isConnected -> "OFFLINE"
                            else -> "10 BAND · ±10 DB"
                        },
                        style = WaybillLabelStyle.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp),
                        color = when {
                            isPending -> wb.amber
                            !isConnected -> wb.offline
                            else -> wb.muted
                        },
                        maxLines = 1
                    )
                }

                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, bottom = 10.dp)
                ) {
                    // Keep the mini plot from crowding the preset title on 320dp phones.
                    val plotWidth = (maxWidth * 0.32f).coerceIn(88.dp, 124.dp)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top
                    ) {
                        MiniEqPlot(
                            gains = eqGains,
                            modifier = Modifier
                                .width(plotWidth)
                                .height(64.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = activePreset.uppercase(),
                            style = MaterialTheme.typography.titleLarge,
                            color = wb.ink,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        PresetChipStrip(activePreset = activePreset)
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = {
                                haptic.performIf(hapticEnabled, HapticFeedbackType.LongPress)
                                onOpenEqualizer()
                            },
                            shape = RectangleShape,
                            border = BorderStroke(1.dp, wb.ink),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = wb.ink),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                            modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                        ) {
                            Text(
                                text = "OPEN EQ",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
                }
            }
        }
        }
        InkRule()
    }
}

@Composable
private fun MiniEqPlot(
    gains: List<Float>,
    modifier: Modifier = Modifier
) {
    val wb = WaybillTheme.colors
    val curvePath = remember { Path() }

    Canvas(
        modifier = modifier
            .background(wb.paper)
            .border(1.dp, wb.ink)
    ) {
        val gridColor = wb.ink.copy(alpha = 0.14f)
        val stepX = 16.dp.toPx()
        var x = stepX
        while (x < size.width) {
            drawLine(
                color = gridColor,
                start = Offset(x, 0f),
                end = Offset(x, size.height),
                strokeWidth = 1.dp.toPx()
            )
            x += stepX
        }
        val rows = 4
        val stepY = size.height / rows
        for (i in 1 until rows) {
            val y = stepY * i
            drawLine(
                color = gridColor,
                start = Offset(0f, y),
                end = Offset(size.width, y),
                strokeWidth = 1.dp.toPx()
            )
        }

        val padX = 3.dp.toPx()
        val padY = 5.dp.toPx()
        val usableW = (size.width - padX * 2f).coerceAtLeast(1f)
        val usableH = (size.height - padY * 2f).coerceAtLeast(1f)
        val zeroY = size.height / 2f

        curvePath.reset()
        for (i in 0 until 10) {
            val gain = gains.getOrElse(i) { 0f }.coerceIn(-10f, 10f)
            val px = padX + usableW * (i / 9f)
            val py = zeroY - (gain / 10f) * (usableH / 2f)
            if (i == 0) curvePath.moveTo(px, py) else curvePath.lineTo(px, py)
        }
        drawPath(
            path = curvePath,
            color = wb.red,
            style = Stroke(
                width = 2.dp.toPx(),
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )
    }
}

@Composable
private fun PresetChipStrip(
    activePreset: String,
    modifier: Modifier = Modifier
) {
    val wb = WaybillTheme.colors
    val motionEnabled = rememberMotionEnabled()
    val activeIndex = PRESET_NAMES.indexOf(activePreset).let { if (it < 0) 0 else it }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(10.dp)
            .semantics {
                contentDescription = "Preset ${activeIndex + 1} of ${PRESET_NAMES.size}: $activePreset"
            },
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        PRESET_NAMES.forEachIndexed { index, _ ->
            val segmentColor by animateWaybillColor(
                targetValue = if (index == activeIndex) wb.red else wb.hairline,
                motionEnabled = motionEnabled,
                durationMillis = 180,
                label = "presetSegment"
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .background(segmentColor)
            )
        }
    }
}

// ============================================================
// Touch controls
// ============================================================

private data class TouchEditTarget(
    val title: String,
    val current: TouchAction,
    val apply: (TouchAction) -> Unit
)

private val TOUCH_ACTION_GROUPS = listOf(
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

@Composable
private fun TouchControlsSection(
    touchConfig: TouchConfig,
    isConnected: Boolean,
    onUpdateConfig: (TouchConfig) -> Unit,
    modifier: Modifier = Modifier
) {
    val wb = WaybillTheme.colors
    val focusMode = LocalFocusMode.current
    var selectedEarbud by remember { mutableIntStateOf(0) }
    var editingGesture by remember { mutableStateOf<TouchEditTarget?>(null) }

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 9.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "TOUCH CONTROLS",
                style = WaybillLabelStyle.copy(
                    fontWeight = if (focusMode) FontWeight.Medium else FontWeight.Bold,
                    letterSpacing = 1.1.sp
                ),
                color = if (focusMode) wb.muted else wb.ink
            )
            Row(
                modifier = Modifier
                    .border(1.dp, wb.ink)
                    .height(IntrinsicSize.Min)
                    .selectableGroup()
            ) {
                EarbudTab(
                    label = "LEFT",
                    isSelected = selectedEarbud == 0,
                    onClick = { selectedEarbud = 0 }
                )
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .fillMaxHeight()
                        .background(wb.ink)
                )
                EarbudTab(
                    label = "RIGHT",
                    isSelected = selectedEarbud == 1,
                    onClick = { selectedEarbud = 1 }
                )
            }
        }
        if (!focusMode) {
            Text(
                text = "Tap a gesture row to remap that earbud's touch action.",
                style = WaybillLabelStyle.copy(fontSize = 11.sp, letterSpacing = 0.3.sp, lineHeight = 15.sp),
                color = wb.muted,
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 9.dp)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .border(1.dp, wb.ink)
        ) {
            val rows: List<Triple<String, TouchAction, (TouchAction) -> Unit>> = if (selectedEarbud == 0) {
                listOf(
                    Triple("Single Tap", touchConfig.leftSingle) { action ->
                        onUpdateConfig(touchConfig.copy(leftSingle = action))
                    },
                    Triple("Double Tap", touchConfig.leftDouble) { action ->
                        onUpdateConfig(touchConfig.copy(leftDouble = action))
                    },
                    Triple("Triple Tap", touchConfig.leftTriple) { action ->
                        onUpdateConfig(touchConfig.copy(leftTriple = action))
                    },
                    Triple("Long Press", touchConfig.leftLong) { action ->
                        onUpdateConfig(touchConfig.copy(leftLong = action))
                    }
                )
            } else {
                listOf(
                    Triple("Single Tap", touchConfig.rightSingle) { action ->
                        onUpdateConfig(touchConfig.copy(rightSingle = action))
                    },
                    Triple("Double Tap", touchConfig.rightDouble) { action ->
                        onUpdateConfig(touchConfig.copy(rightDouble = action))
                    },
                    Triple("Triple Tap", touchConfig.rightTriple) { action ->
                        onUpdateConfig(touchConfig.copy(rightTriple = action))
                    },
                    Triple("Long Press", touchConfig.rightLong) { action ->
                        onUpdateConfig(touchConfig.copy(rightLong = action))
                    }
                )
            }

            rows.forEachIndexed { index, (gesture, action, applyAction) ->
                TouchSlotRow(
                    gesture = gesture,
                    action = action,
                    isConnected = isConnected,
                    onClick = {
                        val side = if (selectedEarbud == 0) "Left" else "Right"
                        editingGesture = TouchEditTarget("$side $gesture", action, applyAction)
                    }
                )
                if (index < rows.lastIndex) {
                    InkRule(thickness = 1.dp, color = wb.hairline)
                }
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        InkRule()
    }

    editingGesture?.let { target ->
        AlertDialog(
            onDismissRequest = { editingGesture = null },
            shape = RectangleShape,
            containerColor = wb.paper,
            titleContentColor = wb.ink,
            textContentColor = wb.ink,
            title = {
                Text(
                    text = target.title.uppercase(),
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
                        text = "Choose what this gesture does. Current action: ${target.current.label}.",
                        style = MaterialTheme.typography.bodySmall,
                        color = wb.muted
                    )
                    TOUCH_ACTION_GROUPS.forEach { (heading, actions) ->
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = heading,
                            style = WaybillLabelStyle.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp),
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
                                            editingGesture = null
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
                                if (isCurrent) {
                                    Text(
                                        text = "CURRENT",
                                        style = WaybillLabelStyle.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp),
                                        color = if (focusMode) wb.ink else wb.redText,
                                        maxLines = 1
                                    )
                                } else {
                                    Text(
                                        text = "›",
                                        style = WaybillLabelStyle.copy(fontWeight = FontWeight.Bold),
                                        color = wb.muted,
                                        maxLines = 1
                                    )
                                }
                            }
                            if (index < actions.lastIndex) {
                                InkRule(thickness = 1.dp, color = wb.hairline)
                            }
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(
                    onClick = { editingGesture = null },
                    shape = RectangleShape
                ) {
                    Text(
                        text = "CANCEL",
                        style = MaterialTheme.typography.labelLarge,
                        color = wb.ink
                    )
                }
            }
        )
    }
}

@Composable
private fun EarbudTab(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val wb = WaybillTheme.colors
    val haptic = LocalHapticFeedback.current
    val hapticEnabled = LocalHapticEnabled.current
    val motionEnabled = rememberMotionEnabled()
    val bg by animateWaybillColor(
        targetValue = if (isSelected) wb.ink else wb.paper,
        motionEnabled = motionEnabled,
        durationMillis = 150,
        label = "earbudTabBg"
    )
    val fg by animateWaybillColor(
        targetValue = if (isSelected) wb.paper else wb.ink,
        motionEnabled = motionEnabled,
        durationMillis = 150,
        label = "earbudTabFg"
    )
    Box(
        modifier = Modifier
            .defaultMinSize(minWidth = 60.dp, minHeight = 48.dp)
            .fillMaxHeight()
            .background(bg)
            .selectable(
                selected = isSelected,
                role = Role.RadioButton,
                onClick = {
                    haptic.performIf(hapticEnabled, HapticFeedbackType.LongPress)
                    onClick()
                }
            )
            .padding(horizontal = 10.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = WaybillLabelStyle.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.9.sp),
            color = fg,
            maxLines = 1
        )
    }
}

@Composable
private fun TouchSlotRow(
    gesture: String,
    action: TouchAction,
    isConnected: Boolean,
    onClick: () -> Unit
) {
    val wb = WaybillTheme.colors
    val focusMode = LocalFocusMode.current
    val haptic = LocalHapticFeedback.current
    val hapticEnabled = LocalHapticEnabled.current
    val contentColor = if (isConnected) wb.ink else wb.muted

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 60.dp)
            .clickable(
                enabled = isConnected,
                onClick = {
                    haptic.performIf(hapticEnabled, HapticFeedbackType.LongPress)
                    onClick()
                }
            )
            .semantics {
                role = Role.Button
                contentDescription = buildString {
                    append("$gesture: ${action.label}. ")
                    append(if (isConnected) "Tap to change action" else "Connect to remap")
                }
            }
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
            Text(
                text = gesture,
                style = MaterialTheme.typography.bodyLarge,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!focusMode || !isConnected) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = if (isConnected) "TAP TO CHANGE" else "CONNECT TO REMAP",
                    style = WaybillLabelStyle.copy(
                        fontSize = 11.sp,
                        letterSpacing = 0.5.sp,
                        lineHeight = 14.sp
                    ),
                    color = if (isConnected) wb.muted else wb.offline,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Row(
            modifier = Modifier
                .border(1.dp, if (isConnected) wb.ink else wb.hairline)
                .padding(horizontal = 9.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = action.label.uppercase(),
                style = WaybillLabelStyle.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.4.sp,
                    fontSize = 11.sp
                ),
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.widthIn(max = 148.dp)
            )
            if (isConnected) {
                Text(
                    text = " ›",
                    style = WaybillLabelStyle.copy(fontWeight = FontWeight.Bold, fontSize = 11.sp),
                    color = contentColor,
                    maxLines = 1
                )
            }
        }
    }
}

// ============================================================
// Device actions
// ============================================================

@Composable
private fun DeviceActionsSection(
    isConnected: Boolean,
    onResetDsp: () -> Unit,
    modifier: Modifier = Modifier
) {
    val wb = WaybillTheme.colors
    val focusMode = LocalFocusMode.current
    val haptic = LocalHapticFeedback.current
    val hapticEnabled = LocalHapticEnabled.current
    var showResetConfirm by remember { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = "DEVICE ACTIONS",
            style = WaybillLabelStyle.copy(
                fontWeight = if (focusMode) FontWeight.Medium else FontWeight.Bold,
                letterSpacing = 1.1.sp
            ),
            color = if (focusMode) wb.muted else wb.ink,
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 9.dp)
        )
        OutlinedButton(
            onClick = {
                haptic.performIf(hapticEnabled, HapticFeedbackType.LongPress)
                showResetConfirm = true
            },
            enabled = isConnected,
            shape = RectangleShape,
            border = BorderStroke(1.dp, if (isConnected) wb.ink else wb.hairline),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = wb.ink,
                disabledContentColor = wb.muted
            ),
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .defaultMinSize(minHeight = 48.dp)
        ) {
            Text("RESET DSP", style = MaterialTheme.typography.labelLarge, maxLines = 1)
        }
        Spacer(modifier = Modifier.height(12.dp))
        InkRule()
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            shape = RectangleShape,
            containerColor = wb.paper,
            titleContentColor = wb.ink,
            textContentColor = wb.ink,
            title = {
                Text(
                    text = "RESET DSP",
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
                TextButton(
                    onClick = {
                        showResetConfirm = false
                        onResetDsp()
                    },
                    shape = RectangleShape
                ) {
                    Text(
                        text = "RESET DSP",
                        style = MaterialTheme.typography.labelLarge,
                        color = wb.error
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showResetConfirm = false },
                    shape = RectangleShape
                ) {
                    Text(
                        text = "CANCEL",
                        style = MaterialTheme.typography.labelLarge,
                        color = wb.ink
                    )
                }
            }
        )
    }
}

// ============================================================
// Equalizer destination
// ============================================================

@Composable
private fun EqualizerBody(
    controller: MainScreenController,
    modifier: Modifier = Modifier
) {
    val vm = controller.viewModel
    val wb = WaybillTheme.colors
    val haptic = LocalHapticFeedback.current
    val hapticEnabled = LocalHapticEnabled.current
    val focusMode = LocalFocusMode.current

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
    val syncColor = when {
        isEqPending -> wb.amber
        !isConnected -> wb.offline
        isSynced -> wb.green
        else -> wb.amber
    }
    val syncCaption = when {
        isEqPending -> "SENDING CURVE TO EARBUD REGISTERS"
        !isConnected -> "OFFLINE · CURVE SAVED LOCALLY, APPLIES ON LINK"
        isSynced -> "HARDWARE CURVE MATCHES LOCAL SETTINGS"
        else -> "LOCAL CHANGES NOT YET SENT · TAP APPLY"
    }
    val focusCaption = when {
        isEqPending -> "SYNCING CURVE TO EARBUD"
        !isConnected -> "OFFLINE · CONNECT TO APPLY"
        isSynced -> "SYNCED WITH EARBUD"
        else -> "CHANGES NOT SENT · TAP APPLY"
    }
    val presetListState = rememberLazyListState()
    val presetCanScrollForward by remember {
        derivedStateOf { presetListState.canScrollForward }
    }
    val presetCanScrollBackward by remember {
        derivedStateOf { presetListState.canScrollBackward }
    }
    val activePresetIndex = PRESET_NAMES.indexOf(controller.activePreset).coerceAtLeast(0)
    LaunchedEffect(controller.activePreset) {
        presetListState.animateScrollToItem(activePresetIndex)
    }

    Column(modifier = modifier.fillMaxWidth()) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = 16.dp,
                    end = 16.dp,
                    top = if (focusMode) 8.dp else 12.dp,
                    bottom = if (focusMode) 8.dp else 10.dp
                ),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                Text(
                    text = "10-BAND DSP",
                    style = if (focusMode) MaterialTheme.typography.headlineMedium else MaterialTheme.typography.displayLarge,
                    color = wb.ink
                )
                if (!focusMode) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "31 HZ – 16 KHZ · ±10 DB",
                        style = WaybillLabelStyle,
                        color = wb.muted
                    )
                }
            }
            Box(
                modifier = Modifier
                    .border(2.dp, syncColor)
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = syncLabel,
                    style = WaybillLabelStyle.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.1.sp
                    ),
                    color = syncColor,
                    maxLines = 1
                )
            }
        }
        InkRule()

        // Preset strip — auto-scrolls to the active preset with a trailing scroll cue
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp)
        ) {
            LazyRow(
                state = presetListState,
                modifier = Modifier
                    .fillMaxWidth()
                    .selectableGroup(),
                contentPadding = PaddingValues(start = 16.dp, end = 32.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(PRESET_NAMES) { presetName ->
                    PresetChip(
                        presetName = presetName,
                        isSelected = controller.activePreset == presetName,
                        onClick = {
                            haptic.performIf(hapticEnabled, HapticFeedbackType.LongPress)
                            controller.selectPreset(presetName, isConnected, isEqPending)
                        }
                    )
                }
            }
            if (presetCanScrollBackward || presetCanScrollForward) {
                Box(modifier = Modifier.matchParentSize()) {
                    if (presetCanScrollBackward) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.CenterStart)
                                .fillMaxHeight()
                                .width(18.dp)
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(wb.paper, Color.Transparent)
                                    )
                                )
                        )
                    }
                    if (presetCanScrollForward) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.CenterEnd)
                                .fillMaxHeight()
                                .width(18.dp)
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(Color.Transparent, wb.paper)
                                    )
                                )
                        )
                    }
                }
            }
        }
        InkRule()

        // Interactive curve on real dB grid
        EqualizerCurve(
            eqGains = controller.eqGains,
            onGainChange = { index, value -> controller.updateGain(index, value) }
        )

        InkRule()

        // Apply / Reset
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = {
                    haptic.performIf(hapticEnabled, HapticFeedbackType.LongPress)
                    controller.resetFlat(isConnected, isEqPending)
                },
                shape = RectangleShape,
                border = BorderStroke(1.dp, wb.ink),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = wb.ink),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = 52.dp)
            ) {
                Text("RESET FLAT", style = MaterialTheme.typography.labelLarge, maxLines = 1)
            }
            Button(
                onClick = {
                    haptic.performIf(hapticEnabled, HapticFeedbackType.LongPress)
                    controller.applyEq()
                },
                enabled = isConnected && !isEqPending,
                shape = RectangleShape,
                border = BorderStroke(1.dp, if (isConnected && !isEqPending) wb.ink else wb.hairline),
                colors = ButtonDefaults.buttonColors(
                    containerColor = wb.ink,
                    contentColor = wb.paper,
                    disabledContainerColor = wb.paper,
                    disabledContentColor = wb.muted
                ),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                modifier = Modifier
                    .weight(1.15f)
                    .defaultMinSize(minHeight = 52.dp)
            ) {
                if (isEqPending) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(12.dp),
                        strokeWidth = 2.dp,
                        color = wb.muted
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("APPLYING", style = MaterialTheme.typography.labelLarge, maxLines = 1)
                } else {
                    Text("APPLY", style = MaterialTheme.typography.labelLarge, maxLines = 1)
                }
            }
        }

        Text(
            text = if (focusMode) focusCaption else syncCaption,
            style = WaybillLabelStyle.copy(letterSpacing = 0.5.sp, lineHeight = 15.sp),
            color = when {
                isEqPending -> wb.amber
                !isConnected -> wb.muted
                isSynced -> wb.green
                else -> wb.amber
            },
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 12.dp)
        )
    }
}

@Composable
private fun PresetChip(
    presetName: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val wb = WaybillTheme.colors
    val focusMode = LocalFocusMode.current
    val motionEnabled = rememberMotionEnabled()
    val targetBg = when {
        isSelected && focusMode -> wb.ink
        isSelected -> wb.red
        else -> wb.paper
    }
    val targetFg = when {
        isSelected && focusMode -> wb.paper
        isSelected -> wb.onRed
        else -> wb.ink
    }
    val targetBorder = when {
        isSelected && focusMode -> wb.ink
        isSelected -> wb.red
        else -> wb.ink
    }
    val bg by animateWaybillColor(targetBg, motionEnabled, 160, "presetChipBg")
    val fg by animateWaybillColor(targetFg, motionEnabled, 160, "presetChipFg")
    val borderColor by animateWaybillColor(targetBorder, motionEnabled, 160, "presetChipBorder")

    Box(
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .background(bg)
            .border(1.dp, borderColor)
            .selectable(
                selected = isSelected,
                role = Role.RadioButton,
                onClick = onClick
            )
            .padding(horizontal = 12.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = presetName.uppercase(),
            style = MaterialTheme.typography.labelLarge,
            color = fg,
            maxLines = 1
        )
    }
}

@Composable
private fun EqualizerCurve(
    eqGains: List<Float>,
    onGainChange: (Int, Float) -> Unit
) {
    val wb = WaybillTheme.colors
    val focusMode = LocalFocusMode.current
    val motionEnabled = rememberMotionEnabled()
    var selectedBandIndex by remember { mutableIntStateOf(4) }
    val haptic = LocalHapticFeedback.current
    val hapticEnabled = LocalHapticEnabled.current
    val curveColor by animateWaybillColor(
        targetValue = if (focusMode) wb.ink else wb.red,
        motionEnabled = motionEnabled,
        durationMillis = 180,
        label = "eqCurveColor"
    )
    val selectedNodeColor by animateWaybillColor(
        targetValue = if (focusMode) wb.ink else wb.red,
        motionEnabled = motionEnabled,
        durationMillis = 180,
        label = "eqSelectedNode"
    )
    val currentOnGainChange by rememberUpdatedState(onGainChange)
    val currentEqGains by rememberUpdatedState(eqGains)
    val textMeasurer = rememberTextMeasurer()
    val graphLabelSize = fittedSp(11f, 1.2f)

    val curvePath = remember { Path() }
    val pointX = remember { FloatArray(10) }
    val pointY = remember { FloatArray(10) }
    val dbMarks = remember { listOf(10f, 5f, 0f, -5f, -10f) }

    val dbLabels = remember(textMeasurer, wb, graphLabelSize) {
        dbMarks.associateWith { db ->
            textMeasurer.measure(
                text = if (db > 0f) "+${db.toInt()}" else db.toInt().toString(),
                style = TextStyle(
                    fontFamily = MonoFontFamily,
                    fontSize = graphLabelSize,
                    fontWeight = if (db == 0f) FontWeight.Bold else FontWeight.Normal,
                    color = if (db == 0f) wb.ink else wb.muted
                )
            )
        }
    }
    val freqLabels = remember(textMeasurer, wb, graphLabelSize) {
        FREQ_LABELS.map { label ->
            textMeasurer.measure(
                text = label.uppercase(),
                style = TextStyle(
                    fontFamily = MonoFontFamily,
                    fontSize = graphLabelSize,
                    fontWeight = FontWeight.Medium,
                    color = wb.muted
                )
            )
        }
    }
    val selectedFreqLabels = remember(textMeasurer, wb, graphLabelSize, focusMode) {
        FREQ_LABELS.map { label ->
            textMeasurer.measure(
                text = label.uppercase(),
                style = TextStyle(
                    fontFamily = MonoFontFamily,
                    fontSize = graphLabelSize,
                    fontWeight = FontWeight.Bold,
                    color = if (focusMode) wb.ink else wb.redText
                )
            )
        }
    }

    fun triggerHaptic() {
        haptic.performIf(hapticEnabled, HapticFeedbackType.TextHandleMove)
    }

    fun changeSelectedGain(newGain: Float) {
        val clamped = newGain.coerceIn(-10f, 10f)
        val rounded = (clamped * 2).roundToInt() / 2.0f
        val current = currentEqGains.getOrElse(selectedBandIndex) { 0f }
        if (rounded != current) {
            triggerHaptic()
            currentOnGainChange(selectedBandIndex, rounded)
        }
    }

    val selectedGain = eqGains.getOrElse(selectedBandIndex) { 0f }
    val selectedFreq = FREQ_LABELS.getOrElse(selectedBandIndex) { "" }
    val curveSummary = FREQ_LABELS.indices.joinToString(", ") {
        "${FREQ_LABELS[it].uppercase()} ${formatDb(eqGains.getOrElse(it) { 0f })}"
    }
    val bandListState = rememberLazyListState()
    val bandCanScrollForward by remember {
        derivedStateOf { bandListState.canScrollForward }
    }
    val bandCanScrollBackward by remember {
        derivedStateOf { bandListState.canScrollBackward }
    }
    LaunchedEffect(selectedBandIndex) {
        bandListState.animateScrollToItem(selectedBandIndex)
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        // Interactive graph panel
        Box(
            modifier = Modifier
                .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 10.dp)
                .fillMaxWidth()
                .background(wb.paper)
                .border(1.dp, wb.ink)
                .padding(top = 8.dp, bottom = 6.dp, start = 4.dp, end = 4.dp)
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .semantics {
                        contentDescription = "Equalizer graph. Selected band ${selectedBandIndex + 1}, ${formatFreq(selectedFreq)}, ${formatDb(selectedGain)} decibels. Curve: $curveSummary. Use the band list and steppers below to change gain."
                    }
                    .pointerInput(Unit) {
                        val leftPad = 34.dp.toPx()
                        val rightPad = 10.dp.toPx()
                        val topPad = 12.dp.toPx()
                        val bottomPad = 26.dp.toPx()
                        val usableWidth = (size.width - leftPad - rightPad).coerceAtLeast(1f)
                        val usableHeight = (size.height - topPad - bottomPad).coerceAtLeast(1f)
                        val bandStep = usableWidth / 9f

                        fun handlePointer(pos: Offset) {
                            val rawIndex = ((pos.x - leftPad + bandStep / 2f) / bandStep).toInt()
                            val bandIndex = rawIndex.coerceIn(0, 9)
                            selectedBandIndex = bandIndex

                            val clampedY = (pos.y - topPad).coerceIn(0f, usableHeight)
                            val frac = 1f - (clampedY / usableHeight)
                            val rawDb = frac * 20f - 10f
                            val roundedDb = (rawDb * 2).roundToInt() / 2.0f

                            if (roundedDb != currentEqGains.getOrElse(bandIndex) { 0f }) {
                                triggerHaptic()
                                currentOnGainChange(bandIndex, roundedDb)
                            }
                        }

                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false)
                            handlePointer(down.position)
                            down.consume()

                            val pointer = down.id
                            while (true) {
                                val event = awaitPointerEvent()
                                val change = event.changes.firstOrNull { it.id == pointer } ?: break
                                if (!change.pressed) break
                                change.consume()
                                handlePointer(change.position)
                            }
                        }
                    }
            ) {
                val leftPad = 34.dp.toPx()
                val rightPad = 10.dp.toPx()
                val topPad = 12.dp.toPx()
                val bottomPad = 26.dp.toPx()
                val usableWidth = (size.width - leftPad - rightPad).coerceAtLeast(1f)
                val usableHeight = (size.height - topPad - bottomPad).coerceAtLeast(1f)
                val bandStep = usableWidth / 9f

                // Real dB horizontal grid lines (+10, +5, 0, -5, -10)
                for (db in dbMarks) {
                    val y = topPad + ((10f - db) / 20f) * usableHeight
                    val isZero = db == 0f
                    drawLine(
                        color = if (isZero) wb.ink else wb.ink.copy(alpha = 0.22f),
                        start = Offset(leftPad, y),
                        end = Offset(size.width - rightPad, y),
                        strokeWidth = if (isZero) 1.5.dp.toPx() else 1.dp.toPx()
                    )
                    val layout = dbLabels[db] ?: continue
                    drawText(
                        textLayoutResult = layout,
                        topLeft = Offset(
                            leftPad - layout.size.width - 6.dp.toPx(),
                            y - layout.size.height / 2f
                        )
                    )
                }

                // Vertical band guides + bottom frequency labels + point positions
                for (i in 0..9) {
                    val x = leftPad + i * bandStep
                    val isSelected = i == selectedBandIndex
                    drawLine(
                        color = if (isSelected && !focusMode) wb.red.copy(alpha = 0.55f) else wb.ink.copy(alpha = if (isSelected) 0.4f else 0.16f),
                        start = Offset(x, topPad),
                        end = Offset(x, topPad + usableHeight),
                        strokeWidth = if (isSelected) 1.5.dp.toPx() else 1.dp.toPx()
                    )

                    val freqLayout = if (isSelected) selectedFreqLabels[i] else freqLabels[i]
                    drawText(
                        textLayoutResult = freqLayout,
                        topLeft = Offset(
                            (x - freqLayout.size.width / 2f)
                                .coerceIn(leftPad - 6.dp.toPx(), size.width - rightPad - freqLayout.size.width + 6.dp.toPx()),
                            size.height - bottomPad + 6.dp.toPx()
                        )
                    )

                    val gain = eqGains.getOrElse(i) { 0f }.coerceIn(-10f, 10f)
                    pointX[i] = x
                    pointY[i] = topPad + (1f - (gain + 10f) / 20f) * usableHeight
                }

                // Single hairline curve through the 10 band points
                curvePath.reset()
                curvePath.moveTo(pointX[0], pointY[0])
                for (i in 1..9) {
                    curvePath.lineTo(pointX[i], pointY[i])
                }
                drawPath(
                    path = curvePath,
                    color = curveColor,
                    style = Stroke(
                        width = 2.5.dp.toPx(),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                )

                // Hard-edged band nodes; selected node is a filled red square
                for (i in 0..9) {
                    val cx = pointX[i]
                    val cy = pointY[i]
                    val isSelected = i == selectedBandIndex
                    if (isSelected) {
                        drawRect(
                            color = wb.paper,
                            topLeft = Offset(cx - 7.dp.toPx(), cy - 7.dp.toPx()),
                            size = Size(14.dp.toPx(), 14.dp.toPx())
                        )
                        drawRect(
                            color = selectedNodeColor,
                            topLeft = Offset(cx - 5.dp.toPx(), cy - 5.dp.toPx()),
                            size = Size(10.dp.toPx(), 10.dp.toPx())
                        )
                    } else {
                        drawRect(
                            color = wb.paper,
                            topLeft = Offset(cx - 4.dp.toPx(), cy - 4.dp.toPx()),
                            size = Size(8.dp.toPx(), 8.dp.toPx())
                        )
                        drawRect(
                            color = wb.ink,
                            topLeft = Offset(cx - 4.dp.toPx(), cy - 4.dp.toPx()),
                            size = Size(8.dp.toPx(), 8.dp.toPx()),
                            style = Stroke(1.5.dp.toPx())
                        )
                    }
                }
            }
        }

        // Band selector cells
        if (!focusMode) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 9.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "BANDS",
                    style = WaybillLabelStyle.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.1.sp),
                    color = wb.ink
                )
                Text(
                    text = "TAP OR SWIPE",
                    style = WaybillLabelStyle.copy(letterSpacing = 0.7.sp),
                    color = wb.muted
                )
            }
        } else {
            Spacer(modifier = Modifier.height(10.dp))
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp)
        ) {
            LazyRow(
                state = bandListState,
                modifier = Modifier
                    .fillMaxWidth()
                    .selectableGroup(),
                contentPadding = PaddingValues(start = 16.dp, end = 32.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items((0..9).toList()) { bandIdx ->
                    val isSelected = bandIdx == selectedBandIndex
                    val gainVal = eqGains.getOrElse(bandIdx) { 0f }
                    BandCell(
                        freqLabel = FREQ_LABELS[bandIdx],
                        gainDb = gainVal,
                        isSelected = isSelected,
                        onClick = {
                            triggerHaptic()
                            selectedBandIndex = bandIdx
                        }
                    )
                }
            }
            if (bandCanScrollBackward || bandCanScrollForward) {
                Box(modifier = Modifier.matchParentSize()) {
                    if (bandCanScrollBackward) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.CenterStart)
                                .fillMaxHeight()
                                .width(18.dp)
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(wb.paper, Color.Transparent)
                                    )
                                )
                        )
                    }
                    if (bandCanScrollForward) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.CenterEnd)
                                .fillMaxHeight()
                                .width(18.dp)
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(Color.Transparent, wb.paper)
                                    )
                                )
                        )
                    }
                }
            }
        }

        // Selected band readout
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "BAND ${selectedBandIndex + 1}/10 · ${formatFreq(selectedFreq)}",
                style = WaybillLabelStyle.copy(letterSpacing = 0.6.sp),
                color = wb.muted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "${formatDb(selectedGain)} DB",
                style = WaybillValueStyle.copy(fontSize = 22.sp, lineHeight = 24.sp),
                color = wb.ink,
                maxLines = 1
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Fixed stepper cells
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            StepperCell(
                label = "-0.5 DB",
                enabled = selectedGain > -10f,
                modifier = Modifier.weight(1f),
                onClick = { changeSelectedGain(selectedGain - 0.5f) }
            )
            StepperCell(
                label = "0 DB",
                enabled = selectedGain != 0f,
                modifier = Modifier.weight(1f),
                onClick = { changeSelectedGain(0f) }
            )
            StepperCell(
                label = "+0.5 DB",
                enabled = selectedGain < 10f,
                modifier = Modifier.weight(1f),
                onClick = { changeSelectedGain(selectedGain + 0.5f) }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
private fun BandCell(
    freqLabel: String,
    gainDb: Float,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val wb = WaybillTheme.colors
    val motionEnabled = rememberMotionEnabled()
    val bg by animateWaybillColor(
        targetValue = if (isSelected) wb.ink else wb.paper,
        motionEnabled = motionEnabled,
        durationMillis = 150,
        label = "bandCellBg"
    )
    val fg by animateWaybillColor(
        targetValue = if (isSelected) wb.paper else wb.ink,
        motionEnabled = motionEnabled,
        durationMillis = 150,
        label = "bandCellFg"
    )
    val subFg by animateWaybillColor(
        targetValue = if (isSelected) wb.paper.copy(alpha = 0.78f) else wb.muted,
        motionEnabled = motionEnabled,
        durationMillis = 150,
        label = "bandCellSubFg"
    )

    Column(
        modifier = modifier
            .defaultMinSize(minWidth = 58.dp, minHeight = 56.dp)
            .background(bg)
            .border(1.dp, wb.ink)
            .selectable(
                selected = isSelected,
                role = Role.RadioButton,
                onClick = onClick
            )
            .semantics {
                contentDescription = "Band ${formatFreq(freqLabel)}, ${formatDb(gainDb)} decibels"
            }
            .padding(horizontal = 6.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = freqLabel.uppercase(),
            style = WaybillLabelStyle.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.4.sp),
            color = fg,
            maxLines = 1
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = formatDb(gainDb),
            style = WaybillLabelStyle.copy(fontSize = 11.sp, letterSpacing = 0.2.sp),
            color = subFg,
            maxLines = 1
        )
    }
}

@Composable
private fun StepperCell(
    label: String,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val wb = WaybillTheme.colors
    val haptic = LocalHapticFeedback.current
    val hapticEnabled = LocalHapticEnabled.current
    OutlinedButton(
        onClick = {
            haptic.performIf(hapticEnabled, HapticFeedbackType.TextHandleMove)
            onClick()
        },
        enabled = enabled,
        shape = RectangleShape,
        border = BorderStroke(1.dp, if (enabled) wb.ink else wb.hairline),
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = wb.ink,
            disabledContentColor = wb.muted
        ),
        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp),
        modifier = modifier.defaultMinSize(minHeight = 48.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1
        )
    }
}
