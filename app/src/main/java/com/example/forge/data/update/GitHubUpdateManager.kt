package com.example.forge.data.update

import android.content.ActivityNotFoundException
import android.content.ClipData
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
import java.net.URLDecoder
import java.net.URLEncoder
import kotlin.coroutines.coroutineContext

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

internal data class AtomReleaseEntry(
    val tagName: String,
    val title: String,
    val htmlUrl: String,
    val updatedAt: String,
    val changelogText: String
)

object GitHubUpdateManager {
    private const val REPO_OWNER = "Briclyaz"
    private const val REPO_NAME = "FORGE"
    private const val GITHUB_BASE = "https://github.com"
    private const val RELEASES_ATOM_ENDPOINT = "$GITHUB_BASE/$REPO_OWNER/$REPO_NAME/releases.atom"
    private const val RELEASES_API_ENDPOINT = "https://api.github.com/repos/$REPO_OWNER/$REPO_NAME/releases?per_page=15"
    private const val CONNECT_TIMEOUT_MS = 10_000
    private const val READ_TIMEOUT_MS = 15_000
    private const val MAX_REDIRECTS = 5
    private const val APK_MIME_TYPE = "application/vnd.android.package-archive"

    private val json = Json { ignoreUnknownKeys = true }

    private val ENTRY_REGEX = Regex("<entry>(.*?)</entry>", setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE))
    private val TITLE_REGEX = Regex("<title[^>]*>(.*?)</title>", setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE))
    private val UPDATED_REGEX = Regex("<updated[^>]*>(.*?)</updated>", setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE))
    private val LINK_HREF_REGEX = Regex("""<link[^>]*href="([^"]+/releases/tag/[^"]+)"[^>]*>""", RegexOption.IGNORE_CASE)
    private val CONTENT_REGEX = Regex("<content[^>]*>(.*?)</content>", setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE))
    private val APK_HREF_REGEX = Regex("""href="(/$REPO_OWNER/$REPO_NAME/releases/download/[^"'\s]+\.apk)"""", RegexOption.IGNORE_CASE)
    private val ASSET_ROW_REGEX = Regex("<li[^>]*>(.*?)</li>", setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE))
    private val HUMAN_SIZE_REGEX = Regex("""(\d+(?:\.\d+)?)\s*(GB|MB|KB|Bytes?)\b""", RegexOption.IGNORE_CASE)

    /**
     * Primary path uses github.com/releases.atom + github.com/releases/expanded_assets/<tag>:
     * - Zero GitHub REST API 60 req/hr rate limit (works on shared mobile carrier CGNAT & VPN)
     * - Stays directly on github.com without third-party CDNs or raw.githubusercontent.com
     * Falls back to GitHub REST API only if the Atom feed cannot be fetched or parsed.
     */
    suspend fun checkForUpdate(
        channel: UpdateChannel,
        currentVersionName: String = BuildConfig.VERSION_NAME
    ): UpdateCheckResult = withContext(Dispatchers.IO) {
        var atomError: Throwable? = null
        try {
            val atomResult = checkViaAtomFeed(channel, currentVersionName)
            if (atomResult != null) {
                return@withContext atomResult
            }
        } catch (ce: CancellationException) {
            throw ce
        } catch (t: Throwable) {
            atomError = t
        }

        // Secondary fallback: GitHub REST API
        try {
            val conn = (URL(RELEASES_API_ENDPOINT).openConnection() as HttpURLConnection).apply {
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
            val msg = t.message ?: atomError?.message ?: t::class.java.simpleName
            UpdateCheckResult.Error(message = msg)
        }
    }

    private fun checkViaAtomFeed(
        channel: UpdateChannel,
        currentVersionName: String
    ): UpdateCheckResult? {
        val atomXml = fetchText(RELEASES_ATOM_ENDPOINT, currentVersionName) ?: return null
        val entries = parseAtomReleases(atomXml)
        if (entries.isEmpty()) return null

        val rankedCandidates = rankAtomCandidates(entries, channel, currentVersionName)
        if (rankedCandidates.isEmpty()) return UpdateCheckResult.UpToDate

        // Inspect top candidates in descending version order until we find one with an .apk asset
        for ((entry, isPre) in rankedCandidates.take(5)) {
            val encodedTag = URLEncoder.encode(entry.tagName, "UTF-8").replace("+", "%20")
            val assetsUrl = "$GITHUB_BASE/$REPO_OWNER/$REPO_NAME/releases/expanded_assets/$encodedTag"
            val assetsHtml = fetchText(assetsUrl, currentVersionName) ?: continue
            val apkAssets = parseExpandedAssetsApks(assetsHtml)
            val chosen = pickApkAsset(apkAssets) ?: continue

            val cleanTag = entry.tagName.trim()
            val display = if (cleanTag.startsWith("v", ignoreCase = true)) cleanTag else "v$cleanTag"
            return UpdateCheckResult.UpdateAvailable(
                UpdateReleaseInfo(
                    tagName = cleanTag,
                    displayVersion = display,
                    releaseName = entry.title.ifBlank { display },
                    changelog = entry.changelogText,
                    isPreRelease = isPre,
                    publishedAt = entry.updatedAt,
                    htmlUrl = entry.htmlUrl,
                    apkName = chosen.name,
                    apkUrl = chosen.browserDownloadUrl,
                    apkSizeBytes = chosen.size
                )
            )
        }
        return UpdateCheckResult.UpToDate
    }

    private fun fetchText(url: String, currentVersionName: String): String? {
        val conn = (URL(url).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = CONNECT_TIMEOUT_MS
            readTimeout = READ_TIMEOUT_MS
            useCaches = false
            setRequestProperty("Accept", "application/atom+xml, application/xml, text/html, */*")
            setRequestProperty("Cache-Control", "no-cache")
            setRequestProperty("User-Agent", "FORGE-Android/$currentVersionName")
        }
        return try {
            if (conn.responseCode !in 200..299) null
            else conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        } finally {
            conn.disconnect()
        }
    }

    internal fun parseAtomReleases(atomXml: String): List<AtomReleaseEntry> {
        return ENTRY_REGEX.findAll(atomXml).mapNotNull { match ->
            val block = match.groupValues[1]
            val htmlUrl = LINK_HREF_REGEX.find(block)?.groupValues?.get(1)?.trim() ?: return@mapNotNull null
            val rawTag = htmlUrl.substringAfter("/releases/tag/", "").substringBefore("?").substringBefore("#")
            if (rawTag.isBlank()) return@mapNotNull null
            val tagName = runCatching { URLDecoder.decode(rawTag, "UTF-8") }.getOrDefault(rawTag)
            val title = decodeXmlEntities(TITLE_REGEX.find(block)?.groupValues?.get(1).orEmpty()).trim()
            val updatedAt = UPDATED_REGEX.find(block)?.groupValues?.get(1).orEmpty().trim()
            val rawContent = CONTENT_REGEX.find(block)?.groupValues?.get(1).orEmpty()
            val changelog = htmlToPlainText(decodeXmlEntities(rawContent))
            AtomReleaseEntry(
                tagName = tagName,
                title = title,
                htmlUrl = htmlUrl,
                updatedAt = updatedAt,
                changelogText = changelog
            )
        }.toList()
    }

    internal fun rankAtomCandidates(
        entries: List<AtomReleaseEntry>,
        channel: UpdateChannel,
        currentVersionName: String
    ): List<Pair<AtomReleaseEntry, Boolean>> {
        val currentVersion = VersionComparator.parseOrNull(currentVersionName) ?: return emptyList()
        data class Candidate(
            val entry: AtomReleaseEntry,
            val parsed: ParsedAppVersion,
            val isPreRelease: Boolean
        )
        return entries.mapNotNull { entry ->
            val isPre = VersionComparator.looksPreRelease(entry.tagName, entry.title)
            if (channel == UpdateChannel.STABLE && isPre) return@mapNotNull null
            val parsed = VersionComparator.parseBest(entry.tagName, entry.title) ?: return@mapNotNull null
            if (parsed <= currentVersion) return@mapNotNull null
            Candidate(entry, parsed, isPre)
        }.sortedWith(
            compareByDescending<Candidate> { it.parsed }.thenByDescending { it.entry.updatedAt }
        ).map { it.entry to it.isPreRelease }
    }

    internal fun parseExpandedAssetsApks(html: String): List<GitHubAssetDto> {
        val sizeByPath = linkedMapOf<String, Long>()
        for (rowMatch in ASSET_ROW_REGEX.findAll(html)) {
            val row = rowMatch.groupValues[1]
            val hrefMatch = APK_HREF_REGEX.find(row) ?: continue
            val relPath = hrefMatch.groupValues[1]
            val sizeBytes = parseHumanSizeBytes(row)
            sizeByPath[relPath] = sizeBytes
        }

        val paths = APK_HREF_REGEX.findAll(html)
            .map { it.groupValues[1] }
            .distinct()
            .toList()

        return paths.map { relPath ->
            val rawName = relPath.substringAfterLast('/')
            val fileName = runCatching { URLDecoder.decode(rawName, "UTF-8") }.getOrDefault(rawName)
            GitHubAssetDto(
                name = fileName,
                browserDownloadUrl = "$GITHUB_BASE$relPath",
                size = sizeByPath[relPath] ?: 0L
            )
        }
    }

    private fun parseHumanSizeBytes(snippet: String): Long {
        val m = HUMAN_SIZE_REGEX.find(snippet) ?: return 0L
        val num = m.groupValues[1].toDoubleOrNull() ?: return 0L
        return when (m.groupValues[2].uppercase()) {
            "GB" -> (num * 1024 * 1024 * 1024).toLong()
            "MB" -> (num * 1024 * 1024).toLong()
            "KB" -> (num * 1024).toLong()
            else -> num.toLong()
        }
    }

    internal fun htmlToPlainText(html: String): String {
        if (html.isBlank()) return ""
        return html
            .replace(Regex("<li[^>]*>", RegexOption.IGNORE_CASE), "• ")
            .replace(Regex("</(h[1-6]|p|li|div|ul|ol)>|<br\\s*/?>", RegexOption.IGNORE_CASE), "\n")
            .replace(Regex("<[^>]+>"), "")
            .let { decodeXmlEntities(it) }
            .lines()
            .map { it.trim() }
            .fold(mutableListOf<String>()) { acc, line ->
                if (line.isNotEmpty() || (acc.isNotEmpty() && acc.last().isNotEmpty())) {
                    acc.add(line)
                }
                acc
            }
            .joinToString("\n")
            .trim()
    }

    private fun decodeXmlEntities(raw: String): String = raw
        .replace("&lt;", "<")
        .replace("&gt;", ">")
        .replace("&quot;", "\"")
        .replace("&#39;", "'")
        .replace("&apos;", "'")
        .replace("&nbsp;", " ")
        .replace("&amp;", "&")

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

            val exactServerLength = conn.contentLengthLong.takeIf { it > 0L } ?: 0L
            val displayTotalLength = if (exactServerLength > 0L) exactServerLength else release.apkSizeBytes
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
                            val fraction = if (displayTotalLength > 0L) {
                                (downloaded.toFloat() / displayTotalLength.toFloat()).coerceIn(0f, 1f)
                            } else null
                            onProgress(fraction, downloaded, displayTotalLength)
                        }
                    }
                    output.flush()
                }
            }

            if (downloaded <= 0L || (exactServerLength > 0L && downloaded != exactServerLength)) {
                partFile.delete()
                throw IllegalStateException("Downloaded APK size mismatch ($downloaded / $exactServerLength)")
            }

            onProgress(1f, downloaded, displayTotalLength.coerceAtLeast(downloaded))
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

    fun openInstallSettings(context: Context) {
        try {
            context.startActivity(buildInstallSettingsIntent(context))
        } catch (_: ActivityNotFoundException) {
            val fallback = Intent(
                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.parse("package:${context.packageName}")
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(fallback)
        }
    }

    fun launchApkInstaller(context: Context, apkFile: File): Boolean {
        if (!apkFile.exists() || !canInstallPackages(context)) return false
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            apkFile
        )
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, APK_MIME_TYPE)
            clipData = ClipData(apkFile.name, arrayOf(APK_MIME_TYPE), ClipData.Item(uri))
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
