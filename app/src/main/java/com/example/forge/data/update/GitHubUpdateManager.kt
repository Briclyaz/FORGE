package com.example.forge.data.update

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import com.example.forge.BuildConfig
import com.example.forge.domain.model.UpdateChannel
import com.example.forge.domain.update.ParsedAppVersion
import com.example.forge.domain.update.VersionComparator
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import kotlin.coroutines.coroutineContext

@Serializable
data class UpdateManifestDto(
    val schemaVersion: Int = 1,
    val updatedAt: String = "",
    val stable: UpdateManifestEntryDto? = null,
    val beta: UpdateManifestEntryDto? = null
)

@Serializable
data class UpdateManifestEntryDto(
    val tagName: String,
    val releaseName: String = "",
    val changelog: String = "",
    val isPreRelease: Boolean = false,
    val publishedAt: String = "",
    val htmlUrl: String = "",
    val apkName: String,
    val apkUrl: String,
    val apkSizeBytes: Long = 0L
)

@Serializable
data class GitHubReleaseDto(
    @SerialName("tag_name") val tagName: String,
    @SerialName("name") val name: String = "",
    @SerialName("body") val body: String = "",
    @SerialName("draft") val draft: Boolean = false,
    @SerialName("prerelease") val prerelease: Boolean = false,
    @SerialName("published_at") val publishedAt: String = "",
    @SerialName("html_url") val htmlUrl: String = "",
    @SerialName("assets") val assets: List<GitHubAssetDto> = emptyList()
)

@Serializable
data class GitHubAssetDto(
    @SerialName("name") val name: String,
    @SerialName("browser_download_url") val browserDownloadUrl: String,
    @SerialName("size") val size: Long = 0L,
    @SerialName("content_type") val contentType: String = ""
)

data class UpdateReleaseInfo(
    val tagName: String,
    val displayVersion: String,
    val releaseName: String,
    val changelog: String,
    val isPreRelease: Boolean,
    val publishedAt: String,
    val htmlUrl: String,
    val apkName: String,
    val apkUrl: String,
    val apkSizeBytes: Long
)

sealed interface UpdateCheckResult {
    data class UpdateAvailable(val release: UpdateReleaseInfo) : UpdateCheckResult
    data object UpToDate : UpdateCheckResult
    data class Error(val message: String, val isRateLimit: Boolean = false) : UpdateCheckResult
}

object GitHubUpdateManager {
    private const val REPO_OWNER = "Briclyaz"
    private const val REPO_NAME = "FORGE"
    private const val MANIFEST_RAW_ENDPOINT =
        "https://raw.githubusercontent.com/$REPO_OWNER/$REPO_NAME/releases-meta/update.json"
    private const val MANIFEST_JSDELIVR_ENDPOINT =
        "https://cdn.jsdelivr.net/gh/$REPO_OWNER/$REPO_NAME@releases-meta/update.json"
    private const val RELEASES_ENDPOINT =
        "https://api.github.com/repos/$REPO_OWNER/$REPO_NAME/releases?per_page=15"
    private const val CONNECT_TIMEOUT_MS = 10_000
    private const val READ_TIMEOUT_MS = 15_000
    private const val MAX_REDIRECTS = 5

    private val json = Json { ignoreUnknownKeys = true }

    /**
     * Checks for updates using zero-rate-limit CDN manifests first (immune to mobile CGNAT/VPN
     * GitHub API rate limits), falling back to GitHub REST API only if CDN endpoints fail.
     */
    suspend fun checkForUpdate(
        channel: UpdateChannel,
        currentVersionName: String = BuildConfig.VERSION_NAME
    ): UpdateCheckResult = withContext(Dispatchers.IO) {
        val cacheBuster = System.currentTimeMillis() / 60_000L
        val manifestUrls = listOf(
            "$MANIFEST_RAW_ENDPOINT?t=$cacheBuster",
            "$MANIFEST_JSDELIVR_ENDPOINT?t=$cacheBuster"
        )

        var lastError: Throwable? = null
        for (url in manifestUrls) {
            try {
                val manifest = fetchManifest(url, currentVersionName)
                if (manifest != null) {
                    val best = selectFromManifest(manifest, channel, currentVersionName)
                    return@withContext if (best != null) {
                        UpdateCheckResult.UpdateAvailable(best)
                    } else {
                        UpdateCheckResult.UpToDate
                    }
                }
            } catch (ce: CancellationException) {
                throw ce
            } catch (t: Throwable) {
                lastError = t
            }
        }

        // Fallback to GitHub REST API if CDN manifest is unavailable
        try {
            val conn = (URL(RELEASES_ENDPOINT).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = CONNECT_TIMEOUT_MS
                readTimeout = READ_TIMEOUT_MS
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("X-GitHub-Api-Version", "2022-11-28")
                setRequestProperty("User-Agent", "FORGE-Android/$currentVersionName")
            }

            val code = conn.responseCode
            if (code == 403 || code == 429) {
                conn.disconnect()
                return@withContext UpdateCheckResult.Error(
                    message = "GitHub API rate limit ($code)",
                    isRateLimit = true
                )
            }
            if (code !in 200..299) {
                conn.disconnect()
                return@withContext UpdateCheckResult.Error(message = "HTTP $code")
            }

            val bodyText = conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            conn.disconnect()

            val releases = json.decodeFromString<List<GitHubReleaseDto>>(bodyText)
            val best = selectLatestUpdate(releases, channel, currentVersionName)
            if (best != null) {
                UpdateCheckResult.UpdateAvailable(best)
            } else {
                UpdateCheckResult.UpToDate
            }
        } catch (ce: CancellationException) {
            throw ce
        } catch (t: Throwable) {
            val err = t.message ?: lastError?.message ?: t::class.java.simpleName
            UpdateCheckResult.Error(message = err)
        }
    }

    private fun fetchManifest(url: String, currentVersionName: String): UpdateManifestDto? {
        val conn = (URL(url).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = CONNECT_TIMEOUT_MS
            readTimeout = READ_TIMEOUT_MS
            useCaches = false
            setRequestProperty("Cache-Control", "no-cache")
            setRequestProperty("User-Agent", "FORGE-Android/$currentVersionName")
        }
        return try {
            val code = conn.responseCode
            if (code !in 200..299) return null
            val bodyText = conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            json.decodeFromString<UpdateManifestDto>(bodyText)
        } finally {
            conn.disconnect()
        }
    }

    internal fun selectFromManifest(
        manifest: UpdateManifestDto,
        channel: UpdateChannel,
        currentVersionName: String
    ): UpdateReleaseInfo? {
        val currentVersion = VersionComparator.parseOrNull(currentVersionName) ?: return null
        val candidates = when (channel) {
            UpdateChannel.STABLE -> listOfNotNull(manifest.stable)
            UpdateChannel.BETA -> listOfNotNull(manifest.beta, manifest.stable)
        }.mapNotNull { entry ->
            if (entry.apkUrl.isBlank()) return@mapNotNull null
            val preRelease = entry.isPreRelease || VersionComparator.looksPreRelease(entry.tagName, entry.releaseName)
            if (channel == UpdateChannel.STABLE && preRelease) return@mapNotNull null
            val parsed = VersionComparator.parseBest(entry.tagName, entry.releaseName) ?: return@mapNotNull null
            if (parsed <= currentVersion) return@mapNotNull null
            Triple(entry, parsed, preRelease)
        }

        val best = candidates.maxWithOrNull(compareBy<Triple<UpdateManifestEntryDto, ParsedAppVersion, Boolean>> { it.second }.thenBy { it.first.publishedAt })
            ?: return null

        val entry = best.first
        val cleanTag = entry.tagName.trim()
        val display = if (cleanTag.startsWith("v", ignoreCase = true)) cleanTag else "v$cleanTag"
        return UpdateReleaseInfo(
            tagName = cleanTag,
            displayVersion = display,
            releaseName = entry.releaseName.ifBlank { display },
            changelog = entry.changelog.trim(),
            isPreRelease = best.third,
            publishedAt = entry.publishedAt,
            htmlUrl = entry.htmlUrl,
            apkName = entry.apkName,
            apkUrl = entry.apkUrl,
            apkSizeBytes = entry.apkSizeBytes
        )
    }

    internal fun selectLatestUpdate(
        releases: List<GitHubReleaseDto>,
        channel: UpdateChannel,
        currentVersionName: String
    ): UpdateReleaseInfo? {
        val currentVersion = VersionComparator.parseOrNull(currentVersionName) ?: return null

        data class Candidate(
            val dto: GitHubReleaseDto,
            val parsed: ParsedAppVersion,
            val asset: GitHubAssetDto,
            val isPreRelease: Boolean
        )

        val candidates = releases.mapNotNull { dto ->
            if (dto.draft) return@mapNotNull null
            val preRelease = dto.prerelease || VersionComparator.looksPreRelease(dto.tagName, dto.name)
            if (channel == UpdateChannel.STABLE && preRelease) return@mapNotNull null

            val parsed = VersionComparator.parseBest(dto.tagName, dto.name) ?: return@mapNotNull null
            if (parsed <= currentVersion) return@mapNotNull null

            val apkAsset = pickApkAsset(dto.assets) ?: return@mapNotNull null
            Candidate(dto = dto, parsed = parsed, asset = apkAsset, isPreRelease = preRelease)
        }

        val best = candidates.maxWithOrNull(compareBy<Candidate> { it.parsed }.thenBy { it.dto.publishedAt })
            ?: return null

        val cleanTag = best.dto.tagName.trim()
        val display = if (cleanTag.startsWith("v", ignoreCase = true)) cleanTag else "v$cleanTag"
        return UpdateReleaseInfo(
            tagName = cleanTag,
            displayVersion = display,
            releaseName = best.dto.name.ifBlank { display },
            changelog = best.dto.body.trim(),
            isPreRelease = best.isPreRelease,
            publishedAt = best.dto.publishedAt,
            htmlUrl = best.dto.htmlUrl,
            apkName = best.asset.name,
            apkUrl = best.asset.browserDownloadUrl,
            apkSizeBytes = best.asset.size
        )
    }

    internal fun pickApkAsset(assets: List<GitHubAssetDto>): GitHubAssetDto? {
        val apks = assets.filter { it.name.endsWith(".apk", ignoreCase = true) }
        if (apks.isEmpty()) return null
        if (apks.size == 1) return apks.first()

        val abis = Build.SUPPORTED_ABIS.orEmpty()
        for (abi in abis) {
            apks.firstOrNull { it.name.contains(abi, ignoreCase = true) }?.let { return it }
        }
        apks.firstOrNull { it.name.contains("universal", ignoreCase = true) }?.let { return it }
        return apks.first()
    }

    suspend fun downloadApk(
        context: Context,
        release: UpdateReleaseInfo,
        onProgress: (progress: Float?, downloadedBytes: Long, totalBytes: Long) -> Unit
    ): File = withContext(Dispatchers.IO) {
        val updatesDir = File(context.cacheDir, "updates").apply {
            if (exists()) {
                listFiles()?.forEach { it.delete() }
            } else {
                mkdirs()
            }
        }
        val partFile = File(updatesDir, "forge-update.apk.part")
        val targetFile = File(updatesDir, "forge-update.apk")

        val conn = openConnectionFollowingRedirects(release.apkUrl)
        try {
            val code = conn.responseCode
            if (code !in 200..299) {
                throw IllegalStateException("Download failed with HTTP $code")
            }

            val contentLength = conn.contentLengthLong.takeIf { it > 0L } ?: release.apkSizeBytes
            var downloaded = 0L
            var lastReportedAt = 0L

            conn.inputStream.use { input ->
                FileOutputStream(partFile).use { output ->
                    val buffer = ByteArray(16 * 1024)
                    while (true) {
                        coroutineContext.ensureActive()
                        val read = input.read(buffer)
                        if (read == -1) break
                        output.write(buffer, 0, read)
                        downloaded += read

                        val now = System.currentTimeMillis()
                        if (now - lastReportedAt >= 80L) {
                            lastReportedAt = now
                            val fraction = if (contentLength > 0L) {
                                (downloaded.toFloat() / contentLength.toFloat()).coerceIn(0f, 1f)
                            } else null
                            onProgress(fraction, downloaded, contentLength)
                        }
                    }
                    output.flush()
                }
            }

            if (downloaded <= 0L || (release.apkSizeBytes > 0L && downloaded != release.apkSizeBytes)) {
                partFile.delete()
                throw IllegalStateException("Downloaded APK size mismatch ($downloaded / ${release.apkSizeBytes})")
            }

            onProgress(1f, downloaded, contentLength.coerceAtLeast(downloaded))
            if (targetFile.exists()) targetFile.delete()
            if (!partFile.renameTo(targetFile)) {
                partFile.copyTo(targetFile, overwrite = true)
                partFile.delete()
            }
            targetFile
        } catch (t: Throwable) {
            partFile.delete()
            throw t
        } finally {
            conn.disconnect()
        }
    }

    private fun openConnectionFollowingRedirects(initialUrl: String): HttpURLConnection {
        var currentUrl = initialUrl
        repeat(MAX_REDIRECTS) {
            val conn = (URL(currentUrl).openConnection() as HttpURLConnection).apply {
                instanceFollowRedirects = false
                connectTimeout = CONNECT_TIMEOUT_MS
                readTimeout = READ_TIMEOUT_MS * 2
                setRequestProperty("User-Agent", "FORGE-Android/${BuildConfig.VERSION_NAME}")
            }
            val code = conn.responseCode
            if (code in listOf(301, 302, 303, 307, 308)) {
                val location = conn.getHeaderField("Location")
                conn.disconnect()
                if (location.isNullOrBlank()) {
                    throw IllegalStateException("Redirect ($code) without Location header")
                }
                currentUrl = URL(URL(currentUrl), location).toString()
            } else {
                return conn
            }
        }
        throw IllegalStateException("Too many redirects while downloading APK")
    }

    fun canInstallPackages(context: Context): Boolean =
        context.packageManager.canRequestPackageInstalls()

    fun buildInstallSettingsIntent(context: Context): Intent =
        Intent(
            Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
            Uri.parse("package:${context.packageName}")
        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

    fun launchApkInstaller(context: Context, apkFile: File): Boolean {
        if (!apkFile.exists() || !canInstallPackages(context)) return false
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
        return true
    }

    fun formatBytesMb(bytes: Long): String {
        if (bytes <= 0L) return ""
        val mb = bytes / (1024.0 * 1024.0)
        return String.format(java.util.Locale.US, "%.1f MB", mb)
    }
}
