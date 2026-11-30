package dev.stealthcompanion.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import dev.stealthcompanion.R
import dev.stealthcompanion.profiles.AudioPreset
import dev.stealthcompanion.profiles.AudioSettings
import dev.stealthcompanion.profiles.ButtonAction
import dev.stealthcompanion.profiles.LightingEffect
import dev.stealthcompanion.profiles.LightingSpeed
import dev.stealthcompanion.profiles.MappingSettings
import dev.stealthcompanion.profiles.PowerMode
import dev.stealthcompanion.profiles.ProfileSettings
import dev.stealthcompanion.profiles.RgbSettings
import dev.stealthcompanion.profiles.StickResponse
import dev.stealthcompanion.profiles.StickSettings
import dev.stealthcompanion.profiles.SystemSettings
import dev.stealthcompanion.profiles.VibrationSettings
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun LocalProfileEditor(profile: ProfileUi, onDismiss: () -> Unit, save: (ProfileSettings) -> Unit) {
    var draft by remember(profile.id) { mutableStateOf(profile.settings) }
    var area by remember(profile.id) { mutableStateOf(ConfigurationArea.BUTTONS) }
    Page(R.string.profile_edit_values, R.string.profile_edit_values_note) {
        Text(profile.name, style = MaterialTheme.typography.titleLarge)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ConfigurationArea.entries.forEach { option ->
                FilterChip(
                    selected = area == option,
                    onClick = { area = option },
                    label = { Text(stringResource(option.title)) },
                )
            }
        }
        Panel {
            when (area) {
                ConfigurationArea.BUTTONS -> MappingEditor(draft.mapping ?: MappingSettings()) {
                    draft = draft.copy(mapping = it.takeUnless { value -> value == MappingSettings() })
                }
                ConfigurationArea.ANALOG -> StickEditor(draft.sticks ?: StickSettings()) {
                    draft = draft.copy(sticks = it.takeUnless { value -> value == StickSettings() })
                }
                ConfigurationArea.RGB -> RgbEditor(draft.rgb ?: RgbSettings()) {
                    draft = draft.copy(rgb = it.takeUnless { value -> value == RgbSettings() })
                }
                ConfigurationArea.AUDIO -> AudioEditor(draft.audio ?: AudioSettings()) {
                    draft = draft.copy(audio = it.takeUnless { value -> value == AudioSettings() })
                }
                ConfigurationArea.VIBRATION -> VibrationEditor(draft.vibration ?: VibrationSettings()) {
                    draft = draft.copy(vibration = it.takeUnless { value -> value == VibrationSettings() })
                }
                ConfigurationArea.POWER -> SystemEditor(draft.system ?: SystemSettings()) {
                    draft = draft.copy(system = it.takeUnless { value -> value == SystemSettings() })
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(enabled = draft != profile.settings, onClick = { save(draft) }) {
                Text(stringResource(R.string.profile_save_local))
            }
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
        }
    }
}

@Composable
private fun MappingEditor(value: MappingSettings, set: (MappingSettings) -> Unit) {
    LocalOption(R.string.field_p1, value.p1, ButtonAction.entries, { it.displayLabel() }) { set(value.copy(p1 = it)) }
    LocalOption(R.string.field_p2, value.p2, ButtonAction.entries, { it.displayLabel() }) { set(value.copy(p2 = it)) }
    LocalOption(R.string.field_p3, value.p3, ButtonAction.entries, { it.displayLabel() }) { set(value.copy(p3 = it)) }
    LocalOption(R.string.field_p4, value.p4, ButtonAction.entries, { it.displayLabel() }) { set(value.copy(p4 = it)) }
    LocalNumber(R.string.field_pro_aim, value.proAimLevel, 10) { set(value.copy(proAimLevel = it)) }
}

@Composable
private fun StickEditor(value: StickSettings, set: (StickSettings) -> Unit) {
    LocalOption(R.string.field_left_response, value.leftResponse, StickResponse.entries, { stringResource(it.label()) }) {
        set(value.copy(leftResponse = it))
    }
    LocalOption(R.string.field_right_response, value.rightResponse, StickResponse.entries, { stringResource(it.label()) }) {
        set(value.copy(rightResponse = it))
    }
    LocalNumber(R.string.field_left_stick_deadzone, value.leftStickDeadZonePercent, 100, true) {
        set(value.copy(leftStickDeadZonePercent = it))
    }
    LocalNumber(R.string.field_right_stick_deadzone, value.rightStickDeadZonePercent, 100, true) {
        set(value.copy(rightStickDeadZonePercent = it))
    }
    LocalNumber(R.string.field_left_trigger_deadzone, value.leftTriggerDeadZonePercent, 100, true) {
        set(value.copy(leftTriggerDeadZonePercent = it))
    }
    LocalNumber(R.string.field_right_trigger_deadzone, value.rightTriggerDeadZonePercent, 100, true) {
        set(value.copy(rightTriggerDeadZonePercent = it))
    }
}

@Composable
private fun RgbEditor(value: RgbSettings, set: (RgbSettings) -> Unit) {
    var addColor by remember { mutableStateOf(false) }
    SectionTitle(R.string.field_rgb_colors)
    value.colors.forEachIndexed { index, color ->
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(String.format(Locale.ROOT, "#%06X", color), Modifier.weight(1f))
            TextButton(onClick = { set(value.copy(colors = value.colors.filterIndexed { i, _ -> i != index })) }) {
                Text(stringResource(R.string.action_remove))
            }
        }
    }
    if (value.colors.size < 11) {
        OutlinedButton(onClick = { addColor = true }) { Text(stringResource(R.string.profile_add_color)) }
    }
    LocalOption(R.string.field_rgb_effect, value.effect, LightingEffect.entries, { stringResource(it.label()) }) {
        set(value.copy(effect = it))
    }
    LocalOption(R.string.field_rgb_speed, value.speed, LightingSpeed.entries, { stringResource(it.label()) }) {
        set(value.copy(speed = it))
    }
    LocalNumber(R.string.field_rgb_brightness, value.brightnessPercent, 100, true) {
        set(value.copy(brightnessPercent = it))
    }
    if (addColor) ColorDialog(close = { addColor = false }) { color ->
        set(value.copy(colors = value.colors + color))
        addColor = false
    }
}

@Composable
private fun AudioEditor(value: AudioSettings, set: (AudioSettings) -> Unit) {
    LocalOption(R.string.field_audio_preset, value.preset, AudioPreset.entries, { stringResource(it.label()) }) {
        set(value.copy(preset = it))
    }
    LocalNumber(R.string.field_game_volume, value.gameVolumePercent, 100, true) {
        set(value.copy(gameVolumePercent = it))
    }
    LocalNumber(R.string.field_chat_mix, value.chatMixPercent, 100, true) {
        set(value.copy(chatMixPercent = it))
    }
    LocalNumber(R.string.field_mic_monitor, value.microphoneMonitoringPercent, 100, true) {
        set(value.copy(microphoneMonitoringPercent = it))
    }
    LocalOption(R.string.field_mic_mute, value.microphoneMuted, listOf(true, false), {
        stringResource(if (it) R.string.rule_on else R.string.rule_off)
    }) { set(value.copy(microphoneMuted = it)) }
}

@Composable
private fun VibrationEditor(value: VibrationSettings, set: (VibrationSettings) -> Unit) {
    LocalNumber(R.string.field_left_grip_motor, value.leftGripPercent, 100, true) {
        set(value.copy(leftGripPercent = it))
    }
    LocalNumber(R.string.field_right_grip_motor, value.rightGripPercent, 100, true) {
        set(value.copy(rightGripPercent = it))
    }
    LocalNumber(R.string.field_left_trigger_motor, value.leftTriggerPercent, 100, true) {
        set(value.copy(leftTriggerPercent = it))
    }
    LocalNumber(R.string.field_right_trigger_motor, value.rightTriggerPercent, 100, true) {
        set(value.copy(rightTriggerPercent = it))
    }
}

@Composable
private fun SystemEditor(value: SystemSettings, set: (SystemSettings) -> Unit) {
    LocalOption(R.string.configuration_power_mode, value.powerMode, PowerMode.entries, { stringResource(it.label()) }) {
        set(value.copy(powerMode = it))
    }
    LocalNumber(R.string.configuration_screen_timeout, value.screenTimeoutMinutes, 255) {
        set(value.copy(screenTimeoutMinutes = it))
    }
    LocalNumber(R.string.configuration_sleep_timeout, value.sleepTimeoutMinutes, 255) {
        set(value.copy(sleepTimeoutMinutes = it))
    }
    LocalNumber(R.string.configuration_display_brightness, value.screenBrightnessPercent, 100, true) {
        set(value.copy(screenBrightnessPercent = it))
    }
    LocalNumber(R.string.configuration_charge_brightness, value.chargingLedBrightnessPercent, 100, true) {
        set(value.copy(chargingLedBrightnessPercent = it))
    }
    LocalNumber(R.string.configuration_led_brightness, value.lightingBrightnessPercent, 100, true) {
        set(value.copy(lightingBrightnessPercent = it))
    }
}

@Composable
private fun LocalNumber(@StringRes label: Int, value: Int?, max: Int, percent: Boolean = false, change: (Int?) -> Unit) {
    OutlinedTextField(
        value = value?.toString().orEmpty(),
        onValueChange = { input ->
            if (input.isBlank()) change(null)
            else input.toIntOrNull()?.takeIf { it in 0..max }?.let(change)
        },
        label = { Text(stringResource(label)) },
        supportingText = {
            Text(stringResource(if (percent) R.string.profile_number_percent else R.string.profile_number_range, max))
        },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun <T> LocalOption(
    @StringRes label: Int,
    value: T?,
    options: List<T>,
    display: @Composable (T) -> String,
    change: (T?) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    val none = stringResource(R.string.profile_value_unset)
    Box {
        OutlinedButton(onClick = { expanded = true }, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.profile_option_value, stringResource(label), value?.let { display(it) } ?: none))
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            DropdownMenuItem(
                text = { Text(none) },
                onClick = {
                    expanded = false
                    change(null)
                },
            )
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(display(option)) },
                    onClick = {
                        expanded = false
                        change(option)
                    },
                )
            }
        }
    }
}

@Composable
private fun ColorDialog(close: () -> Unit, add: (Int) -> Unit) {
    var input by remember { mutableStateOf("") }
    val hex = input.removePrefix("#")
    val color = hex.toIntOrNull(16)?.takeIf { hex.length == 6 && it in 0..0xFFFFFF }
    AlertDialog(
        onDismissRequest = close,
        title = { Text(stringResource(R.string.profile_add_color)) },
        text = {
            OutlinedTextField(
                value = input,
                onValueChange = { if (it.length <= 7) input = it },
                label = { Text(stringResource(R.string.profile_color_hex)) },
                singleLine = true,
            )
        },
        confirmButton = {
            Button(enabled = color != null, onClick = { color?.let(add) }) { Text(stringResource(R.string.action_save)) }
        },
        dismissButton = { TextButton(onClick = close) { Text(stringResource(R.string.action_cancel)) } },
    )
}

@Composable
private fun ButtonAction.displayLabel(): String = when (this) {
    ButtonAction.A, ButtonAction.B, ButtonAction.X, ButtonAction.Y, ButtonAction.VIEW, ButtonAction.MENU -> name
    ButtonAction.LEFT_BUMPER -> "LB"
    ButtonAction.RIGHT_BUMPER -> "RB"
    ButtonAction.LEFT_TRIGGER -> "LT"
    ButtonAction.RIGHT_TRIGGER -> "RT"
    ButtonAction.LEFT_STICK_CLICK -> "L3"
    ButtonAction.RIGHT_STICK_CLICK -> "R3"
    ButtonAction.DPAD_UP -> "D-pad ↑"
    ButtonAction.DPAD_DOWN -> "D-pad ↓"
    ButtonAction.DPAD_LEFT -> "D-pad ←"
    ButtonAction.DPAD_RIGHT -> "D-pad →"
    ButtonAction.PRO_AIM -> stringResource(R.string.field_pro_aim)
    ButtonAction.UNASSIGNED -> stringResource(R.string.profile_unassigned)
}

@StringRes
private fun StickResponse.label(): Int = when (this) {
    StickResponse.STANDARD -> R.string.response_standard
    StickResponse.PRECISION -> R.string.response_precision
    StickResponse.FAST -> R.string.response_fast
}

@StringRes
private fun LightingEffect.label(): Int = when (this) {
    LightingEffect.STATIC -> R.string.effect_static
    LightingEffect.BREATHING -> R.string.effect_breathing
    LightingEffect.COLOR_CYCLE -> R.string.effect_cycle
    LightingEffect.LINEAR_PULSE -> R.string.effect_pulse
    LightingEffect.DYNAMIC -> R.string.effect_dynamic
}

@StringRes
private fun LightingSpeed.label(): Int = when (this) {
    LightingSpeed.SLOW -> R.string.speed_slow
    LightingSpeed.MEDIUM -> R.string.speed_medium
    LightingSpeed.FAST -> R.string.response_fast
}

@StringRes
private fun AudioPreset.label(): Int = when (this) {
    AudioPreset.SIGNATURE -> R.string.preset_signature
    AudioPreset.BASS -> R.string.preset_bass
    AudioPreset.BASS_AND_TREBLE -> R.string.preset_bass_treble
    AudioPreset.VOICE -> R.string.preset_voice
    AudioPreset.SUPERHUMAN_HEARING -> R.string.preset_superhuman
}

@StringRes
private fun PowerMode.label(): Int = when (this) {
    PowerMode.ECO -> R.string.configuration_power_eco
    PowerMode.BALANCED -> R.string.configuration_power_balanced
    PowerMode.FULL -> R.string.configuration_power_full
    PowerMode.CUSTOM -> R.string.configuration_power_custom
}
