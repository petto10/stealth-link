package dev.stealthcompanion

import dev.stealthcompanion.configuration.ConfigurationStep
import dev.stealthcompanion.configuration.ConfigurationWriteRequest

/** A preview is bound to a controller and consumed by one explicit confirmation. */
internal class ConfigurationConfirmation {
    data class Draft(val nonce: Long, val request: ConfigurationWriteRequest, val restoring: Boolean)

    private var sequence = 0L
    private var draft: Draft? = null

    fun stage(address: String, steps: List<ConfigurationStep>, restoring: Boolean = false): Draft =
        Draft(++sequence, ConfigurationWriteRequest(address, steps.toList()), restoring).also { draft = it }

    fun consume(nonce: Long, currentAddress: String?): Draft? {
        val staged = draft?.takeIf { it.nonce == nonce } ?: return null
        draft = null
        return staged.takeIf { it.request.expectedAddress == currentAddress }
    }

    fun clear() { draft = null }
}
