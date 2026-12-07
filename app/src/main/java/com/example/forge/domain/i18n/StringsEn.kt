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

val StringsEn = AppStrings(
    language = AppLanguage.EN,
    nav = NavStrings(
        tabWorkout = "Gym",
        titleWorkout = "Workout",
        tabBase = "Library",
        titleBase = "Programs & Library",
        tabProgress = "Progress",
        titleProgress = "Progress",
        tabTools = "Calc",
        titleTools = "Calculators",
        tabSettings = "Settings",
        titleSettings = "Settings",
        noGymSelected = "No gym selected",
        barWeightShort = { kg -> "bar $kg kg" },
        timerLabel = "Timer"
    ),
    common = CommonStrings(
        defaultAthleteName = "Athlete",
        kg = "kg",
        g = "g",
        kcal = "kcal",
        cm = "cm",
        hoursShort = "h",
        litersShort = "L",
        minShort = "min",
        secShort = "s",
        repsShort = "reps",
        setsShort = "sets",
        exercisesShort = "ex.",
        save = "Save",
        cancel = "Cancel",
        close = "Close",
        delete = "Delete",
        add = "Add",
        create = "Create",
        back = "Back",
        done = "Done",
        clear = "Clear",
        reset = "Reset",
        skip = "Skip",
        yes = "Yes",
        no = "No",
        noData = "No data",
        removeContentDesc = "Remove",
        swapContentDesc = "Swap",
        upContentDesc = "Move up",
        downContentDesc = "Move down",
        favoriteContentDesc = "Favorite",
        completedContentDesc = "Completed"
    ),
    splash = SplashStrings(
        tagline = "RPE · STRENGTH · PROGRESS"
    ),
    wizard = WizardStrings(
        stepHeader = { step, total -> "PLAN WIZARD · STEP $step OF $total" },
        stepTitleGoal = "Goal & Level",
        stepTitleAnthro = "Body Metrics",
        stepTitleGym = "Gym & Schedule",
        stepTitlePlan = "Your Custom Plan",
        languageCardTitle = "App Language / Язык",
        languageCardSubtitle = "Can be changed anytime in Settings",
        primaryGoalLabel = "Primary Goal",
        experienceLabel = "Training Experience",
        nextToAnthro = "Next · Body Metrics",
        nameFieldLabel = "Your name (optional)",
        ageLabel = "Age",
        ageValue = { age -> "$age yrs" },
        heightLabel = "Height",
        bodyWeightLabel = "Body Weight",
        bmiLabel = "BODY MASS INDEX (BMI)",
        tdeeLabel = "ESTIMATED TDEE",
        nextToGym = "Next · Gym & Schedule",
        workoutsPerWeek = "Workouts per week",
        splitPrefix = { split -> "Split: $split" },
        availableEquipment = "Available Equipment",
        primaryBarbell = "Primary Gym Barbell",
        bar20Kg = "20 kg (Olympic)",
        bar15Kg = "15 kg (Short)",
        effortScale = "Effort Scale",
        toggleNutrition = "Nutrition & Steps Tracker",
        toggleMeasurements = "Body Measurements & Fat %",
        generatePlanCta = "Generate Program",
        nutritionPlanHeader = "GOAL NUTRITION TARGETS",
        trainingDay = "Training",
        restDay = "Rest",
        macrosHeader = "P / F / C",
        knownBenchmarksTitle = "Enter Known Maxes (Optional)",
        knownBenchmarksSummary = { bench, squat -> "Starting 1RM: Bench $bench · Squat $squat kg" },
        bench1RmLabel = "Bench Press (1RM)",
        squat1RmLabel = "Back Squat (1RM)",
        deadlift1RmLabel = "Deadlift (1RM)",
        suggestedProgramHeader = "SUGGESTED PROGRAM",
        customizeHint = "You can swap or add exercises from the library right now:",
        slotSummary = { sets, repStr, rpe, restSec -> "$sets × $repStr · RPE $rpe · rest ${restSec}s" },
        addExerciseFromDb = { count -> "Add exercise from library ($count)" },
        acceptPlanCta = "Accept Plan & Start",
        buildFromScratchCta = "Build custom program from scratch →",
        swapModalTitle = { name -> "Swap: $name" },
        addModalTitle = { dayTitle -> "Add to \"$dayTitle\"" },
        myProgramCustomName = { goal -> "My Program ($goal)" },
        myProgramCustomDesc = "Built manually from the exercise library",
        customDayACode = "A",
        customDayATitle = "Workout A"
    ),
    workout = WorkoutStrings(
        finishTitle = "Workout Completed!",
        statTime = "Time",
        statSets = "Sets",
        statTonnage = "Volume",
        newPrsBanner = { count -> "New 1RM Personal Records: $count" },
        greatCta = "Awesome",
        todayInGymHeader = { week, code -> "TODAY IN GYM · WK $week · DAY $code" },
        exercisesSetsCount = { ex, sets -> "$ex ex. · $sets sets" },
        startWorkoutCta = "Start Workout",
        last7DaysHeader = "LAST 7 DAYS",
        workoutsCount = { count -> "$count sess." },
        freeWorkoutHeader = "FREESTYLE",
        emptyStartTitle = "Quick Start",
        emptyStartSub = "No template",
        programHeader = "PROGRAM",
        planWizardBtn = "Plan Wizard",
        switchProgramBtn = "Switch",
        weekTab = { week -> "Week $week" },
        dayPrefix = { code -> "DAY $code" },
        startDayBtn = "Start",
        moreExercises = { count -> "+$count more ex." },
        addExerciseBtn = "Add Exercise",
        keypadWeightTitle = { name -> "$name · Weight" },
        keypadRepsTitle = { name -> "$name · Reps" },
        addToWorkoutTitle = "Add to Workout",
        swapExerciseTitle = { name -> "Swap: $name" },
        discardTitle = "Discard Workout?",
        discardMessage = "The active session and all logged sets will be deleted.",
        discardConfirm = "Discard",
        discardContinue = "Keep Going",
        perSideShort = { kg -> "$kg kg/side" },
        colSet = "SET",
        colPrev = "PREV",
        colKg = "KG",
        colReps = "REPS",
        e1rmPrefix = { kg -> "e1RM $kg kg" },
        addSetBtn = "+ Add Set",
        telemetryLine = { min, done, total, ton -> "$min min · $done/$total sets · $ton kg" },
        discardShort = "Discard",
        finishWorkoutBtn = "Finish",
        cardioTimeLabel = "Duration (min):",
        searchExerciseHint = "Search exercise...",
        filterAll = "All",
        addWarmupBtn = "+ Warmup",
        sessionNotesTitle = "Workout Note",
        sessionNotesHint = "Energy, readiness, key cues for today...",
        exerciseNotesDialogTitle = "Exercise Notes",
        personalCueLabel = "Pinned cheat-sheet (always visible)",
        personalCueHint = "e.g., seat pin 4, ring-finger grip, 1s pause",
        sessionNoteLabel = "Note for today's workout",
        sessionNoteHint = "e.g., shoulder felt tight, plenty in reserve",
        progressionTargetBadge = { weight, reps, reason ->
            if (weight.isNotEmpty()) "Target: $weight kg × $reps · $reason" else reason
        },
        smartAlternativesHeader = "BEST ALTERNATIVES (SAME MUSCLE)",
        allExercisesHeader = "ALL EXERCISES",
        moveUpContentDesc = "Move up",
        moveDownContentDesc = "Move down",
        notesContentDesc = "Notes"
    ),
    catalog = CatalogStrings(
        programsTab = { count -> "Programs ($count)" },
        catalogTab = { count -> "Library ($count)" },
        createCustomProgramBtn = "Create Custom Program",
        activeBadge = "Active",
        weeksDaysSummary = { weeks, days -> "$weeks wk · $days days" },
        selectProgramBtn = "Activate",
        builderBtn = "Builder",
        cloneContentDesc = "Clone",
        newProgramTitle = "New Program",
        programNameHint = "Name (e.g. Strength Base)",
        durationWeeksLabel = "Duration (weeks)",
        splitTypeLabel = "Split Type:",
        descriptionOptionalLabel = "Description (optional)",
        defaultProgramName = "My Program",
        builderHeader = "PROGRAM BUILDER",
        addDayBtn = "+ Day",
        exercisesCountLabel = { count -> "Exercises: $count" },
        deleteDayBtn = "Delete Day",
        supersetPrefix = { block -> "SUPERSET · $block" },
        templateSummary = { sets, reps, rpe, rest -> "$sets × $reps · RPE $rpe · rest ${rest}s" },
        unlinkSuperset = "Unlink superset",
        linkSuperset = "Link with previous as superset",
        addExerciseToDayBtn = "Add Exercise to Day",
        addToDayModalTitle = { dayTitle -> "Add to $dayTitle" },
        addDayDialogTitle = { week -> "Add Day (Week $week)" },
        dayCodeHint = "Code (e.g. A, D, Push)",
        dayTitleHint = "Title",
        defaultDayTitle = { n -> "Workout $n" },
        setsLabel = "Sets",
        restSecLabel = "Rest (s)",
        repsMinLabel = "Min reps",
        repsMaxLabel = "Max reps",
        progressionModelLabel = "Progression Model:",
        noteLabel = "Note",
        searchFromCount = { count -> "Search $count exercises..." },
        addCustomShortBtn = "+ Custom",
        filterFavorites = "★ Favorites",
        filterAllMuscles = "All Muscles",
        filterAllEquipment = "All Equip.",
        secondaryMusclesLabel = { csv -> "Secondary: $csv" },
        trackingModeLabel = { mode -> "Tracking mode: $mode" },
        techniqueHeader = "FORM CUES",
        strengthHeader = "STRENGTH METRICS",
        personalRecordLabel = "Personal Best e1RM",
        manual1RmLabel = "Manual 1RM (kg)",
        baseCoefLabel = "Base Ratio",
        e1rmProgressionTitle = "e1RM Progression",
        newExerciseTitle = "New Exercise",
        exerciseNameLabel = "Name",
        muscleGroupLabel = "Muscle Group:",
        equipmentLabel = "Equipment:",
        weightStepLabel = "Weight Step (kg)",
        techniqueTipLabel = "Form instructions",
        personalNotesHeader = "MY CHEAT-SHEET (ALWAYS VISIBLE IN GYM)",
        personalNotesHint = "Seat position, grip width, personal setup cues..."
    ),
    progress = ProgressStrings(
        tabAnalytics = "Analytics",
        tabTracker = "Journal",
        tabMeasurements = "Body",
        kpiWorkoutsTitle = "Workouts",
        kpiWorkoutsSub = "completed",
        kpiTonnage7dTitle = "7d Volume",
        kpiTonnage7dSub = "working tonnage",
        kpiPrsTitle = "PRs",
        kpiPrsSub = "tracked lifts",
        kpiBenchIndexTitle = "Bench Ratio",
        kpiBenchIndexSubEmpty = "log bench press",
        volume7dTitle = "7-Day Volume (Working Sets by Muscle)",
        e1rmProgressionTitle = "e1RM Progression (Any Exercise)",
        recentTonnageTitle = "Recent Session Tonnage (kg)",
        bodyWeightTrendTitle = "Body Weight & 5-Day Moving Trend (kg)",
        kcalFactVsTargetTitle = "Calories: Actual vs Target",
        avgMacroSplitTitle = "Average Macro Split",
        historyHeader = "WORKOUT HISTORY",
        historyEmpty = "No completed workouts yet. Finish your first session in the Gym tab!",
        sessionRowMeta = { dt, min, sets -> "$dt · $min min · $sets sets" },
        trackerGoalLine = { kcal, steps -> "Target: $kcal kcal · $steps steps" },
        trainingDayBadge = "Training",
        restDayBadge = "Rest",
        weightKgLabel = "Weight (kg)",
        stepsLabel = "Steps",
        quickStepsBtn = { delta -> "+$delta steps (quick add)" },
        proteinGLabel = "Protein (g)",
        fatGLabel = "Fat (g)",
        carbsGLabel = "Carbs (g)",
        sleepHoursLabel = "Sleep (h)",
        waterLitersLabel = "Water (L)",
        feelingNoteLabel = "Daily note (readiness / energy)",
        statKcalTitle = "Calories",
        statTrend5dTitle = "5d Trend",
        proteinFallbackSub = "protein",
        statDeficitTitle = "Deficit",
        deficitFatSub = { g -> "~$g g fat" },
        deficitMinKcalSub = "≥1000 kcal",
        bodyCompHeader = { gender -> "BODY COMPOSITION (US NAVY · $gender)" },
        navyFemaleHint = "Add Waist, Hip, and Neck measurements to calculate body fat %.",
        navyMaleHint = "Add Waist and Neck measurements to calculate body fat %.",
        statBodyFatPct = "Body Fat %",
        statHeightSub = { h -> "Height $h cm" },
        statLeanMass = "Lean Mass",
        statFatMass = "Fat Mass",
        atWeightSub = { w -> "at $w kg" },
        addMeasurementBtn = "Add Measurement",
        measWaist = "Waist",
        measChest = "Chest",
        measBiceps = "Biceps",
        measThigh = "Thigh",
        measNeck = "Neck",
        measHip = "Hips",
        noValues = "No values",
        newMeasurementTitle = "New Measurement (cm)",
        measurementLabelHint = "Label (e.g. Morning)",
        repeatWorkoutBtn = "Repeat",
        editHistoryBtn = "Edit",
        doneEditingBtn = "Done",
        deleteHistoryBtn = "Delete",
        deleteSessionConfirmTitle = "Delete workout?",
        deleteSessionConfirmBody = "This workout will be removed from history and personal records (1RM) will be recalculated.",
        sessionNoteLabel = "Workout Note",
        sessionNotePlaceholder = "Add a note to this workout...",
        exerciseNotePlaceholder = "Exercise note...",
        addSetShortBtn = "+ Set"
    ),
    tools = ToolsStrings(
        platesTab = { bar -> "Plates $bar" },
        rpeTab = "RPE / 1RM",
        timersTab = "Timers",
        modeTargetToPlates = "Target → Plates",
        modeManualLoad = "Load Manually",
        totalBarWeightLabel = "Total Barbell Weight",
        stripAllBtn = "Strip All",
        tapPlateToAddHint = "Tap a plate to load onto each side:",
        onSideTapToRemove = "Per side (tap to remove):",
        bench1RmPct = { pct -> "Bench: $pct% of 1RM" },
        squat1RmPct = { pct -> "Squat: $pct% of 1RM" },
        calcTitle = "e1RM Calculator (RTS)",
        weightKgLabel = "Weight (kg)",
        repsLabel = "Reps",
        estimatedMaxTitle = "Estimated Max (1RM)",
        pctOf1Rm = { pct -> "$pct% of 1RM" },
        targetWorkWeightHint = "Target Working Weight from this 1RM:",
        predictedWeightsTitle = "Predicted Working Weights (kg)",
        colReps = "Reps"
    ),
    settings = SettingsStrings(
        subTabSettings = "Settings",
        subTabInfo = "Info",
        languageSectionTitle = "Language / Язык",
        languageSectionHint = "Instant UI and exercise catalog switching",
        appearanceSectionTitle = "Appearance & Theme",
        accentColorLabel = "Accent Color:",
        trainingModulesTitle = "Training & Modules",
        intensityScaleLabel = "Intensity Scale:",
        weightUnitLabel = "Weight Units:",
        autoStartTimer = "Auto-start rest timer",
        vibrateOnRestEnd = "Vibrate when rest ends",
        timerSoundChime = "Rest timer sound chime",
        keepScreenOnWorkout = "Keep screen awake during workout",
        enableReadinessCheckIn = "Pre-workout readiness check-in",
        moduleNutritionTracker = "Module: Nutrition & Steps Journal",
        moduleBodyMeasurements = "Module: Body Measurements & Fat %",
        athleteProfileTitle = "Athlete Profile",
        heightCmLabel = "Height (cm)",
        baseWeightKgLabel = "Base Weight (kg)",
        gymProfilesTitle = "Gym & Equipment Profiles",
        addShortBtn = "+ Add",
        gymProfileSpecLine = { bar, step, maxDb -> "Bar $bar kg · step $step · dumbbells up to $maxDb kg" },
        nutritionTargetsTitle = "Nutrition & Step Targets",
        kcalTrainingLabel = "Kcal (training)",
        kcalRestLabel = "Kcal (rest)",
        quickStepsLabel = "Quick steps",
        dataBackupTitle = "Data, Excel & Backup",
        exportExcelBtn = "Export to Excel (.xlsx)",
        backupJsonBtn = "Backup JSON",
        importJsonBtn = "Import JSON",
        resetAllBtn = "Reset All Data",
        resetConfirmTitle = "Reset all data?",
        resetConfirmBody = "All workouts, custom programs, journal entries, and measurements will be cleared to defaults.",
        resetConfirmAction = "Reset",
        newGymTitle = "New Gym Profile",
        editGymTitle = "Edit Gym Profile",
        defaultGymName = "My Gym",
        gymNameLabel = "Gym Name",
        barKgLabel = "Bar (kg)",
        barStepLabel = "Barbell Step",
        dumbbellStepLabel = "Dumbbell Step",
        maxDumbbellLabel = "Max Dumbbell",
        availablePlatesLabel = "Available Plates:"
    ),
    info = InfoStrings(
        aboutTitle = "About FORGE",
        versionTag = "v1.0",
        aboutDescription = "FORGE is an all-in-one offline assistant for gym and home strength training. Designed to make strength progression, autoregulation, and workout logging fast, precise, and effortless right beside the rack.",
        goalsHeader = "PURPOSE & CAPABILITIES",
        goalBullets = listOf(
            "Zero-friction set-by-set tracking: instant weight/rep entry with a custom gym keypad, automatic previous-session hints, and automatic 1RM PR detection.",
            "Scientific RPE / RIR autoregulation powered by Mike Tuchscherer's RTS matrix with real-time weight adjustment cues.",
            "Two-way barbell plate calculator with custom gym inventories, plate limits, and automatic warmup ramp sets.",
            "Adaptive Program Wizard tailored to your goal (cut, bulk, recomp, strength, general fitness), anthropometry, and equipment, backed by 120+ offline exercises.",
            "Complete progress suite: weekly muscle-group volume bars, e1RM trend charts, background rest timer notification, modular nutrition/steps journal, and Excel/JSON export."
        ),
        developerHeader = "DEVELOPER",
        developerName = "Vitalii Chichikailo (Чичикайло В. Н.)",
        developerRole = "Creator & Developer of FORGE",
        telegramLabel = "Telegram",
        githubLabel = "GitHub"
    ),
    timer = TimerStrings(
        defaultRestLabel = "Rest",
        pauseBtn = "Pause",
        startBtn = "Start",
        stopBtn = "Stop",
        preset1Min = "1 min",
        preset2Min = "2 min",
        preset5Min = "5 min",
        notifDoneTitle = "Rest Finished",
        notifDoneBody = { label -> "$label — ready for your next set" },
        notifActiveText = "Rest timer active",
        notifPausedText = "Paused",
        channelRunningName = "Rest Timer",
        channelRunningDesc = "Active countdown between working sets",
        channelDoneName = "Rest Completed",
        channelDoneDesc = "Alert when rest countdown finishes"
    ),
    charts = ChartStrings(
        insufficientData = "Not enough data for chart",
        protein = "Protein",
        fat = "Fat",
        carbs = "Carbs",
        setsSuffix = { count -> "$count sets" }
    ),
    plate = PlateStrings(
        emptyBarShort = "Bar",
        emptyBar = "Empty Bar",
        barOnCanvas = { kg, extra -> "Bar $kg kg" + if (extra > 0) " (+$extra plates)" else "" },
        perSide = { kg -> "Per side: $kg kg" },
        nearestWeightWarning = { kg -> "Closest loadable weight with gym plates: $kg kg" },
        warmupTitle = "Warmup Sets"
    ),
    rpe = RpeStrings(
        chooseRir = "Select RIR (Reps in Reserve)",
        chooseRpe = "Select RPE (Effort)",
        descriptions = mapOf(
            6.0f to "Very Light (4+ reps in reserve)",
            6.5f to "Light (3–4 reps in reserve)",
            7.0f to "Controlled (3 reps left)",
            7.5f to "Moderate (2–3 reps left)",
            8.0f to "Working (2 reps left)",
            8.5f to "Heavy (1–2 reps left)",
            9.0f to "Very Heavy (1 rep left)",
            9.5f to "Near Failure (0–1 rep left)",
            10.0f to "Max Effort / Failure (0 left)"
        ),
        autoDecrease = "Drop -5%",
        autoIncrease = "Add +2.5%",
        autoOnTarget = "On Target"
    ),
    enums = EnumStrings(
        muscleGroup = {
            when (it) {
                MuscleGroup.CHEST -> "Chest"
                MuscleGroup.BACK -> "Back"
                MuscleGroup.LEGS -> "Legs"
                MuscleGroup.GLUTES -> "Glutes"
                MuscleGroup.SHOULDERS -> "Shoulders"
                MuscleGroup.BICEPS -> "Biceps"
                MuscleGroup.TRICEPS -> "Triceps"
                MuscleGroup.CORE -> "Core"
                MuscleGroup.CARDIO -> "Cardio"
                MuscleGroup.FULL_BODY -> "Full Body"
            }
        },
        equipmentType = {
            when (it) {
                EquipmentType.BARBELL -> "Barbell"
                EquipmentType.DUMBBELL -> "Dumbbells"
                EquipmentType.KETTLEBELL -> "Kettlebell"
                EquipmentType.CABLE -> "Cable"
                EquipmentType.MACHINE -> "Machine"
                EquipmentType.SMITH -> "Smith"
                EquipmentType.BODYWEIGHT -> "Bodyweight"
                EquipmentType.CARDIO -> "Cardio"
            }
        },
        weightMode = {
            when (it) {
                WeightMode.BARBELL_TOTAL -> "Total barbell weight"
                WeightMode.DUMBBELL_PER_HAND -> "Weight per dumbbell (×2)"
                WeightMode.UNILATERAL_SINGLE -> "Per side / single arm"
                WeightMode.BODYWEIGHT_ADDED -> "Bodyweight + added load"
                WeightMode.STACK_MACHINE -> "Machine / stack weight"
                WeightMode.CARDIO -> "Time / distance"
            }
        },
        setType = {
            when (it) {
                SetType.WARMUP -> "Warmup"
                SetType.WORKING -> "Working"
                SetType.DROPSET -> "Drop Set"
                SetType.FAILURE -> "Failure"
            }
        },
        progressionType = {
            when (it) {
                ProgressionType.WAVE_RPE -> "RPE Wave"
                ProgressionType.DOUBLE_PROGRESSION -> "Double Progression (reps → weight)"
                ProgressionType.LINEAR -> "Linear (+weight step)"
                ProgressionType.PERCENT_1RM -> "% of 1RM"
            }
        },
        splitType = {
            when (it) {
                SplitType.FULL_BODY -> "Full Body"
                SplitType.UPPER_LOWER -> "Upper / Lower"
                SplitType.PPL -> "Push / Pull / Legs"
                SplitType.CUSTOM -> "Custom Split"
            }
        },
        gender = {
            when (it) {
                Gender.MALE -> "Male"
                Gender.FEMALE -> "Female"
            }
        },
        intensityMetric = {
            when (it) {
                IntensityMetric.RPE -> "RPE (6–10)"
                IntensityMetric.RIR -> "RIR (0–4)"
            }
        },
        themeMode = {
            when (it) {
                ThemeMode.CARBON -> "Deep Carbon"
                ThemeMode.AMOLED -> "Pure AMOLED"
            }
        },
        accentOption = {
            when (it) {
                AccentOption.NEON_ORANGE -> "Neon Orange"
                AccentOption.ELECTRIC_CYAN -> "Electric Cyan"
                AccentOption.TITANIUM_GOLD -> "Titanium Gold"
                AccentOption.CRIMSON_PULSE -> "Crimson Pulse"
                AccentOption.VOLT_LIME -> "Volt Lime"
            }
        },
        trainingGoal = {
            when (it) {
                TrainingGoal.FAT_LOSS -> "Fat Loss & Cut" to "Calorie deficit, strength retention & high protein"
                TrainingGoal.MUSCLE_GAIN -> "Muscle Hypertrophy" to "Moderate surplus & hypertrophy in 8–12 reps"
                TrainingGoal.RECOMPOSITION -> "Body Recomposition" to "Maintenance calories: drop fat, build lean tone"
                TrainingGoal.STRENGTH -> "Strength & Power" to "Compound focus in 3–6 reps with RPE autoregulation"
                TrainingGoal.TONE_HEALTH -> "Tone & General Fitness" to "Balanced workouts for health, stamina & energy"
            }
        },
        experienceLevel = {
            when (it) {
                ExperienceLevel.BEGINNER -> "Beginner (< 6 mos)" to "Beginner"
                ExperienceLevel.INTERMEDIATE -> "Intermediate (0.5–2 yrs)" to "Intermediate"
                ExperienceLevel.ADVANCED -> "Advanced (2+ yrs)" to "Pro"
            }
        },
        gymEquipmentAccess = {
            when (it) {
                GymEquipmentAccess.FULL_GYM -> "Full Commercial Gym" to "Barbells, dumbbells, cables & machines"
                GymEquipmentAccess.BARBELL_DUMBBELL -> "Barbell & Dumbbells" to "Power rack, bench, bar & dumbbell set"
                GymEquipmentAccess.DUMBBELL_ONLY -> "Dumbbells Only" to "Adjustable/fixed dumbbells & bench"
                GymEquipmentAccess.BODYWEIGHT_HOME -> "Bodyweight / Home" to "Pull-up bar, dips, floor exercises"
            }
        }
    ),
    planGen = PlanGenStrings(
        fullBodyA = "Full-Body A · Squat & Bench",
        fullBodyB = "Full-Body B · Hinge & Upper",
        fullBodyC = "Full-Body C · Shoulders & Volume",
        upperStrength = "Upper (Strength)",
        lowerStrength = "Lower (Strength)",
        upperVolume = "Upper (Volume)",
        lowerVolume = "Lower (Volume)",
        pushTitle = "Push (Chest, Shoulders, Triceps)",
        pullTitle = "Pull (Back, Rear Delts, Biceps)",
        legsTitle = "Legs & Core",
        upperAccentCode = "Upper",
        upperAccentTitle = "Upper (Focus)",
        lowerAccentCode = "Lower",
        lowerAccentTitle = "Lower (Focus)",
        cardioNote15MinZone2 = "15 min · Zone 2",
        programNameFormat = { goal, split, days -> "$goal · $split (${days}×/wk)" },
        programDescFormat = { exp, eq, kcal -> "Custom plan: $exp, $eq. Target ~$kcal kcal." }
    ),
    export = ExportStrings(
        sheetWorkouts = "Workouts",
        sheetTracker = "Journal",
        sheetMeasurements = "Measurements",
        workoutHeaders = listOf("Date", "Workout", "Block", "Exercise", "Muscle", "Set", "Type", "Weight (kg)", "Reps", "RPE", "e1RM", "Tonnage", "Completed"),
        trackerHeaders = listOf("Date", "Weight (kg)", "Protein (g)", "Fat (g)", "Carbs (g)", "Kcal", "Steps", "Sleep (h)", "Water (L)", "Note"),
        measurementHeaders = listOf("Date", "Label", "Waist (cm)", "Chest (cm)", "Biceps (cm)", "Thigh (cm)", "Neck (cm)", "Hips (cm)")
    ),
    toast = ToastStrings(
        workoutStarted = "Workout started",
        freeWorkoutStarted = "Freestyle workout started",
        freeWorkoutTitle = "Freestyle Workout",
        daySessionTitle = { code, title -> "Day $code · $title" },
        exerciseAdded = { name -> "Added: $name" },
        exerciseSwapped = { name -> "Swapped to $name" },
        newPr = { name -> "New 1RM PR: $name!" },
        workoutDiscarded = "Workout discarded",
        activeProgramUpdated = "Active program updated",
        programCreated = "Program created",
        clonedSuffix = { name -> "$name (copy)" },
        clonedForEditing = "Cloned for editing",
        programDeleted = "Program deleted",
        addedToDb = "Exercise added to library",
        exerciseDeleted = "Exercise deleted",
        gymSwitched = "Gym profile switched",
        gymSaved = "Gym profile saved",
        stepsAdded = { d -> "+$d steps added" },
        measurementSaved = "Measurement saved",
        emptyProgramCreated = "Empty program created — add exercises in Library",
        personalPlanApplied = "Personal plan created & activated!",
        jsonBackupSaved = "JSON backup saved",
        jsonBackupError = "Failed to save JSON backup",
        excelSaved = "Excel (.xlsx) saved",
        excelError = "Failed to export Excel",
        fileOpenError = "Failed to open file",
        backupRestored = "Backup restored",
        jsonReadError = "Failed to read JSON file",
        dataResetDone = "All data reset to defaults",
        languageSwitched = { langName -> "Language: $langName" },
        warmupSetsAdded = { count -> "Added $count warmup sets" },
        sessionDeleted = "Workout deleted from history",
        workoutRepeated = "Workout restarted from history",
        notesSaved = "Notes saved"
    ),
    updates = UpdateStrings(
        sectionTitle = "Updates (GitHub)",
        currentVersionLabel = { ver -> "Current: v$ver" },
        autoCheckToggle = "Check on startup",
        channelLabel = "Release channel:",
        channelName = { ch ->
            when (ch) {
                UpdateChannel.STABLE -> "Stable"
                UpdateChannel.BETA -> "Beta"
            }
        },
        checkNowBtn = "Check for updates",
        checkingLabel = "Checking GitHub releases...",
        upToDateLabel = "You are on the latest version",
        availableBadge = { ver -> "$ver available" },
        downloadAndInstallBtn = "Download & Install",
        dialogTitle = "FORGE Update Available",
        dialogSubtitle = { current, latest -> "Installed v$current → Latest $latest" },
        prereleaseBadge = "BETA",
        stableBadge = "STABLE",
        changelogHeader = "Release Notes",
        noChangelogFallback = "No release notes provided on GitHub.",
        downloadingProgress = { pct, downloadedMb, totalMb ->
            val pctStr = pct?.let { "$it% · " } ?: ""
            if (totalMb.isNotEmpty()) "${pctStr}$downloadedMb / $totalMb" else "${pctStr}$downloadedMb"
        },
        permissionNeededHint = "Allow FORGE to install unknown apps in Android settings, then tap Install APK.",
        grantPermissionBtn = "Allow Installation",
        installApkBtn = "Install APK",
        laterBtn = "Later",
        skipVersionBtn = "Skip Version",
        cancelDownloadBtn = "Cancel Download",
        openGithubBtn = "View on GitHub",
        errorPrefix = { msg -> "Update error: $msg" },
        rateLimitError = "GitHub API rate limit reached. Please try again shortly."
    ),
    coaching = CoachingStrings(
        lbShort = "lb",
        weightUnitName = { u ->
            when (u) {
                WeightUnit.KG -> "Kilograms (kg)"
                WeightUnit.LB -> "Pounds (lb)"
            }
        },
        heatmapTitle = "Muscle Heatmap",
        heatmapModeRecovery = "Recovery",
        heatmapModeVolume = "7d Volume",
        recoveryFresh = "Fresh",
        recoveryRecovering = "Recovering",
        recoveryFatigued = "Fatigued",
        volumeZoneLabel = { z ->
            when (z) {
                VolumeZone.UNDER_MEV -> "Below target (< MEV)"
                VolumeZone.OPTIMAL_MAV -> "Optimal zone (MAV)"
                VolumeZone.OVER_MRV -> "Overreach (> MRV)"
            }
        },
        muscleDetailRecoveryLine = { pct, hours ->
            if (hours == null) "Recovery: $pct% · fully rested"
            else "Recovery: $pct% · ${hours}h since trained"
        },
        muscleDetailVolumeLine = { sets, mev, mavHigh, mrv ->
            "7-day volume: $sets sets (target $mev–$mavHigh, cap $mrv)"
        },
        imbalanceCardTitle = "Muscle Balance & Symmetry (14d)",
        imbalancePairLabels = { k ->
            when (k) {
                ImbalanceKind.PUSH_VS_PULL -> "Push" to "Pull"
                ImbalanceKind.ANTERIOR_VS_POSTERIOR_LEGS -> "Quads" to "Posterior Chain"
                ImbalanceKind.UPPER_VS_LOWER -> "Upper Body" to "Lower Body"
            }
        },
        imbalanceAdvice = { k, st ->
            when (st) {
                ImbalanceStatus.NO_DATA -> "Not enough working sets in the last 14 days"
                ImbalanceStatus.BALANCED -> "Well-balanced training ratio"
                ImbalanceStatus.LEFT_DOMINANT -> when (k) {
                    ImbalanceKind.PUSH_VS_PULL -> "Push-heavy — add 2–4 sets of rows, pull-ups, or rear delts"
                    ImbalanceKind.ANTERIOR_VS_POSTERIOR_LEGS -> "Quad-dominant — add RDLs, hip thrusts, or leg curls"
                    ImbalanceKind.UPPER_VS_LOWER -> "Upper-heavy — add working leg volume"
                }
                ImbalanceStatus.RIGHT_DOMINANT -> when (k) {
                    ImbalanceKind.PUSH_VS_PULL -> "Pull-heavy — add chest or overhead pressing sets"
                    ImbalanceKind.ANTERIOR_VS_POSTERIOR_LEGS -> "Posterior-dominant — add squats, lunges, or leg extensions"
                    ImbalanceKind.UPPER_VS_LOWER -> "Lower-heavy — add chest, back, or shoulder volume"
                }
            }
        },
        mesocycleProgressLine = { wk, totalW, done, total ->
            "Mesocycle: Wk $wk/$totalW · completed $done/$total days"
        },
        dayCompletedBadge = "Done",
        deloadBadge = "DELOAD",
        deloadToggleLabel = "Deload session",
        deloadToggleHint = "-15% load, -40% sets, RPE ≤ 7",
        deloadRecommendedBanner = "Fatigue accumulated — a Deload session is recommended",
        deloadScheduleLabel = "Auto-Deload reminder:",
        deloadScheduleManual = "Manual",
        deloadScheduleEveryNWeeks = { w -> "Every $w wks" },
        readinessDialogTitle = "Pre-Workout Readiness",
        readinessSleepLabel = "Sleep quality",
        readinessEnergyLabel = "Energy & focus",
        readinessRecoveryLabel = "Muscle freshness",
        readinessTierSummary = { tier, pct ->
            when (tier) {
                ReadinessTier.HIGH -> "Readiness $pct% — prime day to push progression!"
                ReadinessTier.NORMAL -> "Readiness $pct% — stick to today's plan."
                ReadinessTier.LOW -> "Readiness $pct% — consider easing back (-5% load, -1 RPE)."
                ReadinessTier.FATIGUED -> "Readiness $pct% — high fatigue, Deload (-15%) recommended."
            }
        },
        readinessStartPlannedBtn = "As Planned",
        readinessStartLightBtn = "Ease (-5%)",
        readinessStartDeloadBtn = "Deload (-15%)",
        readinessSkipBtn = "Skip",
        readinessBadgeShort = { pct -> "Ready $pct%" },
        exerciseTimerTitle = "Exercise Timers",
        exerciseTimerModeName = { m ->
            when (m) {
                ExerciseTimerMode.STOPWATCH -> "Stopwatch"
                ExerciseTimerMode.COUNTDOWN -> "Isometric"
                ExerciseTimerMode.EMOM -> "EMOM"
                ExerciseTimerMode.TABATA -> "Tabata"
                ExerciseTimerMode.AMRAP -> "AMRAP"
            }
        },
        timerPhaseWork = "WORK",
        timerPhaseRest = "REST",
        timerPhaseDone = "FINISHED",
        timerRoundLine = { cur, total -> "Round $cur of $total" },
        timerAmrapRounds = { n -> "Rounds completed: $n" },
        timerWorkSecLabel = "Work (s)",
        timerRestSecLabel = "Rest (s)",
        timerRoundsLabel = "Rounds",
        timerDurationSecLabel = "Duration (s)",
        timerAddRoundBtn = "+1 Round",
        exerciseTimerContentDesc = "Exercise Timers"
    ),
    analytics = AnalyticsStrings(
        activityHeatmapTitle = "Activity Calendar & Streak",
        streakCurrentLabel = { w -> "Streak: $w wk" },
        streakBestLabel = { w -> "Best: $w wk" },
        streakThisWeekLabel = { done, target -> "This week: $done/$target" },
        heatmapRestDay = "Rest day",
        heatmapSelectedDayLine = { dt, cnt, ton -> "$dt · $cnt sess. · $ton" },
        heatmapOpenSessionBtn = "Open",
        periodCompareTitle = "Period Comparison",
        periodWindow28d = "28d vs Prev 28d",
        periodWindowMonth = "This Mo vs Last Mo",
        periodWorkoutsLabel = "Workouts",
        periodTonnageLabel = "Tonnage",
        periodSetsLabel = "Sets",
        periodAvgWeightLabel = "Avg Weight",
        periodTopGainsHeader = "Top e1RM Gainers",
        shareWorkoutCardBtn = "Share Workout Card",
        shareMusclesWorked = "MUSCLES WORKED (SETS)",
        shareTopLifts = "TOP LIFTS",
        shareCardError = "Could not render workout card",
        photosSectionTitle = "Progress Photos (Before / After)",
        photosPrivateHint = "Stored privately inside FORGE and hidden from your device gallery",
        addPhotoBtn = "+ Add Photo",
        poseFront = "Front",
        poseSide = "Side",
        poseBack = "Back",
        photosEmptyHint = "Add your first photo to track visual changes alongside body measurements.",
        photosNeedTwoHint = "Add a second photo in this pose to unlock Before / After slider comparison.",
        compareSliderMode = "Slider",
        compareSideBySideMode = "Side by Side",
        compareBeforeLabel = "BEFORE",
        compareAfterLabel = "AFTER",
        photoSavedToast = "Photo saved privately",
        photoDeletedToast = "Photo deleted",
        adaptiveTdeeTitle = "Adaptive Expenditure (TDEE)",
        adaptiveTdeeNotEnoughData = { logged, req -> "Log nutrition & weight for at least $req days across 2–3 weeks ($logged/$req)" },
        adaptiveTdeeRealLine = { tdee, avgIn, dw -> "Est. TDEE ~$tdee kcal · avg $avgIn kcal · weight $dw" },
        adaptiveTdeeOnTrack = "Your current calorie targets are already dialed in to your real expenditure.",
        adaptiveTdeeApplyBtn = { d -> "Apply adjustment ($d kcal)" },
        adaptiveTdeeAppliedToast = { tr, rs -> "Targets updated: training $tr / rest $rs kcal" },
        mealPresetsTitle = "Quick Meal Presets (1-Tap)",
        addMealPresetBtn = "+ Preset",
        mealPresetDialogTitle = "New Meal Preset",
        mealPresetNameLabel = "Meal name",
        mealPresetNameHint = "e.g. Oats + 3 Eggs",
        mealPresetQuickTemplatesLabel = "Starter templates:",
        mealPresetAddedToast = { name, kcal -> "+$name (+$kcal kcal)" },
        mealPresetSavedToast = "Meal preset saved"
    ),
    ecosystem = EcosystemStrings(
        healthConnectTitle = "Android Health Connect",
        healthConnectSubtitle = "Import steps, sleep & body weight + write completed strength workouts",
        healthConnectToggle = "Sync with Health Connect",
        healthConnectStatusConnected = "Connected",
        healthConnectStatusAvailable = "Available",
        healthConnectStatusNotInstalled = "Health Connect not installed",
        healthConnectStatusUnsupported = "Not supported on this device",
        healthConnectGrantBtn = "Grant Permissions",
        healthConnectSyncNowBtn = "Sync Now",
        healthConnectSyncSuccess = { days -> "Health Connect: updated $days days" },
        healthConnectSyncEmpty = "No new Health Connect records in the last 7 days",
        healthConnectSyncError = "Health Connect sync failed",
        healthConnectPermissionsDenied = "Health Connect permissions were not granted",
        autoBackupTitle = "Scheduled Auto-Backup (Weekly)",
        autoBackupToggle = "Automatically save weekly JSON backup",
        autoBackupFolderNotSet = "No backup folder selected yet",
        autoBackupFolderSelected = "Folder configured (keeps latest 4 copies)",
        autoBackupChooseFolderBtn = "Choose Folder",
        autoBackupRunNowBtn = "Backup Now",
        autoBackupLastRun = { dt -> "Last auto-backup: $dt" },
        autoBackupSuccessToast = "Auto-backup saved",
        autoBackupErrorToast = "Auto-backup failed — please re-select the folder",
        programShareContentDesc = "Share program",
        programShareChooserTitle = "Share FORGE Program",
        programShareErrorToast = "Could not export program",
        programImportBtn = "Import",
        programImportedToast = { name -> "Program imported: $name" },
        programImportErrorToast = "Invalid program file format",
        remindersTitle = "Local Reminders",
        remindersWorkoutToggle = "Workout schedule reminders",
        remindersWorkoutDaysLabel = "Training days:",
        remindersTimeLabel = { h, m -> String.format("%02d:%02d", h, m) },
        remindersEveningToggle = "Evening nutrition & weight check-in",
        remindersChannelName = "FORGE Reminders",
        remindersChannelDesc = "Local scheduled reminders for workouts and daily tracker",
        reminderWorkoutNotifTitle = "Time to train in FORGE",
        reminderWorkoutNotifBody = "You have a workout scheduled today. Tap to start your session!",
        reminderEveningNotifTitle = "Wrap up today's log",
        reminderEveningNotifBody = "Log your meals, steps, and body weight — takes 20 seconds.",
        widgetNextWorkout = "Next workout",
        widgetFreeWorkout = "Free workout",
        widgetStartBtn = "Start",
        widgetTodayHeader = "Today",
        widgetAddWaterBtn = "+250 ml",
        widgetAddStepsBtn = "+1000 st",
        widgetKcalLabel = { kcal, target -> "$kcal / $target kcal" },
        widgetProteinShort = { g -> "P: ${g}g" },
        widgetStepsShort = { st -> "Steps: $st" },
        widgetWaterShort = { l -> "Water: ${l}L" },
        widgetStreakShort = { w, d, t -> "Streak ${w}w · $d/$t" }
    )
)
