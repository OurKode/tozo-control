package com.ourkode.tozocontrol.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class OtaModelsTest {

    @Test
    fun parseSemVerHandlesPrefixesAndSuffixes() {
        assertEquals(SemVer(1, 6, 0), parseSemVer("1.6.0"))
        assertEquals(SemVer(1, 6, 1), parseSemVer("v1.6.1"))
        assertEquals(SemVer(2, 0, 0), parseSemVer("V2.0.0-rc.1"))
        assertEquals(SemVer(1, 10, 3), parseSemVer("1.10.3+build.42"))
        assertNull(parseSemVer("latest"))
        assertNull(parseSemVer("1.6"))
        assertNull(parseSemVer(""))
    }

    @Test
    fun isNewerVersionComparesNumerically() {
        assertTrue(isNewerVersion("1.6.0", "v1.6.1"))
        assertTrue(isNewerVersion("1.9.0", "1.10.0"))
        assertTrue(isNewerVersion("1.6.9", "2.0.0"))
        assertFalse(isNewerVersion("1.6.0", "v1.6.0"))
        assertFalse(isNewerVersion("1.7.0", "v1.6.9"))
        assertFalse(isNewerVersion("1.6.0", "invalid"))
    }

    @Test
    fun isAllowedOtaUrlEnforcesHttpsGitHubHosts() {
        assertTrue(isAllowedOtaUrl("https://api.github.com/repos/OurKode/tozo-control/releases/latest"))
        assertTrue(isAllowedOtaUrl("https://github.com/OurKode/tozo-control/releases/download/v1.7.0/app.apk"))
        assertTrue(isAllowedOtaUrl("https://objects.githubusercontent.com/some/path/app.apk"))
        assertTrue(isAllowedOtaUrl("https://release-assets.githubusercontent.com/some/path/app.apk"))

        assertFalse(isAllowedOtaUrl("http://github.com/OurKode/tozo-control/releases/latest"))
        assertFalse(isAllowedOtaUrl("https://evil.example/app.apk"))
        assertFalse(isAllowedOtaUrl("https://github.com.evil.example/app.apk"))
        assertFalse(isAllowedOtaUrl("not a url"))
    }

    @Test
    fun parseSha256DigestValidatesPrefixAndLength() {
        val valid = "a".repeat(64)
        assertEquals(valid, parseSha256Digest("sha256:$valid"))
        assertEquals(valid, parseSha256Digest("SHA256:${valid.uppercase()}"))
        assertNull(parseSha256Digest("md5:$valid"))
        assertNull(parseSha256Digest("sha256:1234"))
        assertNull(parseSha256Digest(null))
        assertNull(parseSha256Digest(""))
    }

    @Test
    fun selectApkAssetPrefersSafeReleaseApk() {
        val debugApk = ReleaseAssetInfo(
            name = "TOZO-Control-v1.7.0-debug.apk",
            downloadUrl = "https://github.com/OurKode/tozo-control/releases/download/v1.7.0/debug.apk",
            sizeBytes = 2_000_000L
        )
        val releaseApk = ReleaseAssetInfo(
            name = "TOZO-Control-v1.7.0-release.apk",
            downloadUrl = "https://github.com/OurKode/tozo-control/releases/download/v1.7.0/release.apk",
            sizeBytes = 1_100_000L
        )
        val checksumFile = ReleaseAssetInfo(
            name = "checksums.txt",
            downloadUrl = "https://github.com/OurKode/tozo-control/releases/download/v1.7.0/checksums.txt",
            sizeBytes = 128L
        )
        val untrustedApk = ReleaseAssetInfo(
            name = "TOZO-Control-v1.7.0-release.apk",
            downloadUrl = "https://mirror.example/release.apk",
            sizeBytes = 1_100_000L
        )

        assertEquals(releaseApk, selectApkAsset(listOf(checksumFile, debugApk, releaseApk)))
        assertEquals(debugApk, selectApkAsset(listOf(untrustedApk, debugApk)))
        assertNull(selectApkAsset(listOf(checksumFile, untrustedApk)))
    }

    @Test
    fun sanitizeApkFileNamePreventsPathTraversal() {
        assertEquals("evil.apk", sanitizeApkFileName("../../evil.apk"))
        assertEquals("app_1.7.0.apk", sanitizeApkFileName("folder\\app 1.7.0.apk"))
        assertEquals("update.apk", sanitizeApkFileName("update"))
        assertEquals("tozo-control-update.apk", sanitizeApkFileName("..."))
    }

    @Test
    fun formatByteSizeFormatsKbAndMb() {
        assertEquals("--", formatByteSize(0L))
        assertEquals("512 KB", formatByteSize(512L * 1024L))
        assertEquals("1.15 MB", formatByteSize((1.15 * 1024 * 1024).toLong()))
    }
}
