---
name: TOZO Control
description: Dispatch Waybill control sheet for open-source TOZO AeroSound 3 earbuds.
colors:
  paper: "#EFEEE8"
  paper-tint: "#E4E2D9"
  ink: "#141513"
  muted: "#55584F"
  rule: "#141513"
  hairline: "#BCBAB2"
  red: "#D6331F"
  on-red: "#FFFFFF"
  red-text: "#B32612"
  blue: "#2B4FD8"
  on-blue: "#FFFFFF"
  green: "#0E7A4B"
  amber: "#8A5A00"
  error: "#B32612"
  offline: "#5F625B"
  carbon-paper: "#16181A"
  carbon-paper-tint: "#1F2222"
  carbon-ink: "#E8E6DE"
  carbon-muted: "#A6A79F"
  carbon-hairline: "#343736"
  carbon-red-text: "#FF7A66"
  carbon-blue: "#8CA6FF"
  carbon-on-blue: "#10193C"
  carbon-green: "#4CC38A"
  carbon-amber: "#F2A93B"
  carbon-error: "#FF6B5E"
  carbon-offline: "#9B9C95"
  amoled-paper: "#000000"
  amoled-paper-tint: "#0D0E0E"
  amoled-hairline: "#242625"
typography:
  display:
    fontFamily: "sans-serif-condensed"
    fontSize: "30sp"
    fontWeight: 700
    lineHeight: "32sp"
    letterSpacing: "0.2sp"
  headline:
    fontFamily: "sans-serif-condensed"
    fontSize: "24sp"
    fontWeight: 700
    lineHeight: "28sp"
    letterSpacing: "0.2sp"
  title-large:
    fontFamily: "sans-serif-condensed"
    fontSize: "20sp"
    fontWeight: 700
    lineHeight: "24sp"
    letterSpacing: "0.3sp"
  title-medium:
    fontFamily: "sans-serif-condensed"
    fontSize: "16sp"
    fontWeight: 600
    lineHeight: "20sp"
    letterSpacing: "0.6sp"
  title-small:
    fontFamily: "sans-serif-condensed"
    fontSize: "14sp"
    fontWeight: 600
    lineHeight: "18sp"
    letterSpacing: "0.4sp"
  body-large:
    fontFamily: "sans-serif"
    fontSize: "15sp"
    fontWeight: 400
    lineHeight: "22sp"
    letterSpacing: "0sp"
  body-medium:
    fontFamily: "sans-serif"
    fontSize: "13sp"
    fontWeight: 400
    lineHeight: "18sp"
    letterSpacing: "0sp"
  body-small:
    fontFamily: "sans-serif"
    fontSize: "12sp"
    fontWeight: 400
    lineHeight: "16sp"
    letterSpacing: "0.1sp"
  label-large:
    fontFamily: "sans-serif-condensed"
    fontSize: "13sp"
    fontWeight: 700
    lineHeight: "18sp"
    letterSpacing: "0.8sp"
  label-medium:
    fontFamily: "sans-serif-condensed"
    fontSize: "12sp"
    fontWeight: 600
    lineHeight: "16sp"
    letterSpacing: "0.7sp"
  label-small:
    fontFamily: "sans-serif-condensed"
    fontSize: "11sp"
    fontWeight: 500
    lineHeight: "14sp"
    letterSpacing: "0.6sp"
  waybill-value:
    fontFamily: "sans-serif-condensed"
    fontSize: "24sp"
    fontWeight: 700
    lineHeight: "25sp"
    letterSpacing: "0.2sp"
  waybill-label:
    fontFamily: "monospace"
    fontSize: "11sp"
    fontWeight: 500
    lineHeight: "14sp"
    letterSpacing: "0.8sp"
  telemetry-value:
    fontFamily: "monospace"
    fontSize: "14sp"
    fontWeight: 700
    lineHeight: "18sp"
    letterSpacing: "0.4sp"
  telemetry-label:
    fontFamily: "monospace"
    fontSize: "11sp"
    fontWeight: 500
    lineHeight: "15sp"
    letterSpacing: "0.8sp"
rounded:
  flat: "0px"
spacing:
  hairline: "1dp"
  xs: "4dp"
  sm: "8dp"
  md: "12dp"
  lg: "16dp"
  xl: "24dp"
components:
  waybill-cell:
    backgroundColor: "{colors.paper}"
    textColor: "{colors.ink}"
    typography: "{typography.waybill-value}"
    padding: "9dp 10dp 10dp 10dp"
  waybill-stamp:
    backgroundColor: "{colors.paper}"
    textColor: "{colors.green}"
    typography: "{typography.waybill-label}"
    padding: "4dp 8dp"
  focus-mode-active-cell:
    backgroundColor: "{colors.ink}"
    textColor: "{colors.paper}"
    typography: "{typography.waybill-label}"
    height: "56dp"
  focus-mode-toggle:
    backgroundColor: "{colors.paper}"
    textColor: "{colors.ink}"
    typography: "{typography.title-medium}"
    padding: "10dp 14dp"
  noise-mode-cell:
    backgroundColor: "{colors.paper}"
    textColor: "{colors.ink}"
    typography: "{typography.waybill-label}"
    height: "56dp"
  noise-mode-cell-active:
    backgroundColor: "{colors.red}"
    textColor: "{colors.on-red}"
    typography: "{typography.waybill-label}"
    height: "56dp"
  button-ink:
    backgroundColor: "{colors.ink}"
    textColor: "{colors.paper}"
    typography: "{typography.label-large}"
    rounded: "{rounded.flat}"
    height: "48dp"
  button-outlined:
    backgroundColor: "{colors.paper}"
    textColor: "{colors.ink}"
    typography: "{typography.label-large}"
    rounded: "{rounded.flat}"
    height: "48dp"
  nav-cell:
    backgroundColor: "{colors.paper}"
    textColor: "{colors.muted}"
    typography: "{typography.waybill-label}"
    height: "64dp"
  nav-cell-selected:
    backgroundColor: "{colors.ink}"
    textColor: "{colors.paper}"
    typography: "{typography.waybill-label}"
    height: "64dp"
  settings-theme-row:
    backgroundColor: "{colors.paper}"
    textColor: "{colors.ink}"
    typography: "{typography.title-medium}"
    padding: "10dp 14dp"
  settings-theme-row-selected:
    backgroundColor: "{colors.ink}"
    textColor: "{colors.paper}"
    typography: "{typography.title-medium}"
    padding: "10dp 14dp"
---

# Design System: TOZO Control

## Overview
**Creative North Star: "The Dispatch Waybill"**

TOZO Control is a thermal courier waybill turned into a hardware control sheet: ruled cells, stamped state, zero wasted ink. The app refuses the soft rounded-card dashboard of earbud companions; every reading sits in a hard-edged field, every active control is a solid ink or stamp block, and every section is separated by a rule rather than a floating container.

The world is built from three materials: thermal paper ground, carbon ribbon ink, and rubber stamp ink in courier red and routing blue. Telemetry is monospaced and numeric, controls are condensed caps, and ordinary descriptions stay in Roboto body copy. Paper is the default ground, Carbon is a first-class dark scheme, and AMOLED swaps the ground to true `#000000` while keeping the same rules and ink hierarchy.

Motion is minimal and functional: state changes restyle fixed cells in place, Focus Mode collapses chrome vertically, and no decorative loops, sparks, or fake telemetry are added. Every number on screen comes from the connected earbud registers or a clearly marked unavailable state.

**Key Characteristics:**
- Edge-to-edge hairline-ruled sections with no nested cards.
- A fixed four-cell waybill strip (LINK/MODE, LEFT, RIGHT, GAME) that restyles in place.
- Selected state is always a solid ink or stamp-red block.
- Hard square corners, 1dp/2dp rules, flat surfaces, zero shadows.
- System fonts only: Roboto Condensed, Roboto Mono, and Roboto.

## Colors
A thermal paper field with carbon ink, stamp red for active controls, routing blue for mode/status, and semantic status inks tuned per scheme.

### Primary
- **Stamp Red** (`#D6331F`): Selected noise-mode cells, active preset marks, equalizer curve, and primary switch/apply fill. White text on it meets WCAG AA.
- **Routing Blue** (`#2B4FD8`): Active link/mode reading in the waybill strip and routing accents.

### Neutral
- **Thermal Paper** (`#EFEEE8`): Light background across all screens.
- **Paper Tint** (`#E4E2D9`): Subtle tonal fill for material containers in the light scheme.
- **Carbon Ink** (`#141513`): Primary text, structural rules, selected ink blocks in the light scheme.
- **Muted Ink** (`#55584F`): Secondary labels, unavailable readings, helper copy.
- **Hairline** (`#BCBAB2`): Internal separators between ruled rows.

### Dark and AMOLED
- **Carbon Paper** (`#16181A`): Dark background; paired with **Carbon Ink** (`#E8E6DE`) and **Carbon Hairline** (`#343736`).
- **Dark Status Inks**: red text `#FF7A66`, blue `#8CA6FF`, green `#4CC38A`, amber `#F2A93B`, error `#FF6B5E`, offline `#9B9C95`.
- **AMOLED Paper** (`#000000`): True-black ground; tint `#0D0E0E`, hairline `#242625`, with the same ink and status roles. AMOLED is a ground variant, not an inversion.

### Interface Styles (Whole-App Architectures)
Users can switch the full layout, navigation shell, shape language, typography, switches, and equalizer presentation in **Settings → Appearance → Interface style**:
- **Waybill** (default): Flat `0dp` ruled thermal sheet, fixed 4-cell strip, 5-cell noise bar, solid-ink bottom bar/rail, spline-curve EQ.
- **Material 3**: Rounded `18dp`–`28dp` tonal cards, hero battery card, asymmetric `2 + 3` noise mode cards, pill-indicator `NavigationBar` / `NavigationRail`, native M3 `Switch`, Roboto sans hierarchy, vertical pill EQ faders, optional Android 12+ Dynamic Color.
- **Studio Deck**: Machined `4dp` recessed console wells, split 10-segment L/R battery gauges, numbered 5-key noise rocker bank, `2 × 2` touch patchbay, 10-channel LED-segment EQ rack with `2 × 3` preset matrix, floating inset dock nav bar.

### Editions (Appearance Variants)
All editions preserve Dispatch Waybill typography, square geometry, hairline rules, Focus Mode ink overrides, and Light / Dark / AMOLED `#000000` support, with every text token verified >= 4.5:1 WCAG AA:
- **Waybill** (default): Thermal paper `#EFEEE8`, carbon ink `#141513`, stamp red `#D6331F`, routing blue `#2B4FD8`.
- **Blueprint**: Cyanotype stock `#ECF2F7` / night `#101720`, Prussian ink, cobalt stamp `#1450A3` / `#1A5FBF`, vermilion routing.
- **Archive**: Rag vellum `#F2ECE0` / darkroom `#191511`, espresso ink, rust stamp `#9E3410` / `#B03E17`, deep teal routing.
- **Studio**: Anodized vellum `#EEF0ED` / rack `#121514`, graphite ink, phosphor green stamp `#0D6B44` / `#0F754B`, amber routing.
- **Monograph**: Editorial bond `#F3F3F1` / dark `#151515`, carbon ink, monochrome inverted stamps (`#1C1C1B` / `#EBEBE8`).

### Named Rules
**The Waybill Rule.** Hardware state is read, not decorated: fixed cells hold link/mode, battery, and Game Mode readings and only the ink changes with state.

**The Stamp Rule.** Red is a stamp, not a wash: use `#D6331F` only for active controls, the active preset mark, the EQ curve, and selected states that carry white text.

## Typography
**Display / Label Fonts:** Device `sans-serif-condensed` (Roboto Condensed) for headings, controls, and waybill values. **Body Font:** Roboto system sans for descriptions and dialog copy. **Telemetry Font:** System monospace (Roboto Mono alias) for tabular telemetry, dB, frequencies, stamps, and section labels.

### Hierarchy
- **Display / Headline** (Bold, 30sp/32sp and 24sp/28sp): Device name and destination headers.
- **Title** (Bold/SemiBold, 20sp to 14sp): Section highlights, preset name, settings row titles.
- **Body** (Regular, 15sp/22sp to 12sp/16sp): Descriptions, dialog copy, and legal note.
- **Label** (Bold/SemiBold/Medium condensed, 13sp to 11sp, tracked caps): Buttons, tabs, cells, and navigation.
- **Waybill Value** (Bold condensed, 24sp/25sp): Battery percentages, link/mode codes, Game Mode state, selected dB readout.
- **Waybill / Telemetry Label** (Monospace Medium, 11sp/14sp to 11sp/15sp, 0.8sp tracking): Field names, stamps, register captions, frequency labels, dB axis labels. No monospace label drops below 11sp.

**The Frozen Figure Rule.** Every numeric reading, frequency label, and dB value uses monospace or tabular figures so dragging a band never shifts layout width.

## Layout
Screens are edge-to-edge with 16dp horizontal gutters and vertical rhythm built from 4dp, 8dp, 12dp, 16dp, and 24dp steps. Structural rules are 2dp in carbon ink; internal separators are 1dp in ink or hairline. The compact phone layout uses a bottom navigation bar with three destinations (Controls, Equalizer, Settings) and a 48dp minimum touch target everywhere.

At width `>= 600dp`, navigation becomes a 92dp rail. At `>= 840dp` (expanded width, where both panes have enough room for 48dp targets and legible axis labels), the Controls destination renders a two-column workspace: Controls on the left, 10-band Equalizer on the right, split by a 1dp ink rule; below 840dp, Equalizer stays a single-column destination so nothing clips. The Wide workspace and Equalizer destination share the same hoisted `MainScreenController`, so local EQ state and hardware sync stay in one place.

**The First Viewport Rule.** On a 390×844 phone the brand bar, device block, waybill strip, five-cell noise grid, Game Mode row, and Equalizer summary with its open-EQ action must all sit above the fold.

## Motion
Motion is short, mechanical, and state-led, with no bounce, parallax, or looping decoration. Every animation either confirms a state change or explains the Focus Mode layout change; curve dragging and gain updates stay immediate.

- **State restyle** (150–180 ms, fast-out): selected noise cells, preset chips, nav cells, theme rows, waybill readings, and the EQ curve/node crossfade between ink, stamp red, and paper.
- **Focus Mode collapse** (240 ms enter / 170 ms exit, fast-out): the waybill strip, EQ preview block, helper captions, and footer expand or shrink vertically with a short fade, while the Focus row swaps with a quick fade.
- **Feedback**: Square `WaybillSwitch` and ripple defaults only; the 450 ms Game Mode guard and BLE cooldowns are timing contracts, not visuals.
- **Reduced motion**: when Android's `animator_duration_scale` is 0, all custom transitions cut instantly (no spatial movement), keeping state feedback legible. Implied in `Motion.kt` and observed live.

**The Mechanical Rule.** No bouncy springs, no staggered reveals, no animated telemetry. If motion does not explain a state or layout change, it does not ship.

## Elevation & Depth
No shadows anywhere. Depth is expressed only by rules, ink fills, and surface ground changes between Paper, Carbon, and AMOLED. This is a flat printed sheet; selected cells are solid blocks rather than lifted cards.

**Shadow Vocabulary:** none — use 1dp hairline dividers, 2dp structural rules, and solid ink/stamp fills.

## Shapes
Everything is square: `RectangleShape` and 0dp corners. Buttons, chips, stamps, switches' tracks, dialogs, and canvas nodes are hard-edged rectangles. Borders are 1dp for controls and inner grids, 2dp for stamps and structural rules; selected canvas nodes use a filled red square inside a paper cutout.

## Components
**Brand Bar & Device Block.** Thin ruled brand bar with a single `TOZO CONTROL` label and no duplicate settings action; Settings is reached from the bottom bar or wide rail only. Below it, the device block shows the condensed uppercase device name once, a monospace subtitle with address/firmware or plain-language connection guidance, an outlined status stamp (green LINKED, amber LINKING, red BT OFF, slate OFFLINE), and a 48dp outlined connect/enable/retry action.

**Waybill Strip.** A 2dp-rule four-cell grid with weights `1.25 : 1 : 1 : 0.9` for LINK/MODE, LEFT, RIGHT, and GAME. Each cell has an 11sp monospace field name above a bold condensed value with optional unit; cells restyle color in place and expose merged accessibility descriptions.

**Noise Control Grid.** Section header with monospace title and state stamp above a five-cell 1dp-bordered ruled grid: NORMAL, ANC, PASS (Transparency), WIND, LEISURE, wrapped in a radio selectable group. Inactive cells are paper with ink text; the active cell is stamp red with white text. Disabled/offline cells use muted ink and keep the 1dp grid intact. Outside Focus Mode, a one-line helper caption explains each mode.

**Game Mode Row.** Title + monospace latency/state caption on the left and the custom square `WaybillSwitch` (hard-edged 52×28dp track, square thumb, red checked track, ink unchecked track, 450ms guard behavior) on the right.

**Equalizer Summary & Destination.** Controls shows the active preset name, a 10-band hairline curve in a bordered plot (width adapts from 88dp to 124dp so the title, preset strip, and 48dp action never crowd on 320dp phones), and a coded six-segment preset strip with only the active segment filled red, plus a 48dp OPEN EQ action. The Equalizer destination shows a 10-band interactive curve over real ±10 dB horizontal grid lines with accessible curve summary and axis labels capped at 1.2× font scale, an auto-scrolling preset chip strip with leading/trailing edge fades, an auto-scrolling radio band-cell strip with leading/trailing edge fades, a selected-band readout, fixed `-0.5 DB / 0 DB / +0.5 DB` stepper cells, `RESET FLAT` outlined and `APPLY` filled actions (outlined muted state when offline/pending with a caption that remains visible in Focus Mode), and a monospace sync stamp. No duplicate slider or PREV/NEXT controls.

**Settings Hub & Sub-Pages.** Settings is a calm Navigation 3 category hub showing only 4 rows (`Appearance`, `Controls & Feel`, `Updates`, `About`, plus `Debug` in debug builds) with live status summaries. Each category opens a dedicated focused sub-page with a back header and renders natively in the active Interface Style (`Waybill`, `Material 3`, or `Studio Deck`). `Appearance` includes structural wireframe preview cards for the three Interface Styles, a compact `System / Light / Dark` segmented bar, `AMOLED` (and `Dynamic Color` when Material 3 is active on Android 12+), and a 2-column `Color edition` swatch grid.

**Focus Mode.** A persisted opt-in `FOCUS MODE` toggle that quiets the whole app without removing any control: it hides the waybill strip, EQ preview plot and preset segment strip, section state captions, helper captions, and footer; compacts the device block and destination headers (battery moves into a compact `L 82% · R 80%` line); and swaps stamp-red selected fills for solid ink blocks on the noise grid, Game Mode switch, preset chips, and EQ curve. Status stamps, destructive red, and the short Apply/sync caption remain so state stays legible.

**Navigation & Icons.** Compact bottom bar and expanded rail both use the same square nav cells: selected destination is a solid ink block with paper icon/label, unselected is paper with muted ink. Controls, Equalizer, and Settings icons are authored on one 20dp hard-edged stroke grid (square caps, equal optical weight). The launcher foreground is an original squared console/equalizer mark (no wordmark), and the Quick Settings tile icons use the same squared stroke language.

**Dialogs.** Material `AlertDialog` restyled with `RectangleShape`, paper container, ink title, monospace action labels, radio-marked touch-action picker with CURRENT marker and CANCEL, confirmation dialog for Reset DSP, and a license/source dialog.

## Do's and Don'ts
### Do:
- **Do** use `WaybillTheme.colors` tokens and `MaterialTheme.colorScheme` roles; never hardcode scheme-specific hex values in composables.
- **Do** keep 48dp minimum touch targets and 2dp/1dp rule hierarchy exactly as specified.
- **Do** keep `sans-serif-condensed` / `monospace` / `sans-serif` as system font families so the release APK stays under 1.5 MB without bundled fonts.
- **Do** put monospace on field labels, telemetry, dB values, and frequencies.
- **Do** keep the waybill strip cells fixed and restyle them in place as link/battery/mode state changes.
- **Do** keep Focus Mode a purely additive preference that removes chrome and colour accents, never controls or state legibility.
- **Do** keep motion under 250 ms, fast-out, state-driven, and instant when the platform Remove animations setting is on.
- **Do** test light, Carbon dark, AMOLED, Focus Mode on/off, 1.3× font scale, and both `>=600dp` rail and `>=840dp` two-pane layouts on a real device.

### Don't:
- **Don't** add Dynamic Color back to Settings; legacy keys are ignored safely and `AMOLED` migrates to Dark + AMOLED toggle. Only curated Dispatch Waybill editions belong in the `EDITION` picker.
- **Don't** introduce rounded cards, nested cards, drop shadows, gradients, or decorative animation.
- **Don't** replace ruled grids with pill chips or floating containers.
- **Don't** use red as a decorative wash or use color alone to carry status; pair it with a text stamp or label.
- **Don't** ship fake telemetry or non-deterministic device readings.
