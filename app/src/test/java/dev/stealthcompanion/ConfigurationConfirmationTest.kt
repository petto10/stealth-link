package dev.stealthcompanion

import dev.stealthcompanion.configuration.ConfigurationStep
import dev.stealthcompanion.configuration.ControlCommand
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ConfigurationConfirmationTest {
    private val first = "01:02:03:04:05:06"
    private val second = "02:03:04:05:06:07"
    private val step = ConfigurationStep(ControlCommand.SelectSlot(1), ControlCommand.SelectSlot(2))

    @Test
    fun onlyTheShownConfirmationCanBeConsumedAndItCannotBeReplayed() {
        val confirmations = ConfigurationConfirmation()
        val mutableSteps = mutableListOf(step)
        val old = confirmations.stage(first, mutableSteps)
        val current = confirmations.stage(first, mutableSteps, restoring = true)
        mutableSteps.clear()

        assertNull(confirmations.consume(old.nonce, first))
        val consumed = requireNotNull(confirmations.consume(current.nonce, first))
        assertEquals(listOf(step), consumed.request.steps)
        assertTrue(consumed.restoring)
        assertNull(confirmations.consume(current.nonce, first))
    }

    @Test
    fun changingControllerOrCancelingInvalidatesConfirmation() {
        val confirmations = ConfigurationConfirmation()
        val moved = confirmations.stage(first, listOf(step))
        assertNull(confirmations.consume(moved.nonce, second))
        assertNull(confirmations.consume(moved.nonce, first))

        val canceled = confirmations.stage(first, listOf(step))
        confirmations.clear()
        assertNull(confirmations.consume(canceled.nonce, first))
    }
}
