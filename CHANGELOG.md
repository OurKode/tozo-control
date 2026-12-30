# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.0.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [1.7.1] - 2026-12-30

### Changed
- Replaced hand-drawn Canvas UI icons in `StyleIcons.kt` with 17 bundled Material Symbols VectorDrawables in adaptive variants (`Rounded` for Material 3, `Sharp` for Waybill and Studio Deck), with RTL `autoMirrored` on navigation arrows.
- Combined Quick Settings tile flow collectors with `combine(...).distinctUntilChanged()` on `Dispatchers.Main.immediate`.

### Fixed
- Serialized `TozoBleManager` BLE writes through a single FIFO `Channel` guarded by `sendMutex`, re-validating the active `BluetoothGatt` session after rate-limit delays, and cancelling `flushJob`/`retryScanJob` and draining queued commands on disconnect or simulation switch.
- Switched `AppPreferencesRepository.settings` and `TozoBleManager.eqSyncRevision` to atomic `MutableStateFlow.update`, made pending noise/game intents `AtomicReference`, and marked cross-thread `Job`/simulator flags `@Volatile`.
- Guarded `AppUpdater` job launches and cancellation state updates with `jobLock` + job identity checks so `discardDownloadedApk()` is never overwritten by a cancelling download, and added `ensureActive()` checks across redirect hops.
- Extracted `ControlCooldownGate` with `compareAndSet` and `finally` cleanup so cancellation cannot leave control cooldowns stuck pending, and removed redundant `viewModelScope.launch` wrappers in `MainScreenViewModel`.

## [1.7.0] - 2026-12-27

### Added
- Added on-demand in-app OTA updates via GitHub Releases (`OurKode/tozo-control`) in **Settings → Updates** with HTTPS host allowlisting, size/SHA-256 verification, package ID and signing key checks, and cache-scoped `FileProvider` install handoff.
- Added selectable whole-app interface styles: **Waybill** (flat ruled sheet), **Material 3** (rounded tonal cards, asymmetric 2+3 noise cards, pill navigation bar, vertical EQ sliders, optional Android 12+ Dynamic Color), and **Studio Deck** (machined console panels, 10-segment battery meters, 2×2 touch patchbay, 20-segment 0.5 dB LED EQ rack, floating dock).
- Added four curated color editions alongside `Waybill` (`Blueprint`, `Archive`, `Studio`, `Monograph`) with Light, Dark, and true-black AMOLED `#000000` support and WCAG AA contrast.
- Redesigned **Settings** into a categorized hub (`Appearance`, `Controls & Feel`, `Updates`, `Debug` in debug builds, `About`) with focused sub-pages and wireframe interface style previews.

### Fixed
- Upgraded Material 3 EQ sliders to a Canvas bipolar track with `+10 / 0 / -10 dB` guide lines, auto-scrolling preset chips, lifted AMOLED tonal surfaces, and monochrome Focus Mode navigation colors.
- Replaced subtle Material 3 battery readouts with prominent twin `L` / `R` battery cards visible in both normal and Focus Mode, and removed the duplicate device header.
- Fixed Studio Deck EQ LED resolution so every `-0.5 DB` and `+0.5 DB` step shows a half-lit segment across 20 `1.0 dB` segments around `0 dB`, made the EQ summary preview bipolar, and fixed truncated dock labels (`CONTROLS / EQ / SETTINGS`).
- Remapped haptic feedback to hardware-supported `CLICK` and `TICK` constants and added detent ticks on EQ fader drags, steppers, side tabs, and Settings back navigation.
- Added per-app network/firewall block detection during OTA checks with a direct **App info** action.
- Equalized Material 3 `ANC` / `Transparency` noise card heights at `1.3×` font scale.
- Added BLE MTU 512 negotiation with timeout fallback and split 24-byte EQ notification reassembly.

## [1.6.0] - 2026-12-20

### Added
- Added the Dispatch Waybill design system: thermal paper, carbon ink, stamp red and routing blue tokens with first-class Paper, Carbon dark, and AMOLED `#000000` schemes in `Color.kt` and `Theme.kt`.
- Added a fixed four-cell waybill strip at the top of Controls (LINK/MODE, LEFT, RIGHT, GAME) that restyles in place from live BLE state, plus a five-cell ruled noise grid, Game Mode row, and Equalizer summary with a mini curve and coded preset strip.
- Added Navigation 3 destinations for Controls, Equalizer, and Settings with a bottom navigation bar on compact widths, a 92dp navigation rail at widths `>= 600dp`, and a two-column Controls/Equalizer workspace only at expanded widths `>= 840dp`.
- Added an interactive 10-band Equalizer destination over a real ±10 dB grid with preset strip, band selector, fixed ±0.5 dB / 0 dB steppers, Apply / Reset Flat actions, and hardware sync stamp.
- Added `MainScreenController` to hoist shared BLE and EQ state across Controls, Equalizer, and Settings while preserving cooldowns, offline intent replay, NVRAM persistence, and EQ sync revision handling.
- Added safe preference migration for legacy theme values (`AMOLED` loads as Dark with AMOLED enabled) and legacy palette/dynamic-color keys are ignored without crashing.
- Added a persisted **Focus Mode** toggle in Settings that hides the telemetry strip, EQ preview plots, helper captions, and footer, compacts device/header blocks, and uses neutral ink fills instead of stamp red for selected states so the app stays calm and function-first.
- Added a debug-only **Simulate Earbud** toggle under Settings → DEBUG. Debug builds can fake a linked AeroSound 3 (battery, firmware, noise modes, Game Mode, EQ sync, touch mappings, disconnect/reconnect, and power off) entirely in memory without Bluetooth I/O; the release source set compiles the simulator out and hides the toggle.

### Changed
- Rebuilt Controls, Equalizer, Settings, and navigation chrome around edge-to-edge hairline-ruled sections with square geometry, condensed system display type, monospace telemetry, and 48dp touch targets.
- Replaced the old Settings theme UI with System/Light/Dark rows, an AMOLED toggle, haptic feedback, and About rows.
- Added short, state-led motion: selected cells, preset chips, nav cells, theme rows, waybill readings, and the EQ curve crossfade in 150–180 ms; Focus Mode chrome collapses/expands vertically in 240/170 ms; all custom transitions become an instant cut when Android's Remove animations setting is on.
- Updated unit tests for the three theme modes, AMOLED token mapping, navigation keys, typography ramp, and legacy theme resolution.

### Fixed
- Applied the design critique fixes across every screen: theme rows now end in an outlined `SELECT` stamp instead of an empty square; non-navigation segmented options (presets, bands, earbud side, noise modes) expose `Role.RadioButton` in selectable groups instead of `Role.Tab`; disabled Apply meets AA contrast and keeps its reason caption in Focus Mode.
- Replaced Material pill switches with the square `WaybillSwitch` in Settings and Game Mode; removed the Equalizer's redundant Material slider and PREV/NEXT row, auto-scrolled preset/band strips to the active item with edge fades, and added an accessible curve summary to the EQ graph.
- Raised all monospace micro-labels from 9–10sp to an 11sp floor (nav labels, waybill fields, noise cells, EQ axis/band labels, touch tags, footer, captions).
- Reduced duplicated chrome: removed the top-right Settings button and repeated model name from the brand bar, removed the wide-rail brand label, and made Settings a clean top-level screen without a back arrow or breadcrumb; fixed the Settings subtitle to match its sections.
- Refined layout adaptation: the Equalizer summary plot scales from 88dp to 124dp so its preset title and OPEN EQ action stay unclipped on narrow phones, the equalizer graph labels cap at 1.2× font scale while titles and settings rows wrap cleanly at 1.3×, and the side-by-side workspace waits for 840dp instead of clipping at 600dp.
- Added plain edit cues and offline guidance to touch-control rows, redesigned the touch-action picker with grouped actions, radio selection, a CURRENT marker, and cancel; added a confirmation dialog for RESET DSP and a clickable GPL-3.0 license/source dialog plus inline noise-mode and touch-help captions.
- Rewrote raw BLE scan/connect/disconnect errors as plain next-step messages with retry or Bluetooth-settings actions; redrew nav icons on one squared stroke grid, replaced the launcher wordmark with an original console mark, and redrew the Quick Settings tile icons in the same stroke language.
- Fixed the Equalizer preset and band strip edge fades: the fade boxes were measured against the unbounded scroll height and rendered 0dp tall, letting clipped chips and cells hit the screen edge; both strips now fade on the leading and trailing edges when they can scroll.
- Stabilized the Controls device heading so an unlinked or disconnected screen shows `TOZO AEROSOUND 3` instead of dropping the `TOZO` prefix and shifting the title layout.
- Completed Dispatch Waybill polish pass: added tabular numerals (`tnum`) to `WaybillValueStyle`, made `WaybillSwitch` support non-interactive embedding inside full-row `.toggleable` rows (Settings toggles and Game Mode) with Focus Mode ink fills and aligned 16dp gutters, added landscape `displayCutoutPadding()` on the rail shell, switched `NoiseSection` cells to `.selectable` with a trailing `InkRule()`, animated `EarbudTab` and `BandCell` color transitions, fixed the EQ `selectedFreqLabels` Focus Mode cache and initial `down.consume()` drag handling, quieted Focus Mode headers/captions/markers and `EqualizerSummarySection`'s spec label, paired unsynced EQ caption color with its amber stamp, standardized the touch-control outer border to ink, and applied `RectangleShape` to dialog `TextButton`s.
- Fixed slow BLE linking in `TozoBleManager`: added a 3.5s `connectGatt()` timeout with a single bounded fallback scan (preventing 20–30s hangs and infinite retry loops), reused already-connected system GATT devices before falling back to saved/bonded MACs, requested `CONNECTION_PRIORITY_HIGH` during handshake (restored to `BALANCED` after telemetry), and prioritized initial read-only telemetry queries (Battery, Active Noise, Game Mode first) with 90ms pacing while keeping writes at 180ms.
- Fixed truncated 24-byte EQ notifications on 20-byte default BLE MTU links: requested `requestMtu(512)` before service discovery (with a 600ms fallback) and added `NotificationReassembler` with 500ms stale-buffer expiry so split EQ responses reassemble and pass checksum verification cleanly.

### Removed
- Removed Dynamic Color and the five manual Material 3 palettes from the Settings UI and theme repository API (`ColorPalette`, `setPalette`, `setDynamicColor`).
- Removed the old card-based dashboard layout and spring/pill selection animations in favor of minimal functional state changes.
- Removed the Equalizer's fine Material slider, PREV/NEXT band buttons, and the Material pill switches.
- Removed the `POWER OFF` device action and `powerOff()` API after hardware testing on AeroSound 3 `v0.0.6` confirmed opcode `0x1010` is rejected with a 3-byte NACK.

## [1.5.1] - 2026-12-09

### Fixed
- Guarded `TozoBleManager` `init` registration ordering, `BluetoothDevice.name` `SecurityException` paths on Android 12+, stale GATT callbacks, and coroutine job cancellation on `disconnect()`.
- Added NVRAM/verify job cancellation in `TozoBleManager` and hardware cooldown guards (400 ms / 450 ms) in `TozoNoiseTileService` and `TozoGameModeTileService`.
- Fixed `InteractiveGraphicEq` drag state (`rememberUpdatedState`), prevented offline launch from overwriting saved `active_preset`, clamped `setEqGains` to `[-10.0, +10.0]` dB, and added `ON_RESUME` BLE permission check.
- Replaced hardcoded `v1.4.0` string in `SettingsScreen` with dynamic `PackageManager` version lookup and prevented duplicate `Settings` pushes on the Navigation 3 backstack.

### Changed
- Moved `InteractiveGraphicEq` spring animation reads to Canvas draw phase with reusable coordinate buffers and debounced `SharedPreferences` writes during EQ drag.
- Unified `SettingsScreen` and `AppPreferencesRepository` labels to concise English.
- Added accessibility semantics (`Role.Button`, `Role.Tab`, `Role.RadioButton`, and `contentDescription`) and 48dp minimum touch targets on `EqualizerPanel` and `TouchControlsPanel` controls.
- Synced `SystemBarStyle` in `MainActivity` with the active theme mode and aligned `DESIGN.md` color tokens with `Color.kt`.

### Security
- Hardened `TozoBleManager` with `RECEIVER_NOT_EXPORTED`, 4-byte `WOER` BLE scan marker, and incoming packet checksum validation.
- Set `allowBackup="false"` in `AndroidManifest.xml`, narrowed R8 rules with `Log` stripping in release builds, and removed default debug signing from `release` buildType.

### Removed
- Removed GitHub Actions CI/CD workflow (`.github/workflows/build.yml`).
- Removed unused `DataRepository.kt` template and unreferenced `res/xml` backup rule templates.

## [1.5.0] - 2026-10-25
### Added
- Curated 6 Professional Audiophile EQ Curves replacing 20 generic factory genre presets:
  - `Reference Flat`: Pure neutral studio monitor baseline without frequency coloration.
  - `Harman Target`: Calibrated in-ear research target with natural sub-bass shelf and pinna compensation.
  - `Diffuse Field`: DF-neutral curve tailored for analytical listening and spacious soundstage.
  - `Vocal Clarity`: Optimized dialogue intelligibility and acoustic vocal separation without harshness.
  - `Warm Punch`: Analog tube-style warmth with rich sub-bass punch and fatigue-free upper mids.
  - `Custom`: Fully adjustable 10-band hardware registers.
- Dedicated unit test suite `AudiophilePresetTest.kt` validating 10-band hardware bounds and backward-compatibility aliases.
- Dedicated Material 3 Customization & Settings screen (`SettingsScreen`) integrated into Jetpack Navigation 3 (`Settings : NavKey`).
- Adaptive 2-column studio grid layout in `SettingsScreen` for screens >= 640dp (tablets, foldables, landscape).
- Directional shared-axis horizontal slide and fade transitions for mobile tab navigation (`SegmentedModeSelector`).
- Animated selection dot indicator with expand/shrink visibility inside `PresetPill`.
- Dedicated `FrequencyBandPill` with smooth animated color morphing on band switches.
- Comprehensive M3 theme modes: System Default, Light Mode, Studio Dark Mode, and Pure AMOLED (0-nit black canvas with dark card surfaces for OLED battery savings).
- Five curated Material 3 color palettes: Editorial Utilitarian, Oceanic Cobalt, Forest Emerald, Sunset Amber, and Cyber Amethyst.
- Dynamic Color (Material You) toggle switch for Android 12+ (API 31+) with fallback to curated palettes.
- Global Haptic Feedback setting and composition local (`LocalHapticEnabled`) with tactile toggling on 10-band equalizer sliders and steppers.
- Accessible Settings button (`SettingsIconButton`) on top app bar replacing simple theme switcher.
- Unit test coverage for `AppPreferencesRepository`, theme modes, palette presets, and AMOLED transformation.
- Dedicated Monospace telemetry and hardware register tokens (`TelemetryValueStyle`, `TelemetryLabelStyle`) in `Type.kt` ensuring stable, jitter-free slider dB and frequency displays.

### Changed
- Production hardening against errors, edge cases, and accessibility:
  - Guarded Navigation 3 backstack (`backStack.size > 1`) against empty-stack pops on root back gesture.
  - Implemented Bluetooth disabled error recovery: surfaces red status indicator and 1-tap "Enable BT" shortcut to system Bluetooth settings.
  - Replaced fixed container heights on `NoiseModeTile` and `SegmentedModeSelector` with `defaultMinSize` to prevent label clipping under 1.3x–1.5x font scale.
  - Hardened `TouchSlotRow` with full 48dp clickable row touch target.
  - Bound and defensively clamped equalizer drag coordinates and tooltip badge offsets against small viewports.
- Standardized all interactive touch targets to WCAG/Material 3 48x48dp minimum (`SettingsIconButton`, `BackIconButton`, Equalizer steppers, and Prev/Next buttons).
- Added tactile haptic feedback (`performIf`) to tab navigation, preset pills, noise mode tiles, and settings radio items.
- Smoothed battery gauge level transitions with animated bar colors reflecting semantic warnings without flicker.
- Replaced abrupt selection cuts in `SettingsScreen` and `SegmentedModeSelector` with `animateColorAsState` transitions.
- Flattened battery telemetry cards (`EarbudBatteryPod`) removing nested card-in-card borders for a cleaner visual hierarchy.
- Virtualized 21 equalizer preset pill chips into a keyed `LazyRow` with hoisted `PresetPill` composables, eliminating redundant animation recomposition loops.
- Optimized `InteractiveGraphicEq` Canvas rendering to 0 allocations per frame by reusing Path objects (`curvePath`, `fillPath`) and caching pre-measured text layouts (including all 41 dB tooltip badges).
- Polished `SettingsScreen` and `MainScreen` copy per antislop copywriting standards: removed bureaucratic loanwords and artificial phrasing in favor of direct, human Indonesian labels.
- Completed the full Material 3 typography scale in `Type.kt` (`titleSmall`, `bodySmall`, `labelLarge`, etc.) with tuned line-height and letter-spacing.

### Fixed
- Fixed Bluetooth state desync and infinite "Enable BT" settings loop:
  - Added live hardware adapter checks in `MainScreen` and `TopDeviceBar`, preventing stale `"Bluetooth is disabled"` status from locking the button in "Enable BT" state.
  - Implemented automatic Bluetooth state listener (`BroadcastReceiver`) in `TozoBleManager` for `ACTION_STATE_CHANGED` and `ACTION_ACL_CONNECTED` to instantly clear errors and connect upon Bluetooth activation.
  - Added automatic reconnection on `Lifecycle.Event.ON_RESUME` when returning to the app with Bluetooth active.
  - Expanded BLE scan MAC address prefix filters to support all TOZO hardware OUIs (`94:4B:F8`, `00:42`, `E8:07`, `70:C9`).
- Fixed screen-filling layout bug in `SegmentedModeSelector` by bounding the row container to a fixed `height(48.dp)` and assigning `weight(1f)` to `AnimatedContent`, preventing the navigation tabs from consuming the entire screen.
- Fixed `StackOverflowError` crash when pressing tactile Equalizer band and stepper buttons by properly delegating haptic feedback through `HapticFeedback.performIf` without recursive looping.

## [1.4.0] - 2026-10-23
### Added
- Quick Settings Tiles for Android notification shade: `TozoNoiseTileService` (cycling ANC, Transparency, Normal) and `TozoGameModeTileService` (toggle 45 ms low latency).
- On-demand BLE GATT link execution within tile lifecycle, maintaining zero background battery drain.
- Thread-safe singleton accessor `TozoBleManager.getInstance()` synchronized across UI ViewModels and system TileServices.
- Dynamic Color (Material You) theme support for Android 12+ (API 31+) with fallback to Warm Editorial and Studio Dark schemes.
- Material 3 Expressive spring motion physics for tactile 10-band equalizer curve interpolation and preset morphing.
- Smooth animated color state transitions for noise cancellation mode tiles and equalizer preset pills.
- Comprehensive design specification in DESIGN.md detailing identity, typography, telemetry colors, and motion dials.

### Fixed
- Fixed Quick Settings Tiles interaction when app is killed or removed from Recents by avoiding `STATE_UNAVAILABLE` and executing queued mode commands on connection.
- Fixed unnecessary app reconnection by preserving cached MAC address across disconnect events and prioritizing verified GATT MAC over bonded audio MACs.
- Fixed Quick Tile label to directly display active noise profile ("ANC", "Pass", or "Normal") with responsive connection subtitle.
- Removed premature BLE GATT teardown from ViewModel `onCleared()` to allow background Quick Tiles to operate seamlessly.
- Fixed TWS state desync when reopening app from Recents by handling `onDescriptorWrite` callback before sending queries and refreshing telemetry on app resume.
- Shortened device sub-header to clean MAC display and simplified Equalizer, Noise Control, and Game Mode subtitles per antislop copywriting standards.
- Redesigned Equalizer controls into prominent tactile buttons: 10-band interactive button strip, tactile stepper buttons (-0.5 dB, 0 dB, +0.5 dB), slider scrubber, Prev/Next navigation, and elevated preset pill chips.


## [1.3.0] - 2026-10-16
### Added
- Expanded Studio Equalizer preset collection from 5 to 20 authentic TOZO hardware curves extracted from `DeviceValueContainer`:
  - Added Pop, Rock, Classical, Jazz, Vocal, Electronic, Hip-Hop, R&B, Dance, Deep, Blues, Metal, Piano, Podcast, Bass -, Treble -, and preserved Flat, Bass +, Treble +, and Acoustic.
  - Full backward compatibility alias preservation for previously stored custom profile names.

### Added
- Reverse-engineered TOZO AeroSound 3 (`CA0D` / JieLi SoC) command protocol integration:
  - Touch gesture remapping for Left and Right earbuds (Single, Double, Triple, Long Press with 9 configurable actions).
  - Direct hardware DSP EQ Reset command (`0x100C`) and Earbud Power Off (`0x1010`) with confirmation safety dialog.
  - Autonomous event synchronization for battery (`0x200E`), ANC (`0x2011`), transparency (`0x2010`), wind (`0x2013`), leisure (`0x2014`), game mode (`0x200F`), and DSP EQ (`0x2012`).
- Unit test suite verifying packet framing, checksum calculation, and touch serialization.

### Changed
- Updated GATT Service UUID to authentic JieLi profile `0000b610-0000-1000-8000-00805f9b34fb`, TX `0xB611`, and RX `0xB612`.
- Enhanced BLE scan matching to recognize TOZO AeroSound manufacturer data frames (`WR`/`WOER` marker).

### Fixed
- Fixed noise cancellation mode persistence across reconnects: added `SET_DSP_BOOT_UP_ANC_MODE` (`0x1011`) for hardware NVRAM storage (`isRememberType`) and migrated reconnect query to 5-mode status register `GET_DEVICE_ANC_MODE` (`0x0028`).

## [1.1.1] - 2026-09-27
### Changed
- Replaced 10-band vertical fader rack with an interactive graphic equalizer spline curve.
- Eliminated horizontal scroll and overflow, ensuring all 10 frequency bands are visible across all phone viewport widths.
- Added companion precision fine-tuning control strip with band navigation and step buttons.

## [1.1.0] - 2026-09-27
### Added
- Segmented mode navigation separating quick controls from the studio equalizer on phone screens.
- Adaptive 2-column studio layout for tablets, foldables, and landscape orientations.
- Tactile haptic feedback when adjusting 10-band equalizer faders.
- Dynamic package version display in the application footer.
- Automated unit testing and optimized release APK artifact generation in GitHub Actions workflow.

### Changed
- Replaced desktop keyboard indicators with mobile-native touch controls and accessible tap bounds.
- Restructured noise isolation profiles into a 48dp touch-target grid with readable typography.
- Upgraded typography scale to clean system sans-serif with accessible type sizes (WCAG AA).
- Synchronized versioning documentation across CONTRIBUTING.md and VERSIONING.md.

### Performance
- Enabled R8 full-mode bytecode shrinking and resource shrinking, reducing release APK size from 11.5 MB to 1.02 MB.

## [1.0.0] - 2026-09-23
### Added
- Native Jetpack Compose UI with dark and light theme support.
- Reverse-engineered BLE 5.3 protocol communication with TOZO earbud hardware.
- Real-time battery telemetry readout for left and right earbuds.
- Active Noise Cancellation (ANC) mode switching: Normal, ANC, Transparency, Leisure, and Wind Reduction.
- Low-latency Game Mode toggle with rate-limited hardware transmission.
- 10-band hardware DSP Equalizer (-10.0 dB to +10.0 dB) with hardware synchronization, built-in presets (Flat, Bass Boost, Treble Boost, Vocal Focus, Acoustic), and custom curve persistence.
- Vector adaptive icon benchmarked on minimalist TOZO branding.
- GitHub Actions CI/CD workflow for automated compilation and release artifact generation on tags.
