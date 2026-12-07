package com.example.forge.domain.update

import com.example.forge.data.update.GitHubAssetDto
import com.example.forge.data.update.GitHubReleaseDto
import com.example.forge.data.update.GitHubUpdateManager
import com.example.forge.data.update.UpdateManifestDto
import com.example.forge.data.update.UpdateManifestEntryDto
import com.example.forge.domain.model.UpdateChannel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class VersionComparatorTest {

    @Test
    fun parsesAndComparesBetaAndStableVersionsCorrectly() {
        assertTrue(VersionComparator.isUpdateAvailable("0.2 BETA", "v0.2"))
        assertTrue(VersionComparator.isUpdateAvailable("0.2 BETA", "v0.3-beta"))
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
    fun selectFromManifestPicksCorrectReleasePerChannelWithoutApiCalls() {
        val manifest = UpdateManifestDto(
            stable = UpdateManifestEntryDto(
                tagName = "v0.4",
                releaseName = "FORGE v0.4",
                changelog = "Stable notes",
                isPreRelease = false,
                apkName = "FORGE-v0.4.apk",
                apkUrl = "https://github.com/Briclyaz/FORGE/releases/download/v0.4/FORGE-v0.4.apk",
                apkSizeBytes = 12_000_000L
            ),
            beta = UpdateManifestEntryDto(
                tagName = "v0.4.1-beta",
                releaseName = "FORGE v0.4.1-beta",
                changelog = "Beta notes",
                isPreRelease = true,
                apkName = "FORGE-v0.4.1-beta.apk",
                apkUrl = "https://github.com/Briclyaz/FORGE/releases/download/v0.4.1-beta/FORGE-v0.4.1-beta.apk",
                apkSizeBytes = 12_100_000L
            )
        )

        val betaPick = GitHubUpdateManager.selectFromManifest(manifest, UpdateChannel.BETA, "0.4 BETA")
        assertNotNull(betaPick)
        assertEquals("v0.4.1-beta", betaPick?.tagName)
        assertEquals("Beta notes", betaPick?.changelog)

        val stablePick = GitHubUpdateManager.selectFromManifest(manifest, UpdateChannel.STABLE, "0.3")
        assertNotNull(stablePick)
        assertEquals("v0.4", stablePick?.tagName)
        assertFalse(stablePick?.isPreRelease == true)

        val alreadyLatest = GitHubUpdateManager.selectFromManifest(manifest, UpdateChannel.BETA, "0.4.1 BETA")
        assertNull(alreadyLatest)
    }
}
