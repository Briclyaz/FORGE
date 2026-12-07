package com.example.forge.domain.math

import com.example.forge.data.local.SeedCatalog
import com.example.forge.data.local.entity.SessionExerciseEntity
import com.example.forge.data.local.entity.SessionExerciseWithDetails
import com.example.forge.data.local.entity.SetLogEntity
import com.example.forge.data.local.entity.WorkoutSessionEntity
import com.example.forge.data.local.entity.WorkoutSessionWithDetails
import com.example.forge.domain.model.MuscleGroup
import com.example.forge.domain.model.SetType
import com.example.forge.domain.model.WeightUnit
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MuscleRecoveryAndUnitsTest {

    private val catalog = SeedCatalog.defaultExercises().associateBy { it.id }

    private fun makeSession(
        id: String,
        hoursAgo: Long,
        nowMillis: Long,
        exerciseSets: List<Pair<String, Int>>,
        rpe: Float = 8.5f,
        isDeload: Boolean = false,
        programDayId: String? = null
    ): WorkoutSessionWithDetails {
        val ts = nowMillis - hoursAgo * 3600_000L
        val session = WorkoutSessionEntity(
            id = id,
            programDayId = programDayId,
            title = "Session $id",
            startedAt = ts,
            finishedAt = ts + 3600_000L,
            isCompleted = true,
            isDeload = isDeload
        )
        val exList = exerciseSets.mapIndexed { idx, (exId, count) ->
            val ex = catalog.getValue(exId)
            val seId = "${id}_se_$idx"
            val se = SessionExerciseEntity(id = seId, sessionId = id, exerciseId = ex.id, orderIndex = idx)
            val logs = (0 until count).map { setIdx ->
                SetLogEntity(
                    id = "${seId}_s_$setIdx",
                    sessionExerciseId = seId,
                    setIndex = setIdx,
                    setType = SetType.WORKING,
                    weightKg = 80f,
                    reps = 8,
                    rpe = rpe,
                    isCompleted = true
                )
            }
            SessionExerciseWithDetails(se, ex, logs)
        }
        return WorkoutSessionWithDetails(session, exList)
    }

    @Test
    fun recoveryAndVolumeReflectEffectiveSetsAndElapsedHours() {
        val now = 1_700_000_000_000L
        val sessions = listOf(
            makeSession("s1", hoursAgo = 72, nowMillis = now, exerciseSets = listOf("bench" to 6), rpe = 8.5f),
            makeSession("s2", hoursAgo = 12, nowMillis = now, exerciseSets = listOf("bench" to 6), rpe = 9.0f)
        )

        val statuses = MuscleRecoveryEngine.analyzeRecoveryAndVolume(sessions, nowMillis = now)
        val chest = statuses.getValue(MuscleGroup.CHEST)
        val triceps = statuses.getValue(MuscleGroup.TRICEPS)
        val legs = statuses.getValue(MuscleGroup.LEGS)

        assertEquals(12f, chest.effectiveSets7d, 0.1f)
        assertEquals(VolumeZone.OPTIMAL_MAV, chest.volumeZone)
        assertTrue("Chest trained 12h ago should be fatigued (<45%)", chest.recoveryPct < 45)
        assertEquals(11, chest.hoursSinceTrained) // finishedAt = startedAt + 1h

        // Triceps is secondary on bench press -> 0.5 per set -> 6 effective sets
        assertEquals(6f, triceps.effectiveSets7d, 0.1f)
        // Untrained legs stay 100% fresh and below MEV
        assertEquals(100, legs.recoveryPct)
        assertEquals(VolumeZone.UNDER_MEV, legs.volumeZone)
    }

    @Test
    fun imbalanceEngineDetectsPushDominantOverPull() {
        val now = 1_700_000_000_000L
        val sessions = listOf(
            makeSession("s1", hoursAgo = 48, nowMillis = now, exerciseSets = listOf("bench" to 10, "bb_row" to 3))
        )
        val metrics = MuscleRecoveryEngine.analyzeImbalances(sessions, nowMillis = now)
        val pushPull = metrics.first { it.kind == ImbalanceKind.PUSH_VS_PULL }

        assertEquals(ImbalanceStatus.LEFT_DOMINANT, pushPull.status)
        assertTrue(pushPull.leftSets > pushPull.rightSets)
    }

    @Test
    fun mesocycleRecommendsDeloadAfterSustainedHighRpeSessions() {
        val now = 1_700_000_000_000L
        val highFatigueSessions = (1..6).map { i ->
            makeSession("f$i", hoursAgo = i * 48L, nowMillis = now, exerciseSets = listOf("bench" to 4), rpe = 9.5f)
        }
        val status = MuscleRecoveryEngine.analyzeMesocycle(null, highFatigueSessions)
        assertEquals(6, status.sessionsSinceLastDeload)
        assertTrue("Expected deload recommendation after 6 sessions at RPE 9.5", status.deloadRecommended)

        val evalLow = MuscleRecoveryEngine.evaluateReadiness(sleep = 2, energy = 2, recovery = 2)
        assertEquals(ReadinessTier.LOW, evalLow.tier)
        assertEquals(0.95f, evalLow.suggestedWeightMultiplier, 0.001f)
        assertFalse(evalLow.suggestDeload)

        val evalFatigued = MuscleRecoveryEngine.evaluateReadiness(sleep = 1, energy = 1, recovery = 2)
        assertEquals(ReadinessTier.FATIGUED, evalFatigued.tier)
        assertTrue(evalFatigued.suggestDeload)
    }

    @Test
    fun weightUnitConverterHandlesKgLbRoundTripAndImperialDefaults() {
        assertEquals(45f, WeightUnitConverter.displayBarbell(20f, WeightUnit.LB), 0.01f)
        assertEquals(35f, WeightUnitConverter.displayBarbell(15f, WeightUnit.LB), 0.01f)
        assertEquals(5f, WeightUnitConverter.displayStep(2.5f, WeightUnit.LB), 0.01f)

        val dispLb = WeightUnitConverter.toDisplay(100f, WeightUnit.LB)
        assertEquals(220.5f, dispLb, 0.5f)
        val backKg = WeightUnitConverter.fromDisplay(dispLb, WeightUnit.LB)
        assertEquals(100f, backKg, 0.5f)
        assertNotNull(WeightUnitConverter.platesForUnit(BarbellPlateSolver.DEFAULT_PLATES, WeightUnit.LB).find { it.weightKg == 45f })
    }
}
