package com.example.bluetooth

import com.example.model.GamepadInputState

/**
 * Standard USB/Bluetooth HID Gamepad Report Descriptor (Report ID = 1, 9-byte payload).
 * Compatible natively with Android TV, Google TV, Smart TVs, Windows, Linux, and macOS.
 *
 * Byte layout:
 *  [0] Buttons 1..8  (Square, Cross, Circle, Triangle, L1, R1, L2, R2)
 *  [1] Buttons 9..16 (Create, Options, L3, R3, PS, Touchpad, Mute, reserved)
 *  [2] Low nibble: Hat Switch D-pad (0..7 = N..NW, 8 = Neutral), High nibble: padding
 *  [3] Left Stick X  (0..255, neutral = 128)
 *  [4] Left Stick Y  (0..255, neutral = 128)
 *  [5] Right Stick X (0..255, neutral = 128)
 *  [6] Right Stick Y (0..255, neutral = 128)
 *  [7] L2 Analog Rx  (0..255, released = 0)
 *  [8] R2 Analog Ry  (0..255, released = 0)
 */
object HidReportDescriptor {
    const val REPORT_ID: Int = 1
    const val REPORT_SIZE_BYTES: Int = 9

    // Standard Gamepad HID subclass byte for BluetoothHidDeviceAppSdpSettings
    const val SUBCLASS_GAMEPAD: Byte = 0x08

    val DESCRIPTOR: ByteArray = byteArrayOf(
        0x05.toByte(), 0x01.toByte(), // Usage Page (Generic Desktop)
        0x09.toByte(), 0x05.toByte(), // Usage (Game Pad)
        0xA1.toByte(), 0x01.toByte(), // Collection (Application)
        0x85.toByte(), REPORT_ID.toByte(), // Report ID (1)

        // 16 Digital Buttons (2 bytes)
        0x05.toByte(), 0x09.toByte(), //   Usage Page (Button)
        0x19.toByte(), 0x01.toByte(), //   Usage Minimum (Button 1)
        0x29.toByte(), 0x10.toByte(), //   Usage Maximum (Button 16)
        0x15.toByte(), 0x00.toByte(), //   Logical Minimum (0)
        0x25.toByte(), 0x01.toByte(), //   Logical Maximum (1)
        0x75.toByte(), 0x01.toByte(), //   Report Size (1)
        0x95.toByte(), 0x10.toByte(), //   Report Count (16)
        0x81.toByte(), 0x02.toByte(), //   Input (Data, Var, Abs)

        // Hat Switch / D-Pad (4 bits) + 4 bits padding (1 byte)
        0x05.toByte(), 0x01.toByte(), //   Usage Page (Generic Desktop)
        0x09.toByte(), 0x39.toByte(), //   Usage (Hat switch)
        0x15.toByte(), 0x00.toByte(), //   Logical Minimum (0)
        0x25.toByte(), 0x07.toByte(), //   Logical Maximum (7)
        0x35.toByte(), 0x00.toByte(), //   Physical Minimum (0)
        0x46.toByte(), 0x3B.toByte(), 0x01.toByte(), // Physical Maximum (315)
        0x65.toByte(), 0x14.toByte(), //   Unit (Eng Rot: Angular Pos)
        0x75.toByte(), 0x04.toByte(), //   Report Size (4)
        0x95.toByte(), 0x01.toByte(), //   Report Count (1)
        0x81.toByte(), 0x42.toByte(), //   Input (Data, Var, Abs, Null State)
        0x65.toByte(), 0x00.toByte(), //   Unit (None)
        0x75.toByte(), 0x04.toByte(), //   Report Size (4)
        0x95.toByte(), 0x01.toByte(), //   Report Count (1)
        0x81.toByte(), 0x03.toByte(), //   Input (Const, Var, Abs)

        // 4 Analog Stick Axes: X, Y, Z, Rz (4 bytes, unsigned 0..255)
        0x05.toByte(), 0x01.toByte(), //   Usage Page (Generic Desktop)
        0x09.toByte(), 0x30.toByte(), //   Usage (X)
        0x09.toByte(), 0x31.toByte(), //   Usage (Y)
        0x09.toByte(), 0x32.toByte(), //   Usage (Z)
        0x09.toByte(), 0x35.toByte(), //   Usage (Rz)
        0x15.toByte(), 0x00.toByte(), //   Logical Minimum (0)
        0x26.toByte(), 0xFF.toByte(), 0x00.toByte(), // Logical Maximum (255)
        0x75.toByte(), 0x08.toByte(), //   Report Size (8)
        0x95.toByte(), 0x04.toByte(), //   Report Count (4)
        0x81.toByte(), 0x02.toByte(), //   Input (Data, Var, Abs)

        // 2 Analog Triggers: Rx (L2), Ry (R2) (2 bytes, unsigned 0..255)
        0x09.toByte(), 0x33.toByte(), //   Usage (Rx)
        0x09.toByte(), 0x34.toByte(), //   Usage (Ry)
        0x15.toByte(), 0x00.toByte(), //   Logical Minimum (0)
        0x26.toByte(), 0xFF.toByte(), 0x00.toByte(), // Logical Maximum (255)
        0x75.toByte(), 0x08.toByte(), //   Report Size (8)
        0x95.toByte(), 0x02.toByte(), //   Report Count (2)
        0x81.toByte(), 0x02.toByte(), //   Input (Data, Var, Abs)

        0xC0.toByte()                 // End Collection
    )

    /**
     * Zero-allocation encoder from [GamepadInputState] into a pre-allocated 9-byte HID buffer.
     */
    fun encodeInto(state: GamepadInputState, outBuffer: ByteArray) {
        outBuffer[0] = (state.buttonsMask and 0xFF).toByte()
        outBuffer[1] = ((state.buttonsMask ushr 8) and 0xFF).toByte()
        outBuffer[2] = (state.dpad.hatValue and 0x0F).toByte()
        outBuffer[3] = axisToUnsignedByte(state.leftStickX)
        outBuffer[4] = axisToUnsignedByte(state.leftStickY)
        outBuffer[5] = axisToUnsignedByte(state.rightStickX)
        outBuffer[6] = axisToUnsignedByte(state.rightStickY)
        outBuffer[7] = triggerToUnsignedByte(state.l2Analog)
        outBuffer[8] = triggerToUnsignedByte(state.r2Analog)
    }

    private fun axisToUnsignedByte(value: Float): Byte {
        val clamped = value.coerceIn(-1f, 1f)
        val scaled = ((clamped + 1f) * 127.5f).toInt().coerceIn(0, 255)
        return scaled.toByte()
    }

    private fun triggerToUnsignedByte(value: Float): Byte {
        val clamped = value.coerceIn(0f, 1f)
        return (clamped * 255f).toInt().coerceIn(0, 255).toByte()
    }
}
