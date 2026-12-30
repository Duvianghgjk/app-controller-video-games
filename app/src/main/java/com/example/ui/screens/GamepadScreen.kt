package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.BluetoothConnected
import androidx.compose.material.icons.rounded.BluetoothDisabled
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.BluetoothConnectionState
import com.example.model.ControllerSettings
import com.example.model.DpadDirection
import com.example.model.GamepadButton
import com.example.model.GamepadInputState
import com.example.model.LatencyTelemetry
import com.example.ui.components.AdaptiveTrigger
import com.example.ui.components.CenterHomeButton
import com.example.ui.components.DualSenseActionCluster
import com.example.ui.components.DualSenseAnalogStick
import com.example.ui.components.DualSenseDpad
import com.example.ui.components.DualSenseTouchpad
import com.example.ui.components.MicroOptionButton
import com.example.ui.components.MuteMicButton
import com.example.ui.components.ShoulderBumper
import com.example.ui.components.StickClickPill
import com.example.ui.theme.ObsidianDeep
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.ShellPalette
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.util.Locale

@Composable
fun GamepadScreen(
    inputState: GamepadInputState,
    settings: ControllerSettings,
    connectionState: BluetoothConnectionState,
    telemetry: LatencyTelemetry,
    onButtonChange: (GamepadButton, Boolean) -> Unit,
    onTriggerAnalog: (isRight: Boolean, value: Float) -> Unit,
    onDpadChange: (DpadDirection) -> Unit,
    onLeftStickMove: (Float, Float) -> Unit,
    onRightStickMove: (Float, Float) -> Unit,
    onTouchpadUpdate: (active: Boolean, nx: Float, ny: Float, click: Boolean) -> Unit,
    onOpenBluetooth: () -> Unit,
    onOpenSettings: () -> Unit,
    onToggleOrientation: () -> Unit
) {
    val palette = settings.skin.palette
    val lightbarColor = settings.lightbarColor.color

    // Pure empty black #000000 background — zero shadows, zero gradients, zero chassis fill
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianDeep)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isLandscape = maxWidth >= maxHeight
            Column(modifier = Modifier.fillMaxSize()) {
                TopHudBar(
                    connectionState = connectionState,
                    telemetry = telemetry,
                    isCompact = isLandscape,
                    onOpenBluetooth = onOpenBluetooth,
                    onOpenSettings = onOpenSettings,
                    onToggleOrientation = onToggleOrientation
                )

                if (isLandscape) {
                    LandscapeDualSenseDeck(
                        inputState = inputState,
                        settings = settings,
                        palette = palette,
                        lightbarColor = lightbarColor,
                        connectionState = connectionState,
                        onButtonChange = onButtonChange,
                        onTriggerAnalog = onTriggerAnalog,
                        onDpadChange = onDpadChange,
                        onLeftStickMove = onLeftStickMove,
                        onRightStickMove = onRightStickMove,
                        onTouchpadUpdate = onTouchpadUpdate,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                } else {
                    PortraitDualSenseDeck(
                        inputState = inputState,
                        settings = settings,
                        palette = palette,
                        lightbarColor = lightbarColor,
                        connectionState = connectionState,
                        onButtonChange = onButtonChange,
                        onTriggerAnalog = onTriggerAnalog,
                        onDpadChange = onDpadChange,
                        onLeftStickMove = onLeftStickMove,
                        onRightStickMove = onRightStickMove,
                        onTouchpadUpdate = onTouchpadUpdate,
                        onToggleOrientation = onToggleOrientation,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(horizontal = 6.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun TopHudBar(
    connectionState: BluetoothConnectionState,
    telemetry: LatencyTelemetry,
    isCompact: Boolean,
    onOpenBluetooth: () -> Unit,
    onOpenSettings: () -> Unit,
    onToggleOrientation: () -> Unit
) {
    val (statusText, statusColor, statusIcon) = when (connectionState) {
        BluetoothConnectionState.CONNECTED -> Triple(
            telemetry.connectedDeviceName ?: stringResource(R.string.status_connected),
            Color.White,
            Icons.Rounded.BluetoothConnected
        )
        BluetoothConnectionState.CONNECTING,
        BluetoothConnectionState.REGISTERING -> Triple(
            stringResource(R.string.status_connecting),
            TextPrimary,
            Icons.Rounded.Bluetooth
        )
        BluetoothConnectionState.READY -> Triple(
            stringResource(R.string.status_ready),
            TextPrimary,
            Icons.Rounded.Bluetooth
        )
        BluetoothConnectionState.BLUETOOTH_DISABLED -> Triple(
            stringResource(R.string.status_bt_off),
            TextSecondary,
            Icons.Rounded.BluetoothDisabled
        )
        BluetoothConnectionState.MISSING_PERMISSION -> Triple(
            stringResource(R.string.status_no_permission),
            TextSecondary,
            Icons.Rounded.Bluetooth
        )
        else -> Triple(
            stringResource(R.string.status_disconnected),
            TextSecondary,
            Icons.Rounded.Bluetooth
        )
    }

    val animatedColor by animateColorAsState(
        targetValue = statusColor,
        animationSpec = tween(200),
        label = "hud_color"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = if (isCompact) 0.dp else 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Box(
            modifier = Modifier
                .height(48.dp)
                .clip(RoundedCornerShape(24.dp))
                .clickable(onClick = onOpenBluetooth)
                .testTag("hud_bluetooth_pill"),
            contentAlignment = Alignment.Center
        ) {
            Row(
                modifier = Modifier
                    .border(1.dp, ObsidianOutline, RoundedCornerShape(20.dp))
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(animatedColor)
                )
                Icon(
                    imageVector = statusIcon,
                    contentDescription = null,
                    tint = animatedColor,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = statusText.uppercase(),
                    style = MaterialTheme.typography.labelMedium,
                    color = animatedColor,
                    maxLines = 1
                )
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (!isCompact) {
                Row(
                    modifier = Modifier
                        .border(1.dp, ObsidianOutline, RoundedCornerShape(14.dp))
                        .padding(horizontal = 7.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Shield,
                        contentDescription = null,
                        tint = TextSecondary,
                        modifier = Modifier.size(11.dp)
                    )
                    Text(
                        text = stringResource(R.string.badge_no_ads),
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }
            }
            Text(
                text = String.format(Locale.US, "%.1f ms", telemetry.lastSendLatencyMs),
                style = MaterialTheme.typography.labelMedium,
                color = if (connectionState == BluetoothConnectionState.CONNECTED) Color.White else TextSecondary
            )
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
                onClick = onToggleOrientation,
                modifier = Modifier.testTag("hud_rotate_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.ScreenRotation,
                    contentDescription = stringResource(R.string.cd_lock_rotation),
                    tint = TextSecondary,
                    modifier = Modifier.size(19.dp)
                )
            }
            IconButton(
                onClick = onOpenBluetooth,
                modifier = Modifier.testTag("hud_bt_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Bluetooth,
                    contentDescription = stringResource(R.string.cd_bluetooth_menu),
                    tint = animatedColor,
                    modifier = Modifier.size(21.dp)
                )
            }
            IconButton(
                onClick = onOpenSettings,
                modifier = Modifier.testTag("hud_settings_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Tune,
                    contentDescription = stringResource(R.string.cd_settings_menu),
                    tint = TextPrimary,
                    modifier = Modifier.size(21.dp)
                )
            }
        }
    }
}

/**
 * Empty, shadowless landscape layout with joysticks positioned close to the outer left/right edges
 * for effortless natural thumb reach on phones.
 */
@Composable
private fun LandscapeDualSenseDeck(
    inputState: GamepadInputState,
    settings: ControllerSettings,
    palette: ShellPalette,
    lightbarColor: Color,
    connectionState: BluetoothConnectionState,
    onButtonChange: (GamepadButton, Boolean) -> Unit,
    onTriggerAnalog: (Boolean, Float) -> Unit,
    onDpadChange: (DpadDirection) -> Unit,
    onLeftStickMove: (Float, Float) -> Unit,
    onRightStickMove: (Float, Float) -> Unit,
    onTouchpadUpdate: (Boolean, Float, Float, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Top row: L2/L1 at far left | Create + Touchpad + Options centered | R2/R1 at far right
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.28f),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier
                    .weight(0.30f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                AdaptiveTrigger(
                    label = "L2",
                    value = inputState.l2Analog,
                    isPressed = inputState.isPressed(GamepadButton.L2),
                    isRight = false,
                    palette = palette,
                    lightbarColor = lightbarColor,
                    contentDescriptionText = stringResource(R.string.cd_btn_l2),
                    tag = "trigger_l2",
                    onValueChange = { onTriggerAnalog(false, it) },
                    modifier = Modifier.fillMaxWidth().weight(0.56f)
                )
                ShoulderBumper(
                    label = "L1",
                    isPressed = inputState.isPressed(GamepadButton.L1),
                    isRight = false,
                    palette = palette,
                    lightbarColor = lightbarColor,
                    contentDescriptionText = stringResource(R.string.cd_btn_l1),
                    tag = "bumper_l1",
                    onPressChange = { onButtonChange(GamepadButton.L1, it) },
                    modifier = Modifier.fillMaxWidth(0.92f).weight(0.44f)
                )
            }

            Row(
                modifier = Modifier
                    .weight(0.36f)
                    .fillMaxHeight()
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                MicroOptionButton(
                    isOptions = false,
                    isPressed = inputState.isPressed(GamepadButton.CREATE),
                    palette = palette,
                    lightbarColor = lightbarColor,
                    contentDescriptionText = stringResource(R.string.cd_btn_create),
                    tag = "btn_create",
                    onPressChange = { onButtonChange(GamepadButton.CREATE, it) },
                    modifier = Modifier.size(width = 48.dp, height = 54.dp)
                )
                DualSenseTouchpad(
                    palette = palette,
                    lightbarColor = lightbarColor,
                    connectionState = connectionState,
                    touchActive = inputState.touchpadActive,
                    touchX = inputState.touchpadX,
                    touchY = inputState.touchpadY,
                    isClicked = inputState.isPressed(GamepadButton.TOUCHPAD),
                    showIndicator = settings.showTouchpadIndicator,
                    contentDescriptionText = stringResource(R.string.cd_btn_touchpad),
                    onTouchUpdate = onTouchpadUpdate,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(0.88f)
                        .padding(horizontal = 2.dp)
                )
                MicroOptionButton(
                    isOptions = true,
                    isPressed = inputState.isPressed(GamepadButton.OPTIONS),
                    palette = palette,
                    lightbarColor = lightbarColor,
                    contentDescriptionText = stringResource(R.string.cd_btn_options),
                    tag = "btn_options",
                    onPressChange = { onButtonChange(GamepadButton.OPTIONS, it) },
                    modifier = Modifier.size(width = 48.dp, height = 54.dp)
                )
            }

            Column(
                modifier = Modifier
                    .weight(0.30f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(5.dp),
                horizontalAlignment = Alignment.End
            ) {
                AdaptiveTrigger(
                    label = "R2",
                    value = inputState.r2Analog,
                    isPressed = inputState.isPressed(GamepadButton.R2),
                    isRight = true,
                    palette = palette,
                    lightbarColor = lightbarColor,
                    contentDescriptionText = stringResource(R.string.cd_btn_r2),
                    tag = "trigger_r2",
                    onValueChange = { onTriggerAnalog(true, it) },
                    modifier = Modifier.fillMaxWidth().weight(0.56f)
                )
                ShoulderBumper(
                    label = "R1",
                    isPressed = inputState.isPressed(GamepadButton.R1),
                    isRight = true,
                    palette = palette,
                    lightbarColor = lightbarColor,
                    contentDescriptionText = stringResource(R.string.cd_btn_r1),
                    tag = "bumper_r1",
                    onPressChange = { onButtonChange(GamepadButton.R1, it) },
                    modifier = Modifier.fillMaxWidth(0.92f).weight(0.44f)
                )
            }
        }

        // Main ergonomic row:
        // Left cluster pinned to left edge (L Stick outer-left + D-Pad slightly inner-above)
        // Center open empty space with Home & Mute at bottom center
        // Right cluster pinned to right edge (R Stick outer-right + △○×□ slightly inner-above)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.72f)
                .padding(top = 4.dp),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Left Hand Ergonomic Zone (joystick closest to left edge!)
            Row(
                modifier = Modifier
                    .weight(0.42f)
                    .fillMaxHeight(),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.Start
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Bottom,
                    modifier = Modifier.fillMaxHeight()
                ) {
                    if (settings.showL3R3Buttons) {
                        StickClickPill(
                            label = "L3",
                            isPressed = inputState.isPressed(GamepadButton.L3),
                            lightbarColor = lightbarColor,
                            contentDescriptionText = stringResource(R.string.cd_btn_l3),
                            tag = "btn_l3",
                            onPressChange = { onButtonChange(GamepadButton.L3, it) }
                        )
                    }
                    DualSenseAnalogStick(
                        label = "L",
                        isClicked = inputState.isPressed(GamepadButton.L3),
                        palette = palette,
                        lightbarColor = lightbarColor,
                        contentDescriptionText = stringResource(R.string.cd_stick_left),
                        tag = "stick_left",
                        onMove = onLeftStickMove,
                        modifier = Modifier
                            .size(126.dp)
                            .padding(bottom = 4.dp)
                    )
                }

                Spacer(Modifier.width(4.dp))

                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .padding(top = 4.dp),
                    contentAlignment = Alignment.TopStart
                ) {
                    DualSenseDpad(
                        direction = inputState.dpad,
                        palette = palette,
                        lightbarColor = lightbarColor,
                        contentDescriptionText = stringResource(R.string.cd_dpad),
                        onDirectionChange = onDpadChange,
                        modifier = Modifier
                            .fillMaxHeight(0.76f)
                            .aspectRatio(1f)
                    )
                }
            }

            // Open Empty Center: Home + Mute
            Column(
                modifier = Modifier
                    .weight(0.16f)
                    .padding(bottom = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CenterHomeButton(
                    isPressed = inputState.isPressed(GamepadButton.PS),
                    lightbarColor = lightbarColor,
                    contentDescriptionText = stringResource(R.string.cd_btn_ps),
                    onPressChange = { onButtonChange(GamepadButton.PS, it) },
                    modifier = Modifier.size(48.dp)
                )
                MuteMicButton(
                    isMuted = inputState.isMuted,
                    isPressed = inputState.isPressed(GamepadButton.MUTE),
                    contentDescriptionText = stringResource(R.string.cd_btn_mute),
                    onPressChange = { onButtonChange(GamepadButton.MUTE, it) },
                    modifier = Modifier.size(width = 48.dp, height = 34.dp)
                )
            }

            // Right Hand Ergonomic Zone (colored buttons + R stick closest to right edge!)
            Row(
                modifier = Modifier
                    .weight(0.42f)
                    .fillMaxHeight(),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.End
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .padding(top = 4.dp),
                    contentAlignment = Alignment.TopEnd
                ) {
                    DualSenseActionCluster(
                        trianglePressed = inputState.isPressed(GamepadButton.TRIANGLE),
                        circlePressed = inputState.isPressed(GamepadButton.CIRCLE),
                        crossPressed = inputState.isPressed(GamepadButton.CROSS),
                        squarePressed = inputState.isPressed(GamepadButton.SQUARE),
                        palette = palette,
                        lightbarColor = lightbarColor,
                        classicColors = settings.classicButtonColors,
                        contentDescriptionText = "Botones de acción",
                        onButtonChange = onButtonChange,
                        modifier = Modifier
                            .fillMaxHeight(0.76f)
                            .aspectRatio(1f)
                    )
                }

                Spacer(Modifier.width(4.dp))

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Bottom,
                    modifier = Modifier.fillMaxHeight()
                ) {
                    if (settings.showL3R3Buttons) {
                        StickClickPill(
                            label = "R3",
                            isPressed = inputState.isPressed(GamepadButton.R3),
                            lightbarColor = lightbarColor,
                            contentDescriptionText = stringResource(R.string.cd_btn_r3),
                            tag = "btn_r3",
                            onPressChange = { onButtonChange(GamepadButton.R3, it) }
                        )
                    }
                    DualSenseAnalogStick(
                        label = "R",
                        isClicked = inputState.isPressed(GamepadButton.R3),
                        palette = palette,
                        lightbarColor = lightbarColor,
                        contentDescriptionText = stringResource(R.string.cd_stick_right),
                        tag = "stick_right",
                        onMove = onRightStickMove,
                        modifier = Modifier
                            .size(126.dp)
                            .padding(bottom = 4.dp)
                    )
                }
            }
        }
    }
}

/**
 * Empty, shadowless portrait layout with controls and joysticks hugging the outer left & right edges.
 */
@Composable
private fun PortraitDualSenseDeck(
    inputState: GamepadInputState,
    settings: ControllerSettings,
    palette: ShellPalette,
    lightbarColor: Color,
    connectionState: BluetoothConnectionState,
    onButtonChange: (GamepadButton, Boolean) -> Unit,
    onTriggerAnalog: (Boolean, Float) -> Unit,
    onDpadChange: (DpadDirection) -> Unit,
    onLeftStickMove: (Float, Float) -> Unit,
    onRightStickMove: (Float, Float) -> Unit,
    onTouchpadUpdate: (Boolean, Float, Float, Boolean) -> Unit,
    onToggleOrientation: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top Shoulder Triggers Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                AdaptiveTrigger(
                    label = "L2",
                    value = inputState.l2Analog,
                    isPressed = inputState.isPressed(GamepadButton.L2),
                    isRight = false,
                    palette = palette,
                    lightbarColor = lightbarColor,
                    contentDescriptionText = stringResource(R.string.cd_btn_l2),
                    tag = "trigger_l2",
                    onValueChange = { onTriggerAnalog(false, it) },
                    modifier = Modifier.fillMaxWidth().height(54.dp)
                )
                ShoulderBumper(
                    label = "L1",
                    isPressed = inputState.isPressed(GamepadButton.L1),
                    isRight = false,
                    palette = palette,
                    lightbarColor = lightbarColor,
                    contentDescriptionText = stringResource(R.string.cd_btn_l1),
                    tag = "bumper_l1",
                    onPressChange = { onButtonChange(GamepadButton.L1, it) },
                    modifier = Modifier.fillMaxWidth().height(42.dp)
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                AdaptiveTrigger(
                    label = "R2",
                    value = inputState.r2Analog,
                    isPressed = inputState.isPressed(GamepadButton.R2),
                    isRight = true,
                    palette = palette,
                    lightbarColor = lightbarColor,
                    contentDescriptionText = stringResource(R.string.cd_btn_r2),
                    tag = "trigger_r2",
                    onValueChange = { onTriggerAnalog(true, it) },
                    modifier = Modifier.fillMaxWidth().height(54.dp)
                )
                ShoulderBumper(
                    label = "R1",
                    isPressed = inputState.isPressed(GamepadButton.R1),
                    isRight = true,
                    palette = palette,
                    lightbarColor = lightbarColor,
                    contentDescriptionText = stringResource(R.string.cd_btn_r1),
                    tag = "bumper_r1",
                    onPressChange = { onButtonChange(GamepadButton.R1, it) },
                    modifier = Modifier.fillMaxWidth().height(42.dp)
                )
            }
        }

        // Create | Touchpad | Options
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(92.dp)
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            MicroOptionButton(
                isOptions = false,
                isPressed = inputState.isPressed(GamepadButton.CREATE),
                palette = palette,
                lightbarColor = lightbarColor,
                contentDescriptionText = stringResource(R.string.cd_btn_create),
                tag = "btn_create",
                onPressChange = { onButtonChange(GamepadButton.CREATE, it) },
                modifier = Modifier.size(width = 48.dp, height = 62.dp)
            )
            DualSenseTouchpad(
                palette = palette,
                lightbarColor = lightbarColor,
                connectionState = connectionState,
                touchActive = inputState.touchpadActive,
                touchX = inputState.touchpadX,
                touchY = inputState.touchpadY,
                isClicked = inputState.isPressed(GamepadButton.TOUCHPAD),
                showIndicator = settings.showTouchpadIndicator,
                contentDescriptionText = stringResource(R.string.cd_btn_touchpad),
                onTouchUpdate = onTouchpadUpdate,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )
            MicroOptionButton(
                isOptions = true,
                isPressed = inputState.isPressed(GamepadButton.OPTIONS),
                palette = palette,
                lightbarColor = lightbarColor,
                contentDescriptionText = stringResource(R.string.cd_btn_options),
                tag = "btn_options",
                onPressChange = { onButtonChange(GamepadButton.OPTIONS, it) },
                modifier = Modifier.size(width = 48.dp, height = 62.dp)
            )
        }

        // D-Pad (far left) & Colored Action Cluster (far right)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            DualSenseDpad(
                direction = inputState.dpad,
                palette = palette,
                lightbarColor = lightbarColor,
                contentDescriptionText = stringResource(R.string.cd_dpad),
                onDirectionChange = onDpadChange,
                modifier = Modifier.size(162.dp)
            )
            DualSenseActionCluster(
                trianglePressed = inputState.isPressed(GamepadButton.TRIANGLE),
                circlePressed = inputState.isPressed(GamepadButton.CIRCLE),
                crossPressed = inputState.isPressed(GamepadButton.CROSS),
                squarePressed = inputState.isPressed(GamepadButton.SQUARE),
                palette = palette,
                lightbarColor = lightbarColor,
                classicColors = settings.classicButtonColors,
                contentDescriptionText = "Botones de acción",
                onButtonChange = onButtonChange,
                modifier = Modifier.size(162.dp)
            )
        }

        // Joysticks hugging the outer left and right edges (zero card, zero shadows!)
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            if (settings.showL3R3Buttons) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 36.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    StickClickPill(
                        label = "L3",
                        isPressed = inputState.isPressed(GamepadButton.L3),
                        lightbarColor = lightbarColor,
                        contentDescriptionText = stringResource(R.string.cd_btn_l3),
                        tag = "btn_l3",
                        onPressChange = { onButtonChange(GamepadButton.L3, it) }
                    )
                    StickClickPill(
                        label = "R3",
                        isPressed = inputState.isPressed(GamepadButton.R3),
                        lightbarColor = lightbarColor,
                        contentDescriptionText = stringResource(R.string.cd_btn_r3),
                        tag = "btn_r3",
                        onPressChange = { onButtonChange(GamepadButton.R3, it) }
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                DualSenseAnalogStick(
                    label = "L",
                    isClicked = inputState.isPressed(GamepadButton.L3),
                    palette = palette,
                    lightbarColor = lightbarColor,
                    contentDescriptionText = stringResource(R.string.cd_stick_left),
                    tag = "stick_left",
                    onMove = onLeftStickMove,
                    modifier = Modifier.size(134.dp)
                )

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CenterHomeButton(
                        isPressed = inputState.isPressed(GamepadButton.PS),
                        lightbarColor = lightbarColor,
                        contentDescriptionText = stringResource(R.string.cd_btn_ps),
                        onPressChange = { onButtonChange(GamepadButton.PS, it) },
                        modifier = Modifier.size(48.dp)
                    )
                    MuteMicButton(
                        isMuted = inputState.isMuted,
                        isPressed = inputState.isPressed(GamepadButton.MUTE),
                        contentDescriptionText = stringResource(R.string.cd_btn_mute),
                        onPressChange = { onButtonChange(GamepadButton.MUTE, it) },
                        modifier = Modifier.size(width = 48.dp, height = 34.dp)
                    )
                }

                DualSenseAnalogStick(
                    label = "R",
                    isClicked = inputState.isPressed(GamepadButton.R3),
                    palette = palette,
                    lightbarColor = lightbarColor,
                    contentDescriptionText = stringResource(R.string.cd_stick_right),
                    tag = "stick_right",
                    onMove = onRightStickMove,
                    modifier = Modifier.size(134.dp)
                )
            }
        }

        // Flat outline Landscape Rotate Hint
        Row(
            modifier = Modifier
                .border(1.dp, ObsidianOutline, RoundedCornerShape(24.dp))
                .clip(RoundedCornerShape(24.dp))
                .clickable(onClick = onToggleOrientation)
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .testTag("portrait_rotate_hint_button"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.ScreenRotation,
                contentDescription = null,
                tint = TextSecondary,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = stringResource(R.string.portrait_rotate_hint),
                style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 0.5.sp),
                color = TextSecondary
            )
        }
    }
}
