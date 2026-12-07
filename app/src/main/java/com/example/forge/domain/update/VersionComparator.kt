package com.example.forge.domain.update

/**
 * Semantic version parser and comparator supporting tags and BuildConfig names such as:
 * "0.2 BETA", "v0.2", "v0.3-beta", "v0.3.1-beta.2", "0.3.0-rc1", "v1.0.0".
 */
data class ParsedAppVersion(
    val major: Int,
    val minor: Int,
    val patch: Int,
    val preReleaseStage: Int, // 0=dev/alpha, 1=beta/preview, 2=rc, Int.MAX_VALUE=stable
    val preReleaseNumber: Int,
    val raw: String
) : Comparable<ParsedAppVersion> {

    val isPreRelease: Boolean
        get() = preReleaseStage < STABLE_STAGE

    override fun compareTo(other: ParsedAppVersion): Int {
        if (major != other.major) return major.compareTo(other.major)
        if (minor != other.minor) return minor.compareTo(other.minor)
        if (patch != other.patch) return patch.compareTo(other.patch)
        if (preReleaseStage != other.preReleaseStage) return preReleaseStage.compareTo(other.preReleaseStage)
        return preReleaseNumber.compareTo(other.preReleaseNumber)
    }

    companion object {
        const val STAGE_ALPHA = 0
        const val STAGE_BETA = 1
        const val STAGE_RC = 2
        const val STABLE_STAGE = Int.MAX_VALUE
    }
}

object VersionComparator {
    private val VERSION_REGEX = Regex(
        pattern = """^[vV]?\s*(\d+)(?:\.(\d+))?(?:\.(\d+))?(?:[\s._-]*(alpha|a|dev|beta|b|preview|rc)(?:[\s._-]*(\d+))?)?""",
        option = RegexOption.IGNORE_CASE
    )

    fun parseOrNull(raw: String): ParsedAppVersion? {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return null
        val match = VERSION_REGEX.find(trimmed) ?: return null

        val major = match.groupValues[1].toIntOrNull() ?: return null
        val minor = match.groupValues[2].toIntOrNull() ?: 0
        val patch = match.groupValues[3].toIntOrNull() ?: 0
        val qualifier = match.groupValues[4].lowercase()
        val qualifierNum = match.groupValues[5].toIntOrNull() ?: 0

        val stage = when (qualifier) {
            "" -> ParsedAppVersion.STABLE_STAGE
            "dev", "alpha", "a" -> ParsedAppVersion.STAGE_ALPHA
            "beta", "b", "preview" -> ParsedAppVersion.STAGE_BETA
            "rc" -> ParsedAppVersion.STAGE_RC
            else -> ParsedAppVersion.STAGE_BETA
        }

        return ParsedAppVersion(
            major = major,
            minor = minor,
            patch = patch,
            preReleaseStage = stage,
            preReleaseNumber = qualifierNum,
            raw = trimmed
        )
    }

    fun parseBest(tagName: String, releaseName: String = ""): ParsedAppVersion? {
        return parseOrNull(tagName) ?: parseOrNull(releaseName)
    }

    fun isUpdateAvailable(
        currentVersionName: String,
        remoteTagName: String,
        remoteReleaseName: String = ""
    ): Boolean {
        val current = parseOrNull(currentVersionName) ?: return false
        val remote = parseBest(remoteTagName, remoteReleaseName) ?: return false
        return remote > current
    }

    fun looksPreRelease(tagName: String, releaseName: String = ""): Boolean {
        val parsed = parseBest(tagName, releaseName)
        if (parsed != null && parsed.isPreRelease) return true
        val combined = "$tagName $releaseName"
        return combined.contains("beta", ignoreCase = true) ||
            combined.contains("alpha", ignoreCase = true) ||
            combined.contains("rc", ignoreCase = true) ||
            combined.contains("preview", ignoreCase = true)
    }
}
