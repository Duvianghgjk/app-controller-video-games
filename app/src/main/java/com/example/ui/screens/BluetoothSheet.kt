package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.BluetoothConnected
import androidx.compose.material.icons.rounded.BluetoothDisabled
import androidx.compose.material.icons.rounded.BluetoothSearching
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Computer
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.BluetoothConnectionState
import com.example.model.DeviceKind
import com.example.model.LatencyTelemetry
import com.example.model.PairedDeviceInfo
import com.example.ui.theme.ObsidianDeep
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.PsElectricBlue
import com.example.ui.theme.StatusAmber
import com.example.ui.theme.StatusConnectedGreen
import com.example.ui.theme.StatusErrorRed
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.util.Locale

@Composable
fun BluetoothSheetContent(
    connectionState: BluetoothConnectionState,
    pairedDevices: List<PairedDeviceInfo>,
    telemetry: LatencyTelemetry,
    accentColor: Color,
    onRequestPermissions: () -> Unit,
    onEnableBluetooth: () -> Unit,
    onMakeDiscoverable: () -> Unit,
    onOpenBluetoothSettings: () -> Unit,
    onRefresh: () -> Unit,
    onConnectDevice: (String) -> Unit,
    onDisconnectDevice: () -> Unit,
    onClose: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(accentColor.copy(alpha = 0.16f))
                        .border(1.dp, accentColor.copy(alpha = 0.45f), RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = when (connectionState) {
                            BluetoothConnectionState.CONNECTED -> Icons.Rounded.BluetoothConnected
                            BluetoothConnectionState.BLUETOOTH_DISABLED -> Icons.Rounded.BluetoothDisabled
                            BluetoothConnectionState.CONNECTING,
                            BluetoothConnectionState.REGISTERING -> Icons.Rounded.BluetoothSearching
                            else -> Icons.Rounded.Bluetooth
                        },
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Column {
                    Text(
                        text = stringResource(R.string.bt_title),
                        style = MaterialTheme.typography.headlineSmall,
                        color = TextPrimary
                    )
                    Text(
                        text = stringResource(R.string.bt_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }
            IconButton(
                onClick = onClose,
                modifier = Modifier.testTag("bt_sheet_close_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = stringResource(R.string.cd_close),
                    tint = TextSecondary
                )
            }
        }

        // State Banner / Action card
        when (connectionState) {
            BluetoothConnectionState.UNSUPPORTED_API -> {
                InfoBanner(
                    text = stringResource(R.string.bt_api_unsupported),
                    color = StatusErrorRed
                )
            }
            BluetoothConnectionState.MISSING_PERMISSION -> {
                Button(
                    onClick = onRequestPermissions,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("bt_grant_permission_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = accentColor, contentColor = ObsidianDeep),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Rounded.Bluetooth, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.bt_grant_permission), style = MaterialTheme.typography.labelLarge)
                }
            }
            BluetoothConnectionState.BLUETOOTH_DISABLED -> {
                Button(
                    onClick = onEnableBluetooth,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("bt_enable_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = StatusAmber, contentColor = ObsidianDeep),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Rounded.Bluetooth, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.bt_enable), style = MaterialTheme.typography.labelLarge)
                }
            }
            BluetoothConnectionState.HID_UNAVAILABLE -> {
                InfoBanner(
                    text = stringResource(R.string.bt_hid_unavailable),
                    color = StatusAmber
                )
            }
            else -> Unit
        }

        // Discoverable & System settings quick buttons
        if (connectionState == BluetoothConnectionState.READY ||
            connectionState == BluetoothConnectionState.CONNECTED ||
            connectionState == BluetoothConnectionState.CONNECTING ||
            connectionState == BluetoothConnectionState.REGISTERING
        ) {
            Surface(
                color = ObsidianSurfaceElevated,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, ObsidianOutline, RoundedCornerShape(16.dp))
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = stringResource(R.string.bt_discoverable_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = onMakeDiscoverable,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("bt_discoverable_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = accentColor, contentColor = ObsidianDeep),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Rounded.Visibility, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.bt_discoverable),
                                style = MaterialTheme.typography.labelMedium,
                                maxLines = 1
                            )
                        }
                        OutlinedButton(
                            onClick = onOpenBluetoothSettings,
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("bt_system_settings_button"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Rounded.Settings, contentDescription = null, modifier = Modifier.size(18.dp), tint = TextPrimary)
                        }
                    }
                }
            }
        }

        // Live Latency Telemetry card
        Surface(
            color = ObsidianSurface,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, ObsidianOutline.copy(alpha = 0.7f), RoundedCornerShape(16.dp))
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.bt_telemetry_title).uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                    if (telemetry.connectedDeviceName != null) {
                        Text(
                            text = telemetry.connectedDeviceName,
                            style = MaterialTheme.typography.labelSmall,
                            color = StatusConnectedGreen
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricPill(
                        label = stringResource(R.string.bt_latency_label),
                        value = String.format(Locale.US, "%.1f ms", telemetry.lastSendLatencyMs),
                        highlightColor = StatusConnectedGreen,
                        modifier = Modifier.weight(1f)
                    )
                    MetricPill(
                        label = stringResource(R.string.bt_rate_label),
                        value = "${telemetry.currentRateHz} Hz",
                        highlightColor = PsElectricBlue,
                        modifier = Modifier.weight(1f)
                    )
                    MetricPill(
                        label = stringResource(R.string.bt_packets_label),
                        value = telemetry.packetsSent.toString(),
                        highlightColor = TextPrimary,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Paired Devices List
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = stringResource(R.string.bt_paired_devices).uppercase(),
                style = MaterialTheme.typography.labelMedium,
                color = TextSecondary
            )
            IconButton(
                onClick = onRefresh,
                modifier = Modifier.testTag("bt_refresh_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = stringResource(R.string.bt_register_hid),
                    tint = accentColor
                )
            }
        }

        if (pairedDevices.isEmpty()) {
            Surface(
                color = ObsidianSurface,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, ObsidianOutline.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Tv,
                        contentDescription = null,
                        tint = TextSecondary,
                        modifier = Modifier.size(30.dp)
                    )
                    Text(
                        text = stringResource(R.string.bt_no_devices),
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary
                    )
                    Text(
                        text = stringResource(R.string.bt_no_devices_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                pairedDevices.forEach { device ->
                    PairedDeviceRow(
                        device = device,
                        accentColor = accentColor,
                        onConnect = { onConnectDevice(device.address) },
                        onDisconnect = onDisconnectDevice
                    )
                }
            }
        }

        // 3-step TV Pairing Guide
        Surface(
            color = ObsidianSurface,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, ObsidianOutline.copy(alpha = 0.55f), RoundedCornerShape(16.dp))
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = stringResource(R.string.bt_guide_title),
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary
                )
                Text(
                    text = stringResource(R.string.bt_guide_step_1),
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                Text(
                    text = stringResource(R.string.bt_guide_step_2),
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                Text(
                    text = stringResource(R.string.bt_guide_step_3),
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }
    }
}

@Composable
private fun PairedDeviceRow(
    device: PairedDeviceInfo,
    accentColor: Color,
    onConnect: () -> Unit,
    onDisconnect: () -> Unit
) {
    Surface(
        color = if (device.isConnected) accentColor.copy(alpha = 0.12f) else ObsidianSurfaceElevated,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(
                1.dp,
                if (device.isConnected) accentColor.copy(alpha = 0.6f) else ObsidianOutline,
                RoundedCornerShape(14.dp)
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(if (device.isConnected) StatusConnectedGreen.copy(alpha = 0.2f) else ObsidianSurface),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = when (device.kind) {
                        DeviceKind.TV -> Icons.Rounded.Tv
                        DeviceKind.PC -> Icons.Rounded.Computer
                        DeviceKind.CONSOLE -> Icons.Rounded.SportsEsports
                        DeviceKind.AUDIO_OR_OTHER -> Icons.Rounded.Bluetooth
                    },
                    contentDescription = null,
                    tint = if (device.isConnected) StatusConnectedGreen else TextSecondary,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = device.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )
                Text(
                    text = if (device.isConnected) stringResource(R.string.bt_connected_label) else device.address,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (device.isConnected) StatusConnectedGreen else TextSecondary
                )
            }
            if (device.isConnected) {
                OutlinedButton(
                    onClick = onDisconnect,
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("bt_disconnect_device_button"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(stringResource(R.string.bt_disconnect), style = MaterialTheme.typography.labelMedium, color = StatusErrorRed)
                }
            } else {
                Button(
                    onClick = onConnect,
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("bt_connect_device_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = accentColor, contentColor = ObsidianDeep),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(stringResource(R.string.bt_connect), style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}

@Composable
private fun MetricPill(
    label: String,
    value: String,
    highlightColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(ObsidianSurfaceElevated)
            .padding(vertical = 8.dp, horizontal = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            color = highlightColor
        )
        Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary
        )
    }
}

@Composable
private fun InfoBanner(text: String, color: Color) {
    Surface(
        color = color.copy(alpha = 0.14f),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, color.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = TextPrimary,
            modifier = Modifier.padding(14.dp)
        )
    }
}
