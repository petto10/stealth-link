package dev.stealthcompanion.configuration

/** Values shown to the user before and after confirmation for a single readback target. */
internal data class ConfigurationStep(val before: ControlCommand, val after: ControlCommand)

internal data class ConfigurationWriteRequest(val expectedAddress: String, val steps: List<ConfigurationStep>)

enum class ConfigurationStepOutcome {
    CONFIRMED,
    CONFLICT,
    REJECTED,
    UNCERTAIN,
    NOT_ATTEMPTED,
}

internal data class ConfigurationStepResult(
    val step: ConfigurationStep,
    val outcome: ConfigurationStepOutcome,
    val observed: ControlCommand? = null,
)

internal enum class ConfigurationWriteFailure {
    INVALID_REQUEST,
    TARGET_CHANGED,
    TRANSPORT_BUSY,
    DISABLED,
    LINK_UNAVAILABLE,
    LINK_INTERRUPTED,
}

internal data class ConfigurationWriteResult(
    val steps: List<ConfigurationStepResult>,
    val failure: ConfigurationWriteFailure? = null,
) {
    companion object {
        fun skipped(steps: List<ConfigurationStep>, failure: ConfigurationWriteFailure) = ConfigurationWriteResult(
            steps.map { ConfigurationStepResult(it, ConfigurationStepOutcome.NOT_ATTEMPTED) },
            failure,
        )
    }
}
