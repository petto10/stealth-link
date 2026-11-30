package dev.stealthcompanion.ble

import dev.stealthcompanion.ble.SettingsWriteTransaction.Operation
import dev.stealthcompanion.configuration.ConfigurationStep
import dev.stealthcompanion.configuration.ConfigurationStepOutcome
import dev.stealthcompanion.configuration.ConfigurationWriteFailure
import dev.stealthcompanion.configuration.ConfigurationWriteResult
import dev.stealthcompanion.configuration.ControlCommand
import dev.stealthcompanion.configuration.ControlReadback
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SettingsWriteTransactionTest {
    private val charge = ConfigurationStep(ControlCommand.SetChargeLed(2), ControlCommand.SetChargeLed(5))
    private val select = ConfigurationStep(ControlCommand.SelectSlot(1), ControlCommand.SelectSlot(4))
    private val rename = ConfigurationStep(ControlCommand.RenameSlot(4, "Prima"), ControlCommand.RenameSlot(4, "Dopo"))

    @Test
    fun attCreditWithoutMatchingReadbackDoesNotConfirm() {
        val rig = Rig(charge)
        assertEquals(Operation.Query(ControlReadback.ChargeLed), rig.last)
        rig.read(charge.before)
        assertEquals(Operation.Change(charge.after), rig.last)
        rig.machine.onCredit(true)
        assertEquals(Operation.Query(ControlReadback.ChargeLed), rig.last)
        rig.machine.onCredit(true)
        rig.machine.onRead(ControlCommand.SelectSlot(3))
        assertNull(rig.result)
        rig.machine.onRead(charge.after)
        assertEquals(ConfigurationStepOutcome.CONFIRMED, rig.outcome(0))
        assertEquals(listOf(charge.before, charge.after), rig.observed)
    }

    @Test
    fun everyBaselineIsCheckedBeforeFirstMutation() {
        val rig = Rig(charge, select)
        rig.read(charge.before)
        rig.read(ControlCommand.SelectSlot(8))
        assertEquals(ConfigurationStepOutcome.NOT_ATTEMPTED, rig.outcome(0))
        assertEquals(ConfigurationStepOutcome.CONFLICT, rig.outcome(1))
        assertTrue(rig.operations.all { it is Operation.Query })
    }

    @Test
    fun anInterveningChangeAbortsBeforeMutation() {
        val rig = Rig(charge, select)
        rig.read(charge.before)
        rig.read(select.before)
        rig.read(ControlCommand.SetChargeLed(7))
        assertEquals(ConfigurationStepOutcome.CONFLICT, rig.outcome(0))
        assertEquals(ConfigurationStepOutcome.NOT_ATTEMPTED, rig.outcome(1))
        assertTrue(rig.operations.all { it is Operation.Query })
    }

    @Test
    fun chargeReadbackMismatchIsUncertainAndReportsObservedValue() {
        val rig = Rig(charge)
        rig.read(charge.before)
        rig.machine.onCredit(true)
        rig.read(ControlCommand.SetChargeLed(4))
        assertEquals(ConfigurationStepOutcome.UNCERTAIN, rig.outcome(0))
        assertEquals(ControlCommand.SetChargeLed(4), rig.result!!.steps.single().observed)
    }

    @Test
    fun activeSlotIsCheckedImmediatelyBeforeRename() {
        val rig = Rig(rename)
        rig.read(rename.before)
        assertEquals(Operation.Query(ControlReadback.ActiveSlot), rig.last)
        rig.read(ControlCommand.SelectSlot(1))
        assertEquals(ConfigurationStepOutcome.CONFLICT, rig.outcome(0))
        assertFalse(rig.operations.any { it is Operation.Change })
    }

    @Test
    fun confirmedSelectionCanPrecedeGuardedRenameOnAnInversePlan() {
        val rig = Rig(select, rename)
        rig.read(select.before)
        rig.read(rename.before)
        rig.read(select.before)
        rig.machine.onCredit(true)
        rig.read(select.after)
        rig.read(rename.before)
        rig.read(select.after)
        assertEquals(Operation.Change(rename.after), rig.last)
        rig.machine.onCredit(true)
        rig.read(rename.after)
        assertEquals(ConfigurationStepOutcome.CONFIRMED, rig.outcome(0))
        assertEquals(ConfigurationStepOutcome.CONFIRMED, rig.outcome(1))
    }

    @Test
    fun disconnectKeepsConfirmedStepsAndMarksOnlyInFlightWriteUncertain() {
        val rig = Rig(charge, select, rename)
        rig.read(charge.before)
        rig.read(select.before)
        rig.read(rename.before)
        rig.read(charge.before)
        rig.machine.onCredit(true)
        rig.read(charge.after)
        rig.read(select.before)
        assertEquals(Operation.Change(select.after), rig.last)
        rig.machine.disconnect(ConfigurationWriteFailure.LINK_INTERRUPTED)
        rig.machine.onCredit(true)
        rig.machine.onRead(select.after)
        assertEquals(
            listOf(ConfigurationStepOutcome.CONFIRMED, ConfigurationStepOutcome.UNCERTAIN, ConfigurationStepOutcome.NOT_ATTEMPTED),
            rig.result!!.steps.map { it.outcome },
        )
        assertEquals(Operation.Change(select.after), rig.last)
    }

    @Test
    fun initialAndroidRejectionDiffersFromMutationTimeout() {
        val refused = Rig(charge, accept = { it !is Operation.Change })
        refused.read(charge.before)
        assertEquals(ConfigurationStepOutcome.REJECTED, refused.outcome(0))
        assertFalse(refused.reset)

        val timed = Rig(charge)
        timed.read(charge.before)
        timed.machine.timeout()
        assertEquals(ConfigurationStepOutcome.UNCERTAIN, timed.outcome(0))
        assertTrue(timed.reset)
    }

    private class Rig(
        vararg steps: ConfigurationStep,
        accept: (Operation) -> Boolean = { true },
    ) {
        val operations = mutableListOf<Operation>()
        val observed = mutableListOf<ControlCommand>()
        var result: ConfigurationWriteResult? = null
        var reset = false
        val machine = SettingsWriteTransaction(
            steps.toList(),
            send = { operations += it; accept(it) },
            queued = {},
            verifiedRead = { observed += it },
            finished = { result, resetLink -> this.result = result; reset = resetLink },
        ).also { it.start() }

        val last: Operation get() = operations.last()

        fun read(value: ControlCommand) {
            machine.onRead(value)
            machine.onCredit(true)
        }

        fun outcome(index: Int): ConfigurationStepOutcome? = result?.steps?.get(index)?.outcome
    }
}
