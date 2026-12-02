package com.example.forge.domain.i18n

import kotlinx.serialization.Serializable
import java.util.Locale

/**
 * Supported UI languages in FORGE.
 *
 * To add a new language:
 * 1. Add an enum entry below (e.g., DE("de", "Deutsch", "German", "DE", "de")).
 * 2. Create `StringsDe.kt` implementing [AppStrings] and wire it in [StringsRegistry].
 * 3. Optionally add exercise translations in [ExerciseCatalogI18n] (falls back to English).
 * 4. Run `./gradlew testDebugUnitTest` to verify completeness.
 */
@Serializable
enum class AppLanguage(
    val code: String,
    val nativeName: String,
    val englishName: String,
    val shortCode: String,
    val localeTag: String
) {
    RU(
        code = "ru",
        nativeName = "Русский",
        englishName = "Russian",
        shortCode = "RU",
        localeTag = "ru"
    ),
    EN(
        code = "en",
        nativeName = "English",
        englishName = "English",
        shortCode = "EN",
        localeTag = "en"
    );

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: systemDefault()

        fun systemDefault(): AppLanguage =
            if (Locale.getDefault().language.equals("ru", ignoreCase = true)) RU else EN
    }
}
