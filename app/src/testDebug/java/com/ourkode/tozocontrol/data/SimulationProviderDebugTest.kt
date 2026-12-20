package com.ourkode.tozocontrol.data

import org.junit.Assert.assertTrue
import org.junit.Test

class SimulationProviderDebugTest {
    @Test
    fun debugVariantSupportsSimulation() {
        assertTrue(SimulationProvider.SUPPORTED)
    }
}
