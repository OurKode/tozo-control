package com.ourkode.tozocontrol.ui.main

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ControlCooldownGateTest {

    @Test
    fun dropsDuplicateCallsUntilCooldownExpires() = runTest {
        val gate = ControlCooldownGate(scope = this, cooldownMs = 400L)
        var runs = 0

        assertTrue(gate.tryRun { runs++ })
        assertTrue(gate.isPending.value)

        assertFalse(gate.tryRun { runs++ })
        runCurrent()
        assertEquals(1, runs)

        advanceTimeBy(399L)
        runCurrent()
        assertTrue(gate.isPending.value)
        assertFalse(gate.tryRun { runs++ })

        advanceTimeBy(1L)
        runCurrent()
        assertFalse(gate.isPending.value)
        assertEquals(1, runs)

        assertTrue(gate.tryRun { runs++ })
        runCurrent()
        assertEquals(2, runs)
        gate.cancel()
        runCurrent()
    }

    @Test
    fun cancellationClearsPendingState() = runTest {
        val gate = ControlCooldownGate(scope = this, cooldownMs = 450L)

        assertTrue(gate.tryRun {})
        runCurrent()
        assertTrue(gate.isPending.value)

        gate.cancel()
        runCurrent()
        assertFalse(gate.isPending.value)
    }
}
