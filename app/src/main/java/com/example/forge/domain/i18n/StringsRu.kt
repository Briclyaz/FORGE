package com.example.forge.domain.i18n

import com.example.forge.domain.math.ImbalanceKind
import com.example.forge.domain.math.ImbalanceStatus
import com.example.forge.domain.math.ReadinessTier
import com.example.forge.domain.math.VolumeZone
import com.example.forge.domain.model.AccentOption
import com.example.forge.domain.model.EquipmentType
import com.example.forge.domain.model.ExerciseTimerMode
import com.example.forge.domain.model.ExperienceLevel
import com.example.forge.domain.model.Gender
import com.example.forge.domain.model.GymEquipmentAccess
import com.example.forge.domain.model.IntensityMetric
import com.example.forge.domain.model.MuscleGroup
import com.example.forge.domain.model.ProgressionType
import com.example.forge.domain.model.SetType
import com.example.forge.domain.model.SplitType
import com.example.forge.domain.model.ThemeMode
import com.example.forge.domain.model.TrainingGoal
import com.example.forge.domain.model.UpdateChannel
import com.example.forge.domain.model.WeightMode
import com.example.forge.domain.model.WeightUnit

val StringsRu = AppStrings(
    language = AppLanguage.RU,
    nav = NavStrings(
        tabWorkout = "Зал",
        titleWorkout = "Тренировка",
        tabBase = "База",
        titleBase = "Программы и База",
        tabProgress = "Прогресс",
        titleProgress = "Прогресс",
        tabTools = "Расчёт",
        titleTools = "Калькуляторы",
        tabSettings = "Настройки",
        titleSettings = "Настройки",
        noGymSelected = "Зал не выбран",
        barWeightShort = { kg -> "гриф $kg кг" },
        timerLabel = "Таймер"
    ),
    common = CommonStrings(
        defaultAthleteName = "Атлет",
        kg = "кг",
        g = "г",
        kcal = "ккал",
        cm = "см",
        hoursShort = "ч",
        litersShort = "л",
        minShort = "мин",
        secShort = "с",
        repsShort = "повт.",
        setsShort = "подх.",
        exercisesShort = "упр.",
        save = "Сохранить",
        cancel = "Отмена",
        close = "Закрыть",
        delete = "Удалить",
        add = "Добавить",
        create = "Создать",
        back = "Назад",
        done = "Готово",
        clear = "Очистить",
        reset = "Сброс",
        skip = "Пропустить",
        yes = "Да",
        no = "Нет",
        noData = "Нет данных",
        removeContentDesc = "Удалить",
        swapContentDesc = "Заменить",
        upContentDesc = "Вверх",
        downContentDesc = "Вниз",
        favoriteContentDesc = "Избранное",
        completedContentDesc = "Выполнено"
    ),
    splash = SplashStrings(
        tagline = "RPE · СИЛА · ПРОГРЕСС"
    ),
    wizard = WizardStrings(
        stepHeader = { step, total -> "МАСТЕР ПЛАНА · ШАГ $step ИЗ $total" },
        stepTitleGoal = "Цель и уровень",
        stepTitleAnthro = "Ваша антропометрия",
        stepTitleGym = "Зал и график",
        stepTitlePlan = "Ваш персональный план",
        languageCardTitle = "Язык интерфейса / Language",
        languageCardSubtitle = "Можно изменить сейчас или в Настройках",
        primaryGoalLabel = "Главная цель",
        experienceLabel = "Ваш опыт тренировок",
        nextToAnthro = "Далее · Антропометрия",
        nameFieldLabel = "Ваше имя (необязательно)",
        ageLabel = "Возраст",
        ageValue = { age -> "$age лет" },
        heightLabel = "Рост",
        bodyWeightLabel = "Вес тела",
        bmiLabel = "ИНДЕКС МАССЫ (ИМТ)",
        tdeeLabel = "ОЦЕНКА ЗАТРАТ (TDEE)",
        nextToGym = "Далее · Зал и график",
        workoutsPerWeek = "Тренировок в неделю",
        splitPrefix = { split -> "Сплит: $split" },
        availableEquipment = "Доступный инвентарь",
        primaryBarbell = "Основной гриф в зале",
        bar20Kg = "20 кг (Олимпийский)",
        bar15Kg = "15 кг (Короткий)",
        effortScale = "Шкала усилия",
        toggleNutrition = "Дневник питания и шагов",
        toggleMeasurements = "Замеры тела и % жира",
        generatePlanCta = "Подобрать программу",
        nutritionPlanHeader = "РАСЧЁТ ПИТАНИЯ ПОД ЦЕЛЬ",
        trainingDay = "Тренировка",
        restDay = "Отдых",
        macrosHeader = "Б / Ж / У",
        knownBenchmarksTitle = "Знаю свои максимумы (опционально)",
        knownBenchmarksSummary = { bench, squat -> "Стартовые 1RM: Жим $bench · Присед $squat кг" },
        bench1RmLabel = "Жим лёжа (1RM)",
        squat1RmLabel = "Приседания (1RM)",
        deadlift1RmLabel = "Становая тяга (1RM)",
        suggestedProgramHeader = "ПРЕДЛАГАЕМАЯ ПРОГРАММА",
        customizeHint = "Вы можете заменить или добавить упражнения из базы прямо сейчас:",
        slotSummary = { sets, repStr, rpe, restSec -> "$sets × $repStr · RPE $rpe · отдых ${restSec}с" },
        addExerciseFromDb = { count -> "Добавить своё упражнение из базы ($count)" },
        acceptPlanCta = "Принять план и начать",
        buildFromScratchCta = "Собрать программу полностью с нуля →",
        swapModalTitle = { name -> "Заменить: $name" },
        addModalTitle = { dayTitle -> "Добавить в «$dayTitle»" },
        myProgramCustomName = { goal -> "Моя программа ($goal)" },
        myProgramCustomDesc = "Собрана вручную из базы упражнений",
        customDayACode = "А",
        customDayATitle = "Тренировка А"
    ),
    workout = WorkoutStrings(
        finishTitle = "Тренировка завершена!",
        statTime = "Время",
        statSets = "Подходы",
        statTonnage = "Тоннаж",
        newPrsBanner = { count -> "Новых рекордов 1RM: $count" },
        greatCta = "Отлично",
        todayInGymHeader = { week, code -> "СЕГОДНЯ В ЗАЛЕ · НЕД. $week · ДЕНЬ $code" },
        exercisesSetsCount = { ex, sets -> "$ex упр. · $sets подх." },
        startWorkoutCta = "Начать тренировку",
        last7DaysHeader = "ЗА 7 ДНЕЙ",
        workoutsCount = { count -> "$count трен." },
        freeWorkoutHeader = "СВОБОДНАЯ",
        emptyStartTitle = "Пустой старт",
        emptyStartSub = "Без шаблона",
        programHeader = "ПРОГРАММА",
        planWizardBtn = "Мастер плана",
        switchProgramBtn = "Сменить",
        weekTab = { week -> "Неделя $week" },
        dayPrefix = { code -> "ДЕНЬ $code" },
        startDayBtn = "Старт",
        moreExercises = { count -> "и ещё $count упр." },
        addExerciseBtn = "Добавить упражнение",
        keypadWeightTitle = { name -> "$name · Вес" },
        keypadRepsTitle = { name -> "$name · Повторы" },
        addToWorkoutTitle = "Добавить в тренировку",
        swapExerciseTitle = { name -> "Заменить: $name" },
        discardTitle = "Отменить тренировку?",
        discardMessage = "Незавершённая сессия и её подходы будут удалены.",
        discardConfirm = "Удалить",
        discardContinue = "Продолжить",
        perSideShort = { kg -> "$kg кг/ст." },
        colSet = "СЕТ",
        colPrev = "ПРОШЛЫЙ",
        colKg = "КГ",
        colReps = "ПОВТ.",
        e1rmPrefix = { kg -> "e1RM $kg кг" },
        addSetBtn = "+ Добавить подход",
        telemetryLine = { min, done, total, ton -> "$min мин · $done/$total подх. · $ton кг" },
        discardShort = "Отмена",
        finishWorkoutBtn = "Завершить",
        cardioTimeLabel = "Время (мин):",
        searchExerciseHint = "Поиск упражнения...",
        filterAll = "Все",
        addWarmupBtn = "+ Разминка",
        sessionNotesTitle = "Заметка к тренировке",
        sessionNotesHint = "Самочувствие, энергия, акценты дня...",
        exerciseNotesDialogTitle = "Заметки к упражнению",
        personalCueLabel = "Постоянная шпаргалка (всегда видна)",
        personalCueHint = "Напр.: сиденье 4, хват по меткам, пауза внизу",
        sessionNoteLabel = "Заметка на сегодняшнюю тренировку",
        sessionNoteHint = "Напр.: потягивало плечо, запас был хороший",
        progressionTargetBadge = { weight, reps, reason ->
            if (weight.isNotEmpty()) "План: $weight кг × $reps · $reason" else reason
        },
        smartAlternativesHeader = "ЛУЧШИЕ АНАЛОГИ (НА ТУ ЖЕ МЫШЦУ)",
        allExercisesHeader = "ВСЕ УПРАЖНЕНИЯ",
        moveUpContentDesc = "Выше",
        moveDownContentDesc = "Ниже",
        notesContentDesc = "Заметки"
    ),
    catalog = CatalogStrings(
        programsTab = { count -> "Программы ($count)" },
        catalogTab = { count -> "База ($count)" },
        createCustomProgramBtn = "Создать свою программу",
        activeBadge = "Активна",
        weeksDaysSummary = { weeks, days -> "$weeks нед. · $days тр. дней" },
        selectProgramBtn = "Выбрать",
        builderBtn = "Конструктор",
        cloneContentDesc = "Клонировать",
        newProgramTitle = "Новая программа",
        programNameHint = "Название (напр. Моя база)",
        durationWeeksLabel = "Длительность (недель)",
        splitTypeLabel = "Тип сплита:",
        descriptionOptionalLabel = "Описание (необязательно)",
        defaultProgramName = "Моя программа",
        builderHeader = "КОНСТРУКТОР ПРОГРАММЫ",
        addDayBtn = "+ День",
        exercisesCountLabel = { count -> "Упражнений: $count" },
        deleteDayBtn = "Удалить день",
        supersetPrefix = { block -> "СУПЕРСЕТ · $block" },
        templateSummary = { sets, reps, rpe, rest -> "$sets × $reps · RPE $rpe · отдых ${rest}с" },
        unlinkSuperset = "Отвязать от суперсета",
        linkSuperset = "Связать с предыдущим в суперсет",
        addExerciseToDayBtn = "Добавить упражнение в день",
        addToDayModalTitle = { dayTitle -> "Добавить в $dayTitle" },
        addDayDialogTitle = { week -> "Добавить день (Нед. $week)" },
        dayCodeHint = "Код (напр. А, Г, Push)",
        dayTitleHint = "Название",
        defaultDayTitle = { n -> "Тренировка $n" },
        setsLabel = "Подходы",
        restSecLabel = "Отдых (с)",
        repsMinLabel = "Повт. от",
        repsMaxLabel = "Повт. до",
        progressionModelLabel = "Модель прогрессии:",
        noteLabel = "Заметка",
        searchFromCount = { count -> "Поиск из $count упр..." },
        addCustomShortBtn = "+ Своё",
        filterFavorites = "★ Избранные",
        filterAllMuscles = "Все мышцы",
        filterAllEquipment = "Всё оборуд.",
        secondaryMusclesLabel = { csv -> "Доп. мышцы: $csv" },
        trackingModeLabel = { mode -> "Режим учёта: $mode" },
        techniqueHeader = "ТЕХНИКА ВЫПОЛНЕНИЯ",
        strengthHeader = "СИЛОВЫЕ ПОКАЗАТЕЛИ",
        personalRecordLabel = "Личный рекорд e1RM",
        manual1RmLabel = "Ручной 1RM (кг)",
        baseCoefLabel = "Коэф. базы",
        e1rmProgressionTitle = "Прогрессия e1RM",
        newExerciseTitle = "Новое упражнение",
        exerciseNameLabel = "Название",
        muscleGroupLabel = "Мышечная группа:",
        equipmentLabel = "Оборудование:",
        weightStepLabel = "Шаг веса (кг)",
        techniqueTipLabel = "Подсказка по технике",
        personalNotesHeader = "МОЯ ШПАРГАЛКА (ВСЕГДА ВИДНА В ЗАЛЕ)",
        personalNotesHint = "Настройка сиденья, ширина хвата, личные нюансы..."
    ),
    progress = ProgressStrings(
        tabAnalytics = "Аналитика",
        tabTracker = "Дневник",
        tabMeasurements = "Замеры",
        kpiWorkoutsTitle = "Тренировок",
        kpiWorkoutsSub = "завершено",
        kpiTonnage7dTitle = "Тоннаж 7 дн.",
        kpiTonnage7dSub = "рабочий объём",
        kpiPrsTitle = "Рекорды",
        kpiPrsSub = "отслеживается",
        kpiBenchIndexTitle = "Индекс жима",
        kpiBenchIndexSubEmpty = "запишите жим",
        volume7dTitle = "Объём за 7 дней (подходы по мышцам)",
        e1rmProgressionTitle = "Прогрессия e1RM (любое упражнение)",
        recentTonnageTitle = "Тоннаж последних тренировок (кг)",
        bodyWeightTrendTitle = "Вес тела и 5-дневный тренд (кг)",
        kcalFactVsTargetTitle = "Калории: факт vs цель",
        avgMacroSplitTitle = "Средняя структура БЖУ",
        historyHeader = "ИСТОРИЯ ТРЕНИРОВОК",
        historyEmpty = "Завершённых тренировок пока нет. Завершите первую тренировку во вкладке «Зал»!",
        sessionRowMeta = { dt, min, sets -> "$dt · $min мин · $sets подх." },
        trackerGoalLine = { kcal, steps -> "Цель: $kcal ккал · $steps шагов" },
        trainingDayBadge = "Тренировка",
        restDayBadge = "Отдых",
        weightKgLabel = "Вес (кг)",
        stepsLabel = "Шаги",
        quickStepsBtn = { delta -> "+$delta шагов (быстро)" },
        proteinGLabel = "Белки (г)",
        fatGLabel = "Жиры (г)",
        carbsGLabel = "Углеводы (г)",
        sleepHoursLabel = "Сон (ч)",
        waterLitersLabel = "Вода (л)",
        feelingNoteLabel = "Заметка (самочувствие)",
        statKcalTitle = "Калории",
        statTrend5dTitle = "Тренд 5д",
        proteinFallbackSub = "белок",
        statDeficitTitle = "Дефицит",
        deficitFatSub = { g -> "~$g г жира" },
        deficitMinKcalSub = "≥1000 ккал",
        bodyCompHeader = { gender -> "СОСТАВ ТЕЛА (US NAVY · $gender)" },
        navyFemaleHint = "Добавьте замер Талии, Таза/Бёдер и Шеи для расчёта % жира.",
        navyMaleHint = "Добавьте замер Талии и Шеи для расчёта % жира.",
        statBodyFatPct = "% жира",
        statHeightSub = { h -> "Рост $h см" },
        statLeanMass = "Сухая масса",
        statFatMass = "Жир. масса",
        atWeightSub = { w -> "при $w кг" },
        addMeasurementBtn = "Добавить замер",
        measWaist = "Талия",
        measChest = "Грудь",
        measBiceps = "Бицепс",
        measThigh = "Бедро",
        measNeck = "Шея",
        measHip = "Таз/Бёдра",
        noValues = "Нет значений",
        newMeasurementTitle = "Новый замер (см)",
        measurementLabelHint = "Метка (напр. Утро)",
        repeatWorkoutBtn = "Повторить",
        editHistoryBtn = "Править",
        doneEditingBtn = "Готово",
        deleteHistoryBtn = "Удалить",
        deleteSessionConfirmTitle = "Удалить тренировку?",
        deleteSessionConfirmBody = "Запись будет удалена из истории, а личные рекорды (1RM) автоматически пересчитаны.",
        sessionNoteLabel = "Заметка тренировки",
        sessionNotePlaceholder = "Добавить заметку к тренировке...",
        exerciseNotePlaceholder = "Заметка к упражнению...",
        addSetShortBtn = "+ Подход"
    ),
    tools = ToolsStrings(
        platesTab = { bar -> "Блины $bar" },
        rpeTab = "RPE / 1RM",
        timersTab = "Таймеры",
        modeTargetToPlates = "По весу → Блины",
        modeManualLoad = "Собрать вручную",
        totalBarWeightLabel = "Итоговый вес штанги",
        stripAllBtn = "Снять всё",
        tapPlateToAddHint = "Нажмите на блин, чтобы добавить на каждую сторону:",
        onSideTapToRemove = "На стороне (нажмите, чтобы снять):",
        bench1RmPct = { pct -> "Жим: $pct% от 1RM" },
        squat1RmPct = { pct -> "Присед: $pct% от 1RM" },
        calcTitle = "Калькулятор e1RM (RTS)",
        weightKgLabel = "Вес (кг)",
        repsLabel = "Повторы",
        estimatedMaxTitle = "Расчётный максимум (1RM)",
        pctOf1Rm = { pct -> "$pct% от 1RM" },
        targetWorkWeightHint = "Подбор рабочего веса от этого 1RM:",
        predictedWeightsTitle = "Прогноз рабочих весов (кг)",
        colReps = "Повт."
    ),
    settings = SettingsStrings(
        subTabSettings = "Настройки",
        subTabInfo = "Инфо",
        languageSectionTitle = "Язык / Language",
        languageSectionHint = "Мгновенное переключение интерфейса и базы упражнений",
        appearanceSectionTitle = "Оформление и тема",
        accentColorLabel = "Акцентный цвет:",
        trainingModulesTitle = "Тренировки и модули",
        intensityScaleLabel = "Шкала интенсивности:",
        weightUnitLabel = "Единицы измерения веса:",
        autoStartTimer = "Автозапуск таймера отдыха",
        vibrateOnRestEnd = "Вибрация при завершении отдыха",
        timerSoundChime = "Звуковой сигнал таймера",
        keepScreenOnWorkout = "Не гасить экран во время тренировки",
        enableReadinessCheckIn = "Чек-ин готовности перед тренировкой",
        moduleNutritionTracker = "Модуль: Дневник питания и шагов",
        moduleBodyMeasurements = "Модуль: Замеры тела и % жира",
        athleteProfileTitle = "Профиль атлета",
        heightCmLabel = "Рост (см)",
        baseWeightKgLabel = "Базовый вес (кг)",
        gymProfilesTitle = "Профили зала и инвентаря",
        addShortBtn = "+ Добавить",
        gymProfileSpecLine = { bar, step, maxDb -> "Гриф $bar кг · шаг $step · гантели до $maxDb кг" },
        nutritionTargetsTitle = "Цели питания и шагов",
        kcalTrainingLabel = "Ккал (тренировка)",
        kcalRestLabel = "Ккал (отдых)",
        quickStepsLabel = "Быстрые шаги",
        dataBackupTitle = "Данные, Excel и Бэкап",
        exportExcelBtn = "Экспорт в Excel (.xlsx)",
        backupJsonBtn = "Бэкап JSON",
        importJsonBtn = "Импорт JSON",
        resetAllBtn = "Сбросить все данные",
        resetConfirmTitle = "Сбросить все данные?",
        resetConfirmBody = "Все тренировки, программы, дневник и замеры будут очищены к стартовым.",
        resetConfirmAction = "Сбросить",
        newGymTitle = "Новый профиль зала",
        editGymTitle = "Редактировать профиль зала",
        defaultGymName = "Мой зал",
        gymNameLabel = "Название зала",
        barKgLabel = "Гриф (кг)",
        barStepLabel = "Шаг штанги",
        dumbbellStepLabel = "Шаг гантелей",
        maxDumbbellLabel = "Макс. гантель",
        availablePlatesLabel = "Блины в наличии:"
    ),
    info = InfoStrings(
        aboutTitle = "О приложении FORGE",
        versionTag = "v0.4.1 BETA",
        aboutDescription = "FORGE — это универсальный офлайн-ассистент для тренировок в тренажёрном зале и дома. Приложение создано для того, чтобы сделать силовой и фитнес-прогресс понятным, точным и максимально удобным прямо во время работы с весами.",
        goalsHeader = "ЦЕЛИ И ЗАДАЧИ",
        goalBullets = listOf(
            "По-подходный учёт тренировок без лишних кликов: быстрый ввод веса и повторов, автоподстановка прошлых результатов и фиксация рекордов 1RM.",
            "Научная авторегуляция нагрузки по шкале RPE / RIR и матрице Майка Тукшерера (RTS) с подсказками по корректировке веса.",
            "Удобный двусторонний калькулятор блинов на грифе с профилями зала, лимитом дисков и лестницей разминочных подходов.",
            "Умный подбор программы под вашу цель (сушка, набор массы, рекомпозиция, сила, ОФП), антропометрию и инвентарь, плюс конструктор и база 120+ упражнений.",
            "Контроль прогресса: аналитика объёма по группам мышц, графики e1RM, фоновый таймер отдыха, модульный дневник питания/шагов и экспорт в Excel и JSON."
        ),
        developerHeader = "РАЗРАБОТЧИК",
        developerName = "Чичикайло Виталий Николаевич",
        developerRole = "Автор идеи и разработчик FORGE",
        telegramLabel = "Telegram",
        githubLabel = "GitHub"
    ),
    timer = TimerStrings(
        defaultRestLabel = "Отдых",
        pauseBtn = "Пауза",
        startBtn = "Старт",
        stopBtn = "Стоп",
        preset1Min = "1 мин",
        preset2Min = "2 мин",
        preset5Min = "5 мин",
        notifDoneTitle = "Отдых завершён",
        notifDoneBody = { label -> "$label — пора к следующему подходу" },
        notifActiveText = "Таймер отдыха активен",
        notifPausedText = "На паузе",
        channelRunningName = "Таймер отдыха",
        channelRunningDesc = "Текущий отсчёт отдыха между подходами",
        channelDoneName = "Завершение отдыха",
        channelDoneDesc = "Уведомление по окончании отдыха"
    ),
    charts = ChartStrings(
        insufficientData = "Недостаточно данных для графика",
        protein = "Белки",
        fat = "Жиры",
        carbs = "Углеводы",
        setsSuffix = { count -> "$count подх." }
    ),
    plate = PlateStrings(
        emptyBarShort = "Гриф",
        emptyBar = "Пустой гриф",
        barOnCanvas = { kg, extra -> "Гриф $kg кг" + if (extra > 0) " (+$extra бл.)" else "" },
        perSide = { kg -> "На сторону: $kg кг" },
        nearestWeightWarning = { kg -> "С учётом блинов зала ближайший вес: $kg кг" },
        warmupTitle = "Подводящие подходы"
    ),
    rpe = RpeStrings(
        chooseRir = "Выберите RIR (повторов в запасе)",
        chooseRpe = "Выберите RPE (усилие)",
        descriptions = mapOf(
            6.0f to "Очень легко (4+ в запасе)",
            6.5f to "Легко (3–4 в запасе)",
            7.0f to "Уверенно (3 повтора в запасе)",
            7.5f to "Средне (2–3 в запасе)",
            8.0f to "Рабоче (2 повтора в запасе)",
            8.5f to "Тяжело (1–2 в запасе)",
            9.0f to "Очень тяжело (1 в запасе)",
            9.5f to "Почти отказ (можно 0–1)",
            10.0f to "Максимум / Отказ (0 в запасе)"
        ),
        autoDecrease = "Сбавить -5%",
        autoIncrease = "Добавить +2.5%",
        autoOnTarget = "В цели"
    ),
    enums = EnumStrings(
        muscleGroup = { it.labelRu },
        equipmentType = { it.labelRu },
        weightMode = { it.labelRu },
        setType = { it.labelRu },
        progressionType = { it.labelRu },
        splitType = { it.labelRu },
        gender = { it.labelRu },
        intensityMetric = { it.labelRu },
        themeMode = { it.labelRu },
        accentOption = { it.labelRu },
        trainingGoal = { it.labelRu to it.subtitleRu },
        experienceLevel = { it.labelRu to it.shortRu },
        gymEquipmentAccess = { it.labelRu to it.subtitleRu }
    ),
    planGen = PlanGenStrings(
        fullBodyA = "Full-Body A · Присед и Жим",
        fullBodyB = "Full-Body Б · Тяга и Верх",
        fullBodyC = "Full-Body В · Плечи и Объём",
        upperStrength = "Верх (Сила)",
        lowerStrength = "Низ (Сила)",
        upperVolume = "Верх (Объём)",
        lowerVolume = "Низ (Объём)",
        pushTitle = "Толкай (Грудь, Плечи, Трицепс)",
        pullTitle = "Тяни (Спина, Задняя дельта, Бицепс)",
        legsTitle = "Ноги и Кор",
        upperAccentCode = "Верх",
        upperAccentTitle = "Верх (Акцент)",
        lowerAccentCode = "Низ",
        lowerAccentTitle = "Низ (Акцент)",
        cardioNote15MinZone2 = "15 мин · зона 2",
        programNameFormat = { goal, split, days -> "$goal · $split ($days×/нед)" },
        programDescFormat = { exp, eq, kcal -> "Персональный план: $exp, $eq. Норма ~$kcal ккал." }
    ),
    export = ExportStrings(
        sheetWorkouts = "Тренировки",
        sheetTracker = "Дневник",
        sheetMeasurements = "Замеры",
        workoutHeaders = listOf("Дата", "Тренировка", "Блок", "Упражнение", "Мышца", "Подход", "Тип", "Вес (кг)", "Повт.", "RPE", "e1RM", "Тоннаж", "Выполнено"),
        trackerHeaders = listOf("Дата", "Вес (кг)", "Белки (г)", "Жиры (г)", "Углеводы (г)", "Ккал", "Шаги", "Сон (ч)", "Вода (л)", "Заметка"),
        measurementHeaders = listOf("Дата", "Метка", "Талия (см)", "Грудь (см)", "Бицепс (см)", "Бедро (см)", "Шея (см)", "Бёдра/Таз (см)")
    ),
    toast = ToastStrings(
        workoutStarted = "Тренировка начата",
        freeWorkoutStarted = "Свободная тренировка начата",
        freeWorkoutTitle = "Свободная тренировка",
        daySessionTitle = { code, title -> "День $code · $title" },
        exerciseAdded = { name -> "Добавлено: $name" },
        exerciseSwapped = { name -> "Заменено на $name" },
        newPr = { name -> "Новый рекорд 1RM: $name!" },
        workoutDiscarded = "Тренировка отменена",
        activeProgramUpdated = "Активная программа обновлена",
        programCreated = "Программа создана",
        clonedSuffix = { name -> "$name (копия)" },
        clonedForEditing = "Скопировано для редактирования",
        programDeleted = "Программа удалена",
        addedToDb = "Упражнение добавлено в базу",
        exerciseDeleted = "Упражнение удалено",
        gymSwitched = "Профиль зала переключён",
        gymSaved = "Профиль зала сохранён",
        stepsAdded = { d -> "+$d шагов добавлено" },
        measurementSaved = "Замер сохранён",
        emptyProgramCreated = "Создана пустая программа — добавьте упражнения в «Базе»",
        personalPlanApplied = "Персональный план создан и активирован!",
        jsonBackupSaved = "Бэкап JSON сохранён",
        jsonBackupError = "Ошибка сохранения JSON",
        excelSaved = "Excel (.xlsx) сохранён",
        excelError = "Ошибка экспорта Excel",
        fileOpenError = "Не удалось открыть файл",
        backupRestored = "Бэкап восстановлен",
        jsonReadError = "Ошибка чтения файла JSON",
        dataResetDone = "Данные сброшены к начальным",
        languageSwitched = { langName -> "Язык: $langName" },
        warmupSetsAdded = { count -> "Добавлено разминочных подходов: $count" },
        sessionDeleted = "Тренировка удалена из истории",
        workoutRepeated = "Тренировка запущена повторно",
        notesSaved = "Заметки сохранены"
    ),
    updates = UpdateStrings(
        sectionTitle = "Обновления (GitHub)",
        currentVersionLabel = { ver -> "Текущая: v$ver" },
        autoCheckToggle = "Проверять при первом запуске",
        channelLabel = "Канал обновлений:",
        channelName = { ch ->
            when (ch) {
                UpdateChannel.STABLE -> "Stable"
                UpdateChannel.BETA -> "Beta"
            }
        },
        checkNowBtn = "Проверить обновления",
        checkingLabel = "Проверяем релизы на GitHub...",
        upToDateLabel = "Установлена актуальная версия",
        availableBadge = { ver -> "Доступна $ver" },
        downloadAndInstallBtn = "Скачать и установить",
        dialogTitle = "Доступно обновление FORGE",
        dialogSubtitle = { current, latest -> "Установлена v$current → Новая $latest" },
        prereleaseBadge = "BETA",
        stableBadge = "STABLE",
        changelogHeader = "Что нового",
        noChangelogFallback = "Описание релиза не указано на GitHub.",
        downloadingProgress = { pct, downloadedMb, totalMb ->
            val pctStr = pct?.let { "$it% · " } ?: ""
            if (totalMb.isNotEmpty()) "${pctStr}$downloadedMb / $totalMb" else "${pctStr}$downloadedMb"
        },
        permissionNeededHint = "Разрешите приложению установку APK из этого источника в настройках Android, затем нажмите «Установить».",
        grantPermissionBtn = "Разрешить установку",
        installApkBtn = "Установить APK",
        laterBtn = "Позже",
        skipVersionBtn = "Пропустить версию",
        cancelDownloadBtn = "Отменить загрузку",
        openGithubBtn = "Открыть на GitHub",
        errorPrefix = { msg -> "Ошибка: $msg" },
        rateLimitError = "Превышен лимит запросов GitHub API. Попробуйте чуть позже."
    ),
    coaching = CoachingStrings(
        lbShort = "фунт",
        weightUnitName = { u ->
            when (u) {
                WeightUnit.KG -> "Килограммы (кг)"
                WeightUnit.LB -> "Фунты (lb)"
            }
        },
        heatmapTitle = "Тепловая карта мышц",
        heatmapModeRecovery = "Восстановление",
        heatmapModeVolume = "Объём 7 дн.",
        recoveryFresh = "Свежие",
        recoveryRecovering = "Восст.",
        recoveryFatigued = "Устали",
        volumeZoneLabel = { z ->
            when (z) {
                VolumeZone.UNDER_MEV -> "Ниже нормы (< MEV)"
                VolumeZone.OPTIMAL_MAV -> "Оптимум (MAV)"
                VolumeZone.OVER_MRV -> "Перегрузка (> MRV)"
            }
        },
        muscleDetailRecoveryLine = { pct, hours ->
            if (hours == null) "Восстановление: $pct% · давно не нагружалась"
            else "Восстановление: $pct% · $hours ч после нагрузки"
        },
        muscleDetailVolumeLine = { sets, mev, mavHigh, mrv ->
            "Объём за 7 дн.: $sets подх. (цель $mev–$mavHigh, порог $mrv)"
        },
        imbalanceCardTitle = "Баланс и симметрия мышц (14 дн.)",
        imbalancePairLabels = { k ->
            when (k) {
                ImbalanceKind.PUSH_VS_PULL -> "Жим" to "Тяга"
                ImbalanceKind.ANTERIOR_VS_POSTERIOR_LEGS -> "Квадрицепс" to "Задняя цепь"
                ImbalanceKind.UPPER_VS_LOWER -> "Верх тела" to "Низ тела"
            }
        },
        imbalanceAdvice = { k, st ->
            when (st) {
                ImbalanceStatus.NO_DATA -> "Недостаточно подходов за 14 дней"
                ImbalanceStatus.BALANCED -> "Отличный баланс нагрузки"
                ImbalanceStatus.LEFT_DOMINANT -> when (k) {
                    ImbalanceKind.PUSH_VS_PULL -> "Перекос в жимы — добавьте 2–4 подхода тяг или задней дельты"
                    ImbalanceKind.ANTERIOR_VS_POSTERIOR_LEGS -> "Доминирует передняя поверхность — добавьте румынскую тягу или сгибания"
                    ImbalanceKind.UPPER_VS_LOWER -> "Верх опережает низ — добавьте рабочий объём на ноги"
                }
                ImbalanceStatus.RIGHT_DOMINANT -> when (k) {
                    ImbalanceKind.PUSH_VS_PULL -> "Перекос в тяги — добавьте объём на грудь или жимы"
                    ImbalanceKind.ANTERIOR_VS_POSTERIOR_LEGS -> "Доминирует задняя цепь — добавьте приседания или разгибания ног"
                    ImbalanceKind.UPPER_VS_LOWER -> "Низ опережает верх — добавьте объём на грудь, спину или плечи"
                }
            }
        },
        mesocycleProgressLine = { wk, totalW, done, total ->
            "Мезоцикл: нед. $wk/$totalW · пройдено $done/$total дн."
        },
        dayCompletedBadge = "Пройдено",
        deloadBadge = "DELOAD",
        deloadToggleLabel = "Разгрузочная тренировка (Deload)",
        deloadToggleHint = "-15% веса, -40% подходов, RPE ≤ 7",
        deloadRecommendedBanner = "Накоплена усталость — рекомендуется провести разгрузочную тренировку (Deload)",
        deloadScheduleLabel = "Авто-напоминание Deload:",
        deloadScheduleManual = "Вручную",
        deloadScheduleEveryNWeeks = { w -> "Каждые $w нед." },
        readinessDialogTitle = "Готовность к тренировке",
        readinessSleepLabel = "Качество сна",
        readinessEnergyLabel = "Энергия и тонус",
        readinessRecoveryLabel = "Свежесть мышц",
        readinessTierSummary = { tier, pct ->
            when (tier) {
                ReadinessTier.HIGH -> "Готовность $pct% — отличный день для прогрессии!"
                ReadinessTier.NORMAL -> "Готовность $pct% — работаем спокойно по плану."
                ReadinessTier.LOW -> "Готовность $pct% — лучше чуть сбавить темп (-5% веса, -1 RPE)."
                ReadinessTier.FATIGUED -> "Готовность $pct% — сильная усталость, рекомендуется Deload (-15%)."
            }
        },
        readinessStartPlannedBtn = "По плану",
        readinessStartLightBtn = "Облегчить (-5%)",
        readinessStartDeloadBtn = "Deload (-15%)",
        readinessSkipBtn = "Пропустить",
        readinessBadgeShort = { pct -> "Тонус $pct%" },
        exerciseTimerTitle = "Таймер упражнений",
        exerciseTimerModeName = { m ->
            when (m) {
                ExerciseTimerMode.STOPWATCH -> "Секундомер"
                ExerciseTimerMode.COUNTDOWN -> "Статика"
                ExerciseTimerMode.EMOM -> "EMOM"
                ExerciseTimerMode.TABATA -> "Tabata"
                ExerciseTimerMode.AMRAP -> "AMRAP"
            }
        },
        timerPhaseWork = "РАБОТА",
        timerPhaseRest = "ОТДЫХ",
        timerPhaseDone = "ЗАВЕРШЕНО",
        timerRoundLine = { cur, total -> "Раунд $cur из $total" },
        timerAmrapRounds = { n -> "Выполнено кругов: $n" },
        timerWorkSecLabel = "Работа (с)",
        timerRestSecLabel = "Отдых (с)",
        timerRoundsLabel = "Раунды",
        timerDurationSecLabel = "Длительность (с)",
        timerAddRoundBtn = "+1 круг",
        exerciseTimerContentDesc = "Таймер упражнений"
    )
)
