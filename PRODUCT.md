# Product

<!-- impeccable:product-schema 1 -->

## Platform

android

## Users

TOZO AeroSound 3 owners, serving two groups equally:

- **Tinkerers** who want deep control over the earbud hardware registers — a 10-band hardware DSP equalizer, touch gesture remapping, all noise-isolation modes, low-latency game mode, and live telemetry — that the official companion app hides or lacks.
- **Everyday owners** who want fast, reliable ANC / Game Mode / EQ control from a clean phone app and from Android Quick Settings, without bloat, ads, or tracking.

Canonical UI copy language is English.

## Product Purpose

TOZO Control is an open-source Android companion app that talks directly to TOZO AeroSound 3 earbud hardware over Bluetooth Low Energy GATT, without analytics, ads, or background battery drain.

It exists so owners can read and change the earbuds' real hardware state — battery and firmware telemetry, noise control, game mode, DSP equalizer, touch controls, and power — directly on the device rather than through an opaque vendor app. Success means every control reliably reaches and persists on the hardware, the UI reflects real device state (no simulated telemetry), and the app stays tiny, private, and free.

## Positioning

A reverse-engineered, direct-to-hardware BLE GATT controller for TOZO AeroSound 3, published as GPLv3 open source: deep hardware register access (10-band DSP EQ with audiophile curves, touch remapping, 5 noise modes, NVRAM persistence), Quick Settings tiles, rate-limited command queueing, and an APK under 1.5 MB with zero tracking. A vendor app or generic Bluetooth utility could not truthfully copy the combination of verified protocol details, offline-intent replay, and privacy-first footprint.

## Operating Context

- Used on Android phones and tablets (landscape / foldables / tablets use an adaptive layout) connected to TOZO AeroSound 3 earbuds over BLE.
- Controls are also reachable from Android Quick Settings tiles for Noise Control and Game Mode without opening the app.
- Works across disconnected states: intents are queued and replayed on connect, and the app reconnects on Bluetooth enable / app resume.
- Development workflow: Gradle Kotlin DSL (`./gradlew testDebugUnitTest`, `assembleDebug`, `assembleRelease`), release APK built locally with local signing and installed via sideload / ADB (no Play Store claim).
- Protocol reference: JieLi SoC profile, service `0xB610`, TX `0xB611`, RX `0xB612`; packet framing is opcode + length + payload + checksum (`sum(payload) % 256`); gains encode as `round(gainDb * 10)`.
- Versioning follows SemVer 2.0.0 with `versionCode = MAJOR * 10000 + MINOR * 100 + PATCH`; every feature or fix is logged under `[Unreleased]` in `CHANGELOG.md`.

## Capabilities and Constraints

**Capabilities**
- Hardware telemetry: left/right battery levels, firmware revision, ANC/game-mode state, and the current 10-band DSP curve on connection.
- 10-band studio equalizer: -10.0 dB to +10.0 dB per band (31 Hz – 16 kHz) with tactile faders/steppers, haptics, 6 curated audiophile presets (`Reference Flat`, `Harman Target`, `Diffuse Field`, `Vocal Clarity`, `Warm Punch`, `Custom`), and custom curve persistence.
- Noise isolation profiles: ANC, Transparency, Leisure, Wind Reduction, Normal; persisted to NVRAM via a two-step hardware write.
- Low-latency Game Mode (45 ms synchronous buffer).
- Touch gesture remapping for left/right earbuds (single, double, triple, long press; 9 actions).
- Direct DSP reset and earbud power-off (with confirmation).
- Quick Settings tiles for Noise Control and Game Mode using the singleton BLE manager.
- Appearance: System Default / Light / Studio Dark / Pure AMOLED, Dynamic Color (Android 12+), 5 curated palettes, global haptic feedback setting.
- Adaptive phone/tablet layout; unit tests for packet serialization, presets, preferences, theme tokens, and view-model cooldowns.

**Hard technical constraints**
- Scope is TOZO AeroSound 3 only.
- Android min SDK 26 (Android 8.0), compile/target SDK 36; Kotlin 2.0 on JVM 21; Jetpack Compose + Material 3; Navigation 3 (`NavKey`, `NavDisplay`, `entryProvider`) — never Navigation 2.x.
- Zero analytics, ads, Firebase Analytics, or third-party tracking SDKs.
- No background battery drain; BLE links are on-demand.
- Release APK under 1.5 MB via R8 full-mode shrinking and resource shrinking.
- `TozoBleManager` is the single source of truth for device state; UI consumes state through `MainScreenViewModel`.
- BLE command safety: serialized GATT writes, cooldown guards (400 ms noise profile, 450 ms game mode, 100–300 ms EQ) to prevent register freeze; verify packet order/checksum against `docs/BLE_PROTOCOL.md`.
- Unstable/seam note: EQ preset selection/custom gains currently live partly in Compose state; applied curve is `TozoBleManager.currentEq`.

## Brand Commitments

- Name: **TOZO Control** (Unofficial), package `com.ourkode.tozocontrol`.
- Unofficial community project — not affiliated with, authorized, or endorsed by TOZO Inc.; "TOZO" is a trademark of its owner.
- License: GNU General Public License v3.0 (GPL-3.0).
- Personality: utilitarian "Studio Audio Console" — direct hardware control with honest feedback; no decorative fluff, no fake telemetry charts, no unneeded animations. The visual system is documented separately in `DESIGN.md`.
- English is the canonical UI copy language.

## Evidence on Hand

- `docs/BLE_PROTOCOL.md` — reverse-engineered BLE protocol specification.
- `docs/BUILDING.md` — build, test, and install instructions.
- `docs/ARCHITECTURE.md` — layer map, contracts, known EQ seam.
- `DESIGN.md` — existing visual design system (colors, type scale, motion).
- `CHANGELOG.md` — released feature history (v1.0.0 → v1.5.1).
- `VERSIONING.md`, `CONTRIBUTING.md` — release/versioning rules.
- `LICENSE` — GPL-3.0 text.
- Source and tests under `app/src/main/` and `app/src/test/` (including `AudiophilePresetTest`, `MainScreenViewModelTest`, `AppPreferencesRepositoryTest`, `HapticHelperTest`).
- Vector adaptive launcher icon and Quick Settings tile drawables under `app/src/main/res/`.
- Absent (do not fabricate): user testimonials, press coverage, user-research data, pricing, download/install metrics.

## Product Principles

1. **Hardware truth first.** The UI reflects real earbud state and verified hardware commands; never simulate telemetry or fake success.
2. **Privacy and lightness by default.** No analytics, ads, tracking, or background drain; stay under a 1.5 MB release APK.
3. **Protect the hardware link.** Serialize GATT writes, respect rate-limit cooldowns, validate checksums, and persist settings correctly (NVRAM + offline replay).
4. **Open and unofficial.** Community-driven, GPLv3, transparent about non-affiliation with TOZO Inc.
5. **Accessible, direct control.** Every control has a 48dp target, clear semantics, and honest feedback on phones and tablets alike.

## Accessibility & Inclusion

- WCAG AA type sizing; Material 3 type scale.
- 48x48dp minimum touch targets for all interactive controls.
- Layouts withstand 1.3x–1.5x font scaling without label clipping.
- Semantics: `Role.Button`, `Role.Tab`, `Role.RadioButton`, and `contentDescription` on controls.
- Optional global haptic feedback setting; supports RTL (`android:supportsRtl="true"`).
- Supports Android 8.0+ (API 26+).
