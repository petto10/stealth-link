package dev.stealthcompanion.profiles

import dev.stealthcompanion.ble.ReadOnlySettings
import dev.stealthcompanion.ble.ReadOnlySystem
import dev.stealthcompanion.configuration.ConfigurationStep
import dev.stealthcompanion.configuration.ControlCommand
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ProfileTransferPlanTest {
    @Test
    fun restoreRenamesWhileTheBaselineSlotIsActiveAndSelectsTheNextSlotLast() {
        val local = profile(settings = ProfileSettings(system = SystemSettings(chargingLedBrightnessPercent = 70)),
            slots = ControllerSlotSnapshot(2, mapOf(1 to "Nuovo", 2 to "Altra")))
        val current = ReadOnlySettings(activeSlot = 1, profiles = mapOf(1 to "", 2 to "Vecchio"), chargeLedBrightness = 4)
        val plan = local.planControllerTransfer(current)
        assertEquals(listOf(
            ConfigurationStep(ControlCommand.RenameSlot(1, ""), ControlCommand.RenameSlot(1, "Nuovo")),
            ConfigurationStep(ControlCommand.SetChargeLed(4), ControlCommand.SetChargeLed(7)),
            ConfigurationStep(ControlCommand.SelectSlot(1), ControlCommand.SelectSlot(2)),
        ), plan.steps)
        assertEquals(listOf(ProfileTransferBlock(ProfileField.SLOT_NAME, ProfileTransferBlockReason.SLOT_NOT_ACTIVE, 2)),
            plan.blocked)
    }

    @Test
    fun unrepresentableNameAndMissingIndependentLedReadbackStayLocal() {
        val local = profile(settings = ProfileSettings(system = SystemSettings(chargingLedBrightnessPercent = 50)),
            slots = ControllerSlotSnapshot(names = mapOf(1 to "New")))
        val current = ReadOnlySettings(activeSlot = 1, profiles = mapOf(1 to "1234567890123456"),
            system = ReadOnlySystem(1, 2, 3, 4, 5, 6))
        val plan = local.planControllerTransfer(current)
        assertTrue(local.hasControllerTransferCandidates)
        assertTrue(plan.steps.isEmpty())
        assertEquals(listOf(
            ProfileTransferBlock(ProfileField.SLOT_NAME, ProfileTransferBlockReason.BASELINE_NOT_RESTORABLE, 1),
            ProfileTransferBlock(ProfileField.CHARGING_LED_BRIGHTNESS, ProfileTransferBlockReason.READBACK_MISSING),
        ), plan.blocked)
    }

    @Test
    fun editsWithinAProfileStayLocalWhenTheyHaveNoExactControllerRepresentation() {
        val local = profile(settings = ProfileSettings(
            mapping = MappingSettings(p1 = ButtonAction.A),
            system = SystemSettings(chargingLedBrightnessPercent = 55),
        ), slots = ControllerSlotSnapshot(names = mapOf(1 to "1234567890123456")))
        val plan = local.planControllerTransfer(ReadOnlySettings(activeSlot = 1, profiles = mapOf(1 to "Previous")))
        assertFalse(local.hasControllerTransferCandidates)
        assertTrue(plan.steps.isEmpty())
        assertEquals(setOf(ProfileField.SLOT_NAME, ProfileField.CHARGING_LED_BRIGHTNESS), plan.blocked.map { it.field }.toSet())
        assertTrue(plan.blocked.all { it.reason == ProfileTransferBlockReason.VALUE_NOT_REPRESENTABLE })
        assertEquals(setOf(ProfileFieldGroup.MAPPING), plan.localOnlyGroups)
    }

    @Test
    fun equalConfiguredValuesNeedNoCommand() {
        val local = profile(settings = ProfileSettings(system = SystemSettings(chargingLedBrightnessPercent = 70)),
            slots = ControllerSlotSnapshot(2, mapOf(1 to "One", 2 to "Two")))
        val current = ReadOnlySettings(activeSlot = 2, profiles = mapOf(1 to "One", 2 to "Two"), chargeLedBrightness = 7)
        assertEquals(ProfileTransferPlan(emptyList(), emptyList()), local.planControllerTransfer(current))
    }

    private fun profile(settings: ProfileSettings, slots: ControllerSlotSnapshot): LocalProfile =
        LocalProfile("5dbb6de8-9d6c-4321-9535-c4d7e58e164a", "Local profile", settings, slots)
}
