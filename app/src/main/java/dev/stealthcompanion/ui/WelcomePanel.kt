package dev.stealthcompanion.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.stealthcompanion.R

@Composable
internal fun WelcomePanel(
    state: StealthUiState,
    onAction: (UiAction) -> Unit,
    onOpenHome: () -> Unit,
    recover: Boolean = false,
) {
    var step by rememberSaveable(recover) {
        mutableStateOf(
            if (!recover) SetupStep.WELCOME
            else if (state.canStartController) SetupStep.CHECK else SetupStep.PAIR,
        )
    }
    val finish = {
        onAction(UiAction.FinishWelcome)
        onOpenHome()
    }
    val title = when (step) {
        SetupStep.WELCOME -> R.string.guide_welcome
        SetupStep.PAIR -> R.string.guide_pair
        SetupStep.ACCESS -> R.string.guide_access
        SetupStep.CHECK -> if (recover) R.string.guide_recover else R.string.guide_check
    }
    val introduction = when (step) {
        SetupStep.WELCOME -> R.string.guide_intro
        SetupStep.PAIR -> R.string.guide_pair_note
        SetupStep.ACCESS -> R.string.guide_access_note
        SetupStep.CHECK -> if (recover) R.string.guide_recover_note else R.string.guide_check_note
    }
    key(step) {
        Page(title, introduction) {
            val simulated = state.mode == CompanionMode.SIMULATOR && !recover
            if (!recover && step != SetupStep.WELCOME) {
                LinearProgressIndicator(
                    progress = { if (simulated) 1f else step.ordinal / SetupStep.CHECK.ordinal.toFloat() },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            when (step) {
                SetupStep.WELCOME -> Panel {
                    Button(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            onAction(UiAction.SetMode(CompanionMode.CONTROLLER))
                            step = step.next(CompanionMode.CONTROLLER)
                        },
                    ) { Text(stringResource(R.string.guide_choose_controller)) }
                    OutlinedButton(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            onAction(UiAction.SetMode(CompanionMode.SIMULATOR))
                            step = step.next(CompanionMode.SIMULATOR)
                        },
                    ) { Text(stringResource(R.string.guide_choose_simulator)) }
                    BodyNote(R.string.guide_simulator_note)
                }
                SetupStep.PAIR -> PairingChoices(state, onAction)
                SetupStep.ACCESS -> NotificationAccessChoices(state, onAction)
                SetupStep.CHECK -> ConnectionCheck(state, onAction, recover)
            }
            if (step != SetupStep.WELCOME) {
                Button(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        if (step == SetupStep.CHECK) finish()
                        else step = step.next(CompanionMode.CONTROLLER)
                    },
                ) {
                    Text(stringResource(if (step == SetupStep.CHECK) R.string.guide_finish else R.string.guide_next))
                }
                TextButton(onClick = { step = step.previous(state.mode) }) {
                    Text(stringResource(R.string.guide_back))
                }
            }
            if (step != SetupStep.CHECK) {
                TextButton(onClick = finish) { Text(stringResource(R.string.guide_skip)) }
            }
        }
    }
}

@Composable
private fun PairingChoices(state: StealthUiState, onAction: (UiAction) -> Unit) {
    Panel {
        SectionTitle(R.string.permission_bluetooth)
        if (state.bluetoothPermission) {
            BodyNote(R.string.permission_granted)
        } else {
            BodyNote(R.string.guide_bluetooth_permission)
            Button(onClick = { onAction(UiAction.RequestBluetooth) }) {
                Text(stringResource(R.string.action_allow))
            }
        }
        OutlinedButton(onClick = { onAction(UiAction.OpenBluetoothSettings) }) {
            Text(stringResource(R.string.guide_bluetooth_settings))
        }
    }
    if (!state.bluetoothPermission) return
    Panel {
        SectionTitle(R.string.controllers_title)
        if (state.devices.isEmpty()) BodyNote(R.string.guide_no_controller)
        val settingsDevices = state.devices.filter { it.role != ControllerRole.SOCIAL }
        val socialDevices = state.devices.filter { it.role != ControllerRole.CONFIGURATION }
        settingsDevices.forEach { device ->
            ChoiceRow(device.name, device.id == state.selectedConfigurationPeer) {
                if (device.id != state.selectedConfigurationPeer) onAction(UiAction.SelectDevice(device.id))
            }
        }
        if (socialDevices.isNotEmpty()) {
            SectionTitle(R.string.controllers_social_title)
            BodyNote(R.string.controllers_social_note)
            if (state.selectedConfigurationPeer != null) {
                ChoiceRow(stringResource(R.string.controllers_same), state.selectedSocialDeviceId == null) {
                    if (state.selectedSocialDeviceId != null) onAction(UiAction.SelectSocialDevice(null))
                }
            }
            socialDevices.forEach { device ->
                ChoiceRow(device.name, device.id == state.selectedSocialPeer) {
                    if (device.id != state.selectedSocialPeer) onAction(UiAction.SelectSocialDevice(device.id))
                }
            }
        }
        TextButton(onClick = { onAction(UiAction.RefreshDevices) }) {
            Text(stringResource(R.string.controllers_refresh))
        }
    }
}

@Composable
private fun NotificationAccessChoices(state: StealthUiState, onAction: (UiAction) -> Unit) {
    Panel {
        SectionTitle(R.string.permission_notifications)
        if (state.notificationAccess) {
            BodyNote(R.string.permission_granted)
        } else {
            Button(onClick = { onAction(UiAction.OpenNotificationAccess) }) {
                Text(stringResource(R.string.guide_notification_settings))
            }
            BodyNote(R.string.guide_notification_help)
        }
    }
    Panel {
        SwitchRow(
            R.string.mode_notification_only,
            state.notificationsOnly,
            { onAction(UiAction.SetNotificationsOnly(it)) },
            R.string.guide_only_note,
        )
    }
}

@Composable
private fun ConnectionCheck(state: StealthUiState, onAction: (UiAction) -> Unit, recover: Boolean) {
    val status = when {
        state.userPaused -> R.string.status_paused
        state.connection == ConnectionState.READY && state.mode == CompanionMode.SIMULATOR -> R.string.status_simulator
        state.connection == ConnectionState.READY -> R.string.status_ready
        state.connection == ConnectionState.CONNECTING -> R.string.status_connecting
        state.connection == ConnectionState.WAITING_FOR_SUBSCRIPTION -> R.string.status_waiting
        state.connection == ConnectionState.RETRYING -> R.string.status_retrying
        state.connection == ConnectionState.UNAVAILABLE -> R.string.status_unavailable
        else -> R.string.status_idle
    }
    Panel {
        SectionTitle(status)
        if (state.mode == CompanionMode.CONTROLLER) {
            if (!state.canStartController) BodyNote(R.string.guide_select_before_connect)
            if (state.connection == ConnectionState.WAITING_FOR_SUBSCRIPTION) BodyNote(R.string.guide_wait_social)
            if (recover || state.isRunning) {
                OutlinedButton(
                    enabled = state.canStartController,
                    onClick = { onAction(UiAction.RecoverConnection) },
                ) { Text(stringResource(R.string.action_recover)) }
            } else {
                Button(
                    enabled = state.canStartController,
                    onClick = { onAction(UiAction.StartCompanion) },
                ) { Text(stringResource(R.string.action_connect)) }
            }
        } else if (!state.isRunning) {
            Button(onClick = { onAction(UiAction.StartCompanion) }) { Text(stringResource(R.string.action_connect)) }
        }
        if (state.userPaused) {
            TextButton(onClick = { onAction(UiAction.SetPaused(false)) }) {
                Text(stringResource(R.string.guide_resume))
            }
        }
        if (state.probesEnabled) BodyNote(R.string.guide_disable_lab)
    }
    Panel {
        SectionTitle(R.string.guide_test)
        BodyNote(if (state.mode == CompanionMode.SIMULATOR) R.string.guide_test_simulator else R.string.guide_test_controller)
        val title = stringResource(R.string.guide_test_title)
        val body = stringResource(R.string.guide_test_body)
        OutlinedButton(enabled = state.canSendSetupTest, onClick = { onAction(UiAction.SendSynthetic(title, body)) }) {
            Text(stringResource(R.string.guide_send_test))
        }
        if (state.mode == CompanionMode.SIMULATOR) state.preview?.let {
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(it.title, style = MaterialTheme.typography.titleSmall)
                BodyNote(it.body)
            }
        }
    }
}
