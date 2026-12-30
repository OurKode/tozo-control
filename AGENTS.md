# Project: TOZO Control (Android)

Open-source companion app for TOZO earbuds (specifically AeroSound 3). Communicates directly with earbud hardware registers over Bluetooth Low Energy (GATT) with no analytics, ads, or background tracking.

## Context Map
Load only what the task needs, not all of it.

- **[docs/ARCHITECTURE.md](docs/ARCHITECTURE.md)**: layers, file map, state-ownership and cooldown contracts, known seams, and "where to make a change" table. Load before any non-trivial edit.
- **[DESIGN.md](DESIGN.md)**: color system, type scale, and motion specs. Required for any UI work.
- **[docs/BLE_PROTOCOL.md](docs/BLE_PROTOCOL.md)**: BLE protocol reference. Required before touching packet bytes.
- **[docs/BUILDING.md](docs/BUILDING.md)**: prerequisites, test/build/install commands, and debug simulator instructions.
- **[VERSIONING.md](VERSIONING.md)** / **[CHANGELOG.md](CHANGELOG.md)**: release formula and app-only user-facing change log.
- `CLAUDE.md` is a pointer to this file, not a second copy of the rules. Do not duplicate rules into other files.

## Tech Stack
- **Android Language**: Kotlin 2.0 (JVM Target 21)
- **UI Framework**: Jetpack Compose + Material 3 (adaptive phone/tablet layout)
- **Navigation**: Jetpack Navigation 3 (`NavKey`, `NavDisplay`, `entryProvider`; never use Navigation 2.x / `NavController`)
- **Architecture**: MVVM with unidirectional data flow (`StateFlow`, Kotlin Coroutines)
- **Android Platform**: Min SDK 26 (Android 8.0), Target/Compile SDK 36 (Android 15)
- **Connectivity**: Android BLE GATT (`BluetoothGatt`, `BluetoothGattCallback`, single FIFO `Channel` + `Mutex` queue)
- **Build System**: Gradle 9.1 (Kotlin DSL), R8 full-mode shrinking (< 1.5 MB release APK)
- **Testing**: JUnit 4, `kotlinx-coroutines-test` for cooldown/simulator logic, packet serialization, and DSP curves

## Commands
- **Run Unit Tests**: `.\gradlew.bat testDebugUnitTest`
- **Build Debug APK**: `.\gradlew.bat assembleDebug`
- **Build Release APK**: `.\gradlew.bat assembleRelease`
- **Explore Codebase**: `codegraph explore "<symbol or query>"` (pass `projectPath` when calling via MCP)

## Code Conventions
- **Navigation 3 Architecture**: Always use Navigation 3 (`NavKey`, `rememberNavBackStack`, `NavDisplay`). Never import or reference the legacy `androidx.navigation:navigation-compose` library.
- **BLE Concurrency**: Route all GATT writes through the single FIFO `Channel` consumer guarded by `Mutex` in [`TozoBleManager`](app/src/main/java/com/ourkode/tozocontrol/data/TozoBleManager.kt). Re-validate the active `BluetoothGatt` session after rate-limit delays, and cancel session jobs plus drain queued commands on disconnect or simulation switch.
- **Atomic State Updates**: Use `MutableStateFlow.update { ... }` for read-modify-write transitions, `AtomicReference` for pending offline intents, and `@Volatile` for cross-thread `Job` handles or flags.
- **Rate Limiting**: Guard hardware controls with `ControlCooldownGate` in [`MainScreenViewModel`](app/src/main/java/com/ourkode/tozocontrol/ui/main/MainScreenViewModel.kt) (400 ms for ANC/noise profile and EQ, 450 ms for game mode) so rapid taps cannot freeze earbud registers or leave pending state stuck after cancellation.
- **State Management**: Keep hardware state in [`TozoBleManager`](app/src/main/java/com/ourkode/tozocontrol/data/TozoBleManager.kt) exposed via `StateFlow`. UI consumes state through [`MainScreenViewModel`](app/src/main/java/com/ourkode/tozocontrol/ui/main/MainScreenViewModel.kt).
- **System Tiles**: Quick Settings Tile services ([`TozoGameModeTileService`](app/src/main/java/com/ourkode/tozocontrol/service/TozoGameModeTileService.kt) and [`TozoNoiseTileService`](app/src/main/java/com/ourkode/tozocontrol/service/TozoNoiseTileService.kt)) must use `TozoBleManager.getInstance(context)` and combine observed flows with `distinctUntilChanged()`.
- **UI Icons**: Use `UiVectorIcon` in [`StyleIcons.kt`](app/src/main/java/com/ourkode/tozocontrol/theme/StyleIcons.kt) backed by bundled Material Symbols VectorDrawables (`Sharp` for Waybill and Studio Deck, `Rounded` for Material 3). Do not add heavy icon library dependencies that push the release APK over 1.5 MB.
- **Packet Protocol**:
  - Header: Opcode (2 bytes) + Payload Length (1 byte)
  - Checksum: `(sum(payload) % 256).toByte()`
  - Convert every gain payload byte with `round(gainDb * 10).toInt()`.
- **UI Responsiveness**: Use `BoxWithConstraints` or adaptive layouts so screens work cleanly on compact phones, landscape phones, and tablets.

## Boundaries
- **Zero Third-Party Tracking**: Do not add analytics SDKs, ads, Firebase Analytics, or third-party trackers.
- **Hardware Protocol Safety**: Do not alter packet byte order without verifying checksums and opcodes in [docs/BLE_PROTOCOL.md](docs/BLE_PROTOCOL.md).
- **Deterministic Versioning (Mandatory Before Release)**: Before finalizing any release or tag, always check and bump `versionMajor`/`versionMinor`/`versionPatch` in [app/build.gradle.kts](app/build.gradle.kts) according to [VERSIONING.md](VERSIONING.md), because Android `versionCode` and the in-app OTA updater depend on SemVer:
  `versionCode = (versionMajor * 10000) + (versionMinor * 100) + versionPatch`.
  Keep matching version references in `README.md`, `docs/BUILDING.md`, and `CONTRIBUTING.md` in sync.
- **Changelog Hygiene (App Changes Only)**: Record entries in `CHANGELOG.md` under `[Unreleased]` (and promote to a dated version on release) strictly for user-facing app changes. Do not log repository/docs reorganizations or internal test file names.

## Pattern Example: Packet Building

```kotlin
// Standard TOZO BLE command packet framing
fun buildPacket(opcode: ByteArray, payload: ByteArray = byteArrayOf()): ByteArray {
    val length = payload.size.toByte()
    val checksum = (payload.sumOf { it.toInt() and 0xFF } % 256).toByte()
    return opcode + byteArrayOf(length) + payload + byteArrayOf(checksum)
}
```

<!-- antislop:start -->
## antislop
For UI, copy, people, mobile layout, or code comments work, read `antislop.md` (core) and then the skill for the task:
- UI / visual: `skills/antislop-ui/SKILL.md`
- Copy & text: `skills/antislop-copywriting/SKILL.md`
- People: `skills/antislop-human/SKILL.md`
- Mobile / responsive: `skills/antislop-layoutmobile/SKILL.md`
- Code comments: `skills/antislop-code/SKILL.md`
Before starting, ask the user when antislop applies: during the work, or after it is done.
To update antislop later: download `antislop.md` again, or run `npx antislop-ai --update` if it was installed as skill folders.
<!-- antislop:end -->
