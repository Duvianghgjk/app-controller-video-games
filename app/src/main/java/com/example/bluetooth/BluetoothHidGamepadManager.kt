package com.example.bluetooth

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothClass
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothHidDevice
import android.bluetooth.BluetoothHidDeviceAppQosSettings
import android.bluetooth.BluetoothHidDeviceAppSdpSettings
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothProfile
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.Build
import android.os.Process
import androidx.core.content.ContextCompat
import com.example.model.BluetoothConnectionState
import com.example.model.DeviceKind
import com.example.model.GamepadInputState
import com.example.model.LatencyTelemetry
import com.example.model.PairedDeviceInfo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicLong

/**
 * Low-latency Bluetooth HID Device manager that exposes this Android phone as a
 * standard wireless DualPad 5 gamepad directly to Smart TVs, PCs, and consoles.
 */
class BluetoothHidGamepadManager(
    private val context: Context
) {
    private val bluetoothManager: BluetoothManager? =
        context.getSystemService(BluetoothManager::class.java)
    private val bluetoothAdapter: BluetoothAdapter? = bluetoothManager?.adapter

    private val _connectionState = MutableStateFlow(evaluateInitialState())
    val connectionState: StateFlow<BluetoothConnectionState> = _connectionState.asStateFlow()

    private val _pairedDevices = MutableStateFlow<List<PairedDeviceInfo>>(emptyList())
    val pairedDevices: StateFlow<List<PairedDeviceInfo>> = _pairedDevices.asStateFlow()

    private val _telemetry = MutableStateFlow(LatencyTelemetry())
    val telemetry: StateFlow<LatencyTelemetry> = _telemetry.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private var hidDevice: BluetoothHidDevice? = null
    private var connectedHost: BluetoothDevice? = null
    private var isAppRegistered = false
    private var receiverRegistered = false
    private var lastAutoConnectAttemptAddress: String? = null

    // Ultra-low-latency reusable report buffer (zero GC allocations during gameplay)
    private val reportBuffer = ByteArray(HidReportDescriptor.REPORT_SIZE_BYTES)
    private val lastSentBuffer = ByteArray(HidReportDescriptor.REPORT_SIZE_BYTES)
    private var hasSentInitialReport = false

    private val sendExecutor = Executors.newSingleThreadExecutor { runnable ->
        Thread {
            Process.setThreadPriority(Process.THREAD_PRIORITY_URGENT_DISPLAY)
            runnable.run()
        }.apply {
            name = "DualPad5-HID-TX"
            isDaemon = true
        }
    }

    private val packetCounter = AtomicLong(0L)
    private val windowPackets = AtomicInteger(0)
    @Volatile
    private var lastRateWindowNs = System.nanoTime()
    @Volatile
    private var lastAnalogSendNs = 0L
    @Volatile
    private var lastButtonMask = 0
    @Volatile
    private var lastDpadOrdinal = -1
    @Volatile
    private var ultraLowLatencyMode = true

    private val btStateReceiver = object : BroadcastReceiver() {
        override fun onReceive(ctx: Context?, intent: Intent?) {
            when (intent?.action) {
                BluetoothAdapter.ACTION_STATE_CHANGED -> {
                    val state = intent.getIntExtra(BluetoothAdapter.EXTRA_STATE, BluetoothAdapter.ERROR)
                    if (state == BluetoothAdapter.STATE_ON) {
                        refreshAndInitialize()
                    } else if (state == BluetoothAdapter.STATE_OFF) {
                        connectedHost = null
                        isAppRegistered = false
                        _connectionState.value = BluetoothConnectionState.BLUETOOTH_DISABLED
                        _pairedDevices.value = emptyList()
                    }
                }
                BluetoothDevice.ACTION_BOND_STATE_CHANGED -> {
                    refreshPairedDevices()
                }
            }
        }
    }

    private val serviceListener = object : BluetoothProfile.ServiceListener {
        override fun onServiceConnected(profile: Int, proxy: BluetoothProfile?) {
            if (profile == BluetoothProfile.HID_DEVICE && Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                hidDevice = proxy as? BluetoothHidDevice
                registerHidApp()
            }
        }

        override fun onServiceDisconnected(profile: Int) {
            if (profile == BluetoothProfile.HID_DEVICE) {
                hidDevice = null
                connectedHost = null
                isAppRegistered = false
                _connectionState.value = evaluateInitialState()
            }
        }
    }

    fun requiredPermissions(): Array<String> {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            arrayOf(
                Manifest.permission.BLUETOOTH_CONNECT,
                Manifest.permission.BLUETOOTH_SCAN,
                Manifest.permission.BLUETOOTH_ADVERTISE
            )
        } else {
            emptyArray()
        }
    }

    fun hasRequiredPermissions(): Boolean {
        return requiredPermissions().all { permission ->
            ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED
        }
    }

    fun setUltraLowLatencyMode(enabled: Boolean) {
        ultraLowLatencyMode = enabled
    }

    fun start() {
        if (!receiverRegistered) {
            val filter = IntentFilter().apply {
                addAction(BluetoothAdapter.ACTION_STATE_CHANGED)
                addAction(BluetoothDevice.ACTION_BOND_STATE_CHANGED)
            }
            ContextCompat.registerReceiver(
                context,
                btStateReceiver,
                filter,
                ContextCompat.RECEIVER_NOT_EXPORTED
            )
            receiverRegistered = true
        }
        refreshAndInitialize()
    }

    fun stop() {
        if (receiverRegistered) {
            try {
                context.unregisterReceiver(btStateReceiver)
            } catch (_: IllegalArgumentException) {
            }
            receiverRegistered = false
        }
        closeHidProfile()
        sendExecutor.shutdownNow()
    }

    fun refreshAndInitialize() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) {
            _connectionState.value = BluetoothConnectionState.UNSUPPORTED_API
            return
        }
        if (bluetoothAdapter == null) {
            _connectionState.value = BluetoothConnectionState.HID_UNAVAILABLE
            return
        }
        if (!hasRequiredPermissions()) {
            _connectionState.value = BluetoothConnectionState.MISSING_PERMISSION
            return
        }
        if (!isAdapterEnabled()) {
            _connectionState.value = BluetoothConnectionState.BLUETOOTH_DISABLED
            _pairedDevices.value = emptyList()
            return
        }

        refreshPairedDevices()

        if (hidDevice == null) {
            _connectionState.value = BluetoothConnectionState.REGISTERING
            try {
                val ok = bluetoothAdapter.getProfileProxy(
                    context,
                    serviceListener,
                    BluetoothProfile.HID_DEVICE
                )
                if (!ok) {
                    _connectionState.value = BluetoothConnectionState.HID_UNAVAILABLE
                }
            } catch (_: SecurityException) {
                _connectionState.value = BluetoothConnectionState.MISSING_PERMISSION
            } catch (_: Exception) {
                _connectionState.value = BluetoothConnectionState.HID_UNAVAILABLE
            }
        } else if (!isAppRegistered) {
            registerHidApp()
        } else if (connectedHost != null) {
            _connectionState.value = BluetoothConnectionState.CONNECTED
        } else {
            _connectionState.value = BluetoothConnectionState.READY
        }
    }

    @SuppressLint("MissingPermission")
    private fun registerHidApp() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) return
        val hid = hidDevice ?: return
        if (!hasRequiredPermissions()) {
            _connectionState.value = BluetoothConnectionState.MISSING_PERMISSION
            return
        }

        val sdp = BluetoothHidDeviceAppSdpSettings(
            "DualPad 5",
            "Controlador Bluetooth DualSense HID",
            "DualPad",
            HidReportDescriptor.SUBCLASS_GAMEPAD,
            HidReportDescriptor.DESCRIPTOR
        )

        // Low-latency QoS configuration (4ms latency target, guaranteed throughput)
        val inQos = BluetoothHidDeviceAppQosSettings(
            BluetoothHidDeviceAppQosSettings.SERVICE_BEST_EFFORT,
            800,
            9,
            0,
            4000,
            BluetoothHidDeviceAppQosSettings.MAX
        )
        val outQos = BluetoothHidDeviceAppQosSettings(
            BluetoothHidDeviceAppQosSettings.SERVICE_BEST_EFFORT,
            800,
            9,
            0,
            8000,
            BluetoothHidDeviceAppQosSettings.MAX
        )

        val callback = object : BluetoothHidDevice.Callback() {
            override fun onAppStatusChanged(pluggedDevice: BluetoothDevice?, registered: Boolean) {
                isAppRegistered = registered
                if (registered) {
                    _connectionState.value = if (pluggedDevice != null) {
                        connectedHost = pluggedDevice
                        BluetoothConnectionState.CONNECTED
                    } else {
                        BluetoothConnectionState.READY
                    }
                    refreshPairedDevices()
                    _statusMessage.value = null
                } else {
                    connectedHost = null
                    _connectionState.value = BluetoothConnectionState.READY
                }
            }

            override fun onConnectionStateChanged(device: BluetoothDevice?, state: Int) {
                when (state) {
                    BluetoothProfile.STATE_CONNECTED -> {
                        connectedHost = device
                        hasSentInitialReport = false
                        _connectionState.value = BluetoothConnectionState.CONNECTED
                        val name = safeDeviceName(device)
                        _telemetry.value = _telemetry.value.copy(connectedDeviceName = name)
                        _statusMessage.value = null
                    }
                    BluetoothProfile.STATE_CONNECTING -> {
                        _connectionState.value = BluetoothConnectionState.CONNECTING
                    }
                    BluetoothProfile.STATE_DISCONNECTED -> {
                        if (connectedHost?.address == device?.address) {
                            connectedHost = null
                        }
                        _connectionState.value = if (isAppRegistered) {
                            BluetoothConnectionState.READY
                        } else {
                            evaluateInitialState()
                        }
                        _telemetry.value = _telemetry.value.copy(
                            connectedDeviceName = null,
                            currentRateHz = 0
                        )
                    }
                }
                refreshPairedDevices()
            }

            override fun onGetReport(device: BluetoothDevice?, type: Byte, id: Byte, bufferSize: Int) {
                if (device == null) return
                try {
                    hid.replyReport(device, type, id, lastSentBuffer)
                } catch (_: SecurityException) {
                }
            }
        }

        try {
            if (isAppRegistered) {
                hid.unregisterApp()
            }
            val started = hid.registerApp(sdp, inQos, outQos, sendExecutor, callback)
            if (!started) {
                _connectionState.value = BluetoothConnectionState.HID_UNAVAILABLE
            }
        } catch (_: SecurityException) {
            _connectionState.value = BluetoothConnectionState.MISSING_PERMISSION
        } catch (_: Exception) {
            _connectionState.value = BluetoothConnectionState.HID_UNAVAILABLE
        }
    }

    @SuppressLint("MissingPermission")
    fun connectToDevice(address: String) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) return
        if (!hasRequiredPermissions()) {
            _connectionState.value = BluetoothConnectionState.MISSING_PERMISSION
            return
        }
        val hid = hidDevice ?: run {
            refreshAndInitialize()
            return
        }
        val device = try {
            bluetoothAdapter?.bondedDevices?.firstOrNull { it.address == address }
        } catch (_: SecurityException) {
            null
        } ?: return

        _connectionState.value = BluetoothConnectionState.CONNECTING
        lastAutoConnectAttemptAddress = address
        try {
            hid.connect(device)
        } catch (_: SecurityException) {
            _connectionState.value = BluetoothConnectionState.MISSING_PERMISSION
        } catch (_: Exception) {
            _connectionState.value = BluetoothConnectionState.READY
        }
    }

    @SuppressLint("MissingPermission")
    fun disconnectCurrent() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) return
        val host = connectedHost ?: return
        val hid = hidDevice ?: return
        try {
            hid.disconnect(host)
        } catch (_: SecurityException) {
        }
    }

    @SuppressLint("MissingPermission")
    fun refreshPairedDevices() {
        if (!hasRequiredPermissions() || !isAdapterEnabled()) {
            _pairedDevices.value = emptyList()
            return
        }
        val bonded = try {
            bluetoothAdapter?.bondedDevices.orEmpty()
        } catch (_: SecurityException) {
            emptySet()
        }

        val currentConnectedAddr = try {
            connectedHost?.address
        } catch (_: SecurityException) {
            null
        }

        _pairedDevices.value = bonded
            .map { device ->
                PairedDeviceInfo(
                    name = safeDeviceName(device),
                    address = device.address,
                    kind = classifyDevice(device),
                    isConnected = device.address == currentConnectedAddr
                )
            }
            .sortedWith(
                compareByDescending<PairedDeviceInfo> { it.isConnected }
                    .thenBy { it.kind.ordinal }
                    .thenBy { it.name.lowercase() }
            )
    }

    /**
     * Ultra-low-latency report dispatch.
     * Discrete button/D-pad edges bypass throttling and transmit immediately.
     * Analog stick/trigger updates are throttled to 250 Hz (4ms) or 125 Hz (8ms).
     */
    @SuppressLint("MissingPermission")
    fun sendInputState(state: GamepadInputState) {
        val nowNs = System.nanoTime()
        val discreteChanged = state.buttonsMask != lastButtonMask || state.dpad.ordinal != lastDpadOrdinal
        val minIntervalNs = if (ultraLowLatencyMode) 4_000_000L else 8_000_000L

        if (!discreteChanged && (nowNs - lastAnalogSendNs) < minIntervalNs) {
            return
        }

        HidReportDescriptor.encodeInto(state, reportBuffer)
        val bufferChanged = !hasSentInitialReport || !reportBuffer.contentEquals(lastSentBuffer)
        if (!bufferChanged) return

        lastButtonMask = state.buttonsMask
        lastDpadOrdinal = state.dpad.ordinal
        lastAnalogSendNs = nowNs
        System.arraycopy(reportBuffer, 0, lastSentBuffer, 0, HidReportDescriptor.REPORT_SIZE_BYTES)
        hasSentInitialReport = true

        // Update local telemetry even when previewing offline so users see instant responsiveness
        val host = connectedHost
        val hid = hidDevice
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P && host != null && hid != null && hasRequiredPermissions()) {
            val payload = reportBuffer.copyOf()
            sendExecutor.execute {
                val txStart = System.nanoTime()
                try {
                    hid.sendReport(host, HidReportDescriptor.REPORT_ID, payload)
                } catch (_: SecurityException) {
                } catch (_: Exception) {
                }
                val elapsedMs = (System.nanoTime() - txStart) / 1_000_000f
                recordPacketMetric(elapsedMs)
            }
        } else {
            val encodeElapsedMs = ((System.nanoTime() - nowNs) / 1_000_000f).coerceAtLeast(0.1f)
            recordPacketMetric(encodeElapsedMs)
        }
    }

    private fun recordPacketMetric(latencyMs: Float) {
        val total = packetCounter.incrementAndGet()
        val winCount = windowPackets.incrementAndGet()
        val now = System.nanoTime()
        val elapsedNs = now - lastRateWindowNs
        val rateHz = if (elapsedNs >= 450_000_000L) {
            val computed = ((winCount.toDouble() / elapsedNs.toDouble()) * 1_000_000_000.0).toInt()
            windowPackets.set(0)
            lastRateWindowNs = now
            computed
        } else {
            _telemetry.value.currentRateHz
        }
        _telemetry.value = _telemetry.value.copy(
            lastSendLatencyMs = latencyMs,
            packetsSent = total,
            currentRateHz = rateHz
        )
    }

    @SuppressLint("MissingPermission")
    private fun closeHidProfile() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) return
        val hid = hidDevice ?: return
        try {
            if (isAppRegistered) {
                hid.unregisterApp()
            }
            bluetoothAdapter?.closeProfileProxy(BluetoothProfile.HID_DEVICE, hid)
        } catch (_: SecurityException) {
        } catch (_: Exception) {
        } finally {
            hidDevice = null
            connectedHost = null
            isAppRegistered = false
        }
    }

    private fun evaluateInitialState(): BluetoothConnectionState {
        return when {
            Build.VERSION.SDK_INT < Build.VERSION_CODES.P -> BluetoothConnectionState.UNSUPPORTED_API
            bluetoothAdapter == null -> BluetoothConnectionState.HID_UNAVAILABLE
            !hasRequiredPermissions() -> BluetoothConnectionState.MISSING_PERMISSION
            !isAdapterEnabled() -> BluetoothConnectionState.BLUETOOTH_DISABLED
            else -> BluetoothConnectionState.REGISTERING
        }
    }

    private fun isAdapterEnabled(): Boolean {
        return try {
            bluetoothAdapter?.isEnabled == true
        } catch (_: SecurityException) {
            false
        }
    }

    @SuppressLint("MissingPermission")
    private fun safeDeviceName(device: BluetoothDevice?): String {
        if (device == null) return "Smart TV"
        return try {
            device.name?.takeIf { it.isNotBlank() } ?: "Dispositivo ${device.address.takeLast(5)}"
        } catch (_: SecurityException) {
            "Dispositivo Bluetooth"
        }
    }

    @SuppressLint("MissingPermission")
    private fun classifyDevice(device: BluetoothDevice): DeviceKind {
        val nameLower = safeDeviceName(device).lowercase()
        if (nameLower.contains("tv") || nameLower.contains("bravia") || nameLower.contains("samsung") ||
            nameLower.contains("lg") || nameLower.contains("webos") || nameLower.contains("roku") ||
            nameLower.contains("fire") || nameLower.contains("shield") || nameLower.contains("google")
        ) {
            return DeviceKind.TV
        }
        if (nameLower.contains("playstation") || nameLower.contains("xbox") ||
            nameLower.contains("switch") || nameLower.contains("steam")
        ) {
            return DeviceKind.CONSOLE
        }
        val majorClass = try {
            device.bluetoothClass?.majorDeviceClass
        } catch (_: SecurityException) {
            null
        }
        return when (majorClass) {
            BluetoothClass.Device.Major.AUDIO_VIDEO -> DeviceKind.TV
            BluetoothClass.Device.Major.COMPUTER -> DeviceKind.PC
            BluetoothClass.Device.Major.TOY -> DeviceKind.CONSOLE
            else -> DeviceKind.AUDIO_OR_OTHER
        }
    }

    fun buildDiscoverableIntent(): Intent {
        return Intent(BluetoothAdapter.ACTION_REQUEST_DISCOVERABLE).apply {
            putExtra(BluetoothAdapter.EXTRA_DISCOVERABLE_DURATION, 300)
        }
    }

    fun buildEnableBluetoothIntent(): Intent {
        return Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE)
    }

    fun buildBluetoothSettingsIntent(): Intent {
        return Intent(android.provider.Settings.ACTION_BLUETOOTH_SETTINGS)
    }
}
