package com.example

import android.content.pm.ActivityInfo
import android.graphics.Color as AndroidColor
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.GamepadViewModel
import com.example.ui.screens.BluetoothSheetContent
import com.example.ui.screens.GamepadScreen
import com.example.ui.screens.SettingsSheetContent
import com.example.ui.theme.DualPad5Theme
import com.example.ui.theme.ObsidianBase

private enum class ActiveSheet {
    NONE,
    BLUETOOTH,
    SETTINGS
}

class MainActivity : ComponentActivity() {
    private var landscapeLocked = false

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT)
        )
        super.onCreate(savedInstanceState)

        // Keep screen bright and active while functioning as a wireless TV controller
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        setContent {
            DualPad5Theme {
                DualPad5App(
                    onToggleOrientation = {
                        landscapeLocked = !landscapeLocked
                        requestedOrientation = if (landscapeLocked) {
                            ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                        } else {
                            ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                        }
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DualPad5App(
    onToggleOrientation: () -> Unit,
    viewModel: GamepadViewModel = viewModel()
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val inputState by viewModel.inputState.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val connectionState by viewModel.connectionState.collectAsStateWithLifecycle()
    val pairedDevices by viewModel.pairedDevices.collectAsStateWithLifecycle()
    val telemetry by viewModel.telemetry.collectAsStateWithLifecycle()

    var activeSheet by remember { mutableStateOf(ActiveSheet.NONE) }

    val btPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) {
        viewModel.onPermissionsResult()
    }

    val intentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) {
        viewModel.refreshBluetooth()
    }

    // Refresh paired devices and HID profile whenever user returns from system Bluetooth settings
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshBluetooth()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    BackHandler(enabled = activeSheet != ActiveSheet.NONE) {
        activeSheet = ActiveSheet.NONE
    }

    GamepadScreen(
        inputState = inputState,
        settings = settings,
        connectionState = connectionState,
        telemetry = telemetry,
        onButtonChange = viewModel::setButtonPressed,
        onTriggerAnalog = viewModel::setTriggerAnalog,
        onDpadChange = viewModel::setDpadDirection,
        onLeftStickMove = viewModel::setLeftStick,
        onRightStickMove = viewModel::setRightStick,
        onTouchpadUpdate = viewModel::setTouchpadTouch,
        onOpenBluetooth = { activeSheet = ActiveSheet.BLUETOOTH },
        onOpenSettings = { activeSheet = ActiveSheet.SETTINGS },
        onToggleOrientation = onToggleOrientation
    )

    if (activeSheet == ActiveSheet.BLUETOOTH) {
        val btSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { activeSheet = ActiveSheet.NONE },
            sheetState = btSheetState,
            containerColor = ObsidianBase
        ) {
            BluetoothSheetContent(
                connectionState = connectionState,
                pairedDevices = pairedDevices,
                telemetry = telemetry,
                accentColor = settings.lightbarColor.color,
                onRequestPermissions = {
                    val perms = viewModel.requiredBluetoothPermissions()
                    if (perms.isNotEmpty()) {
                        btPermissionLauncher.launch(perms)
                    } else {
                        viewModel.refreshBluetooth()
                    }
                },
                onEnableBluetooth = {
                    try {
                        intentLauncher.launch(viewModel.buildEnableBluetoothIntent())
                    } catch (_: Exception) {
                        context.startActivity(viewModel.buildBluetoothSettingsIntent())
                    }
                },
                onMakeDiscoverable = {
                    try {
                        intentLauncher.launch(viewModel.buildDiscoverableIntent())
                    } catch (_: Exception) {
                        context.startActivity(viewModel.buildBluetoothSettingsIntent())
                    }
                },
                onOpenBluetoothSettings = {
                    try {
                        context.startActivity(viewModel.buildBluetoothSettingsIntent())
                    } catch (_: Exception) {
                    }
                },
                onRefresh = viewModel::refreshBluetooth,
                onConnectDevice = viewModel::connectToDevice,
                onDisconnectDevice = viewModel::disconnectDevice,
                onClose = { activeSheet = ActiveSheet.NONE }
            )
        }
    }

    if (activeSheet == ActiveSheet.SETTINGS) {
        val settingsSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { activeSheet = ActiveSheet.NONE },
            sheetState = settingsSheetState,
            containerColor = ObsidianBase
        ) {
            SettingsSheetContent(
                settings = settings,
                isGyroAvailable = viewModel.isGyroAvailable,
                onSelectSkin = viewModel::setSkin,
                onSelectLightbar = viewModel::setLightbarColor,
                onToggleClassicColors = viewModel::setClassicButtonColors,
                onToggleHaptics = viewModel::setHapticsEnabled,
                onSelectHapticStrength = viewModel::setHapticStrength,
                onChangeSensitivity = viewModel::setStickSensitivity,
                onChangeDeadzone = viewModel::setStickDeadzone,
                onToggleUltraLowLatency = viewModel::setUltraLowLatency,
                onToggleShowL3R3 = viewModel::setShowL3R3,
                onToggleGyroAim = viewModel::setGyroAim,
                onToggleTouchpadIndicator = viewModel::setShowTouchpadIndicator,
                onReset = viewModel::resetSettings,
                onClose = { activeSheet = ActiveSheet.NONE }
            )
        }
    }
}
