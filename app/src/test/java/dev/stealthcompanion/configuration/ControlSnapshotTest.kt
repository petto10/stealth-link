package dev.stealthcompanion.configuration

import dev.stealthcompanion.ble.ReadOnlySettings
import dev.stealthcompanion.ble.ReadOnlySystem
import dev.stealthcompanion.profiles.toControllerProfileSnapshot
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ControlSnapshotTest {
    private val baseline = ReadOnlySettings(
        activeSlot = 1,
        profiles = mapOf(1 to "One", 2 to "Two"),
        system = ReadOnlySystem(3, 5, 6, 2, 4, 3),
        complete = true,
        powerManagement = PowerManagementRead(3, 2, 5, 4),
        chargeLedBrightness = 3,
        deviceStatus = ControllerDeviceStatus(batteryPercent = 85),
    )

    @Test
    fun uncertainChargeRemovesBothReadSourcesFromBackup() {
        val unknown = baseline.withInvalidatedControlValue(ControlReadback.ChargeLed)
        assertNull(unknown.chargeLedBrightness)
        assertNull(unknown.system?.chargeLedBrightness)
        assertNull(unknown.toControllerProfileSnapshot().system?.chargingLedBrightnessPercent)
        assertEquals(60, unknown.toControllerProfileSnapshot().system?.lightingBrightnessPercent)
        assertFalse(unknown.complete)

        val verified = unknown.withVerifiedControlValue(ControlCommand.SetChargeLed(8))
        assertEquals(8, verified.chargeLedBrightness)
        assertEquals(8, verified.system?.chargeLedBrightness)
        assertEquals(80, verified.toControllerProfileSnapshot().system?.chargingLedBrightnessPercent)
        assertFalse(verified.complete)
    }

    @Test
    fun changedAndUnknownSlotsRequireFreshSettingsWithoutLosingNamesOrStatus() {
        val same = baseline.withVerifiedControlValue(ControlCommand.SelectSlot(1))
        assertEquals(baseline, same)
        assertTrue(same.complete)
        val changed = baseline.withVerifiedControlValue(ControlCommand.SelectSlot(2))
        assertEquals(2, changed.activeSlot)
        assertEquals(baseline.profiles, changed.profiles)
        assertEquals(baseline.deviceStatus, changed.deviceStatus)
        assertNull(changed.system)
        assertNull(changed.powerManagement)
        assertNull(changed.chargeLedBrightness)
        assertFalse(changed.complete)
        val unknown = baseline.withInvalidatedControlValue(ControlReadback.ActiveSlot)
        assertEquals(changed.copy(activeSlot = null), unknown)
    }
}
