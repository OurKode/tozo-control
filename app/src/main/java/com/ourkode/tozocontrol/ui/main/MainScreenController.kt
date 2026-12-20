package com.ourkode.tozocontrol.ui.main

import android.Manifest
import android.bluetooth.BluetoothManager
import android.content.Context
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ourkode.tozocontrol.data.KEY_DEBUG_SIMULATION_ENABLED
import com.ourkode.tozocontrol.data.SimulationProvider
import com.ourkode.tozocontrol.data.TOZO_PREFS_NAME
import kotlinx.coroutines.delay
import kotlin.math.abs

/**
 * Holds the EQ editor state that is shared between the Controls and Equalizer
 * destinations and the Navigation 3 shell. BLE state still comes from
 * [TozoBleManager] through [MainScreenViewModel] as the single source of truth.
 */
@Stable
class MainScreenController(
    val viewModel: MainScreenViewModel,
    private val prefs: SharedPreferences,
    initialPreset: String,
    initialEqGains: List<Float>,
    initialCustomGains: List<Float>
) {
    var activePreset by mutableStateOf(initialPreset)
        private set
    var eqGains by mutableStateOf(initialEqGains)
        private set
    var customGains by mutableStateOf(initialCustomGains)
        private set

    fun persistEqState(
        preset: String = activePreset,
        eq: List<Float> = eqGains,
        custom: List<Float> = customGains
    ) {
        prefs.edit()
            .putString("active_preset", preset)
            .putString("active_eq_gains", eq.joinToString(","))
            .putString("custom_eq_gains", custom.joinToString(","))
            .apply()
    }

    fun selectPreset(presetName: String, isConnected: Boolean, isEqPending: Boolean) {
        if (presetName == "Custom") {
            activePreset = "Custom"
            eqGains = customGains
            persistEqState("Custom", customGains, customGains)
            if (isConnected && !isEqPending) {
                viewModel.setEqGains(customGains)
            }
        } else {
            activePreset = presetName
            val gains = PRESET_MAP[presetName] ?: List(10) { 0f }
            eqGains = gains
            persistEqState(presetName, gains, customGains)
            if (isConnected && !isEqPending) {
                viewModel.setEqGains(gains)
            }
        }
    }

    fun resetFlat(isConnected: Boolean, isEqPending: Boolean) {
        val flat = List(10) { 0f }
        eqGains = flat
        customGains = flat
        activePreset = "Reference Flat"
        persistEqState("Reference Flat", flat, flat)
        if (isConnected && !isEqPending) {
            viewModel.setEqGains(flat)
        }
    }

    fun applyEq() {
        persistEqState(activePreset, eqGains, customGains)
        viewModel.setEqGains(eqGains)
    }

    fun updateGain(index: Int, value: Float) {
        val updated = eqGains.toMutableList()
        updated[index] = value
        eqGains = updated
        customGains = updated
        activePreset = "Custom"
    }

    fun resetDsp() {
        val flat = List(10) { 0f }
        eqGains = flat
        customGains = flat
        activePreset = "Reference Flat"
        persistEqState("Reference Flat", flat, flat)
        viewModel.resetEq()
    }

    fun syncFromHardware(currentEq: List<Float>) {
        val matchingPreset = PRESET_MAP.entries.firstOrNull { (_, presetGains) ->
            presetGains.zip(currentEq).all { (a, b) -> abs(a - b) < 0.15f }
        }?.key

        if (matchingPreset != null) {
            activePreset = matchingPreset
            eqGains = currentEq
            persistEqState(matchingPreset, currentEq, customGains)
        } else if (currentEq.any { it != 0f }) {
            activePreset = "Custom"
            eqGains = currentEq
            customGains = currentEq
            persistEqState("Custom", currentEq, currentEq)
        }
    }
}

@Composable
fun rememberMainScreenController(
    viewModel: MainScreenViewModel = viewModel()
): MainScreenController {
    val context = LocalContext.current
    val prefs = remember(context) {
        context.getSharedPreferences(TOZO_PREFS_NAME, Context.MODE_PRIVATE)
    }

    val controller = remember(viewModel, prefs) {
        val rawSavedPreset = prefs.getString("active_preset", "Reference Flat") ?: "Reference Flat"
        val savedPreset = when (rawSavedPreset) {
            "Flat" -> "Reference Flat"
            "Bass +", "Bass Boost" -> "Warm Punch"
            "Treble +", "Treble Boost" -> "Diffuse Field"
            "Vocal", "Vocal Focus" -> "Vocal Clarity"
            "Acoustic", "Pop", "Rock", "Electronic", "R&B", "Dance", "Hip-Hop" -> "Harman Target"
            else -> if (PRESET_NAMES.contains(rawSavedPreset)) rawSavedPreset else "Reference Flat"
        }
        val savedCustom = prefs.getString("custom_eq_gains", null)
            ?.split(",")
            ?.mapNotNull { it.toFloatOrNull() }
            ?.takeIf { it.size == 10 }
            ?: List(10) { 0f }
        val savedEq = prefs.getString("active_eq_gains", null)
            ?.split(",")
            ?.mapNotNull { it.toFloatOrNull() }
            ?.takeIf { it.size == 10 }
            ?: (PRESET_MAP[savedPreset] ?: List(10) { 0f })

        MainScreenController(
            viewModel = viewModel,
            prefs = prefs,
            initialPreset = savedPreset,
            initialEqGains = savedEq,
            initialCustomGains = savedCustom
        )
    }

    val currentEq by viewModel.currentEq.collectAsStateWithLifecycle()
    val eqSyncRevision by viewModel.eqSyncRevision.collectAsStateWithLifecycle()
    val latestCurrentEq by rememberUpdatedState(currentEq)

    // Debounced local EQ persistence (preserves active_preset / active_eq_gains / custom_eq_gains keys)
    var hasInitializedEqPersist by remember(controller) { mutableStateOf(false) }
    LaunchedEffect(controller, controller.activePreset, controller.eqGains, controller.customGains) {
        if (!hasInitializedEqPersist) {
            hasInitializedEqPersist = true
            return@LaunchedEffect
        }
        delay(300)
        controller.persistEqState()
    }

    // Sync hardware EQ curve directly from TWS notifications
    LaunchedEffect(controller, eqSyncRevision) {
        if (eqSyncRevision == 0) return@LaunchedEffect
        if (latestCurrentEq.size == 10) {
            controller.syncFromHardware(latestCurrentEq)
        }
    }

    // BLE Permissions Handshake
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { perms ->
        if (perms.values.all { it }) viewModel.connect()
    }

    fun hasBlePermissions(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            context.checkSelfPermission(Manifest.permission.BLUETOOTH_SCAN) == PackageManager.PERMISSION_GRANTED &&
                context.checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT) == PackageManager.PERMISSION_GRANTED
        } else {
            context.checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        }
    }

    LaunchedEffect(Unit) {
        if (SimulationProvider.SUPPORTED && prefs.getBoolean(KEY_DEBUG_SIMULATION_ENABLED, false)) {
            viewModel.setSimulationEnabled(true)
            viewModel.connect()
            return@LaunchedEffect
        }
        val hasPermissions = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            context.checkSelfPermission(Manifest.permission.BLUETOOTH_SCAN) == PackageManager.PERMISSION_GRANTED &&
                context.checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT) == PackageManager.PERMISSION_GRANTED
        } else {
            context.checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        }

        if (hasPermissions) {
            viewModel.connect()
        } else {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                permissionLauncher.launch(
                    arrayOf(Manifest.permission.BLUETOOTH_SCAN, Manifest.permission.BLUETOOTH_CONNECT)
                )
            } else {
                permissionLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION))
            }
        }
    }

    val isConnected by viewModel.isConnected.collectAsStateWithLifecycle()
    val isConnecting by viewModel.isConnecting.collectAsStateWithLifecycle()

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        val adapterOn = (context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager)?.adapter?.isEnabled == true
        val isSimulation = SimulationProvider.SUPPORTED &&
            prefs.getBoolean(KEY_DEBUG_SIMULATION_ENABLED, false)
        if (isConnected) {
            viewModel.queryDeviceTelemetry()
        } else if (isSimulation) {
            viewModel.connect()
        } else if (adapterOn && !isConnecting && hasBlePermissions()) {
            viewModel.connect()
        }
    }

    return controller
}
