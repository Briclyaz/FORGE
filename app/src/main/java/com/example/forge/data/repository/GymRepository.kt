package com.example.forge.data.repository

import android.content.Context
import com.example.forge.data.local.ExerciseAssetCatalog
import com.example.forge.data.local.ForgeDatabase
import com.example.forge.data.local.SeedCatalog
import com.example.forge.data.local.entity.BodyMeasurementEntity
import com.example.forge.data.local.entity.DailyTrackerEntity
import com.example.forge.data.local.entity.ExerciseEntity
import com.example.forge.data.local.entity.GymProfileEntity
import com.example.forge.data.local.entity.MealPresetEntity
import com.example.forge.data.local.entity.ProgramDayEntity
import com.example.forge.data.local.entity.ProgramEntity
import com.example.forge.data.local.entity.ProgramWithDays
import com.example.forge.data.local.entity.ProgressPhotoEntity
import com.example.forge.data.local.entity.SessionExerciseEntity
import com.example.forge.data.local.entity.SessionExerciseWithDetails
import com.example.forge.data.local.entity.SetLogEntity
import com.example.forge.data.local.entity.TemplateExerciseEntity
import com.example.forge.data.local.entity.WorkoutSessionEntity
import com.example.forge.data.local.entity.WorkoutSessionWithDetails
import com.example.forge.data.media.ProgressPhotoStore
import com.example.forge.data.preferences.UserPreferencesRepository
import com.example.forge.domain.export.ExportEngine
import com.example.forge.domain.export.FullBackupPayload
import com.example.forge.domain.export.ProgramShareEngine
import com.example.forge.domain.i18n.AppLanguage
import com.example.forge.domain.math.BarbellPlateSolver
import com.example.forge.domain.math.GeneratedDayDraft
import com.example.forge.domain.math.HistoricalSetSample
import com.example.forge.domain.math.PlateSpec
import com.example.forge.domain.math.ProgressionEngine
import com.example.forge.domain.math.RtsRpeEngine
import com.example.forge.domain.model.EquipmentType
import com.example.forge.domain.model.ProgressionType
import com.example.forge.domain.model.SetType
import com.example.forge.domain.model.SplitType
import com.example.forge.domain.model.WeightMode
import com.example.forge.domain.model.WeightUnit
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.json.Json
import java.util.UUID

class GymRepository(
    private val db: ForgeDatabase,
    val prefs: UserPreferencesRepository,
    private val appContext: Context? = null
) {
    private val gymDao = db.gymProfileDao()
    private val exerciseDao = db.exerciseDao()
    private val programDao = db.programDao()
    private val workoutDao = db.workoutDao()
    private val trackerDao = db.trackerDao()
    private val seedMutex = Mutex()
    private val json = Json { ignoreUnknownKeys = true }

    val gymProfiles: Flow<List<GymProfileEntity>> = gymDao.observeAll()
    val activeGymProfile: Flow<GymProfileEntity?> = gymDao.observeActive()
    val exercises: Flow<List<ExerciseEntity>> = exerciseDao.observeAll()
    val programs: Flow<List<ProgramWithDays>> = programDao.observeAllWithDays()
    val activeProgram: Flow<ProgramWithDays?> = programDao.observeActiveProgram()
    val activeSession: Flow<WorkoutSessionWithDetails?> = workoutDao.observeActiveSession()
    val completedSessions: Flow<List<WorkoutSessionWithDetails>> = workoutDao.observeCompletedSessions()
    val trackerDays: Flow<List<DailyTrackerEntity>> = trackerDao.observeAllDays()
    val bodyMeasurements: Flow<List<BodyMeasurementEntity>> = trackerDao.observeAllMeasurements()
    val progressPhotos: Flow<List<ProgressPhotoEntity>> = trackerDao.observeAllPhotos()
    val mealPresets: Flow<List<MealPresetEntity>> = trackerDao.observeAllMealPresets()

    suspend fun ensureSeeded() = seedMutex.withLock {
        if (gymDao.getAll().isEmpty()) {
            gymDao.upsertAll(SeedCatalog.defaultGymProfiles())
        }
        val existing = exerciseDao.getAll()
        val assetPayload = appContext?.let { ExerciseAssetCatalog.load(it) }
        if (existing.isEmpty()) {
            val baseSeed = SeedCatalog.defaultExercises().map { ex ->
                val patch = assetPayload?.seedMedia?.get(ex.id)
                if (patch != null) {
                    ex.copy(
                        mediaKey = patch.mediaKey,
                        instructionsEn = patch.instructionsEn
                    )
                } else {
                    ex
                }
            }
            exerciseDao.insertAllIgnore(baseSeed)
            if (assetPayload != null) {
                val extras = assetPayload.extraExercises.mapNotNull { ExerciseAssetCatalog.toEntity(it) }
                if (extras.isNotEmpty()) {
                    exerciseDao.insertAllIgnore(extras)
                }
            }
        } else if (assetPayload != null) {
            val existingById = existing.associateBy { it.id }
            assetPayload.seedMedia.forEach { (id, patch) ->
                val cur = existingById[id]
                if (cur != null && (cur.mediaKey != patch.mediaKey || (cur.instructionsEn.isBlank() && patch.instructionsEn.isNotBlank()))) {
                    exerciseDao.updateMediaAndEn(
                        id = id,
                        mediaKey = patch.mediaKey,
                        instructionsEn = patch.instructionsEn.ifBlank { cur.instructionsEn }
                    )
                }
            }
            val missingExtras = assetPayload.extraExercises
                .filter { it.id !in existingById }
                .mapNotNull { ExerciseAssetCatalog.toEntity(it) }
            if (missingExtras.isNotEmpty()) {
                exerciseDao.insertAllIgnore(missingExtras)
            }
            assetPayload.extraExercises.forEach { dto ->
                val cur = existingById[dto.id]
                if (cur != null && !cur.isCustom && (cur.nameRu != dto.nameRu || cur.instructionsRu != dto.instructionsRu)) {
                    exerciseDao.updateLocalizedRu(dto.id, dto.nameRu, dto.instructionsRu)
                }
            }
        }
        if (programDao.getAllPrograms().isEmpty()) {
            val bundle = SeedCatalog.defaultPrograms()
            bundle.programs.forEach { programDao.upsertProgram(it) }
            programDao.upsertDays(bundle.days)
            programDao.upsertTemplateExercises(bundle.templates)
        }
    }

    fun parsePlates(profile: GymProfileEntity?): List<PlateSpec> {
        if (profile == null) return BarbellPlateSolver.DEFAULT_PLATES
        return runCatching { json.decodeFromString<List<PlateSpec>>(profile.platesJson) }
            .getOrElse { BarbellPlateSolver.DEFAULT_PLATES }
    }

    fun resolveEffectiveBarbellKg(ex: ExerciseEntity, profile: GymProfileEntity?): Float {
        return ex.defaultBarKg ?: (profile?.barbellWeightKg ?: 20f)
    }

    fun resolveEffectiveStepKg(ex: ExerciseEntity, profile: GymProfileEntity?): Float {
        return when (ex.equipment) {
            EquipmentType.BARBELL, EquipmentType.SMITH -> profile?.barbellStepKg ?: ex.defaultStepKg
            EquipmentType.DUMBBELL -> profile?.dumbbellStepKg ?: ex.defaultStepKg
            else -> ex.defaultStepKg
        }
    }

    suspend fun resolveOneRepMax(ex: ExerciseEntity, allExercisesById: Map<String, ExerciseEntity>): Float? {
        ex.personalBest1RM?.let { return it }
        ex.manual1RM?.let { return it }
        val baseId = ex.baseExerciseId ?: return null
        val baseEx = allExercisesById[baseId] ?: return null
        val base1RM = baseEx.personalBest1RM ?: baseEx.manual1RM ?: return null
        return ((base1RM * ex.baseCoef) * 10f).toInt() / 10f
    }

    suspend fun getPreviousWorkingSets(exerciseId: String): List<SetLogEntity> {
        val lastEx = workoutDao.getLastCompletedSessionExercise(exerciseId) ?: return emptyList()
        return workoutDao.getSetsForSessionExercise(lastEx.id)
            .filter { it.isCompleted && it.setType != SetType.WARMUP }
    }

    suspend fun startSessionFromProgramDay(
        programDayId: String,
        title: String,
        templates: List<TemplateExerciseEntity>,
        gymProfile: GymProfileEntity?,
        isDeload: Boolean = false,
        readinessScore: Int? = null,
        weightMultiplier: Float = 1.0f,
        rpeDelta: Float = 0f
    ): String {
        val existingActive = workoutDao.observeActiveSession().first()
        if (existingActive != null) {
            workoutDao.completeSession(existingActive.session.id, System.currentTimeMillis())
        }

        val allExMap = exerciseDao.getAll().associateBy { it.id }
        val sessionId = UUID.randomUUID().toString()
        workoutDao.upsertSession(
            WorkoutSessionEntity(
                id = sessionId,
                programDayId = programDayId,
                title = title,
                startedAt = System.currentTimeMillis(),
                isCompleted = false,
                gymProfileId = gymProfile?.id,
                readinessScore = readinessScore,
                isDeload = isDeload
            )
        )

        val effectiveMult = if (isDeload) 0.85f else weightMultiplier.coerceIn(0.6f, 1.1f)

        val sortedTemplates = templates.sortedBy { it.orderIndex }
        for ((idx, tpl) in sortedTemplates.withIndex()) {
            val ex = allExMap[tpl.exerciseId] ?: continue
            val seId = UUID.randomUUID().toString()
            val adjustedTargetRpe = tpl.targetRpe?.let { base ->
                when {
                    isDeload -> base.coerceAtMost(7.0f)
                    rpeDelta != 0f -> (base + rpeDelta).coerceIn(6.0f, 10.0f)
                    else -> base
                }
            }
            workoutDao.upsertSessionExercise(
                SessionExerciseEntity(
                    id = seId,
                    sessionId = sessionId,
                    exerciseId = ex.id,
                    orderIndex = idx,
                    supersetGroupId = tpl.supersetGroupId,
                    blockLabel = tpl.blockLabel,
                    restSeconds = tpl.restSeconds,
                    targetRpe = adjustedTargetRpe,
                    targetRepMin = tpl.repMin,
                    targetRepMax = tpl.repMax,
                    progressionType = tpl.progressionType,
                    notes = tpl.notes
                )
            )

            val prevSets = getPreviousWorkingSets(ex.id)
            val step = resolveEffectiveStepKg(ex, gymProfile).coerceAtLeast(0.5f)
            val e1rm = resolveOneRepMax(ex, allExMap)
            val minBarW = if (ex.equipment == EquipmentType.BARBELL || ex.equipment == EquipmentType.SMITH) {
                resolveEffectiveBarbellKg(ex, gymProfile)
            } else 0f
            val maxDbW = if (ex.equipment == EquipmentType.DUMBBELL) gymProfile?.maxDumbbellKg ?: 50f else Float.MAX_VALUE

            val progressionRec = if (tpl.overrideWeightKg == null && ex.weightMode != WeightMode.CARDIO && prevSets.isNotEmpty()) {
                ProgressionEngine.suggestNextTarget(
                    previousWorkingSets = prevSets.map { HistoricalSetSample(it.weightKg, it.reps, it.rpe) },
                    repMin = tpl.repMin,
                    repMax = tpl.repMax,
                    targetRpe = adjustedTargetRpe,
                    stepKg = step,
                    progressionType = tpl.progressionType,
                    derivedOneRepMax = e1rm
                )
            } else null

            val rawSuggestedWeight: Float = when {
                tpl.overrideWeightKg != null -> tpl.overrideWeightKg
                ex.weightMode == WeightMode.CARDIO -> 0f
                progressionRec != null -> progressionRec.suggestedWeightKg.coerceIn(minBarW, maxDbW)
                e1rm != null && adjustedTargetRpe != null -> {
                    RtsRpeEngine.recommendWeight(e1rm, tpl.repMin, adjustedTargetRpe, step, minBarW, maxDbW)
                }
                else -> 0f
            }

            val adjustedWeight: Float = if (rawSuggestedWeight > 0f && effectiveMult != 1.0f && ex.weightMode != WeightMode.CARDIO) {
                val scaled = (kotlin.math.round((rawSuggestedWeight * effectiveMult) / step) * step)
                scaled.coerceIn(minBarW, maxDbW)
            } else {
                rawSuggestedWeight
            }

            val suggestedReps: Int = progressionRec?.suggestedReps ?: tpl.repMin
            val setCount = if (isDeload && ex.weightMode != WeightMode.CARDIO && tpl.targetSets >= 3) {
                maxOf(2, kotlin.math.round(tpl.targetSets * 0.6f).toInt())
            } else {
                tpl.targetSets.coerceAtLeast(1)
            }

            val sets = (0 until setCount).map { setIdx ->
                val prevForSet = prevSets.getOrNull(setIdx)
                val initialW = when {
                    adjustedWeight > 0f -> adjustedWeight
                    prevForSet != null -> {
                        if (effectiveMult != 1.0f && prevForSet.weightKg > 0f) {
                            (kotlin.math.round((prevForSet.weightKg * effectiveMult) / step) * step).coerceIn(minBarW, maxDbW)
                        } else prevForSet.weightKg
                    }
                    else -> 0f
                }
                val initialReps = if (progressionRec != null) {
                    suggestedReps
                } else {
                    prevForSet?.reps ?: tpl.repMin
                }

                SetLogEntity(
                    id = UUID.randomUUID().toString(),
                    sessionExerciseId = seId,
                    setIndex = setIdx,
                    setType = SetType.WORKING,
                    weightKg = initialW,
                    reps = initialReps,
                    rpe = null,
                    isCompleted = false
                )
            }
            workoutDao.upsertSetLogs(sets)
        }
        return sessionId
    }

    suspend fun startEmptySession(
        title: String = "Свободная тренировка",
        gymProfileId: String? = null,
        isDeload: Boolean = false,
        readinessScore: Int? = null
    ): String {
        val existingActive = workoutDao.observeActiveSession().first()
        if (existingActive != null) {
            workoutDao.completeSession(existingActive.session.id, System.currentTimeMillis())
        }
        val sessionId = UUID.randomUUID().toString()
        workoutDao.upsertSession(
            WorkoutSessionEntity(
                id = sessionId,
                title = title,
                startedAt = System.currentTimeMillis(),
                isCompleted = false,
                gymProfileId = gymProfileId,
                readinessScore = readinessScore,
                isDeload = isDeload
            )
        )
        return sessionId
    }

    suspend fun addExerciseToSession(
        sessionId: String,
        exercise: ExerciseEntity,
        orderIndex: Int,
        gymProfile: GymProfileEntity?,
        defaultSets: Int = 3,
        language: AppLanguage = AppLanguage.RU
    ) {
        val s = com.example.forge.domain.i18n.StringsRegistry.get(language)
        val seId = UUID.randomUUID().toString()
        val prevSets = getPreviousWorkingSets(exercise.id)
        val defaultW = prevSets.firstOrNull()?.weightKg
            ?: if (exercise.equipment == EquipmentType.BARBELL) resolveEffectiveBarbellKg(exercise, gymProfile) else 0f
        val defaultReps = prevSets.firstOrNull()?.reps ?: if (exercise.weightMode == WeightMode.CARDIO) 15 else 10

        workoutDao.upsertSessionExercise(
            SessionExerciseEntity(
                id = seId,
                sessionId = sessionId,
                exerciseId = exercise.id,
                orderIndex = orderIndex,
                blockLabel = s.enums.muscleGroup(exercise.primaryMuscle).uppercase(),
                restSeconds = if (exercise.weightMode == WeightMode.CARDIO) 0 else 90,
                targetRpe = 8.0f,
                targetRepMin = defaultReps,
                targetRepMax = defaultReps
            )
        )
        val setCount = if (exercise.weightMode == WeightMode.CARDIO) 1 else defaultSets
        val sets = (0 until setCount).map { idx ->
            SetLogEntity(
                id = UUID.randomUUID().toString(),
                sessionExerciseId = seId,
                setIndex = idx,
                setType = SetType.WORKING,
                weightKg = prevSets.getOrNull(idx)?.weightKg ?: defaultW,
                reps = prevSets.getOrNull(idx)?.reps ?: defaultReps
            )
        }
        workoutDao.upsertSetLogs(sets)
    }

    suspend fun swapSessionExercise(sessionExercise: SessionExerciseEntity, newExercise: ExerciseEntity, gymProfile: GymProfileEntity?) {
        val prevSets = getPreviousWorkingSets(newExercise.id)
        val defaultW = prevSets.firstOrNull()?.weightKg
            ?: if (newExercise.equipment == EquipmentType.BARBELL) resolveEffectiveBarbellKg(newExercise, gymProfile) else 0f
        workoutDao.upsertSessionExercise(sessionExercise.copy(exerciseId = newExercise.id))
        val currentSets = workoutDao.getSetsForSessionExercise(sessionExercise.id)
        val updated = currentSets.mapIndexed { i, s ->
            if (s.isCompleted) s else s.copy(weightKg = prevSets.getOrNull(i)?.weightKg ?: defaultW)
        }
        workoutDao.upsertSetLogs(updated)
    }

    suspend fun upsertSetAndCheckPR(setLog: SetLogEntity, exerciseId: String): Boolean {
        workoutDao.upsertSetLog(setLog)
        if (!setLog.isCompleted || setLog.setType == SetType.WARMUP || setLog.weightKg <= 0f || setLog.reps <= 0) {
            return false
        }
        val effectiveRpe = setLog.rpe ?: 9.5f
        val newE1RM = RtsRpeEngine.calcE1RM(setLog.weightKg, setLog.reps, effectiveRpe) ?: return false
        val ex = exerciseDao.getById(exerciseId) ?: return false
        val currentBest = ex.personalBest1RM ?: 0f
        return if (newE1RM > currentBest + 0.05f) {
            exerciseDao.updatePersonalBest(exerciseId, newE1RM)
            true
        } else {
            false
        }
    }

    suspend fun addSetToSessionExercise(sessionExerciseId: String, templateSet: SetLogEntity?, nextIndex: Int) {
        workoutDao.upsertSetLog(
            SetLogEntity(
                id = UUID.randomUUID().toString(),
                sessionExerciseId = sessionExerciseId,
                setIndex = nextIndex,
                setType = SetType.WORKING,
                weightKg = templateSet?.weightKg ?: 0f,
                reps = templateSet?.reps ?: 10,
                rpe = null,
                isCompleted = false
            )
        )
    }

    suspend fun deleteSet(setId: String) = workoutDao.deleteSetLog(setId)

    suspend fun deleteSessionExercise(sessionExerciseId: String) = workoutDao.deleteSessionExercise(sessionExerciseId)

    suspend fun completeSession(sessionId: String) = workoutDao.completeSession(sessionId, System.currentTimeMillis())

    suspend fun discardSession(sessionId: String) = workoutDao.deleteSession(sessionId)

    suspend fun updateSessionNotes(sessionId: String, notes: String) =
        workoutDao.updateSessionNotes(sessionId, notes.trim())

    suspend fun updateSessionExerciseNotes(sessionExerciseId: String, notes: String) =
        workoutDao.updateSessionExerciseNotes(sessionExerciseId, notes.trim())

    suspend fun moveSessionExercise(session: WorkoutSessionWithDetails, fromIndex: Int, delta: Int) {
        val sorted = session.exercises.sortedBy { it.sessionExercise.orderIndex }.toMutableList()
        val toIndex = (fromIndex + delta).coerceIn(0, sorted.lastIndex)
        if (fromIndex !in sorted.indices || fromIndex == toIndex) return
        val moved = sorted.removeAt(fromIndex)
        sorted.add(toIndex, moved)
        val reindexed = sorted.mapIndexed { idx, item ->
            item.sessionExercise.copy(orderIndex = idx)
        }
        workoutDao.upsertSessionExercises(reindexed)
    }

    suspend fun addWarmupSetsToSessionExercise(
        item: SessionExerciseWithDetails,
        gymProfile: GymProfileEntity?
    ): Int {
        val ex = item.exercise
        if (ex.weightMode == WeightMode.CARDIO) return 0
        val sortedSets = item.sets.sortedBy { it.setIndex }
        val workingSets = sortedSets.filter { it.setType != SetType.WARMUP }
        val workWeight = workingSets.firstOrNull { it.weightKg > 0f }?.weightKg
            ?: sortedSets.maxOfOrNull { it.weightKg }
            ?: 0f

        val step = resolveEffectiveStepKg(ex, gymProfile).coerceAtLeast(0.5f)
        val isBarbell = ex.equipment == EquipmentType.BARBELL || ex.equipment == EquipmentType.SMITH

        val warmupPairs: List<Pair<Float, Int>> = if (isBarbell) {
            val barKg = resolveEffectiveBarbellKg(ex, gymProfile)
            val plates = parsePlates(gymProfile)
            BarbellPlateSolver.buildWarmupSets(
                workWeightKg = workWeight.coerceAtLeast(barKg),
                barbellWeightKg = barKg,
                stepKg = step,
                availablePlates = plates
            ).map { it.weightKg to it.reps }
        } else if (workWeight > step) {
            val roundToStep = { v: Float -> (kotlin.math.round(v / step) * step).coerceAtLeast(0f) }
            listOf(
                roundToStep(workWeight * 0.50f) to 10,
                roundToStep(workWeight * 0.75f) to 5
            ).filter { (w, _) -> w > 0f && w < workWeight - 0.1f }
                .distinctBy { it.first }
        } else {
            emptyList()
        }

        if (warmupPairs.isEmpty()) return 0

        val warmupLogs = warmupPairs.mapIndexed { idx, (w, reps) ->
            SetLogEntity(
                id = UUID.randomUUID().toString(),
                sessionExerciseId = item.sessionExercise.id,
                setIndex = idx,
                setType = SetType.WARMUP,
                weightKg = w,
                reps = reps,
                rpe = null,
                isCompleted = false
            )
        }
        val shiftedExisting = sortedSets.mapIndexed { idx, existing ->
            existing.copy(setIndex = warmupLogs.size + idx)
        }
        workoutDao.upsertSetLogs(warmupLogs + shiftedExisting)
        return warmupLogs.size
    }

    suspend fun recalculatePersonalBest(exerciseId: String) {
        val completed = workoutDao.getCompletedSetsForExercise(exerciseId)
        val best = completed
            .filter { it.setType != SetType.WARMUP && it.weightKg > 0f && it.reps > 0 }
            .mapNotNull { st -> RtsRpeEngine.calcE1RM(st.weightKg, st.reps, st.rpe ?: 9.5f) }
            .maxOrNull()
        exerciseDao.updatePersonalBest(exerciseId, best)
    }

    suspend fun updateCompletedSessionSet(setLog: SetLogEntity, exerciseId: String) {
        workoutDao.upsertSetLog(setLog)
        recalculatePersonalBest(exerciseId)
    }

    suspend fun deleteCompletedSessionSet(setId: String, exerciseId: String) {
        workoutDao.deleteSetLog(setId)
        recalculatePersonalBest(exerciseId)
    }

    suspend fun deleteCompletedSession(session: WorkoutSessionWithDetails) {
        val affectedExerciseIds = session.exercises.map { it.exercise.id }.distinct()
        workoutDao.deleteSession(session.session.id)
        for (exId in affectedExerciseIds) {
            recalculatePersonalBest(exId)
        }
    }

    suspend fun repeatCompletedSession(
        source: WorkoutSessionWithDetails,
        gymProfile: GymProfileEntity?
    ): String {
        val existingActive = workoutDao.observeActiveSession().first()
        if (existingActive != null) {
            workoutDao.completeSession(existingActive.session.id, System.currentTimeMillis())
        }
        val allExMap = exerciseDao.getAll().associateBy { it.id }
        val sessionId = UUID.randomUUID().toString()
        workoutDao.upsertSession(
            WorkoutSessionEntity(
                id = sessionId,
                programDayId = source.session.programDayId,
                title = source.session.title,
                startedAt = System.currentTimeMillis(),
                isCompleted = false,
                gymProfileId = gymProfile?.id ?: source.session.gymProfileId,
                notes = ""
            )
        )
        val sortedEx = source.exercises.sortedBy { it.sessionExercise.orderIndex }
        for ((idx, item) in sortedEx.withIndex()) {
            val ex = allExMap[item.exercise.id] ?: item.exercise
            val seId = UUID.randomUUID().toString()
            workoutDao.upsertSessionExercise(
                item.sessionExercise.copy(
                    id = seId,
                    sessionId = sessionId,
                    orderIndex = idx
                )
            )
            val prevWorking = item.sets.sortedBy { it.setIndex }
                .filter { it.isCompleted && it.setType != SetType.WARMUP }
            val step = resolveEffectiveStepKg(ex, gymProfile)
            val e1rm = resolveOneRepMax(ex, allExMap)
            val minBarW = if (ex.equipment == EquipmentType.BARBELL || ex.equipment == EquipmentType.SMITH) {
                resolveEffectiveBarbellKg(ex, gymProfile)
            } else 0f
            val maxDbW = if (ex.equipment == EquipmentType.DUMBBELL) gymProfile?.maxDumbbellKg ?: 50f else Float.MAX_VALUE

            val rec = if (ex.weightMode != WeightMode.CARDIO && prevWorking.isNotEmpty()) {
                ProgressionEngine.suggestNextTarget(
                    previousWorkingSets = prevWorking.map { HistoricalSetSample(it.weightKg, it.reps, it.rpe) },
                    repMin = item.sessionExercise.targetRepMin,
                    repMax = item.sessionExercise.targetRepMax,
                    targetRpe = item.sessionExercise.targetRpe,
                    stepKg = step,
                    progressionType = item.sessionExercise.progressionType,
                    derivedOneRepMax = e1rm
                )
            } else null

            val baseSets = item.sets.sortedBy { it.setIndex }.ifEmpty {
                listOf(SetLogEntity(id = "", sessionExerciseId = seId, setIndex = 0, reps = item.sessionExercise.targetRepMin))
            }
            val clonedSets = baseSets.mapIndexed { setIdx, st ->
                val isWarmup = st.setType == SetType.WARMUP
                val w = if (!isWarmup && rec != null && rec.suggestedWeightKg > 0f) {
                    rec.suggestedWeightKg.coerceIn(minBarW, maxDbW)
                } else {
                    st.weightKg
                }
                val r = if (!isWarmup && rec != null) rec.suggestedReps else st.reps
                SetLogEntity(
                    id = UUID.randomUUID().toString(),
                    sessionExerciseId = seId,
                    setIndex = setIdx,
                    setType = st.setType,
                    weightKg = w,
                    reps = r,
                    rpe = null,
                    isCompleted = false,
                    completedAt = null
                )
            }
            workoutDao.upsertSetLogs(clonedSets)
        }
        return sessionId
    }

    // ==================== PROGRAMS & CATALOG ====================

    suspend fun toggleExerciseFavorite(id: String) = exerciseDao.toggleFavorite(id)
    suspend fun updateExercisePersonalNotes(id: String, notes: String) = exerciseDao.updatePersonalNotes(id, notes.trim())
    suspend fun saveCustomExercise(exercise: ExerciseEntity) = exerciseDao.upsert(exercise)
    suspend fun deleteCustomExercise(id: String) = exerciseDao.deleteCustom(id)
    suspend fun updateManual1RM(id: String, value: Float?) = exerciseDao.updateManual1RM(id, value)
    suspend fun updateBaseCoef(id: String, coef: Float) = exerciseDao.updateBaseCoef(id, coef)

    suspend fun setActiveProgram(programId: String) = programDao.setActiveProgram(programId)
    suspend fun updateProgramDeloadEveryWeeks(programId: String, weeks: Int) = programDao.updateDeloadEveryWeeks(programId, weeks)
    suspend fun saveProgram(program: ProgramEntity) = programDao.upsertProgram(program)
    suspend fun deleteProgram(programId: String) = programDao.deleteProgram(programId)

    suspend fun addProgramDay(programId: String, weekNumber: Int, dayOrder: Int, code: String, title: String): ProgramDayEntity {
        val day = ProgramDayEntity(
            id = UUID.randomUUID().toString(),
            programId = programId,
            weekNumber = weekNumber,
            dayOrder = dayOrder,
            code = code,
            title = title
        )
        programDao.upsertDays(listOf(day))
        return day
    }

    suspend fun deleteProgramDay(dayId: String) = programDao.deleteDay(dayId)

    suspend fun saveTemplateExercise(item: TemplateExerciseEntity) = programDao.upsertTemplateExercise(item)

    suspend fun saveTemplateExercises(items: List<TemplateExerciseEntity>) = programDao.upsertTemplateExercises(items)

    suspend fun deleteTemplateExercise(templateId: String) = programDao.deleteTemplateExercise(templateId)

    suspend fun cloneProgram(source: ProgramWithDays, newName: String): String {
        val newProgId = UUID.randomUUID().toString()
        programDao.upsertProgram(
            source.program.copy(
                id = newProgId,
                name = newName,
                isActive = false,
                isBuiltIn = false,
                createdAt = System.currentTimeMillis()
            )
        )
        val newDays = mutableListOf<ProgramDayEntity>()
        val newTemplates = mutableListOf<TemplateExerciseEntity>()
        for (d in source.days) {
            val newDayId = UUID.randomUUID().toString()
            newDays.add(d.day.copy(id = newDayId, programId = newProgId))
            for (t in d.exercises) {
                newTemplates.add(t.template.copy(id = UUID.randomUUID().toString(), programDayId = newDayId))
            }
        }
        programDao.upsertDays(newDays)
        programDao.upsertTemplateExercises(newTemplates)
        return newProgId
    }

    suspend fun createProgramFromDrafts(
        name: String,
        description: String,
        splitType: SplitType,
        weeksCount: Int,
        daysDraft: List<GeneratedDayDraft>
    ): String {
        val progId = UUID.randomUUID().toString()
        programDao.upsertProgram(
            ProgramEntity(
                id = progId,
                name = name,
                description = description,
                weeksCount = weeksCount.coerceIn(1, 16),
                splitType = splitType,
                isActive = true,
                isBuiltIn = false,
                createdAt = System.currentTimeMillis()
            )
        )
        val dayEntities = mutableListOf<ProgramDayEntity>()
        val templateEntities = mutableListOf<TemplateExerciseEntity>()
        for (week in 1..weeksCount.coerceIn(1, 16)) {
            daysDraft.forEachIndexed { dayIdx, draft ->
                val dayId = UUID.randomUUID().toString()
                dayEntities.add(
                    ProgramDayEntity(
                        id = dayId,
                        programId = progId,
                        weekNumber = week,
                        dayOrder = dayIdx + 1,
                        code = draft.code,
                        title = draft.title
                    )
                )
                draft.exercises.forEachIndexed { exIdx, slot ->
                    val weekRpe = if (slot.progressionType == ProgressionType.WAVE_RPE && weeksCount >= 3) {
                        (slot.targetRpe + (week - 1) * 0.5f).coerceAtMost(9.5f)
                    } else {
                        slot.targetRpe
                    }
                    templateEntities.add(
                        TemplateExerciseEntity(
                            id = UUID.randomUUID().toString(),
                            programDayId = dayId,
                            exerciseId = slot.exerciseId,
                            orderIndex = exIdx,
                            blockLabel = slot.blockLabel,
                            targetSets = slot.sets,
                            repMin = slot.repMin,
                            repMax = slot.repMax,
                            targetRpe = weekRpe,
                            restSeconds = slot.restSeconds,
                            progressionType = slot.progressionType,
                            notes = slot.notes
                        )
                    )
                }
            }
        }
        programDao.upsertDays(dayEntities)
        programDao.upsertTemplateExercises(templateEntities)
        programDao.setActiveProgram(progId)
        return progId
    }

    // ==================== GYM PROFILES & TRACKER ====================

    suspend fun setActiveGymProfile(id: String) = gymDao.setActive(id)
    suspend fun saveGymProfile(profile: GymProfileEntity) = gymDao.upsert(profile)
    suspend fun deleteGymProfile(id: String) = gymDao.deleteById(id)

    suspend fun saveTrackerDay(day: DailyTrackerEntity) = trackerDao.upsertDay(day)
    suspend fun saveBodyMeasurement(item: BodyMeasurementEntity) = trackerDao.upsertMeasurement(item)
    suspend fun deleteBodyMeasurement(id: String) = trackerDao.deleteMeasurement(id)

    suspend fun saveProgressPhoto(photo: ProgressPhotoEntity) = trackerDao.upsertPhoto(photo)

    suspend fun deleteProgressPhoto(photo: ProgressPhotoEntity) {
        trackerDao.deletePhoto(photo.id)
        appContext?.let { ProgressPhotoStore.deleteFile(it, photo.relativePath) }
    }

    suspend fun saveMealPreset(preset: MealPresetEntity) = trackerDao.upsertMealPreset(preset)
    suspend fun deleteMealPreset(id: String) = trackerDao.deleteMealPreset(id)

    suspend fun applyMealPresetToDay(
        epochDay: Long,
        existing: DailyTrackerEntity?,
        preset: MealPresetEntity
    ): DailyTrackerEntity {
        val current = existing ?: DailyTrackerEntity(epochDay = epochDay)
        val updated = current.copy(
            proteinG = (current.proteinG ?: 0) + preset.proteinG,
            fatG = (current.fatG ?: 0) + preset.fatG,
            carbsG = (current.carbsG ?: 0) + preset.carbsG
        )
        trackerDao.upsertDay(updated)
        return updated
    }

    // ==================== EXPORT / IMPORT / RESET ====================

    suspend fun createBackupJson(): String {
        val payload = FullBackupPayload(
            preferences = prefs.preferencesFlow.first(),
            gymProfiles = gymDao.getAll(),
            exercises = exerciseDao.getAll(),
            programs = programDao.getAllPrograms(),
            programDays = programDao.getAllDays(),
            templateExercises = programDao.getAllTemplates(),
            workoutSessions = workoutDao.getAllSessions(),
            sessionExercises = workoutDao.getAllSessionExercises(),
            setLogs = workoutDao.getAllSetLogs(),
            dailyTracker = trackerDao.getAllDays(),
            bodyMeasurements = trackerDao.getAllMeasurements(),
            mealPresets = trackerDao.getAllMealPresets()
        )
        return ExportEngine.encodeBackupJson(payload)
    }

    suspend fun restoreFromBackupJson(raw: String) {
        val payload = ExportEngine.decodeBackupJson(raw)
        prefs.update { payload.preferences }
        db.clearAllTables()
        gymDao.upsertAll(payload.gymProfiles)
        exerciseDao.upsertAll(payload.exercises)
        payload.programs.forEach { programDao.upsertProgram(it) }
        programDao.upsertDays(payload.programDays)
        programDao.upsertTemplateExercises(payload.templateExercises)
        payload.workoutSessions.forEach { workoutDao.upsertSession(it) }
        workoutDao.upsertSessionExercises(payload.sessionExercises)
        workoutDao.upsertSetLogs(payload.setLogs)
        trackerDao.upsertDays(payload.dailyTracker)
        trackerDao.upsertMeasurements(payload.bodyMeasurements)
        if (payload.mealPresets.isNotEmpty()) {
            trackerDao.upsertMealPresets(payload.mealPresets)
        }
    }

    suspend fun createXlsxExportBytes(
        language: AppLanguage = AppLanguage.RU,
        weightUnit: WeightUnit = WeightUnit.KG
    ): ByteArray {
        val exMap = exerciseDao.getAll().associateBy { it.id }
        return ExportEngine.buildXlsxBytes(
            sessions = workoutDao.getAllSessions(),
            sessionExercises = workoutDao.getAllSessionExercises(),
            setLogs = workoutDao.getAllSetLogs(),
            exercisesById = exMap,
            trackerDays = trackerDao.getAllDays(),
            measurements = trackerDao.getAllMeasurements(),
            language = language,
            weightUnit = weightUnit
        )
    }

    suspend fun importSharedProgram(rawJson: String): String {
        val payload = ProgramShareEngine.decodeProgramJson(rawJson)
        if (payload.customExercises.isNotEmpty()) {
            val normalizedCustom = payload.customExercises.map { it.copy(isCustom = true) }
            exerciseDao.insertAllIgnore(normalizedCustom)
        }
        val knownExIds = exerciseDao.getAll().map { it.id }.toSet()

        val newProgId = UUID.randomUUID().toString()
        val importedName = payload.program.name.trim().ifBlank { "FORGE Program" }
        programDao.upsertProgram(
            payload.program.copy(
                id = newProgId,
                name = importedName,
                isActive = false,
                isBuiltIn = false,
                createdAt = System.currentTimeMillis()
            )
        )

        val dayIdMap = mutableMapOf<String, String>()
        val remappedDays = payload.days.map { d ->
            val newDayId = UUID.randomUUID().toString()
            dayIdMap[d.id] = newDayId
            d.copy(id = newDayId, programId = newProgId)
        }
        val remappedTemplates = payload.templates.mapNotNull { t ->
            val newDayId = dayIdMap[t.programDayId] ?: return@mapNotNull null
            if (t.exerciseId !in knownExIds) return@mapNotNull null
            t.copy(id = UUID.randomUUID().toString(), programDayId = newDayId)
        }
        if (remappedDays.isNotEmpty()) programDao.upsertDays(remappedDays)
        if (remappedTemplates.isNotEmpty()) programDao.upsertTemplateExercises(remappedTemplates)
        return importedName
    }

    suspend fun resetAllData() {
        appContext?.let { ctx ->
            trackerDao.getAllPhotos().forEach { ProgressPhotoStore.deleteFile(ctx, it.relativePath) }
        }
        db.clearAllTables()
        ensureSeeded()
    }
}
