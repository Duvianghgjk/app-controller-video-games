package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.ClassicWhiteShell
import com.example.ui.theme.GraphiteGrayShell
import com.example.ui.theme.MidnightBlackShell
import com.example.ui.theme.ShellPalette
import com.example.ui.theme.StealthColorlessShell

enum class ControllerSkin(
    val id: String,
    val displayName: String,
    val swatchColor: Color,
    val palette: ShellPalette
) {
    STEALTH_COLORLESS("stealth_colorless", "Incoloro", Color(0xFF09090B), StealthColorlessShell),
    MIDNIGHT_BLACK("midnight_black", "Mate", Color(0xFF1C1C20), MidnightBlackShell),
    GRAPHITE_GRAY("graphite_gray", "Grafito", Color(0xFF3A3A42), GraphiteGrayShell),
    CLASSIC_WHITE("classic_white", "Blanco", Color(0xFFE4E4E7), ClassicWhiteShell);

    companion object {
        fun fromId(id: String?): ControllerSkin = entries.firstOrNull { it.id == id } ?: STEALTH_COLORLESS
    }
}

enum class LightbarColor(
    val id: String,
    val displayName: String,
    val color: Color
) {
    NONE("none", "Apagada", Color(0xFF52525B)),
    PURE_WHITE("pure_white", "Blanco", Color(0xFFE4E4E7)),
    SILVER("silver", "Plata", Color(0xFFA1A1AA)),
    ICE("ice", "Gris claro", Color(0xFFD4D4D8)),
    DIM("dim", "Tenue", Color(0xFF3F3F46)),
    PEARL("pearl", "Perla", Color(0xFFF4F4F5));

    companion object {
        fun fromId(id: String?): LightbarColor = entries.firstOrNull { it.id == id } ?: SILVER
    }
}

enum class HapticStrength(val id: String, val displayName: String, val amplitude: Int) {
    LIGHT("light", "Suave", 75),
    MEDIUM("medium", "Media", 150),
    STRONG("strong", "Fuerte", 240);

    companion object {
        fun fromId(id: String?): HapticStrength = entries.firstOrNull { it.id == id } ?: MEDIUM
    }
}

/**
 * Bit positions match the 16-bit button field in our 9-byte USB/BT HID Gamepad Report Descriptor.
 */
enum class GamepadButton(val bitMask: Int) {
    SQUARE(1 shl 0),
    CROSS(1 shl 1),
    CIRCLE(1 shl 2),
    TRIANGLE(1 shl 3),
    L1(1 shl 4),
    R1(1 shl 5),
    L2(1 shl 6),
    R2(1 shl 7),
    CREATE(1 shl 8),
    OPTIONS(1 shl 9),
    L3(1 shl 10),
    R3(1 shl 11),
    PS(1 shl 12),
    TOUCHPAD(1 shl 13),
    MUTE(1 shl 14)
}

/**
 * Standard HID Hat Switch values (0..7 clockwise from North, 8 = Neutral).
 */
enum class DpadDirection(val hatValue: Int) {
    UP(0),
    UP_RIGHT(1),
    RIGHT(2),
    DOWN_RIGHT(3),
    DOWN(4),
    DOWN_LEFT(5),
    LEFT(6),
    UP_LEFT(7),
    NEUTRAL(8)
}

data class GamepadInputState(
    val buttonsMask: Int = 0,
    val dpad: DpadDirection = DpadDirection.NEUTRAL,
    val leftStickX: Float = 0f,
    val leftStickY: Float = 0f,
    val rightStickX: Float = 0f,
    val rightStickY: Float = 0f,
    val l2Analog: Float = 0f,
    val r2Analog: Float = 0f,
    val isMuted: Boolean = false,
    val touchpadActive: Boolean = false,
    val touchpadX: Float = 0.5f,
    val touchpadY: Float = 0.5f
) {
    fun isPressed(button: GamepadButton): Boolean = (buttonsMask and button.bitMask) != 0
}

enum class DeviceKind {
    TV,
    PC,
    CONSOLE,
    AUDIO_OR_OTHER
}

data class PairedDeviceInfo(
    val name: String,
    val address: String,
    val kind: DeviceKind,
    val isConnected: Boolean = false
)

enum class BluetoothConnectionState {
    UNSUPPORTED_API,
    MISSING_PERMISSION,
    BLUETOOTH_DISABLED,
    HID_UNAVAILABLE,
    REGISTERING,
    READY,
    CONNECTING,
    CONNECTED
}

data class LatencyTelemetry(
    val lastSendLatencyMs: Float = 0.4f,
    val packetsSent: Long = 0L,
    val currentRateHz: Int = 0,
    val connectedDeviceName: String? = null
)

data class ControllerSettings(
    val skin: ControllerSkin = ControllerSkin.STEALTH_COLORLESS,
    val lightbarColor: LightbarColor = LightbarColor.SILVER,
    val classicButtonColors: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val hapticStrength: HapticStrength = HapticStrength.MEDIUM,
    val stickSensitivity: Float = 1.0f,
    val stickDeadzone: Float = 0.08f,
    val ultraLowLatency: Boolean = true,
    val showL3R3Buttons: Boolean = true,
    val gyroAimEnabled: Boolean = false,
    val showTouchpadIndicator: Boolean = true,
    val lastDeviceAddress: String? = null
)
