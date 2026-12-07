package com.example.forge.domain.math

import com.example.forge.data.local.entity.ProgramDayWithExercises
import com.example.forge.data.local.entity.ProgramWithDays
import com.example.forge.data.local.entity.WorkoutSessionWithDetails
import com.example.forge.domain.model.MuscleGroup
import com.example.forge.domain.model.SetType
import com.example.forge.domain.model.WeightMode
import kotlin.math.roundToInt

enum class VolumeZone {
    UNDER_MEV,
    OPTIMAL_MAV,
    OVER_MRV
}

data class MuscleStatus(
    val muscle: MuscleGroup,
    val effectiveSets7d: Float,
    val mev: Float,
    val mavLow: Float,
    val mavHigh: Float,
    val mrv: Float,
    val volumeZone: VolumeZone,
    val recoveryPct: Int,
    val hoursSinceTrained: Int?
)

enum class ImbalanceKind {
    PUSH_VS_PULL,
    ANTERIOR_VS_POSTERIOR_LEGS,
    UPPER_VS_LOWER
}

enum class ImbalanceStatus {
    NO_DATA,
    BALANCED,
    LEFT_DOMINANT,
    RIGHT_DOMINANT
}

data class ImbalanceMetric(
    val kind: ImbalanceKind,
    val leftSets: Float,
    val rightSets: Float,
    val status: ImbalanceStatus
)

data class MesocycleStatus(
    val totalDaysInCycle: Int,
    val completedDayIdsInCycle: Set<String>,
    val currentWeek: Int,
    val totalWeeks: Int,
    val nextSuggestedDay: ProgramDayWithExercises?,
    val sessionsSinceLastDeload: Int,
    val avgRecentRpe: Float?,
    val deloadRecommended: Boolean
)

enum class ReadinessTier {
    HIGH,
    NORMAL,
    LOW,
    FATIGUED
}

data class ReadinessEvaluation(
    val scorePct: Int,
    val tier: ReadinessTier,
    val suggestedWeightMultiplier: Float,
    val suggestedRpeDelta: Float,
    val suggestDeload: Boolean
)

/**
 * Pure sports-science coaching engine covering:
 * - 7-day effective volume landmarks (MEV / MAV / MRV) and muscle recovery %
 * - 14-day antagonist & upper/lower balance diagnostics
 * - Mesocycle week tracking & automatic Deload triggers
 * - Pre-workout readiness score evaluation
 */
object MuscleRecoveryEngine {

    val TRACKED_MUSCLES: List<MuscleGroup> = listOf(
        MuscleGroup.CHEST,
        MuscleGroup.BACK,
        MuscleGroup.LEGS,
        MuscleGroup.GLUTES,
        MuscleGroup.SHOULDERS,
        MuscleGroup.BICEPS,
        MuscleGroup.TRICEPS,
        MuscleGroup.CORE
    )

    private data class VolumeLandmark(
        val mev: Float,
        val mavLow: Float,
        val mavHigh: Float,
        val mrv: Float,
        val baseRecoveryHours: Float
    )

    private val LANDMARKS: Map<MuscleGroup, VolumeLandmark> = mapOf(
        MuscleGroup.CHEST to VolumeLandmark(8f, 12f, 18f, 22f, 60f),
        MuscleGroup.BACK to VolumeLandmark(10f, 14f, 20f, 25f, 60f),
        MuscleGroup.LEGS to VolumeLandmark(8f, 12f, 18f, 22f, 72f),
        MuscleGroup.GLUTES to VolumeLandmark(6f, 10f, 16f, 20f, 60f),
        MuscleGroup.SHOULDERS to VolumeLandmark(8f, 12f, 20f, 24f, 48f),
        MuscleGroup.BICEPS to VolumeLandmark(6f, 10f, 16f, 20f, 44f),
        MuscleGroup.TRICEPS to VolumeLandmark(6f, 10f, 14f, 18f, 44f),
        MuscleGroup.CORE to VolumeLandmark(6f, 10f, 16f, 20f, 36f)
    )

    fun analyzeRecoveryAndVolume(
        completedSessions: List<WorkoutSessionWithDetails>,
        nowMillis: Long = System.currentTimeMillis()
    ): Map<MuscleGroup, MuscleStatus> {
        val sevenDaysAgo = nowMillis - 7L * 24L * 3600L * 1000L
        val fourteenDaysAgo = nowMillis - 14L * 24L * 3600L * 1000L

        val sets7d = TRACKED_MUSCLES.associateWith { 0f }.toMutableMap()
        val lastStimulusTime = mutableMapOf<MuscleGroup, Long>()
        val lastStimulusLoad = mutableMapOf<MuscleGroup, Float>() // sets * rpeFactor

        // Sessions sorted oldest -> newest so latest stimulus overwrites timestamps cleanly
        val recentSessions = completedSessions
            .filter { it.session.startedAt >= fourteenDaysAgo }
            .sortedBy { it.session.startedAt }

        for (ws in recentSessions) {
            val sessionTime = ws.session.finishedAt ?: ws.session.startedAt
            val in7d = ws.session.startedAt >= sevenDaysAgo
            val sessionMuscleLoad = mutableMapOf<MuscleGroup, Float>()

            for (exItem in ws.exercises) {
                if (exItem.exercise.weightMode == WeightMode.CARDIO) continue
                val workingSets = exItem.sets.filter { it.isCompleted && it.setType != SetType.WARMUP }
                if (workingSets.isEmpty()) continue

                val count = workingSets.size.toFloat()
                val avgRpe = workingSets.mapNotNull { it.rpe }.takeIf { it.isNotEmpty() }?.average()?.toFloat() ?: 8.0f
                val rpeMult = when {
                    ws.session.isDeload -> 0.55f
                    avgRpe >= 9.0f -> 1.25f
                    avgRpe >= 8.0f -> 1.0f
                    avgRpe >= 7.0f -> 0.85f
                    else -> 0.7f
                }

                val primaryTargets = expandPrimaryTargets(exItem.exercise.primaryMuscle)
                val secondaryTargets = parseSecondaryMuscles(exItem.exercise.secondaryMusclesCsv) - primaryTargets

                for (m in primaryTargets) {
                    if (in7d) sets7d[m] = (sets7d[m] ?: 0f) + count
                    sessionMuscleLoad[m] = (sessionMuscleLoad[m] ?: 0f) + count * rpeMult
                }
                for (m in secondaryTargets) {
                    if (in7d) sets7d[m] = (sets7d[m] ?: 0f) + count * 0.5f
                    sessionMuscleLoad[m] = (sessionMuscleLoad[m] ?: 0f) + count * 0.5f * rpeMult
                }
            }

            for ((m, load) in sessionMuscleLoad) {
                if (load > 0f) {
                    lastStimulusTime[m] = sessionTime
                    lastStimulusLoad[m] = load
                }
            }
        }

        return TRACKED_MUSCLES.associateWith { m ->
            val lm = LANDMARKS.getValue(m)
            val vol = ((sets7d[m] ?: 0f) * 10f).roundToInt() / 10f
            val zone = when {
                vol < lm.mev -> VolumeZone.UNDER_MEV
                vol > lm.mrv -> VolumeZone.OVER_MRV
                else -> VolumeZone.OPTIMAL_MAV
            }
            val lastTs = lastStimulusTime[m]
            val hours = lastTs?.let { ((nowMillis - it).coerceAtLeast(0L) / 3600_000L).toInt() }
            val recovery = if (hours == null) {
                100
            } else {
                val load = lastStimulusLoad[m] ?: 4f
                // Scales required recovery time smoothly around baseRecoveryHours (0.65x to 1.45x)
                val loadFactor = (0.65f + (load / 10f) * 0.65f).coerceIn(0.65f, 1.45f)
                val requiredHours = lm.baseRecoveryHours * loadFactor
                ((hours.toFloat() / requiredHours) * 100f).roundToInt().coerceIn(5, 100)
            }
            MuscleStatus(
                muscle = m,
                effectiveSets7d = vol,
                mev = lm.mev,
                mavLow = lm.mavLow,
                mavHigh = lm.mavHigh,
                mrv = lm.mrv,
                volumeZone = zone,
                recoveryPct = recovery,
                hoursSinceTrained = hours
            )
        }
    }

    fun analyzeImbalances(
        completedSessions: List<WorkoutSessionWithDetails>,
        nowMillis: Long = System.currentTimeMillis()
    ): List<ImbalanceMetric> {
        val fourteenDaysAgo = nowMillis - 14L * 24L * 3600L * 1000L
        var pushSets = 0f
        var pullSets = 0f
        var anteriorLegSets = 0f
        var posteriorLegSets = 0f
        var upperSets = 0f
        var lowerSets = 0f

        for (ws in completedSessions) {
            if (ws.session.startedAt < fourteenDaysAgo) continue
            for (exItem in ws.exercises) {
                if (exItem.exercise.weightMode == WeightMode.CARDIO) continue
                val count = exItem.sets.count { it.isCompleted && it.setType != SetType.WARMUP }.toFloat()
                if (count <= 0f) continue

                val ex = exItem.exercise
                val nameCombo = "${ex.nameRu} ${ex.nameEn} ${ex.secondaryMusclesCsv}".lowercase()

                when (ex.primaryMuscle) {
                    MuscleGroup.CHEST -> {
                        pushSets += count
                        upperSets += count
                    }
                    MuscleGroup.SHOULDERS -> {
                        if ("задн" in nameCombo || "rear" in nameCombo || "face pull" in nameCombo) {
                            pullSets += count
                        } else {
                            pushSets += count * 0.75f
                        }
                        upperSets += count
                    }
                    MuscleGroup.BACK -> {
                        pullSets += count
                        upperSets += count
                    }
                    MuscleGroup.BICEPS -> {
                        pullSets += count * 0.35f
                        upperSets += count * 0.5f
                    }
                    MuscleGroup.TRICEPS -> {
                        pushSets += count * 0.35f
                        upperSets += count * 0.5f
                    }
                    MuscleGroup.LEGS -> {
                        lowerSets += count
                        val isPosterior = "румын" in nameCombo || "станов" in nameCombo ||
                            "сгибан" in nameCombo || "deadlift" in nameCombo ||
                            "romanian" in nameCombo || "leg curl" in nameCombo ||
                            "hamstring" in nameCombo || "бицепс бедра" in nameCombo
                        if (isPosterior) {
                            posteriorLegSets += count
                        } else {
                            anteriorLegSets += count
                        }
                    }
                    MuscleGroup.GLUTES -> {
                        lowerSets += count
                        posteriorLegSets += count
                    }
                    MuscleGroup.FULL_BODY -> {
                        upperSets += count * 0.5f
                        lowerSets += count * 0.5f
                    }
                    else -> Unit
                }
            }
        }

        fun evaluateRatio(kind: ImbalanceKind, left: Float, right: Float, minTotal: Float = 6f): ImbalanceMetric {
            val l = (left * 10f).roundToInt() / 10f
            val r = (right * 10f).roundToInt() / 10f
            val total = l + r
            val status = when {
                total < minTotal -> ImbalanceStatus.NO_DATA
                r <= 0.1f -> ImbalanceStatus.LEFT_DOMINANT
                l <= 0.1f -> ImbalanceStatus.RIGHT_DOMINANT
                l / r > 1.45f -> ImbalanceStatus.LEFT_DOMINANT
                r / l > 1.45f -> ImbalanceStatus.RIGHT_DOMINANT
                else -> ImbalanceStatus.BALANCED
            }
            return ImbalanceMetric(kind, l, r, status)
        }

        return listOf(
            evaluateRatio(ImbalanceKind.PUSH_VS_PULL, pushSets, pullSets),
            evaluateRatio(ImbalanceKind.ANTERIOR_VS_POSTERIOR_LEGS, anteriorLegSets, posteriorLegSets),
            evaluateRatio(ImbalanceKind.UPPER_VS_LOWER, upperSets, lowerSets, minTotal = 8f)
        )
    }

    fun analyzeMesocycle(
        activeProgram: ProgramWithDays?,
        completedSessions: List<WorkoutSessionWithDetails>
    ): MesocycleStatus {
        val allDays = activeProgram?.days
            ?.sortedWith(compareBy({ it.day.weekNumber }, { it.day.dayOrder }))
            .orEmpty()
        val totalWeeks = activeProgram?.program?.weeksCount?.coerceAtLeast(1) ?: 1
        val programDayIds = allDays.map { it.day.id }.toSet()

        // Completed sessions sorted newest -> oldest
        val newestFirst = completedSessions.sortedByDescending { it.session.startedAt }

        // Count sessions since last deload session
        val sessionsSinceDeload = newestFirst.takeWhile { !it.session.isDeload }.size

        // Average RPE across last 4 non-deload sessions
        val recentRpes = newestFirst
            .filter { !it.session.isDeload }
            .take(4)
            .flatMap { ws ->
                ws.exercises.flatMap { ex ->
                    ex.sets.filter { it.isCompleted && it.setType != SetType.WARMUP }.mapNotNull { it.rpe }
                }
            }
        val avgRecentRpe = recentRpes.takeIf { it.isNotEmpty() }?.average()?.toFloat()

        // Track current cycle completion for this active program
        val programSessionsOldestFirst = completedSessions
            .filter { it.session.programDayId != null && it.session.programDayId in programDayIds }
            .sortedBy { it.session.startedAt }

        val completedInCycle = linkedSetOf<String>()
        if (allDays.isNotEmpty()) {
            for (ws in programSessionsOldestFirst) {
                val dayId = ws.session.programDayId ?: continue
                if (completedInCycle.size >= allDays.size) {
                    completedInCycle.clear()
                }
                completedInCycle.add(dayId)
            }
            if (completedInCycle.size >= allDays.size) {
                completedInCycle.clear()
            }
        }

        val lastProgramDayId = newestFirst.firstOrNull { it.session.programDayId in programDayIds }?.session?.programDayId
        val nextDay = when {
            allDays.isEmpty() -> null
            else -> {
                val lastIdx = allDays.indexOfFirst { it.day.id == lastProgramDayId }
                if (lastIdx >= 0 && lastIdx + 1 < allDays.size) {
                    allDays[lastIdx + 1]
                } else {
                    allDays.firstOrNull { it.day.id !in completedInCycle } ?: allDays.first()
                }
            }
        }
        val currentWeek = nextDay?.day?.weekNumber ?: 1

        val deloadEveryWeeks = activeProgram?.program?.deloadEveryWeeks ?: 0
        val daysPerWeek = (allDays.size / totalWeeks).coerceAtLeast(1)
        val scheduledDeloadHit = deloadEveryWeeks > 0 && sessionsSinceDeload >= deloadEveryWeeks * daysPerWeek
        val fatigueDeloadHit = sessionsSinceDeload >= 6 && (avgRecentRpe ?: 0f) >= 9.0f

        return MesocycleStatus(
            totalDaysInCycle = allDays.size,
            completedDayIdsInCycle = completedInCycle,
            currentWeek = currentWeek,
            totalWeeks = totalWeeks,
            nextSuggestedDay = nextDay,
            sessionsSinceLastDeload = sessionsSinceDeload,
            avgRecentRpe = avgRecentRpe,
            deloadRecommended = scheduledDeloadHit || fatigueDeloadHit
        )
    }

    fun evaluateReadiness(sleep: Int, energy: Int, recovery: Int): ReadinessEvaluation {
        val s = sleep.coerceIn(1, 5)
        val e = energy.coerceIn(1, 5)
        val r = recovery.coerceIn(1, 5)
        val pct = (((s + e + r) / 15f) * 100f).roundToInt().coerceIn(20, 100)
        return when {
            pct >= 80 -> ReadinessEvaluation(pct, ReadinessTier.HIGH, 1.0f, 0f, false)
            pct >= 60 -> ReadinessEvaluation(pct, ReadinessTier.NORMAL, 1.0f, 0f, false)
            pct >= 40 -> ReadinessEvaluation(pct, ReadinessTier.LOW, 0.95f, -1.0f, false)
            else -> ReadinessEvaluation(pct, ReadinessTier.FATIGUED, 0.85f, -1.5f, true)
        }
    }

    private fun expandPrimaryTargets(primary: MuscleGroup): Set<MuscleGroup> = when (primary) {
        MuscleGroup.FULL_BODY -> setOf(MuscleGroup.CHEST, MuscleGroup.BACK, MuscleGroup.LEGS, MuscleGroup.GLUTES, MuscleGroup.SHOULDERS, MuscleGroup.CORE)
        MuscleGroup.CARDIO -> emptySet()
        else -> setOf(primary)
    }

    private fun parseSecondaryMuscles(csv: String): Set<MuscleGroup> {
        if (csv.isBlank()) return emptySet()
        val low = csv.lowercase()
        return buildSet {
            if ("груд" in low || "chest" in low || "pec" in low) add(MuscleGroup.CHEST)
            if ("спин" in low || "широч" in low || "трапец" in low || "поясниц" in low || "back" in low || "lat" in low || "trap" in low) add(MuscleGroup.BACK)
            if ("ног" in low || "квадр" in low || "бицепс бедра" in low || "икр" in low || "quad" in low || "hamstring" in low || "calv" in low) add(MuscleGroup.LEGS)
            if ("ягодиц" in low || "glute" in low) add(MuscleGroup.GLUTES)
            if ("дельт" in low || "плеч" in low || "shoulder" in low) add(MuscleGroup.SHOULDERS)
            if (("бицепс" in low && "бедра" !in low) || "bicep" in low) add(MuscleGroup.BICEPS)
            if ("трицепс" in low || "tricep" in low) add(MuscleGroup.TRICEPS)
            if ("пресс" in low || "кор" in low || "abs" in low || "core" in low) add(MuscleGroup.CORE)
        }
    }
}
