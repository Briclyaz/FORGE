package com.example.forge.domain.math

import com.example.forge.data.local.SeedCatalog
import com.example.forge.domain.model.ExperienceLevel
import com.example.forge.domain.model.Gender
import com.example.forge.domain.model.GymEquipmentAccess
import com.example.forge.domain.model.TrainingGoal
import org.junit.Assert.assertTrue
import org.junit.Test

class PlanGeneratorEngineTest {

    @Test
    fun generatePlan_allCombinationsReferenceValidCatalogExercises() {
        val validIds = SeedCatalog.defaultExercises().map { it.id }.toSet()

        for (goal in TrainingGoal.entries) {
            for (eq in GymEquipmentAccess.entries) {
                for (days in listOf(2, 3, 4, 5, 6)) {
                    val res = PlanGeneratorEngine.generatePlan(
                        PlanGenerationInput(
                            gender = Gender.MALE,
                            age = 27,
                            heightCm = 178f,
                            weightKg = 82f,
                            goal = goal,
                            experience = ExperienceLevel.INTERMEDIATE,
                            daysPerWeek = days,
                            equipmentAccess = eq
                        )
                    )
                    assertTrue(res.days.isNotEmpty())
                    res.days.forEach { d ->
                        assertTrue(d.exercises.isNotEmpty())
                        d.exercises.forEach { slot ->
                            assertTrue(
                                "Invalid exercise ${slot.exerciseId} for $goal / $eq",
                                slot.exerciseId in validIds
                            )
                        }
                    }
                    assertTrue(res.nutrition.trainKcal > 1200)
                    assertTrue(res.nutrition.proteinG >= 80)
                }
            }
        }
    }

    @Test
    fun estimateSafeBenchmarks_scalesByGenderAndExperience() {
        val femaleNovice = PlanGeneratorEngine.estimateSafeBenchmarks(
            PlanGenerationInput(gender = Gender.FEMALE, weightKg = 58f, experience = ExperienceLevel.BEGINNER)
        )
        val malePro = PlanGeneratorEngine.estimateSafeBenchmarks(
            PlanGenerationInput(gender = Gender.MALE, weightKg = 90f, experience = ExperienceLevel.ADVANCED)
        )
        assertTrue(femaleNovice.bench1RM in 20f..30f)
        assertTrue(malePro.bench1RM > femaleNovice.bench1RM * 3f)
    }
}
