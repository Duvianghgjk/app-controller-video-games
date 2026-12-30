package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.ControllerSettings
import com.example.model.ControllerSkin
import com.example.model.HapticStrength
import com.example.model.LightbarColor
import com.example.ui.theme.ObsidianDeep
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.StatusConnectedGreen
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.util.Locale

@Composable
fun SettingsSheetContent(
    settings: ControllerSettings,
    isGyroAvailable: Boolean,
    onSelectSkin: (ControllerSkin) -> Unit,
    onSelectLightbar: (LightbarColor) -> Unit,
    onToggleClassicColors: (Boolean) -> Unit,
    onToggleHaptics: (Boolean) -> Unit,
    onSelectHapticStrength: (HapticStrength) -> Unit,
    onChangeSensitivity: (Float) -> Unit,
    onChangeDeadzone: (Float) -> Unit,
    onToggleUltraLowLatency: (Boolean) -> Unit,
    onToggleShowL3R3: (Boolean) -> Unit,
    onToggleGyroAim: (Boolean) -> Unit,
    onToggleTouchpadIndicator: (Boolean) -> Unit,
    onReset: () -> Unit,
    onClose: () -> Unit
) {
    val accent = settings.lightbarColor.color

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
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
                        .background(accent.copy(alpha = 0.16f))
                        .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Tune,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Column {
                    Text(
                        text = stringResource(R.string.settings_title),
                        style = MaterialTheme.typography.headlineSmall,
                        color = TextPrimary
                    )
                    Text(
                        text = stringResource(R.string.settings_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }
            IconButton(
                onClick = onClose,
                modifier = Modifier.testTag("settings_sheet_close_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = stringResource(R.string.cd_close),
                    tint = TextSecondary
                )
            }
        }

        // Section: Appearance
        SectionLabel(stringResource(R.string.settings_section_appearance))

        Surface(
            color = ObsidianSurface,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, ObsidianOutline.copy(alpha = 0.7f), RoundedCornerShape(16.dp))
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Controller Shell Edition selector
                Text(
                    text = stringResource(R.string.settings_skin_label),
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ControllerSkin.entries.forEach { skin ->
                        val selected = settings.skin == skin
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (selected) accent.copy(alpha = 0.14f) else ObsidianSurfaceElevated
                                )
                                .border(
                                    width = if (selected) 1.5.dp else 1.dp,
                                    color = if (selected) accent else ObsidianOutline,
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable { onSelectSkin(skin) }
                                .padding(vertical = 10.dp, horizontal = 4.dp)
                                .testTag("skin_option_${skin.id}"),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(26.dp)
                                    .clip(CircleShape)
                                    .background(skin.swatchColor)
                                    .border(1.5.dp, Color.White.copy(alpha = 0.4f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                if (selected) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = null,
                                        tint = if (skin == ControllerSkin.CLASSIC_WHITE) ObsidianDeep else Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                            Text(
                                text = skin.displayName.substringBefore(" "),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (selected) TextPrimary else TextSecondary,
                                maxLines = 1
                            )
                        }
                    }
                }

                // RGB Lightbar Color selector
                Text(
                    text = stringResource(R.string.settings_lightbar_label),
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    LightbarColor.entries.forEach { barColor ->
                        val selected = settings.lightbarColor == barColor
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .semantics { contentDescription = barColor.displayName }
                                .clickable { onSelectLightbar(barColor) }
                                .testTag("lightbar_option_${barColor.id}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(if (selected) 36.dp else 28.dp)
                                    .clip(CircleShape)
                                    .background(barColor.color)
                                    .border(
                                        width = if (selected) 2.5.dp else 1.dp,
                                        color = if (selected) Color.White else Color.White.copy(alpha = 0.25f),
                                        shape = CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (selected) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = null,
                                        tint = ObsidianDeep,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                ToggleRow(
                    title = stringResource(R.string.settings_classic_colors),
                    subtitle = stringResource(R.string.settings_classic_colors_desc),
                    checked = settings.classicButtonColors,
                    accent = accent,
                    tag = "toggle_classic_colors",
                    onCheckedChange = onToggleClassicColors
                )

                ToggleRow(
                    title = stringResource(R.string.settings_show_touchpad_coords),
                    checked = settings.showTouchpadIndicator,
                    accent = accent,
                    tag = "toggle_touchpad_indicator",
                    onCheckedChange = onToggleTouchpadIndicator
                )
            }
        }

        // Section: Response & Precision
        SectionLabel(stringResource(R.string.settings_section_feel))

        Surface(
            color = ObsidianSurface,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, ObsidianOutline.copy(alpha = 0.7f), RoundedCornerShape(16.dp))
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ToggleRow(
                    title = stringResource(R.string.settings_ultra_low_latency),
                    subtitle = stringResource(R.string.settings_ultra_low_latency_desc),
                    checked = settings.ultraLowLatency,
                    accent = accent,
                    tag = "toggle_ultra_low_latency",
                    onCheckedChange = onToggleUltraLowLatency
                )

                ToggleRow(
                    title = stringResource(R.string.settings_show_l3_r3),
                    subtitle = stringResource(R.string.settings_show_l3_r3_desc),
                    checked = settings.showL3R3Buttons,
                    accent = accent,
                    tag = "toggle_show_l3_r3",
                    onCheckedChange = onToggleShowL3R3
                )

                if (isGyroAvailable) {
                    ToggleRow(
                        title = stringResource(R.string.settings_gyro_aim),
                        subtitle = stringResource(R.string.settings_gyro_aim_desc),
                        checked = settings.gyroAimEnabled,
                        accent = accent,
                        tag = "toggle_gyro_aim",
                        onCheckedChange = onToggleGyroAim
                    )
                }

                ToggleRow(
                    title = stringResource(R.string.settings_haptics),
                    subtitle = stringResource(R.string.settings_haptics_desc),
                    checked = settings.hapticsEnabled,
                    accent = accent,
                    tag = "toggle_haptics",
                    onCheckedChange = onToggleHaptics
                )

                if (settings.hapticsEnabled) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = stringResource(R.string.settings_haptics_intensity),
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            HapticStrength.entries.forEach { strength ->
                                val selected = settings.hapticStrength == strength
                                FilterChip(
                                    selected = selected,
                                    onClick = { onSelectHapticStrength(strength) },
                                    label = {
                                        Text(strength.displayName, style = MaterialTheme.typography.labelMedium)
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = accent.copy(alpha = 0.24f),
                                        selectedLabelColor = TextPrimary
                                    ),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("haptic_strength_${strength.id}")
                                )
                            }
                        }
                    }
                }

                // Stick Sensitivity Slider
                SliderRow(
                    title = stringResource(R.string.settings_sensitivity),
                    valueLabel = String.format(Locale.US, "%.2fx", settings.stickSensitivity),
                    value = settings.stickSensitivity,
                    range = 0.5f..2.0f,
                    accent = accent,
                    tag = "slider_sensitivity",
                    onValueChange = onChangeSensitivity
                )

                // Stick Deadzone Slider
                SliderRow(
                    title = stringResource(R.string.settings_deadzone),
                    valueLabel = "${(settings.stickDeadzone * 100f).toInt()}%",
                    value = settings.stickDeadzone,
                    range = 0f..0.25f,
                    accent = accent,
                    tag = "slider_deadzone",
                    onValueChange = onChangeDeadzone
                )
            }
        }

        // Zero-Ads Guarantee Shield Card
        Surface(
            color = StatusConnectedGreen.copy(alpha = 0.10f),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, StatusConnectedGreen.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Shield,
                    contentDescription = null,
                    tint = StatusConnectedGreen,
                    modifier = Modifier.size(26.dp)
                )
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = stringResource(R.string.settings_no_ads_title),
                        style = MaterialTheme.typography.titleSmall,
                        color = StatusConnectedGreen
                    )
                    Text(
                        text = stringResource(R.string.settings_no_ads_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }
        }

        OutlinedButton(
            onClick = onReset,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("settings_reset_button"),
            shape = RoundedCornerShape(14.dp)
        ) {
            Icon(Icons.Rounded.RestartAlt, contentDescription = null, modifier = Modifier.size(18.dp), tint = TextPrimary)
            Spacer(Modifier.width(8.dp))
            Text(stringResource(R.string.settings_reset), style = MaterialTheme.typography.labelLarge, color = TextPrimary)
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.labelMedium,
        color = TextSecondary
    )
}

@Composable
private fun ToggleRow(
    title: String,
    subtitle: String? = null,
    checked: Boolean,
    accent: Color,
    tag: String,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = TextPrimary
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = ObsidianDeep,
                checkedTrackColor = accent
            ),
            modifier = Modifier.testTag(tag)
        )
    }
}

@Composable
private fun SliderRow(
    title: String,
    valueLabel: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    accent: Color,
    tag: String,
    onValueChange: (Float) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
            Text(valueLabel, style = MaterialTheme.typography.titleSmall, color = accent)
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = accent,
                activeTrackColor = accent,
                inactiveTrackColor = ObsidianOutline
            ),
            modifier = Modifier.testTag(tag)
        )
    }
}
