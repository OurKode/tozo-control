package com.ourkode.tozocontrol.data

import android.content.Context
import android.content.Intent
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.content.pm.Signature
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.net.HttpURLConnection
import java.net.SocketTimeoutException
import java.net.URL
import java.net.UnknownHostException
import java.security.MessageDigest
import kotlin.coroutines.coroutineContext

data class AppVersionInfo(
    val versionName: String,
    val versionCode: Long
)

fun readAppVersionInfo(context: Context): AppVersionInfo {
    return try {
        val pInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.packageManager.getPackageInfo(
                context.packageName,
                PackageManager.PackageInfoFlags.of(0)
            )
        } else {
            @Suppress("DEPRECATION")
            context.packageManager.getPackageInfo(context.packageName, 0)
        }
        val code = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            pInfo.longVersionCode
        } else {
            @Suppress("DEPRECATION")
            pInfo.versionCode.toLong()
        }
        AppVersionInfo(
            versionName = pInfo.versionName ?: "1.0.0",
            versionCode = code
        )
    } catch (_: Exception) {
        AppVersionInfo(versionName = "1.0.0", versionCode = 1L)
    }
}

class AppUpdater private constructor(context: Context) {
    private val appContext: Context = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val otaDir = File(appContext.cacheDir, "ota")

    private val _state = MutableStateFlow<OtaUiState>(OtaUiState.Idle)
    val state: StateFlow<OtaUiState> = _state.asStateFlow()

    private val jobLock = Any()

    @Volatile
    private var activeJob: Job? = null

    private fun isCurrentJob(job: Job?): Boolean = synchronized(jobLock) { activeJob === job }

    private fun setStateIfCurrent(job: Job?, state: OtaUiState) {
        synchronized(jobLock) {
            if (activeJob === job) {
                _state.value = state
            }
        }
    }

    init {
        cleanupOldApks()
    }

    fun checkForUpdate() {
        val currentInfo = readAppVersionInfo(appContext)
        val jobToStart: Job
        synchronized(jobLock) {
            if (_state.value is OtaUiState.Checking ||
                _state.value is OtaUiState.Downloading ||
                _state.value is OtaUiState.Verifying
            ) {
                return
            }
            activeJob?.cancel()
            _state.value = OtaUiState.Checking
            lateinit var launched: Job
            launched = scope.launch(start = CoroutineStart.LAZY) {
                try {
                    val release = fetchLatestRelease(currentInfo.versionName)
                    if (release == null) {
                        setStateIfCurrent(launched, OtaUiState.Error("No release APK found on GitHub."))
                        return@launch
                    }
                    if (isNewerVersion(currentInfo.versionName, release.version)) {
                        setStateIfCurrent(launched, OtaUiState.UpdateAvailable(release))
                    } else {
                        setStateIfCurrent(launched, OtaUiState.UpToDate(currentInfo.versionName))
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (_: UnknownHostException) {
                    setStateIfCurrent(launched, buildDnsErrorState())
                } catch (_: SocketTimeoutException) {
                    setStateIfCurrent(launched, OtaUiState.Error("GitHub timed out. Check your connection and retry."))
                } catch (e: HttpStatusException) {
                    setStateIfCurrent(launched, OtaUiState.Error(e.userMessage))
                } catch (e: IOException) {
                    setStateIfCurrent(
                        launched,
                        OtaUiState.Error(
                            e.message?.takeIf { it.isNotBlank() } ?: "Could not reach GitHub Releases."
                        )
                    )
                } catch (_: Exception) {
                    setStateIfCurrent(launched, OtaUiState.Error("Could not parse release metadata from GitHub."))
                }
            }
            activeJob = launched
            jobToStart = launched
        }
        jobToStart.start()
    }

    fun downloadAndVerify(release: ReleaseInfo) {
        val currentInfo = readAppVersionInfo(appContext)
        val jobToStart: Job
        synchronized(jobLock) {
            if (_state.value is OtaUiState.Downloading || _state.value is OtaUiState.Verifying) {
                return
            }
            if (!isAllowedOtaUrl(release.asset.downloadUrl)) {
                _state.value = OtaUiState.Error("Blocked untrusted download host.", release = release)
                return
            }

            activeJob?.cancel()
            _state.value = OtaUiState.Downloading(
                release = release,
                downloadedBytes = 0L,
                totalBytes = release.asset.sizeBytes
            )

            lateinit var launched: Job
            launched = scope.launch(start = CoroutineStart.LAZY) {
                var partFile: File? = null
                try {
                    if (!otaDir.exists() && !otaDir.mkdirs()) {
                        throw IOException("Could not create local cache directory.")
                    }
                    cleanupOldApks()

                    val safeName = sanitizeApkFileName(release.asset.name)
                    val targetFile = File(otaDir, safeName)
                    val stagingFile = File(otaDir, "$safeName.part")
                    partFile = stagingFile

                    val digest = MessageDigest.getInstance("SHA-256")
                    val conn = openSafeConnection(
                        initialUrl = release.asset.downloadUrl,
                        accept = "application/octet-stream",
                        userAgent = "TOZO-Control/${currentInfo.versionName}",
                        readTimeoutMs = DOWNLOAD_READ_TIMEOUT_MS
                    )

                    try {
                        val code = conn.responseCode
                        if (code !in 200..299) {
                            throw HttpStatusException(code, mapDownloadHttpError(code))
                        }
                        val totalBytes = if (conn.contentLengthLong > 0L) {
                            conn.contentLengthLong
                        } else {
                            release.asset.sizeBytes
                        }

                        var downloaded = 0L
                        var lastEmitMs = 0L

                        conn.inputStream.use { input ->
                            FileOutputStream(stagingFile).use { output ->
                                val buffer = ByteArray(16 * 1024)
                                while (true) {
                                    coroutineContext.ensureActive()
                                    val read = input.read(buffer)
                                    if (read == -1) break
                                    output.write(buffer, 0, read)
                                    digest.update(buffer, 0, read)
                                    downloaded += read
                                    val now = System.currentTimeMillis()
                                    if (now - lastEmitMs >= PROGRESS_THROTTLE_MS ||
                                        (totalBytes > 0L && downloaded >= totalBytes)
                                    ) {
                                        lastEmitMs = now
                                        setStateIfCurrent(
                                            launched,
                                            OtaUiState.Downloading(
                                                release = release,
                                                downloadedBytes = downloaded,
                                                totalBytes = totalBytes
                                            )
                                        )
                                    }
                                }
                                output.fd.sync()
                            }
                        }

                        if (downloaded <= 0L) {
                            throw IOException("Downloaded file is empty.")
                        }
                        if (release.asset.sizeBytes > 0L && downloaded != release.asset.sizeBytes) {
                            throw IOException("Download incomplete. Expected ${formatByteSize(release.asset.sizeBytes)}.")
                        }
                    } finally {
                        conn.disconnect()
                    }

                    setStateIfCurrent(launched, OtaUiState.Verifying(release))

                    val actualSha256 = digest.digest().joinToString("") { "%02x".format(it) }
                    val expectedSha256 = release.asset.sha256Hex
                    if (expectedSha256 != null && !actualSha256.equals(expectedSha256, ignoreCase = true)) {
                        throw IOException("SHA-256 mismatch. Download discarded.")
                    }

                    verifyArchiveCompatibility(stagingFile, currentInfo)

                    if (targetFile.exists()) targetFile.delete()
                    if (!stagingFile.renameTo(targetFile)) {
                        stagingFile.copyTo(targetFile, overwrite = true)
                        stagingFile.delete()
                    }
                    partFile = null

                    setStateIfCurrent(launched, OtaUiState.ReadyToInstall(release = release, apkFile = targetFile))
                } catch (e: CancellationException) {
                    partFile?.delete()
                    if (isCurrentJob(launched)) {
                        _state.value = OtaUiState.UpdateAvailable(release)
                    }
                    throw e
                } catch (_: UnknownHostException) {
                    partFile?.delete()
                    setStateIfCurrent(launched, buildDnsErrorState(release = release))
                } catch (_: SocketTimeoutException) {
                    partFile?.delete()
                    setStateIfCurrent(
                        launched,
                        OtaUiState.Error(
                            "Download timed out. Retry on a steadier connection.",
                            release = release
                        )
                    )
                } catch (e: HttpStatusException) {
                    partFile?.delete()
                    setStateIfCurrent(launched, OtaUiState.Error(e.userMessage, release = release))
                } catch (e: IOException) {
                    partFile?.delete()
                    setStateIfCurrent(
                        launched,
                        OtaUiState.Error(
                            e.message?.takeIf { it.isNotBlank() } ?: "Download failed.",
                            release = release
                        )
                    )
                } catch (_: Exception) {
                    partFile?.delete()
                    setStateIfCurrent(launched, OtaUiState.Error("Failed to verify downloaded APK.", release = release))
                }
            }
            activeJob = launched
            jobToStart = launched
        }
        jobToStart.start()
    }

    fun cancelDownload() {
        val jobToCancel = synchronized(jobLock) {
            val current = _state.value
            if (current is OtaUiState.Downloading || current is OtaUiState.Verifying) {
                activeJob
            } else {
                null
            }
        }
        jobToCancel?.cancel()
    }

    fun discardDownloadedApk() {
        val jobToCancel = synchronized(jobLock) {
            val prev = activeJob
            activeJob = null
            prev
        }
        jobToCancel?.cancel()
        cleanupOldApks()
        _state.value = OtaUiState.Idle
    }

    fun dismissResult() {
        if (_state.value is OtaUiState.UpToDate || _state.value is OtaUiState.Error) {
            _state.value = OtaUiState.Idle
        }
    }

    fun canRequestPackageInstalls(): Boolean {
        return appContext.packageManager.canRequestPackageInstalls()
    }

    fun createInstallUnknownAppsIntent(): Intent {
        return Intent(
            Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
            Uri.parse("package:${appContext.packageName}")
        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }

    fun createAppInfoIntent(): Intent {
        return Intent(
            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            Uri.parse("package:${appContext.packageName}")
        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }

    private fun buildDnsErrorState(release: ReleaseInfo? = null): OtaUiState.Error {
        return if (hasValidatedDeviceInternet()) {
            OtaUiState.Error(
                message = "Android or a firewall blocked network access for TOZO Control. Open App info to allow Wi-Fi or mobile data, then retry.",
                release = release,
                openAppSettings = true
            )
        } else {
            OtaUiState.Error(
                message = if (release != null) {
                    "Connection lost while downloading. Retry when online."
                } else {
                    "No internet connection. Check your network and retry."
                },
                release = release
            )
        }
    }

    private fun hasValidatedDeviceInternet(): Boolean {
        return try {
            val cm = appContext.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
                ?: return false
            val network = cm.activeNetwork ?: return false
            val caps = cm.getNetworkCapabilities(network) ?: return false
            caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
                caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
        } catch (_: SecurityException) {
            false
        } catch (_: Exception) {
            false
        }
    }

    fun createReleasePageIntent(url: String): Intent? {
        if (!isAllowedOtaUrl(url)) return null
        return Intent(Intent.ACTION_VIEW, Uri.parse(url))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }

    fun installApk(apkFile: File): Boolean {
        if (!apkFile.exists() || !apkFile.isFile) {
            _state.value = OtaUiState.Error("Downloaded APK is missing. Check for updates again.")
            return false
        }
        return try {
            val contentUri = FileProvider.getUriForFile(
                appContext,
                "${appContext.packageName}.fileprovider",
                apkFile
            )
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(contentUri, APK_MIME_TYPE)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            appContext.startActivity(intent)
            true
        } catch (_: Exception) {
            _state.value = OtaUiState.Error("Android could not open the package installer.")
            false
        }
    }

    private fun cleanupOldApks() {
        if (!otaDir.exists()) return
        otaDir.listFiles()?.forEach { file ->
            if (file.isFile) file.delete()
        }
    }

    private suspend fun fetchLatestRelease(currentVersion: String): ReleaseInfo? {
        val conn = openSafeConnection(
            initialUrl = GITHUB_RELEASES_LATEST_API,
            accept = "application/vnd.github+json",
            userAgent = "TOZO-Control/$currentVersion",
            readTimeoutMs = API_READ_TIMEOUT_MS
        )
        try {
            val code = conn.responseCode
            if (code !in 200..299) {
                throw HttpStatusException(code, mapApiHttpError(code))
            }
            val bodyText = conn.inputStream.bufferedReader().use { it.readText() }
            val json = JSONObject(bodyText)

            if (json.optBoolean("draft", false) || json.optBoolean("prerelease", false)) {
                return null
            }

            val tagName = json.optString("tag_name", "").trim()
            val parsedVersion = parseSemVer(tagName)?.toString() ?: return null
            val releaseName = json.optString("name", "").trim().ifBlank { "v$parsedVersion" }
            val releaseBody = json.optString("body", "").trim()
            val rawHtmlUrl = json.optString("html_url", GITHUB_RELEASES_PAGE).trim()
            val safeHtmlUrl = if (isAllowedOtaUrl(rawHtmlUrl)) rawHtmlUrl else GITHUB_RELEASES_PAGE
            val publishedAt = json.optString("published_at", "").trim().take(10)

            val assetsArray = json.optJSONArray("assets") ?: return null
            val assets = buildList {
                for (i in 0 until assetsArray.length()) {
                    val obj = assetsArray.optJSONObject(i) ?: continue
                    val name = obj.optString("name", "").trim()
                    val url = obj.optString("browser_download_url", "").trim()
                    val size = obj.optLong("size", 0L)
                    val digest = parseSha256Digest(obj.optString("digest", ""))
                    if (name.isNotBlank() && url.isNotBlank()) {
                        add(ReleaseAssetInfo(name, url, size, digest))
                    }
                }
            }
            val selected = selectApkAsset(assets) ?: return null
            return ReleaseInfo(
                tagName = tagName,
                version = parsedVersion,
                name = releaseName,
                body = releaseBody,
                htmlUrl = safeHtmlUrl,
                publishedAt = publishedAt,
                asset = selected
            )
        } finally {
            conn.disconnect()
        }
    }

    private suspend fun openSafeConnection(
        initialUrl: String,
        accept: String,
        userAgent: String,
        readTimeoutMs: Int
    ): HttpURLConnection {
        var currentUrl = initialUrl
        repeat(MAX_REDIRECTS) {
            coroutineContext.ensureActive()
            if (!isAllowedOtaUrl(currentUrl)) {
                throw IOException("Blocked redirect to an untrusted host.")
            }
            val conn = (URL(currentUrl).openConnection() as HttpURLConnection).apply {
                instanceFollowRedirects = false
                requestMethod = "GET"
                connectTimeout = CONNECT_TIMEOUT_MS
                readTimeout = readTimeoutMs
                setRequestProperty("Accept", accept)
                setRequestProperty("User-Agent", userAgent)
            }
            val code = conn.responseCode
            if (code in listOf(301, 302, 303, 307, 308)) {
                val location = conn.getHeaderField("Location")
                conn.disconnect()
                if (location.isNullOrBlank()) {
                    throw IOException("Server returned an empty redirect.")
                }
                currentUrl = URL(URL(currentUrl), location).toString()
            } else {
                return conn
            }
        }
        throw IOException("Too many redirects while contacting GitHub.")
    }

    private fun verifyArchiveCompatibility(apkFile: File, currentInfo: AppVersionInfo) {
        val pm = appContext.packageManager
        val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            PackageManager.GET_SIGNING_CERTIFICATES
        } else {
            @Suppress("DEPRECATION")
            PackageManager.GET_SIGNATURES
        }
        val archiveInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.getPackageArchiveInfo(apkFile.absolutePath, PackageManager.PackageInfoFlags.of(flags.toLong()))
        } else {
            @Suppress("DEPRECATION")
            pm.getPackageArchiveInfo(apkFile.absolutePath, flags)
        } ?: throw IOException("Downloaded file is not a valid Android APK.")

        if (archiveInfo.packageName != appContext.packageName) {
            throw IOException("APK package ID does not match this app. Download discarded.")
        }

        val archiveCode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            archiveInfo.longVersionCode
        } else {
            @Suppress("DEPRECATION")
            archiveInfo.versionCode.toLong()
        }
        if (archiveCode < currentInfo.versionCode) {
            throw IOException("Downloaded APK is older than the installed version.")
        }

        val installedInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.getPackageInfo(appContext.packageName, PackageManager.PackageInfoFlags.of(flags.toLong()))
        } else {
            @Suppress("DEPRECATION")
            pm.getPackageInfo(appContext.packageName, flags)
        }
        val installedSigners = extractSignerDigests(installedInfo)
        val archiveSigners = extractSignerDigests(archiveInfo)
        if (installedSigners.isNotEmpty() && archiveSigners.isNotEmpty() &&
            installedSigners.intersect(archiveSigners).isEmpty()
        ) {
            throw IOException("Signing key mismatch. Uninstall this build or install from GitHub directly.")
        }
    }

    private fun extractSignerDigests(info: PackageInfo): Set<String> {
        val signatures: Array<Signature> = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val signingInfo = info.signingInfo ?: return emptySet()
            if (signingInfo.hasMultipleSigners()) {
                signingInfo.apkContentsSigners ?: emptyArray()
            } else {
                signingInfo.signingCertificateHistory ?: emptyArray()
            }
        } else {
            @Suppress("DEPRECATION")
            info.signatures ?: return emptySet()
        }
        val md = MessageDigest.getInstance("SHA-256")
        return signatures.map { sig ->
            md.reset()
            md.digest(sig.toByteArray()).joinToString("") { "%02x".format(it) }
        }.toSet()
    }

    private fun mapApiHttpError(code: Int): String = when (code) {
        403, 429 -> "GitHub API rate limit reached. Wait a minute and retry."
        404 -> "No published GitHub release found for $GITHUB_REPO."
        in 500..599 -> "GitHub is having trouble right now (HTTP $code). Retry later."
        else -> "GitHub returned HTTP $code."
    }

    private fun mapDownloadHttpError(code: Int): String = when (code) {
        404 -> "Release APK is no longer available on GitHub."
        in 500..599 -> "GitHub download server error (HTTP $code). Retry later."
        else -> "Download failed with HTTP $code."
    }

    private class HttpStatusException(
        val code: Int,
        val userMessage: String
    ) : IOException("HTTP $code: $userMessage")

    companion object {
        private const val CONNECT_TIMEOUT_MS = 10_000
        private const val API_READ_TIMEOUT_MS = 20_000
        private const val DOWNLOAD_READ_TIMEOUT_MS = 60_000
        private const val MAX_REDIRECTS = 5
        private const val PROGRESS_THROTTLE_MS = 120L
        private const val APK_MIME_TYPE = "application/vnd.android.package-archive"

        @Volatile
        private var instance: AppUpdater? = null

        fun getInstance(context: Context): AppUpdater {
            return instance ?: synchronized(this) {
                instance ?: AppUpdater(context.applicationContext).also { instance = it }
            }
        }
    }
}
