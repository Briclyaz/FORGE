<div align="center">

<img src="branding/png/forge-github-banner.png" alt="FORGE — Умный дневник силовых тренировок" width="100%" />

<br /><br />

<p>
  <strong>Локальное офлайн-first Android-приложение для учёта силовых тренировок, научной авторегуляции по RPE/RIR,<br />
  точного расчёта блинов на штанге и контроля прогресса — без подписок, рекламы, аккаунтов и облачных серверов.</strong>
</p>

<p>
  <a href="README.md"><strong>Русский</strong></a>
  &nbsp;·&nbsp;
  <a href="README.en.md">English</a>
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
  <a href="#ключевые-возможности">Возможности</a> &nbsp;•&nbsp;
  <a href="#математические-движки">Математика</a> &nbsp;•&nbsp;
  <a href="#экраны-и-навигация">Экраны</a> &nbsp;•&nbsp;
  <a href="#архитектура-и-стек">Архитектура</a> &nbsp;•&nbsp;
  <a href="#сборка-и-тестирование">Сборка и тесты</a> &nbsp;•&nbsp;
  <a href="#локализация-и-бренд-кит">Локализация</a>
</p>

</div>

---

## О проекте

**FORGE** создан для работы прямо у стойки со штангой: минимум лишних нажатий, тёмная контрастная палитра без визуального шума, мгновенный отклик интерфейса (с запросом максимальной герцовки дисплея `90 / 120 / 144+ Гц`) и детерминированные инженерные расчёты под капотом.

Все тренировки, программы, замеры и настройки хранятся **исключительно локально** на устройстве в SQLite (`Room`) и `DataStore` — без аккаунтов, телеметрии и сторонних серверов. Разрешение `INTERNET` используется **только** для опциональной проверки и скачивания свежих APK с GitHub Releases (`Briclyaz/FORGE`), которую можно отключить в настройках.

---

## Ключевые возможности

<table>
  <tr>
    <td width="50%" valign="top">
      <h3>Быстрое логирование в зале</h3>
      <ul>
        <li><strong>Кастомная зал-клавиатура</strong> (<code>GymKeypadBottomSheet</code>) и тактильный отклик для ввода веса и повторов одной рукой.</li>
        <li><strong>Подсказки с прошлой тренировки</strong>, автоподстановка целей из <code>ProgressionEngine</code> и живой расчёт <code>e1RM</code>.</li>
        <li><strong>Типы подходов и разминка в 1 тап:</strong> Разминка (<code>W</code>), Рабочий, Дроп-сет (<code>D</code>), До отказа (<code>F</code>), генерация разминочных подходов и постоянные шпаргалки на упражнения.</li>
        <li><strong>Умная замена и гибкость в зале:</strong> подбор лучших аналогов на ту же мышцу при занятом тренажёре, смена порядка упражнений на лету, опция «не гасить экран», редактирование и повтор прошлых тренировок.</li>
        <li><strong>6 режимов учёта веса:</strong> общий вес штанги, вес одной гантели (<code>×2</code> в тоннаже), односторонние, свой вес + доп., блок/стек, кардио.</li>
        <li><strong>Автофиксация рекордов 1RM PR</strong> в итоговой сводке тренировки.</li>
      </ul>
    </td>
    <td width="50%" valign="top">
      <h3>Мастер персонального плана</h3>
      <ul>
        <li><strong>4-шаговый онбординг:</strong> цель (сушка, набор массы, рекомпозиция, сила, ОФП), опыт, антропометрия и доступный инвентарь.</li>
        <li><strong>Гибкий график (2–6 дней/нед.):</strong> от Full-Body до Upper/Lower и Push/Pull/Legs под полный зал, гантели или турник/брусья.</li>
        <li><strong>Расчёт питания и ИМТ:</strong> раздельные нормы ккал, БЖУ и шагов для тренировочных и дней отдыха.</li>
        <li><strong>Стартовые ориентиры 1RM:</strong> безопасная оценка рабочих весов по полу, весу и стажу — или ввод своих максимумов.</li>
        <li><strong>Сборка с нуля и правки:</strong> замена или добавление любых упражнений из базы прямо в мастере.</li>
      </ul>
    </td>
  </tr>
  <tr>
    <td width="50%" valign="top">
      <h3>База упражнений и конструктор</h3>
      <ul>
        <li><strong>121 встроенное упражнение</strong> по 10 мышечным группам и 8 типам оборудования с техническими подсказками.</li>
        <li><strong>Производный 1RM:</strong> связь вспомогательных движений с базовыми через <code>baseCoef</code>.</li>
        <li><strong>5 готовых программ из коробки:</strong> Full-Body Сушка (3 нед. · RPE), Универсальный Full-Body 3×, Верх/Низ 4×, PPL и Экспресс-зал 45 мин (суперсеты).</li>
        <li><strong>Конструктор сплитов:</strong> создание своих программ, клонирование, управление днями, объединение в суперсеты и добавление собственных упражнений.</li>
      </ul>
    </td>
    <td width="50%" valign="top">
      <h3>Аналитика, питание и замеры</h3>
      <ul>
        <li><strong>Графики прогресса:</strong> объём по мышечным группам за 7 дней, кривая <code>e1RM</code> по любому упражнению, тоннаж сессий и индекс жима.</li>
        <li><strong>Модульный дневник питания и шагов:</strong> калории (факт vs цель), кольцо БЖУ, быстрое добавление шагов, сон, вода, 5-дневный скользящий тренд веса.</li>
        <li><strong>Замеры тела и состав:</strong> 6 обхватов + расчёт <code>% жира</code>, сухой и жировой массы по формуле <strong>US Navy</strong>.</li>
        <li><strong>Полный контроль модулей:</strong> дневник питания и замеры тела можно отключить в настройках.</li>
      </ul>
    </td>
  </tr>
  <tr>
    <td width="50%" valign="top">
      <h3>Фоновый таймер отдыха</h3>
      <ul>
        <li><strong>Foreground Service</strong> (<code>RestTimerService</code>) работает стабильно в фоне с постоянным уведомлением.</li>
        <li><strong>Быстрые действия из шторки:</strong> <code>Пауза</code>, <code>+15с</code>, <code>Стоп</code> + плавающая панель поверх любого экрана приложения.</li>
        <li><strong>Сигнализация без медиафайлов:</strong> вибрация + программно синтезированный звуковой сигнал через <code>AudioTrack</code>.</li>
        <li><strong>Автозапуск таймера</strong> сразу после отметки выполненного подхода.</li>
      </ul>
    </td>
    <td width="50%" valign="top">
      <h3>Экспорт, темы и локализация</h3>
      <ul>
        <li><strong>Экспорт в Excel (<code>.xlsx</code>):</strong> чистый генератор OOXML + <code>ZipOutputStream</code> без внешних библиотек (3 листа: тренировки, дневник, замеры).</li>
        <li><strong>JSON-бэкап:</strong> полный экспорт и импорт базы данных и пользовательских настроек.</li>
        <li><strong>2 тёмные темы и 5 акцентов:</strong> «Глубокий Карбон» (<code>#090A0D</code>) и «Чистый AMOLED» (<code>#000000</code>) + Неон-Оранж, Электрик-Циан, Титановое Золото, Коралл-Маджента, Ультра-Вольт.</li>
        <li><strong>Живая локализация RU ↔ EN:</strong> мгновенное переключение интерфейса, базы из 121 упражнения, уведомлений и Excel-отчётов без перезапуска.</li>
      </ul>
    </td>
  </tr>
</table>

---

## Математические движки

Вся доменная математика изолирована в чистых Kotlin-объектах (`domain/math`) и покрыта модульными тестами:

| Движок | Назначение и алгоритмы | Исходник |
| :--- | :--- | :--- |
| **`RtsRpeEngine`** | Матрица **Майка Тукшерера (RTS)** на 1–30 повторений и RPE `5.0–10.0` с линейной интерполяцией промежуточных значений (`17`, `19` и др.), конвертацией `RPE ↔ RIR`, расчётом `e1RM`, рекомендацией рабочего веса и подсказками авторегуляции (`+2.5%` / `В цели` / `-5%`). | [`RtsRpeEngine.kt`](app/src/main/java/com/example/forge/domain/math/RtsRpeEngine.kt) |
| **`BarbellPlateSolver`** | Целочисленный подбор дисков с разрешением **`0.25 кг`** (без дрейфа `Float`), поддержка профилей зала и лимита пар блинов (`maxPairs`), обратный режим «собрать вручную» и генерация лестницы разминочных подходов с дедупликацией. | [`BarbellPlateSolver.kt`](app/src/main/java/com/example/forge/domain/math/BarbellPlateSolver.kt) |
| **`ProgressionEngine`** | 4 модели прогрессии нагрузки: **Волна RPE** (`WAVE_RPE`), **Двойная прогрессия** (`DOUBLE_PROGRESSION`), **Линейная** (`LINEAR`) и **% от 1RM** (`PERCENT_1RM`). | [`ProgressionEngine.kt`](app/src/main/java/com/example/forge/domain/math/ProgressionEngine.kt) |
| **`PlanGeneratorEngine`** | Подбор сплита под цель, стаж, дни в неделю и инвентарь, расчёт ИМТ, BMR/TDEE, калорийности и БЖУ, а также безопасных стартовых 1RM. | [`PlanGeneratorEngine.kt`](app/src/main/java/com/example/forge/domain/math/PlanGeneratorEngine.kt) |
| **`BodyMetricsEngine`** | Гендер-специфичная формула **US Navy** для `% жира`, сухой/жировой массы, оценка TDEE по **Миффлину — Сан-Жеору** с учётом шагов, 5-дневный скользящий тренд веса и оценка дефицита ккал. | [`BodyMetricsEngine.kt`](app/src/main/java/com/example/forge/domain/math/BodyMetricsEngine.kt) |
| **`ExportEngine`** | Потоковая сборка многолистовой книги Excel `.xlsx` (OOXML) с локализованными заголовками и сериализация полного бэкапа в JSON (`FullBackupPayload`). | [`ExportEngine.kt`](app/src/main/java/com/example/forge/domain/export/ExportEngine.kt) |

<details>
<summary><strong>Подробнее о калькуляторе блинов и 3 встроенных профилях зала</strong></summary>

1. **Стандартный зал (гриф 20 кг):** шаг штанги `2.5 кг`, гантели до `50 кг` (шаг `2 кг`), блины `25 / 20 / 15 / 10 / 5 / 2.5 / 1.25 кг`.
2. **Зал с грифом 15 кг:** шаг `2.5 кг`, гантели до `35 кг`, блины `20 / 15 / 10 / 5 / 2.5 / 1.25 кг`.
3. **Домашний зал (с лимитом блинов):** гриф `15 кг`, гантели до `24 кг`, ограниченное число пар дисков (`1×15`, `2×10`, `2×5`, `2×2.5`, `2×1.25 кг`) — солвер находит ближайший физически собираемый вес.

Вы также можете создать произвольный профиль зала со своим весом грифа, шагом и набором дисков (вплоть до микроблинов `0.5 кг`).

</details>

---

## Экраны и навигация

Приложение организовано вокруг 5 основных вкладок и сквозной плавающей панели таймера отдыха:

| Вкладка | Разделы и сценарии работы |
| :--- | :--- |
| **Зал** (`WorkoutScreen`) | Активная программа по неделям и дням, запуск свободной тренировки, живой логгер подходов с прошлым ориентиром, кастомный keypad, пикер RPE/RIR, визуализатор штанги и разминочная лестница, экран завершения с PR. |
| **База** (`ProgramsAndCatalogScreen`) | Список встроенных и пользовательских программ, визуальный конструктор дней и суперсетов, каталог из 121+ упражнения с поиском, избранным, фильтрами по мышцам/инвентарю и графиком e1RM внутри карточки. |
| **Прогресс** (`ProgressScreen`) | 3 подвкладки: **Аналитика** (KPI, объём по мышцам, тренды e1RM, тоннаж, история), **Дневник** (вес, 5-дневный тренд, БЖУ, шаги, сон, вода) и **Замеры** (обхваты, % жира US Navy, сухая масса). |
| **Расчёт** (`ToolsScreen`) | Двухрежимный визуальный калькулятор блинов на грифе (прямой и ручной) + калькулятор `e1RM (RTS)` с таблицей прогноза рабочих весов и переключением `RPE / RIR`. |
| **Настройки** (`SettingsScreen`) | Язык (`RU / EN`), тема (`Carbon / AMOLED`) и 5 акцентов, шкала интенсивности, таймер и модули, профили зала, цели КБЖУ, экспорт `.xlsx`, бэкап/импорт JSON, сброс данных и вкладка «Инфо». |

---

## Архитектура и стек

### Схема слоёв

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

### Технологический стек

| Категория | Инструмент / Библиотека | Версия |
| :--- | :--- | :--- |
| **Язык и компилятор** | Kotlin + Compose Compiler Plugin + KSP | `2.3.21` / `2.3.6` |
| **Android SDK / Gradle** | AGP `9.5.3` · Gradle `9.6.0` · JVM `17` | `minSdk 31` · `targetSdk 37` |
| **UI** | Jetpack Compose BOM · Material 3 · Navigation · Lifecycle | `2026.08.00` / `2.9.0` |
| **База данных** | AndroidX Room (Runtime, KTX, KSP Compiler + Schema Export) | `2.7.2` |
| **Настройки и сериализация** | DataStore Preferences · `kotlinx-serialization-json` | `1.1.7` / `1.8.1` |
| **Тестирование** | JUnit 4 · `kotlinx-coroutines-test` · AndroidX Test / Espresso | `4.13.2` / `1.10.2` |

### Структура репозитория

```text
FORGE/
├── app/
│   ├── src/main/java/com/example/forge/
│   │   ├── data/
│   │   │   ├── local/          # ForgeDatabase, SeedCatalog, Converters, DAO, Entity (10 сущностей)
│   │   │   ├── preferences/    # UserPreferencesRepository (DataStore)
│   │   │   └── repository/     # GymRepository (единый источник данных + seed при первом старте)
│   │   ├── domain/
│   │   │   ├── export/         # ExportEngine (офлайн .xlsx OOXML + JSON бэкап)
│   │   │   ├── i18n/           # AppLanguage, Strings, StringsRu, StringsEn, ExerciseCatalogI18n
│   │   │   ├── math/           # RtsRpeEngine, BarbellPlateSolver, PlanGeneratorEngine, ProgressionEngine, BodyMetricsEngine
│   │   │   └── model/          # DomainEnums (мышечные группы, типы весов, прогрессии, темы, акценты)
│   │   ├── service/            # RestTimerService, RestTimerController
│   │   └── ui/
│   │       ├── components/     # BarbellVisualizer, Charts, GymKeypad, RestTimerPanel, SplashOverlay, MotionEffects
│   │       ├── screens/        # Workout, ProgramsAndCatalog, Progress, Tools, Settings, InteractivePlanWizard
│   │       ├── theme/          # Theme (Carbon & AMOLED + 5 акцентов)
│   │       └── AppViewModel.kt # Единая модель состояния приложения
│   └── src/test/               # Модульные тесты математики, каталога, экспорта и локализации
├── branding/                   # Brand Kit: логотипы, иконки и баннер в SVG и PNG
├── docs/                       # Документация (руководство по локализации)
└── gradle/                     # Version Catalog (libs.versions.toml) и Gradle Wrapper 9.6.0
```

---

## Сборка и тестирование

### Требования

- **Android Studio** с поддержкой AGP `9.5.3` / Gradle `9.6.0`
- **JDK 17** (или совместимый toolchain)
- **Android SDK** с установленной платформой API `37` (для запуска на устройстве — Android 12 / API `31` и выше)

### Локальная сборка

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

Собранный APK появится в `app/build/outputs/apk/debug/app-debug.apk`.

### Запуск модульных тестов

В проекте представлены модульные тесты (`app/src/test/java/com/example/forge/`), проверяющие точность всех математических движков, целостность базы упражнений, генерацию `.xlsx` и полноту локализации `RU / EN`:

- `RtsRpeEngineTest` — таблица RTS, интерполяция, `e1RM`, `RPE ↔ RIR` и авторегуляция.
- `BarbellPlateSolverTest` — подбор блинов, лимиты пар, ручной режим и лестница разминки.
- `PlanGeneratorEngineTest` — генерация планов для всех комбинаций целей, инвентаря и дней недели.
- `BodyAndProgressionTest` — формула US Navy, скользящий тренд веса и логика прогрессии.
- `SeedAndExportTest` — проверка 121 упражнения, 5 программ и валидности OOXML `.xlsx` ZIP-архива.
- `LocalizationCompletenessTest` — 100% покрытие enum-ов, RPE, программ, упражнений и подсказок во всех языках.

```powershell
# Windows (PowerShell)
.\gradlew.bat testDebugUnitTest
```

```bash
# Linux / macOS
./gradlew testDebugUnitTest
```

---

## Локализация и бренд-кит

- **Добавление нового языка:** подробная пошаговая инструкция описана в [docs/LOCALIZATION.md](docs/LOCALIZATION.md). Благодаря строго типизированному контракту [`Strings.kt`](app/src/main/java/com/example/forge/domain/i18n/Strings.kt) компилятор Kotlin сразу укажет на любой пропущенный перевод, а `LocalizationCompletenessTest` проверит покрытие каталога.
- **Графика и логотипы:** все векторные исходники (`SVG`) и растры высокого разрешения (`PNG`) для тёмной и светлой тем собраны в [`branding/README.md`](branding/README.md).

---

## Автор и лицензия

<div align="center">

<picture>
  <source media="(prefers-color-scheme: dark)" srcset="branding/png/forge-logo-horizontal-dark.png">
  <source media="(prefers-color-scheme: light)" srcset="branding/png/forge-logo-horizontal-light.png">
  <img alt="FORGE — RPE · СИЛА · ПРОГРЕСС" src="branding/png/forge-logo-horizontal-dark.png" width="420" />
</picture>

<br /><br />

Разработано **Чичикайло Виталием Николаевичем**

<p>
  <a href="https://t.me/briclyaz"><img src="https://img.shields.io/badge/Telegram-@briclyaz-090A0D?style=for-the-badge&logo=telegram&logoColor=FF5A1F" alt="Telegram @briclyaz" /></a>
  <a href="https://github.com/Briclyaz"><img src="https://img.shields.io/badge/GitHub-@Briclyaz-090A0D?style=for-the-badge&logo=github&logoColor=FF5A1F" alt="GitHub @Briclyaz" /></a>
</p>

Распространяется под лицензией **GNU General Public License v3.0** — подробности в файле [LICENSE](LICENSE).

</div>
