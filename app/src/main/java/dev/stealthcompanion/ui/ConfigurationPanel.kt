package dev.stealthcompanion.ui

import androidx.activity.compose.BackHandler
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import dev.stealthcompanion.R

internal enum class ConfigurationArea(@StringRes val title: Int) {
    BUTTONS(R.string.configuration_buttons_title),
    ANALOG(R.string.configuration_analog_title),
    RGB(R.string.configuration_rgb_title),
    AUDIO(R.string.configuration_audio_title),
    VIBRATION(R.string.configuration_vibration_title),
    POWER(R.string.configuration_power_title),
}

@Composable
internal fun ConfigurationPanel(state: StealthUiState, onAction: (UiAction) -> Unit) {
    var area by rememberSaveable { mutableStateOf<ConfigurationArea?>(null) }
    BackHandler(enabled = area != null) { area = null }
    val current = area
    if (current != null) {
        ConfigurationAreaPanel(current, state, onAction) { area = null }
        return
    }
    val configuration = state.configuration
    val readStatus = when {
        state.mode == CompanionMode.SIMULATOR -> R.string.configuration_status_simulator
        state.notificationsOnly -> R.string.configuration_status_notifications_only
        configuration.reading -> R.string.configuration_status_reading
        !configuration.connected && state.settingsOnDemand && configuration.canRead ->
            R.string.configuration_status_on_demand
        !configuration.connected -> R.string.configuration_status_disconnected
        configuration.complete -> R.string.configuration_status_complete
        configuration.powerMode != null || state.profiles.slotNames.isNotEmpty() ->
            R.string.configuration_status_partial
        else -> R.string.configuration_status_ready
    }
    Page(R.string.nav_configuration, R.string.configuration_intro) {
        Panel {
            SectionTitle(R.string.configuration_read_status)
            BodyNote(readStatus)
            OutlinedButton(
                enabled = configuration.canRead && !configuration.reading,
                onClick = { onAction(UiAction.ReadSettings) },
            ) { Text(stringResource(R.string.profile_read)) }
        }
        WriteResultPanel(state.writeOutcome, onAction)
        Panel {
            SectionTitle(R.string.configuration_device)
            ConfigurationValue(
                R.string.configuration_battery,
                configuration.batteryPercent?.takeIf { it in 0..100 }
                    ?.let { stringResource(R.string.configuration_percent, it) },
            )
            ConfigurationValue(R.string.configuration_firmware, configuration.firmwareRevision)
            ConfigurationValue(R.string.configuration_hardware, configuration.hardwareRevision)
            ConfigurationValue(R.string.configuration_software, configuration.softwareRevision)
            ConfigurationValue(
                R.string.configuration_active_slot,
                state.profiles.activeSlot?.takeIf { it in 1..10 }?.toString(),
            )
        }
        Panel {
            SectionTitle(R.string.configuration_controls)
            ConfigurationArea.entries.forEach { destination ->
                OutlinedButton(
                    onClick = { area = destination },
                    modifier = Modifier.fillMaxWidth(),
                ) { Text(stringResource(destination.title)) }
            }
        }
    }
}

@Composable
private fun ConfigurationAreaPanel(
    area: ConfigurationArea,
    state: StealthUiState,
    onAction: (UiAction) -> Unit,
    back: () -> Unit,
) {
    val configuration = state.configuration
    var chargeDialog by remember { mutableStateOf(false) }
    Page(area.title, R.string.configuration_area_intro) {
        TextButton(onClick = back) { Text(stringResource(R.string.configuration_back)) }
        when (area) {
            ConfigurationArea.BUTTONS -> Panel {
                ExperimentalFeature(R.string.configuration_mapping)
                ExperimentalFeature(R.string.field_pro_aim)
            }
            ConfigurationArea.ANALOG -> Panel {
                ExperimentalFeature(R.string.field_left_response)
                ExperimentalFeature(R.string.field_right_response)
                ExperimentalFeature(R.string.field_left_stick_deadzone)
                ExperimentalFeature(R.string.field_right_stick_deadzone)
                ExperimentalFeature(R.string.field_left_trigger_deadzone)
                ExperimentalFeature(R.string.field_right_trigger_deadzone)
                ConfigurationValue(R.string.field_controller_calibration, stringResource(R.string.feature_unsupported))
            }
            ConfigurationArea.RGB -> Panel {
                SectionTitle(R.string.feature_readable)
                ConfigurationValue(R.string.configuration_led_brightness, configuration.ledBrightness?.toString())
                HorizontalDivider()
                ExperimentalFeature(R.string.field_rgb_colors)
                ExperimentalFeature(R.string.field_rgb_effect)
                ExperimentalFeature(R.string.field_rgb_speed)
                ExperimentalFeature(R.string.field_rgb_brightness)
            }
            ConfigurationArea.AUDIO -> Panel {
                ExperimentalFeature(R.string.field_audio_preset)
                ExperimentalFeature(R.string.field_game_volume)
                ExperimentalFeature(R.string.field_chat_mix)
                ExperimentalFeature(R.string.field_mic_monitor)
                ExperimentalFeature(R.string.field_mic_mute)
                ConfigurationValue(R.string.field_mic_gain, stringResource(R.string.feature_unsupported))
            }
            ConfigurationArea.VIBRATION -> Panel {
                ExperimentalFeature(R.string.field_left_grip_motor)
                ExperimentalFeature(R.string.field_right_grip_motor)
                ExperimentalFeature(R.string.field_left_trigger_motor)
                ExperimentalFeature(R.string.field_right_trigger_motor)
            }
            ConfigurationArea.POWER -> {
                Panel {
                    SectionTitle(R.string.feature_readable)
                    ConfigurationValue(R.string.configuration_power_mode, powerModeLabel(configuration.powerMode))
                    ConfigurationValue(
                        R.string.configuration_display_brightness, configuration.displayBrightness?.toString(),
                    )
                    ConfigurationValue(
                        R.string.configuration_screen_timeout, timeoutLabel(configuration.screenTimeoutMinutes),
                    )
                    ConfigurationValue(
                        R.string.configuration_sleep_timeout, timeoutLabel(configuration.sleepTimeoutMinutes),
                    )
                    ConfigurationValue(
                        R.string.configuration_charge_brightness, configuration.chargeLedBrightness?.toString(),
                    )
                    if (configuration.canSetChargeLed && configuration.chargeLedBrightness?.let { it in 0..10 } == true) {
                        OutlinedButton(onClick = { chargeDialog = true }) {
                            Text(stringResource(R.string.configuration_edit_charge))
                        }
                    }
                }
                Panel {
                    SectionTitle(R.string.feature_experimental)
                    BodyNote(R.string.configuration_other_note)
                    ExperimentalFeature(R.string.configuration_edit_power)
                    ExperimentalFeature(R.string.configuration_edit_display)
                }
                WriteResultPanel(state.writeOutcome, onAction)
            }
        }
        if (area != ConfigurationArea.POWER) {
            BodyNote(R.string.configuration_lab_state_note)
        }
    }
    val charge = configuration.chargeLedBrightness
    if (chargeDialog && charge != null) {
        ChargeLevelDialog(charge, onDismiss = { chargeDialog = false }) { level ->
            chargeDialog = false
            onAction(UiAction.PreviewChargeLed(level))
        }
    }
}

@Composable
private fun ChargeLevelDialog(current: Int, onDismiss: () -> Unit, preview: (Int) -> Unit) {
    var selection by remember(current) { mutableIntStateOf(current) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.configuration_edit_charge)) },
        text = {
            Column(Modifier.heightIn(max = 350.dp).verticalScroll(rememberScrollState())) {
                (0..10).forEach { level ->
                    ChoiceRow(level.toString(), level == selection) { selection = level }
                }
            }
        },
        confirmButton = {
            TextButton(enabled = selection != current, onClick = { preview(selection) }) {
                Text(stringResource(R.string.write_preview))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
        },
    )
}

@Composable
private fun ExperimentalFeature(@StringRes label: Int) {
    ConfigurationValue(label, stringResource(R.string.feature_experimental))
}

@Composable
internal fun powerModeLabel(value: Int?): String? = when (value) {
    0 -> stringResource(R.string.configuration_power_full)
    1 -> stringResource(R.string.configuration_power_balanced)
    2 -> stringResource(R.string.configuration_power_eco)
    3 -> stringResource(R.string.configuration_power_custom)
    null -> null
    else -> stringResource(R.string.configuration_raw_code, value)
}

@Composable
internal fun timeoutLabel(minutes: Int?): String? = minutes?.let {
    stringResource(R.string.configuration_minutes, it)
}

@Composable
internal fun ConfigurationValue(@StringRes label: Int, value: String?) {
    val available = value?.takeIf { it.isNotBlank() }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(stringResource(label), Modifier.weight(1.35f), style = MaterialTheme.typography.bodyMedium)
        Text(
            available ?: stringResource(R.string.configuration_undefined),
            Modifier.weight(1f),
            style = MaterialTheme.typography.bodyMedium,
            color = if (available == null) MaterialTheme.colorScheme.onSurfaceVariant
            else MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.End,
        )
    }
}
