# Architecture Map

Orientation for anyone (human or agent) about to change code here. Read the
section for the layer you are touching, not the whole file.

All source lives under `app/src/main/java/com/ourkode/tozocontrol/` unless noted.

## 1. Layers and data flow

```
MainActivity
  └─ AppPreferencesRepository          (theme/style/edition/dynamic/haptics/focus, SharedPreferences)
  └─ AppUpdater                        (on-demand GitHub Releases APK updater, zero background polling)
  └─ TOZOControlTheme(...)
       └─ MainNavigation               (Navigation 3 back stack, 3 style-aware nav shells)
            ├─ MainScreen              (dispatches Waybill / Material 3 / Studio Deck)
            │    ├─ MainScreenController & MainSharedState
            │    └─ MainScreenViewModel
            │         └─ TozoBleManager  ← single source of truth for device state
            └─ Settings hub + 5 sub-pages (Appearance, Controls & Feel, Updates, Debug, About)
```

Everything is one-way:

- **Device state** flows up: `TozoBleManager` → `StateFlow` → `MainScreenViewModel` → Compose.
- **Intent** flows down: Compose callback → `MainScreenViewModel` → `TozoBleManager` → GATT write.
- Compose never touches `BluetoothGatt`, never builds a packet, never writes a characteristic.

## 2. File map

| File | Role |
|---|---|
| `MainActivity.kt` | Entry point. Owns `AppPreferencesRepository` and `AppUpdater`, applies `TOZOControlTheme`, hosts `MainNavigation`. |
| `Navigation.kt` | `MainNavigation` composable: `rememberNavBackStack(Main)`, `NavDisplay`, `entryProvider`, plus style-aware nav shells (Waybill bar/rail, Material 3 `NavigationBar`/`NavigationRail`, Studio Deck floating dock/rail). |
| `NavigationKeys.kt` | `@Serializable` `NavKey` destinations: `Main`, `Equalizer`, `Settings`, `SettingsAppearance`, `SettingsBehavior`, `SettingsUpdates`, `SettingsDebug`, `SettingsAbout`. |
| `data/TozoBleManager.kt` | The hardware layer. Singleton via `getInstance(context)`. Owns the GATT connection, scan, packet framing, command queue, MTU notification reassembly, and every device `StateFlow`. |
| `data/AppPreferencesRepository.kt` | Singleton over SharedPreferences (`tozo_prefs`). Exposes `settings: StateFlow<AppSettings>` including `AppThemeMode`, `AppInterfaceStyle`, `AppAppearance`, `dynamicColorEnabled`, `amoledEnabled`, `focusModeEnabled`, `hapticEnabled`, and debug simulation. |
| `data/OtaModels.kt` | Pure JVM-testable OTA types and helpers: SemVer comparison, HTTPS GitHub host allowlist, SHA-256 digest parsing, APK asset selector, filename sanitization, byte formatter. |
| `data/AppUpdater.kt` | Singleton on-demand GitHub Releases updater (`OurKode/tozo-control`): HTTPS-only downloads, manual redirect validation, size/SHA-256/package/signature verification, `ConnectivityManager` per-app block detection, `FileProvider` install handoff. |
| `ui/main/MainSharedState.kt` | Shared BLE/EQ UI state hooks, noise-mode metadata, touch-action groups, and style-aware Reset DSP / Touch Picker dialogs. |
| `ui/main/MainScreen.kt` | Dispatches between the incumbent Dispatch Waybill screens, `Material3MainHost`, and `DeckMainHost`. Also exports `PRESET_MAP` / `PRESET_NAMES` / `FREQ_LABELS`. |
| `ui/main/styles/Material3MainScreens.kt` | Rounded tonal Material 3 Controls, twin L/R battery cards, asymmetric 2+3 noise cards, and 10-band Canvas bar EQ. |
| `ui/main/styles/DeckMainScreens.kt` | Studio Deck machined console Controls, 10-segment L/R battery meters, 5-key rocker bank, 2×2 touch patchbay, and 20-segment (0.5 dB half-step) LED rack EQ. |
| `ui/main/MainScreenViewModel.kt` | Thin adapter over `TozoBleManager`: re-exports its flows as properties and enforces per-control cooldowns. |
| `ui/settings/SettingsScreen.kt` | Categorized Settings Hub and 5 focused sub-pages (`Appearance`, `Controls & Feel`, `Updates`, `Debug`, `About`), rendered natively in the active Interface Style. |
| `theme/Theme.kt` | `TOZOControlTheme`, `LocalInterfaceStyle`, Material 3 Dynamic Color overlay, rounded/bevel/square `Shapes`, and `LocalHapticFeedback` override mapping Compose types to native `VIRTUAL_KEY` / `SEGMENT_TICK`. |
| `theme/Color.kt`, `theme/Type.kt` | Curated Light/Dark/AMOLED edition tokens (all verified >= 4.5:1 WCAG AA), tonal surface container steps, and system type ramps. |
| `theme/StyleIcons.kt` | Bundled Material Symbols VectorDrawable icon map (`Sharp` for Waybill/Studio Deck, `Rounded` for Material 3) for navigation, Settings categories, and noise modes. |
| `service/TozoGameModeTileService.kt` | Quick Settings tile. Uses `TozoBleManager.getInstance(context)` — never constructs its own manager. |
| `service/TozoNoiseTileService.kt` | Quick Settings tile, same rule. |

Tests live in `app/src/test/` (JVM) and `app/src/androidTest/` (instrumented).
`AudiophilePresetTest` asserts the invariants of `PRESET_MAP` — changing a preset
curve or its name is a test-breaking change, by design.

## 3. Contracts worth not breaking

**State ownership.** `TozoBleManager` is the only owner of device state.
`MainScreenViewModel` does *not* copy flows into its own `MutableStateFlow`; it
aliases them (`val isConnected = bleManager.isConnected`). The only VM-owned
state is `isNoisePending` / `isGameModePending` / `isEqPending`. Adding a
duplicated state copy here would create two sources of truth.

**Cooldown guard pattern.** The VM is where rate limiting lives, not the manager:

```kotlin
fun setGameMode(enable: Boolean) {
    if (_isGameModePending.value) return   // drop the event, do not queue it
    gameJob?.cancel()
    _isGameModePending.value = true
    gameJob = viewModelScope.launch {
        bleManager.setGameMode(enable)
        delay(450)                          // hardware needs this much air
        _isGameModePending.value = false
    }
}
```

Cooldowns: 450 ms game mode, 400 ms noise profile. Apply the same shape to any
new control that hits a hardware register.

**Offline command queue.** If the earbuds are not connected, `TozoBleManager`
stores the intent in `pendingNoiseMode` / `pendingGameMode`, calls `connect()`,
and replays it after the link comes up (`flushPendingAndQueryTelemetry`). New
controls that need to work when disconnected should follow this pattern rather
than silently no-op.

**Two-step hardware writes.** Some commands are a pair. `setNoiseMode` sends the
live DSP switch, then 120 ms later the NVRAM persist command (`bootHexCmd`) so
the setting survives a reconnect. Do not collapse these into one packet.

**Packet framing.** `buildPacket(opcode, payload)` = opcode + length byte +
payload + checksum, where checksum is `(sum(payload) % 256).toByte()`. Gains are
`round(gainDb * 10)`. Verified against `docs/BLE_PROTOCOL.md` — do not reorder bytes
without a captured trace.

## 4. Known seam

EQ state is split across layers:

- The *applied* hardware curve is `TozoBleManager.currentEq`.
- The *selected preset name* and custom gains are Compose state in
  `MainScreen.kt`, persisted under `active_preset` / custom keys in the same
  SharedPreferences file.

So a preset can be persisted while the applied curve is not yet pushed to the
device. When touching EQ, check both sides. Unifying this into the manager is a
reasonable future refactor but not a safe drive-by change.

## 5. Where to make a change

| You want to… | Touch |
|---|---|
| Add a device command | `TozoBleManager` (+ `docs/BLE_PROTOCOL.md`, + a serialization test) |
| Add a control to the main screen | `MainScreen.kt` → `MainScreenViewModel` (cooldown guard) → `TozoBleManager` |
| Add a screen | `NavigationKeys.kt` → `Navigation.kt` `entryProvider` |
| Add a preference | `AppPreferencesRepository` (`AppSettings` + getter + setter) then thread it through `MainNavigation` |
| Change colours or type | `theme/Color.kt` / `theme/Type.kt`, mirrored in `DESIGN.md` |
| Change a QS tile | `service/*.kt`, always via `getInstance` |
