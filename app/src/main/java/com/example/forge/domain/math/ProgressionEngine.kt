package com.example.forge.domain.math

import com.example.forge.domain.model.ProgressionType
import kotlin.math.roundToInt

data class HistoricalSetSample(
    val weightKg: Float,
    val reps: Int,
    val rpe: Float?
)

enum class ProgressionReasonKind {
    FROM_1RM_RPE,
    FIRST_WORKOUT,
    DOUBLE_WEIGHT_UP,
    DOUBLE_ADD_REPS,
    LINEAR_WEIGHT_UP,
    LINEAR_HOLD,
    WAVE_INCREASE,
    WAVE_DECREASE,
    WAVE_HOLD,
    PERCENT_1RM
}

data class ProgressionRecommendation(
    val suggestedWeightKg: Float,
    val suggestedReps: Int,
    val reasonRu: String,
    val reasonKind: ProgressionReasonKind = ProgressionReasonKind.FIRST_WORKOUT,
    val stepDeltaKg: Float = 0f,
    val repCap: Int = 0
)

object ProgressionEngine {

    /**
     * Suggests next session weight & reps based on previous working sets and progression model.
     */
    fun suggestNextTarget(
        previousWorkingSets: List<HistoricalSetSample>,
        repMin: Int,
        repMax: Int,
        targetRpe: Float?,
        stepKg: Float,
        progressionType: ProgressionType,
        derivedOneRepMax: Float? = null
    ): ProgressionRecommendation {
        val safeStep = if (stepKg > 0f) stepKg else 2.5f
        val roundWeight = { w: Float -> ((w / safeStep).roundToInt() * safeStep).coerceAtLeast(0f) }

        if (previousWorkingSets.isEmpty()) {
            val baseWeight = if (derivedOneRepMax != null && derivedOneRepMax > 0f && targetRpe != null) {
                RtsRpeEngine.recommendWeight(derivedOneRepMax, repMin, targetRpe, safeStep)
            } else 0f
            return ProgressionRecommendation(
                suggestedWeightKg = baseWeight,
                suggestedReps = repMin,
                reasonRu = if (baseWeight > 0f) "Расчёт по ПМ и RPE" else "Первая тренировка",
                reasonKind = if (baseWeight > 0f) ProgressionReasonKind.FROM_1RM_RPE else ProgressionReasonKind.FIRST_WORKOUT
            )
        }

        val lastWeight = previousWorkingSets.maxOf { it.weightKg }
        val minRepsDone = previousWorkingSets.minOf { it.reps }
        val avgRpeDone = previousWorkingSets.mapNotNull { it.rpe }.takeIf { it.isNotEmpty() }?.average()?.toFloat()

        return when (progressionType) {
            ProgressionType.DOUBLE_PROGRESSION -> {
                if (minRepsDone >= repMax && (targetRpe == null || avgRpeDone == null || avgRpeDone <= targetRpe + 0.5f)) {
                    ProgressionRecommendation(
                        suggestedWeightKg = roundWeight(lastWeight + safeStep),
                        suggestedReps = repMin,
                        reasonRu = "Все подходы ≥$repMax повт. → +${BarbellPlateSolver.formatWeightShort(safeStep)} кг",
                        reasonKind = ProgressionReasonKind.DOUBLE_WEIGHT_UP,
                        stepDeltaKg = safeStep,
                        repCap = repMax
                    )
                } else {
                    ProgressionRecommendation(
                        suggestedWeightKg = lastWeight,
                        suggestedReps = (minRepsDone + 1).coerceIn(repMin, repMax),
                        reasonRu = "Добрать повторения к $repMax",
                        reasonKind = ProgressionReasonKind.DOUBLE_ADD_REPS,
                        repCap = repMax
                    )
                }
            }
            ProgressionType.LINEAR -> {
                if (minRepsDone >= repMin && (targetRpe == null || avgRpeDone == null || avgRpeDone < 9.5f)) {
                    ProgressionRecommendation(
                        suggestedWeightKg = roundWeight(lastWeight + safeStep),
                        suggestedReps = repMin,
                        reasonRu = "Линейный шаг +${BarbellPlateSolver.formatWeightShort(safeStep)} кг",
                        reasonKind = ProgressionReasonKind.LINEAR_WEIGHT_UP,
                        stepDeltaKg = safeStep
                    )
                } else {
                    ProgressionRecommendation(
                        suggestedWeightKg = lastWeight,
                        suggestedReps = repMin,
                        reasonRu = "Повторить прошлый вес",
                        reasonKind = ProgressionReasonKind.LINEAR_HOLD
                    )
                }
            }
            ProgressionType.WAVE_RPE -> {
                val auto = RtsRpeEngine.evaluateAutoregulation(avgRpeDone, targetRpe)
                val nextW = when (auto?.action) {
                    AutoregulationAction.INCREASE -> roundWeight(lastWeight * 1.025f)
                    AutoregulationAction.DECREASE -> roundWeight(lastWeight * 0.95f)
                    else -> lastWeight
                }
                val kind = when (auto?.action) {
                    AutoregulationAction.INCREASE -> ProgressionReasonKind.WAVE_INCREASE
                    AutoregulationAction.DECREASE -> ProgressionReasonKind.WAVE_DECREASE
                    else -> ProgressionReasonKind.WAVE_HOLD
                }
                ProgressionRecommendation(
                    suggestedWeightKg = nextW,
                    suggestedReps = repMin,
                    reasonRu = auto?.labelRu ?: "По волне RPE",
                    reasonKind = kind
                )
            }
            ProgressionType.PERCENT_1RM -> {
                val e1rm = derivedOneRepMax
                    ?: previousWorkingSets.mapNotNull { s -> s.rpe?.let { RtsRpeEngine.calcE1RM(s.weightKg, s.reps, it) } }.maxOrNull()
                val recW = if (e1rm != null && targetRpe != null) {
                    RtsRpeEngine.recommendWeight(e1rm, repMin, targetRpe, safeStep)
                } else lastWeight
                ProgressionRecommendation(
                    suggestedWeightKg = recW,
                    suggestedReps = repMin,
                    reasonRu = "От расчётного 1RM",
                    reasonKind = ProgressionReasonKind.PERCENT_1RM
                )
            }
        }
    }
}
