package com.ourkode.tozocontrol.data

import kotlinx.coroutines.CoroutineScope

/**
 * Snapshot of the states a simulated earbud can drive. Kept free of Android
 * types so the debug simulator can be exercised by local unit tests.
 */
internal data class SimulatedEarbudState(
    val connected: Boolean,
    val connecting: Boolean,
    val deviceName: String,
    val deviceAddress: String,
    val statusText: String,
    val batteryLeft: Int,
    val batteryRight: Int,
    val firmwareVersion: String,
    val noiseMode: NoiseMode,
    val gameMode: Boolean,
    val eqGains: List<Float>,
    val touchConfig: TouchConfig,
    val eqSyncRevision: Int
)

/**
 * Debug-only substitute for the GATT transport. Implemented in the `debug`
 * source set; the `release` source set only exposes a disabled provider.
 */
internal interface EarbudSimulator {
    fun onEnabledChanged(enabled: Boolean)
    fun connect(explicitMac: String?)
    fun disconnect()
    fun queryDeviceTelemetry()
    fun setGameMode(enable: Boolean)
    fun setNoiseMode(mode: NoiseMode)
    fun setEqGains(gainsDb: List<Float>)
    fun resetEq()
    fun setTouchConfig(config: TouchConfig)
}

internal interface EarbudSimulationHost {
    val scope: CoroutineScope
    fun currentSimulatedState(): SimulatedEarbudState
    fun applySimulatedState(state: SimulatedEarbudState)
}
