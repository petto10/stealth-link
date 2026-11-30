package dev.stealthcompanion.ble

import android.os.Handler
import dev.stealthcompanion.configuration.ControllerDeviceStatus
import dev.stealthcompanion.configuration.ControlCommand
import dev.stealthcompanion.configuration.ControlReadback
import java.util.UUID

/**
 * Allowlisted queries. The only application writes this channel can originate are requests
 * for slot, profile names, system data and the optional power and charging-light readouts.
 */
internal class ReadOnlyGattSettings(
    private val handler: Handler,
    private val publish: (ReadOnlySettings) -> Unit,
    private val diagnose: (BleDiagnosticEvent, Int?) -> Unit,
    private val disconnected: () -> Unit,
) {
    private var writeQuery: ((ByteArray) -> Boolean)? = null
    private var snapshot = ReadOnlySettings()
    private val queue = ArrayDeque<SettingsQuery>()
    private var pending: SettingsQuery? = null
    private var staged: ReadOnlySettings? = null
    private var acknowledged = false
    private var missingResponse = false
    var hasUnansweredQuery = false
        private set
    private val timeout = BleDelayedAction(
        post = { task, delay -> handler.postDelayed(task, delay) },
        remove = handler::removeCallbacks,
    )

    fun onLinkReady(write: (ByteArray) -> Boolean) {
        writeQuery = write
        hasUnansweredQuery = false
    }

    fun onLinkEnded(clear: Boolean = false, retainCompletedSnapshot: Boolean = false) {
        writeQuery = null
        timeout.cancel()
        queue.clear()
        pending = null
        staged = null
        hasUnansweredQuery = false
        if (snapshot.reading) diagnose(BleDiagnosticEvent.SETTINGS_READ_PARTIAL, null)
        snapshot = if (clear) ReadOnlySettings() else snapshot.copy(
            reading = false,
            complete = retainCompletedSnapshot && snapshot.complete && !snapshot.reading,
        )
        publish(snapshot)
    }

    fun refresh() {
        if (writeQuery == null || pending != null) return
        queue.clear()
        missingResponse = false
        queue.addLast(SettingsQuery(SettingsQueryType.ACTIVE_SLOT))
        for (slot in 0 until ReadOnlySettingsCodec.SLOT_COUNT) queue.addLast(SettingsQuery(SettingsQueryType.PROFILE_NAME, slot))
        queue.addLast(SettingsQuery(SettingsQueryType.SYSTEM))
        queue.addLast(SettingsQuery(SettingsQueryType.POWER_MANAGEMENT))
        queue.addLast(SettingsQuery(SettingsQueryType.CHARGE_LED))
        snapshot = ReadOnlySettings(reading = true, deviceStatus = snapshot.deviceStatus)
        publish(snapshot)
        issueNext()
    }

    fun onWrite(status: Int) {
        val query = pending ?: return
        if (status != 0) {
            if (query.type.required) fail(status) else skipOptional()
            return
        }
        acknowledged = true
        continueIfComplete()
    }

    fun onData(frame: ByteArray) {
        val query = pending ?: return
        if (staged != null) return
        staged = ReadOnlySettingsCodec.decode(query, frame, snapshot) ?: return
        continueIfComplete()
    }

    fun updateDeviceStatus(status: ControllerDeviceStatus) {
        if (snapshot.deviceStatus == status) return
        snapshot = snapshot.copy(deviceStatus = status)
        publish(snapshot)
    }

    fun publishControlValue(value: ControlCommand) {
        snapshot = when (value) {
            is ControlCommand.SelectSlot -> snapshot.copy(activeSlot = value.slot)
            is ControlCommand.SetChargeLed -> snapshot.copy(
                chargeLedBrightness = value.level,
                system = snapshot.system?.copy(chargeLedBrightness = value.level),
            )
            is ControlCommand.RenameSlot -> snapshot.copy(profiles = snapshot.profiles + (value.slot to value.name))
        }
        publish(snapshot)
    }

    fun invalidateControlValue(target: ControlReadback) {
        snapshot = when (target) {
            ControlReadback.ActiveSlot -> snapshot.copy(activeSlot = null, complete = false)
            ControlReadback.ChargeLed -> snapshot.copy(chargeLedBrightness = null, complete = false)
            is ControlReadback.ProfileName -> snapshot.copy(profiles = snapshot.profiles - target.slot, complete = false)
        }
        publish(snapshot)
    }

    private fun issueNext() {
        staged = null
        pending = queue.removeFirstOrNull()
        val query = pending
        if (query == null) {
            snapshot = snapshot.copy(reading = false, complete = !missingResponse)
            publish(snapshot)
            diagnose(
                if (missingResponse) BleDiagnosticEvent.SETTINGS_READ_PARTIAL else BleDiagnosticEvent.SETTINGS_READ_COMPLETED,
                null,
            )
            return
        }
        acknowledged = false
        diagnose(BleDiagnosticEvent.SETTINGS_READ_REQUESTED, query.type.ordinal)
        if (writeQuery?.invoke(query.bytes()) != true) {
            if (query.type.required) fail(null) else skipOptional()
            return
        }
        timeout.replace(QUERY_TIMEOUT_MS) {
            if (pending !== query) return@replace
            if (acknowledged) {
                // Each reply is matched by opcode and slot. No late write callback remains.
                hasUnansweredQuery = true
                timeout.cancel()
                if (query.type.required) missingResponse = true
                issueNext()
            } else {
                fail(null)
            }
        }
    }

    private fun skipOptional() {
        timeout.cancel()
        issueNext()
    }

    private fun continueIfComplete() {
        val result = staged ?: return
        if (!acknowledged) return
        timeout.cancel()
        snapshot = result.copy(deviceStatus = snapshot.deviceStatus)
        publish(snapshot)
        issueNext()
    }

    private fun fail(status: Int?) {
        timeout.cancel()
        queue.clear()
        pending = null
        staged = null
        snapshot = snapshot.copy(reading = false, complete = false)
        publish(snapshot)
        diagnose(BleDiagnosticEvent.SETTINGS_READ_PARTIAL, status)
        // A late write callback must not acknowledge a new query on this link.
        disconnected()
    }

    companion object {
        val SERVICE_UUID: UUID = UUID.fromString("0000ff00-0000-1000-8000-00805f9b34fb")
        val CHARACTERISTIC_UUID: UUID = UUID.fromString("0000ff01-0000-1000-8000-00805f9b34fb")
        private const val QUERY_TIMEOUT_MS = 2_500L
    }
}
