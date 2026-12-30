package com.ourkode.tozocontrol.service

import android.os.Build
import android.os.SystemClock
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import com.ourkode.tozocontrol.data.NoiseMode
import com.ourkode.tozocontrol.data.TozoBleManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

class TozoNoiseTileService : TileService() {
    private var scope: CoroutineScope? = null
    private lateinit var bleManager: TozoBleManager
    private var lastClickElapsedMs: Long = 0L

    override fun onCreate() {
        super.onCreate()
        bleManager = TozoBleManager.getInstance(applicationContext)
    }

    override fun onStartListening() {
        super.onStartListening()
        scope?.cancel()
        val coroutineScope = CoroutineScope(Dispatchers.Main.immediate + SupervisorJob())
        scope = coroutineScope

        // If disconnected when notification shade is pulled down, initiate background reconnect
        if (!bleManager.isConnected.value && !bleManager.isConnecting.value) {
            bleManager.connect()
        }

        coroutineScope.launch {
            combine(
                bleManager.isConnected,
                bleManager.isConnecting,
                bleManager.currentNoiseMode
            ) { connected, connecting, noiseMode ->
                Triple(connected, connecting, noiseMode)
            }
                .distinctUntilChanged()
                .collect {
                    updateTileState()
                }
        }
    }

    override fun onStopListening() {
        super.onStopListening()
        scope?.cancel()
        scope = null
    }

    override fun onClick() {
        super.onClick()
        val now = SystemClock.elapsedRealtime()
        if (now - lastClickElapsedMs < 400L) return
        lastClickElapsedMs = now

        val current = bleManager.currentNoiseMode.value
        val next = when (current) {
            NoiseMode.ANC -> NoiseMode.TRANSPARENCY
            NoiseMode.TRANSPARENCY -> NoiseMode.NORMAL
            NoiseMode.NORMAL -> NoiseMode.ANC
            else -> NoiseMode.ANC
        }

        bleManager.setNoiseMode(next)
        updateTileState()
    }

    private fun updateTileState() {
        val tile = qsTile ?: return
        val isConnected = bleManager.isConnected.value
        val isConnecting = bleManager.isConnecting.value
        val currentMode = bleManager.currentNoiseMode.value

        // Direct, concise mode display: ANC, Normal, or Pass
        tile.label = when (currentMode) {
            NoiseMode.ANC -> "ANC"
            NoiseMode.TRANSPARENCY -> "Pass"
            NoiseMode.NORMAL -> "Normal"
            NoiseMode.REDUCE_WIND -> "Wind"
            NoiseMode.LEISURE -> "Leisure"
        }

        // Never set STATE_UNAVAILABLE so Android SystemUI never blocks onClick events
        tile.state = when {
            !isConnected -> Tile.STATE_INACTIVE
            currentMode == NoiseMode.NORMAL -> Tile.STATE_INACTIVE
            else -> Tile.STATE_ACTIVE
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            tile.subtitle = when {
                isConnected -> "Noise Control"
                isConnecting -> "Connecting..."
                else -> "Offline"
            }
        }

        tile.updateTile()
    }
}
