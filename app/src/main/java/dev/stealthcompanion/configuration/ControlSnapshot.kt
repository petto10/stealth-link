package dev.stealthcompanion.configuration

import dev.stealthcompanion.ble.ReadOnlySettings

internal fun ReadOnlySettings.withVerifiedControlValue(value: ControlCommand): ReadOnlySettings = when (value) {
    is ControlCommand.SelectSlot -> if (activeSlot == value.slot) this else afterSlotChange(value.slot)
    is ControlCommand.SetChargeLed -> copy(
        chargeLedBrightness = value.level,
        system = system?.copy(chargeLedBrightness = value.level),
    )
    is ControlCommand.RenameSlot -> copy(profiles = profiles + (value.slot to value.name))
}

internal fun ReadOnlySettings.withInvalidatedControlValue(target: ControlReadback): ReadOnlySettings = when (target) {
    ControlReadback.ActiveSlot -> afterSlotChange(null)
    ControlReadback.ChargeLed -> copy(
        chargeLedBrightness = null,
        system = system?.copy(chargeLedBrightness = null),
        complete = false,
    )
    is ControlReadback.ProfileName -> copy(profiles = profiles - target.slot, complete = false)
}

private fun ReadOnlySettings.afterSlotChange(slot: Int?): ReadOnlySettings = copy(
    activeSlot = slot,
    // A slot transition may change the configuration used by display, power and lighting.
    system = null,
    powerManagement = null,
    chargeLedBrightness = null,
    complete = false,
)
