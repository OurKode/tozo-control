# TOZO Control (Unofficial)

[![License: GPL v3](https://img.shields.io/badge/License-GPLv3-blue.svg)](LICENSE)
[![Android](https://img.shields.io/badge/Platform-Android%208.0%2B%20(API%2026%2B)-green.svg)](https://developer.android.com)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.0-purple.svg)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/UI-Jetpack%20Compose%20%2F%20Material3-blue.svg)](https://developer.android.com/jetpack/compose)

An open-source Android companion app for TOZO AeroSound 3 earbuds. It talks directly to the earbuds over Bluetooth with no ads, no analytics, and no background polling.

> [!IMPORTANT]
> This is an independent community project and is not affiliated with or endorsed by TOZO Inc. "TOZO" is a registered trademark of its owner.

## Screenshots

<table>
  <tr>
    <td align="center"><a href="docs/screenshots/waybill-controls.png"><img src="docs/screenshots/waybill-controls.png" width="210" alt="Waybill interface style on Controls screen"></a><br><sub>Waybill · Light</sub></td>
    <td align="center"><a href="docs/screenshots/material3-controls.png"><img src="docs/screenshots/material3-controls.png" width="210" alt="Material 3 interface style on AMOLED dark"></a><br><sub>Material 3 · AMOLED</sub></td>
    <td align="center"><a href="docs/screenshots/deck-controls.png"><img src="docs/screenshots/deck-controls.png" width="210" alt="Studio Deck interface style on Blueprint light"></a><br><sub>Studio Deck · Blueprint</sub></td>
  </tr>
  <tr>
    <td align="center"><a href="docs/screenshots/deck-equalizer.png"><img src="docs/screenshots/deck-equalizer.png" width="210" alt="Studio Deck 20-segment 0.5 dB LED equalizer rack"></a><br><sub>EQ Rack · Archive AMOLED</sub></td>
    <td align="center"><a href="docs/screenshots/settings-appearance.png"><img src="docs/screenshots/settings-appearance.png" width="210" alt="Appearance settings with wireframe style previews"></a><br><sub>Settings · Appearance</sub></td>
    <td></td>
  </tr>
</table>

## What You Can Do

- View live left and right battery levels, firmware version, active noise mode, and the current equalizer curve when connected.
- Tune a 10-band equalizer (-10.0 dB to +10.0 dB) with haptic feedback, five built-in presets (Reference Flat, Harman Target, Diffuse Field, Vocal Clarity, Warm Punch), and saved custom curves.
- Switch noise modes: Active Noise Cancellation (ANC), Transparency, Leisure, Wind Reduction, and Normal.
- Toggle low-latency Game Mode (45 ms buffer) for gaming and video.
- Remap tap, double-tap, triple-tap, and long-press touch controls separately for the left and right earbuds.
- Control Game Mode and cycle noise modes straight from Android Quick Settings tiles.
- Switch between three interface styles in **Settings -> Appearance -> Interface style**: Waybill (flat ruled layout), Material 3 (rounded tonal cards with optional Android 12+ Dynamic Color), and Studio Deck (console panels with LED meters).
- Pick from five color editions (Waybill, Blueprint, Archive, Studio, Monograph) with Light, Dark, true-black AMOLED, and an optional Focus Mode.
- Check for new releases manually from **Settings -> Updates** (only runs when you tap it).
- Stay small and light: the v1.7.1 release APK is 1.33 MB (target under 1.5 MB).

## Getting Started

1. Download the latest APK from [GitHub Releases](https://github.com/OurKode/tozo-control/releases), or build it yourself using [docs/BUILDING.md](docs/BUILDING.md).
2. Install the APK on an Android 8.0+ device.
3. Pair your TOZO AeroSound 3 earbuds in Android Bluetooth settings, then open the app and grant Bluetooth permission.

## Privacy and Permissions

This app has no ads, analytics, crash reporters, or background tracking.

- Bluetooth permissions (`BLUETOOTH_SCAN`, `BLUETOOTH_CONNECT`, or legacy Bluetooth/location on Android 11 and below) are used to communicate directly with the earbuds.
- Internet and network state permissions (`INTERNET`, `ACCESS_NETWORK_STATE`) are used only when you tap **Settings -> Updates -> Check for updates** to query GitHub Releases (`OurKode/tozo-control`) and detect blocked network access.
- Package install permission (`REQUEST_INSTALL_PACKAGES`) lets Android install an update APK after the app verifies its size, checksum (when provided), package ID, and signing key.

## Documentation

Technical notes and contributor guides live in separate files:

- [BLE Protocol Specification](docs/BLE_PROTOCOL.md): GATT UUIDs, command hex tables, EQ packet layout, and log capture steps for new models.
- [Building from Source](docs/BUILDING.md): prerequisites, tests, debug and release builds, debug simulator, and ADB install commands.
- [Architecture Map](docs/ARCHITECTURE.md): layers, file map, state ownership, cooldowns, and where to make changes.
- [Design System](DESIGN.md): color tokens, typography scale, and motion specs.
- [Security Policy](SECURITY.md): supported versions and private vulnerability reporting.

## Contributing

Want to add support for another TOZO model (such as NC9, T10, T12, Golden X1, or Open Buds) or fix a bug? Capture logs as described in [docs/BLE_PROTOCOL.md](docs/BLE_PROTOCOL.md) and read [CONTRIBUTING.md](CONTRIBUTING.md) before opening an issue or pull request.

Release history is tracked in [CHANGELOG.md](CHANGELOG.md). Versioning rules live in [VERSIONING.md](VERSIONING.md).

## License

Licensed under the GNU General Public License v3.0 (GPL-3.0). See [LICENSE](LICENSE).
