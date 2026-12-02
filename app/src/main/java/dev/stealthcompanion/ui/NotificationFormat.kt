package dev.stealthcompanion.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import dev.stealthcompanion.R
import dev.stealthcompanion.core.protocol.DisplayTextPolicy
import kotlin.math.roundToInt

private val fragmentDelays = listOf(0, 10, 25, 50, 100, 300)

@Composable
internal fun NotificationFormat(state: StealthUiState, onAction: (UiAction) -> Unit) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    Panel {
        SectionTitle(R.string.controller_format)
        if (state.extendedText) {
            BodyNote(stringResource(R.string.visual_format_summary, state.bodyByteLimit, state.fragmentDelayMs))
        } else {
            BodyNote(R.string.visual_format_compatibility)
        }
        TextButton(
            onClick = { expanded = !expanded },
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(stringResource(if (expanded) R.string.visual_format_hide else R.string.visual_format_show))
                Symbol(
                    Glyph.CHEVRON,
                    MaterialTheme.colorScheme.primary,
                    Modifier.size(14.dp).rotate(if (expanded) -90f else 90f),
                )
            }
        }
        if (expanded) {
            HorizontalDivider()
            SwitchRow(R.string.extended_text, state.extendedText, {
                onAction(UiAction.SetExtendedText(it))
            }, R.string.extended_text_note)
            FormatChoices(R.string.probe_fragment_delay, fragmentDelays, state.fragmentDelayMs) {
                onAction(UiAction.SetFragmentDelay(it))
            }
            FormatChoices(
                R.string.notification_body_byte_limit, DisplayTextPolicy.BODY_LIMIT_CHOICES, state.bodyByteLimit,
            ) {
                onAction(UiAction.SetBodyByteLimit(it))
            }
            HorizontalDivider()
            SwitchRow(R.string.notification_compact_lines, state.compactLines, {
                onAction(UiAction.SetCompactLines(it))
            }, R.string.notification_compact_lines_note)
            SwitchRow(R.string.notification_paginate, state.paginateNotifications, {
                onAction(UiAction.SetPaginateNotifications(it))
            }, R.string.notification_paginate_note)
            if (state.extendedText && state.paginateNotifications) {
                PageLimitSlider(state.maxNotificationPages) {
                    onAction(UiAction.SetMaxNotificationPages(it))
                }
                SwitchRow(R.string.notification_reverse_pages, state.reversePageDelivery, {
                    onAction(UiAction.SetReversePageDelivery(it))
                }, R.string.notification_reverse_pages_note)
            }
        }
    }
}

@Composable
private fun PageLimitSlider(selected: Int, choose: (Int) -> Unit) {
    val title = stringResource(R.string.notification_max_pages)
    val description = stringResource(R.string.visual_page_limit_selected, selected)
    Text(title, style = MaterialTheme.typography.titleSmall)
    BodyNote(description)
    Slider(
        value = selected.toFloat(),
        onValueChange = {
            val pages = it.roundToInt()
            if (selected != pages) choose(pages)
        },
        valueRange = 2f..DisplayTextPolicy.MAX_PAGES.toFloat(),
        steps = DisplayTextPolicy.MAX_PAGES - 3,
        modifier = Modifier.fillMaxWidth().semantics {
            contentDescription = title
            stateDescription = description
        },
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FormatChoices(@StringRes title: Int, values: List<Int>, selected: Int, choose: (Int) -> Unit) {
    Text(stringResource(title), style = MaterialTheme.typography.titleSmall)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        values.forEach { value ->
            FilterChip(
                selected = value == selected,
                onClick = { choose(value) },
                label = { Text(value.toString()) },
            )
        }
    }
}
