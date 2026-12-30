# Project: TOZO Control (Android)

Companion app open-source untuk earbud TOZO (khususnya AeroSound 3). Berkomunikasi langsung dengan hardware registers earbud via Bluetooth Low Energy (GATT) tanpa analytics, iklan, atau background tracking.

## Context Map
Load only what the task needs, not all of it.

- **[docs/ARCHITECTURE.md](docs/ARCHITECTURE.md)** — layers, file map, state-ownership and cooldown contracts, known seams, "where to make a change" table. Load before any non-trivial edit.
- **[DESIGN.md](DESIGN.md)** — colour system, type scale, motion specs. Required for any UI work.
- **[docs/BLE_PROTOCOL.md](docs/BLE_PROTOCOL.md)** — BLE protocol reference. Required before touching packet bytes.
- **[VERSIONING.md](VERSIONING.md)** / **[CHANGELOG.md](CHANGELOG.md)** — release formula and user-facing change log.
- `CLAUDE.md` is a pointer to this file, not a second copy of the rules. Do not duplicate rules into other files.

## Tech Stack
- **Android Language**: Kotlin 2.0 (JVM Target 21)
- **UI Framework**: Jetpack Compose + Material 3 (Adaptive phone/tablet layout)
- **Navigation**: Jetpack Navigation 3 (`NavKey`, `NavDisplay`, `entryProvider` — dilarang memakai Navigation 2.x / `NavController`)
- **Architecture**: MVVM with unidirectional data flow (`StateFlow`, Kotlin Coroutines)
- **Android Platform**: Min SDK 26 (Android 8.0), Target/Compile SDK 36 (Android 15)
- **Connectivity**: Android BLE GATT (`BluetoothGatt`, `BluetoothGattCallback`, Mutex-guarded commands)
- **Build System**: Gradle 8.12+ (Kotlin DSL), R8 full-mode shrinking (< 1.5 MB release APK)
- **Testing**: JUnit 4, unit tests for packet serialization, DSP curves, and StateFlow logic

## Commands
- **Run Unit Tests**: `.\gradlew.bat testDebugUnitTest`
- **Build Debug APK**: `.\gradlew.bat assembleDebug`
- **Build Release APK**: `.\gradlew.bat assembleRelease`
- **Explore Codebase**: `codegraph explore "<symbol or query>"` (sertakan `projectPath` jika dipanggil via MCP)

## Code Conventions
- **Navigation 3 Architecture**: Selalu gunakan pattern Navigation 3 (`NavKey`, `rememberNavBackStack`, `NavDisplay`). Jangan pernah mengimpor atau mereferensikan library `androidx.navigation:navigation-compose` lama.
- **BLE Concurrency**: Selalu gunakan `Mutex` untuk sinkronisasi antrean GATT write. Jangan pernah mengirim concurrent writes tanpa menunggu callback `onCharacteristicWrite`.
- **Rate Limiting**: Gunakan cooldown buffer (minimal 100-300 ms, 400 ms untuk profile switch ANC, 450 ms untuk game mode) saat user menggeser fader EQ atau toggle ANC untuk mencegah register freeze pada earbud.
- **State Management**: Simpan single source of truth hardware state di [`TozoBleManager`](app/src/main/java/com/ourkode/tozocontrol/data/TozoBleManager.kt) diekspos melalui `StateFlow`. UI hanya mengonsumsi state via [`MainScreenViewModel`](app/src/main/java/com/ourkode/tozocontrol/ui/main/MainScreenViewModel.kt).
- **System Tiles**: Quick Settings Tile services ([`TozoGameModeTileService`](app/src/main/java/com/ourkode/tozocontrol/service/TozoGameModeTileService.kt) dan [`TozoNoiseTileService`](app/src/main/java/com/ourkode/tozocontrol/service/TozoNoiseTileService.kt)) wajib menggunakan instance singleton `TozoBleManager.getInstance(context)`.
- **Packet Protocol**:
  - Header: Opcode (2 byte) + Payload Length (1 byte)
  - Checksum: `(sum(payload) % 256).toByte()`
  - Pastikan setiap payload gain dikonversi dengan rumus: `round(gainDb * 10).toInt()`.
- **UI Responsiveness**: Gunakan `BoxWithConstraints` atau adaptive layout agar nyaman dipakai di handphone layar kecil maupun tablet/landscape.

## Boundaries
- **Zero Third-Party Tracking**: Dilarang menambahkan SDK analitik, iklan, Firebase Analytics, atau pelacak pihak ketiga.
- **Hardware Protocol Safety**: Jangan memodifikasi urutan byte paket tanpa verifikasi checksum dan opcode resmi di [docs/BLE_PROTOCOL.md](docs/BLE_PROTOCOL.md).
- **Deterministic Versioning**: Patuhi formula SemVer 2.0.0 di [VERSIONING.md](VERSIONING.md) dan [app/build.gradle.kts](app/build.gradle.kts):
  `versionCode = (versionMajor * 10000) + (versionMinor * 100) + versionPatch`.
- **Changelog Hygiene**: Setiap penambahan fitur atau perbaikan bug wajib mencatat entri di `CHANGELOG.md` pada bagian `[Unreleased]`.

## Pattern Example: Packet Building

```kotlin
// Format standar framing paket command TOZO BLE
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
