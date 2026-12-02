package dev.stealthcompanion.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.stealthcompanion.R
import dev.stealthcompanion.profiles.ProfileField
import dev.stealthcompanion.profiles.ProfileFieldComparison
import dev.stealthcompanion.profiles.ProfileFieldGroup
import dev.stealthcompanion.profiles.ProfileFieldRelation

@Composable
internal fun ProfileComparisonDialog(value: ProfileComparisonUi, close: () -> Unit) {
    AlertDialog(
        onDismissRequest = close,
        title = { Text(stringResource(R.string.profile_compare_title, value.profileName)) },
        text = {
            Column(
                Modifier.heightIn(max = 440.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                val comparison = value.comparison
                if (comparison.entries.isEmpty()) BodyNote(R.string.profile_compare_empty)
                comparison.entries.forEach { field ->
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(field.field.label(field.slot), style = MaterialTheme.typography.titleSmall)
                        BodyNote(field.relationship.label())
                        BodyNote(stringResource(R.string.profile_compare_local, field.valueLabel(field.localValue)))
                        BodyNote(stringResource(R.string.profile_compare_device, field.valueLabel(field.controllerValue)))
                    }
                }
                if (comparison.unreadableGroups.isNotEmpty()) {
                    val groups = comparison.unreadableGroups.joinToStringForDisplay()
                    BodyNote(stringResource(R.string.profile_compare_unreadable, groups))
                }
            }
        },
        confirmButton = { TextButton(onClick = close) { Text(stringResource(R.string.action_close)) } },
    )
}

@Composable
internal fun Set<ProfileFieldGroup>.joinToStringForDisplay(): String =
    map {
        stringResource(
            when (it) {
                ProfileFieldGroup.MAPPING -> ConfigurationArea.BUTTONS.title
                ProfileFieldGroup.STICKS -> ConfigurationArea.ANALOG.title
                ProfileFieldGroup.AUDIO -> ConfigurationArea.AUDIO.title
                ProfileFieldGroup.VIBRATION -> ConfigurationArea.VIBRATION.title
                ProfileFieldGroup.RGB -> ConfigurationArea.RGB.title
            },
        )
    }.joinToString(", ")

@Composable
internal fun ProfileField.label(slot: Int? = null): String = when (this) {
    ProfileField.ACTIVE_SLOT -> stringResource(R.string.configuration_active_slot)
    ProfileField.SLOT_NAME -> slot?.let { stringResource(R.string.profile_slot_name, it) }
        ?: stringResource(R.string.profile_name)
    ProfileField.POWER_MODE -> stringResource(R.string.configuration_power_mode)
    ProfileField.SCREEN_TIMEOUT -> stringResource(R.string.configuration_screen_timeout)
    ProfileField.SLEEP_TIMEOUT -> stringResource(R.string.configuration_sleep_timeout)
    ProfileField.SCREEN_BRIGHTNESS -> stringResource(R.string.configuration_display_brightness)
    ProfileField.CHARGING_LED_BRIGHTNESS -> stringResource(R.string.configuration_charge_brightness)
    ProfileField.LIGHTING_BRIGHTNESS -> stringResource(R.string.configuration_led_brightness)
}

@Composable
private fun ProfileFieldComparison.valueLabel(value: String?): String {
    val number = value?.toIntOrNull()
    val formatted = when (field) {
        ProfileField.POWER_MODE -> powerModeLabel(
            when (value) {
                "FULL" -> 0
                "BALANCED" -> 1
                "ECO" -> 2
                "CUSTOM" -> 3
                else -> null
            },
        )
        ProfileField.SCREEN_TIMEOUT, ProfileField.SLEEP_TIMEOUT -> timeoutLabel(number)
        ProfileField.SCREEN_BRIGHTNESS, ProfileField.CHARGING_LED_BRIGHTNESS, ProfileField.LIGHTING_BRIGHTNESS ->
            number?.let { stringResource(R.string.configuration_percent, it) }
        ProfileField.ACTIVE_SLOT, ProfileField.SLOT_NAME -> value
    }
    return previewValue(formatted ?: value)
}

@StringRes
private fun ProfileFieldRelation.label(): Int = when (this) {
    ProfileFieldRelation.MATCH -> R.string.profile_compare_match
    ProfileFieldRelation.DIFFERENT -> R.string.profile_compare_different
    ProfileFieldRelation.LOCAL_ONLY -> R.string.profile_compare_local_only
    ProfileFieldRelation.CONTROLLER_ONLY -> R.string.profile_compare_device_only
}
