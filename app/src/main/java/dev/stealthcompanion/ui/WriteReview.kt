package dev.stealthcompanion.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.stealthcompanion.R
import dev.stealthcompanion.configuration.ConfigurationStepOutcome
import dev.stealthcompanion.profiles.ProfileTransferBlockReason

@Composable
internal fun WritePreviewDialog(preview: WritePreviewUi, onAction: (UiAction) -> Unit) {
    AlertDialog(
        onDismissRequest = { onAction(UiAction.CancelWrite) },
        title = { Text(stringResource(R.string.write_review_title)) },
        text = {
            Column(
                Modifier.heightIn(max = 420.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                BodyNote(if (preview.nonce != null) R.string.write_review_note else R.string.transfer_no_writes)
                if (preview.nonce != null) BodyNote(R.string.transfer_experimental)
                preview.changes.forEach { change ->
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(change.label(), style = MaterialTheme.typography.titleSmall)
                        BodyNote(stringResource(R.string.write_before, previewValue(change.before)))
                        BodyNote(stringResource(R.string.write_after, previewValue(change.after)))
                    }
                }
                if (preview.blocked.isNotEmpty() || preview.localOnly.isNotEmpty()) {
                    SectionTitle(R.string.transfer_omitted)
                    preview.blocked.forEach { block ->
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(block.field.label(block.slot), style = MaterialTheme.typography.titleSmall)
                            BodyNote(block.reason.label())
                        }
                    }
                    if (preview.localOnly.isNotEmpty()) {
                        BodyNote(stringResource(R.string.transfer_local_groups, preview.localOnly.joinToStringForDisplay()))
                    }
                }
            }
        },
        confirmButton = {
            if (preview.nonce != null) {
                Button(onClick = { onAction(UiAction.ConfirmWrite(preview.nonce)) }) {
                    Text(stringResource(R.string.write_confirm))
                }
            }
        },
        dismissButton = {
            TextButton(onClick = { onAction(UiAction.CancelWrite) }) {
                Text(stringResource(if (preview.nonce != null) R.string.action_cancel else R.string.action_close))
            }
        },
    )
}

@StringRes
private fun ProfileTransferBlockReason.label(): Int = when (this) {
    ProfileTransferBlockReason.READBACK_MISSING -> R.string.transfer_missing_baseline
    ProfileTransferBlockReason.VALUE_NOT_REPRESENTABLE -> R.string.transfer_value_unsupported
    ProfileTransferBlockReason.BASELINE_NOT_RESTORABLE -> R.string.transfer_baseline_unrestorable
    ProfileTransferBlockReason.SLOT_NOT_ACTIVE -> R.string.transfer_slot_inactive
    ProfileTransferBlockReason.LOCAL_ONLY -> R.string.transfer_local_only
}

@Composable
internal fun WriteResultPanel(outcome: WriteOutcomeUi?, onAction: (UiAction) -> Unit) {
    if (outcome == null) return
    Panel {
        SectionTitle(R.string.write_result)
        BodyNote(outcome.status.label())
        if (outcome.totalSteps > 0) {
            BodyNote(stringResource(R.string.write_steps, outcome.verifiedSteps, outcome.totalSteps))
        }
        outcome.rows.forEach { row ->
            BodyNote(stringResource(R.string.write_step_summary, row.change.label(), stringResource(row.outcome.label())))
        }
        if (outcome.canRestore && outcome.status != WriteStatusUi.WRITING) {
            OutlinedButton(onClick = { onAction(UiAction.PreviewRestore) }) {
                Text(stringResource(R.string.write_restore))
            }
        }
    }
}

@Composable
private fun WritePreviewRow.label(): String = when (field) {
    ControllerWriteField.ACTIVE_SLOT -> stringResource(R.string.configuration_active_slot)
    ControllerWriteField.SLOT_NAME -> slot?.let { stringResource(R.string.profile_slot_name, it) }
        ?: stringResource(R.string.profile_name)
    ControllerWriteField.CHARGE_LED -> stringResource(R.string.configuration_charge_brightness)
}

@Composable
internal fun previewValue(value: String?): String = when {
    value == null -> stringResource(R.string.configuration_undefined)
    value.isBlank() -> stringResource(R.string.profile_slot_unnamed)
    else -> value
}

@StringRes
private fun WriteStatusUi.label(): Int = when (this) {
    WriteStatusUi.WRITING -> R.string.write_running
    WriteStatusUi.VERIFIED -> R.string.write_verified
    WriteStatusUi.UNCONFIRMED -> R.string.write_unconfirmed
    WriteStatusUi.PARTIAL -> R.string.write_partial
    WriteStatusUi.FAILED -> R.string.write_failed
}

@StringRes
private fun ConfigurationStepOutcome.label(): Int = when (this) {
    ConfigurationStepOutcome.CONFIRMED -> R.string.write_step_confirmed
    ConfigurationStepOutcome.CONFLICT -> R.string.write_step_conflict
    ConfigurationStepOutcome.REJECTED -> R.string.write_step_rejected
    ConfigurationStepOutcome.UNCERTAIN -> R.string.write_step_uncertain
    ConfigurationStepOutcome.NOT_ATTEMPTED -> R.string.write_step_not_attempted
}
