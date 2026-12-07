package com.example.forge.domain.math

import com.example.forge.domain.model.Gender
import kotlin.math.log10
import kotlin.math.roundToInt

data class BodyCompositionResult(
    val bodyFatPct: Float,
    val leanBodyMassKg: Float,
    val fatMassKg: Float
)

data class DayNutritionSummary(
    val kcal: Int?,
    val targetKcal: Int,
    val diffKcal: Int?,
    val proteinPerKg: Float?,
    val estimatedTdee: Int,
    val estimatedDeficit: Int?,
    val estimatedFatLossGrams: Int?,
    val isFullDay: Boolean
)

object BodyMetricsEngine {

    /**
     * Gender-aware US Navy Body Fat % formula.
     * Male requires waist & neck (cm). Female requires waist, hip & neck (cm).
     */
    fun calcUSNavyBodyFat(
        gender: Gender,
        heightCm: Float,
        waistCm: Float,
        neckCm: Float,
        hipCm: Float? = null,
        bodyWeightKg: Float
    ): BodyCompositionResult? {
        if (heightCm <= 50f || waistCm <= 0f || neckCm <= 0f || bodyWeightKg <= 20f) return null

        val bf = when (gender) {
            Gender.MALE -> {
                val diff = waistCm - neckCm
                if (diff <= 1f) return null
                495.0 / (1.0324 - 0.19077 * log10(diff.toDouble()) + 0.15456 * log10(heightCm.toDouble())) - 450.0
            }
            Gender.FEMALE -> {
                val hip = hipCm ?: return null
                val sum = waistCm + hip - neckCm
                if (sum <= 1f) return null
                495.0 / (1.29579 - 0.35004 * log10(sum.toDouble()) + 0.22100 * log10(heightCm.toDouble())) - 450.0
            }
        }

        if (!bf.isFinite() || bf < 2.0 || bf > 65.0) return null
        val bfRounded = (bf * 10.0).roundToInt() / 10f
        val lbm = ((bodyWeightKg * (1.0 - bf / 100.0)) * 10.0).roundToInt() / 10f
        val fat = ((bodyWeightKg * (bf / 100.0)) * 10.0).roundToInt() / 10f
        return BodyCompositionResult(
            bodyFatPct = bfRounded,
            leanBodyMassKg = lbm,
            fatMassKg = fat
        )
    }

    /**
     * Mifflin-St Jeor BMR + activity multiplier + step expenditure estimate.
     */
    fun estimateTdee(
        gender: Gender,
        weightKg: Float,
        heightCm: Float,
        age: Int,
        isTrainingDay: Boolean,
        steps: Int
    ): Int {
        val base = 10f * weightKg + 6.25f * heightCm - 5f * age + if (gender == Gender.MALE) 5f else -161f
        val sedentary = base * 1.2f
        val trainingBonus = if (isTrainingDay) 300f else 0f
        val stepBonus = steps * 0.045f
        return (sedentary + trainingBonus + stepBonus).roundToInt()
    }

    /**
     * Moving average over up to [windowDays] recent logged entries ending on or before [targetEpochDay].
     */
    fun calcMovingTrend(
        weightsByEpochDay: Map<Long, Float>,
        targetEpochDay: Long,
        windowDays: Int = 5
    ): Float? {
        val start = targetEpochDay - (windowDays - 1)
        val vals = (start..targetEpochDay).mapNotNull { weightsByEpochDay[it] }.filter { it > 0f }
        if (vals.isEmpty()) return null
        return ((vals.average() * 100.0).roundToInt() / 100f)
    }

    fun calcKcal(proteinG: Int?, fatG: Int?, carbsG: Int?): Int =
        (proteinG ?: 0).coerceAtLeast(0) * 4 +
            (fatG ?: 0).coerceAtLeast(0) * 9 +
            (carbsG ?: 0).coerceAtLeast(0) * 4

    fun calcNutritionSummary(
        proteinG: Int?,
        fatG: Int?,
        carbsG: Int?,
        steps: Int?,
        bodyWeightKg: Float,
        targetKcal: Int,
        baseTdeeWithoutSteps: Int
    ): DayNutritionSummary {
        val hasAnyMacro = proteinG != null || fatG != null || carbsG != null
        val p = proteinG ?: 0
        val kcal = if (hasAnyMacro) calcKcal(proteinG, fatG, carbsG) else null
        val diff = kcal?.let { it - targetKcal }
        val protKg = if (hasAnyMacro && bodyWeightKg > 0f) {
            ((p / bodyWeightKg) * 100f).roundToInt() / 100f
        } else null

        val safeSteps = (steps ?: 0).coerceAtLeast(0)
        val estTdee = (baseTdeeWithoutSteps + safeSteps * 0.045f).roundToInt()
        val fullDay = kcal != null && kcal >= 1000
        val estDeficit = if (fullDay) estTdee - kcal else null
        val estFat = estDeficit?.let { (it / 7.7f).roundToInt() }

        return DayNutritionSummary(
            kcal = kcal,
            targetKcal = targetKcal,
            diffKcal = diff,
            proteinPerKg = protKg,
            estimatedTdee = estTdee,
            estimatedDeficit = estDeficit,
            estimatedFatLossGrams = estFat,
            isFullDay = fullDay
        )
    }
}
