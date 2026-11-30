package dev.stealthcompanion.profiles

import dev.stealthcompanion.ble.ReadOnlySettings

data class ControllerProfileSnapshot(
    val system: SystemSettings? = null,
    val controllerSlots: ControllerSlotSnapshot? = null,
) {
    val hasData: Boolean get() = controllerSlots != null || (system != null && system != SystemSettings())
}

/** Converts only values actually returned by safe read operations, in the local profile's units. */
fun ReadOnlySettings.toControllerProfileSnapshot(): ControllerProfileSnapshot {
    val slot = activeSlot?.takeIf { it in 1..10 }
    val names = profiles.filter { (index, name) -> index in 1..10 && isReadableSlotName(name) }.toSortedMap()
    val slots = if (slot != null || names.isNotEmpty()) ControllerSlotSnapshot(slot, names) else null
    val mode = powerManagement?.powerMode?.takeIf { it in 0..3 } ?: system?.powerMode
    val settings = SystemSettings(
        powerMode = when (mode) {
            0 -> PowerMode.FULL
            1 -> PowerMode.BALANCED
            2 -> PowerMode.ECO
            3 -> PowerMode.CUSTOM
            else -> null
        },
        screenTimeoutMinutes = timeoutMinutes(powerManagement?.screenTimeoutMinutes, system?.screenTimeoutMinutes),
        sleepTimeoutMinutes = timeoutMinutes(powerManagement?.sleepTimeoutMinutes, system?.sleepTimeoutMinutes),
        screenBrightnessPercent = brightnessPercent(powerManagement?.screenBrightness, system?.screenBrightness),
        chargingLedBrightnessPercent = brightnessPercent(chargeLedBrightness, system?.chargeLedBrightness),
        lightingBrightnessPercent = system?.ledBrightnessRaw?.takeIf { it in 0..100 },
    ).takeUnless { it == SystemSettings() }
    return ControllerProfileSnapshot(settings, slots)
}

private fun brightnessPercent(preferred: Int?, fallback: Int?): Int? =
    (preferred?.takeIf { it in 0..10 } ?: fallback?.takeIf { it in 0..10 })?.times(10)

private fun timeoutMinutes(preferred: Int?, fallback: Int?): Int? =
    preferred?.takeIf { it in 0..255 } ?: fallback?.takeIf { it in 0..255 }

enum class ProfileField {
    ACTIVE_SLOT,
    SLOT_NAME,
    POWER_MODE,
    SCREEN_TIMEOUT,
    SLEEP_TIMEOUT,
    SCREEN_BRIGHTNESS,
    CHARGING_LED_BRIGHTNESS,
    LIGHTING_BRIGHTNESS,
}

enum class ProfileFieldGroup { MAPPING, STICKS, AUDIO, VIBRATION, RGB }
enum class ProfileFieldRelation { MATCH, DIFFERENT, LOCAL_ONLY, CONTROLLER_ONLY }

data class ProfileFieldComparison(
    val field: ProfileField,
    val localValue: String?,
    val controllerValue: String?,
    val slot: Int? = null,
) {
    val relationship: ProfileFieldRelation
        get() = when {
            localValue == null -> ProfileFieldRelation.CONTROLLER_ONLY
            controllerValue == null -> ProfileFieldRelation.LOCAL_ONLY
            localValue == controllerValue -> ProfileFieldRelation.MATCH
            else -> ProfileFieldRelation.DIFFERENT
        }
}

data class ProfileComparison(
    val entries: List<ProfileFieldComparison>,
    val unreadableGroups: Set<ProfileFieldGroup>,
)

fun LocalProfile.compareWith(snapshot: ControllerProfileSnapshot): ProfileComparison {
    val desired = settings.system
    val current = snapshot.system
    val entries = buildList {
        compare(ProfileField.POWER_MODE, desired?.powerMode, current?.powerMode)
        compare(ProfileField.SCREEN_TIMEOUT, desired?.screenTimeoutMinutes, current?.screenTimeoutMinutes)
        compare(ProfileField.SLEEP_TIMEOUT, desired?.sleepTimeoutMinutes, current?.sleepTimeoutMinutes)
        compare(ProfileField.SCREEN_BRIGHTNESS, desired?.screenBrightnessPercent, current?.screenBrightnessPercent)
        compare(ProfileField.CHARGING_LED_BRIGHTNESS, desired?.chargingLedBrightnessPercent, current?.chargingLedBrightnessPercent)
        compare(ProfileField.LIGHTING_BRIGHTNESS, desired?.lightingBrightnessPercent, current?.lightingBrightnessPercent)
        compare(ProfileField.ACTIVE_SLOT, controllerSlots?.activeSlot, snapshot.controllerSlots?.activeSlot)
        for (slot in 1..10) {
            compare(ProfileField.SLOT_NAME, controllerSlots?.names?.get(slot), snapshot.controllerSlots?.names?.get(slot), slot)
        }
    }
    val unreadableGroups = buildSet {
        if (settings.mapping != null && settings.mapping != MappingSettings()) add(ProfileFieldGroup.MAPPING)
        if (settings.sticks != null && settings.sticks != StickSettings()) add(ProfileFieldGroup.STICKS)
        if (settings.audio != null && settings.audio != AudioSettings()) add(ProfileFieldGroup.AUDIO)
        if (settings.vibration != null && settings.vibration != VibrationSettings()) add(ProfileFieldGroup.VIBRATION)
        if (settings.rgb != null && settings.rgb != RgbSettings()) add(ProfileFieldGroup.RGB)
    }
    return ProfileComparison(entries, unreadableGroups)
}

private fun MutableList<ProfileFieldComparison>.compare(field: ProfileField, local: Any?, current: Any?, slot: Int? = null) {
    if (local != null || current != null) add(ProfileFieldComparison(field, local?.toString(), current?.toString(), slot))
}
