package com.example.forge.domain.i18n

import com.example.forge.data.local.entity.ExerciseEntity
import com.example.forge.data.local.entity.GymProfileEntity
import com.example.forge.data.local.entity.ProgramDayEntity
import com.example.forge.data.local.entity.ProgramEntity
import com.example.forge.domain.math.AutoregulationAction
import com.example.forge.domain.math.ImbalanceKind
import com.example.forge.domain.math.ImbalanceStatus
import com.example.forge.domain.math.PlateLoadResult
import com.example.forge.domain.math.ProgressionRecommendation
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

/**
 * Strongly-typed localization contract for FORGE.
 * Having a typed schema guarantees that adding any new language catches missing keys at compile time.
 */
data class AppStrings(
    val language: AppLanguage,
    val nav: NavStrings,
    val common: CommonStrings,
    val splash: SplashStrings,
    val wizard: WizardStrings,
    val workout: WorkoutStrings,
    val catalog: CatalogStrings,
    val progress: ProgressStrings,
    val tools: ToolsStrings,
    val settings: SettingsStrings,
    val info: InfoStrings,
    val timer: TimerStrings,
    val charts: ChartStrings,
    val plate: PlateStrings,
    val rpe: RpeStrings,
    val enums: EnumStrings,
    val planGen: PlanGenStrings,
    val export: ExportStrings,
    val toast: ToastStrings,
    val updates: UpdateStrings,
    val coaching: CoachingStrings,
    val analytics: AnalyticsStrings,
    val ecosystem: EcosystemStrings
) {
    fun exerciseName(ex: ExerciseEntity): String =
        ExerciseCatalogI18n.exerciseName(ex, language)

    fun exerciseInstructions(ex: ExerciseEntity): String =
        ExerciseCatalogI18n.exerciseInstructions(ex, language)

    fun secondaryMuscles(csv: String): String =
        ExerciseCatalogI18n.secondaryMuscles(csv, language)

    fun gymProfileName(profile: GymProfileEntity): String =
        ExerciseCatalogI18n.gymProfileName(profile, language)

    fun programName(program: ProgramEntity): String =
        ExerciseCatalogI18n.programName(program, language)

    fun programDescription(program: ProgramEntity): String =
        ExerciseCatalogI18n.programDescription(program, language)

    fun programDayTitle(day: ProgramDayEntity): String =
        ExerciseCatalogI18n.programDayTitle(day, language)

    fun dayCodeDisplay(rawCode: String): String =
        ExerciseCatalogI18n.dayCode(rawCode, language)

    fun blockLabel(raw: String): String =
        ExerciseCatalogI18n.blockLabel(raw, language)

    fun templateNote(raw: String): String =
        ExerciseCatalogI18n.templateNote(raw, language)

    fun warmupLabel(raw: String): String =
        if (raw == "Гриф") plate.emptyBarShort else raw

    fun plateLoadSummary(res: PlateLoadResult): String {
        if (res.platesPerSide.isEmpty()) return plate.emptyBar
        val items = res.countsPerSide.entries.joinToString(" + ") { (sz, cnt) ->
            val szStr = com.example.forge.domain.math.BarbellPlateSolver.formatWeightShort(sz)
            if (cnt > 1) "${cnt}×$szStr" else szStr
        }
        return "$items ${common.kg}"
    }

    fun progressionReason(rec: ProgressionRecommendation, stepStr: String): String {
        val raw = rec.reasonRu
        return if (language == AppLanguage.RU) raw else ExerciseCatalogI18n.translateProgressionReason(raw, stepStr)
    }

    fun autoregulationLabel(action: AutoregulationAction): String = when (action) {
        AutoregulationAction.DECREASE -> rpe.autoDecrease
        AutoregulationAction.INCREASE -> rpe.autoIncrease
        AutoregulationAction.ON_TARGET -> rpe.autoOnTarget
    }

    fun weightUnitShort(unit: WeightUnit): String = when (unit) {
        WeightUnit.KG -> common.kg
        WeightUnit.LB -> coaching.lbShort
    }
}

data class NavStrings(
    val tabWorkout: String,
    val titleWorkout: String,
    val tabBase: String,
    val titleBase: String,
    val tabProgress: String,
    val titleProgress: String,
    val tabTools: String,
    val titleTools: String,
    val tabSettings: String,
    val titleSettings: String,
    val noGymSelected: String,
    val barWeightShort: (String) -> String,
    val timerLabel: String
)

data class CommonStrings(
    val defaultAthleteName: String,
    val kg: String,
    val g: String,
    val kcal: String,
    val cm: String,
    val hoursShort: String,
    val litersShort: String,
    val minShort: String,
    val secShort: String,
    val repsShort: String,
    val setsShort: String,
    val exercisesShort: String,
    val save: String,
    val cancel: String,
    val close: String,
    val delete: String,
    val add: String,
    val create: String,
    val back: String,
    val done: String,
    val clear: String,
    val reset: String,
    val skip: String,
    val yes: String,
    val no: String,
    val noData: String,
    val removeContentDesc: String,
    val swapContentDesc: String,
    val upContentDesc: String,
    val downContentDesc: String,
    val favoriteContentDesc: String,
    val completedContentDesc: String
)

data class SplashStrings(
    val tagline: String
)

data class WizardStrings(
    val stepHeader: (step: Int, total: Int) -> String,
    val stepTitleGoal: String,
    val stepTitleAnthro: String,
    val stepTitleGym: String,
    val stepTitlePlan: String,
    val languageCardTitle: String,
    val languageCardSubtitle: String,
    val primaryGoalLabel: String,
    val experienceLabel: String,
    val nextToAnthro: String,
    val nameFieldLabel: String,
    val ageLabel: String,
    val ageValue: (Int) -> String,
    val heightLabel: String,
    val bodyWeightLabel: String,
    val bmiLabel: String,
    val tdeeLabel: String,
    val nextToGym: String,
    val workoutsPerWeek: String,
    val splitPrefix: (String) -> String,
    val availableEquipment: String,
    val primaryBarbell: String,
    val bar20Kg: String,
    val bar15Kg: String,
    val effortScale: String,
    val toggleNutrition: String,
    val toggleMeasurements: String,
    val generatePlanCta: String,
    val nutritionPlanHeader: String,
    val trainingDay: String,
    val restDay: String,
    val macrosHeader: String,
    val knownBenchmarksTitle: String,
    val knownBenchmarksSummary: (bench: String, squat: String) -> String,
    val bench1RmLabel: String,
    val squat1RmLabel: String,
    val deadlift1RmLabel: String,
    val suggestedProgramHeader: String,
    val customizeHint: String,
    val slotSummary: (sets: Int, repStr: String, rpe: String, restSec: Int) -> String,
    val addExerciseFromDb: (count: Int) -> String,
    val acceptPlanCta: String,
    val buildFromScratchCta: String,
    val swapModalTitle: (name: String) -> String,
    val addModalTitle: (dayTitle: String) -> String,
    val myProgramCustomName: (goalLabel: String) -> String,
    val myProgramCustomDesc: String,
    val customDayACode: String,
    val customDayATitle: String
)

data class WorkoutStrings(
    val finishTitle: String,
    val statTime: String,
    val statSets: String,
    val statTonnage: String,
    val newPrsBanner: (Int) -> String,
    val greatCta: String,
    val todayInGymHeader: (week: Int, dayCode: String) -> String,
    val exercisesSetsCount: (exCount: Int, setsCount: Int) -> String,
    val startWorkoutCta: String,
    val last7DaysHeader: String,
    val workoutsCount: (Int) -> String,
    val freeWorkoutHeader: String,
    val emptyStartTitle: String,
    val emptyStartSub: String,
    val programHeader: String,
    val planWizardBtn: String,
    val switchProgramBtn: String,
    val weekTab: (Int) -> String,
    val dayPrefix: (String) -> String,
    val startDayBtn: String,
    val moreExercises: (Int) -> String,
    val addExerciseBtn: String,
    val keypadWeightTitle: (String) -> String,
    val keypadRepsTitle: (String) -> String,
    val addToWorkoutTitle: String,
    val swapExerciseTitle: (String) -> String,
    val discardTitle: String,
    val discardMessage: String,
    val discardConfirm: String,
    val discardContinue: String,
    val perSideShort: (String) -> String,
    val colSet: String,
    val colPrev: String,
    val colKg: String,
    val colReps: String,
    val e1rmPrefix: (String) -> String,
    val addSetBtn: String,
    val telemetryLine: (min: Int, done: Int, total: Int, ton: Int) -> String,
    val discardShort: String,
    val finishWorkoutBtn: String,
    val cardioTimeLabel: String,
    val searchExerciseHint: String,
    val filterAll: String,
    val addWarmupBtn: String,
    val sessionNotesTitle: String,
    val sessionNotesHint: String,
    val exerciseNotesDialogTitle: String,
    val personalCueLabel: String,
    val personalCueHint: String,
    val sessionNoteLabel: String,
    val sessionNoteHint: String,
    val progressionTargetBadge: (weight: String, reps: Int, reason: String) -> String,
    val smartAlternativesHeader: String,
    val allExercisesHeader: String,
    val moveUpContentDesc: String,
    val moveDownContentDesc: String,
    val notesContentDesc: String
)

data class CatalogStrings(
    val programsTab: (Int) -> String,
    val catalogTab: (Int) -> String,
    val createCustomProgramBtn: String,
    val activeBadge: String,
    val weeksDaysSummary: (weeks: Int, days: Int) -> String,
    val selectProgramBtn: String,
    val builderBtn: String,
    val cloneContentDesc: String,
    val newProgramTitle: String,
    val programNameHint: String,
    val durationWeeksLabel: String,
    val splitTypeLabel: String,
    val descriptionOptionalLabel: String,
    val defaultProgramName: String,
    val builderHeader: String,
    val addDayBtn: String,
    val exercisesCountLabel: (Int) -> String,
    val deleteDayBtn: String,
    val supersetPrefix: (String) -> String,
    val templateSummary: (sets: Int, reps: String, rpe: String, restSec: Int) -> String,
    val unlinkSuperset: String,
    val linkSuperset: String,
    val addExerciseToDayBtn: String,
    val addToDayModalTitle: (String) -> String,
    val addDayDialogTitle: (Int) -> String,
    val dayCodeHint: String,
    val dayTitleHint: String,
    val defaultDayTitle: (Int) -> String,
    val setsLabel: String,
    val restSecLabel: String,
    val repsMinLabel: String,
    val repsMaxLabel: String,
    val progressionModelLabel: String,
    val noteLabel: String,
    val searchFromCount: (Int) -> String,
    val addCustomShortBtn: String,
    val filterFavorites: String,
    val filterAllMuscles: String,
    val filterAllEquipment: String,
    val secondaryMusclesLabel: (String) -> String,
    val trackingModeLabel: (String) -> String,
    val techniqueHeader: String,
    val strengthHeader: String,
    val personalRecordLabel: String,
    val manual1RmLabel: String,
    val baseCoefLabel: String,
    val e1rmProgressionTitle: String,
    val newExerciseTitle: String,
    val exerciseNameLabel: String,
    val muscleGroupLabel: String,
    val equipmentLabel: String,
    val weightStepLabel: String,
    val techniqueTipLabel: String,
    val personalNotesHeader: String,
    val personalNotesHint: String
)

data class ProgressStrings(
    val tabAnalytics: String,
    val tabTracker: String,
    val tabMeasurements: String,
    val kpiWorkoutsTitle: String,
    val kpiWorkoutsSub: String,
    val kpiTonnage7dTitle: String,
    val kpiTonnage7dSub: String,
    val kpiPrsTitle: String,
    val kpiPrsSub: String,
    val kpiBenchIndexTitle: String,
    val kpiBenchIndexSubEmpty: String,
    val volume7dTitle: String,
    val e1rmProgressionTitle: String,
    val recentTonnageTitle: String,
    val bodyWeightTrendTitle: String,
    val kcalFactVsTargetTitle: String,
    val avgMacroSplitTitle: String,
    val historyHeader: String,
    val historyEmpty: String,
    val sessionRowMeta: (date: String, min: Int, sets: Int) -> String,
    val trackerGoalLine: (kcal: Int, steps: Int) -> String,
    val trainingDayBadge: String,
    val restDayBadge: String,
    val weightKgLabel: String,
    val stepsLabel: String,
    val quickStepsBtn: (Int) -> String,
    val proteinGLabel: String,
    val fatGLabel: String,
    val carbsGLabel: String,
    val sleepHoursLabel: String,
    val waterLitersLabel: String,
    val feelingNoteLabel: String,
    val statKcalTitle: String,
    val statTrend5dTitle: String,
    val proteinFallbackSub: String,
    val statDeficitTitle: String,
    val deficitFatSub: (Int) -> String,
    val deficitMinKcalSub: String,
    val bodyCompHeader: (String) -> String,
    val navyFemaleHint: String,
    val navyMaleHint: String,
    val statBodyFatPct: String,
    val statHeightSub: (Int) -> String,
    val statLeanMass: String,
    val statFatMass: String,
    val atWeightSub: (String) -> String,
    val addMeasurementBtn: String,
    val measWaist: String,
    val measChest: String,
    val measBiceps: String,
    val measThigh: String,
    val measNeck: String,
    val measHip: String,
    val noValues: String,
    val newMeasurementTitle: String,
    val measurementLabelHint: String,
    val repeatWorkoutBtn: String,
    val editHistoryBtn: String,
    val doneEditingBtn: String,
    val deleteHistoryBtn: String,
    val deleteSessionConfirmTitle: String,
    val deleteSessionConfirmBody: String,
    val sessionNoteLabel: String,
    val sessionNotePlaceholder: String,
    val exerciseNotePlaceholder: String,
    val addSetShortBtn: String
)

data class ToolsStrings(
    val platesTab: (String) -> String,
    val rpeTab: String,
    val timersTab: String,
    val modeTargetToPlates: String,
    val modeManualLoad: String,
    val totalBarWeightLabel: String,
    val stripAllBtn: String,
    val tapPlateToAddHint: String,
    val onSideTapToRemove: String,
    val bench1RmPct: (Int) -> String,
    val squat1RmPct: (Int) -> String,
    val calcTitle: String,
    val weightKgLabel: String,
    val repsLabel: String,
    val estimatedMaxTitle: String,
    val pctOf1Rm: (String) -> String,
    val targetWorkWeightHint: String,
    val predictedWeightsTitle: String,
    val colReps: String
)

data class SettingsStrings(
    val subTabSettings: String,
    val subTabInfo: String,
    val languageSectionTitle: String,
    val languageSectionHint: String,
    val appearanceSectionTitle: String,
    val accentColorLabel: String,
    val trainingModulesTitle: String,
    val intensityScaleLabel: String,
    val weightUnitLabel: String,
    val autoStartTimer: String,
    val vibrateOnRestEnd: String,
    val timerSoundChime: String,
    val keepScreenOnWorkout: String,
    val enableReadinessCheckIn: String,
    val moduleNutritionTracker: String,
    val moduleBodyMeasurements: String,
    val athleteProfileTitle: String,
    val heightCmLabel: String,
    val baseWeightKgLabel: String,
    val gymProfilesTitle: String,
    val addShortBtn: String,
    val gymProfileSpecLine: (bar: String, step: String, maxDb: String) -> String,
    val nutritionTargetsTitle: String,
    val kcalTrainingLabel: String,
    val kcalRestLabel: String,
    val quickStepsLabel: String,
    val dataBackupTitle: String,
    val exportExcelBtn: String,
    val backupJsonBtn: String,
    val importJsonBtn: String,
    val resetAllBtn: String,
    val resetConfirmTitle: String,
    val resetConfirmBody: String,
    val resetConfirmAction: String,
    val newGymTitle: String,
    val editGymTitle: String,
    val defaultGymName: String,
    val gymNameLabel: String,
    val barKgLabel: String,
    val barStepLabel: String,
    val dumbbellStepLabel: String,
    val maxDumbbellLabel: String,
    val availablePlatesLabel: String
)

data class InfoStrings(
    val aboutTitle: String,
    val versionTag: String,
    val aboutDescription: String,
    val goalsHeader: String,
    val goalBullets: List<String>,
    val developerHeader: String,
    val developerName: String,
    val developerRole: String,
    val telegramLabel: String,
    val githubLabel: String
)

data class TimerStrings(
    val defaultRestLabel: String,
    val pauseBtn: String,
    val startBtn: String,
    val stopBtn: String,
    val preset1Min: String,
    val preset2Min: String,
    val preset5Min: String,
    val notifDoneTitle: String,
    val notifDoneBody: (label: String) -> String,
    val notifActiveText: String,
    val notifPausedText: String,
    val channelRunningName: String,
    val channelRunningDesc: String,
    val channelDoneName: String,
    val channelDoneDesc: String
)

data class ChartStrings(
    val insufficientData: String,
    val protein: String,
    val fat: String,
    val carbs: String,
    val setsSuffix: (Int) -> String
)

data class PlateStrings(
    val emptyBarShort: String,
    val emptyBar: String,
    val barOnCanvas: (kg: String, extraPlates: Int) -> String,
    val perSide: (kg: String) -> String,
    val nearestWeightWarning: (kg: String) -> String,
    val warmupTitle: String
)

data class RpeStrings(
    val chooseRir: String,
    val chooseRpe: String,
    val descriptions: Map<Float, String>,
    val autoDecrease: String,
    val autoIncrease: String,
    val autoOnTarget: String
)

data class EnumStrings(
    val muscleGroup: (MuscleGroup) -> String,
    val equipmentType: (EquipmentType) -> String,
    val weightMode: (WeightMode) -> String,
    val setType: (SetType) -> String,
    val progressionType: (ProgressionType) -> String,
    val splitType: (SplitType) -> String,
    val gender: (Gender) -> String,
    val intensityMetric: (IntensityMetric) -> String,
    val themeMode: (ThemeMode) -> String,
    val accentOption: (AccentOption) -> String,
    val trainingGoal: (TrainingGoal) -> Pair<String, String>,
    val experienceLevel: (ExperienceLevel) -> Pair<String, String>,
    val gymEquipmentAccess: (GymEquipmentAccess) -> Pair<String, String>
)

data class PlanGenStrings(
    val fullBodyA: String,
    val fullBodyB: String,
    val fullBodyC: String,
    val upperStrength: String,
    val lowerStrength: String,
    val upperVolume: String,
    val lowerVolume: String,
    val pushTitle: String,
    val pullTitle: String,
    val legsTitle: String,
    val upperAccentCode: String,
    val upperAccentTitle: String,
    val lowerAccentCode: String,
    val lowerAccentTitle: String,
    val cardioNote15MinZone2: String,
    val programNameFormat: (goal: String, split: String, daysPerWeek: Int) -> String,
    val programDescFormat: (experience: String, equipment: String, kcal: Int) -> String
)

data class ExportStrings(
    val sheetWorkouts: String,
    val sheetTracker: String,
    val sheetMeasurements: String,
    val workoutHeaders: List<String>,
    val trackerHeaders: List<String>,
    val measurementHeaders: List<String>
)

data class ToastStrings(
    val workoutStarted: String,
    val freeWorkoutStarted: String,
    val freeWorkoutTitle: String,
    val daySessionTitle: (code: String, title: String) -> String,
    val exerciseAdded: (String) -> String,
    val exerciseSwapped: (String) -> String,
    val newPr: (String) -> String,
    val workoutDiscarded: String,
    val activeProgramUpdated: String,
    val programCreated: String,
    val clonedSuffix: (String) -> String,
    val clonedForEditing: String,
    val programDeleted: String,
    val addedToDb: String,
    val exerciseDeleted: String,
    val gymSwitched: String,
    val gymSaved: String,
    val stepsAdded: (Int) -> String,
    val measurementSaved: String,
    val emptyProgramCreated: String,
    val personalPlanApplied: String,
    val jsonBackupSaved: String,
    val jsonBackupError: String,
    val excelSaved: String,
    val excelError: String,
    val fileOpenError: String,
    val backupRestored: String,
    val jsonReadError: String,
    val dataResetDone: String,
    val languageSwitched: (String) -> String,
    val warmupSetsAdded: (Int) -> String,
    val sessionDeleted: String,
    val workoutRepeated: String,
    val notesSaved: String
)

data class UpdateStrings(
    val sectionTitle: String,
    val currentVersionLabel: (String) -> String,
    val autoCheckToggle: String,
    val channelLabel: String,
    val channelName: (UpdateChannel) -> String,
    val checkNowBtn: String,
    val checkingLabel: String,
    val upToDateLabel: String,
    val availableBadge: (String) -> String,
    val downloadAndInstallBtn: String,
    val dialogTitle: String,
    val dialogSubtitle: (current: String, latest: String) -> String,
    val prereleaseBadge: String,
    val stableBadge: String,
    val changelogHeader: String,
    val noChangelogFallback: String,
    val downloadingProgress: (pct: Int?, downloadedMb: String, totalMb: String) -> String,
    val permissionNeededHint: String,
    val grantPermissionBtn: String,
    val installApkBtn: String,
    val laterBtn: String,
    val skipVersionBtn: String,
    val cancelDownloadBtn: String,
    val openGithubBtn: String,
    val errorPrefix: (String) -> String,
    val rateLimitError: String
)

data class CoachingStrings(
    val lbShort: String,
    val weightUnitName: (WeightUnit) -> String,
    val heatmapTitle: String,
    val heatmapModeRecovery: String,
    val heatmapModeVolume: String,
    val recoveryFresh: String,
    val recoveryRecovering: String,
    val recoveryFatigued: String,
    val volumeZoneLabel: (VolumeZone) -> String,
    val muscleDetailRecoveryLine: (pct: Int, hoursAgo: Int?) -> String,
    val muscleDetailVolumeLine: (sets: String, mev: Int, mavHigh: Int, mrv: Int) -> String,
    val imbalanceCardTitle: String,
    val imbalancePairLabels: (ImbalanceKind) -> Pair<String, String>,
    val imbalanceAdvice: (ImbalanceKind, ImbalanceStatus) -> String,
    val mesocycleProgressLine: (week: Int, totalWeeks: Int, doneDays: Int, totalDays: Int) -> String,
    val dayCompletedBadge: String,
    val deloadBadge: String,
    val deloadToggleLabel: String,
    val deloadToggleHint: String,
    val deloadRecommendedBanner: String,
    val deloadScheduleLabel: String,
    val deloadScheduleManual: String,
    val deloadScheduleEveryNWeeks: (Int) -> String,
    val readinessDialogTitle: String,
    val readinessSleepLabel: String,
    val readinessEnergyLabel: String,
    val readinessRecoveryLabel: String,
    val readinessTierSummary: (ReadinessTier, Int) -> String,
    val readinessStartPlannedBtn: String,
    val readinessStartLightBtn: String,
    val readinessStartDeloadBtn: String,
    val readinessSkipBtn: String,
    val readinessBadgeShort: (Int) -> String,
    val exerciseTimerTitle: String,
    val exerciseTimerModeName: (ExerciseTimerMode) -> String,
    val timerPhaseWork: String,
    val timerPhaseRest: String,
    val timerPhaseDone: String,
    val timerRoundLine: (cur: Int, total: Int) -> String,
    val timerAmrapRounds: (Int) -> String,
    val timerWorkSecLabel: String,
    val timerRestSecLabel: String,
    val timerRoundsLabel: String,
    val timerDurationSecLabel: String,
    val timerAddRoundBtn: String,
    val exerciseTimerContentDesc: String
)

data class AnalyticsStrings(
    val activityHeatmapTitle: String,
    val streakCurrentLabel: (weeks: Int) -> String,
    val streakBestLabel: (weeks: Int) -> String,
    val streakThisWeekLabel: (done: Int, target: Int) -> String,
    val heatmapRestDay: String,
    val heatmapSelectedDayLine: (date: String, count: Int, tonnage: String) -> String,
    val heatmapOpenSessionBtn: String,
    val periodCompareTitle: String,
    val periodWindow28d: String,
    val periodWindowMonth: String,
    val periodWorkoutsLabel: String,
    val periodTonnageLabel: String,
    val periodSetsLabel: String,
    val periodAvgWeightLabel: String,
    val periodTopGainsHeader: String,
    val shareWorkoutCardBtn: String,
    val shareMusclesWorked: String,
    val shareTopLifts: String,
    val shareCardError: String,
    val photosSectionTitle: String,
    val photosPrivateHint: String,
    val addPhotoBtn: String,
    val poseFront: String,
    val poseSide: String,
    val poseBack: String,
    val photosEmptyHint: String,
    val photosNeedTwoHint: String,
    val compareSliderMode: String,
    val compareSideBySideMode: String,
    val compareBeforeLabel: String,
    val compareAfterLabel: String,
    val photoSavedToast: String,
    val photoDeletedToast: String,
    val adaptiveTdeeTitle: String,
    val adaptiveTdeeNotEnoughData: (loggedDays: Int, requiredDays: Int) -> String,
    val adaptiveTdeeRealLine: (realTdee: Int, avgIntake: Int, deltaWeight: String) -> String,
    val adaptiveTdeeOnTrack: String,
    val adaptiveTdeeApplyBtn: (deltaSigned: String) -> String,
    val adaptiveTdeeAppliedToast: (trainKcal: Int, restKcal: Int) -> String,
    val mealPresetsTitle: String,
    val addMealPresetBtn: String,
    val mealPresetDialogTitle: String,
    val mealPresetNameLabel: String,
    val mealPresetNameHint: String,
    val mealPresetQuickTemplatesLabel: String,
    val mealPresetAddedToast: (name: String, kcal: Int) -> String,
    val mealPresetSavedToast: String
)

data class EcosystemStrings(
    val healthConnectTitle: String,
    val healthConnectSubtitle: String,
    val healthConnectToggle: String,
    val healthConnectStatusConnected: String,
    val healthConnectStatusAvailable: String,
    val healthConnectStatusNotInstalled: String,
    val healthConnectStatusUnsupported: String,
    val healthConnectGrantBtn: String,
    val healthConnectSyncNowBtn: String,
    val healthConnectSyncSuccess: (daysUpdated: Int) -> String,
    val healthConnectSyncEmpty: String,
    val healthConnectSyncError: String,
    val healthConnectPermissionsDenied: String,
    val autoBackupTitle: String,
    val autoBackupToggle: String,
    val autoBackupFolderNotSet: String,
    val autoBackupFolderSelected: String,
    val autoBackupChooseFolderBtn: String,
    val autoBackupRunNowBtn: String,
    val autoBackupLastRun: (dateStr: String) -> String,
    val autoBackupSuccessToast: String,
    val autoBackupErrorToast: String,
    val programShareContentDesc: String,
    val programShareChooserTitle: String,
    val programShareErrorToast: String,
    val programImportBtn: String,
    val programImportedToast: (name: String) -> String,
    val programImportErrorToast: String,
    val remindersTitle: String,
    val remindersWorkoutToggle: String,
    val remindersWorkoutDaysLabel: String,
    val remindersTimeLabel: (hour: Int, minute: Int) -> String,
    val remindersEveningToggle: String,
    val remindersChannelName: String,
    val remindersChannelDesc: String,
    val reminderWorkoutNotifTitle: String,
    val reminderWorkoutNotifBody: String,
    val reminderEveningNotifTitle: String,
    val reminderEveningNotifBody: String,
    val widgetNextWorkout: String,
    val widgetFreeWorkout: String,
    val widgetStartBtn: String,
    val widgetTodayHeader: String,
    val widgetAddWaterBtn: String,
    val widgetAddStepsBtn: String,
    val widgetKcalLabel: (kcal: Int, target: Int) -> String,
    val widgetProteinShort: (grams: Int) -> String,
    val widgetStepsShort: (steps: Int) -> String,
    val widgetWaterShort: (liters: String) -> String,
    val widgetStreakShort: (weeks: Int, done: Int, target: Int) -> String
)
