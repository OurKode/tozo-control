package com.ourkode.tozocontrol.ui.main

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ourkode.tozocontrol.data.NoiseMode
import com.ourkode.tozocontrol.data.TouchConfig
import com.ourkode.tozocontrol.data.TozoBleManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Drops duplicate control taps while a hardware cooldown window is active,
 * and always clears pending state in `finally` if the coroutine is cancelled.
 */
internal class ControlCooldownGate(
    private val scope: CoroutineScope,
    private val cooldownMs: Long
) {
    private val _isPending = MutableStateFlow(false)
    val isPending: StateFlow<Boolean> = _isPending.asStateFlow()

    @Volatile
    private var cooldownJob: Job? = null

    fun tryRun(action: () -> Unit): Boolean {
        if (!_isPending.compareAndSet(expect = false, update = true)) return false
        cooldownJob?.cancel()
        cooldownJob = scope.launch {
            try {
                action()
                delay(cooldownMs)
            } finally {
                _isPending.value = false
            }
        }
        return true
    }

    fun cancel() {
        cooldownJob?.cancel()
        cooldownJob = null
    }
}

class MainScreenViewModel(application: Application) : AndroidViewModel(application) {
    val bleManager = TozoBleManager.getInstance(application.applicationContext)

    val isConnected = bleManager.isConnected
    val isConnecting = bleManager.isConnecting
    val isBluetoothEnabled = bleManager.isBluetoothEnabled
    val connectedDeviceName = bleManager.connectedDeviceName
    val connectedDeviceAddress = bleManager.connectedDeviceAddress
    val statusText = bleManager.statusText
    val batteryLeft = bleManager.batteryLeft
    val batteryRight = bleManager.batteryRight
    val firmwareVersion = bleManager.firmwareVersion
    val isGameMode = bleManager.isGameMode
    val currentNoiseMode = bleManager.currentNoiseMode
    val currentEq = bleManager.currentEq
    val eqSyncRevision = bleManager.eqSyncRevision
    val touchConfig = bleManager.touchConfig

    // Cooldown gates to prevent BLE command flooding
    private val noiseGate = ControlCooldownGate(viewModelScope, cooldownMs = 400L)
    private val gameModeGate = ControlCooldownGate(viewModelScope, cooldownMs = 450L)
    private val eqGate = ControlCooldownGate(viewModelScope, cooldownMs = 400L)

    val isNoisePending: StateFlow<Boolean> = noiseGate.isPending
    val isGameModePending: StateFlow<Boolean> = gameModeGate.isPending
    val isEqPending: StateFlow<Boolean> = eqGate.isPending

    fun connect(mac: String? = null) {
        bleManager.connect(mac)
    }

    fun queryDeviceTelemetry() {
        bleManager.queryDeviceTelemetry()
    }

    fun setSimulationEnabled(enabled: Boolean) {
        bleManager.setSimulationEnabled(enabled)
    }

    fun disconnect() {
        bleManager.disconnect()
    }

    fun setGameMode(enable: Boolean) {
        gameModeGate.tryRun { bleManager.setGameMode(enable) }
    }

    fun setNoiseMode(mode: NoiseMode) {
        noiseGate.tryRun { bleManager.setNoiseMode(mode) }
    }

    fun setEqGains(gains: List<Float>) {
        eqGate.tryRun { bleManager.setEqGains(gains) }
    }

    fun setTouchConfig(config: TouchConfig) {
        bleManager.setTouchConfig(config)
    }

    fun resetEq() {
        bleManager.resetEq()
    }

    override fun onCleared() {
        super.onCleared()
        // Retain BLE link so Quick Settings Tiles can continue controlling hardware without reconnect delays
    }
}
