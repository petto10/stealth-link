package dev.stealthcompanion.ble

import dev.stealthcompanion.configuration.ConfigurationStep
import dev.stealthcompanion.configuration.ConfigurationStepOutcome
import dev.stealthcompanion.configuration.ConfigurationStepResult
import dev.stealthcompanion.configuration.ConfigurationWriteFailure
import dev.stealthcompanion.configuration.ConfigurationWriteResult
import dev.stealthcompanion.configuration.ControlCommand
import dev.stealthcompanion.configuration.ControlReadback

/** One acknowledged FF01 operation at a time. A write callback alone never confirms a change. */
internal class SettingsWriteTransaction(
    steps: List<ConfigurationStep>,
    private val send: (Operation) -> Boolean,
    private val queued: (Operation) -> Unit,
    private val verifiedRead: (ControlCommand) -> Unit,
    private val finished: (ConfigurationWriteResult, resetLink: Boolean) -> Unit,
) {
    sealed interface Operation {
        data class Query(val target: ControlReadback) : Operation
        data class Change(val command: ControlCommand) : Operation
    }

    private enum class Stage { PRECHECK, WRITE_GUARD, ACTIVE_WRITE_GUARD, CHANGE, VERIFY }
    private data class Awaited(
        val stage: Stage,
        val operation: Operation,
        var credit: Boolean = false,
        var value: ControlCommand? = null,
    )

    private val results = steps.map { ConfigurationStepResult(it, ConfigurationStepOutcome.NOT_ATTEMPTED) }.toMutableList()
    private var index = 0
    private var started = false
    private var done = false
    private var current: Awaited? = null
    private val step: ConfigurationStep get() = results[index].step
    val queryTarget: ControlReadback? get() = (current?.operation as? Operation.Query)?.target

    fun start() {
        check(!started)
        started = true
        precheckNext()
    }

    fun onCredit(success: Boolean) {
        val exchange = current ?: return
        if (done || exchange.credit) return
        if (!success) {
            endStep(if (exchange.stage.wrote) ConfigurationStepOutcome.UNCERTAIN else ConfigurationStepOutcome.REJECTED)
            return
        }
        if (exchange.stage == Stage.CHANGE) {
            query(Stage.VERIFY, step.after.readback)
        } else {
            exchange.credit = true
            completeRead(exchange)
        }
    }

    fun onRead(value: ControlCommand) {
        val exchange = current ?: return
        if (done || exchange.value != null || value.readback != queryTarget) return
        exchange.value = value
        completeRead(exchange)
    }

    fun timeout() {
        val exchange = current ?: return
        endStep(
            if (exchange.stage.wrote) ConfigurationStepOutcome.UNCERTAIN else ConfigurationStepOutcome.REJECTED,
            failure = ConfigurationWriteFailure.LINK_INTERRUPTED,
            resetLink = true,
        )
    }

    fun disconnect(failure: ConfigurationWriteFailure) {
        if (done) return
        if (current?.stage?.wrote == true) {
            results[index] = ConfigurationStepResult(step, ConfigurationStepOutcome.UNCERTAIN)
        }
        finish(failure)
    }

    private fun precheckNext() {
        if (index == results.size) {
            index = 0
            writeNext()
            return
        }
        query(Stage.PRECHECK, step.before.readback)
    }

    private fun writeNext() {
        if (index == results.size) {
            finish()
            return
        }
        if (results.size == 1) changeOrCheckActive()
        else query(Stage.WRITE_GUARD, step.before.readback)
    }

    private fun changeOrCheckActive() {
        if (step.before == step.after) {
            results[index] = ConfigurationStepResult(step, ConfigurationStepOutcome.CONFIRMED, step.after)
            index++
            writeNext()
            return
        }
        if (step.after is ControlCommand.RenameSlot) query(Stage.ACTIVE_WRITE_GUARD, ControlReadback.ActiveSlot)
        else issue(Stage.CHANGE, Operation.Change(step.after))
    }

    private fun completeRead(exchange: Awaited) {
        val value = exchange.value ?: return
        if (!exchange.credit || current !== exchange) return
        verifiedRead(value)
        when (exchange.stage) {
            Stage.ACTIVE_WRITE_GUARD -> {
                val required = (step.after as ControlCommand.RenameSlot).slot
                if (value != ControlCommand.SelectSlot(required)) endStep(ConfigurationStepOutcome.CONFLICT, value)
                else issue(Stage.CHANGE, Operation.Change(step.after))
            }
            Stage.PRECHECK -> if (value == step.before) {
                index++
                precheckNext()
            } else endStep(ConfigurationStepOutcome.CONFLICT, value)
            Stage.WRITE_GUARD -> if (value == step.before) changeOrCheckActive()
            else endStep(ConfigurationStepOutcome.CONFLICT, value)
            Stage.VERIFY -> if (value == step.after) {
                results[index] = ConfigurationStepResult(step, ConfigurationStepOutcome.CONFIRMED, value)
                index++
                writeNext()
            } else endStep(ConfigurationStepOutcome.UNCERTAIN, value)
            Stage.CHANGE -> error("A change has no read response")
        }
    }

    private fun query(stage: Stage, target: ControlReadback) = issue(stage, Operation.Query(target))

    private fun issue(stage: Stage, operation: Operation) {
        current = Awaited(stage, operation)
        if (send(operation)) {
            queued(operation)
        } else {
            // Refusal to enqueue the mutation is different from failure after Android accepted it.
            val outcome = if (stage == Stage.VERIFY) ConfigurationStepOutcome.UNCERTAIN else ConfigurationStepOutcome.REJECTED
            endStep(outcome)
        }
    }

    private fun endStep(
        outcome: ConfigurationStepOutcome,
        observed: ControlCommand? = null,
        failure: ConfigurationWriteFailure? = null,
        resetLink: Boolean = false,
    ) {
        results[index] = ConfigurationStepResult(step, outcome, observed)
        finish(failure, resetLink)
    }

    private fun finish(failure: ConfigurationWriteFailure? = null, resetLink: Boolean = false) {
        if (done) return
        done = true
        current = null
        finished(ConfigurationWriteResult(results.toList(), failure), resetLink)
    }

    private val Stage.wrote: Boolean get() = this == Stage.CHANGE || this == Stage.VERIFY
}
