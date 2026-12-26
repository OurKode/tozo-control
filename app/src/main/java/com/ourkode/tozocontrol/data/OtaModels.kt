package com.ourkode.tozocontrol.data

import java.io.File
import java.net.URI
import java.util.Locale

internal const val GITHUB_REPO = "OurKode/tozo-control"
internal const val GITHUB_RELEASES_LATEST_API =
    "https://api.github.com/repos/$GITHUB_REPO/releases/latest"
internal const val GITHUB_RELEASES_PAGE =
    "https://github.com/$GITHUB_REPO/releases"

private val ALLOWED_OTA_HOSTS = setOf(
    "api.github.com",
    "github.com",
    "objects.githubusercontent.com",
    "release-assets.githubusercontent.com"
)

private val SEMVER_REGEX = Regex("""^[vV]?(\d+)\.(\d+)\.(\d+)(?:[-+][0-9A-Za-z.-]+)?$""")
private val SHA256_HEX_REGEX = Regex("""^[0-9a-fA-F]{64}$""")

data class SemVer(
    val major: Int,
    val minor: Int,
    val patch: Int
) : Comparable<SemVer> {
    override fun compareTo(other: SemVer): Int {
        if (major != other.major) return major.compareTo(other.major)
        if (minor != other.minor) return minor.compareTo(other.minor)
        return patch.compareTo(other.patch)
    }

    override fun toString(): String = "$major.$minor.$patch"
}

data class ReleaseAssetInfo(
    val name: String,
    val downloadUrl: String,
    val sizeBytes: Long,
    val sha256Hex: String? = null
)

data class ReleaseInfo(
    val tagName: String,
    val version: String,
    val name: String,
    val body: String,
    val htmlUrl: String,
    val publishedAt: String,
    val asset: ReleaseAssetInfo
)

sealed interface OtaUiState {
    data object Idle : OtaUiState
    data object Checking : OtaUiState
    data class UpToDate(val currentVersion: String) : OtaUiState
    data class UpdateAvailable(val release: ReleaseInfo) : OtaUiState
    data class Downloading(
        val release: ReleaseInfo,
        val downloadedBytes: Long,
        val totalBytes: Long
    ) : OtaUiState
    data class Verifying(val release: ReleaseInfo) : OtaUiState
    data class ReadyToInstall(val release: ReleaseInfo, val apkFile: File) : OtaUiState
    data class Error(
        val message: String,
        val release: ReleaseInfo? = null,
        val openAppSettings: Boolean = false
    ) : OtaUiState
}

internal fun parseSemVer(raw: String): SemVer? {
    val trimmed = raw.trim()
    val match = SEMVER_REGEX.matchEntire(trimmed) ?: return null
    val major = match.groupValues[1].toIntOrNull() ?: return null
    val minor = match.groupValues[2].toIntOrNull() ?: return null
    val patch = match.groupValues[3].toIntOrNull() ?: return null
    return SemVer(major, minor, patch)
}

internal fun isNewerVersion(current: String, latest: String): Boolean {
    val currentVer = parseSemVer(current) ?: return false
    val latestVer = parseSemVer(latest) ?: return false
    return latestVer > currentVer
}

internal fun isAllowedOtaUrl(url: String): Boolean {
    val uri = runCatching { URI(url.trim()) }.getOrNull() ?: return false
    val scheme = uri.scheme?.lowercase(Locale.US) ?: return false
    val host = uri.host?.lowercase(Locale.US) ?: return false
    return scheme == "https" && host in ALLOWED_OTA_HOSTS
}

internal fun parseSha256Digest(rawDigest: String?): String? {
    if (rawDigest.isNullOrBlank()) return null
    val trimmed = rawDigest.trim()
    val hex = if (trimmed.startsWith("sha256:", ignoreCase = true)) {
        trimmed.substringAfter(':')
    } else {
        return null
    }
    return if (SHA256_HEX_REGEX.matches(hex)) hex.lowercase(Locale.US) else null
}

/**
 * Picks the release APK asset from a GitHub Release asset list.
 * Ignores non-HTTPS or non-GitHub URLs and prefers release APKs over debug APKs.
 */
internal fun selectApkAsset(assets: List<ReleaseAssetInfo>): ReleaseAssetInfo? {
    val safeApks = assets.filter { asset ->
        asset.name.endsWith(".apk", ignoreCase = true) && isAllowedOtaUrl(asset.downloadUrl)
    }
    if (safeApks.isEmpty()) return null
    return safeApks.firstOrNull { !it.name.contains("debug", ignoreCase = true) }
        ?: safeApks.firstOrNull()
}

internal fun sanitizeApkFileName(rawName: String): String {
    val base = rawName.substringAfterLast('/').substringAfterLast('\\')
    val cleaned = base.replace(Regex("""[^A-Za-z0-9._-]"""), "_").trim('.')
    if (cleaned.isEmpty()) return "tozo-control-update.apk"
    return if (cleaned.endsWith(".apk", ignoreCase = true)) cleaned else "$cleaned.apk"
}

internal fun formatByteSize(bytes: Long): String {
    if (bytes <= 0L) return "--"
    val kb = bytes / 1024.0
    if (kb < 1024.0) return String.format(Locale.US, "%.0f KB", kb)
    val mb = kb / 1024.0
    return String.format(Locale.US, "%.2f MB", mb)
}
