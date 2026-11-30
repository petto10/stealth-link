package dev.stealthcompanion.configuration

/** The independently matched query needed to verify a configuration command. */
sealed interface ControlReadback {
    data object ActiveSlot : ControlReadback
    data object ChargeLed : ControlReadback
    data class ProfileName(val slot: Int) : ControlReadback
}

/**
 * Allowlisted Stealth Ultra settings writes. Slot numbers are one-based at the app boundary.
 * The transport must verify a baseline, check the readback and keep commit/persistence separate.
 */
sealed interface ControlCommand {
    val readback: ControlReadback
    fun bytes(): ByteArray

    data class SelectSlot(val slot: Int) : ControlCommand {
        init {
            require(slot in 1..SLOT_COUNT)
        }

        override val readback: ControlReadback = ControlReadback.ActiveSlot

        override fun bytes(): ByteArray =
            withChecksum(byteArrayOf(0x11, 0xaa.toByte(), (slot - 1).toByte(), 0, 0, 0))
    }

    data class SetChargeLed(val level: Int) : ControlCommand {
        init {
            require(level in 0..MAX_CHARGE_LED_LEVEL)
        }

        override val readback: ControlReadback = ControlReadback.ChargeLed

        override fun bytes(): ByteArray =
            withChecksum(byteArrayOf(0xc3.toByte(), level.toByte(), 0, 0, 0, 0))
    }

    /**
     * The original mobile workflow selected the slot before sending E1. Only use this command
     * with a matching, verified active slot. Accept a blank name to restore an empty baseline.
     */
    data class RenameSlot(val slot: Int, val name: String) : ControlCommand {
        init {
            require(slot in 1..SLOT_COUNT)
            require(isValidProfileName(name))
        }

        override val readback: ControlReadback = ControlReadback.ProfileName(slot)

        override fun bytes(): ByteArray = withChecksum(ByteArray(PROFILE_NAME_FRAME_BYTES).apply {
            this[0] = 0xe1.toByte()
            this[1] = (slot - 1).toByte()
            name.toByteArray(Charsets.UTF_8).copyInto(this, destinationOffset = 2)
        })

        override fun toString(): String = "RenameSlot(slot=$slot)"
    }

    companion object {
        const val SLOT_COUNT = 10
        const val MAX_CHARGE_LED_LEVEL = 10
        // The 16-byte name field reserves a NUL terminator for original readback compatibility.
        const val MAX_PROFILE_NAME_BYTES = 15
        private const val PROFILE_NAME_FRAME_BYTES = 19

        fun isValidProfileName(name: String): Boolean =
            name.length <= MAX_PROFILE_NAME_BYTES &&
                name.none { it.isISOControl() || it == '\u2028' || it == '\u2029' } &&
                Charsets.UTF_8.newEncoder().canEncode(name) &&
                name.toByteArray(Charsets.UTF_8).size <= MAX_PROFILE_NAME_BYTES

        private fun withChecksum(frame: ByteArray): ByteArray {
            var sum = 0
            for (index in 0 until frame.lastIndex) sum += frame[index].toInt() and 0xff
            frame[frame.lastIndex] = sum.toByte()
            return frame
        }
    }
}
