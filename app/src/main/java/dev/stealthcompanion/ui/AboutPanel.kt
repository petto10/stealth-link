package dev.stealthcompanion.ui

import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import dev.stealthcompanion.BuildConfig
import dev.stealthcompanion.R

@Composable
internal fun AboutPanel(onAction: (UiAction) -> Unit) {
    Page(R.string.about_title, R.string.about_intro) {
        Panel {
            SectionTitle(R.string.companion_name)
            BodyNote(stringResource(R.string.about_version, BuildConfig.VERSION_NAME))
            BodyNote(R.string.about_marks)
        }
        Panel {
            SectionTitle(R.string.about_privacy)
            BodyNote(R.string.about_processing)
            BodyNote(R.string.about_storage)
            BodyNote(R.string.about_external)
        }
        Panel {
            SectionTitle(R.string.about_support)
            OutlinedButton(onClick = { onAction(UiAction.OpenReleasePage) }) {
                Text(stringResource(R.string.about_releases))
            }
            OutlinedButton(onClick = { onAction(UiAction.OpenIssuesPage) }) {
                Text(stringResource(R.string.about_issues))
            }
        }
    }
}
