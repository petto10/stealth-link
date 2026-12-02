# Contributing to Stealth Link

Issues and pull requests in English or Italian are welcome. Read the [FAQ](docs/faq.md) and check existing issues before reporting a problem. Include the app version, Android version and phone model, controller firmware if known, and repeatable steps. For a Social display issue, tell us what you saw in the feed and detail view separately. [Open an issue](https://github.com/petto10/stealth-link/issues/new/choose)

## Build and test

Use JDK 17, Android SDK Platform 36 and Build Tools 35.0.0. Set `ANDROID_HOME` or configure the SDK location in Android Studio.

```sh
./gradlew :core:test :app:testDebugUnitTest :app:testReleaseUnitTest :app:lintDebug :app:lintRelease :app:assembleDebug
```

Start with the simulator for notification tests. For Bluetooth changes, a report should distinguish simulated behavior, source or protocol evidence, Android callbacks, and what was observed on the controller. A successful write callback is a transport result. A verified setting also requires the expected value to be read from the controller. [Hardware test guide](docs/prove-telefono.md) · [Bluetooth protocol](docs/protocollo-bluetooth.md)

## Changes and evidence

Keep pull requests focused and describe how to reproduce the change. Update both Italian and English resources for user-facing text. For configuration and notification changes, include a test for the relevant behavior and document any part that still needs a hardware trial. Use independently written code and synthetic test data. Review diagnostics and screenshots before sharing them publicly. Keep message text, account details, physical device addresses and proprietary APK content out of contributions.

Report security issues through the route in [SECURITY.md](SECURITY.md). The repository’s licensing status and proposal are described in [Licensing](docs/licenza.md).
