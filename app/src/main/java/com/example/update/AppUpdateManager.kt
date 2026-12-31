package com.example.update

import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale
import javax.net.ssl.HttpsURLConnection

data class ReleaseUpdateInfo(
    val versionName: String,
    val tagName: String,
    val releaseNotes: String,
    val htmlUrl: String,
    val apkDownloadUrl: String?,
    val apkFileName: String?,
    val apkSizeBytes: Long
)

sealed interface UpdateCheckResult {
    data class Available(val info: ReleaseUpdateInfo) : UpdateCheckResult
    data object UpToDate : UpdateCheckResult
    data object NoReleaseFound : UpdateCheckResult
    data object Offline : UpdateCheckResult
    data class Error(val message: String) : UpdateCheckResult
}

sealed interface DownloadState {
    data object Idle : DownloadState
    data class Downloading(
        val progressPercent: Int,
        val downloadedBytes: Long,
        val totalBytes: Long
    ) : DownloadState
    data class ReadyToInstall(val file: File) : DownloadState
    data class Error(val message: String) : DownloadState
}

sealed interface InstallLaunchResult {
    data object Launched : InstallLaunchResult
    data object NeedsUnknownSourcePermission : InstallLaunchResult
    data class Failed(val message: String) : InstallLaunchResult
}

object AppUpdateManager {

    const val REPO_OWNER = "niazmorsh3d"
    const val REPO_NAME = "salat"
    const val LATEST_RELEASE_API = "https://api.github.com/repos/$REPO_OWNER/$REPO_NAME/releases/latest"
    const val RELEASES_PAGE_URL = "https://github.com/$REPO_OWNER/$REPO_NAME/releases"

    private const val UPDATES_DIR = "updates"
    private const val UPDATE_APK_NAME = "salat-update.apk"
    private const val CONNECT_TIMEOUT_MS = 10_000
    private const val READ_TIMEOUT_MS = 20_000
    private const val MAX_REDIRECTS = 5

    private val ALLOWED_HOSTS = setOf(
        "github.com",
        "api.github.com",
        "objects.githubusercontent.com",
        "github-releases.githubusercontent.com",
        "release-assets.githubusercontent.com"
    )

    fun isNetworkAvailable(context: Context): Boolean {
        val cm = context.getSystemService(ConnectivityManager::class.java) ?: return false
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
            caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
    }

    fun isAllowedGitHubUrl(rawUrl: String): Boolean {
        return try {
            val url = URL(rawUrl)
            val protocol = url.protocol.lowercase(Locale.US)
            val host = url.host.lowercase(Locale.US)
            protocol == "https" && (host in ALLOWED_HOSTS || host.endsWith(".githubusercontent.com"))
        } catch (_: Exception) {
            false
        }
    }

    private fun extractVersionSegments(raw: String): List<Int> {
        val cleaned = raw.trim()
            .removePrefix("v")
            .removePrefix("V")
            .removePrefix("release-")
            .removePrefix("Release-")
            .trim()
        val match = Regex("""\d+(?:\.\d+)*""").find(cleaned) ?: return emptyList()
        return match.value.split('.').mapNotNull { it.toIntOrNull() }
    }

    fun normalizeVersionLabel(raw: String): String {
        val trimmed = raw.trim().removePrefix("v").removePrefix("V").trim()
        return trimmed.ifBlank { raw.trim() }
    }

    /**
     * Returns > 0 if [remote] is newer than [current], 0 if equal, < 0 if older.
     */
    fun compareVersions(remote: String, current: String): Int {
        val rParts = extractVersionSegments(remote)
        val cParts = extractVersionSegments(current)
        if (rParts.isEmpty() || cParts.isEmpty()) {
            val rNorm = normalizeVersionLabel(remote)
            val cNorm = normalizeVersionLabel(current)
            return if (rNorm == cNorm) 0 else rNorm.compareTo(cNorm)
        }
        val maxLen = maxOf(rParts.size, cParts.size)
        for (i in 0 until maxLen) {
            val rv = rParts.getOrElse(i) { 0 }
            val cv = cParts.getOrElse(i) { 0 }
            if (rv != cv) return rv.compareTo(cv)
        }
        return 0
    }

    suspend fun checkForUpdate(
        context: Context,
        currentVersion: String
    ): UpdateCheckResult = withContext(Dispatchers.IO) {
        if (!isNetworkAvailable(context)) {
            return@withContext UpdateCheckResult.Offline
        }
        if (!isAllowedGitHubUrl(LATEST_RELEASE_API)) {
            return@withContext UpdateCheckResult.Error("Invalid update URL")
        }

        var conn: HttpsURLConnection? = null
        try {
            conn = (URL(LATEST_RELEASE_API).openConnection() as HttpsURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = CONNECT_TIMEOUT_MS
                readTimeout = READ_TIMEOUT_MS
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("User-Agent", "Salat-Android/$currentVersion")
            }

            when (val code = conn.responseCode) {
                HttpURLConnection.HTTP_OK -> {
                    val bodyText = conn.inputStream.bufferedReader().use { it.readText() }
                    val json = JSONObject(bodyText)
                    if (json.optBoolean("draft", false) || json.optBoolean("prerelease", false)) {
                        return@withContext UpdateCheckResult.UpToDate
                    }
                    val tagName = json.optString("tag_name", "").trim()
                    if (tagName.isBlank()) {
                        return@withContext UpdateCheckResult.NoReleaseFound
                    }
                    val releaseName = json.optString("name", "").trim()
                    val candidateVersion = if (extractVersionSegments(tagName).isNotEmpty()) {
                        normalizeVersionLabel(tagName)
                    } else if (extractVersionSegments(releaseName).isNotEmpty()) {
                        normalizeVersionLabel(releaseName)
                    } else {
                        normalizeVersionLabel(tagName)
                    }

                    if (compareVersions(candidateVersion, currentVersion) <= 0) {
                        clearOldUpdates(context)
                        return@withContext UpdateCheckResult.UpToDate
                    }

                    val rawHtmlUrl = json.optString("html_url", RELEASES_PAGE_URL)
                    val safeHtmlUrl = if (isAllowedGitHubUrl(rawHtmlUrl)) rawHtmlUrl else RELEASES_PAGE_URL
                    val notes = json.optString("body", "").trim()

                    var chosenUrl: String? = null
                    var chosenName: String? = null
                    var chosenSize = 0L

                    val assets = json.optJSONArray("assets")
                    if (assets != null) {
                        for (i in 0 until assets.length()) {
                            val asset = assets.optJSONObject(i) ?: continue
                            val name = asset.optString("name", "")
                            val dlUrl = asset.optString("browser_download_url", "")
                            val size = asset.optLong("size", 0L)
                            if (name.endsWith(".apk", ignoreCase = true) && isAllowedGitHubUrl(dlUrl)) {
                                val isDebug = name.contains("debug", ignoreCase = true)
                                val isRelease = name.contains("release", ignoreCase = true)
                                if (chosenUrl == null ||
                                    (isRelease && (chosenName?.contains("release", ignoreCase = true) != true)) ||
                                    (!isDebug && (chosenName?.contains("debug", ignoreCase = true) == true))
                                ) {
                                    chosenUrl = dlUrl
                                    chosenName = name
                                    chosenSize = size
                                }
                            }
                        }
                    }

                    UpdateCheckResult.Available(
                        ReleaseUpdateInfo(
                            versionName = candidateVersion,
                            tagName = tagName,
                            releaseNotes = notes,
                            htmlUrl = safeHtmlUrl,
                            apkDownloadUrl = chosenUrl,
                            apkFileName = chosenName,
                            apkSizeBytes = chosenSize
                        )
                    )
                }
                HttpURLConnection.HTTP_NOT_FOUND -> UpdateCheckResult.NoReleaseFound
                else -> UpdateCheckResult.Error("HTTP $code")
            }
        } catch (e: Exception) {
            UpdateCheckResult.Error(e.message ?: "Network error")
        } finally {
            conn?.disconnect()
        }
    }

    suspend fun downloadApk(
        context: Context,
        info: ReleaseUpdateInfo,
        onProgress: (percent: Int, downloaded: Long, total: Long) -> Unit
    ): Result<File> = withContext(Dispatchers.IO) {
        val initialUrl = info.apkDownloadUrl
            ?: return@withContext Result.failure(IllegalStateException("No APK asset attached"))
        if (!isAllowedGitHubUrl(initialUrl)) {
            return@withContext Result.failure(SecurityException("Disallowed download host"))
        }

        val updatesDir = File(context.cacheDir, UPDATES_DIR).apply { mkdirs() }
        val targetFile = File(updatesDir, UPDATE_APK_NAME)
        val tempFile = File(updatesDir, "$UPDATE_APK_NAME.part")
        if (tempFile.exists()) tempFile.delete()

        var conn: HttpsURLConnection? = null
        try {
            var currentUrl = initialUrl
            var redirects = 0
            while (true) {
                if (!isAllowedGitHubUrl(currentUrl)) {
                    throw SecurityException("Disallowed redirect host")
                }
                conn?.disconnect()
                conn = (URL(currentUrl).openConnection() as HttpsURLConnection).apply {
                    requestMethod = "GET"
                    instanceFollowRedirects = false
                    connectTimeout = CONNECT_TIMEOUT_MS
                    readTimeout = READ_TIMEOUT_MS
                    setRequestProperty("User-Agent", "Salat-Android")
                }
                val code = conn.responseCode
                if (code in 300..399) {
                    val next = conn.getHeaderField("Location")
                        ?: throw IllegalStateException("Redirect missing Location header")
                    if (++redirects > MAX_REDIRECTS) {
                        throw IllegalStateException("Too many redirects")
                    }
                    currentUrl = next
                    continue
                }
                if (code != HttpURLConnection.HTTP_OK) {
                    throw IllegalStateException("HTTP $code")
                }
                break
            }

            val totalBytes = conn!!.contentLengthLong.takeIf { it > 0L } ?: info.apkSizeBytes
            var downloaded = 0L
            var lastReportedPercent = -1

            conn.inputStream.use { input ->
                FileOutputStream(tempFile).use { output ->
                    val buffer = ByteArray(16 * 1024)
                    while (true) {
                        val read = input.read(buffer)
                        if (read < 0) break
                        output.write(buffer, 0, read)
                        downloaded += read
                        val percent = if (totalBytes > 0L) {
                            ((downloaded * 100L) / totalBytes).toInt().coerceIn(0, 100)
                        } else {
                            -1
                        }
                        if (percent != lastReportedPercent) {
                            lastReportedPercent = percent
                            onProgress(percent, downloaded, totalBytes)
                        }
                    }
                    output.flush()
                }
            }

            if (downloaded < 4L || !isValidZipHeader(tempFile)) {
                tempFile.delete()
                return@withContext Result.failure(IllegalStateException("Downloaded file is not a valid APK"))
            }

            if (targetFile.exists()) targetFile.delete()
            if (!tempFile.renameTo(targetFile)) {
                tempFile.copyTo(targetFile, overwrite = true)
                tempFile.delete()
            }
            onProgress(100, downloaded, maxOf(totalBytes, downloaded))
            Result.success(targetFile)
        } catch (e: Exception) {
            tempFile.delete()
            Result.failure(e)
        } finally {
            conn?.disconnect()
        }
    }

    private fun isValidZipHeader(file: File): Boolean {
        return try {
            file.inputStream().use { ins ->
                val b0 = ins.read()
                val b1 = ins.read()
                b0 == 0x50 && b1 == 0x4B // 'P', 'K'
            }
        } catch (_: Exception) {
            false
        }
    }

    fun installApk(context: Context, apkFile: File): InstallLaunchResult {
        if (!apkFile.exists()) {
            return InstallLaunchResult.Failed("APK file missing")
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
            !context.packageManager.canRequestPackageInstalls()
        ) {
            return InstallLaunchResult.NeedsUnknownSourcePermission
        }
        return try {
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                apkFile
            )
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            InstallLaunchResult.Launched
        } catch (e: Exception) {
            InstallLaunchResult.Failed(e.message ?: "Unable to launch installer")
        }
    }

    fun openUnknownSourcesSettings(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val intent = Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${context.packageName}")
            ).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            runCatching { context.startActivity(intent) }
        }
    }

    fun openReleasePage(context: Context, url: String) {
        val safeUrl = if (isAllowedGitHubUrl(url)) url else RELEASES_PAGE_URL
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(safeUrl)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }

    fun clearOldUpdates(context: Context) {
        runCatching {
            val dir = File(context.cacheDir, UPDATES_DIR)
            if (dir.exists()) {
                dir.listFiles()?.forEach { it.delete() }
            }
        }
    }
}
