# Building from Source

Instructions for testing, building, and installing TOZO Control locally.

## Prerequisites

- JDK 21 or higher
- Android SDK Platform 36 and Build-Tools `36.0.0`
- Gradle 9.1 (included via `./gradlew`, no separate install required)

## Run Unit Tests

```bash
./gradlew testDebugUnitTest
```

On Windows PowerShell, use `.\gradlew.bat` instead of `./gradlew`.

## Build Release APK

```bash
./gradlew assembleRelease
```

Output path:

`app/build/outputs/apk/release/tozo-control-v1.7.1-release.apk`

Notes:
- Release builds enable R8 code and resource shrinking (the current v1.7.1 release APK is 1.33 MB, under the 1.5 MB project limit).
- Release signing must stay consistent across published GitHub releases so in-app updates pass Android's signing key check.
- Release builds exclude the debug earbud simulator and the **Settings -> Debug** section.

## Build Debug APK

```bash
./gradlew assembleDebug
```

Output path:

`app/build/outputs/apk/debug/tozo-control-v1.7.1-debug.apk`

Debug builds include **Settings -> Debug -> Simulate Earbud**, which simulates a connected AeroSound 3 in memory for UI and workflow testing without Bluetooth hardware. Turn it off to switch back to real BLE.

## Install via ADB

```bash
adb install -r app/build/outputs/apk/release/tozo-control-v1.7.1-release.apk
```

## Versioning and Releases

Version numbers follow Semantic Versioning 2.0.0 with `versionCode = (versionMajor * 10000) + (versionMinor * 100) + versionPatch` in `app/build.gradle.kts`. See [VERSIONING.md](../VERSIONING.md) and [CONTRIBUTING.md](../CONTRIBUTING.md) for commit and release steps.
