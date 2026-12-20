package com.ourkode.tozocontrol.data

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DebugBleSimulatorTest {

    private class FakeHost(
        override val scope: CoroutineScope,
        initialState: SimulatedEarbudState
    ) : EarbudSimulationHost {
        var state = initialState
        override fun currentSimulatedState(): SimulatedEarbudState = state
        override fun applySimulatedState(state: SimulatedEarbudState) {
            this.state = state
        }
    }

    private fun idleState() = SimulatedEarbudState(
        connected = false,
        connecting = false,
        deviceName = "TOZO AeroSound",
        deviceAddress = "",
        statusText = "Ready",
        batteryLeft = 0,
        batteryRight = 0,
        firmwareVersion = "--",
        noiseMode = NoiseMode.NORMAL,
        gameMode = false,
        eqGains = List(10) { 0f },
        touchConfig = TouchConfig(),
        eqSyncRevision = 0
    )

    @Test
    fun connectsWithTelemetryAndAppliesCommands() = runTest {
        val host = FakeHost(this, idleState())
        val simulator = DebugBleSimulator(host)

        simulator.onEnabledChanged(true)
        assertTrue(host.state.connecting)
        assertFalse(host.state.connected)

        testScheduler.advanceUntilIdle()
        assertTrue(host.state.connected)
        assertFalse(host.state.connecting)
        assertEquals(DebugBleSimulator.BATTERY_LEFT, host.state.batteryLeft)
        assertEquals(DebugBleSimulator.BATTERY_RIGHT, host.state.batteryRight)
        assertEquals(DebugBleSimulator.FIRMWARE_VERSION, host.state.firmwareVersion)

        simulator.setNoiseMode(NoiseMode.ANC)
        assertEquals(NoiseMode.ANC, host.state.noiseMode)

        simulator.setGameMode(true)
        assertTrue(host.state.gameMode)

        val gains = List(10) { 2.5f }
        simulator.setEqGains(gains)
        assertEquals(gains, host.state.eqGains)
        assertEquals(1, host.state.eqSyncRevision)

        val touch = TouchConfig(leftSingle = TouchAction.PLAY_PAUSE)
        simulator.setTouchConfig(touch)
        assertEquals(touch, host.state.touchConfig)

        simulator.resetEq()
        assertEquals(List(10) { 0f }, host.state.eqGains)
        assertEquals(2, host.state.eqSyncRevision)
    }

    @Test
    fun disconnectAndReconnectRestoresLink() = runTest {
        val host = FakeHost(this, idleState())
        val simulator = DebugBleSimulator(host)
        simulator.onEnabledChanged(true)
        testScheduler.advanceUntilIdle()
        assertTrue(host.state.connected)

        simulator.disconnect()
        assertFalse(host.state.connected)
        assertEquals(0, host.state.batteryLeft)

        simulator.connect(null)
        testScheduler.advanceUntilIdle()
        assertTrue(host.state.connected)
    }
}
