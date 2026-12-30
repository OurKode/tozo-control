# BLE Protocol Specification

Reverse-engineered Bluetooth Low Energy (GATT) protocol notes for TOZO AeroSound 3 earbuds.

These values come from captured earbud traffic and match the packet builder in `app/src/main/java/com/ourkode/tozocontrol/data/TozoBleManager.kt`. Do not reorder bytes or change opcodes without verifying a fresh capture.

For queueing, cooldowns, and offline replay rules, see [ARCHITECTURE.md](ARCHITECTURE.md).

## GATT UUIDs

| Descriptor / Characteristic | UUID |
| :--- | :--- |
| Service UUID | `0000b610-0000-1000-8000-00805f9b34fb` |
| TX (Write Without Response) | `0000b611-0000-1000-8000-00805f9b34fb` |
| RX (Notify Characteristic) | `0000b612-0000-1000-8000-00805f9b34fb` |
| Client Characteristic Config (CCCD) | `00002902-0000-1000-8000-00805f9b34fb` |

## Packet Framing

Standard frame layout:

```
[Opcode (2 bytes)] [Payload Length (1 byte)] [Payload (N bytes)] [Checksum (1 byte)]
```

The checksum is `(sum(payload) % 256).toByte()`.

## Command Protocol Table

### 1. Hardware State Queries (App -> Earbud)

| Parameter | Query Command (Hex) | Expected Notification Response (Hex) | Description |
| :--- | :--- | :--- | :--- |
| Firmware Version | `00010000` | `000106 [00 00 L] [00 00 R] [chk]` | Firmware revision (for example, `v0.0.6`) |
| Battery Percentage | `00020000` | `000202 [Left] [Right] [chk]` | Battery percentage (0% to 100%) |
| Autonomous Telemetry | *(autonomous)* | `200e02 [Left] [Right] [chk]` | Autonomous battery event emitted on link |
| Game Mode Status | `00060000` | `000601 [00 / 01] [chk]` | `01` = Active, `00` = Disabled |
| Noise Mode Status | `00040000` | `000401 [00 / 01] [chk]` | `01` = ANC, `00` = Normal |
| Equalizer DSP Status | `000b0000` | `000b14 [10 gain bytes] [10 Qs]` | 10 frequency band gains in tenths of dB |
| Touch Controls | `00030000` | `00030a [5B L] [5B R] [chk]` | 10-byte touch config for Left & Right |

### 2. Control Commands (App -> Earbud)

| Control | Command (Hex) | Description |
| :--- | :--- | :--- |
| Game Mode ON / OFF | `100601 [01/00] [chk]` | Engages or restores the 45 ms low-latency buffer |
| Normal Mode | `1004010000` | Microphone phase cancellation off |
| ANC Mode | `1004010101` | Active Noise Cancellation |
| Transparency (Pass) | `1005010101` | Ambient microphone pass-through |
| Wind Reduction | `1007010101` | Anti-wind turbulence filter |
| Leisure Mode | `1008010101` | Soft ambient cut |
| Set Touch Controls | `10030a [5B L] [5B R] [chk]` | Remap tap, double, triple, long press |
| Reset DSP Equalizer | `100c0000` | Reverts DSP hardware EQ registers |

## Equalizer 24-Byte Payload Anatomy

Applying a custom EQ curve or preset sends a 24-byte packet to TX characteristic `0xB611`:

```
[0x10] [0x0B] [0x15] [10 Gain Bytes] [10 Q-Factor Bytes] [0x01] [Checksum]
```

1. Header: `0x10, 0x0B, 0x15` (command opcode `0x100B`, payload length 21 bytes).
2. Gain Array (10 bytes): frequencies 31 Hz, 62 Hz, 125 Hz, 250 Hz, 500 Hz, 1 kHz, 2 kHz, 4 kHz, 8 kHz, and 16 kHz.
   - Formula: `raw = round(gain_dB * 10)`
   - Range: `-10.0 dB` (`0x9C` / `-100`) to `+10.0 dB` (`0x64` / `+100`).
3. Q-Factor Array (10 bytes): default filter widths `[0x05, 0x06, 0x07, 0x08, 0x0A, 0x0C, 0x0E, 0x10, 0x12, 0x14]`.
4. Tail: fixed byte `0x01`.
5. Checksum (1 byte): sum of all 21 payload bytes modulo 256 (`sum(payload) % 256`).

## Capturing Traces for Other Models

If you are mapping another TOZO model (such as NC9, T10, T12, Golden X1, or Open Buds):

1. Capture Bluetooth HCI snoop logs or notify characteristic events with `adb logcat -s TozoBleManager`.
2. Record any model-specific opcodes or characteristic UUID differences.
3. Open an issue or pull request following [CONTRIBUTING.md](../CONTRIBUTING.md).
