package com.example.ui

import android.app.Application
import android.content.Intent
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.bluetooth.BluetoothHidGamepadManager
import com.example.data.SettingsRepository
import com.example.haptics.HapticFeedbackEngine
import com.example.model.BluetoothConnectionState
import com.example.model.ControllerSettings
import com.example.model.ControllerSkin
import com.example.model.DpadDirection
import com.example.model.GamepadButton
import com.example.model.GamepadInputState
import com.example.model.HapticStrength
import com.example.model.LatencyTelemetry
import com.example.model.LightbarColor
import com.example.model.PairedDeviceInfo
import com.example.sensors.GyroAimSensor
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.hypot

class GamepadViewModel(application: Application) : AndroidViewModel(application) {
    private val settingsRepository = SettingsRepository(application)
    private val btManager = BluetoothHidGamepadManager(application)
    private val haptics = HapticFeedbackEngine(application)

    private var rawRightStickX = 0f
    private var rawRightStickY = 0f
    private var gyroDeltaX = 0f
    private var gyroDeltaY = 0f

    private val gyroSensor = GyroAimSensor(application) { dx, dy ->
        if (settings.value.gyroAimEnabled) {
            gyroDeltaX = dx
            gyroDeltaY = dy
            updateRightStickCombined()
        }
    }

    val settings: StateFlow<ControllerSettings> = settingsRepository.settings
    val connectionState: StateFlow<BluetoothConnectionState> = btManager.connectionState
    val pairedDevices: StateFlow<List<PairedDeviceInfo>> = btManager.pairedDevices
    val telemetry: StateFlow<LatencyTelemetry> = btManager.telemetry

    private val _inputState = MutableStateFlow(GamepadInputState())
    val inputState: StateFlow<GamepadInputState> = _inputState.asStateFlow()

    val isGyroAvailable: Boolean = gyroSensor.isAvailable

    init {
        btManager.setUltraLowLatencyMode(settings.value.ultraLowLatency)
        btManager.start()
        gyroSensor.setEnabled(settings.value.gyroAimEnabled)

        viewModelScope.launch {
            settings.collect { current ->
                btManager.setUltraLowLatencyMode(current.ultraLowLatency)
                gyroSensor.setEnabled(current.gyroAimEnabled)
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        gyroSensor.release()
        btManager.stop()
    }

    fun requiredBluetoothPermissions(): Array<String> = btManager.requiredPermissions()

    fun onPermissionsResult() {
        btManager.refreshAndInitialize()
    }

    fun refreshBluetooth() {
        btManager.refreshAndInitialize()
    }

    fun connectToDevice(address: String) {
        settingsRepository.update { it.copy(lastDeviceAddress = address) }
        btManager.connectToDevice(address)
    }

    fun disconnectDevice() {
        btManager.disconnectCurrent()
    }

    fun buildDiscoverableIntent(): Intent = btManager.buildDiscoverableIntent()
    fun buildEnableBluetoothIntent(): Intent = btManager.buildEnableBluetoothIntent()
    fun buildBluetoothSettingsIntent(): Intent = btManager.buildBluetoothSettingsIntent()

    // --- Real-time zero-latency gamepad input actions ---

    fun setButtonPressed(button: GamepadButton, pressed: Boolean) {
        val current = _inputState.value
        val wasPressed = current.isPressed(button)
        if (wasPressed == pressed) return

        if (pressed) {
            if (button == GamepadButton.L2 || button == GamepadButton.R2) {
                haptics.heavyTrigger(settings.value.hapticsEnabled, settings.value.hapticStrength)
            } else {
                haptics.tap(settings.value.hapticsEnabled, settings.value.hapticStrength)
            }
        }

        val newMask = if (pressed) {
            current.buttonsMask or button.bitMask
        } else {
            current.buttonsMask and button.bitMask.inv()
        }

        val next = when (button) {
            GamepadButton.L2 -> current.copy(buttonsMask = newMask, l2Analog = if (pressed) 1f else 0f)
            GamepadButton.R2 -> current.copy(buttonsMask = newMask, r2Analog = if (pressed) 1f else 0f)
            GamepadButton.MUTE -> if (pressed) {
                current.copy(buttonsMask = newMask, isMuted = !current.isMuted)
            } else {
                current.copy(buttonsMask = newMask)
            }
            else -> current.copy(buttonsMask = newMask)
        }
        _inputState.value = next
        btManager.sendInputState(next)
    }

    fun setTriggerAnalog(isRight: Boolean, value: Float) {
        val clamped = value.coerceIn(0f, 1f)
        val button = if (isRight) GamepadButton.R2 else GamepadButton.L2
        val current = _inputState.value
        val prevAnalog = if (isRight) current.r2Analog else current.l2Analog
        val wasDigital = current.isPressed(button)
        val isDigital = clamped >= 0.25f

        if (isDigital && !wasDigital) {
            haptics.heavyTrigger(settings.value.hapticsEnabled, settings.value.hapticStrength)
        } else if (abs(clamped - prevAnalog) > 0.4f && clamped > 0.85f) {
            haptics.tick(settings.value.hapticsEnabled)
        }

        val newMask = if (isDigital) {
            current.buttonsMask or button.bitMask
        } else {
            current.buttonsMask and button.bitMask.inv()
        }

        val next = if (isRight) {
            current.copy(buttonsMask = newMask, r2Analog = clamped)
        } else {
            current.copy(buttonsMask = newMask, l2Analog = clamped)
        }
        _inputState.value = next
        btManager.sendInputState(next)
    }

    fun setDpadDirection(direction: DpadDirection) {
        val current = _inputState.value
        if (current.dpad == direction) return
        if (direction != DpadDirection.NEUTRAL) {
            haptics.tick(settings.value.hapticsEnabled)
        }
        val next = current.copy(dpad = direction)
        _inputState.value = next
        btManager.sendInputState(next)
    }

    fun setLeftStick(rawX: Float, rawY: Float) {
        val (x, y) = applyDeadzoneAndSensitivity(rawX, rawY)
        val current = _inputState.value
        if (abs(current.leftStickX - x) < 0.004f && abs(current.leftStickY - y) < 0.004f) return
        val next = current.copy(leftStickX = x, leftStickY = y)
        _inputState.value = next
        btManager.sendInputState(next)
    }

    fun setRightStick(rawX: Float, rawY: Float) {
        rawRightStickX = rawX
        rawRightStickY = rawY
        updateRightStickCombined()
    }

    private fun updateRightStickCombined() {
        val (sx, sy) = applyDeadzoneAndSensitivity(rawRightStickX, rawRightStickY)
        val combinedX = (sx + if (settings.value.gyroAimEnabled) gyroDeltaX else 0f).coerceIn(-1f, 1f)
        val combinedY = (sy + if (settings.value.gyroAimEnabled) gyroDeltaY else 0f).coerceIn(-1f, 1f)
        val current = _inputState.value
        if (abs(current.rightStickX - combinedX) < 0.004f && abs(current.rightStickY - combinedY) < 0.004f) return
        val next = current.copy(rightStickX = combinedX, rightStickY = combinedY)
        _inputState.value = next
        btManager.sendInputState(next)
    }

    fun setTouchpadTouch(active: Boolean, normX: Float, normY: Float, click: Boolean) {
        val current = _inputState.value
        if (click && !current.isPressed(GamepadButton.TOUCHPAD)) {
            haptics.tap(settings.value.hapticsEnabled, settings.value.hapticStrength)
        }
        val newMask = if (click) {
            current.buttonsMask or GamepadButton.TOUCHPAD.bitMask
        } else {
            current.buttonsMask and GamepadButton.TOUCHPAD.bitMask.inv()
        }
        val next = current.copy(
            buttonsMask = newMask,
            touchpadActive = active,
            touchpadX = normX.coerceIn(0f, 1f),
            touchpadY = normY.coerceIn(0f, 1f)
        )
        _inputState.value = next
        btManager.sendInputState(next)
    }

    private fun applyDeadzoneAndSensitivity(rawX: Float, rawY: Float): Pair<Float, Float> {
        val magnitude = hypot(rawX.toDouble(), rawY.toDouble()).toFloat()
        val deadzone = settings.value.stickDeadzone
        if (magnitude <= deadzone) return 0f to 0f

        val rescaled = ((magnitude - deadzone) / (1f - deadzone)).coerceIn(0f, 1f)
        val scaled = (rescaled * settings.value.stickSensitivity).coerceIn(0f, 1f)
        val factor = scaled / magnitude
        return (rawX * factor).coerceIn(-1f, 1f) to (rawY * factor).coerceIn(-1f, 1f)
    }

    // --- Settings updates ---

    fun setSkin(skin: ControllerSkin) = settingsRepository.update { it.copy(skin = skin) }
    fun setLightbarColor(color: LightbarColor) = settingsRepository.update { it.copy(lightbarColor = color) }
    fun setClassicButtonColors(enabled: Boolean) = settingsRepository.update { it.copy(classicButtonColors = enabled) }
    fun setHapticsEnabled(enabled: Boolean) = settingsRepository.update { it.copy(hapticsEnabled = enabled) }
    fun setHapticStrength(strength: HapticStrength) = settingsRepository.update { it.copy(hapticStrength = strength) }
    fun setStickSensitivity(value: Float) = settingsRepository.update { it.copy(stickSensitivity = value.coerceIn(0.5f, 2.0f)) }
    fun setStickDeadzone(value: Float) = settingsRepository.update { it.copy(stickDeadzone = value.coerceIn(0f, 0.25f)) }
    fun setUltraLowLatency(enabled: Boolean) = settingsRepository.update { it.copy(ultraLowLatency = enabled) }
    fun setShowL3R3(enabled: Boolean) = settingsRepository.update { it.copy(showL3R3Buttons = enabled) }
    fun setGyroAim(enabled: Boolean) = settingsRepository.update { it.copy(gyroAimEnabled = enabled) }
    fun setShowTouchpadIndicator(enabled: Boolean) = settingsRepository.update { it.copy(showTouchpadIndicator = enabled) }
    fun resetSettings() = settingsRepository.resetToDefaults()
}
