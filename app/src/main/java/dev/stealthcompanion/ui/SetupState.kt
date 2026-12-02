package dev.stealthcompanion.ui

internal enum class SetupStep {
    WELCOME, PAIR, ACCESS, CHECK;

    fun next(mode: CompanionMode): SetupStep = when (this) {
        WELCOME -> if (mode == CompanionMode.CONTROLLER) PAIR else CHECK
        PAIR -> ACCESS
        ACCESS, CHECK -> CHECK
    }

    fun previous(mode: CompanionMode): SetupStep = when (this) {
        WELCOME, PAIR -> WELCOME
        ACCESS -> PAIR
        CHECK -> if (mode == CompanionMode.CONTROLLER) ACCESS else WELCOME
    }
}

internal val StealthUiState.selectedConfigurationPeer: String?
    get() = selectedDeviceId?.takeIf { id ->
        devices.any { it.id == id && it.role != ControllerRole.SOCIAL }
    }

internal val StealthUiState.selectedSocialPeer: String?
    get() = selectedSocialDeviceId?.takeIf { id ->
        devices.any { it.id == id && it.role != ControllerRole.CONFIGURATION }
    }

internal val StealthUiState.canStartController: Boolean
    get() = mode == CompanionMode.CONTROLLER && bluetoothPermission &&
        (selectedConfigurationPeer != null || selectedSocialPeer != null)

internal val StealthUiState.canSendSetupTest: Boolean
    get() = isRunning && connection == ConnectionState.READY && !userPaused && !probesEnabled
