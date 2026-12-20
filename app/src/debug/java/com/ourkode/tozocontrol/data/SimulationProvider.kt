package com.ourkode.tozocontrol.data

internal object SimulationProvider {
    const val SUPPORTED = true

    fun create(host: EarbudSimulationHost): EarbudSimulator? = DebugBleSimulator(host)
}
