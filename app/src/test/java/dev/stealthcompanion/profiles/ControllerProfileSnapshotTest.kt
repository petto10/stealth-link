package dev.stealthcompanion.profiles

import dev.stealthcompanion.ble.ReadOnlySettings
import dev.stealthcompanion.ble.ReadOnlySystem
import dev.stealthcompanion.configuration.ControllerDeviceStatus
import dev.stealthcompanion.configuration.PowerManagementRead
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.UUID

class ControllerProfileSnapshotTest {
    @Test
    fun capturesOnlyReadableFieldsAndKeepsExactSystemRgbBrightness() {
        val readout = ReadOnlySettings(
            activeSlot = 1,
            profiles = mapOf(1 to "", 10 to "Caffè 🎮", 11 to "Invalid slot", 2 to "Invalid\nname"),
            system = ReadOnlySystem(1, 7, 4, 5, 9, 2, ledBrightnessRaw = 47),
            powerManagement = PowerManagementRead(0, 8, 6, 15),
            chargeLedBrightness = 3,
            deviceStatus = ControllerDeviceStatus(firmwareRevision = "1.2", batteryPercent = 55),
        ).toControllerProfileSnapshot()
        assertTrue(readout.hasData)
        assertEquals(ControllerSlotSnapshot(1, mapOf(1 to "", 10 to "Caffè 🎮")), readout.controllerSlots)
        assertEquals(SystemSettings(PowerMode.FULL, 8, 15, 60, 30, 47), readout.system)
    }

    @Test
    fun invalidValuesFallBackOnlyToEvidenceAndBatteryAloneIsNotAConfiguration() {
        val status = ReadOnlySettings(deviceStatus = ControllerDeviceStatus(batteryPercent = 70, firmwareRevision = "Revision"))
        assertFalse(status.toControllerProfileSnapshot().hasData)
        val readout = ReadOnlySettings(
            activeSlot = 0,
            profiles = mapOf(3 to "🎮🎮🎮🎮🎮"),
            system = ReadOnlySystem(2, 8, 21, -1, 255, 0),
            powerManagement = PowerManagementRead(4, -1, 11, 256),
            chargeLedBrightness = 100,
        ).toControllerProfileSnapshot()
        assertNull(readout.controllerSlots)
        assertEquals(SystemSettings(powerMode = PowerMode.ECO, sleepTimeoutMinutes = 255,
            screenBrightnessPercent = 80, chargingLedBrightnessPercent = 0), readout.system)
    }

    @Test
    fun comparisonDistinguishesMissingValuesAndKeepsUnnamedSlotsObservable() {
        val profile = LocalProfile(
            UUID.randomUUID().toString(),
            "Local",
            ProfileSettings(mapping = MappingSettings(p1 = ButtonAction.A),
                system = SystemSettings(powerMode = PowerMode.CUSTOM, chargingLedBrightnessPercent = 60,
                    lightingBrightnessPercent = 20)),
            ControllerSlotSnapshot(2, mapOf(1 to "", 2 to "Original")),
        )
        val comparison = profile.compareWith(ControllerProfileSnapshot(
            system = SystemSettings(powerMode = PowerMode.CUSTOM, screenBrightnessPercent = 50,
                chargingLedBrightnessPercent = 40),
            controllerSlots = ControllerSlotSnapshot(3, mapOf(1 to "", 3 to "Another")),
        ))
        val fields = comparison.entries.filter { it.slot == null }.associate { it.field to it.relationship }
        assertEquals(ProfileFieldRelation.MATCH, fields[ProfileField.POWER_MODE])
        assertEquals(ProfileFieldRelation.DIFFERENT, fields[ProfileField.CHARGING_LED_BRIGHTNESS])
        assertEquals(ProfileFieldRelation.LOCAL_ONLY, fields[ProfileField.LIGHTING_BRIGHTNESS])
        assertEquals(ProfileFieldRelation.CONTROLLER_ONLY, fields[ProfileField.SCREEN_BRIGHTNESS])
        assertEquals(ProfileFieldRelation.DIFFERENT, fields[ProfileField.ACTIVE_SLOT])
        val slots = comparison.entries.filter { it.slot != null }.associateBy { it.slot }
        assertEquals("", slots.getValue(1).controllerValue)
        assertEquals(ProfileFieldRelation.MATCH, slots.getValue(1).relationship)
        assertEquals(ProfileFieldRelation.LOCAL_ONLY, slots.getValue(2).relationship)
        assertEquals(ProfileFieldRelation.CONTROLLER_ONLY, slots.getValue(3).relationship)
        assertEquals(setOf(ProfileFieldGroup.MAPPING), comparison.unreadableGroups)
    }
}
