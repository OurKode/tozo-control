package com.ourkode.tozocontrol.data

import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Local stand-in for a paired TOZO AeroSound 3. It never opens Bluetooth:
 * connect, telemetry, noise modes, Game Mode, EQ, and touch mapping
 * only reshape the in-memory snapshot held by [TozoBleManager].
 */
internal class DebugBleSimulator(
    private val host: EarbudSimulationHost
) : EarbudSimulator {

    companion object {
        const val DEVICE_NAME = "TOZO AeroSound 3"
        const val DEVICE_ADDRESS = "94:4B:F8:12:34:56"
        const val FIRMWARE_VERSION = "v1.2.3"
        const val BATTERY_LEFT = 82
        const val BATTERY_RIGHT = 78
        const val CONNECT_DELAY_MS = 350L
    }

    @Volatile
    private var enabled = false
    @Volatile
    private var connectJob: Job? = null

    override fun onEnabledChanged(enabled: Boolean) {
        this.enabled = enabled
        if (enabled) {
            connect(null)
        } else {
            connectJob?.cancel()
            connectJob = null
        }
    }

    override fun connect(explicitMac: String?) {
        if (!enabled) return
        val current = host.currentSimulatedState()
        if (current.connected) {
            queryDeviceTelemetry()
            return
        }
        if (current.connecting) return

        connectJob?.cancel()
        val address = explicitMac?.takeIf { it.isNotBlank() } ?: DEVICE_ADDRESS
        host.applySimulatedState(
            current.copy(
                connected = false,
                connecting = true,
                deviceName = DEVICE_NAME,
                deviceAddress = address,
                statusText = "Connecting to $DEVICE_NAME...",
                batteryLeft = 0,
                batteryRight = 0,
                firmwareVersion = "--"
            )
        )

        connectJob = host.scope.launch {
            delay(CONNECT_DELAY_MS)
            if (!enabled) return@launch
            val latest = host.currentSimulatedState()
            if (!latest.connecting) return@launch
            host.applySimulatedState(
                latest.copy(
                    connected = true,
                    connecting = false,
                    deviceName = DEVICE_NAME,
                    deviceAddress = address,
                    statusText = "Connected",
                    batteryLeft = BATTERY_LEFT,
                    batteryRight = BATTERY_RIGHT,
                    firmwareVersion = FIRMWARE_VERSION
                )
            )
        }
    }

    override fun disconnect() {
        connectJob?.cancel()
        connectJob = null
        val current = host.currentSimulatedState()
        host.applySimulatedState(
            current.copy(
                connected = false,
                connecting = false,
                statusText = "Disconnected",
                batteryLeft = 0,
                batteryRight = 0,
                firmwareVersion = "--"
            )
        )
    }

    override fun queryDeviceTelemetry() {
        if (!enabled) return
        val current = host.currentSimulatedState()
        if (!current.connected) return
        host.applySimulatedState(
            current.copy(
                statusText = "Connected",
                deviceName = DEVICE_NAME,
                batteryLeft = BATTERY_LEFT,
                batteryRight = BATTERY_RIGHT,
                firmwareVersion = FIRMWARE_VERSION
            )
        )
    }

    override fun setGameMode(enable: Boolean) {
        if (!enabled) return
        val current = host.currentSimulatedState()
        host.applySimulatedState(current.copy(gameMode = enable))
        if (!current.connected && !current.connecting) connect(null)
    }

    override fun setNoiseMode(mode: NoiseMode) {
        if (!enabled) return
        val current = host.currentSimulatedState()
        host.applySimulatedState(current.copy(noiseMode = mode))
        if (!current.connected && !current.connecting) connect(null)
    }

    override fun setEqGains(gainsDb: List<Float>) {
        if (!enabled) return
        val current = host.currentSimulatedState()
        if (!current.connected) return
        val clamped = List(10) { index ->
            gainsDb.getOrElse(index) { 0f }.coerceIn(-10f, 10f)
        }
        host.applySimulatedState(
            current.copy(
                eqGains = clamped,
                eqSyncRevision = current.eqSyncRevision + 1
            )
        )
    }

    override fun resetEq() {
        if (!enabled) return
        val current = host.currentSimulatedState()
        if (!current.connected) return
        host.applySimulatedState(
            current.copy(
                eqGains = List(10) { 0f },
                eqSyncRevision = current.eqSyncRevision + 1
            )
        )
    }

    override fun setTouchConfig(config: TouchConfig) {
        if (!enabled) return
        val current = host.currentSimulatedState()
        if (!current.connected) return
        host.applySimulatedState(current.copy(touchConfig = config))
    }
}
