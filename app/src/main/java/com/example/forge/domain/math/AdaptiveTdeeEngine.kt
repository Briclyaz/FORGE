package com.example.forge.domain.math

import com.example.forge.data.local.entity.DailyTrackerEntity
import java.time.LocalDate
import kotlin.math.abs
import kotlin.math.roundToInt

data class AdaptiveTdeeReport(
    val hasEnoughData: Boolean,
    val loggedIntakeDays: Int,
    val weighInsCount: Int,
    val minRequiredDays: Int = 7,
    val avgIntakeKcal: Int = 0,
    val weightChangeKg: Float = 0f,
    val estimatedRealTdee: Int = 0,
    val currentBaseTdee: Int = 0,
    val suggestedDeltaKcal: Int = 0,
    val recommendedTrainKcal: Int = 0,
    val recommendedRestKcal: Int = 0
)

/**
 * Estimates real-world TDEE from 14–21 days of actual calorie intake and smoothed scale weight trend:
 *   Real TDEE ≈ avgIntake - (deltaSmoothedWeightKg * 7700 / spanDays)
 */
object AdaptiveTdeeEngine {

    private const val KCAL_PER_KG_TISSUE = 7700f
    private const val WINDOW_DAYS = 21L
    private const val MIN_INTAKE_DAYS = 7
    private const val MIN_WEIGH_INS = 6
    private const val MIN_SPAN_DAYS = 10

    fun evaluate(
        trackerDays: List<DailyTrackerEntity>,
        currentTrainTargetKcal: Int,
        currentRestTargetKcal: Int,
        currentTrainBaseTdee: Int,
        currentRestBaseTdee: Int,
        todayEpochDay: Long = LocalDate.now().toEpochDay()
    ): AdaptiveTdeeReport {
        val windowStart = todayEpochDay - WINDOW_DAYS + 1
        val recent = trackerDays
            .filter { it.epochDay in windowStart..todayEpochDay }
            .sortedBy { it.epochDay }

        val intakeEntries = recent.mapNotNull { day ->
            val kcal = BodyMetricsEngine.calcKcal(day.proteinG, day.fatG, day.carbsG)
            if (kcal >= 800) day.epochDay to kcal else null
        }
        val weightEntries = recent.mapNotNull { day ->
            day.bodyWeightKg?.takeIf { it > 30f }?.let { day.epochDay to it }
        }

        val currentAvgBaseTdee = ((currentTrainBaseTdee + currentRestBaseTdee) / 2f).roundToInt()

        if (intakeEntries.size < MIN_INTAKE_DAYS || weightEntries.size < MIN_WEIGH_INS) {
            return AdaptiveTdeeReport(
                hasEnoughData = false,
                loggedIntakeDays = intakeEntries.size,
                weighInsCount = weightEntries.size,
                minRequiredDays = MIN_INTAKE_DAYS,
                currentBaseTdee = currentAvgBaseTdee
            )
        }

        val spanDays = (weightEntries.last().first - weightEntries.first().first).toInt()
        if (spanDays < MIN_SPAN_DAYS) {
            return AdaptiveTdeeReport(
                hasEnoughData = false,
                loggedIntakeDays = intakeEntries.size,
                weighInsCount = weightEntries.size,
                minRequiredDays = MIN_INTAKE_DAYS,
                currentBaseTdee = currentAvgBaseTdee
            )
        }

        // Smooth start and end scale weight by averaging up to 3 weigh-ins at each end
        val edgeCount = minOf(3, weightEntries.size / 2).coerceAtLeast(1)
        val startAvgW = weightEntries.take(edgeCount).map { it.second }.average().toFloat()
        val endAvgW = weightEntries.takeLast(edgeCount).map { it.second }.average().toFloat()
        val deltaW = ((endAvgW - startAvgW) * 100f).roundToInt() / 100f

        val avgIntake = intakeEntries.map { it.second }.average().roundToInt()
        val dailyEnergyBalance = (deltaW * KCAL_PER_KG_TISSUE) / spanDays.toFloat()
        val estimatedTdee = (avgIntake - dailyEnergyBalance).roundToInt().coerceIn(1200, 5000)

        // Compute bounded, rounded adjustment (nearest 50 kcal, max ±250 kcal per step)
        val rawDiff = estimatedTdee - currentAvgBaseTdee
        val roundedDiff = ((rawDiff / 50f).roundToInt() * 50).coerceIn(-250, 250)
        val suggestedDelta = if (abs(roundedDiff) >= 50) roundedDiff else 0

        val recTrain = (currentTrainTargetKcal + suggestedDelta).coerceIn(1200, 5500)
        val recRest = (currentRestTargetKcal + suggestedDelta).coerceIn(1200, 5500)

        return AdaptiveTdeeReport(
            hasEnoughData = true,
            loggedIntakeDays = intakeEntries.size,
            weighInsCount = weightEntries.size,
            minRequiredDays = MIN_INTAKE_DAYS,
            avgIntakeKcal = avgIntake,
            weightChangeKg = deltaW,
            estimatedRealTdee = estimatedTdee,
            currentBaseTdee = currentAvgBaseTdee,
            suggestedDeltaKcal = suggestedDelta,
            recommendedTrainKcal = recTrain,
            recommendedRestKcal = recRest
        )
    }
}
