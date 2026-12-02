package dev.stealthcompanion.profiles

import dev.stealthcompanion.ble.ReadOnlySettings
import dev.stealthcompanion.configuration.ConfigurationStep
import dev.stealthcompanion.configuration.ControlCommand

enum class ProfileTransferBlockReason {
    READBACK_MISSING,
    VALUE_NOT_REPRESENTABLE,
    BASELINE_NOT_RESTORABLE,
    SLOT_NOT_ACTIVE,
    LOCAL_ONLY,
}

data class ProfileTransferBlock(
    val field: ProfileField,
    val reason: ProfileTransferBlockReason,
    val slot: Int? = null,
)

internal data class ProfileTransferPlan(
    val steps: List<ConfigurationStep>,
    val blocked: List<ProfileTransferBlock>,
    val localOnlyGroups: Set<ProfileFieldGroup> = emptySet(),
)

internal val LocalProfile.hasControllerTransferCandidates: Boolean
    get() = controllerSlots?.activeSlot != null ||
        controllerSlots?.names?.values?.any { ControlCommand.isValidProfileName(it) } == true ||
        settings.system?.chargingLedBrightnessPercent.toChargeLevel() != null

/** Prepare only operations for which an exact baseline and an independent readback are available. */
internal fun LocalProfile.planControllerTransfer(current: ReadOnlySettings): ProfileTransferPlan {
    val steps = mutableListOf<ConfigurationStep>()
    val blocked = mutableListOf<ProfileTransferBlock>()
    val activeSlot = current.activeSlot?.takeIf { it in 1..ControlCommand.SLOT_COUNT }

    for ((slot, desiredName) in controllerSlots?.names.orEmpty().toSortedMap()) {
        val previousName = current.profiles[slot]
        if (previousName == desiredName) continue
        val reason = when {
            !ControlCommand.isValidProfileName(desiredName) -> ProfileTransferBlockReason.VALUE_NOT_REPRESENTABLE
            activeSlot == null -> ProfileTransferBlockReason.READBACK_MISSING
            slot != activeSlot -> ProfileTransferBlockReason.SLOT_NOT_ACTIVE
            previousName == null -> ProfileTransferBlockReason.READBACK_MISSING
            !ControlCommand.isValidProfileName(previousName) -> ProfileTransferBlockReason.BASELINE_NOT_RESTORABLE
            else -> null
        }
        if (reason != null) {
            blocked.add(ProfileTransferBlock(ProfileField.SLOT_NAME, reason, slot))
        } else {
            val before = ControlCommand.RenameSlot(slot, requireNotNull(previousName))
            steps.add(ConfigurationStep(before, ControlCommand.RenameSlot(slot, desiredName)))
        }
    }

    val desiredPercent = settings.system?.chargingLedBrightnessPercent
    if (desiredPercent != null) {
        val desired = desiredPercent.toChargeLevel()
        val previous = current.chargeLedBrightness?.takeIf { it in 0..ControlCommand.MAX_CHARGE_LED_LEVEL }
        when {
            desired == null -> blocked.add(ProfileTransferBlock(ProfileField.CHARGING_LED_BRIGHTNESS,
                ProfileTransferBlockReason.VALUE_NOT_REPRESENTABLE))
            previous == null -> blocked.add(ProfileTransferBlock(ProfileField.CHARGING_LED_BRIGHTNESS,
                ProfileTransferBlockReason.READBACK_MISSING))
            previous != desired -> steps.add(ConfigurationStep(ControlCommand.SetChargeLed(previous),
                ControlCommand.SetChargeLed(desired)))
        }
    }

    val desiredSlot = controllerSlots?.activeSlot
    if (desiredSlot != null) {
        when {
            activeSlot == null -> blocked.add(ProfileTransferBlock(ProfileField.ACTIVE_SLOT, ProfileTransferBlockReason.READBACK_MISSING))
            activeSlot != desiredSlot -> steps.add(ConfigurationStep(ControlCommand.SelectSlot(activeSlot),
                ControlCommand.SelectSlot(desiredSlot)))
        }
    }
    settings.system?.let { system ->
        listOf(
            ProfileField.POWER_MODE to system.powerMode,
            ProfileField.SCREEN_TIMEOUT to system.screenTimeoutMinutes,
            ProfileField.SLEEP_TIMEOUT to system.sleepTimeoutMinutes,
            ProfileField.SCREEN_BRIGHTNESS to system.screenBrightnessPercent,
            ProfileField.LIGHTING_BRIGHTNESS to system.lightingBrightnessPercent,
        ).forEach { (field, value) ->
            if (value != null) blocked.add(ProfileTransferBlock(field, ProfileTransferBlockReason.LOCAL_ONLY))
        }
    }
    return ProfileTransferPlan(steps, blocked, settings.localConfigurationGroups())
}

private fun Int?.toChargeLevel(): Int? = this?.takeIf { it in 0..100 && it % 10 == 0 }?.div(10)
