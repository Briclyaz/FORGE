<div align="center">

<img src="branding/png/forge-github-banner-en.png" alt="FORGE — Smart Strength Training Log" width="100%" />

<br /><br />

<p>
  <strong>Offline-first Android strength training companion for set-by-set tracking, scientific RPE/RIR autoregulation,<br />
  barbell plate solving, and progress analytics — with zero ads, zero subscriptions, and zero accounts or cloud servers.</strong>
</p>

<p>
  <a href="README.md">Русский</a>
  &nbsp;·&nbsp;
  <a href="README.en.md"><strong>English</strong></a>
</p>

<p>
  <img src="https://img.shields.io/badge/Android-12%2B%20(API%2031%E2%80%9337)-090A0D?style=for-the-badge&logo=android&logoColor=FF5A1F" alt="Android 12+" />
  <img src="https://img.shields.io/badge/Kotlin-2.3.21-090A0D?style=for-the-badge&logo=kotlin&logoColor=FF5A1F" alt="Kotlin 2.3.21" />
  <img src="https://img.shields.io/badge/Jetpack%20Compose-Material%203-090A0D?style=for-the-badge&logo=jetpackcompose&logoColor=FF5A1F" alt="Jetpack Compose" />
  <img src="https://img.shields.io/badge/Offline--First-100%25%20Local%20Data-FF5A1F?style=for-the-badge" alt="Offline-First" />
  <img src="https://img.shields.io/badge/Version-v0.5.1%20BETA-1B1E26?style=for-the-badge" alt="Version v0.5.1 BETA" />
  <a href="LICENSE"><img src="https://img.shields.io/badge/License-GPL--3.0-1B1E26?style=for-the-badge" alt="GPL-3.0 License" /></a>
</p>

<p>
  <a href="#key-features">Features</a> &nbsp;•&nbsp;
  <a href="#domain-math-engines">Math Engines</a> &nbsp;•&nbsp;
  <a href="#app-screens">Screens</a> &nbsp;•&nbsp;
  <a href="#architecture-and-stack">Architecture</a> &nbsp;•&nbsp;
  <a href="#build-and-testing">Build & Tests</a> &nbsp;•&nbsp;
  <a href="#localization-and-branding">Localization</a>
</p>

</div>

---

## Overview

**FORGE** is engineered for real-world use right beside the squat rack: minimal taps, high-contrast dark surfaces without visual clutter, high-refresh-rate UI fluidity (`90 / 120 / 144+ Hz` display mode negotiation), and deterministic sports-science calculations under the hood.

Every workout log, custom split, body measurement, and user preference stays **strictly on-device** in SQLite (`Room`) and `DataStore` with zero telemetry or cloud accounts. The `INTERNET` permission is used **solely** for optional in-app APK update checks against GitHub Releases (`Briclyaz/FORGE`), which can be toggled off in Settings.

---

## Key Features

<table>
  <tr>
    <td width="50%" valign="top">
      <h3>Zero-Friction Gym Logging</h3>
      <ul>
        <li><strong>Custom Gym Keypad</strong> (<code>GymKeypadBottomSheet</code>) with haptic feedback for fast one-handed weight and rep entry.</li>
        <li><strong>Previous-session hints</strong>, automatic <code>ProgressionEngine</code> weight/rep prefill, and live <code>e1RM</code> computation.</li>
        <li><strong>One-tap warmup &amp; pinned cues:</strong> Warmup (<code>W</code>), Working, Dropset (<code>D</code>), Failure (<code>F</code>), auto-generated warmup sets, and permanent per-exercise cheat-sheet notes.</li>
        <li><strong>Smart swap &amp; history control:</strong> muscle-matched alternative suggestions when equipment is busy, live exercise reordering, keep-screen-awake option, plus editing and repeating past workouts.</li>
        <li><strong>6 weight tracking modes:</strong> barbell total, dumbbell per hand (<code>×2</code> tonnage), unilateral single-side, bodyweight + added load, stack/machine, and cardio.</li>
        <li><strong>Automatic 1RM PR detection</strong> displayed in the post-workout summary.</li>
      </ul>
    </td>
    <td width="50%" valign="top">
      <h3>Interactive Plan Wizard</h3>
      <ul>
        <li><strong>4-step onboarding:</strong> training goal (fat loss, muscle gain, recomposition, strength, general fitness), experience level, anthropometry, and equipment access.</li>
        <li><strong>Flexible schedule (2–6 days/week):</strong> Full-Body, Upper/Lower, or Push/Pull/Legs tailored for a full gym, barbell/dumbbell setup, dumbbells-only, or bodyweight/pull-up bar.</li>
        <li><strong>Nutrition & BMI calculation:</strong> separate calorie, macro, and daily step targets for training vs. rest days.</li>
        <li><strong>Starting 1RM benchmarks:</strong> safe automatic strength estimates by sex, body weight, and experience — or enter your own PRs.</li>
        <li><strong>Live customization:</strong> swap or add exercises directly before accepting the generated split, or build from scratch.</li>
      </ul>
    </td>
  </tr>
  <tr>
    <td width="50%" valign="top">
      <h3>Exercise Catalog and Builder</h3>
      <ul>
        <li><strong>121 built-in offline exercises</strong> across 10 muscle groups and 8 equipment categories with coaching cues.</li>
        <li><strong>Derived 1RM linking:</strong> accessory exercises can inherit baselines from primary lifts via <code>baseCoef</code>.</li>
        <li><strong>5 starter programs out of the box:</strong> 3-week Full-Body Cut (RPE waves), Universal Full-Body 3×, Upper/Lower 4×, PPL, and Express 45-min Supersets.</li>
        <li><strong>Visual split builder:</strong> create or clone programs, manage days, link supersets, and add custom exercises.</li>
      </ul>
    </td>
    <td width="50%" valign="top">
      <h3>Analytics, Nutrition and Body Composition</h3>
      <ul>
        <li><strong>Progress charts:</strong> 7-day set volume per muscle group, per-exercise <code>e1RM</code> trend curves, session tonnage bars, and bench index.</li>
        <li><strong>Modular nutrition & step journal:</strong> calories vs. target, macro split donut, quick-step preset button, sleep, water, and a 5-day moving weight trend.</li>
        <li><strong>Body measurements & composition:</strong> 6 circumferences + gender-aware <strong>US Navy</strong> body fat %, lean mass, and fat mass estimation.</li>
        <li><strong>Modular toggles:</strong> nutrition journal and body measurements can be independently hidden in Settings.</li>
      </ul>
    </td>
  </tr>
  <tr>
    <td width="50%" valign="top">
      <h3>Background Rest Timer</h3>
      <ul>
        <li><strong>Foreground Service</strong> (<code>RestTimerService</code>) keeps countdowns accurate in the background with an ongoing notification.</li>
        <li><strong>Notification & floating controls:</strong> <code>Pause</code>, <code>+15s</code>, and <code>Stop</code> actions from the shade or floating app overlay.</li>
        <li><strong>Asset-free alerts:</strong> vibration feedback + synthesized chime generated via <code>AudioTrack</code>.</li>
        <li><strong>Auto-start option</strong> immediately after marking a set complete.</li>
      </ul>
    </td>
    <td width="50%" valign="top">
      <h3>Export, Themes and Localization</h3>
      <ul>
        <li><strong>Native Excel Export (<code>.xlsx</code>):</strong> pure OOXML + <code>ZipOutputStream</code> generator with zero third-party libraries (Workouts, Daily Tracker, and Measurements sheets).</li>
        <li><strong>Full JSON Backup:</strong> one-tap database & preferences export and restore.</li>
        <li><strong>2 dark themes & 5 accents:</strong> Deep Carbon (<code>#090A0D</code>) and Pure AMOLED (<code>#000000</code>) paired with Neon Orange, Electric Cyan, Titanium Gold, Crimson Pulse, or Volt Lime.</li>
        <li><strong>Zero-restart RU ↔ EN switching:</strong> UI, all 121 exercises, notifications, and Excel headers switch instantaneously.</li>
      </ul>
    </td>
  </tr>
</table>

---

## Domain Math Engines

All sports-science calculations live in isolated pure-Kotlin modules (`domain/math`) backed by unit tests:

| Engine | Responsibilities & Algorithms | Source |
| :--- | :--- | :--- |
| **`RtsRpeEngine`** | **Mike Tuchscherer RTS RPE** matrix covering `1–30` reps and RPE `5.0–10.0` with linear interpolation (`17`, `19`, etc.), `RPE ↔ RIR` conversion, `e1RM` calculation, weight recommendations, and autoregulation cues (`+2.5%` / `On target` / `-5%`). | [`RtsRpeEngine.kt`](app/src/main/java/com/example/forge/domain/math/RtsRpeEngine.kt) |
| **`BarbellPlateSolver`** | Integer quarter-kilogram solver (`0.25 kg` precision, zero floating-point drift), gym profiles with bounded plate pairs (`maxPairs`), reverse manual plate loading, and deduplicated warmup ramp sets. | [`BarbellPlateSolver.kt`](app/src/main/java/com/example/forge/domain/math/BarbellPlateSolver.kt) |
| **`ProgressionEngine`** | 4 progression strategies: **Wave RPE** (`WAVE_RPE`), **Double Progression** (`DOUBLE_PROGRESSION`), **Linear** (`LINEAR`), and **% of 1RM** (`PERCENT_1RM`). | [`ProgressionEngine.kt`](app/src/main/java/com/example/forge/domain/math/ProgressionEngine.kt) |
| **`PlanGeneratorEngine`** | Goal/equipment/schedule-aware split builder, BMI, Mifflin-St Jeor BMR/TDEE, macro targets, and safe initial 1RM benchmarks. | [`PlanGeneratorEngine.kt`](app/src/main/java/com/example/forge/domain/math/PlanGeneratorEngine.kt) |
| **`BodyMetricsEngine`** | Gender-aware **US Navy** body fat %, lean/fat mass breakdown, step-adjusted TDEE, 5-day moving weight trend, and calorie deficit estimation. | [`BodyMetricsEngine.kt`](app/src/main/java/com/example/forge/domain/math/BodyMetricsEngine.kt) |
| **`ExportEngine`** | Multi-sheet OOXML `.xlsx` workbook builder and full `FullBackupPayload` JSON serializer/deserializer. | [`ExportEngine.kt`](app/src/main/java/com/example/forge/domain/export/ExportEngine.kt) |

<details>
<summary><strong>Included Gym Profiles & Plate Solver Details</strong></summary>

1. **Standard Gym (20 kg bar):** `2.5 kg` barbell increment, dumbbells up to `50 kg` (`2 kg` step), plates `25 / 20 / 15 / 10 / 5 / 2.5 / 1.25 kg`.
2. **15 kg Bar Gym:** `2.5 kg` increment, dumbbells up to `35 kg`, plates `20 / 15 / 10 / 5 / 2.5 / 1.25 kg`.
3. **Home Gym (Limited Plates):** `15 kg` bar, dumbbells up to `24 kg`, capped plate pairs (`1×15`, `2×10`, `2×5`, `2×2.5`, `2×1.25 kg`) — automatically solves for the closest achievable load.

You can also create unlimited custom gym profiles with bespoke bar weights, increments, and plate inventories (down to `0.5 kg` micro-plates).

</details>

---

## App Screens

FORGE is organized into 5 top-level tabs plus a persistent floating rest-timer pill:

| Tab | Key Workflows |
| :--- | :--- |
| **Gym** (`WorkoutScreen`) | Active weekly program overview, free-workout launcher, live set logger with previous hints, custom keypad, RPE/RIR picker, barbell plate visualizer & warmup sets, and post-session PR summary. |
| **Catalog** (`ProgramsAndCatalogScreen`) | Built-in & custom programs, visual day/superset builder, searchable 121-exercise database with favorites, muscle/equipment filters, and per-exercise e1RM history chart. |
| **Progress** (`ProgressScreen`) | 3 sub-tabs: **Analytics** (KPIs, 7-day muscle volume, e1RM trends, tonnage, history), **Journal** (weight, 5-day trend, macros, steps, sleep, water), and **Measurements** (circumferences, US Navy body fat %, lean mass). |
| **Tools** (`ToolsScreen`) | Dual-mode visual barbell plate calculator (target-to-plates & manual loading) + `e1RM (RTS)` calculator with working-weight projection matrix and `RPE / RIR` toggle. |
| **Settings** (`SettingsScreen`) | Live language switcher (`RU / EN`), theme (`Carbon / AMOLED`) & 5 accents, intensity scale, timer & module toggles, gym profiles, nutrition targets, `.xlsx` export, JSON backup/restore, data reset, and About info. |

---

## Architecture and Stack

### Layered Overview

```mermaid
flowchart TB
    subgraph UI["UI Layer — Jetpack Compose & Material 3"]
        Main["MainActivity (High Refresh Rate 90-144+ Hz)"]
        Screens["5 Screens + InteractivePlanWizard"]
        Components["Custom Charts, BarbellVisualizer, GymKeypad, SplashOverlay"]
    end

    subgraph State["State & Background Service"]
        VM["AppViewModel (StateFlow + Coroutines)"]
        Timer["RestTimerService + RestTimerController (Foreground + AudioTrack)"]
    end

    subgraph Domain["Domain Layer — Pure Kotlin"]
        Math["Math Engines (RTS RPE, PlateSolver, PlanGen, Progression, BodyMetrics)"]
        I18n["Typed Localization (StringsRegistry, RU/EN, ExerciseCatalogI18n)"]
        Export["ExportEngine (.xlsx OOXML + JSON Backup)"]
    end

    subgraph Data["Data Layer — 100% Local"]
        Repo["GymRepository + SeedCatalog (121 exercises, 5 programs)"]
        Room["ForgeDatabase (Room: 10 Entities, 5 DAOs)"]
        Prefs["UserPreferencesRepository (DataStore)"]
    end

    Main --> Screens --> Components
    Screens <--> VM
    VM <--> Timer
    VM --> Math
    VM --> Export
    UI --> I18n
    VM <--> Repo
    VM <--> Prefs
    Repo <--> Room
```

### Tech Stack

| Category | Technology / Library | Version |
| :--- | :--- | :--- |
| **Language & Compiler** | Kotlin + Compose Compiler Plugin + KSP | `2.3.21` / `2.3.6` |
| **Android SDK / Build** | AGP `9.5.3` · Gradle `9.6.0` · JVM `17` | `minSdk 31` · `targetSdk 37` |
| **UI** | Jetpack Compose BOM · Material 3 · Navigation · Lifecycle | `2026.08.00` / `2.9.0` |
| **Local Database** | AndroidX Room (Runtime, KTX, KSP Compiler + Schema Export) | `2.7.2` |
| **Preferences & JSON** | DataStore Preferences · `kotlinx-serialization-json` | `1.1.7` / `1.8.1` |
| **Testing** | JUnit 4 · `kotlinx-coroutines-test` · AndroidX Test / Espresso | `4.13.2` / `1.10.2` |

### Repository Layout

```text
FORGE/
├── app/
│   ├── src/main/java/com/example/forge/
│   │   ├── data/
│   │   │   ├── local/          # ForgeDatabase, SeedCatalog, Converters, DAOs, Entities (10 tables)
│   │   │   ├── preferences/    # UserPreferencesRepository (DataStore)
│   │   │   └── repository/     # GymRepository (single source of truth + initial seeding)
│   │   ├── domain/
│   │   │   ├── export/         # ExportEngine (offline .xlsx OOXML + JSON backup)
│   │   │   ├── i18n/           # AppLanguage, Strings, StringsRu, StringsEn, ExerciseCatalogI18n
│   │   │   ├── math/           # RtsRpeEngine, BarbellPlateSolver, PlanGeneratorEngine, ProgressionEngine, BodyMetricsEngine
│   │   │   └── model/          # DomainEnums (muscles, weight modes, progressions, themes, accents)
│   │   ├── service/            # RestTimerService, RestTimerController
│   │   └── ui/
│   │       ├── components/     # BarbellVisualizer, Charts, GymKeypad, RestTimerPanel, SplashOverlay, MotionEffects
│   │       ├── screens/        # Workout, ProgramsAndCatalog, Progress, Tools, Settings, InteractivePlanWizard
│   │       ├── theme/          # Theme (Carbon & AMOLED + 5 accent palettes)
│   │       └── AppViewModel.kt # Centralized reactive state holder
│   └── src/test/               # Unit tests for math engines, seed catalog, export & i18n completeness
├── branding/                   # Brand Kit: SVG & PNG icons, logos, and GitHub banner
├── docs/                       # Documentation (localization architecture guide)
└── gradle/                     # Version Catalog (libs.versions.toml) & Gradle Wrapper 9.6.0
```

---

## Build and Testing

### Prerequisites

- **Android Studio** supporting AGP `9.5.3` / Gradle `9.6.0`
- **JDK 17** (or compatible toolchain)
- **Android SDK** with Platform API `37` installed (`minSdk 31` / Android 12+ to run on device)

### Build Debug APK

```bash
git clone https://github.com/Briclyaz/FORGE.git
cd FORGE
```

**Windows (PowerShell):**

```powershell
.\gradlew.bat assembleDebug
```

**Linux / macOS:**

```bash
./gradlew assembleDebug
```

The output APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

### Run Unit Tests

Unit tests under `app/src/test/java/com/example/forge/` verify math engine precision, seed integrity, OOXML `.xlsx` generation, and full `RU / EN` translation coverage:

- `RtsRpeEngineTest` — RTS matrix lookups, interpolation, `e1RM`, `RPE ↔ RIR`, and autoregulation.
- `BarbellPlateSolverTest` — plate loading, bounded `maxPairs` constraints, reverse loading, and warmup deduplication.
- `PlanGeneratorEngineTest` — plan validity across all goals, equipment presets, and training frequencies.
- `BodyAndProgressionTest` — US Navy body fat formula, moving weight trend, and progression logic.
- `SeedAndExportTest` — 121+ unique exercises, 5 built-in programs, and valid `.xlsx` ZIP structure.
- `LocalizationCompletenessTest` — 100% translation coverage across enums, RPE tables, programs, exercises, and cues.

```powershell
# Windows (PowerShell)
.\gradlew.bat testDebugUnitTest
```

```bash
# Linux / macOS
./gradlew testDebugUnitTest
```

---

## Localization and Branding

- **Adding a new language:** see [docs/LOCALIZATION.md](docs/LOCALIZATION.md) for a step-by-step guide. Because FORGE uses a strongly-typed Kotlin contract ([`Strings.kt`](app/src/main/java/com/example/forge/domain/i18n/Strings.kt)), any missing translation key fails fast at compile time, and `LocalizationCompletenessTest` validates full catalog coverage.
- **Brand Kit:** vector sources (`SVG`) and high-resolution raster assets (`PNG`) for both dark and light backgrounds are available in [`branding/README.md`](branding/README.md).

---

## Author and License

<div align="center">

Developed by **Vitalii Chichikailo** (Чичикайло Виталий Николаевич)

<p>
  <a href="https://t.me/briclyaz"><img src="https://img.shields.io/badge/Telegram-@briclyaz-090A0D?style=for-the-badge&logo=telegram&logoColor=FF5A1F" alt="Telegram @briclyaz" /></a>
  <a href="https://github.com/Briclyaz"><img src="https://img.shields.io/badge/GitHub-@Briclyaz-090A0D?style=for-the-badge&logo=github&logoColor=FF5A1F" alt="GitHub @Briclyaz" /></a>
</p>

Licensed under the **GNU General Public License v3.0** — see [LICENSE](LICENSE) for details.

</div>
