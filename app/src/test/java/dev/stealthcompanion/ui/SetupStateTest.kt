package dev.stealthcompanion.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SetupStateTest {
    @Test
    fun simulatorReachesConnectionCheckWithoutBluetoothOrNotificationAccess() {
        assertEquals(SetupStep.CHECK, SetupStep.WELCOME.next(CompanionMode.SIMULATOR))
        assertEquals(SetupStep.WELCOME, SetupStep.CHECK.previous(CompanionMode.SIMULATOR))
        assertTrue(StealthUiState(isRunning = true, connection = ConnectionState.READY).canSendSetupTest)
    }

    @Test
    fun controllerFlowGuidesPairingBeforePermissionAndConnectionCheck() {
        val mode = CompanionMode.CONTROLLER
        assertEquals(SetupStep.PAIR, SetupStep.WELCOME.next(mode))
        assertEquals(SetupStep.ACCESS, SetupStep.PAIR.next(mode))
        assertEquals(SetupStep.CHECK, SetupStep.ACCESS.next(mode))
        assertEquals(SetupStep.ACCESS, SetupStep.CHECK.previous(mode))
        assertEquals(SetupStep.PAIR, SetupStep.ACCESS.previous(mode))
    }

    @Test
    fun onlyExistingBondedPeersWithMatchingRolesCanStartController() {
        val candidates = listOf(
            ControllerUi("settings", "STEALTH ULTRA APP", ControllerRole.CONFIGURATION),
            ControllerUi("social", "STEALTH ANCS", ControllerRole.SOCIAL),
        )
        val state = StealthUiState(
            mode = CompanionMode.CONTROLLER,
            bluetoothPermission = true,
            devices = candidates,
            selectedDeviceId = "settings",
            selectedSocialDeviceId = "social",
        )
        assertTrue(state.canStartController)
        assertTrue(state.copy(selectedDeviceId = null, notificationsOnly = true).canStartController)
        assertFalse(state.copy(bluetoothPermission = false).canStartController)
        assertFalse(state.copy(devices = emptyList()).canStartController)
        val reversed = state.copy(selectedDeviceId = "social", selectedSocialDeviceId = "settings")
        assertNull(reversed.selectedConfigurationPeer)
        assertNull(reversed.selectedSocialPeer)
        assertFalse(reversed.canStartController)
    }

    @Test
    fun standardSetupTestRequiresReadyRunningTransportOutsideLabAndPause() {
        val state = StealthUiState(
            mode = CompanionMode.CONTROLLER,
            isRunning = true,
            connection = ConnectionState.READY,
        )
        assertTrue(state.canSendSetupTest)
        assertFalse(state.copy(isRunning = false).canSendSetupTest)
        assertFalse(state.copy(connection = ConnectionState.WAITING_FOR_SUBSCRIPTION).canSendSetupTest)
        assertFalse(state.copy(userPaused = true).canSendSetupTest)
        assertFalse(state.copy(probesEnabled = true).canSendSetupTest)
    }
}
