package dev.stealthcompanion.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.stealthcompanion.R
import java.nio.charset.StandardCharsets

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun ProfilesPanel(state: StealthUiState, onAction: (UiAction) -> Unit) {
    var adding by remember { mutableStateOf(false) }
    var renaming by remember { mutableStateOf<ProfileUi?>(null) }
    var deleting by remember { mutableStateOf<ProfileUi?>(null) }
    var duplicating by remember { mutableStateOf<ProfileUi?>(null) }
    var editing by remember { mutableStateOf<ProfileUi?>(null) }
    var capturing by remember { mutableStateOf(false) }
    BackHandler(enabled = editing != null) { editing = null }
    editing?.let { profile ->
        LocalProfileEditor(profile, onDismiss = { editing = null }) { draft ->
            onAction(UiAction.UpdateProfileSettings(profile.id, draft))
            editing = null
        }
        return
    }
    Page(R.string.profile_title, R.string.profile_intro) {
        Panel {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.weight(1f)) { SectionTitle(R.string.profile_local) }
                TextButton(onClick = { adding = true }) { Text(stringResource(R.string.profile_create)) }
            }
            if (state.profiles.local.isEmpty()) {
                BodyNote(R.string.profile_local_empty)
            } else {
                BodyNote(R.string.profile_local_selection_note)
                state.profiles.local.forEach { profile ->
                    key(profile.id) {
                        ChoiceRow(profile.name, profile.id == state.profiles.selectedLocalProfileId) {
                            onAction(UiAction.SelectLocalProfile(profile.id))
                        }
                        if (profile.hasCapturedSlots) BodyNote(R.string.profile_contains_controller_slots)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            TextButton(onClick = { editing = profile }) {
                                Text(stringResource(R.string.profile_edit_values))
                            }
                            TextButton(onClick = { renaming = profile }) {
                                Text(stringResource(R.string.profile_rename))
                            }
                            TextButton(onClick = { duplicating = profile }) {
                                Text(stringResource(R.string.profile_duplicate))
                            }
                            TextButton(onClick = { onAction(UiAction.CompareLocalProfile(profile.id)) }) {
                                Text(stringResource(R.string.profile_compare))
                            }
                            if (profile.transferable) {
                                TextButton(onClick = { onAction(UiAction.PreviewProfileTransfer(profile.id)) }) {
                                    Text(stringResource(R.string.profile_prepare_transfer))
                                }
                            }
                            TextButton(onClick = { deleting = profile }) {
                                Text(stringResource(R.string.action_remove))
                            }
                        }
                    }
                }
                if (state.profiles.selectedLocalProfileId != null) {
                    TextButton(onClick = { onAction(UiAction.SelectLocalProfile(null)) }) {
                        Text(stringResource(R.string.profile_clear_selection))
                    }
                }
            }
            HorizontalDivider()
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { onAction(UiAction.ImportProfiles) }) {
                    Text(stringResource(R.string.profile_import))
                }
                OutlinedButton(onClick = { onAction(UiAction.ExportProfiles) }) {
                    Text(stringResource(R.string.profile_export))
                }
            }
        }
        ControllerSlots(state, onAction, onCapture = { capturing = true })
        WriteResultPanel(state.writeOutcome, onAction)
    }
    if (adding) {
        ProfileNameDialog(
            title = stringResource(R.string.profile_create),
            initialName = stringResource(R.string.profile_new_default),
            onDismiss = { adding = false },
            onSave = { name ->
                onAction(UiAction.AddProfile(name))
                adding = false
            },
        )
    }
    renaming?.let { profile ->
        key(profile.id) {
            ProfileNameDialog(
                title = stringResource(R.string.profile_rename),
                initialName = profile.name,
                onDismiss = { renaming = null },
                onSave = { name ->
                    onAction(UiAction.RenameProfile(profile.id, name))
                    renaming = null
                },
            )
        }
    }
    duplicating?.let { profile ->
        ProfileNameDialog(
            title = stringResource(R.string.profile_duplicate),
            initialName = profile.name,
            onDismiss = { duplicating = null },
            onSave = { name ->
                onAction(UiAction.DuplicateProfile(profile.id, name))
                duplicating = null
            },
        )
    }
    if (capturing) {
        ProfileNameDialog(
            title = stringResource(R.string.profile_capture),
            initialName = stringResource(R.string.profile_backup_name),
            onDismiss = { capturing = false },
            onSave = { name ->
                onAction(UiAction.CaptureControllerProfile(name))
                capturing = false
            },
        )
    }
    deleting?.let { profile ->
        AlertDialog(
            onDismissRequest = { deleting = null },
            title = { Text(stringResource(R.string.profile_delete_title)) },
            text = { Text(stringResource(R.string.profile_delete_body, profile.name)) },
            confirmButton = {
                TextButton(onClick = {
                    onAction(UiAction.RemoveProfile(profile.id))
                    deleting = null
                }) { Text(stringResource(R.string.action_remove)) }
            },
            dismissButton = {
                TextButton(onClick = { deleting = null }) { Text(stringResource(R.string.action_cancel)) }
            },
        )
    }
}

@Composable
private fun ControllerSlots(state: StealthUiState, onAction: (UiAction) -> Unit, onCapture: () -> Unit) {
    val profiles = state.profiles
    val configuration = state.configuration
    var renameSlot by remember { mutableStateOf<Int?>(null) }
    Panel {
        SectionTitle(R.string.profile_slots)
        if (profiles.slotNames.isEmpty() && profiles.activeSlot == null) {
            BodyNote(R.string.profile_empty_slots)
        } else {
            (1..10).forEach { slot ->
                val name = profiles.slotNames[slot]
                val active = slot == profiles.activeSlot
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "${stringResource(R.string.profile_slot_name, slot)} · ${previewValue(name)}",
                        modifier = Modifier.weight(1f),
                        fontWeight = FontWeight.Medium,
                    )
                    if (active) {
                        Text(
                            stringResource(R.string.profile_slot_active),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.secondary,
                        )
                    } else if (configuration.canSelectSlot) {
                        TextButton(onClick = { onAction(UiAction.PreviewSelectSlot(slot)) }) {
                            Text(stringResource(R.string.profile_choose_slot))
                        }
                    }
                }
                if (active && name != null && configuration.canRenameSlot) {
                    TextButton(onClick = { renameSlot = slot }) {
                        Text(stringResource(R.string.profile_rename_active))
                    }
                }
            }
        }
        OutlinedButton(
            enabled = configuration.canRead && !configuration.reading,
            onClick = { onAction(UiAction.ReadSettings) },
        ) { Text(stringResource(R.string.profile_read)) }
        if (configuration.canCapture) {
            OutlinedButton(onClick = onCapture) { Text(stringResource(R.string.profile_capture)) }
            BodyNote(R.string.profile_capture_note)
        }
    }
    renameSlot?.let { slot ->
        ProfileNameDialog(
            title = stringResource(R.string.profile_rename_active),
            initialName = profiles.slotNames[slot].orEmpty(),
            onDismiss = { renameSlot = null },
            controllerName = true,
            onSave = { name ->
                renameSlot = null
                onAction(UiAction.PreviewRenameSlot(slot, name))
            },
        )
    }
}

@Composable
private fun ProfileNameDialog(
    title: String,
    initialName: String,
    onDismiss: () -> Unit,
    controllerName: Boolean = false,
    onSave: (String) -> Unit,
) {
    var name by remember(initialName) { mutableStateOf(initialName) }
    val trimmedName = name.trim()
    val allowedLength = if (controllerName) trimmedName.encodeToByteArray().size <= 15
    else trimmedName.codePointCount(0, trimmedName.length) <= 64
    val valid = trimmedName.isNotEmpty() && allowedLength && trimmedName.none(Char::isISOControl) &&
        StandardCharsets.UTF_8.newEncoder().canEncode(trimmedName)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            OutlinedTextField(
                name, { if (it.length <= 256) name = it },
                label = { Text(stringResource(R.string.profile_name)) },
                supportingText = {
                    Text(stringResource(if (controllerName) R.string.profile_controller_name_hint else R.string.profile_name_hint))
                },
                isError = name.isNotBlank() && !valid,
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
        },
        confirmButton = {
            Button(enabled = valid, onClick = { onSave(trimmedName) }) {
                Text(stringResource(if (controllerName) R.string.write_preview else R.string.action_save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
        },
    )
}
