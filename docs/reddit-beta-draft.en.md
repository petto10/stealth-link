# Reddit post draft

## An independent Android companion for your Stealth Ultra is ready for beta testing

Hi everyone, I’ve been building **Stealth Link**, an independent Android companion for the Turtle Beach Stealth Ultra. The first public beta, `0.5.0-beta.1`, is available for Android 7.0 and up. I’d like feedback from people using different phones and controller firmware versions.

Its main focus is the controller’s Social display. The app can forward Android notifications from sources you choose, with rules for apps and conversations, an optional generic alert while the phone is locked, and long text split into numbered notifications. The Lab can send synthetic messages so you can test the display and connection without using personal notifications.

The beta includes guided setup for App Link, a Notifications-only mode, and a way to recover the existing Bluetooth connection. It can read some controller settings and back them up locally. Slot selection, renaming the active slot and the dock LED are experimental changes with confirmation and a separate settings readback. The repository has a table showing which Control Center 2 features are local, experimental or still unsupported.

The app processes notifications on the phone and uses Bluetooth to send permitted alerts to the controller. It requests no Internet permission and includes no telemetry or ads. Stealth Link is independent and unaffiliated with Turtle Beach or Microsoft.

[Beta release and signed APK](https://github.com/petto10/stealth-link/releases/tag/v0.5.0-beta.1) · [Setup and troubleshooting](https://github.com/petto10/stealth-link/blob/v0.5.0-beta.1/docs/faq.md#english)

I’d especially like to know whether Social reconnects after controller sleep, whether numbered messages appear in the intended order, and what the feed and detail view show during PC play. Please include Android and firmware versions if known. Use synthetic text or a redacted diagnostic excerpt when sharing screenshots or logs. [GitHub feedback](https://github.com/petto10/stealth-link/issues/new/choose)
