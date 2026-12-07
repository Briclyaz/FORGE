package com.example.forge.domain.math

import com.example.forge.data.local.SeedCatalog
import com.example.forge.domain.model.EquipmentType
import com.example.forge.domain.model.MuscleGroup
import com.example.forge.domain.model.ProgressionType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExerciseSimilarityEngineTest {

    @Test
    fun suggestAlternativesPrioritizesSameMuscleAndAlternativeEquipmentForBusyBarbell() {
        val catalog = SeedCatalog.defaultExercises()
        val bench = catalog.first { it.id == "bench" }

        val alternatives = ExerciseSimilarityEngine.suggestAlternatives(bench, catalog, limit = 5)

        assertTrue("Expected non-empty alternatives", alternatives.isNotEmpty())
        assertTrue("Expected <= 5 alternatives", alternatives.size <= 5)
        assertFalse("Source exercise must be excluded", alternatives.any { it.id == bench.id })
        assertTrue(
            "All alternatives must target primary muscle CHEST",
            alternatives.all { it.primaryMuscle == MuscleGroup.CHEST }
        )
        assertTrue(
            "Top alternative for a barbell station should offer different equipment",
            alternatives.first().equipment != EquipmentType.BARBELL
        )
    }

    @Test
    fun doubleProgressionAutoFillIncrementsRepsThenBumpsWeightAndResetsReps() {
        val stepUpReps = ProgressionEngine.suggestNextTarget(
            previousWorkingSets = listOf(
                HistoricalSetSample(80f, 8, 8.0f),
                HistoricalSetSample(80f, 8, 8.5f)
            ),
            repMin = 8,
            repMax = 10,
            targetRpe = 8.5f,
            stepKg = 2.5f,
            progressionType = ProgressionType.DOUBLE_PROGRESSION
        )
        assertEquals(80f, stepUpReps.suggestedWeightKg, 0.01f)
        assertEquals(9, stepUpReps.suggestedReps)
        assertEquals(ProgressionReasonKind.DOUBLE_ADD_REPS, stepUpReps.reasonKind)

        val bumpWeight = ProgressionEngine.suggestNextTarget(
            previousWorkingSets = listOf(
                HistoricalSetSample(80f, 10, 8.0f),
                HistoricalSetSample(80f, 10, 8.5f)
            ),
            repMin = 8,
            repMax = 10,
            targetRpe = 8.5f,
            stepKg = 2.5f,
            progressionType = ProgressionType.DOUBLE_PROGRESSION
        )
        assertEquals(82.5f, bumpWeight.suggestedWeightKg, 0.01f)
        assertEquals(8, bumpWeight.suggestedReps)
        assertEquals(ProgressionReasonKind.DOUBLE_WEIGHT_UP, bumpWeight.reasonKind)
    }
}
