# FORGE Localization Guide

FORGE uses a strongly-typed, zero-restart localization architecture in `com.example.forge.domain.i18n` so that **UI text, domain enums, notifications, Excel exports, generated plans, and all 120+ exercises** switch live without recreating activities or losing workout state.

## Architecture Overview

- **`AppLanguage.kt`** — Registry of supported languages (`RU`, `EN`, plus future languages). Defaults on first install via `Locale.getDefault()`.
- **`Strings.kt`** — Typed contract (`AppStrings`) divided into modular feature blocks (`nav`, `common`, `wizard`, `workout`, `catalog`, `progress`, `tools`, `settings`, `info`, `timer`, `charts`, `plate`, `rpe`, `enums`, `planGen`, `export`, `toast`).
- **`StringsRu.kt` / `StringsEn.kt`** — Complete translation bundles implementing `AppStrings`. Because it is typed Kotlin, missing fields are caught immediately by the compiler.
- **`StringsRegistry.kt`** — Maps `AppLanguage -> AppStrings`, provided into Compose via `ForgeTheme.strings` (`LocalForgeStrings`) and accessible in non-UI services/ViewModels/exporters.
- **`ExerciseCatalogI18n.kt`** — Translates built-in exercises (`ExerciseLanguagePack`), coaching cues, secondary muscles, starter programs, day codes/titles, and block labels without altering the Room database schema. Unmapped custom or future items fall back cleanly to English.
- **`LocalizationCompletenessTest.kt`** — Automated unit test validating every enum, RPE description, built-in exercise name, form cue, secondary muscle tag, starter program, and generated plan across all registered languages.

## How to Add a New Language (e.g. German — `DE`)

1. **Register the language** in `app/src/main/java/com/example/forge/domain/i18n/AppLanguage.kt`:
   ```kotlin
   DE("de", "Deutsch", "German", "DE", "de")
   ```
   It will immediately appear in the **Settings** language selector and the **Onboarding Plan Wizard**.

2. **Create the translation file** by copying `StringsEn.kt` to `StringsDe.kt`:
   - Rename the top-level object to `val StringsDe = AppStrings(...)` with `language = AppLanguage.DE`.
   - Translate each group (`nav`, `wizard`, `workout`, etc.). The Kotlin compiler ensures 100% key coverage.

3. **Wire it in `StringsRegistry.kt`**:
   ```kotlin
   AppLanguage.DE -> StringsDe
   ```

4. *(Optional)* **Add translated exercise names & cues** in `ExerciseCatalogI18n.kt` by registering an `ExerciseLanguagePack` inside `extraPacksByLang`. Any exercise without a custom entry automatically falls back to English.

5. **Verify with automated tests**:
   ```powershell
   .\gradlew.bat testDebugUnitTest
   ```
   `LocalizationCompletenessTest` checks that all enums, export headers, RPE tables, programs, and exercises are properly localized.
