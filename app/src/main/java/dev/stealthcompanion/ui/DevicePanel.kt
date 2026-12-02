package dev.stealthcompanion.ui

import androidx.annotation.StringRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.stealthcompanion.R

internal enum class HomeShortcut(@StringRes val title: Int, val glyph: Glyph) {
    NOTIFICATIONS(R.string.nav_notifications, Glyph.NOTIFICATIONS),
    PROFILES(R.string.nav_profiles, Glyph.PROFILES),
    CONFIGURATION(R.string.nav_configuration, Glyph.CONFIGURATION),
    LAB(R.string.nav_lab, Glyph.LAB),
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun DevicePanel(
    state: StealthUiState,
    onAction: (UiAction) -> Unit,
    onShortcut: (HomeShortcut) -> Unit,
    onOpenGuide: (recover: Boolean) -> Unit,
) {
    Page(R.string.device_title, R.string.device_intro) {
        val testTitle = stringResource(R.string.sample_title)
        val testBody = stringResource(R.string.sample_body)
        ConnectionHero(
            state,
            onTest = { onAction(UiAction.SendSynthetic(testTitle, testBody)) },
            onGuide = { onOpenGuide(state.mode == CompanionMode.CONTROLLER) },
        )
        DashboardStatus(state)
        QuickAccess(onShortcut)
        if (state.mode == CompanionMode.CONTROLLER) {
            ControllersPanel(state, onAction, onRecoverGuide = { onOpenGuide(true) })
        }
        Panel {
            HeadingWithIcon(R.string.mode_title, Glyph.SETTINGS)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ModeChip(CompanionMode.SIMULATOR, state.mode, R.string.mode_simulator, onAction)
                ModeChip(CompanionMode.CONTROLLER, state.mode, R.string.mode_controller, onAction)
            }
            if (state.mode == CompanionMode.CONTROLLER) {
                BodyNote(R.string.mode_controller_note)
                HorizontalDivider()
                SwitchRow(R.string.mode_notification_only, state.notificationsOnly, {
                    onAction(UiAction.SetNotificationsOnly(it))
                }, R.string.mode_notification_only_note)
                SwitchRow(R.string.mode_settings_on_demand, state.settingsOnDemand, {
                    onAction(UiAction.SetSettingsOnDemand(it))
                }, R.string.mode_settings_on_demand_note)
            } else {
                BodyNote(R.string.mode_simulator_note)
            }
        }
        Panel {
            HeadingWithIcon(R.string.permission_title, Glyph.INFO)
            PermissionRow(
                R.string.permission_notifications,
                R.string.permission_notifications_note,
                state.notificationAccess,
                R.string.action_settings,
            ) { onAction(UiAction.OpenNotificationAccess) }
            if (state.mode == CompanionMode.CONTROLLER) {
                HorizontalDivider()
                PermissionRow(
                    R.string.permission_bluetooth,
                    R.string.permission_bluetooth_note,
                    state.bluetoothPermission,
                    R.string.action_allow,
                ) { onAction(UiAction.RequestBluetooth) }
            }
        }
        Panel {
            SwitchRow(R.string.pause_title, state.userPaused, {
                onAction(UiAction.SetPaused(it))
            }, R.string.pause_subtitle)
        }
    }
}

@Composable
private fun ModeChip(mode: CompanionMode, current: CompanionMode, @StringRes label: Int, onAction: (UiAction) -> Unit) {
    FilterChip(
        selected = mode == current,
        onClick = { onAction(UiAction.SetMode(mode)) },
        label = { Text(stringResource(label)) },
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ConnectionHero(state: StealthUiState, onTest: () -> Unit, onGuide: () -> Unit) {
    val status = when (state.connection) {
        ConnectionState.IDLE -> R.string.status_idle
        ConnectionState.CONNECTING -> R.string.status_connecting
        ConnectionState.WAITING_FOR_SUBSCRIPTION -> R.string.status_waiting
        ConnectionState.RETRYING -> R.string.status_retrying
        ConnectionState.UNAVAILABLE -> R.string.status_unavailable
        ConnectionState.READY -> if (state.mode == CompanionMode.SIMULATOR) R.string.status_simulator else R.string.status_ready
    }
    val dot by animateColorAsState(
        targetValue = if (state.connection == ConnectionState.READY) SignalGreen else SignalCyan,
        animationSpec = tween(220),
        label = "connection status",
    )
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        color = SignalBase,
        border = BorderStroke(1.dp, Color(0xff3b5f54)),
    ) {
        Column(
            modifier = Modifier.background(
                Brush.linearGradient(listOf(Color(0xff112220), Color(0xff1a3634), Color(0xff13272c))),
            ).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    val mode = if (state.mode == CompanionMode.SIMULATOR) R.string.status_badge_simulator
                    else R.string.status_badge_controller
                    Text(
                        stringResource(mode),
                        color = SignalCyan,
                        style = MaterialTheme.typography.labelMedium,
                        letterSpacing = 1.2.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        stringResource(status),
                        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                        color = SignalText,
                        style = MaterialTheme.typography.headlineSmall,
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        StatusDot(dot)
                        val label = if (state.mode == CompanionMode.SIMULATOR) R.string.visual_simulated_link
                        else R.string.visual_bluetooth_link
                        Text(stringResource(label), color = SignalMuted, style = MaterialTheme.typography.bodyMedium)
                    }
                }
                if (LocalDensity.current.fontScale <= 1.3f) ConnectionGraphic(dot)
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Button(
                    onClick = onTest,
                    enabled = state.canSendSetupTest,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SignalGreen,
                        contentColor = Color(0xff152509),
                        disabledContainerColor = Color(0xff29413b),
                        disabledContentColor = SignalMuted,
                    ),
                ) {
                    ActionLabel(R.string.visual_home_test, Glyph.PLAY)
                }
                OutlinedButton(
                    onClick = onGuide,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = SignalCyan),
                    border = BorderStroke(1.dp, Color(0xff719793)),
                ) {
                    ActionLabel(R.string.visual_connection_guide, Glyph.HELP)
                }
            }
        }
    }
}

@Composable
private fun ConnectionGraphic(accent: Color) {
    Canvas(Modifier.size(width = 96.dp, height = 88.dp)) {
        val unit = size.width / 104f
        fun p(x: Float, y: Float) = Offset(x * unit, y * unit)
        val stroke = Stroke(1.7f * unit, cap = StrokeCap.Round, join = StrokeJoin.Round)
        for (i in 0..5) {
            val y = 19f + i * 10
            drawLine(SignalCyan.copy(alpha = 0.12f), p(5f, y), p(99f, y), 0.8f * unit)
        }
        val outline = Path().apply {
            moveTo(29f * unit, 27f * unit)
            cubicTo(14f * unit, 27f * unit, 13f * unit, 37f * unit, 9f * unit, 54f * unit)
            cubicTo(6f * unit, 71f * unit, 12f * unit, 79f * unit, 22f * unit, 73f * unit)
            lineTo(36f * unit, 63f * unit)
            lineTo(67f * unit, 63f * unit)
            lineTo(82f * unit, 73f * unit)
            cubicTo(92f * unit, 79f * unit, 98f * unit, 71f * unit, 95f * unit, 54f * unit)
            cubicTo(91f * unit, 37f * unit, 89f * unit, 27f * unit, 74f * unit, 27f * unit)
            close()
        }
        drawPath(outline, SignalBase)
        drawPath(outline, accent, style = stroke)
        drawRoundRect(
            SignalCyan.copy(alpha = 0.86f),
            p(40f, 35f),
            Size(24f * unit, 13f * unit),
            CornerRadius(3f * unit),
            style = stroke,
        )
        drawLine(accent, p(22f, 46f), p(34f, 46f), 1.7f * unit, StrokeCap.Round)
        drawLine(accent, p(28f, 40f), p(28f, 52f), 1.7f * unit, StrokeCap.Round)
        drawCircle(SignalCyan, 2f * unit, p(75f, 42f))
        drawCircle(SignalCyan, 2f * unit, p(81f, 49f))
        drawCircle(accent, 4f * unit, p(39f, 56f), style = stroke)
        drawCircle(accent, 4f * unit, p(65f, 56f), style = stroke)
        drawLine(SignalGreen.copy(alpha = 0.65f), p(41f, 85f), p(62f, 85f), 1.6f * unit, StrokeCap.Round)
    }
}

@Composable
private fun DashboardStatus(state: StealthUiState) {
    val battery = state.configuration.batteryPercent?.takeIf { it in 0..100 }
    val activeSlot = state.profiles.activeSlot?.takeIf { it in 1..10 }
    val activeName = activeSlot?.let(state.profiles.slotNames::get)?.takeIf(String::isNotBlank)
    if (state.mode == CompanionMode.CONTROLLER) {
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val stack = maxWidth < 326.dp || LocalDensity.current.fontScale > 1.4f
            if (stack) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    BatteryCard(battery)
                    ActiveSlotCard(activeSlot, activeName)
                }
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    BatteryCard(battery, Modifier.weight(1f))
                    ActiveSlotCard(activeSlot, activeName, Modifier.weight(1f))
                }
            }
        }
        state.configuration.firmwareRevision?.takeIf(String::isNotBlank)?.let { firmware ->
            BodyNote(stringResource(R.string.home_firmware, firmware))
        }
    }

    val notificationStatus = when {
        state.userPaused -> R.string.status_paused
        state.probesEnabled -> R.string.visual_notifications_lab_paused
        !state.notificationAccess -> R.string.visual_notifications_need_access
        state.mode == CompanionMode.SIMULATOR -> R.string.visual_notifications_simulated
        state.connection != ConnectionState.READY -> R.string.visual_notifications_waiting
        state.apps.none { it.rule.enabled } -> R.string.visual_notifications_choose_apps
        else -> R.string.visual_notifications_relay
    }
    Panel {
        HeadingWithIcon(R.string.visual_notifications_status, Glyph.NOTIFICATIONS)
        Text(
            stringResource(notificationStatus),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

@Composable
private fun BatteryCard(level: Int?, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Panel(modifier) {
        HeadingWithIcon(R.string.configuration_battery, Glyph.BATTERY, compact = true)
        val label = level?.let { stringResource(R.string.configuration_percent, it) }
            ?: stringResource(R.string.configuration_undefined)
        Text(label, style = MaterialTheme.typography.titleLarge, fontFamily = FontFamily.Monospace)
        if (level != null) {
            LinearProgressIndicator(
                progress = { level / 100f },
                modifier = Modifier.fillMaxWidth(),
                color = colors.primary,
                trackColor = colors.surfaceVariant,
            )
        }
    }
}

@Composable
private fun ActiveSlotCard(slot: Int?, name: String?, modifier: Modifier = Modifier) {
    Panel(modifier) {
        HeadingWithIcon(R.string.visual_active_profile, Glyph.PROFILES, compact = true)
        val label = slot?.let { stringResource(R.string.profile_slot_name, it) }
            ?: stringResource(R.string.configuration_undefined)
        Text(label, style = MaterialTheme.typography.titleLarge, fontFamily = FontFamily.Monospace)
        if (name != null) BodyNote(name)
    }
}

@Composable
private fun QuickAccess(open: (HomeShortcut) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SectionTitle(R.string.visual_quick_access)
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val stack = maxWidth < 326.dp || LocalDensity.current.fontScale > 1.4f
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (stack) {
                    HomeShortcut.entries.forEach { ShortcutCard(it, onClick = { open(it) }) }
                } else {
                    HomeShortcut.entries.chunked(2).forEach { pair ->
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            pair.forEach { item ->
                                ShortcutCard(item, Modifier.weight(1f)) { open(item) }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ShortcutCard(item: HomeShortcut, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth().heightIn(min = 70.dp),
        shape = RoundedCornerShape(18.dp),
        color = colors.surfaceContainerHigh,
        border = BorderStroke(1.dp, colors.outlineVariant),
    ) {
        Row(
            Modifier.padding(horizontal = 12.dp, vertical = 13.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Symbol(item.glyph, colors.secondary, Modifier.size(19.dp))
            Text(stringResource(item.title), Modifier.weight(1f), style = MaterialTheme.typography.labelLarge)
            Symbol(Glyph.CHEVRON, colors.onSurfaceVariant, Modifier.size(14.dp))
        }
    }
}

@Composable
private fun HeadingWithIcon(@StringRes title: Int, glyph: Glyph, compact: Boolean = false) {
    val colors = MaterialTheme.colorScheme
    Row(horizontalArrangement = Arrangement.spacedBy(9.dp), verticalAlignment = Alignment.CenterVertically) {
        Surface(shape = CircleShape, color = colors.secondaryContainer) {
            Box(Modifier.padding(6.dp)) {
                Symbol(glyph, colors.onSecondaryContainer, Modifier.size(17.dp))
            }
        }
        if (compact) Text(stringResource(title), style = MaterialTheme.typography.labelMedium)
        else SectionTitle(title)
    }
}

@Composable
private fun ActionLabel(@StringRes label: Int, glyph: Glyph) {
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
        Symbol(glyph, androidx.compose.material3.LocalContentColor.current, Modifier.size(17.dp))
        Text(stringResource(label))
    }
}

@Composable
private fun PermissionRow(
    @StringRes title: Int,
    @StringRes note: Int,
    granted: Boolean,
    @StringRes action: Int,
    onClick: () -> Unit,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(stringResource(title), fontWeight = FontWeight.SemiBold)
            BodyNote(note)
        }
        if (granted) {
            Text(
                stringResource(R.string.permission_granted),
                color = MaterialTheme.colorScheme.secondary,
                style = MaterialTheme.typography.labelLarge,
            )
        } else {
            TextButton(onClick = onClick) { Text(stringResource(action)) }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ControllersPanel(state: StealthUiState, onAction: (UiAction) -> Unit, onRecoverGuide: () -> Unit) {
    Panel {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.weight(1f)) { HeadingWithIcon(R.string.controllers_title, Glyph.BLUETOOTH) }
            TextButton(
                enabled = state.bluetoothPermission,
                onClick = { onAction(UiAction.RefreshDevices) },
            ) { Text(stringResource(R.string.controllers_refresh)) }
        }
        val configurationDevices = state.devices.filter { it.role != ControllerRole.SOCIAL }
        if (configurationDevices.isEmpty()) BodyNote(R.string.controllers_empty)
        configurationDevices.forEach { device ->
            val selected = device.id == state.selectedConfigurationPeer
            ChoiceRow(device.name, selected) {
                if (!selected) onAction(UiAction.SelectDevice(device.id))
            }
        }
        val socialDevices = state.devices.filter { it.role != ControllerRole.CONFIGURATION }
        if (socialDevices.isNotEmpty()) {
            HorizontalDivider()
            SectionTitle(R.string.controllers_social_title)
            BodyNote(R.string.controllers_social_note)
            if (state.selectedConfigurationPeer != null) {
                ChoiceRow(stringResource(R.string.controllers_same), state.selectedSocialDeviceId == null) {
                    if (state.selectedSocialDeviceId != null) onAction(UiAction.SelectSocialDevice(null))
                }
            }
            socialDevices.forEach { device ->
                val selected = device.id == state.selectedSocialPeer
                ChoiceRow(device.name, selected) {
                    if (!selected) onAction(UiAction.SelectSocialDevice(device.id))
                }
            }
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (state.isRunning) {
                OutlinedButton(onClick = { onAction(UiAction.StopCompanion) }) {
                    Text(stringResource(R.string.action_disconnect))
                }
            } else {
                Button(enabled = state.canStartController, onClick = { onAction(UiAction.StartCompanion) }) {
                    Text(stringResource(R.string.action_connect))
                }
            }
            OutlinedButton(
                enabled = state.canStartController,
                onClick = { onAction(UiAction.RecoverConnection) },
            ) { ActionLabel(R.string.action_recover, Glyph.REFRESH) }
        }
        BodyNote(R.string.action_recover_note)
        TextButton(onClick = onRecoverGuide, modifier = Modifier.widthIn(min = 48.dp)) {
            ActionLabel(R.string.visual_recovery_help, Glyph.HELP)
        }
    }
}
