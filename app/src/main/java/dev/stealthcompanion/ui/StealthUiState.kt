package dev.stealthcompanion.ui

import dev.stealthcompanion.configuration.ConfigurationStepOutcome
import dev.stealthcompanion.core.protocol.DisplayTextPolicy
import dev.stealthcompanion.core.protocol.LengthProbe
import dev.stealthcompanion.profiles.ProfileComparison
import dev.stealthcompanion.profiles.ProfileFieldGroup
import dev.stealthcompanion.profiles.ProfileSettings
import dev.stealthcompanion.profiles.ProfileTransferBlock

enum class CompanionMode { SIMULATOR, CONTROLLER }
enum class ControllerRole { CONFIGURATION, SOCIAL, BOTH }
enum class ConnectionState { IDLE, CONNECTING, WAITING_FOR_SUBSCRIPTION, READY, RETRYING, UNAVAILABLE }
enum class ThemeMode { SYSTEM, LIGHT, DARK }
enum class LanguageMode { SYSTEM, ITALIAN, ENGLISH }
enum class DisplayCapability {
    AUTO_OPEN, WAKE_DISPLAY, LONG_TEXT, SCROLL, APP_ICONS, CATEGORIES, VIBRATION, DURATION, UPDATE, REMOVAL,
}
enum class ProbeObservation { UNTESTED, OBSERVED, NOT_OBSERVED, INCONCLUSIVE }
enum class LengthProbeOutcome { QUEUED, GATT_COMPLETE, SIMULATOR_COMPLETE, INCOMPLETE }
enum class UiFeedback {
    TEST_QUEUED, TEST_SENT, TEST_UNAVAILABLE, PROBE_QUEUED, PROBE_MANUAL, PROBE_UNAVAILABLE,
    SETTINGS_REQUESTED, SETTINGS_UNAVAILABLE,
    PROFILES_IMPORTED, PROFILES_EXPORTED, DIAGNOSTICS_EXPORTED, FILE_ERROR, RELEASE_LINK_UNAVAILABLE,
    SYSTEM_SETTINGS_UNAVAILABLE, WRITE_UNAVAILABLE, WRITE_NO_CHANGES,
}

data class RuleUi(
    val enabled: Boolean = false,
    val allowSilent: Boolean = false,
    val includeAppName: Boolean = true,
    val allowedChannels: Set<String> = emptySet(),
    val allowedContacts: Set<String> = emptySet(),
    val blockedContacts: Set<String> = emptySet(),
    val allowedConversations: Set<String> = emptySet(),
    val blockedConversations: Set<String> = emptySet(),
    val paginate: Boolean = true,
)

data class ObservedAppUi(
    val packageName: String,
    val label: String,
    val observedChannels: Set<String> = emptySet(),
    val rule: RuleUi = RuleUi(),
)

data class ControllerUi(val id: String, val name: String, val role: ControllerRole = ControllerRole.CONFIGURATION)

data class DisplayPreviewUi(val title: String, val body: String)

data class DiagnosticsUi(
    val queued: Int = 0,
    val sent: Int = 0,
    val dropped: Int = 0,
    val reconnects: Int = 0,
    val mtu: Int? = null,
    val socialMtu: Int? = null,
    val socialMtuKnown: Boolean = false,
    val configurationMtu: Int? = null,
    val attributeRequests: Int? = null,
    val fragmentsSent: Int? = null,
    val notificationSourceSubscribed: Boolean? = null,
    val dataSourceSubscribed: Boolean? = null,
    val requestedBytesTotal: Long? = null,
    val declaredBytesTotal: Long? = null,
    val sentBytesTotal: Long? = null,
    val lastRequestedTitleBytes: Int? = null,
    val lastRequestedBodyBytes: Int? = null,
    val lastDeclaredTitleBytes: Int? = null,
    val lastDeclaredBodyBytes: Int? = null,
    val lastSentTitleBytes: Int? = null,
    val lastSentBodyBytes: Int? = null,
)

data class ProfileUi(
    val id: String,
    val name: String,
    val settings: ProfileSettings = ProfileSettings(),
    val hasCapturedSlots: Boolean = false,
    val transferable: Boolean = false,
)

data class ProfileComparisonUi(val profileName: String, val comparison: ProfileComparison)

enum class ControllerWriteField { ACTIVE_SLOT, SLOT_NAME, CHARGE_LED }
enum class WriteStatusUi { WRITING, VERIFIED, UNCONFIRMED, PARTIAL, FAILED }

data class WritePreviewRow(
    val field: ControllerWriteField,
    val before: String?,
    val after: String?,
    val slot: Int? = null,
)

data class WritePreviewUi(
    val nonce: Long?,
    val changes: List<WritePreviewRow>,
    val blocked: List<ProfileTransferBlock> = emptyList(),
    val localOnly: Set<ProfileFieldGroup> = emptySet(),
)

data class WriteOutcomeRow(val change: WritePreviewRow, val outcome: ConfigurationStepOutcome)

data class WriteOutcomeUi(
    val status: WriteStatusUi,
    val verifiedSteps: Int = 0,
    val totalSteps: Int = 0,
    val canRestore: Boolean = false,
    val rows: List<WriteOutcomeRow> = emptyList(),
)

data class ProfilesUi(
    val local: List<ProfileUi> = emptyList(),
    val selectedLocalProfileId: String? = null,
    val activeSlot: Int? = null,
    val slotNames: Map<Int, String> = emptyMap(),
)

data class ConfigurationUi(
    val connected: Boolean = false,
    val canRead: Boolean = false,
    val canCapture: Boolean = false,
    val canSelectSlot: Boolean = false,
    val canRenameSlot: Boolean = false,
    val canSetChargeLed: Boolean = false,
    val reading: Boolean = false,
    val complete: Boolean = false,
    val powerMode: Int? = null,
    val displayBrightness: Int? = null,
    val ledBrightness: Int? = null,
    val screenTimeoutMinutes: Int? = null,
    val sleepTimeoutMinutes: Int? = null,
    val chargeLedBrightness: Int? = null,
    val batteryPercent: Int? = null,
    val firmwareRevision: String? = null,
    val hardwareRevision: String? = null,
    val softwareRevision: String? = null,
)

data class StealthUiState(
    val mode: CompanionMode = CompanionMode.SIMULATOR,
    val connection: ConnectionState = ConnectionState.IDLE,
    val isRunning: Boolean = false,
    val notificationAccess: Boolean = false,
    val bluetoothPermission: Boolean = false,
    val userPaused: Boolean = false,
    val privacyWhileLocked: Boolean = true,
    val devices: List<ControllerUi> = emptyList(),
    val selectedDeviceId: String? = null,
    val selectedSocialDeviceId: String? = null,
    val notificationsOnly: Boolean = false,
    val settingsOnDemand: Boolean = false,
    val apps: List<ObservedAppUi> = emptyList(),
    val preview: DisplayPreviewUi? = null,
    val diagnostics: DiagnosticsUi = DiagnosticsUi(),
    val profiles: ProfilesUi = ProfilesUi(),
    val configuration: ConfigurationUi = ConfigurationUi(),
    val writePreview: WritePreviewUi? = null,
    val writeOutcome: WriteOutcomeUi? = null,
    val profileComparison: ProfileComparisonUi? = null,
    val probesEnabled: Boolean = false,
    val relaxedSynthetic: Boolean = false,
    val extendedText: Boolean = true,
    val fragmentDelayMs: Int = 25,
    val bodyByteLimit: Int = DisplayTextPolicy.DEFAULT_BODY_LIMIT_BYTES,
    val paginateNotifications: Boolean = true,
    val compactLines: Boolean = false,
    val reversePageDelivery: Boolean = false,
    val maxNotificationPages: Int = DisplayTextPolicy.MAX_PAGES,
    val simulatorMtu: Int = 23,
    val lastLengthProbeId: Long? = null,
    val lastLengthProbeOutcome: LengthProbeOutcome? = null,
    val observations: Map<DisplayCapability, ProbeObservation> = emptyMap(),
    val feedback: UiFeedback? = null,
    val theme: ThemeMode = ThemeMode.SYSTEM,
    val language: LanguageMode = LanguageMode.SYSTEM,
    val showWelcome: Boolean = false,
)

sealed interface UiAction {
    data class SetMode(val value: CompanionMode) : UiAction
    data object OpenNotificationAccess : UiAction
    data object OpenBluetoothSettings : UiAction
    data object RequestBluetooth : UiAction
    data object RefreshDevices : UiAction
    data class SelectDevice(val id: String) : UiAction
    data class SelectSocialDevice(val id: String?) : UiAction
    data class SetNotificationsOnly(val value: Boolean) : UiAction
    data class SetSettingsOnDemand(val value: Boolean) : UiAction
    data object StartCompanion : UiAction
    data object StopCompanion : UiAction
    data object RecoverConnection : UiAction
    data class SetPaused(val value: Boolean) : UiAction
    data class SetLockPrivacy(val value: Boolean) : UiAction
    data class SetRule(val packageName: String, val rule: RuleUi) : UiAction
    data class SendSynthetic(val title: String, val body: String) : UiAction
    data class SetProbesEnabled(val value: Boolean) : UiAction
    data class SetRelaxedSynthetic(val value: Boolean) : UiAction
    data class SetExtendedText(val value: Boolean) : UiAction
    data class SetFragmentDelay(val value: Int) : UiAction
    data class SetBodyByteLimit(val value: Int) : UiAction
    data class SetPaginateNotifications(val value: Boolean) : UiAction
    data class SetCompactLines(val value: Boolean) : UiAction
    data class SetReversePageDelivery(val value: Boolean) : UiAction
    data class SetMaxNotificationPages(val value: Int) : UiAction
    data class SetSimulatorMtu(val value: Int) : UiAction
    data class RunProbe(val capability: DisplayCapability, val extended: Boolean? = null) : UiAction
    data class SendLengthProbe(val spec: LengthProbe, val extended: Boolean) : UiAction
    data object MarkLengthProbeDetail : UiAction
    data class SetObservation(val capability: DisplayCapability, val value: ProbeObservation) : UiAction
    data object ExportDiagnostics : UiAction
    data object ReadSettings : UiAction
    data class PreviewSelectSlot(val slot: Int) : UiAction
    data class PreviewRenameSlot(val slot: Int, val name: String) : UiAction
    data class PreviewChargeLed(val level: Int) : UiAction
    data class PreviewProfileTransfer(val id: String) : UiAction
    data object PreviewRestore : UiAction
    data class ConfirmWrite(val nonce: Long) : UiAction
    data object CancelWrite : UiAction
    data class AddProfile(val name: String) : UiAction
    data class RenameProfile(val id: String, val name: String) : UiAction
    data class DuplicateProfile(val id: String, val name: String) : UiAction
    data class UpdateProfileSettings(val id: String, val settings: ProfileSettings) : UiAction
    data class CaptureControllerProfile(val name: String) : UiAction
    data class CompareLocalProfile(val id: String) : UiAction
    data object ClearProfileComparison : UiAction
    data class SelectLocalProfile(val id: String?) : UiAction
    data class RemoveProfile(val id: String) : UiAction
    data object ImportProfiles : UiAction
    data object ExportProfiles : UiAction
    data class SetTheme(val value: ThemeMode) : UiAction
    data class SetLanguage(val value: LanguageMode) : UiAction
    data object OpenReleasePage : UiAction
    data object OpenIssuesPage : UiAction
    data object FinishWelcome : UiAction
    data object ClearFeedback : UiAction
}
