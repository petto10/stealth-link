package dev.stealthcompanion.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.stealthcompanion.R

@Composable
internal fun SettingsPanel(
    state: StealthUiState,
    onAction: (UiAction) -> Unit,
    onOpenWelcome: () -> Unit,
    onOpenAbout: () -> Unit,
) {
    Page(R.string.nav_settings, R.string.settings_intro) {
        Panel {
            SectionTitle(R.string.visual_appearance)
            ChoiceGroup(R.string.appearance_theme) {
                ThemeMode.entries.forEach { theme ->
                    val label = when (theme) {
                        ThemeMode.SYSTEM -> R.string.appearance_system
                        ThemeMode.LIGHT -> R.string.appearance_light
                        ThemeMode.DARK -> R.string.appearance_dark
                    }
                    ChoiceRow(stringResource(label), theme == state.theme) {
                        if (theme != state.theme) onAction(UiAction.SetTheme(theme))
                    }
                }
            }
            HorizontalDivider()
            ChoiceGroup(R.string.appearance_language) {
                LanguageMode.entries.forEach { language ->
                    val label = when (language) {
                        LanguageMode.SYSTEM -> R.string.appearance_system
                        LanguageMode.ITALIAN -> R.string.appearance_italian
                        LanguageMode.ENGLISH -> R.string.appearance_english
                    }
                    ChoiceRow(stringResource(label), language == state.language) {
                        if (language != state.language) onAction(UiAction.SetLanguage(language))
                    }
                }
            }
        }
        Panel {
            SectionTitle(R.string.visual_project_help)
            SettingsLink(
                R.string.visual_setup_again,
                R.string.visual_setup_again_note,
                Glyph.HELP,
                onOpenWelcome,
            )
            SettingsLink(
                R.string.visual_about_privacy,
                R.string.visual_about_privacy_note,
                Glyph.INFO,
                onOpenAbout,
            )
        }
    }
}

@Composable
private fun ChoiceGroup(@StringRes title: Int, choices: @Composable () -> Unit) {
    Column(Modifier.fillMaxWidth().selectableGroup()) {
        Text(stringResource(title), style = MaterialTheme.typography.titleMedium)
        choices()
    }
}

@Composable
private fun SettingsLink(
    @StringRes label: Int,
    @StringRes description: Int,
    glyph: Glyph,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().heightIn(min = 60.dp),
        shape = RoundedCornerShape(15.dp),
        color = colors.surfaceContainerHigh,
    ) {
        Row(
            Modifier.padding(horizontal = 13.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Symbol(glyph, colors.secondary, Modifier.size(20.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(stringResource(label), style = MaterialTheme.typography.titleMedium)
                BodyNote(description)
            }
            Symbol(Glyph.CHEVRON, colors.onSurfaceVariant, Modifier.size(16.dp))
        }
    }
}
