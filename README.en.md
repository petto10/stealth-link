# Stealth Link

[Italiano](README.md)

<img src="docs/images/stealth-link.png" alt="Stealth Link" width="180">

An independent Android companion for the **Turtle Beach Stealth Ultra**. Beta `0.5.0-beta.1` adds guided setup and a new Home screen with Social status, battery level when available, the active profile slot, and shortcuts. The app uses Kotlin, Jetpack Compose, and Material 3, in English and Italian and with system, light, and dark themes.

## Install and try

1. On Android 7.0 or later, download the signed APK and compare its SHA‑256 with the checksum in the prerelease. The application ID is `dev.stealthcompanion` and the version code is `6`. Install the beta over an earlier signed Stealth Link release to keep its data. [Download the APK](https://github.com/petto10/stealth-link/releases/download/v0.5.0-beta.1/stealth-link-0.5.0-beta.1.apk) · [Prerelease and checksums](https://github.com/petto10/stealth-link/releases/tag/v0.5.0-beta.1)
2. Open **Stealth Link**. The welcome guide walks through pairing from the controller’s **App Link** screen, granting Bluetooth permissions, and enabling notification access. Connect the controller and send a test message. **Home → Connection guide** opens the recovery guide. [English quick start](docs/prove-telefono.md#english-quick-start)
3. To try it without hardware, choose **Simulator** and tap **Send test**. Use the **Lab** to customize the message. To isolate Social on hardware, use **Notifications-only connection** and check the controller’s display. [FAQ](docs/faq.md#english)

## Screenshots

These screenshots show the beta in Italian on an Android 9 (API 28) emulator with the in-app simulator active. **Settings** shows the light theme.

<a href="docs/images/01-home.png"><img src="docs/images/01-home.png" alt="Dark theme Home with simulator status, notification status, and shortcuts" width="205"></a>
<a href="docs/images/02-notifiche.png"><img src="docs/images/02-notifiche.png" alt="Dark theme Notifications with Android access, lock-screen privacy, and display format settings" width="205"></a>
<a href="docs/images/03-profili.png"><img src="docs/images/03-profili.png" alt="Dark theme Profiles with a sample local profile and the controller slots section" width="205"></a>

<a href="docs/images/04-configurazione-iniziale.png"><img src="docs/images/04-configurazione-iniziale.png" alt="Dark theme welcome screen with controller setup and simulator options" width="205"></a>
<a href="docs/images/05-impostazioni-chiaro.png"><img src="docs/images/05-impostazioni-chiaro.png" alt="Light theme Settings with theme and language choices" width="205"></a>

## Beta features

- Opt-in forwarding from apps whose notifications Android makes available. Channel, contact, and conversation filters, group handling, deduplication, coalescing, and generic alerts while the phone is locked.
- Social over protected Bluetooth, customizable test messages, and a queue with reconnection. New installations use extended text, a 110-byte UTF‑8 cap per page, 25 ms between fragments, and numbered pages. Pagination is configurable globally and per app. An upgrade preserves the previous explicit format choice.
- A simulator that checks attribute reassembly and a Lab to measure display length, encoding, lines, and scrolling. Manual recovery reuses the existing Bluetooth pairing. Exported diagnostics contain technical events and measurements.
- **Configuration** has six sections and reads depend on firmware support. Only slot selection, renaming the active slot, and setting the charging LED are experimental writes. Each requires a preview, confirmation, and readback. **Profiles** supports offline editing, duplication, capture of readable values, comparison, import, and export.

## Known limitations

- A physical test with `0.2.1-alpha` recorded six GATT deliveries and 43 fragments. The tested display showed around 120 characters from the long ASCII samples, with multiple lines and scrolling in the detail view. Display behavior, feed order, and feed capacity depend on the firmware. [A/B evidence and procedure in Italian](docs/prove-telefono.md#confronto-ab-a-mtu-23)
- Reconnection, locked-phone delivery, and coexistence with Xbox or PC still need beta tests on different phones and firmware. Android and phone vendors can limit notification access and background connections. [Background tests in Italian](docs/prove-telefono.md#3-verifica-le-notifiche-android) · [FAQ](docs/faq.md#english)
- Rear buttons P1–P4, Pro-Aim, sticks, triggers, vibration, audio, and RGB effects are editable in local profiles. Status, display, power, and brightness readouts depend on the controller’s replies. The Lab is for observing features such as display wake, automatic opening, and icons. Controller firmware updates and factory reset are outside the scope of the project. [Control Center 2 comparison](docs/matrice-control-center-2.md)

## Privacy and updates

Notifications are processed on the phone and forwarded to the paired controller. The APK has no Internet permission or telemetry. **More → Settings → About and privacy** explains data and permissions. GitHub links open in your browser when requested. [Privacy notice in English](docs/privacy.md#english)

## Build and test

Use JDK 17, Android SDK Platform 36, and Android Build Tools 35.0.0. Set `ANDROID_HOME` or choose the SDK location in Android Studio. The first build downloads Gradle and Maven dependencies.

```sh
./gradlew :core:test :app:testDebugUnitTest :app:testReleaseUnitTest :app:lintDebug :app:lintRelease :app:assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

The debug APK uses the build machine’s debug key. Use the signed GitHub Release APK to update an earlier public release. Stealth Link can coexist with the official app. Keep a single companion session active during hardware tests.

## Documentation and contributions

- [English quick start and full Italian test guide](docs/prove-telefono.md#english-quick-start) · [FAQ](docs/faq.md#english) · [Test results](docs/risultati-test.md)
- [Bluetooth protocol](docs/protocollo-bluetooth.md) · [Architecture](docs/architettura.md) · [Control Center 2 comparison](docs/matrice-control-center-2.md)
- [Beta release notes in English](docs/releases/v0.5.0-beta.1.md#english) · [Changelog](CHANGELOG.md) · [Android signing](docs/firma-release.md)
- [Report an issue](https://github.com/petto10/stealth-link/issues/new/choose) · [Contributing](CONTRIBUTING.md) · [Security](SECURITY.md) · [License status](docs/licenza.md)

Stealth Link is an independent project with no affiliation with Turtle Beach or Microsoft. The controller artwork identifies the compatible device. Visible trademarks belong to their respective owners.
