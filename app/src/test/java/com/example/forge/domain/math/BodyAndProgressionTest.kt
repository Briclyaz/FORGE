package com.example.forge.domain.math

import com.example.forge.domain.model.Gender
import com.example.forge.domain.model.ProgressionType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BodyAndProgressionTest {

    @Test
    fun usNavy_calculatesForMaleAndFemale() {
        val male = BodyMetricsEngine.calcUSNavyBodyFat(
            gender = Gender.MALE,
            heightCm = 175f,
            waistCm = 86f,
            neckCm = 39f,
            bodyWeightKg = 82f
        )
        assertNotNull(male)
        assertTrue(male!!.bodyFatPct in 10f..25f)
        assertEquals(82f, male.leanBodyMassKg + male.fatMassKg, 0.2f)

        val femaleMissingHip = BodyMetricsEngine.calcUSNavyBodyFat(
            gender = Gender.FEMALE,
            heightCm = 165f,
            waistCm = 70f,
            neckCm = 32f,
            hipCm = null,
            bodyWeightKg = 60f
        )
        assertNull(femaleMissingHip)

        val femaleValid = BodyMetricsEngine.calcUSNavyBodyFat(
            gender = Gender.FEMALE,
            heightCm = 165f,
            waistCm = 70f,
            neckCm = 32f,
            hipCm = 96f,
            bodyWeightKg = 60f
        )
        assertNotNull(femaleValid)
        assertTrue(femaleValid!!.bodyFatPct in 15f..32f)
    }

    @Test
    fun movingTrend_averagesAvailableWindow() {
        val weights = mapOf(10L to 80.0f, 11L to 79.6f, 13L to 79.2f)
        val trend = BodyMetricsEngine.calcMovingTrend(weights, targetEpochDay = 13L, windowDays = 5)
        assertNotNull(trend)
        assertEquals(79.6f, trend!!, 0.05f)
    }

    @Test
    fun progressionEngine_doubleProgressionIncreasesWeightAtTopOfRange() {
        val prev = listOf(
            HistoricalSetSample(80f, 12, 8.0f),
            HistoricalSetSample(80f, 12, 8.5f),
            HistoricalSetSample(80f, 12, 8.5f)
        )
        val rec = ProgressionEngine.suggestNextTarget(
            previousWorkingSets = prev,
            repMin = 8,
            repMax = 12,
            targetRpe = 8.5f,
            stepKg = 2.5f,
            progressionType = ProgressionType.DOUBLE_PROGRESSION
        )
        assertEquals(82.5f, rec.suggestedWeightKg, 0.01f)
        assertEquals(8, rec.suggestedReps)
    }
}
