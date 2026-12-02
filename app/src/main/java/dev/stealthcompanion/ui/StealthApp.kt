package dev.stealthcompanion.ui

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.annotation.StringRes
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import dev.stealthcompanion.R

private enum class Destination(@StringRes val label: Int, val glyph: Glyph, val primary: Boolean = false) {
    HOME(R.string.nav_device, Glyph.DEVICE, primary = true),
    NOTIFICATIONS(R.string.nav_notifications, Glyph.NOTIFICATIONS, primary = true),
    PROFILES(R.string.nav_profiles, Glyph.PROFILES, primary = true),
    CONFIGURATION(R.string.nav_configuration, Glyph.CONFIGURATION),
    LAB(R.string.nav_lab, Glyph.LAB),
    SETTINGS(R.string.nav_settings, Glyph.SETTINGS),
    DIAGNOSTICS(R.string.nav_diagnostics, Glyph.DIAGNOSTICS),
}
private val PrimaryDestinations = Destination.entries.filter { it.primary }
private val MoreDestinations = Destination.entries.filterNot { it.primary }

@Composable
fun StealthApp(state: StealthUiState, onAction: (UiAction) -> Unit) {
    val dark = when (state.theme) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
    }
    var page by rememberSaveable { mutableStateOf(Destination.HOME) }
    var lastPrimary by rememberSaveable { mutableStateOf(Destination.HOME) }
    var showMore by rememberSaveable { mutableStateOf(false) }
    var showAbout by rememberSaveable { mutableStateOf(false) }
    var replayWelcome by rememberSaveable { mutableStateOf(false) }
    var recoverGuide by rememberSaveable { mutableStateOf(false) }
    val pageState = rememberSaveableStateHolder()
    val showGuide = state.showWelcome || replayWelcome
    val changePage: (Destination) -> Unit = { destination ->
        page = destination
        if (destination.primary) lastPrimary = destination
        showAbout = false
        showMore = false
    }
    val openGuide: (Boolean) -> Unit = { recover ->
        recoverGuide = recover
        replayWelcome = true
    }
    BackHandler(enabled = replayWelcome) { replayWelcome = false }
    BackHandler(enabled = !showGuide && !showMore && (showAbout || !page.primary)) {
        if (showAbout) showAbout = false else changePage(lastPrimary)
    }
    val snackbar = remember { SnackbarHostState() }
    val feedbackText = state.feedback?.let { stringResource(it.label()) }
    LaunchedEffect(feedbackText) {
        if (feedbackText != null) {
            snackbar.showSnackbar(feedbackText, withDismissAction = true)
            onAction(UiAction.ClearFeedback)
        }
    }
    SystemBarAppearance(dark)
    StealthTheme(dark) {
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val wide = maxWidth >= 760.dp && maxHeight >= 520.dp
            LaunchedEffect(wide) {
                if (wide) showMore = false
            }
            val closeSubpage: (() -> Unit)? = when {
                replayWelcome -> { { replayWelcome = false } }
                showAbout -> { { showAbout = false } }
                else -> null
            }
            Scaffold(
                modifier = Modifier.fillMaxSize(),
                containerColor = MaterialTheme.colorScheme.background,
                snackbarHost = { SnackbarHost(snackbar) },
                topBar = { BrandBar(back = closeSubpage) },
                bottomBar = {
                    if (!showGuide && !wide) {
                        BottomDestinations(page, changePage) { showMore = true }
                    }
                },
            ) { padding ->
                if (showGuide) {
                    Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.TopCenter) {
                        WelcomePanel(
                            state,
                            onAction,
                            onOpenHome = {
                                replayWelcome = false
                                recoverGuide = false
                                changePage(Destination.HOME)
                            },
                            recover = recoverGuide,
                        )
                    }
                } else {
                    Row(Modifier.fillMaxSize().padding(padding)) {
                        if (wide) WideNavigation(page, changePage)
                        Box(Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.TopCenter) {
                            if (showAbout) {
                                AboutPanel(onAction)
                            } else {
                                Crossfade(
                                    targetState = page,
                                    animationSpec = tween(150),
                                    label = "destination",
                                ) { current ->
                                    pageState.SaveableStateProvider(current.name) {
                                        when (current) {
                                            Destination.HOME -> DevicePanel(
                                                state,
                                                onAction,
                                                onShortcut = { shortcut ->
                                                    changePage(
                                                        when (shortcut) {
                                                            HomeShortcut.NOTIFICATIONS -> Destination.NOTIFICATIONS
                                                            HomeShortcut.PROFILES -> Destination.PROFILES
                                                            HomeShortcut.CONFIGURATION -> Destination.CONFIGURATION
                                                            HomeShortcut.LAB -> Destination.LAB
                                                        },
                                                    )
                                                },
                                                onOpenGuide = openGuide,
                                            )
                                            Destination.NOTIFICATIONS -> NotificationPanel(state, onAction)
                                            Destination.PROFILES -> ProfilesPanel(state, onAction)
                                            Destination.CONFIGURATION -> ConfigurationPanel(state, onAction)
                                            Destination.LAB -> LabPanel(state, onAction)
                                            Destination.SETTINGS -> SettingsPanel(
                                                state, onAction,
                                                onOpenWelcome = { openGuide(false) },
                                                onOpenAbout = { showAbout = true },
                                            )
                                            Destination.DIAGNOSTICS -> DiagnosticsPanel(state, onAction)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            state.writePreview?.let { WritePreviewDialog(it, onAction) }
            state.profileComparison?.let { comparison ->
                ProfileComparisonDialog(comparison) { onAction(UiAction.ClearProfileComparison) }
            }

            if (showMore && !showGuide && !wide) {
                MoreSheet(page, close = { showMore = false }, open = changePage)
            }
        }
    }
}

@Composable
private fun SystemBarAppearance(dark: Boolean) {
    val view = LocalView.current
    val window = (view.context as? Activity)?.window ?: return
    SideEffect {
        val insets = WindowCompat.getInsetsController(window, view)
        insets.isAppearanceLightStatusBars = !dark
        insets.isAppearanceLightNavigationBars = !dark
    }
}

@Composable
private fun BrandBar(back: (() -> Unit)?) {
    Surface(color = MaterialTheme.colorScheme.background) {
        Row(
            modifier = Modifier.fillMaxWidth()
                .statusBarsPadding()
                .heightIn(min = 60.dp)
                .padding(start = if (back == null) 20.dp else 8.dp, end = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val colors = MaterialTheme.colorScheme
            if (back != null) {
                val label = stringResource(R.string.visual_back)
                IconButton(onClick = back, modifier = Modifier.semantics { contentDescription = label }) {
                    Symbol(Glyph.CHEVRON, colors.onSurface, Modifier.rotate(180f))
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = colors.primaryContainer,
                ) {
                    Box(Modifier.padding(6.dp)) {
                        Symbol(Glyph.SIGNAL, colors.onPrimaryContainer)
                    }
                }
            }
            Text(
                stringResource(R.string.brand),
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.titleLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Surface(shape = CircleShape, color = colors.secondaryContainer) {
                Text(
                    stringResource(R.string.visual_beta),
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.onSecondaryContainer,
                )
            }
        }
    }
}

@Composable
private fun BottomDestinations(page: Destination, open: (Destination) -> Unit, more: () -> Unit) {
    val theme = MaterialTheme.colorScheme
    NavigationBar(containerColor = theme.surfaceContainer, tonalElevation = 0.dp) {
        val colors = NavigationBarItemDefaults.colors(
            indicatorColor = theme.primaryContainer,
            selectedTextColor = theme.onPrimaryContainer,
            unselectedTextColor = theme.onSurfaceVariant,
        )
        PrimaryDestinations.forEach { item ->
            NavigationBarItem(
                selected = item == page,
                onClick = { open(item) },
                icon = { NavigationSymbol(item.glyph, item == page) },
                label = { NavigationLabel(item.label) },
                colors = colors,
            )
        }
        NavigationBarItem(
            selected = !page.primary,
            onClick = more,
            icon = { NavigationSymbol(Glyph.MORE, !page.primary) },
            label = { NavigationLabel(R.string.nav_more) },
            colors = colors,
        )
    }
}

@Composable
private fun WideNavigation(page: Destination, open: (Destination) -> Unit) {
    val theme = MaterialTheme.colorScheme
    NavigationRail(
        containerColor = theme.surfaceContainerLow,
        modifier = Modifier.fillMaxHeight().widthIn(min = 116.dp),
        windowInsets = WindowInsets(0, 0, 0, 0),
    ) {
        Destination.entries.forEach { item ->
            NavigationRailItem(
                selected = item == page,
                onClick = { open(item) },
                icon = { NavigationSymbol(item.glyph, item == page) },
                label = { NavigationLabel(item.label) },
                alwaysShowLabel = true,
                colors = NavigationRailItemDefaults.colors(
                    indicatorColor = theme.primaryContainer,
                    selectedTextColor = theme.onPrimaryContainer,
                    unselectedTextColor = theme.onSurfaceVariant,
                ),
            )
        }
    }
}

@Composable
private fun NavigationSymbol(glyph: Glyph, selected: Boolean) {
    val color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer
    else MaterialTheme.colorScheme.onSurfaceVariant
    Symbol(glyph, color)
}

@Composable
private fun NavigationLabel(@StringRes label: Int) {
    Text(
        stringResource(label),
        style = MaterialTheme.typography.labelMedium,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MoreSheet(page: Destination, close: () -> Unit, open: (Destination) -> Unit) {
    val colors = MaterialTheme.colorScheme
    ModalBottomSheet(
        onDismissRequest = close,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = colors.surfaceContainerHigh,
    ) {
        Column(
            Modifier.fillMaxWidth().verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            SectionTitle(R.string.nav_more)
            MoreDestinations.forEach { item ->
                NavigationDrawerItem(
                    label = { Text(stringResource(item.label)) },
                    selected = item == page,
                    onClick = { open(item) },
                    icon = { NavigationSymbol(item.glyph, item == page) },
                    colors = NavigationDrawerItemDefaults.colors(
                        selectedContainerColor = colors.primaryContainer,
                        selectedTextColor = colors.onPrimaryContainer,
                    ),
                )
            }
        }
    }
}

@Composable
internal fun Page(
    @StringRes title: Int,
    @StringRes description: Int,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = Modifier.widthIn(max = 720.dp)
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        PageHeading(title, description)
        content()
    }
}

@Composable
internal fun PageHeading(@StringRes title: Int, @StringRes description: Int) {
    Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
        Text(
            stringResource(title),
            modifier = Modifier.semantics { heading() },
            style = MaterialTheme.typography.headlineLarge,
        )
        BodyNote(description)
    }
}

@StringRes
private fun UiFeedback.label(): Int = when (this) {
    UiFeedback.TEST_QUEUED -> R.string.feedback_test_ok
    UiFeedback.TEST_UNAVAILABLE -> R.string.feedback_test_unavailable
    UiFeedback.PROBE_QUEUED -> R.string.feedback_probe_ok
    UiFeedback.PROBE_MANUAL -> R.string.feedback_probe_manual
    UiFeedback.PROBE_UNAVAILABLE -> R.string.feedback_probe_unavailable
    UiFeedback.SETTINGS_REQUESTED -> R.string.feedback_read_ok
    UiFeedback.SETTINGS_UNAVAILABLE -> R.string.feedback_read_unavailable
    UiFeedback.PROFILES_IMPORTED -> R.string.feedback_profiles_imported
    UiFeedback.PROFILES_EXPORTED -> R.string.feedback_profiles_exported
    UiFeedback.DIAGNOSTICS_EXPORTED -> R.string.feedback_diagnostics_exported
    UiFeedback.FILE_ERROR -> R.string.feedback_file_error
    UiFeedback.RELEASE_LINK_UNAVAILABLE -> R.string.feedback_release_link_unavailable
    UiFeedback.WRITE_UNAVAILABLE -> R.string.feedback_write_unavailable
    UiFeedback.WRITE_NO_CHANGES -> R.string.feedback_write_no_changes
    UiFeedback.SYSTEM_SETTINGS_UNAVAILABLE -> R.string.guide_settings_unavailable
    UiFeedback.TEST_SENT -> R.string.guide_test_sent
}
