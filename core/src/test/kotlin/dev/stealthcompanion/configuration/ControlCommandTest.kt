package dev.stealthcompanion.configuration

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class ControlCommandTest {
    @Test
    fun selectUsesTheZeroBasedWireIndexAndChecksumForAllTenSlots() {
        for (slot in 1..10) {
            val command = ControlCommand.SelectSlot(slot)
            assertArrayEquals(bytes(0x11, 0xaa, slot - 1, 0, 0, 0xba + slot), command.bytes())
            assertEquals(ControlReadback.ActiveSlot, command.readback)
        }
        assertThrows(IllegalArgumentException::class.java) { ControlCommand.SelectSlot(0) }
        assertThrows(IllegalArgumentException::class.java) { ControlCommand.SelectSlot(11) }
    }

    @Test
    fun chargeLedWriteUsesDocumentedLevelsAndDistinctReadback() {
        for (level in 0..10) {
            val command = ControlCommand.SetChargeLed(level)
            assertArrayEquals(bytes(0xc3, level, 0, 0, 0, 0xc3 + level), command.bytes())
            assertEquals(ControlReadback.ChargeLed, command.readback)
        }
        assertThrows(IllegalArgumentException::class.java) { ControlCommand.SetChargeLed(-1) }
        assertThrows(IllegalArgumentException::class.java) { ControlCommand.SetChargeLed(11) }
    }

    @Test
    fun renameKeepsTheExactUtf8NamePadsWithZerosAndIdentifiesItsReadbackSlot() {
        val name = "Città 🎮"
        val command = ControlCommand.RenameSlot(10, name)
        assertEquals(ControlReadback.ProfileName(10), command.readback)
        assertArrayEquals(
            bytes(0xe1, 0x09, 0x43, 0x69, 0x74, 0x74, 0xc3, 0xa0, 0x20, 0xf0, 0x9f, 0x8e, 0xae, 0, 0, 0, 0, 0, 0xcc),
            command.bytes(),
        )
        assertFalse(command.toString().contains(name))
    }

    @Test
    fun renameReservesNulAndAllowsARevertToAnEmptyName() {
        val full = "é".repeat(7) + "A"
        assertEquals(15, full.toByteArray(Charsets.UTF_8).size)
        assertTrue(ControlCommand.isValidProfileName(full))
        val frame = ControlCommand.RenameSlot(1, full).bytes()
        assertEquals(19, frame.size)
        assertEquals(0, frame[17].toInt())
        assertEquals(full, frame.copyOfRange(2, 17).toString(Charsets.UTF_8))
        assertArrayEquals(
            bytes(0xe1, 2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0xe3),
            ControlCommand.RenameSlot(3, "").bytes(),
        )
    }

    @Test
    fun renameRejectsUnsupportedNamesWithoutSerializingASubstitute() {
        for (invalid in listOf("é".repeat(8), "a".repeat(16), "a\nb", "a\u0000b", "a\u2028b", "a\u2029b", "\uD800")) {
            assertFalse(ControlCommand.isValidProfileName(invalid))
            assertThrows(IllegalArgumentException::class.java) { ControlCommand.RenameSlot(1, invalid) }
        }
        assertThrows(IllegalArgumentException::class.java) { ControlCommand.RenameSlot(0, "Valid") }
        assertThrows(IllegalArgumentException::class.java) { ControlCommand.RenameSlot(11, "Valid") }
    }

    @Test
    fun serializedCommandsDoNotShareMutableBuffers() {
        val command = ControlCommand.SelectSlot(1)
        command.bytes().fill(0)
        assertArrayEquals(bytes(0x11, 0xaa, 0, 0, 0, 0xbb), command.bytes())
    }

    private fun bytes(vararg values: Int): ByteArray = ByteArray(values.size) { values[it].toByte() }
}
