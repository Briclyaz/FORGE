package com.example.forge.ui

import android.app.Application
import android.content.Context
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.forge.BuildConfig
import com.example.forge.ForgeApp
import com.example.forge.data.backup.AutoBackupManager
import com.example.forge.data.health.HealthConnectManager
import com.example.forge.data.local.entity.BodyMeasurementEntity
import com.example.forge.data.local.entity.DailyTrackerEntity
import com.example.forge.data.local.entity.ExerciseEntity
import com.example.forge.data.local.entity.GymProfileEntity
import com.example.forge.data.local.entity.MealPresetEntity
import com.example.forge.data.local.entity.ProgramDayWithExercises
import com.example.forge.data.local.entity.ProgramEntity
import com.example.forge.data.local.entity.ProgramWithDays
import com.example.forge.data.local.entity.ProgressPhotoEntity
import com.example.forge.data.local.entity.SessionExerciseEntity
import com.example.forge.data.local.entity.SessionExerciseWithDetails
import com.example.forge.data.local.entity.SetLogEntity
import com.example.forge.data.local.entity.TemplateExerciseEntity
import com.example.forge.data.local.entity.WorkoutSessionWithDetails
import com.example.forge.data.media.ProgressPhotoStore
import com.example.forge.data.preferences.UserPreferences
import com.example.forge.data.update.GitHubUpdateManager
import com.example.forge.data.update.UpdateCheckResult
import com.example.forge.data.update.UpdateReleaseInfo
import com.example.forge.domain.export.ProgramShareEngine
import com.example.forge.domain.i18n.AppLanguage
import com.example.forge.domain.i18n.AppStrings
import com.example.forge.domain.i18n.StringsRegistry
import com.example.forge.domain.math.AdaptiveTdeeReport
import com.example.forge.domain.math.BodyMetricsEngine
import com.example.forge.domain.math.EstimatedBenchmarks
import com.example.forge.domain.math.GeneratedDayDraft
import com.example.forge.domain.math.GeneratedPlanResult
import com.example.forge.domain.math.PlanGenerationInput
import com.example.forge.domain.math.PlateSpec
import com.example.forge.domain.math.RtsRpeEngine
import com.example.forge.domain.model.AccentOption
import com.example.forge.domain.model.EquipmentType
import com.example.forge.domain.model.Gender
import com.example.forge.domain.model.IntensityMetric
import com.example.forge.domain.model.MuscleGroup
import com.example.forge.domain.model.ProgressionType
import com.example.forge.domain.model.SetType
import com.example.forge.domain.model.SplitType
import com.example.forge.domain.model.ThemeMode
import com.example.forge.domain.model.UpdateChannel
import com.example.forge.domain.model.WeightMode
import com.example.forge.domain.model.WeightUnit
import com.example.forge.domain.share.WorkoutCardRenderer
import com.example.forge.service.ExerciseTimerController
import com.example.forge.service.ExerciseTimerState
import com.example.forge.service.RestTimerController
import com.example.forge.service.RestTimerState
import com.example.forge.widget.ForgeWidgetUpdater
import com.example.forge.worker.ReminderScheduler
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import java.util.UUID

data class WorkoutFinishSummary(
    val sessionId: String,
    val title: String,
    val durationMinutes: Int,
    val completedSets: Int,
    val totalTonnageKg: Int,
    val newPrCount: Int
)

sealed interface UpdateUiState {
    data object Idle : UpdateUiState
    data object Checking : UpdateUiState
    data object UpToDate : UpdateUiState
    data class Available(val release: UpdateReleaseInfo, val showPrompt: Boolean) : UpdateUiState
    data class Downloading(
        val release: UpdateReleaseInfo,
        val progress: Float?,
        val downloadedBytes: Long,
        val totalBytes: Long
    ) : UpdateUiState
    data class ReadyToInstall(
        val release: UpdateReleaseInfo,
        val apkFile: File,
        val needsPermission: Boolean
    ) : UpdateUiState
    data class Error(val message: String, val isRateLimit: Boolean = false) : UpdateUiState
}

class AppViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as ForgeApp
    val repo = app.repository
    private val json = Json

    val preferences: StateFlow<UserPreferences> = repo.prefs.preferencesFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, UserPreferences())

    val gymProfiles: StateFlow<List<GymProfileEntity>> = repo.gymProfiles
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val activeGymProfile: StateFlow<GymProfileEntity?> = repo.activeGymProfile
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val exercises: StateFlow<List<ExerciseEntity>> = repo.exercises
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val programs: StateFlow<List<ProgramWithDays>> = repo.programs
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val activeProgram: StateFlow<ProgramWithDays?> = repo.activeProgram
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val activeSession: StateFlow<WorkoutSessionWithDetails?> = repo.activeSession
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val completedSessions: StateFlow<List<WorkoutSessionWithDetails>> = repo.completedSessions
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val trackerDays: StateFlow<List<DailyTrackerEntity>> = repo.trackerDays
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val bodyMeasurements: StateFlow<List<BodyMeasurementEntity>> = repo.bodyMeasurements
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val progressPhotos: StateFlow<List<ProgressPhotoEntity>> = repo.progressPhotos
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val mealPresets: StateFlow<List<MealPresetEntity>> = repo.mealPresets
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val restTimer: StateFlow<RestTimerState> = RestTimerController.state
    val exerciseTimer: StateFlow<ExerciseTimerState> = ExerciseTimerController.state

    private var lastFinishedSession: WorkoutSessionWithDetails? = null

    private val _previousSetsCache = MutableStateFlow<Map<String, List<SetLogEntity>>>(emptyMap())
    val previousSetsCache: StateFlow<Map<String, List<SetLogEntity>>> = _previousSetsCache.asStateFlow()

    private val _sessionPrCount = MutableStateFlow(0)
    private val _toastEvents = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val toastEvents = _toastEvents.asSharedFlow()

    private val _finishSummary = MutableStateFlow<WorkoutFinishSummary?>(null)
    val finishSummary: StateFlow<WorkoutFinishSummary?> = _finishSummary.asStateFlow()

    private val _showPlanWizard = MutableStateFlow(false)
    val showPlanWizard: StateFlow<Boolean> = _showPlanWizard.asStateFlow()

    private val _updateState = MutableStateFlow<UpdateUiState>(UpdateUiState.Idle)
    val updateState: StateFlow<UpdateUiState> = _updateState.asStateFlow()

    private var startupCheckCompleted = false
    private var startupCheckJob: Job? = null
    private var updateJob: Job? = null

    fun openPlanWizard() { _showPlanWizard.value = true }
    fun closePlanWizard() { _showPlanWizard.value = false }

    init {
        viewModelScope.launch {
            repo.ensureSeeded()
        }
        viewModelScope.launch {
            preferences.collect { p ->
                RestTimerController.configureFeedback(p.soundEnabled, p.hapticsEnabled, p.language)
                ExerciseTimerController.configureFeedback(p.soundEnabled, p.hapticsEnabled)
            }
        }
        launchStartupUpdateCheck()
        viewModelScope.launch {
            val initialPrefs = repo.prefs.preferencesFlow.first()
            if (initialPrefs.healthConnectEnabled) {
                syncHealthConnectNow(silent = true)
            }
        }
        viewModelScope.launch {
            combine(activeSession, completedSessions) { active, _ ->
                active?.exercises?.map { it.exercise.id }.orEmpty()
            }.collect { ids ->
                if (ids.isNotEmpty()) {
                    val map = mutableMapOf<String, List<SetLogEntity>>()
                    for (id in ids) {
                        map[id] = repo.getPreviousWorkingSets(id)
                    }
                    _previousSetsCache.value = map
                }
            }
        }
    }

    private fun s(): AppStrings = StringsRegistry.get(preferences.value.language)

    fun emitToast(msg: String) {
        _toastEvents.tryEmit(msg)
    }

    fun dismissFinishSummary() {
        _finishSummary.value = null
    }

    // ==================== REST TIMER ====================

    fun toggleTimerPanel(force: Boolean? = null) = RestTimerController.togglePanel(force)
    fun startRestTimer(context: Context, seconds: Int, label: String = s().timer.defaultRestLabel) =
        RestTimerController.start(context, seconds, label)
    fun toggleTimerRun(context: Context) = RestTimerController.toggleRun(context)
    fun adjustTimer(context: Context, delta: Int) = RestTimerController.adjust(context, delta)
    fun resetTimer(context: Context) = RestTimerController.reset(context)

    // ==================== WORKOUT LIVE SESSION ====================

    fun startDayWorkout(
        day: ProgramDayWithExercises,
        isDeload: Boolean = false,
        readinessScore: Int? = null,
        weightMultiplier: Float = 1.0f,
        rpeDelta: Float = 0f
    ) {
        viewModelScope.launch {
            val strings = s()
            _sessionPrCount.value = 0
            val code = strings.dayCodeDisplay(day.day.code)
            val dayTitle = strings.programDayTitle(day.day)
            val title = strings.toast.daySessionTitle(code, dayTitle)
            repo.startSessionFromProgramDay(
                programDayId = day.day.id,
                title = title,
                templates = day.exercises.map { it.template },
                gymProfile = activeGymProfile.value,
                isDeload = isDeload,
                readinessScore = readinessScore,
                weightMultiplier = weightMultiplier,
                rpeDelta = rpeDelta
            )
            emitToast(strings.toast.workoutStarted)
        }
    }

    fun startEmptyWorkout(
        isDeload: Boolean = false,
        readinessScore: Int? = null
    ) {
        viewModelScope.launch {
            val strings = s()
            _sessionPrCount.value = 0
            repo.startEmptySession(
                title = strings.toast.freeWorkoutTitle,
                gymProfileId = activeGymProfile.value?.id,
                isDeload = isDeload,
                readinessScore = readinessScore
            )
            emitToast(strings.toast.freeWorkoutStarted)
        }
    }

    fun addExerciseToActiveSession(exercise: ExerciseEntity) {
        val sess = activeSession.value ?: return
        viewModelScope.launch {
            val strings = s()
            val nextIdx = (sess.exercises.maxOfOrNull { it.sessionExercise.orderIndex } ?: -1) + 1
            repo.addExerciseToSession(
                sessionId = sess.session.id,
                exercise = exercise,
                orderIndex = nextIdx,
                gymProfile = activeGymProfile.value,
                language = preferences.value.language
            )
            emitToast(strings.toast.exerciseAdded(strings.exerciseName(exercise)))
        }
    }

    fun swapExerciseInActiveSession(sessionExercise: SessionExerciseEntity, newExercise: ExerciseEntity) {
        viewModelScope.launch {
            val strings = s()
            repo.swapSessionExercise(sessionExercise, newExercise, activeGymProfile.value)
            emitToast(strings.toast.exerciseSwapped(strings.exerciseName(newExercise)))
        }
    }

    fun updateSet(
        context: Context,
        sessionExercise: SessionExerciseEntity,
        exercise: ExerciseEntity,
        updatedSet: SetLogEntity,
        justCompleted: Boolean
    ) {
        viewModelScope.launch {
            val strings = s()
            val exTitle = strings.exerciseName(exercise)
            val isPr = repo.upsertSetAndCheckPR(updatedSet, exercise.id)
            if (isPr) {
                _sessionPrCount.value += 1
                emitToast(strings.toast.newPr(exTitle))
            }
            if (justCompleted && preferences.value.autoStartRestTimer && sessionExercise.restSeconds > 0) {
                startRestTimer(context, sessionExercise.restSeconds, exTitle)
            }
        }
    }

    fun addSet(sessionExerciseId: String, templateSet: SetLogEntity?, nextIndex: Int) {
        viewModelScope.launch {
            repo.addSetToSessionExercise(sessionExerciseId, templateSet, nextIndex)
        }
    }

    fun deleteSet(setId: String) {
        viewModelScope.launch {
            repo.deleteSet(setId)
        }
    }

    fun deleteSessionExercise(sessionExerciseId: String) {
        viewModelScope.launch {
            repo.deleteSessionExercise(sessionExerciseId)
        }
    }

    fun moveSessionExercise(fromIndex: Int, delta: Int) {
        val sess = activeSession.value ?: return
        viewModelScope.launch {
            repo.moveSessionExercise(sess, fromIndex, delta)
        }
    }

    fun addWarmupSets(item: SessionExerciseWithDetails) {
        viewModelScope.launch {
            val count = repo.addWarmupSetsToSessionExercise(item, activeGymProfile.value)
            if (count > 0) {
                emitToast(s().toast.warmupSetsAdded(count))
            }
        }
    }

    fun updateSessionNotes(sessionId: String, notes: String, showToast: Boolean = false) {
        viewModelScope.launch {
            repo.updateSessionNotes(sessionId, notes)
            if (showToast) emitToast(s().toast.notesSaved)
        }
    }

    fun updateSessionExerciseNotes(sessionExerciseId: String, notes: String) {
        viewModelScope.launch {
            repo.updateSessionExerciseNotes(sessionExerciseId, notes)
        }
    }

    fun updateExercisePersonalNotes(exerciseId: String, notes: String) {
        viewModelScope.launch {
            repo.updateExercisePersonalNotes(exerciseId, notes)
        }
    }

    fun updateHistorySet(setLog: SetLogEntity, exerciseId: String) {
        viewModelScope.launch {
            repo.updateCompletedSessionSet(setLog, exerciseId)
        }
    }

    fun addHistorySet(sessionExerciseId: String, exerciseId: String, templateSet: SetLogEntity?, nextIndex: Int) {
        viewModelScope.launch {
            val newSet = SetLogEntity(
                id = UUID.randomUUID().toString(),
                sessionExerciseId = sessionExerciseId,
                setIndex = nextIndex,
                setType = SetType.WORKING,
                weightKg = templateSet?.weightKg ?: 0f,
                reps = templateSet?.reps ?: 10,
                rpe = templateSet?.rpe,
                isCompleted = true,
                completedAt = System.currentTimeMillis()
            )
            repo.updateCompletedSessionSet(newSet, exerciseId)
        }
    }

    fun deleteHistorySet(setId: String, exerciseId: String) {
        viewModelScope.launch {
            repo.deleteCompletedSessionSet(setId, exerciseId)
        }
    }

    fun deleteCompletedSession(session: WorkoutSessionWithDetails) {
        viewModelScope.launch {
            repo.deleteCompletedSession(session)
            emitToast(s().toast.sessionDeleted)
        }
    }

    fun repeatCompletedWorkout(source: WorkoutSessionWithDetails) {
        viewModelScope.launch {
            _sessionPrCount.value = 0
            repo.repeatCompletedSession(source, activeGymProfile.value)
            emitToast(s().toast.workoutRepeated)
        }
    }

    fun finishActiveWorkout() {
        val sess = activeSession.value ?: return
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val durationMin = (((now - sess.session.startedAt) / 60000L).toInt()).coerceAtLeast(1)
            var completedSets = 0
            var tonnage = 0f
            for (exItem in sess.exercises) {
                val mult = exItem.exercise.unilateralMultiplier
                for (st in exItem.sets) {
                    if (st.isCompleted) {
                        completedSets++
                        if (exItem.exercise.weightMode != WeightMode.CARDIO && st.setType != SetType.WARMUP) {
                            tonnage += st.weightKg * st.reps * mult
                        }
                    }
                }
            }
            repo.completeSession(sess.session.id)
            val finishedSnapshot = sess.copy(
                session = sess.session.copy(isCompleted = true, finishedAt = now)
            )
            lastFinishedSession = finishedSnapshot
            _finishSummary.value = WorkoutFinishSummary(
                sessionId = sess.session.id,
                title = sess.session.title,
                durationMinutes = durationMin,
                completedSets = completedSets,
                totalTonnageKg = tonnage.toInt(),
                newPrCount = _sessionPrCount.value
            )
            _sessionPrCount.value = 0
            ForgeWidgetUpdater.refreshAll(app)
            if (preferences.value.healthConnectEnabled) {
                HealthConnectManager.writeWorkoutSession(app, finishedSnapshot)
            }
        }
    }

    fun shareWorkoutCard(context: Context, sessionId: String, newPrCount: Int = 0) {
        val session = completedSessions.value.find { it.session.id == sessionId }
            ?: lastFinishedSession?.takeIf { it.session.id == sessionId }
            ?: return
        viewModelScope.launch {
            val strings = s()
            val prefsNow = preferences.value
            val ok = withContext(Dispatchers.IO) {
                WorkoutCardRenderer.renderAndShare(
                    context = context,
                    session = session,
                    strings = strings,
                    accent = prefsNow.accentOption,
                    weightUnit = prefsNow.weightUnit,
                    newPrCount = newPrCount
                )
            }
            if (!ok) {
                emitToast(strings.analytics.shareCardError)
            }
        }
    }

    fun discardActiveWorkout() {
        val sess = activeSession.value ?: return
        viewModelScope.launch {
            repo.discardSession(sess.session.id)
            emitToast(s().toast.workoutDiscarded)
        }
    }

    // ==================== PROGRAMS & BUILDER ====================

    fun setActiveProgram(programId: String) {
        viewModelScope.launch {
            repo.setActiveProgram(programId)
            ForgeWidgetUpdater.refreshAll(app)
            emitToast(s().toast.activeProgramUpdated)
        }
    }

    fun createProgram(name: String, splitType: SplitType, weeksCount: Int, description: String) {
        viewModelScope.launch {
            val strings = s()
            val progId = UUID.randomUUID().toString()
            repo.saveProgram(
                ProgramEntity(
                    id = progId,
                    name = name.ifBlank { strings.catalog.defaultProgramName },
                    description = description,
                    weeksCount = weeksCount.coerceIn(1, 16),
                    splitType = splitType,
                    isActive = true,
                    isBuiltIn = false
                )
            )
            repo.setActiveProgram(progId)
            repo.addProgramDay(progId, 1, 1, strings.wizard.customDayACode, strings.wizard.customDayATitle)
            emitToast(strings.toast.programCreated)
        }
    }

    fun cloneProgram(source: ProgramWithDays) {
        viewModelScope.launch {
            val strings = s()
            val srcName = strings.programName(source.program)
            val newId = repo.cloneProgram(source, strings.toast.clonedSuffix(srcName))
            repo.setActiveProgram(newId)
            emitToast(strings.toast.clonedForEditing)
        }
    }

    fun deleteProgram(programId: String) {
        viewModelScope.launch {
            repo.deleteProgram(programId)
            emitToast(s().toast.programDeleted)
        }
    }

    fun addProgramDay(programId: String, weekNumber: Int, existingDaysInWeek: Int, code: String, title: String) {
        viewModelScope.launch {
            val strings = s()
            repo.addProgramDay(
                programId = programId,
                weekNumber = weekNumber,
                dayOrder = existingDaysInWeek + 1,
                code = code.ifBlank { "${existingDaysInWeek + 1}" },
                title = title.ifBlank { strings.catalog.defaultDayTitle(existingDaysInWeek + 1) }
            )
        }
    }

    fun deleteProgramDay(dayId: String) {
        viewModelScope.launch {
            repo.deleteProgramDay(dayId)
        }
    }

    fun addExerciseToProgramDay(
        day: ProgramDayWithExercises,
        exercise: ExerciseEntity,
        sets: Int = 3,
        repMin: Int = 8,
        repMax: Int = 12,
        targetRpe: Float? = 8.0f,
        restSec: Int = 90,
        blockLabel: String = s().enums.muscleGroup(exercise.primaryMuscle).uppercase(),
        supersetGroupId: String? = null,
        progressionType: ProgressionType = ProgressionType.DOUBLE_PROGRESSION
    ) {
        viewModelScope.launch {
            val nextIdx = (day.exercises.maxOfOrNull { it.template.orderIndex } ?: -1) + 1
            repo.saveTemplateExercise(
                TemplateExerciseEntity(
                    id = UUID.randomUUID().toString(),
                    programDayId = day.day.id,
                    exerciseId = exercise.id,
                    orderIndex = nextIdx,
                    supersetGroupId = supersetGroupId,
                    blockLabel = blockLabel,
                    targetSets = sets,
                    repMin = repMin,
                    repMax = repMax,
                    targetRpe = targetRpe,
                    restSeconds = restSec,
                    progressionType = progressionType
                )
            )
        }
    }

    fun updateTemplateExercise(item: TemplateExerciseEntity) {
        viewModelScope.launch {
            repo.saveTemplateExercise(item)
        }
    }

    fun moveTemplateExercise(day: ProgramDayWithExercises, fromIndex: Int, delta: Int) {
        val sorted = day.exercises.sortedBy { it.template.orderIndex }.map { it.template }.toMutableList()
        val toIndex = fromIndex + delta
        if (fromIndex !in sorted.indices || toIndex !in sorted.indices) return
        val item = sorted.removeAt(fromIndex)
        sorted.add(toIndex, item)
        val reindexed = sorted.mapIndexed { idx, t -> t.copy(orderIndex = idx) }
        viewModelScope.launch {
            repo.saveTemplateExercises(reindexed)
        }
    }

    fun deleteTemplateExercise(templateId: String) {
        viewModelScope.launch {
            repo.deleteTemplateExercise(templateId)
        }
    }

    // ==================== EXERCISE CATALOG ====================

    fun toggleExerciseFavorite(id: String) {
        viewModelScope.launch { repo.toggleExerciseFavorite(id) }
    }

    fun updateManual1RM(id: String, value: Float?) {
        viewModelScope.launch { repo.updateManual1RM(id, value) }
    }

    fun updateBaseCoef(id: String, coef: Float) {
        viewModelScope.launch { repo.updateBaseCoef(id, coef) }
    }

    fun createCustomExercise(
        name: String,
        muscle: MuscleGroup,
        equipment: EquipmentType,
        weightMode: WeightMode,
        stepKg: Float,
        instructions: String
    ) {
        viewModelScope.launch {
            val cleanName = name.trim()
            repo.saveCustomExercise(
                ExerciseEntity(
                    id = "custom_${UUID.randomUUID()}",
                    nameRu = cleanName,
                    nameEn = cleanName,
                    primaryMuscle = muscle,
                    equipment = equipment,
                    weightMode = weightMode,
                    defaultStepKg = stepKg,
                    unilateralMultiplier = if (weightMode == WeightMode.DUMBBELL_PER_HAND) 2 else 1,
                    instructionsRu = instructions.trim(),
                    isCustom = true,
                    isFavorite = true
                )
            )
            emitToast(s().toast.addedToDb)
        }
    }

    fun deleteCustomExercise(id: String) {
        viewModelScope.launch {
            repo.deleteCustomExercise(id)
            emitToast(s().toast.exerciseDeleted)
        }
    }

    // ==================== GYM PROFILES ====================

    fun setActiveGymProfile(id: String) {
        viewModelScope.launch {
            repo.setActiveGymProfile(id)
            emitToast(s().toast.gymSwitched)
        }
    }

    fun saveGymProfile(
        id: String?,
        name: String,
        barbellWeightKg: Float,
        barbellStepKg: Float,
        dumbbellStepKg: Float,
        maxDumbbellKg: Float,
        plates: List<PlateSpec>
    ) {
        viewModelScope.launch {
            val strings = s()
            val existing = id?.let { targetId -> gymProfiles.value.find { it.id == targetId } }
            val profileId = id ?: "gym_${UUID.randomUUID()}"
            val shouldBeActive = existing?.isActive ?: true
            repo.saveGymProfile(
                GymProfileEntity(
                    id = profileId,
                    name = name.ifBlank { strings.settings.defaultGymName },
                    barbellWeightKg = barbellWeightKg,
                    barbellStepKg = barbellStepKg,
                    dumbbellStepKg = dumbbellStepKg,
                    maxDumbbellKg = maxDumbbellKg,
                    platesJson = json.encodeToString(plates),
                    isActive = shouldBeActive
                )
            )
            if (existing == null) {
                repo.setActiveGymProfile(profileId)
            }
            emitToast(strings.toast.gymSaved)
        }
    }

    fun deleteGymProfile(id: String) {
        viewModelScope.launch {
            if (gymProfiles.value.size > 1) {
                repo.deleteGymProfile(id)
            }
        }
    }

    // ==================== TRACKER & MEASUREMENTS ====================

    fun saveTrackerDay(day: DailyTrackerEntity) {
        viewModelScope.launch {
            repo.saveTrackerDay(day)
            ForgeWidgetUpdater.refreshAll(app)
        }
    }

    fun addQuickSteps(epochDay: Long, existing: DailyTrackerEntity?, deltaSteps: Int) {
        val current = existing ?: DailyTrackerEntity(epochDay = epochDay)
        val updated = current.copy(steps = (current.steps ?: 0) + deltaSteps)
        viewModelScope.launch {
            repo.saveTrackerDay(updated)
            ForgeWidgetUpdater.refreshAll(app)
            emitToast(s().toast.stepsAdded(deltaSteps))
        }
    }

    fun saveMeasurement(item: BodyMeasurementEntity) {
        viewModelScope.launch {
            repo.saveBodyMeasurement(item)
            emitToast(s().toast.measurementSaved)
        }
    }

    fun deleteMeasurement(id: String) {
        viewModelScope.launch { repo.deleteBodyMeasurement(id) }
    }

    fun importProgressPhoto(
        sourceUri: Uri,
        poseTag: String,
        epochDay: Long,
        linkedWeightKg: Float?,
        linkedBodyFatPct: Float?,
        note: String = ""
    ) {
        viewModelScope.launch {
            val photoId = UUID.randomUUID().toString()
            val relPath = ProgressPhotoStore.importFromUri(app, sourceUri, photoId)
            if (relPath != null) {
                repo.saveProgressPhoto(
                    ProgressPhotoEntity(
                        id = photoId,
                        epochDay = epochDay,
                        poseTag = poseTag,
                        relativePath = relPath,
                        note = note.trim(),
                        linkedWeightKg = linkedWeightKg,
                        linkedBodyFatPct = linkedBodyFatPct
                    )
                )
                emitToast(s().analytics.photoSavedToast)
            }
        }
    }

    fun deleteProgressPhoto(photo: ProgressPhotoEntity) {
        viewModelScope.launch {
            repo.deleteProgressPhoto(photo)
            emitToast(s().analytics.photoDeletedToast)
        }
    }

    fun saveMealPreset(name: String, proteinG: Int, fatG: Int, carbsG: Int) {
        val cleanName = name.trim()
        if (cleanName.isBlank()) return
        viewModelScope.launch {
            repo.saveMealPreset(
                MealPresetEntity(
                    id = UUID.randomUUID().toString(),
                    name = cleanName,
                    proteinG = proteinG.coerceAtLeast(0),
                    fatG = fatG.coerceAtLeast(0),
                    carbsG = carbsG.coerceAtLeast(0)
                )
            )
            emitToast(s().analytics.mealPresetSavedToast)
        }
    }

    fun deleteMealPreset(id: String) {
        viewModelScope.launch { repo.deleteMealPreset(id) }
    }

    fun applyMealPresetToDay(epochDay: Long, existing: DailyTrackerEntity?, preset: MealPresetEntity) {
        viewModelScope.launch {
            repo.applyMealPresetToDay(epochDay, existing, preset)
            ForgeWidgetUpdater.refreshAll(app)
            val kcal = BodyMetricsEngine.calcKcal(preset.proteinG, preset.fatG, preset.carbsG)
            emitToast(s().analytics.mealPresetAddedToast(preset.name, kcal))
        }
    }

    fun applyAdaptiveTdee(report: AdaptiveTdeeReport) {
        if (!report.hasEnoughData || report.suggestedDeltaKcal == 0) return
        viewModelScope.launch {
            val delta = report.suggestedDeltaKcal
            repo.prefs.update {
                it.copy(
                    trainTargetKcal = report.recommendedTrainKcal,
                    restTargetKcal = report.recommendedRestKcal,
                    trainBaseTdee = (it.trainBaseTdee + delta).coerceIn(1200, 5500),
                    restBaseTdee = (it.restBaseTdee + delta).coerceIn(1200, 5500)
                )
            }
            emitToast(s().analytics.adaptiveTdeeAppliedToast(report.recommendedTrainKcal, report.recommendedRestKcal))
        }
    }

    // ==================== SETTINGS & ONBOARDING ====================

    fun updatePreferences(transform: (UserPreferences) -> UserPreferences) {
        viewModelScope.launch { repo.prefs.update(transform) }
    }

    fun setLanguage(language: AppLanguage, showToast: Boolean = true) {
        viewModelScope.launch {
            repo.prefs.update { it.copy(language = language) }
            ForgeWidgetUpdater.refreshAll(app)
            if (showToast) {
                emitToast(StringsRegistry.get(language).toast.languageSwitched(language.nativeName))
            }
        }
    }

    fun skipInitialWizard() {
        viewModelScope.launch {
            repo.prefs.update { it.copy(onboardingCompleted = true) }
            _showPlanWizard.value = false
        }
    }

    fun applyGeneratedPlan(
        userName: String,
        input: PlanGenerationInput,
        plan: GeneratedPlanResult,
        customDays: List<GeneratedDayDraft>,
        benchmarks: EstimatedBenchmarks,
        barbellWeightKg: Float,
        intensityMetric: IntensityMetric,
        enableNutrition: Boolean,
        enableMeasurements: Boolean,
        startEmptyCustom: Boolean
    ) {
        viewModelScope.launch {
            val strings = s()
            repo.prefs.update {
                it.copy(
                    onboardingCompleted = true,
                    userName = userName.ifBlank { strings.common.defaultAthleteName },
                    gender = input.gender,
                    heightCm = input.heightCm,
                    startWeightKg = input.weightKg,
                    age = input.age,
                    intensityMetric = intensityMetric,
                    enableNutritionTracker = enableNutrition,
                    enableBodyMeasurements = enableMeasurements,
                    trainTargetKcal = plan.nutrition.trainKcal,
                    trainTargetP = plan.nutrition.proteinG,
                    trainTargetF = plan.nutrition.fatG,
                    trainTargetSteps = plan.nutrition.trainSteps,
                    trainBaseTdee = plan.nutrition.trainBaseTdee,
                    restTargetKcal = plan.nutrition.restKcal,
                    restTargetP = plan.nutrition.proteinG,
                    restTargetF = plan.nutrition.fatG,
                    restTargetSteps = plan.nutrition.restSteps,
                    restBaseTdee = plan.nutrition.restBaseTdee
                )
            }

            val targetGymId = if (barbellWeightKg <= 16f) "gym_15kg" else "gym_olympic"
            repo.setActiveGymProfile(targetGymId)

            repo.updateManual1RM("bench", benchmarks.bench1RM)
            repo.updateManual1RM("squat", benchmarks.squat1RM)
            repo.updateManual1RM("deadlift", benchmarks.deadlift1RM)

            if (startEmptyCustom) {
                val (goalTitle, _) = strings.enums.trainingGoal(input.goal)
                val progId = UUID.randomUUID().toString()
                repo.saveProgram(
                    ProgramEntity(
                        id = progId,
                        name = strings.wizard.myProgramCustomName(goalTitle),
                        description = strings.wizard.myProgramCustomDesc,
                        weeksCount = 1,
                        splitType = SplitType.CUSTOM,
                        isActive = true,
                        isBuiltIn = false
                    )
                )
                repo.setActiveProgram(progId)
                repo.addProgramDay(
                    progId,
                    1,
                    1,
                    strings.wizard.customDayACode,
                    strings.wizard.customDayATitle
                )
                emitToast(strings.toast.emptyProgramCreated)
            } else {
                repo.createProgramFromDrafts(
                    name = plan.programName,
                    description = plan.description,
                    splitType = plan.splitType,
                    weeksCount = plan.weeksCount,
                    daysDraft = customDays
                )
                emitToast(strings.toast.personalPlanApplied)
            }
            _showPlanWizard.value = false
        }
    }

    fun setThemeMode(mode: ThemeMode) = updatePreferences { it.copy(themeMode = mode) }
    fun setAccent(accent: AccentOption) {
        viewModelScope.launch {
            repo.prefs.update { it.copy(accentOption = accent) }
            ForgeWidgetUpdater.refreshAll(app)
        }
    }
    fun setWeightUnit(unit: WeightUnit) = updatePreferences { it.copy(weightUnit = unit) }

    // ==================== ECOSYSTEM (HEALTH CONNECT, SAF AUTO-BACKUP, PROGRAM SHARE, REMINDERS) ====================

    fun shareProgram(context: Context, program: ProgramWithDays) {
        viewModelScope.launch {
            val strings = s()
            val exById = exercises.value.associateBy { it.id }
            val ok = withContext(Dispatchers.IO) {
                ProgramShareEngine.shareProgramFile(
                    context = context,
                    programWithDays = program,
                    allExercisesById = exById,
                    chooserTitle = strings.ecosystem.programShareChooserTitle
                )
            }
            if (!ok) emitToast(strings.ecosystem.programShareErrorToast)
        }
    }

    fun importProgramJson(rawJson: String) {
        viewModelScope.launch {
            val strings = s()
            runCatching { repo.importSharedProgram(rawJson) }
                .onSuccess { importedName ->
                    emitToast(strings.ecosystem.programImportedToast(importedName))
                }
                .onFailure {
                    emitToast(strings.ecosystem.programImportErrorToast)
                }
        }
    }

    fun setHealthConnectEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repo.prefs.update { it.copy(healthConnectEnabled = enabled) }
            if (enabled) {
                syncHealthConnectNow(silent = false)
            }
        }
    }

    fun syncHealthConnectNow(silent: Boolean = false) {
        viewModelScope.launch {
            val strings = s()
            val res = HealthConnectManager.syncRecentDaysToTracker(app, repo)
            if (res.daysUpdated > 0) {
                ForgeWidgetUpdater.refreshAll(app)
            }
            if (!silent) {
                val msg = when {
                    !res.success -> strings.ecosystem.healthConnectSyncError
                    res.daysUpdated > 0 -> strings.ecosystem.healthConnectSyncSuccess(res.daysUpdated)
                    else -> strings.ecosystem.healthConnectSyncEmpty
                }
                emitToast(msg)
            }
        }
    }

    fun onAutoBackupFolderSelected(treeUri: Uri) {
        viewModelScope.launch {
            AutoBackupManager.persistTreePermission(app, treeUri)
            val uriStr = treeUri.toString()
            repo.prefs.update {
                it.copy(autoBackupTreeUri = uriStr, autoBackupEnabled = true)
            }
            AutoBackupManager.syncSchedule(app, enabled = true, treeUriString = uriStr)
            val ok = AutoBackupManager.performBackupToTree(app, repo, uriStr)
            emitToast(if (ok) s().ecosystem.autoBackupSuccessToast else s().ecosystem.autoBackupErrorToast)
        }
    }

    fun setAutoBackupEnabled(enabled: Boolean) {
        viewModelScope.launch {
            val uriStr = preferences.value.autoBackupTreeUri
            val actualEnabled = enabled && uriStr.isNotBlank()
            repo.prefs.update { it.copy(autoBackupEnabled = actualEnabled) }
            AutoBackupManager.syncSchedule(app, actualEnabled, uriStr)
        }
    }

    fun runAutoBackupNow() {
        viewModelScope.launch {
            val uriStr = preferences.value.autoBackupTreeUri
            val ok = AutoBackupManager.performBackupToTree(app, repo, uriStr)
            emitToast(if (ok) s().ecosystem.autoBackupSuccessToast else s().ecosystem.autoBackupErrorToast)
        }
    }

    fun updateReminderSettings(transform: (UserPreferences) -> UserPreferences) {
        viewModelScope.launch {
            repo.prefs.update(transform)
            val updated = repo.prefs.preferencesFlow.first()
            ReminderScheduler.sync(app, updated)
        }
    }

    fun updateProgramDeloadEveryWeeks(programId: String, weeks: Int) {
        viewModelScope.launch {
            repo.updateProgramDeloadEveryWeeks(programId, weeks.coerceIn(0, 12))
        }
    }

    suspend fun exportJsonString(): String = repo.createBackupJson()

    suspend fun exportXlsxBytes(): ByteArray = repo.createXlsxExportBytes(
        language = preferences.value.language,
        weightUnit = preferences.value.weightUnit
    )

    fun importJsonString(raw: String) {
        viewModelScope.launch {
            val strings = s()
            runCatching { repo.restoreFromBackupJson(raw) }
                .onSuccess { emitToast(strings.toast.backupRestored) }
                .onFailure { emitToast(strings.toast.jsonReadError) }
        }
    }

    fun resetAllData() {
        viewModelScope.launch {
            repo.resetAllData()
            emitToast(s().toast.dataResetDone)
        }
    }

    fun resolveBarbellWeight(ex: ExerciseEntity): Float =
        repo.resolveEffectiveBarbellKg(ex, activeGymProfile.value)

    fun resolveStep(ex: ExerciseEntity): Float =
        repo.resolveEffectiveStepKg(ex, activeGymProfile.value)

    fun parseActivePlates(): List<PlateSpec> = repo.parsePlates(activeGymProfile.value)

    fun getEffective1RM(ex: ExerciseEntity): Float? {
        ex.personalBest1RM?.let { return it }
        ex.manual1RM?.let { return it }
        val baseId = ex.baseExerciseId ?: return null
        val baseEx = exercises.value.find { it.id == baseId } ?: return null
        val base1RM = baseEx.personalBest1RM ?: baseEx.manual1RM ?: return null
        return ((base1RM * ex.baseCoef) * 10f).toInt() / 10f
    }

    // ==================== GITHUB APK UPDATES ====================

    private fun launchStartupUpdateCheck() {
        if (startupCheckCompleted || startupCheckJob?.isActive == true) return
        startupCheckJob = viewModelScope.launch {
            val initialPrefs = repo.prefs.preferencesFlow.first()
            if (!initialPrefs.autoCheckUpdates) {
                startupCheckCompleted = true
                return@launch
            }
            val succeeded = performUpdateCheck(
                channel = initialPrefs.updateChannel,
                skippedTag = initialPrefs.skippedUpdateTag,
                manual = false
            )
            if (succeeded) {
                startupCheckCompleted = true
                return@launch
            }
            // Retry once if cold-start network/DNS was still waking up
            delay(3_000L)
            val retryPrefs = preferences.value
            if (retryPrefs.autoCheckUpdates && _updateState.value is UpdateUiState.Idle) {
                val retryOk = performUpdateCheck(
                    channel = retryPrefs.updateChannel,
                    skippedTag = retryPrefs.skippedUpdateTag,
                    manual = false
                )
                if (retryOk) {
                    startupCheckCompleted = true
                }
            }
        }
    }

    fun checkForUpdates(manual: Boolean = true) {
        val current = _updateState.value
        if (current is UpdateUiState.Checking || current is UpdateUiState.Downloading) return
        viewModelScope.launch {
            val prefsNow = preferences.value
            val ok = performUpdateCheck(
                channel = prefsNow.updateChannel,
                skippedTag = if (manual) "" else prefsNow.skippedUpdateTag,
                manual = manual
            )
            if (ok) startupCheckCompleted = true
        }
    }

    private suspend fun performUpdateCheck(
        channel: UpdateChannel,
        skippedTag: String,
        manual: Boolean
    ): Boolean {
        if (manual) {
            _updateState.value = UpdateUiState.Checking
        }
        return when (val result = GitHubUpdateManager.checkForUpdate(channel, BuildConfig.VERSION_NAME)) {
            is UpdateCheckResult.UpdateAvailable -> {
                val release = result.release
                if (!manual && skippedTag.isNotBlank() && release.tagName.equals(skippedTag, ignoreCase = true)) {
                    _updateState.value = UpdateUiState.Idle
                } else {
                    _updateState.value = UpdateUiState.Available(release = release, showPrompt = true)
                }
                true
            }
            is UpdateCheckResult.UpToDate -> {
                _updateState.value = if (manual) UpdateUiState.UpToDate else UpdateUiState.Idle
                if (manual) {
                    emitToast(s().updates.upToDateLabel)
                }
                true
            }
            is UpdateCheckResult.Error -> {
                if (manual) {
                    _updateState.value = UpdateUiState.Error(result.message, result.isRateLimit)
                    val msg = if (result.isRateLimit) s().updates.rateLimitError else s().updates.errorPrefix(result.message)
                    emitToast(msg)
                } else {
                    _updateState.value = UpdateUiState.Idle
                }
                false
            }
        }
    }

    fun startUpdateDownload(release: UpdateReleaseInfo) {
        updateJob?.cancel()
        updateJob = viewModelScope.launch {
            _updateState.value = UpdateUiState.Downloading(
                release = release,
                progress = null,
                downloadedBytes = 0L,
                totalBytes = release.apkSizeBytes
            )
            try {
                val apkFile = GitHubUpdateManager.downloadApk(app, release) { progress, downloaded, total ->
                    _updateState.value = UpdateUiState.Downloading(
                        release = release,
                        progress = progress,
                        downloadedBytes = downloaded,
                        totalBytes = total
                    )
                }
                val canInstall = GitHubUpdateManager.canInstallPackages(app)
                _updateState.value = UpdateUiState.ReadyToInstall(
                    release = release,
                    apkFile = apkFile,
                    needsPermission = !canInstall
                )
                if (canInstall) {
                    GitHubUpdateManager.launchApkInstaller(app, apkFile)
                }
            } catch (_: CancellationException) {
                _updateState.value = UpdateUiState.Available(release = release, showPrompt = false)
            } catch (t: Throwable) {
                val msg = t.message ?: t::class.java.simpleName
                _updateState.value = UpdateUiState.Error(msg)
                emitToast(s().updates.errorPrefix(msg))
            }
        }
    }

    fun cancelUpdateDownload() {
        updateJob?.cancel()
        updateJob = null
        val current = _updateState.value
        if (current is UpdateUiState.Downloading) {
            _updateState.value = UpdateUiState.Available(current.release, showPrompt = false)
        }
    }

    fun openUpdatePrompt(release: UpdateReleaseInfo) {
        _updateState.value = UpdateUiState.Available(release = release, showPrompt = true)
    }

    fun dismissUpdatePrompt() {
        when (val current = _updateState.value) {
            is UpdateUiState.Available -> _updateState.value = current.copy(showPrompt = false)
            is UpdateUiState.ReadyToInstall -> _updateState.value = UpdateUiState.Available(current.release, showPrompt = false)
            is UpdateUiState.Error -> _updateState.value = UpdateUiState.Idle
            else -> Unit
        }
    }

    fun skipUpdateVersion(tagName: String) {
        updatePreferences { it.copy(skippedUpdateTag = tagName) }
        _updateState.value = UpdateUiState.Idle
    }

    fun setUpdateChannel(channel: UpdateChannel) {
        updatePreferences { it.copy(updateChannel = channel, skippedUpdateTag = "") }
        _updateState.value = UpdateUiState.Idle
    }

    fun tryInstallReadyApk() {
        val current = _updateState.value as? UpdateUiState.ReadyToInstall ?: return
        if (!current.apkFile.exists()) {
            startUpdateDownload(current.release)
            return
        }
        val canInstall = GitHubUpdateManager.canInstallPackages(app)
        if (canInstall) {
            _updateState.value = current.copy(needsPermission = false)
            launchApkInstallerSafely(current.apkFile)
        } else {
            _updateState.value = current.copy(needsPermission = true)
            try {
                GitHubUpdateManager.openInstallSettings(app)
            } catch (t: Throwable) {
                val msg = t.message ?: t::class.java.simpleName
                _updateState.value = UpdateUiState.Error(msg)
                emitToast(s().updates.errorPrefix(msg))
            }
        }
    }

    fun onAppResumed() {
        val current = _updateState.value
        if (current is UpdateUiState.ReadyToInstall) {
            if (current.needsPermission && GitHubUpdateManager.canInstallPackages(app)) {
                if (!current.apkFile.exists()) {
                    startUpdateDownload(current.release)
                } else {
                    _updateState.value = current.copy(needsPermission = false)
                    launchApkInstallerSafely(current.apkFile)
                }
            }
            return
        }
        if (!startupCheckCompleted && current is UpdateUiState.Idle && preferences.value.autoCheckUpdates) {
            launchStartupUpdateCheck()
        }
    }

    private fun launchApkInstallerSafely(apkFile: File) {
        try {
            GitHubUpdateManager.launchApkInstaller(app, apkFile)
        } catch (t: Throwable) {
            val msg = t.message ?: t::class.java.simpleName
            _updateState.value = UpdateUiState.Error(msg)
            emitToast(s().updates.errorPrefix(msg))
        }
    }
}
