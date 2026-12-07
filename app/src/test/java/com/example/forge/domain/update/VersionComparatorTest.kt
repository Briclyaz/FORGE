package com.example.forge.domain.update

import com.example.forge.data.update.GitHubAssetDto
import com.example.forge.data.update.GitHubReleaseDto
import com.example.forge.data.update.GitHubUpdateManager
import com.example.forge.domain.model.UpdateChannel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.w3c.dom.Element
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

class VersionComparatorTest {

    @Test
    fun parsesAndComparesBetaAndStableVersionsCorrectly() {
        assertTrue(VersionComparator.isUpdateAvailable("0.2 BETA", "v0.2"))
        assertTrue(VersionComparator.isUpdateAvailable("0.2 BETA", "v0.3-beta"))
        assertTrue(VersionComparator.isUpdateAvailable("0.4 BETA", "v0.4.1-beta"))
        assertTrue(VersionComparator.isUpdateAvailable("0.2", "v0.10.0"))
        assertTrue(VersionComparator.isUpdateAvailable("0.3-beta.1", "v0.3-beta.2"))
        assertTrue(VersionComparator.isUpdateAvailable("0.3-alpha", "0.3-beta"))
        assertTrue(VersionComparator.isUpdateAvailable("0.3-beta", "0.3-rc1"))
        assertTrue(VersionComparator.isUpdateAvailable("0.3-rc1", "v0.3"))

        assertFalse(VersionComparator.isUpdateAvailable("0.2 BETA", "v0.2-beta"))
        assertFalse(VersionComparator.isUpdateAvailable("0.2", "v0.2-beta"))
        assertFalse(VersionComparator.isUpdateAvailable("0.3", "v0.2.9"))
    }

    @Test
    fun selectLatestUpdateRespectsChannelDraftsAndApkPresence() {
        val releases = listOf(
            GitHubReleaseDto(
                tagName = "v0.4-beta",
                name = "FORGE v0.4 BETA",
                prerelease = true,
                assets = listOf(GitHubAssetDto("forge-v0.4-beta.apk", "https://example.com/0.4b.apk", 1024))
            ),
            GitHubReleaseDto(
                tagName = "v0.5",
                name = "Draft release",
                draft = true,
                assets = listOf(GitHubAssetDto("forge-v0.5.apk", "https://example.com/0.5.apk", 1024))
            ),
            GitHubReleaseDto(
                tagName = "v0.3.1",
                name = "No APK yet",
                prerelease = false,
                assets = listOf(GitHubAssetDto("notes.txt", "https://example.com/notes.txt", 100))
            ),
            GitHubReleaseDto(
                tagName = "v0.3",
                name = "FORGE v0.3",
                prerelease = false,
                assets = listOf(GitHubAssetDto("forge-v0.3.apk", "https://example.com/0.3.apk", 2048))
            )
        )

        val stablePick = GitHubUpdateManager.selectLatestUpdate(
            releases = releases,
            channel = UpdateChannel.STABLE,
            currentVersionName = "0.2 BETA"
        )
        assertNotNull(stablePick)
        assertEquals("v0.3", stablePick?.tagName)
        assertEquals("https://example.com/0.3.apk", stablePick?.apkUrl)

        val betaPick = GitHubUpdateManager.selectLatestUpdate(
            releases = releases,
            channel = UpdateChannel.BETA,
            currentVersionName = "0.2 BETA"
        )
        assertNotNull(betaPick)
        assertEquals("v0.4-beta", betaPick?.tagName)
        assertTrue(betaPick?.isPreRelease == true)

        val upToDate = GitHubUpdateManager.selectLatestUpdate(
            releases = releases,
            channel = UpdateChannel.STABLE,
            currentVersionName = "0.3"
        )
        assertNull(upToDate)
    }

    @Test
    fun defaultChannelMatchesCurrentBuildTag() {
        assertEquals(UpdateChannel.BETA, UpdateChannel.defaultForVersion("0.2 BETA"))
        assertEquals(UpdateChannel.BETA, UpdateChannel.defaultForVersion("0.3-rc1"))
        assertEquals(UpdateChannel.STABLE, UpdateChannel.defaultForVersion("0.2"))
        assertEquals(UpdateChannel.STABLE, UpdateChannel.defaultForVersion("1.0.0"))
    }

    @Test
    fun parsesGitHubAtomFeedAndExpandedAssetsWithoutApiRateLimit() {
        val sampleAtom = """
            <?xml version="1.0" encoding="UTF-8"?>
            <feed xmlns="http://www.w3.org/2005/Atom">
              <entry>
                <updated>2026-12-07T08:00:00Z</updated>
                <link rel="alternate" type="text/html" href="https://github.com/Briclyaz/FORGE/releases/tag/v0.4.2-beta"/>
                <title>FORGE v0.4.2-beta</title>
                <content type="html">&lt;h2&gt;Что нового&lt;/h2&gt;&lt;ul&gt;&lt;li&gt;Обновления без лимитов&lt;/li&gt;&lt;/ul&gt;</content>
              </entry>
              <entry>
                <updated>2026-12-05T08:00:00Z</updated>
                <link rel="alternate" type="text/html" href="https://github.com/Briclyaz/FORGE/releases/tag/v0.4"/>
                <title>FORGE v0.4</title>
                <content type="html">&lt;p&gt;Стабильный релиз&lt;/p&gt;</content>
              </entry>
            </feed>
        """.trimIndent()

        val entries = GitHubUpdateManager.parseAtomReleases(sampleAtom)
        assertEquals(2, entries.size)
        assertEquals("v0.4.2-beta", entries[0].tagName)
        assertTrue(entries[0].changelogText.contains("• Обновления без лимитов"))

        val betaRanked = GitHubUpdateManager.rankAtomCandidates(entries, UpdateChannel.BETA, "0.4.1 BETA")
        assertEquals(1, betaRanked.size)
        assertEquals("v0.4.2-beta", betaRanked.first().first.tagName)
        assertTrue(betaRanked.first().second)

        val stableRanked = GitHubUpdateManager.rankAtomCandidates(entries, UpdateChannel.STABLE, "0.3")
        assertEquals(1, stableRanked.size)
        assertEquals("v0.4", stableRanked.first().first.tagName)
        assertFalse(stableRanked.first().second)

        val assetsHtml = """
            <ul>
              <li class="Box-row">
                <a href="/Briclyaz/FORGE/releases/download/v0.4.2-beta/FORGE-v0.4.2-beta.apk" rel="nofollow">
                  <span>FORGE-v0.4.2-beta.apk</span>
                </a>
                <span>12.1 MB</span>
              </li>
            </ul>
        """.trimIndent()
        val apks = GitHubUpdateManager.parseExpandedAssetsApks(assetsHtml)
        assertEquals(1, apks.size)
        assertEquals("FORGE-v0.4.2-beta.apk", apks.first().name)
        assertEquals(
            "https://github.com/Briclyaz/FORGE/releases/download/v0.4.2-beta/FORGE-v0.4.2-beta.apk",
            apks.first().browserDownloadUrl
        )
        assertTrue("Expected ~12.1 MB size parsed from HTML", apks.first().size in 12_000_000L..13_000_000L)
    }

    @Test
    fun manifestDeclaresValidFileProviderMetadataAndUpdatePaths() {
        val androidNs = "http://schemas.android.com/apk/res/android"
        val manifestFile = File("src/main/AndroidManifest.xml").takeIf { it.exists() }
            ?: File("app/src/main/AndroidManifest.xml")
        assertTrue("AndroidManifest.xml not found at ${manifestFile.absolutePath}", manifestFile.exists())

        val dbf = DocumentBuilderFactory.newInstance().apply { isNamespaceAware = true }
        val manifestDoc = dbf.newDocumentBuilder().parse(manifestFile)
        val providers = manifestDoc.getElementsByTagName("provider")
        var fileProviderElement: Element? = null
        for (i in 0 until providers.length) {
            val el = providers.item(i) as? Element ?: continue
            if (el.getAttributeNS(androidNs, "name") == "androidx.core.content.FileProvider") {
                fileProviderElement = el
                break
            }
        }
        assertNotNull("androidx.core.content.FileProvider must be declared in AndroidManifest.xml", fileProviderElement)
        val provider = fileProviderElement!!
        assertEquals("\${applicationId}.fileprovider", provider.getAttributeNS(androidNs, "authorities"))
        assertEquals("false", provider.getAttributeNS(androidNs, "exported"))
        assertEquals("true", provider.getAttributeNS(androidNs, "grantUriPermissions"))

        val metaNodes = provider.getElementsByTagName("meta-data")
        var pathsMeta: Element? = null
        for (i in 0 until metaNodes.length) {
            val meta = metaNodes.item(i) as? Element ?: continue
            if (meta.getAttributeNS(androidNs, "name") == "android.support.FILE_PROVIDER_PATHS") {
                pathsMeta = meta
                break
            }
        }
        assertNotNull(
            "FileProvider must declare <meta-data android:name=\"android.support.FILE_PROVIDER_PATHS\">",
            pathsMeta
        )
        assertEquals("@xml/file_paths", pathsMeta!!.getAttributeNS(androidNs, "resource"))

        val pathsFile = File("src/main/res/xml/file_paths.xml").takeIf { it.exists() }
            ?: File("app/src/main/res/xml/file_paths.xml")
        assertTrue("file_paths.xml not found at ${pathsFile.absolutePath}", pathsFile.exists())

        val pathsDoc = dbf.newDocumentBuilder().parse(pathsFile)
        val cachePaths = pathsDoc.getElementsByTagName("cache-path")
        val declaredPaths = buildSet {
            for (i in 0 until cachePaths.length) {
                val item = cachePaths.item(i) as? Element ?: continue
                add(item.getAttribute("path"))
            }
        }
        assertTrue("file_paths.xml must expose cache-path updates/", "updates/" in declaredPaths)
        assertTrue("file_paths.xml must expose cache-path shares/", "shares/" in declaredPaths)
    }
}
