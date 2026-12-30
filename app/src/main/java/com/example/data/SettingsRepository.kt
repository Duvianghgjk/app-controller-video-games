package com.example.data

import android.content.Context
import android.content.SharedPreferences
import com.example.model.ControllerSettings
import com.example.model.ControllerSkin
import com.example.model.HapticStrength
import com.example.model.LightbarColor
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Local-only zero-latency preferences repository backed by SharedPreferences.
 * Stores no personal data and makes zero network calls.
 */
class SettingsRepository(context: Context) {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _settings = MutableStateFlow(load())
    val settings: StateFlow<ControllerSettings> = _settings.asStateFlow()

    private fun load(): ControllerSettings {
        return ControllerSettings(
            skin = ControllerSkin.fromId(prefs.getString(KEY_SKIN, null)),
            lightbarColor = LightbarColor.fromId(prefs.getString(KEY_LIGHTBAR, null)),
            classicButtonColors = prefs.getBoolean(KEY_CLASSIC_COLORS, true),
            hapticsEnabled = prefs.getBoolean(KEY_HAPTICS, true),
            hapticStrength = HapticStrength.fromId(prefs.getString(KEY_HAPTIC_STRENGTH, null)),
            stickSensitivity = prefs.getFloat(KEY_SENSITIVITY, 1.0f).coerceIn(0.5f, 2.0f),
            stickDeadzone = prefs.getFloat(KEY_DEADZONE, 0.08f).coerceIn(0f, 0.25f),
            ultraLowLatency = prefs.getBoolean(KEY_ULTRA_LOW_LATENCY, true),
            showL3R3Buttons = prefs.getBoolean(KEY_SHOW_L3_R3, true),
            gyroAimEnabled = prefs.getBoolean(KEY_GYRO_AIM, false),
            showTouchpadIndicator = prefs.getBoolean(KEY_TOUCHPAD_INDICATOR, true),
            lastDeviceAddress = prefs.getString(KEY_LAST_DEVICE, null)
        )
    }

    fun update(transform: (ControllerSettings) -> ControllerSettings) {
        val next = transform(_settings.value)
        _settings.value = next
        prefs.edit()
            .putString(KEY_SKIN, next.skin.id)
            .putString(KEY_LIGHTBAR, next.lightbarColor.id)
            .putBoolean(KEY_CLASSIC_COLORS, next.classicButtonColors)
            .putBoolean(KEY_HAPTICS, next.hapticsEnabled)
            .putString(KEY_HAPTIC_STRENGTH, next.hapticStrength.id)
            .putFloat(KEY_SENSITIVITY, next.stickSensitivity)
            .putFloat(KEY_DEADZONE, next.stickDeadzone)
            .putBoolean(KEY_ULTRA_LOW_LATENCY, next.ultraLowLatency)
            .putBoolean(KEY_SHOW_L3_R3, next.showL3R3Buttons)
            .putBoolean(KEY_GYRO_AIM, next.gyroAimEnabled)
            .putBoolean(KEY_TOUCHPAD_INDICATOR, next.showTouchpadIndicator)
            .putString(KEY_LAST_DEVICE, next.lastDeviceAddress)
            .apply()
    }

    fun resetToDefaults() {
        val lastAddr = _settings.value.lastDeviceAddress
        val defaults = ControllerSettings(lastDeviceAddress = lastAddr)
        update { defaults }
    }

    companion object {
        private const val PREFS_NAME = "dualpad5_prefs"
        private const val KEY_SKIN = "skin"
        private const val KEY_LIGHTBAR = "lightbar"
        private const val KEY_CLASSIC_COLORS = "classic_colors"
        private const val KEY_HAPTICS = "haptics"
        private const val KEY_HAPTIC_STRENGTH = "haptic_strength"
        private const val KEY_SENSITIVITY = "sensitivity"
        private const val KEY_DEADZONE = "deadzone"
        private const val KEY_ULTRA_LOW_LATENCY = "ultra_low_latency"
        private const val KEY_SHOW_L3_R3 = "show_l3_r3"
        private const val KEY_GYRO_AIM = "gyro_aim"
        private const val KEY_TOUCHPAD_INDICATOR = "touchpad_indicator"
        private const val KEY_LAST_DEVICE = "last_device"
        private const val KEY_APPEARANCE_VERSION = "appearance_version"
        private const val CURRENT_APPEARANCE_VERSION = 2
    }
}
