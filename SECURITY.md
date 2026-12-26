# Security Policy

## Supported Versions

| Version | Supported |
| :--- | :--- |
| `1.7.x` | Yes |
| `< 1.7.0` | No |

## Reporting a Vulnerability

Please do **not** open a public GitHub issue for security vulnerabilities.

Instead, report issues privately using GitHub Security Advisories:
https://github.com/OurKode/tozo-control/security/advisories/new

Include:
- Affected app version (from **Settings -> About**)
- Steps to reproduce or proof of concept
- Expected impact (for example: OTA update verification, intent exposure, or BLE packet handling)

We will acknowledge reports as soon as practical and coordinate a fix before public disclosure.

## Security Design Notes

- **No tracking or background networking:** The app contains no analytics, ads, or background update polling.
- **Direct local BLE:** Earbud communication uses local Android BLE GATT only, with incoming packet checksum validation.
- **On-demand OTA verification:** In-app updates from GitHub Releases (`OurKode/tozo-control`) only run when tapped, restrict metadata and downloads to allowlisted HTTPS GitHub hosts with manual redirect validation, verify file size and SHA-256 digest (when provided), check package ID and signing key compatibility against the installed app, and share the APK through a cache-scoped `FileProvider`.
- **Android hardening:** `android:allowBackup="false"` is enabled and verbose/debug logs are stripped in release builds via R8.
