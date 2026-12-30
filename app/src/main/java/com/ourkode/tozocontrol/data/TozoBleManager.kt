package com.ourkode.tozocontrol.data

import android.annotation.SuppressLint
import android.bluetooth.*
import android.bluetooth.le.ScanCallback
import android.bluetooth.le.ScanResult
import android.bluetooth.le.ScanSettings
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.util.Log
import kotlinx.coroutines.*
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.*
import java.util.concurrent.atomic.AtomicReference
import kotlin.math.roundToInt

enum class NoiseMode(val code: Int, val label: String, val hexCmd: String, val bootHexCmd: String) {
    NORMAL(0, "Normal", "1004010000", "1011010000"),
    ANC(1, "ANC", "1004010101", "1011010101"),
    TRANSPARENCY(2, "Transparency", "1005010101", "1011010202"),
    REDUCE_WIND(3, "Reduce Wind", "1007010101", "1011010303"),
    LEISURE(4, "Leisure", "1008010101", "1011010404");

    companion object {
        fun fromCode(code: Int): NoiseMode = entries.firstOrNull { it.code == code } ?: NORMAL
    }
}

enum class TouchAction(val code: Byte, val label: String) {
    NONE(0, "None"),
    PLAY_PAUSE(1, "Play / Pause"),
    NEXT_TRACK(2, "Next Track"),
    PREV_TRACK(3, "Previous Track"),
    VOICE_ASSISTANT(4, "Voice Assistant"),
    VOLUME_UP(5, "Volume +"),
    VOLUME_DOWN(6, "Volume -"),
    GAME_MODE(7, "Game Mode"),
    ANC_SWITCH(8, "ANC Switch");

    companion object {
        fun fromCode(code: Byte): TouchAction = entries.firstOrNull { it.code == code } ?: NONE
    }
}

data class TouchConfig(
    val leftSingle: TouchAction = TouchAction.NONE,
    val leftDouble: TouchAction = TouchAction.PREV_TRACK,
    val leftTriple: TouchAction = TouchAction.VOICE_ASSISTANT,
    val leftLong: TouchAction = TouchAction.VOLUME_DOWN,
    val rightSingle: TouchAction = TouchAction.NONE,
    val rightDouble: TouchAction = TouchAction.NEXT_TRACK,
    val rightTriple: TouchAction = TouchAction.PLAY_PAUSE,
    val rightLong: TouchAction = TouchAction.VOLUME_UP
)

internal class NotificationReassembler(
    private val timeoutMs: Long = 500L,
    private val nowProvider: () -> Long = { System.currentTimeMillis() }
) {
    private var buffer = ByteArray(0)
    private var expectedLength = 0
    private var lastChunkAt = 0L

    @Synchronized
    fun clear() {
        buffer = ByteArray(0)
        expectedLength = 0
        lastChunkAt = 0L
    }

    @Synchronized
    fun feed(chunk: ByteArray): ByteArray? {
        if (chunk.isEmpty()) return null
        val now = nowProvider()

        if (expectedLength > 0 && now - lastChunkAt > timeoutMs) {
            clear()
        }

        if (expectedLength > 0) {
            val combined = ByteArray(buffer.size + chunk.size)
            System.arraycopy(buffer, 0, combined, 0, buffer.size)
            System.arraycopy(chunk, 0, combined, buffer.size, chunk.size)
            lastChunkAt = now
            return if (combined.size >= expectedLength) {
                val packet = combined.copyOfRange(0, expectedLength)
                clear()
                packet
            } else {
                buffer = combined
                null
            }
        }

        if (chunk.size < 4) {
            return chunk
        }

        val payloadLen = chunk[2].toInt() and 0xFF
        val totalLen = 3 + payloadLen + 1
        if (totalLen in 4..64 && chunk.size < totalLen) {
            buffer = chunk.copyOf()
            expectedLength = totalLen
            lastChunkAt = now
            return null
        }

        return chunk
    }
}

@SuppressLint("MissingPermission")
class TozoBleManager(private val context: Context) {

    companion object {
        const val TAG = "TozoBleManager"
        private const val GATT_CONNECT_TIMEOUT_MS = 3500L
        private const val MTU_REQUEST_SIZE = 512
        private const val MTU_TIMEOUT_MS = 600L
        private const val READ_GAP_MS = 90L
        private const val WRITE_GAP_MS = 180L

        private fun isTozoName(name: String?): Boolean {
            if (name.isNullOrBlank()) return false
            return name.contains("TOZO", ignoreCase = true) ||
                name.contains("AeroSound", ignoreCase = true) ||
                name.contains("A3", ignoreCase = true)
        }

        private fun isTozoMac(address: String?): Boolean {
            if (address.isNullOrBlank()) return false
            return address.startsWith("94:4B:F8", ignoreCase = true) ||
                address.startsWith("00:42", ignoreCase = true) ||
                address.startsWith("E8:07", ignoreCase = true) ||
                address.startsWith("70:C9", ignoreCase = true)
        }

        @Volatile
        private var INSTANCE: TozoBleManager? = null

        fun getInstance(context: Context): TozoBleManager {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: TozoBleManager(context.applicationContext).also { INSTANCE = it }
            }
        }

        val SERVICE_UUID: UUID = UUID.fromString("0000b610-0000-1000-8000-00805f9b34fb")
        val WRITE_UUID: UUID = UUID.fromString("0000b611-0000-1000-8000-00805f9b34fb")
        val NOTIFY_UUID: UUID = UUID.fromString("0000b612-0000-1000-8000-00805f9b34fb")
        val CCCD_UUID: UUID = UUID.fromString("00002902-0000-1000-8000-00805f9b34fb")

        val DEFAULT_QS = byteArrayOf(0x05, 0x06, 0x07, 0x08, 0x0a, 0x0c, 0x0e, 0x10, 0x12, 0x14)

        fun encodeEqGainByte(gainDb: Float): Byte {
            val raw = (gainDb.coerceIn(-10.0f, 10.0f) * 10.0f).roundToInt()
            return (raw and 0xFF).toByte()
        }

        fun verifyPacketChecksum(data: ByteArray): Boolean {
            if (data.size < 4) return false
            val payloadLen = data[2].toInt() and 0xFF
            val checksumIndex = 3 + payloadLen
            if (data.size <= checksumIndex) return false
            var chk = 0
            for (i in 3 until checksumIndex) {
                chk = (chk + (data[i].toInt() and 0xFF)) and 0xFF
            }
            return (data[checksumIndex].toInt() and 0xFF) == chk
        }

        fun buildPacket(cmdHeader: ByteArray, payload: ByteArray = ByteArray(0)): ByteArray {
            val packet = ByteArray(cmdHeader.size + 1 + payload.size + 1)
            System.arraycopy(cmdHeader, 0, packet, 0, cmdHeader.size)
            packet[cmdHeader.size] = (payload.size and 0xFF).toByte()
            if (payload.isNotEmpty()) {
                System.arraycopy(payload, 0, packet, cmdHeader.size + 1, payload.size)
            }
            var chk = 0
            for (b in payload) {
                chk = (chk + (b.toInt() and 0xFF)) and 0xFF
            }
            packet[packet.size - 1] = chk.toByte()
            return packet
        }

        fun parseTouchConfig(data: ByteArray): TouchConfig {
            if (data.size < 13) return TouchConfig()
            return TouchConfig(
                leftSingle = TouchAction.fromCode(data[3]),
                leftDouble = TouchAction.fromCode(data[4]),
                leftTriple = TouchAction.fromCode(data[5]),
                leftLong = TouchAction.fromCode(data[6]),
                rightSingle = TouchAction.fromCode(data[8]),
                rightDouble = TouchAction.fromCode(data[9]),
                rightTriple = TouchAction.fromCode(data[10]),
                rightLong = TouchAction.fromCode(data[11])
            )
        }
    }

    private val prefs = context.getSharedPreferences("tozo_ble_prefs", Context.MODE_PRIVATE)
    private val appPrefs = context.getSharedPreferences(TOZO_PREFS_NAME, Context.MODE_PRIVATE)

    private val bluetoothManager = context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
    private val bluetoothAdapter = bluetoothManager?.adapter
    @Volatile
    private var bluetoothGatt: BluetoothGatt? = null
    @Volatile
    private var writeChar: BluetoothGattCharacteristic? = null

    private class BleCommand(
        val gatt: BluetoothGatt,
        val characteristic: BluetoothGattCharacteristic,
        val bytes: ByteArray,
        val desc: String,
        val minGapMs: Long
    )

    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private val commandChannel = Channel<BleCommand>(Channel.UNLIMITED)
    @Volatile
    private var scanTimeoutJob: Job? = null
    @Volatile
    private var connectTimeoutJob: Job? = null
    @Volatile
    private var mtuTimeoutJob: Job? = null
    @Volatile
    private var bootNoiseJob: Job? = null
    @Volatile
    private var verifyGameJob: Job? = null
    @Volatile
    private var telemetryJob: Job? = null
    @Volatile
    private var flushJob: Job? = null
    @Volatile
    private var retryScanJob: Job? = null
    private val rxReassembler = NotificationReassembler()
    @Volatile
    private var hasTriedScanInAttempt = false
    @Volatile
    private var discoveryStarted = false

    private val _isConnected = MutableStateFlow(false)
    val isConnected: StateFlow<Boolean> = _isConnected.asStateFlow()

    private val _isConnecting = MutableStateFlow(false)
    val isConnecting: StateFlow<Boolean> = _isConnecting.asStateFlow()

    private val _isBluetoothEnabled = MutableStateFlow(bluetoothAdapter?.isEnabled == true)
    val isBluetoothEnabled: StateFlow<Boolean> = _isBluetoothEnabled.asStateFlow()

    private val btReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            when (intent?.action) {
                BluetoothAdapter.ACTION_STATE_CHANGED -> {
                    val state = intent.getIntExtra(BluetoothAdapter.EXTRA_STATE, BluetoothAdapter.ERROR)
                    when (state) {
                        BluetoothAdapter.STATE_ON -> {
                            Log.d(TAG, "System broadcast: Bluetooth enabled")
                            _isBluetoothEnabled.value = true
                            if (_statusText.value.contains("Bluetooth is off — open Settings to enable", ignoreCase = true)) {
                                _statusText.value = "Disconnected"
                            }
                            if (!_isConnected.value && !_isConnecting.value) {
                                connect()
                            }
                        }
                        BluetoothAdapter.STATE_OFF, BluetoothAdapter.STATE_TURNING_OFF -> {
                            Log.d(TAG, "System broadcast: Bluetooth disabled")
                            _isBluetoothEnabled.value = false
                            _statusText.value = "Bluetooth is off — open Settings to enable"
                            disconnect()
                        }
                    }
                }
                BluetoothDevice.ACTION_ACL_CONNECTED -> {
                    val device = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE, BluetoothDevice::class.java)
                    } else {
                        @Suppress("DEPRECATION")
                        intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE)
                    }
                    val devName = try {
                        device?.name ?: ""
                    } catch (_: SecurityException) {
                        ""
                    }
                    if (isTozoName(devName)) {
                        Log.d(TAG, "System broadcast: TOZO ACL connected ($devName)")
                        if (!_isConnected.value && !_isConnecting.value) {
                            connect()
                        }
                    }
                }
            }
        }
    }

    private val _connectedDeviceName = MutableStateFlow(
        prefs.getString("last_name", "TOZO AeroSound") ?: "TOZO AeroSound"
    )
    val connectedDeviceName: StateFlow<String> = _connectedDeviceName.asStateFlow()

    private val _connectedDeviceAddress = MutableStateFlow(
        prefs.getString("last_mac", "") ?: ""
    )
    val connectedDeviceAddress: StateFlow<String> = _connectedDeviceAddress.asStateFlow()

    private val _statusText = MutableStateFlow("Ready")
    val statusText: StateFlow<String> = _statusText.asStateFlow()

    private val _batteryLeft = MutableStateFlow(0)
    val batteryLeft: StateFlow<Int> = _batteryLeft.asStateFlow()

    private val _batteryRight = MutableStateFlow(0)
    val batteryRight: StateFlow<Int> = _batteryRight.asStateFlow()

    private val _firmwareVersion = MutableStateFlow("--")
    val firmwareVersion: StateFlow<String> = _firmwareVersion.asStateFlow()

    private val savedNoiseName = prefs.getString("last_noise_mode", NoiseMode.NORMAL.name) ?: NoiseMode.NORMAL.name
    private val initialNoiseMode = try {
        NoiseMode.valueOf(savedNoiseName)
    } catch (_: Exception) {
        NoiseMode.NORMAL
    }
    private val _currentNoiseMode = MutableStateFlow(initialNoiseMode)
    val currentNoiseMode: StateFlow<NoiseMode> = _currentNoiseMode.asStateFlow()

    private val _isGameMode = MutableStateFlow(prefs.getBoolean("last_game_mode", false))
    val isGameMode: StateFlow<Boolean> = _isGameMode.asStateFlow()

    private val pendingNoiseMode = AtomicReference<NoiseMode?>(null)
    private val pendingGameMode = AtomicReference<Boolean?>(null)

    private val savedEqList = prefs.getString("last_eq_gains", null)?.split(",")?.mapNotNull { it.toFloatOrNull() }?.takeIf { it.size == 10 } ?: List(10) { 0.0f }
    private val _currentEq = MutableStateFlow(savedEqList)
    val currentEq: StateFlow<List<Float>> = _currentEq.asStateFlow()

    private val _eqSyncRevision = MutableStateFlow(0)
    val eqSyncRevision: StateFlow<Int> = _eqSyncRevision.asStateFlow()

    private val savedTouchConfig = TouchConfig(
        leftSingle = TouchAction.fromCode(prefs.getInt("touch_left_single", TouchAction.NONE.code.toInt()).toByte()),
        leftDouble = TouchAction.fromCode(prefs.getInt("touch_left_double", TouchAction.PREV_TRACK.code.toInt()).toByte()),
        leftTriple = TouchAction.fromCode(prefs.getInt("touch_left_triple", TouchAction.VOICE_ASSISTANT.code.toInt()).toByte()),
        leftLong = TouchAction.fromCode(prefs.getInt("touch_left_long", TouchAction.VOLUME_DOWN.code.toInt()).toByte()),
        rightSingle = TouchAction.fromCode(prefs.getInt("touch_right_single", TouchAction.NONE.code.toInt()).toByte()),
        rightDouble = TouchAction.fromCode(prefs.getInt("touch_right_double", TouchAction.NEXT_TRACK.code.toInt()).toByte()),
        rightTriple = TouchAction.fromCode(prefs.getInt("touch_right_triple", TouchAction.PLAY_PAUSE.code.toInt()).toByte()),
        rightLong = TouchAction.fromCode(prefs.getInt("touch_right_long", TouchAction.VOLUME_UP.code.toInt()).toByte())
    )
    private val _touchConfig = MutableStateFlow(savedTouchConfig)
    val touchConfig: StateFlow<TouchConfig> = _touchConfig.asStateFlow()

    @Volatile
    private var simulationEnabled = false

    private val simulator: EarbudSimulator? = if (SimulationProvider.SUPPORTED) {
        SimulationProvider.create(object : EarbudSimulationHost {
            override val scope: CoroutineScope
                get() = this@TozoBleManager.scope

            override fun currentSimulatedState(): SimulatedEarbudState = snapshotSimulatedState()

            override fun applySimulatedState(state: SimulatedEarbudState) = applySimulatedStateInternal(state)
        })
    } else {
        null
    }

    @Volatile
    private var isScanning = false

    init {
        val filter = IntentFilter().apply {
            addAction(BluetoothAdapter.ACTION_STATE_CHANGED)
            addAction(BluetoothDevice.ACTION_ACL_CONNECTED)
        }
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.registerReceiver(btReceiver, filter, Context.RECEIVER_NOT_EXPORTED)
            } else {
                context.registerReceiver(btReceiver, filter)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error registering Bluetooth broadcast receiver", e)
        }
        scope.launch {
            for (cmd in commandChannel) {
                sendMutex.withLock {
                    if (simulationEnabled || cmd.gatt !== bluetoothGatt || writeChar == null) return@withLock
                    writeBytesLocked(cmd.gatt, cmd.characteristic, cmd.bytes, cmd.desc, cmd.minGapMs)
                }
            }
        }
    }

    private val scanCallback = object : ScanCallback() {
        override fun onScanResult(callbackType: Int, result: ScanResult?) {
            val device = result?.device ?: return
            val name = (try { device.name } catch (_: SecurityException) { null })
                ?: result.scanRecord?.deviceName
                ?: ""
            val address = device.address

            val hasTozoService = result.scanRecord?.serviceUuids?.any {
                it.uuid == SERVICE_UUID
            } == true

            val isTozoName = isTozoName(name)
            val isTozoMac = isTozoMac(address)

            // Check manufacturer data (TOZO uses 0xFF with 4-byte 'WOER' marker)
            var hasTozoManufacturer = false
            val mfgData = result.scanRecord?.bytes
            if (mfgData != null && mfgData.size >= 4) {
                for (i in 0..mfgData.size - 4) {
                    if (mfgData[i] == 'W'.code.toByte() &&
                        mfgData[i + 1] == 'O'.code.toByte() &&
                        mfgData[i + 2] == 'E'.code.toByte() &&
                        mfgData[i + 3] == 'R'.code.toByte()
                    ) {
                        hasTozoManufacturer = true
                        break
                    }
                }
            }

            if (isTozoName || hasTozoService || isTozoMac || hasTozoManufacturer) {
                Log.d(TAG, "Discovered TOZO earbud via BLE: $name ($address)")
                stopScan()
                _connectedDeviceName.value = if (name.isNotBlank()) name else "TOZO AeroSound 3"
                _connectedDeviceAddress.value = address
                connectToDevice(device)
            }
        }

        override fun onScanFailed(errorCode: Int) {
            Log.e(TAG, "BLE Scan failed: $errorCode")
            isScanning = false
            _isConnecting.value = false
            _statusText.value = "Couldn't scan — move closer and tap CONNECT"
        }
    }

    private fun startScan() {
        val scanner = bluetoothAdapter?.bluetoothLeScanner
        if (scanner == null) {
            _statusText.value = "Bluetooth scanning unavailable — check system settings"
            _isConnecting.value = false
            return
        }

        if (isScanning) return
        isScanning = true
        hasTriedScanInAttempt = true
        _statusText.value = "Scanning for TOZO devices..."

        val settings = ScanSettings.Builder()
            .setScanMode(ScanSettings.SCAN_MODE_LOW_LATENCY)
            .build()

        try {
            scanner.startScan(null, settings, scanCallback)
            scanTimeoutJob?.cancel()
            scanTimeoutJob = scope.launch {
                delay(8000)
                if (isScanning && !_isConnected.value) {
                    stopScan()
                    _isConnecting.value = false
                    _statusText.value = "No earbuds found — open the case and tap CONNECT"
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "startScan error", e)
            isScanning = false
            _isConnecting.value = false
            _statusText.value = "Scan failed — move closer and tap CONNECT"
        }
    }

    private fun stopScan() {
        scanTimeoutJob?.cancel()
        scanTimeoutJob = null
        if (!isScanning) return
        try {
            bluetoothAdapter?.bluetoothLeScanner?.stopScan(scanCallback)
        } catch (e: Exception) {
            Log.e(TAG, "stopScan error", e)
        }
        isScanning = false
    }

    private fun ensureSimulationIfConfigured(): Boolean {
        if (!SimulationProvider.SUPPORTED) return false
        if (!simulationEnabled && appPrefs.getBoolean(KEY_DEBUG_SIMULATION_ENABLED, false)) {
            setSimulationEnabled(true)
        }
        return simulationEnabled && simulator != null
    }

    fun setSimulationEnabled(enabled: Boolean) {
        if (!SimulationProvider.SUPPORTED) return
        if (simulationEnabled == enabled) return
        simulationEnabled = enabled
        if (enabled) {
            stopScan()
            cancelActiveSessionJobs()
            drainCommandQueue()
            discoveryStarted = false
            rxReassembler.clear()
            pendingNoiseMode.set(null)
            pendingGameMode.set(null)
            try {
                bluetoothGatt?.disconnect()
                bluetoothGatt?.close()
            } catch (_: Exception) {}
            bluetoothGatt = null
            writeChar = null
            _isConnected.value = false
            _isConnecting.value = false
            _batteryLeft.value = 0
            _batteryRight.value = 0
            _firmwareVersion.value = "--"
            _statusText.value = "Disconnected"
            _isBluetoothEnabled.value = true
            simulator?.onEnabledChanged(true)
        } else {
            simulator?.onEnabledChanged(false)
            pendingNoiseMode.set(null)
            pendingGameMode.set(null)
            _isConnected.value = false
            _isConnecting.value = false
            _batteryLeft.value = 0
            _batteryRight.value = 0
            _firmwareVersion.value = "--"
            _isBluetoothEnabled.value = bluetoothAdapter?.isEnabled == true
            _statusText.value = "Disconnected"
        }
    }

    private fun snapshotSimulatedState(): SimulatedEarbudState = SimulatedEarbudState(
        connected = _isConnected.value,
        connecting = _isConnecting.value,
        deviceName = _connectedDeviceName.value,
        deviceAddress = _connectedDeviceAddress.value,
        statusText = _statusText.value,
        batteryLeft = _batteryLeft.value,
        batteryRight = _batteryRight.value,
        firmwareVersion = _firmwareVersion.value,
        noiseMode = _currentNoiseMode.value,
        gameMode = _isGameMode.value,
        eqGains = _currentEq.value,
        touchConfig = _touchConfig.value,
        eqSyncRevision = _eqSyncRevision.value
    )

    private fun applySimulatedStateInternal(state: SimulatedEarbudState) {
        _isConnected.value = state.connected
        _isConnecting.value = state.connecting
        _connectedDeviceName.value = state.deviceName
        _connectedDeviceAddress.value = state.deviceAddress
        _statusText.value = state.statusText
        _batteryLeft.value = state.batteryLeft
        _batteryRight.value = state.batteryRight
        _firmwareVersion.value = state.firmwareVersion
        _currentNoiseMode.value = state.noiseMode
        _isGameMode.value = state.gameMode
        _currentEq.value = state.eqGains
        _touchConfig.value = state.touchConfig
        if (state.eqSyncRevision != _eqSyncRevision.value) {
            _eqSyncRevision.value = state.eqSyncRevision
        }
        if (simulationEnabled) {
            _isBluetoothEnabled.value = true
        }
        prefs.edit()
            .putString("last_name", state.deviceName)
            .putString("last_mac", state.deviceAddress)
            .putString("last_noise_mode", state.noiseMode.name)
            .putBoolean("last_game_mode", state.gameMode)
            .putString("last_eq_gains", state.eqGains.joinToString(","))
            .putInt("touch_left_single", state.touchConfig.leftSingle.code.toInt())
            .putInt("touch_left_double", state.touchConfig.leftDouble.code.toInt())
            .putInt("touch_left_triple", state.touchConfig.leftTriple.code.toInt())
            .putInt("touch_left_long", state.touchConfig.leftLong.code.toInt())
            .putInt("touch_right_single", state.touchConfig.rightSingle.code.toInt())
            .putInt("touch_right_double", state.touchConfig.rightDouble.code.toInt())
            .putInt("touch_right_triple", state.touchConfig.rightTriple.code.toInt())
            .putInt("touch_right_long", state.touchConfig.rightLong.code.toInt())
            .apply()
    }

    fun connect(explicitMac: String? = null) {
        if (ensureSimulationIfConfigured()) {
            simulator?.connect(explicitMac)
            return
        }
        val adapter = (context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager)?.adapter ?: bluetoothAdapter
        val isEnabled = adapter?.isEnabled == true
        _isBluetoothEnabled.value = isEnabled
        if (!isEnabled) {
            _statusText.value = "Bluetooth is off — open Settings to enable"
            _isConnecting.value = false
            return
        }

        if (_isConnected.value && writeChar != null) {
            queryDeviceTelemetry()
            return
        }

        if (_isConnecting.value) {
            return
        }

        disconnect()
        _isConnecting.value = true
        hasTriedScanInAttempt = false
        _statusText.value = "Connecting..."

        val savedMac = prefs.getString("last_mac", null)

        // 1. Explicit MAC address provided
        if (!explicitMac.isNullOrBlank() && BluetoothAdapter.checkBluetoothAddress(explicitMac)) {
            try {
                val device = adapter.getRemoteDevice(explicitMac)
                _connectedDeviceAddress.value = explicitMac
                connectToDevice(device)
                return
            } catch (e: Exception) {
                Log.w(TAG, "Invalid explicit MAC: $explicitMac")
            }
        }

        // 2. Check already-connected GATT devices in the system before falling back
        try {
            val connectedGatt = bluetoothManager?.getConnectedDevices(BluetoothProfile.GATT)
            val activeTozo = connectedGatt?.firstOrNull { d ->
                isTozoName(d.name) ||
                    (savedMac != null && d.address.equals(savedMac, ignoreCase = true)) ||
                    isTozoMac(d.address)
            }
            if (activeTozo != null) {
                Log.w(TAG, "Reusing system-connected GATT device: ${activeTozo.name} (${activeTozo.address})")
                if (!activeTozo.name.isNullOrBlank()) {
                    _connectedDeviceName.value = activeTozo.name
                }
                _connectedDeviceAddress.value = activeTozo.address
                connectToDevice(activeTozo)
                return
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error checking connected GATT devices", e)
        }

        // 3. Check last known GATT connected MAC address (PRIORITY: verified BLE GATT address)
        if (!savedMac.isNullOrBlank() && BluetoothAdapter.checkBluetoothAddress(savedMac)) {
            try {
                val device = adapter.getRemoteDevice(savedMac)
                _connectedDeviceAddress.value = savedMac
                Log.w(TAG, "Reconnecting directly to saved device: $savedMac")
                connectToDevice(device)
                return
            } catch (e: Exception) {
                Log.w(TAG, "Connection to saved address failed, scanning for devices...", e)
            }
        }

        // 4. Check bonded devices (LE or DUAL only, ignore Classic audio MAC)
        try {
            val bonded = adapter.bondedDevices
            val tozoBonded = bonded?.firstOrNull { d ->
                isTozoName(d.name) && (d.type == BluetoothDevice.DEVICE_TYPE_LE || d.type == BluetoothDevice.DEVICE_TYPE_DUAL)
            }
            if (tozoBonded != null) {
                Log.w(TAG, "Connecting to bonded TOZO LE device: ${tozoBonded.name} (${tozoBonded.address})")
                _connectedDeviceName.value = tozoBonded.name ?: "TOZO AeroSound 3"
                _connectedDeviceAddress.value = tozoBonded.address
                connectToDevice(tozoBonded)
                return
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error checking bonded devices", e)
        }

        // 5. Dynamically scan for nearby TOZO devices
        startScan()
    }

    private fun cancelConnectTimeout() {
        connectTimeoutJob?.cancel()
        connectTimeoutJob = null
    }

    private fun cancelMtuTimeout() {
        mtuTimeoutJob?.cancel()
        mtuTimeoutJob = null
    }

    private fun cancelActiveSessionJobs() {
        cancelConnectTimeout()
        cancelMtuTimeout()
        retryScanJob?.cancel()
        retryScanJob = null
        flushJob?.cancel()
        flushJob = null
        telemetryJob?.cancel()
        telemetryJob = null
        bootNoiseJob?.cancel()
        bootNoiseJob = null
        verifyGameJob?.cancel()
        verifyGameJob = null
    }

    private fun drainCommandQueue() {
        while (commandChannel.tryReceive().isSuccess) {
            // Discard commands queued for a closed GATT session
        }
    }

    private fun startServiceDiscoveryOnce(gatt: BluetoothGatt?) {
        if (gatt == null || gatt !== bluetoothGatt || discoveryStarted) return
        discoveryStarted = true
        cancelMtuTimeout()
        gatt.discoverServices()
    }

    private fun connectToDevice(device: BluetoothDevice) {
        val displayName = device.name ?: _connectedDeviceName.value
        _statusText.value = "Connecting to $displayName..."
        Log.w(TAG, "Connecting to ${device.address}")

        cancelConnectTimeout()
        cancelMtuTimeout()
        discoveryStarted = false
        rxReassembler.clear()
        try {
            try {
                bluetoothGatt?.disconnect()
                bluetoothGatt?.close()
            } catch (_: Exception) {}
            bluetoothGatt = null

            bluetoothGatt = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                device.connectGatt(context, false, gattCallback, BluetoothDevice.TRANSPORT_LE)
            } else {
                device.connectGatt(context, false, gattCallback)
            }

            connectTimeoutJob = scope.launch {
                delay(GATT_CONNECT_TIMEOUT_MS)
                if (_isConnecting.value && !_isConnected.value && !isScanning) {
                    Log.w(TAG, "GATT connect timed out after ${GATT_CONNECT_TIMEOUT_MS}ms (${device.address})")
                    try {
                        bluetoothGatt?.disconnect()
                        bluetoothGatt?.close()
                    } catch (_: Exception) {}
                    bluetoothGatt = null
                    writeChar = null
                    if (!hasTriedScanInAttempt) {
                        hasTriedScanInAttempt = true
                        _statusText.value = "Scanning for TOZO devices..."
                        startScan()
                    } else {
                        _isConnecting.value = false
                        _statusText.value = "Connection timed out — open the case and tap CONNECT"
                    }
                }
            }
        } catch (e: Exception) {
            cancelConnectTimeout()
            _isConnecting.value = false
            _statusText.value = "Connection failed — move closer and tap CONNECT"
            Log.e(TAG, "Connect error", e)
        }
    }

    fun disconnect() {
        if (ensureSimulationIfConfigured()) {
            simulator?.disconnect()
            return
        }
        stopScan()
        cancelActiveSessionJobs()
        drainCommandQueue()
        discoveryStarted = false
        rxReassembler.clear()
        try {
            bluetoothGatt?.disconnect()
            bluetoothGatt?.close()
        } catch (e: Exception) {
            Log.e(TAG, "Disconnect error", e)
        }
        bluetoothGatt = null
        writeChar = null
        _isConnecting.value = false
        _isConnected.value = false
        _batteryLeft.value = 0
        _batteryRight.value = 0
        _firmwareVersion.value = "--"
        _statusText.value = "Disconnected"
    }

    private val gattCallback = object : BluetoothGattCallback() {
        override fun onConnectionStateChange(gatt: BluetoothGatt?, status: Int, newState: Int) {
            if (gatt != null && gatt !== bluetoothGatt) {
                try {
                    gatt.close()
                } catch (_: Exception) {}
                return
            }
            if (status != BluetoothGatt.GATT_SUCCESS) {
                cancelConnectTimeout()
                cancelMtuTimeout()
                discoveryStarted = false
                rxReassembler.clear()
                Log.w(TAG, "onConnectionStateChange failed status: $status")
                val wasConnecting = _isConnecting.value
                try {
                    bluetoothGatt?.close()
                } catch (_: Exception) {}
                bluetoothGatt = null
                writeChar = null
                _isConnected.value = false
                _batteryLeft.value = 0
                _batteryRight.value = 0
                _firmwareVersion.value = "--"

                if (wasConnecting && !isScanning && !hasTriedScanInAttempt) {
                    hasTriedScanInAttempt = true
                    Log.w(TAG, "GATT failed ($status), switching to automatic BLE scan...")
                    _statusText.value = "Scanning for TOZO devices..."
                    retryScanJob?.cancel()
                    retryScanJob = scope.launch {
                        delay(250)
                        if (!simulationEnabled && _isConnecting.value && !_isConnected.value) {
                            startScan()
                        }
                    }
                } else {
                    _isConnecting.value = false
                    _statusText.value = if (wasConnecting) {
                        "Connection failed — open the case and tap CONNECT"
                    } else {
                        "Disconnected — tap CONNECT to retry"
                    }
                }
                return
            }

            if (newState == BluetoothProfile.STATE_CONNECTED) {
                cancelConnectTimeout()
                cancelMtuTimeout()
                discoveryStarted = false
                rxReassembler.clear()
                Log.w(TAG, "GATT Connected! Requesting high priority and MTU...")
                _statusText.value = "Connecting services..."
                try {
                    gatt?.requestConnectionPriority(BluetoothGatt.CONNECTION_PRIORITY_HIGH)
                } catch (_: Exception) {}
                val mtuRequested = try {
                    gatt?.requestMtu(MTU_REQUEST_SIZE) == true
                } catch (_: Exception) {
                    false
                }
                if (mtuRequested) {
                    mtuTimeoutJob = scope.launch {
                        delay(MTU_TIMEOUT_MS)
                        startServiceDiscoveryOnce(gatt)
                    }
                } else {
                    startServiceDiscoveryOnce(gatt)
                }
            } else if (newState == BluetoothProfile.STATE_DISCONNECTED) {
                cancelConnectTimeout()
                cancelMtuTimeout()
                discoveryStarted = false
                rxReassembler.clear()
                Log.w(TAG, "GATT Disconnected")
                _isConnecting.value = false
                _isConnected.value = false
                _batteryLeft.value = 0
                _batteryRight.value = 0
                _firmwareVersion.value = "--"
                _statusText.value = "Disconnected — tap CONNECT to retry"
                try {
                    bluetoothGatt?.close()
                } catch (_: Exception) {}
                bluetoothGatt = null
                writeChar = null
            }
        }

        override fun onMtuChanged(gatt: BluetoothGatt?, mtu: Int, status: Int) {
            if (gatt !== bluetoothGatt) return
            Log.w(TAG, "MTU changed: mtu=$mtu status=$status")
            startServiceDiscoveryOnce(gatt)
        }

        override fun onServicesDiscovered(gatt: BluetoothGatt?, status: Int) {
            if (gatt !== bluetoothGatt) return
            _isConnecting.value = false
            if (status == BluetoothGatt.GATT_SUCCESS && gatt != null) {
                val service = gatt.getService(SERVICE_UUID)
                if (service != null) {
                    writeChar = service.getCharacteristic(WRITE_UUID)
                    val notifyChar = service.getCharacteristic(NOTIFY_UUID)

                    if (writeChar != null) {
                        _isConnected.value = true
                        _statusText.value = "Connected"
                        val dev = gatt.device
                        if (dev != null) {
                            _connectedDeviceAddress.value = dev.address
                            if (!dev.name.isNullOrBlank()) {
                                _connectedDeviceName.value = dev.name
                            }
                            prefs.edit().putString("last_mac", dev.address).putString("last_name", _connectedDeviceName.value).apply()
                        }
                    } else {
                        _isConnected.value = false
                        _statusText.value = "Earbud control not ready — reconnect"
                    }

                    if (notifyChar != null) {
                        gatt.setCharacteristicNotification(notifyChar, true)
                        val descriptor = notifyChar.getDescriptor(CCCD_UUID)
                        var descriptorWriteInitiated = false
                        if (descriptor != null) {
                            val res = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                gatt.writeDescriptor(descriptor, BluetoothGattDescriptor.ENABLE_NOTIFICATION_VALUE) == BluetoothStatusCodes.SUCCESS
                            } else {
                                @Suppress("DEPRECATION")
                                descriptor.value = BluetoothGattDescriptor.ENABLE_NOTIFICATION_VALUE
                                @Suppress("DEPRECATION")
                                gatt.writeDescriptor(descriptor)
                            }
                            descriptorWriteInitiated = res
                        }
                        if (!descriptorWriteInitiated) {
                            Log.w(TAG, "CCCD descriptor write could not be initiated, falling back to query directly")
                            flushPendingAndQueryTelemetry()
                        }
                    } else {
                        flushPendingAndQueryTelemetry()
                    }
                } else {
                    _isConnected.value = false
                    _statusText.value = "Unsupported earbud — needs AeroSound 3"
                }
            } else {
                _statusText.value = "Couldn't read earbud — reconnect"
            }
        }

        @Suppress("DEPRECATION", "OVERRIDE_DEPRECATION")
        override fun onDescriptorWrite(gatt: BluetoothGatt?, descriptor: BluetoothGattDescriptor?, status: Int) {
            Log.w(TAG, "onDescriptorWrite uuid=${descriptor?.uuid} status=$status")
            if (descriptor?.uuid == CCCD_UUID && status == BluetoothGatt.GATT_SUCCESS) {
                flushPendingAndQueryTelemetry()
            } else if (status != BluetoothGatt.GATT_SUCCESS) {
                Log.w(TAG, "CCCD descriptor write failed ($status), launching fallback telemetry query")
                flushPendingAndQueryTelemetry()
            }
        }

        @Suppress("DEPRECATION", "OVERRIDE_DEPRECATION")
        override fun onCharacteristicChanged(gatt: BluetoothGatt?, characteristic: BluetoothGattCharacteristic?) {
            if (characteristic?.uuid == NOTIFY_UUID) {
                val data = characteristic.value ?: return
                rxReassembler.feed(data)?.let { parseNotification(it) }
            }
        }

        override fun onCharacteristicChanged(
            gatt: BluetoothGatt,
            characteristic: BluetoothGattCharacteristic,
            value: ByteArray
        ) {
            if (characteristic.uuid == NOTIFY_UUID) {
                rxReassembler.feed(value)?.let { parseNotification(it) }
            }
        }
    }

    private fun parseNotification(data: ByteArray) {
        val hexStr = data.joinToString("") { "%02x".format(it) }
        if (!verifyPacketChecksum(data)) {
            Log.w(TAG, "Dropped packet with invalid checksum: $hexStr")
            return
        }
        Log.w(TAG, "RECV Earbud Notification: $hexStr")

        // 1. Battery: 00 02 02 [L] [R] [CHK] or 20 0e 02 [L] [R] [CHK] (Autonomous event)
        if ((hexStr.startsWith("000202") || hexStr.startsWith("200e02")) && data.size >= 5) {
            _batteryLeft.value = data[3].toInt() and 0xFF
            _batteryRight.value = data[4].toInt() and 0xFF
        }
        // 2. Firmware: 00 01 06 00 00 [L] 00 00 [R] [CHK]
        else if (hexStr.startsWith("000106") && data.size >= 10) {
            val l = "${data[3]}.${data[4]}.${data[5]}"
            _firmwareVersion.value = "v$l"
        }
        // 3. Game Mode: 00 06 01 [status] [chk] or 20 0f 01 [status] [chk]
        else if ((hexStr.startsWith("000601") || hexStr.startsWith("200f01")) && data.size >= 4) {
            _isGameMode.value = (data[3].toInt() == 1)
        }
        // 4. Noise Mode:
        // 4a. True 5-mode status: 00 28 01 [mode] [chk] or 20 30 01 [mode] [chk]
        else if ((hexStr.startsWith("002801") || hexStr.startsWith("203001")) && data.size >= 4) {
            val mode = NoiseMode.fromCode(data[3].toInt())
            _currentNoiseMode.value = mode
            prefs.edit().putString("last_noise_mode", mode.name).apply()
        }
        // 4b. Boot-up ANC mode: 00 11 01 [mode] [chk]
        else if (hexStr.startsWith("001101") && data.size >= 4) {
            val mode = NoiseMode.fromCode(data[3].toInt())
            if (_currentNoiseMode.value == NoiseMode.NORMAL && mode != NoiseMode.NORMAL) {
                _currentNoiseMode.value = mode
                prefs.edit().putString("last_noise_mode", mode.name).apply()
            }
        }
        // 4c. Individual mode autonomous events or responses:
        else if ((hexStr.startsWith("000401") || hexStr.startsWith("201101")) && data.size >= 4) {
            if (data[3].toInt() == 1) {
                _currentNoiseMode.value = NoiseMode.ANC
                prefs.edit().putString("last_noise_mode", NoiseMode.ANC.name).apply()
            } else if (_currentNoiseMode.value == NoiseMode.ANC) {
                _currentNoiseMode.value = NoiseMode.NORMAL
                prefs.edit().putString("last_noise_mode", NoiseMode.NORMAL.name).apply()
            }
        }
        else if ((hexStr.startsWith("000501") || hexStr.startsWith("201001")) && data.size >= 4) {
            if (data[3].toInt() == 1) {
                _currentNoiseMode.value = NoiseMode.TRANSPARENCY
                prefs.edit().putString("last_noise_mode", NoiseMode.TRANSPARENCY.name).apply()
            } else if (_currentNoiseMode.value == NoiseMode.TRANSPARENCY) {
                _currentNoiseMode.value = NoiseMode.NORMAL
                prefs.edit().putString("last_noise_mode", NoiseMode.NORMAL.name).apply()
            }
        }
        else if ((hexStr.startsWith("000701") || hexStr.startsWith("201301")) && data.size >= 4) {
            if (data[3].toInt() == 1) {
                _currentNoiseMode.value = NoiseMode.REDUCE_WIND
                prefs.edit().putString("last_noise_mode", NoiseMode.REDUCE_WIND.name).apply()
            } else if (_currentNoiseMode.value == NoiseMode.REDUCE_WIND) {
                _currentNoiseMode.value = NoiseMode.NORMAL
                prefs.edit().putString("last_noise_mode", NoiseMode.NORMAL.name).apply()
            }
        }
        else if ((hexStr.startsWith("000801") || hexStr.startsWith("201401")) && data.size >= 4) {
            if (data[3].toInt() == 1) {
                _currentNoiseMode.value = NoiseMode.LEISURE
                prefs.edit().putString("last_noise_mode", NoiseMode.LEISURE.name).apply()
            } else if (_currentNoiseMode.value == NoiseMode.LEISURE) {
                _currentNoiseMode.value = NoiseMode.NORMAL
                prefs.edit().putString("last_noise_mode", NoiseMode.NORMAL.name).apply()
            }
        }
        // 5. EQ Status: 00 0b 14 [10 bytes] ... or 20 12 14 [10 bytes] ...
        else if ((hexStr.startsWith("000b14") || hexStr.startsWith("201214")) && data.size >= 13) {
            val list = mutableListOf<Float>()
            for (i in 3 until 13) {
                val b = data[i]
                val valDb = if (b < 128) b.toFloat() / 10.0f else (b - 256).toFloat() / 10.0f
                list.add(valDb)
            }
            _currentEq.value = list
            prefs.edit().putString("last_eq_gains", list.joinToString(",")).apply()
            _eqSyncRevision.update { it + 1 }
        }
        // 6. Touch Configuration: 00 03 0a [5B Left] [5B Right] [chk]
        else if (hexStr.startsWith("00030a") && data.size >= 13) {
            val cfg = parseTouchConfig(data)
            _touchConfig.value = cfg
            prefs.edit()
                .putInt("touch_left_single", cfg.leftSingle.code.toInt())
                .putInt("touch_left_double", cfg.leftDouble.code.toInt())
                .putInt("touch_left_triple", cfg.leftTriple.code.toInt())
                .putInt("touch_left_long", cfg.leftLong.code.toInt())
                .putInt("touch_right_single", cfg.rightSingle.code.toInt())
                .putInt("touch_right_double", cfg.rightDouble.code.toInt())
                .putInt("touch_right_triple", cfg.rightTriple.code.toInt())
                .putInt("touch_right_long", cfg.rightLong.code.toInt())
                .apply()
        }
    }

    private fun flushPendingAndQueryTelemetry() {
        flushJob?.cancel()
        flushJob = scope.launch {
            delay(50)
            if (simulationEnabled || !_isConnected.value || writeChar == null) return@launch
            pendingNoiseMode.getAndSet(null)?.let { mode ->
                setNoiseMode(mode)
                delay(200)
            }
            pendingGameMode.getAndSet(null)?.let { enable ->
                setGameMode(enable)
                delay(200)
            }
            queryDeviceTelemetry()
        }
    }

    fun queryDeviceTelemetry() {
        if (ensureSimulationIfConfigured()) {
            simulator?.queryDeviceTelemetry()
            return
        }
        if (!_isConnected.value || writeChar == null) return
        if (telemetryJob?.isActive == true) return
        telemetryJob = scope.launch {
            Log.d(TAG, "Querying full earbud telemetry...")
            try {
                sendHex("00020000", "Read Battery", READ_GAP_MS)
                delay(READ_GAP_MS)
                sendHex("00280000", "Read Active Noise Mode", READ_GAP_MS)
                delay(READ_GAP_MS)
                sendHex("00060000", "Read Game Mode", READ_GAP_MS)
                delay(READ_GAP_MS)
                sendHex("00010000", "Read Firmware", READ_GAP_MS)
                delay(READ_GAP_MS)
                sendHex("000b0000", "Read Equalizer Status", READ_GAP_MS)
                delay(READ_GAP_MS)
                sendHex("00030000", "Read Touch Config", READ_GAP_MS)
                delay(READ_GAP_MS)
                sendHex("00110000", "Read Boot Noise Mode", READ_GAP_MS)
            } finally {
                try {
                    bluetoothGatt?.requestConnectionPriority(BluetoothGatt.CONNECTION_PRIORITY_BALANCED)
                } catch (_: Exception) {}
            }
        }
    }

    private val sendMutex = Mutex()
    private var lastSendTime = 0L

    private suspend fun writeBytesLocked(
        gatt: BluetoothGatt,
        char: BluetoothGattCharacteristic,
        bytes: ByteArray,
        desc: String,
        minGapMs: Long
    ) {
        val now = System.currentTimeMillis()
        val elapsed = now - lastSendTime
        if (elapsed < minGapMs) {
            delay(minGapMs - elapsed)
        }
        if (simulationEnabled || gatt !== bluetoothGatt || writeChar == null) return
        val hexStr = bytes.joinToString("") { "%02x".format(it) }
        Log.w(TAG, "SEND Earbud ($desc): $hexStr")

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            gatt.writeCharacteristic(char, bytes, BluetoothGattCharacteristic.WRITE_TYPE_NO_RESPONSE)
        } else {
            @Suppress("DEPRECATION")
            char.value = bytes
            @Suppress("DEPRECATION")
            char.writeType = BluetoothGattCharacteristic.WRITE_TYPE_NO_RESPONSE
            @Suppress("DEPRECATION")
            gatt.writeCharacteristic(char)
        }
        lastSendTime = System.currentTimeMillis()
    }

    fun sendHex(hexStr: String, desc: String = "", minGapMs: Long = WRITE_GAP_MS) {
        if (simulationEnabled) return
        val gatt = bluetoothGatt ?: return
        val char = writeChar ?: return

        commandChannel.trySend(BleCommand(gatt, char, hexToByteArray(hexStr), desc, minGapMs))
    }

    fun setGameMode(enable: Boolean) {
        if (ensureSimulationIfConfigured()) {
            simulator?.setGameMode(enable)
            return
        }
        _isGameMode.value = enable
        prefs.edit().putBoolean("last_game_mode", enable).apply()

        if (!_isConnected.value || writeChar == null) {
            pendingGameMode.set(enable)
            connect()
            return
        }

        val hexCmd = if (enable) "1006010101" else "1006010000"
        sendHex(hexCmd, "Game Mode ${if (enable) "ON" else "OFF"}")
        verifyGameJob?.cancel()
        verifyGameJob = scope.launch {
            delay(500)
            sendHex("00060000", "Verify Game Mode")
        }
    }

    fun setNoiseMode(mode: NoiseMode) {
        if (ensureSimulationIfConfigured()) {
            simulator?.setNoiseMode(mode)
            return
        }
        _currentNoiseMode.value = mode
        prefs.edit().putString("last_noise_mode", mode.name).apply()

        if (!_isConnected.value || writeChar == null) {
            pendingNoiseMode.set(mode)
            connect()
            return
        }

        // 1. Send active DSP noise cancellation mode switch
        sendHex(mode.hexCmd, "Mode ${mode.label}")
        // 2. Persist to earbud NVRAM for boot-up / reconnect memory (isRememberType: CA0D)
        bootNoiseJob?.cancel()
        bootNoiseJob = scope.launch {
            delay(120)
            sendHex(mode.bootHexCmd, "Persist Boot Mode ${mode.label}")
        }
    }

    fun setEqGains(gainsDb: List<Float>) {
        if (ensureSimulationIfConfigured()) {
            simulator?.setEqGains(gainsDb)
            return
        }
        if (!_isConnected.value || writeChar == null) return
        val clamped = List(10) { i -> gainsDb.getOrElse(i) { 0.0f }.coerceIn(-10.0f, 10.0f) }
        prefs.edit().putString("last_eq_gains", clamped.joinToString(",")).apply()
        val gainBytes = ByteArray(10)
        for (i in 0 until 10) {
            gainBytes[i] = encodeEqGainByte(clamped[i])
        }

        val payload = ByteArray(21)
        System.arraycopy(gainBytes, 0, payload, 0, 10)
        System.arraycopy(DEFAULT_QS, 0, payload, 10, 10)
        payload[20] = 0x01

        var chk = 0
        for (b in payload) {
            chk = (chk + (b.toInt() and 0xFF)) and 0xFF
        }

        val fullPacket = ByteArray(24)
        fullPacket[0] = 0x10
        fullPacket[1] = 0x0B
        fullPacket[2] = 0x15
        System.arraycopy(payload, 0, fullPacket, 3, 21)
        fullPacket[23] = chk.toByte()

        _currentEq.value = clamped
        val hexStr = fullPacket.joinToString("") { "%02x".format(it) }
        sendHex(hexStr, "Apply 10-Band EQ")
    }

    fun resetEq() {
        if (ensureSimulationIfConfigured()) {
            simulator?.resetEq()
            return
        }
        if (!_isConnected.value || writeChar == null) return
        val defaultList = List(10) { 0.0f }
        _currentEq.value = defaultList
        prefs.edit().putString("last_eq_gains", defaultList.joinToString(",")).apply()
        val packet = buildPacket(byteArrayOf(0x10, 0x0C))
        sendHex(packet.joinToString("") { "%02x".format(it) }, "Reset EQ")
    }

    fun setTouchConfig(config: TouchConfig) {
        if (ensureSimulationIfConfigured()) {
            simulator?.setTouchConfig(config)
            return
        }
        if (!_isConnected.value || writeChar == null) return
        _touchConfig.value = config
        prefs.edit()
            .putInt("touch_left_single", config.leftSingle.code.toInt())
            .putInt("touch_left_double", config.leftDouble.code.toInt())
            .putInt("touch_left_triple", config.leftTriple.code.toInt())
            .putInt("touch_left_long", config.leftLong.code.toInt())
            .putInt("touch_right_single", config.rightSingle.code.toInt())
            .putInt("touch_right_double", config.rightDouble.code.toInt())
            .putInt("touch_right_triple", config.rightTriple.code.toInt())
            .putInt("touch_right_long", config.rightLong.code.toInt())
            .apply()

        val payload = byteArrayOf(
            config.leftSingle.code,
            config.leftDouble.code,
            config.leftTriple.code,
            config.leftLong.code,
            0x00,
            config.rightSingle.code,
            config.rightDouble.code,
            config.rightTriple.code,
            config.rightLong.code,
            0x00
        )
        val packet = buildPacket(byteArrayOf(0x10, 0x03), payload)
        sendHex(packet.joinToString("") { "%02x".format(it) }, "Set Touch Controls")
    }

    private fun hexToByteArray(s: String): ByteArray {
        val len = s.length
        val data = ByteArray(len / 2)
        var i = 0
        while (i < len) {
            data[i / 2] = ((Character.digit(s[i], 16) shl 4) + Character.digit(s[i + 1], 16)).toByte()
            i += 2
        }
        return data
    }
}
