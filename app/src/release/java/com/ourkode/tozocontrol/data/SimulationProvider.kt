package com.ourkode.tozocontrol.data

internal object SimulationProvider {
    const val SUPPORTED = false

    @Suppress("UNUSED_PARAMETER")
    fun create(host: EarbudSimulationHost): EarbudSimulator? = null
}
