package com.example.forge.domain.math

import kotlin.math.abs
import kotlin.math.roundToInt

enum class AutoregulationAction {
    INCREASE,
    ON_TARGET,
    DECREASE
}

data class AutoregulationResult(
    val action: AutoregulationAction,
    val labelRu: String,
    val recommendedMultiplier: Float
)

data class RepEstimateRow(
    val reps: Int,
    val weightAtRpe10: Float,
    val weightAtRpe9: Float,
    val weightAtRpe8: Float,
    val weightAtRpe7: Float
)

/**
 * Mike Tuchscherer RTS RPE Matrix with linear interpolation for intermediate reps (17, 19),
 * extension up to 30 reps / RPE 5.0, and RIR <-> RPE conversion.
 */
object RtsRpeEngine {

    val RPE_COLUMNS: List<Float> = listOf(6.0f, 6.5f, 7.0f, 7.5f, 8.0f, 8.5f, 9.0f, 9.5f, 10.0f)

    private val RTS_BASE_MATRIX: Map<Int, List<Float>> = mapOf(
        1  to listOf(0.863f, 0.878f, 0.892f, 0.907f, 0.922f, 0.939f, 0.955f, 0.978f, 1.000f),
        2  to listOf(0.837f, 0.850f, 0.863f, 0.878f, 0.892f, 0.907f, 0.922f, 0.939f, 0.955f),
        3  to listOf(0.811f, 0.824f, 0.837f, 0.850f, 0.863f, 0.878f, 0.892f, 0.907f, 0.922f),
        4  to listOf(0.786f, 0.799f, 0.811f, 0.824f, 0.837f, 0.850f, 0.863f, 0.878f, 0.892f),
        5  to listOf(0.762f, 0.774f, 0.786f, 0.799f, 0.811f, 0.824f, 0.837f, 0.850f, 0.863f),
        6  to listOf(0.739f, 0.751f, 0.762f, 0.774f, 0.786f, 0.799f, 0.811f, 0.824f, 0.837f),
        7  to listOf(0.707f, 0.723f, 0.739f, 0.751f, 0.762f, 0.774f, 0.786f, 0.799f, 0.811f),
        8  to listOf(0.680f, 0.694f, 0.707f, 0.723f, 0.739f, 0.751f, 0.762f, 0.774f, 0.786f),
        9  to listOf(0.653f, 0.667f, 0.680f, 0.694f, 0.707f, 0.723f, 0.739f, 0.751f, 0.762f),
        10 to listOf(0.626f, 0.640f, 0.653f, 0.667f, 0.680f, 0.694f, 0.707f, 0.723f, 0.739f),
        11 to listOf(0.606f, 0.620f, 0.633f, 0.647f, 0.660f, 0.674f, 0.687f, 0.701f, 0.716f),
        12 to listOf(0.586f, 0.600f, 0.613f, 0.626f, 0.640f, 0.653f, 0.667f, 0.680f, 0.694f),
        13 to listOf(0.567f, 0.580f, 0.593f, 0.606f, 0.620f, 0.633f, 0.647f, 0.660f, 0.674f),
        14 to listOf(0.547f, 0.560f, 0.573f, 0.586f, 0.600f, 0.613f, 0.626f, 0.640f, 0.653f),
        15 to listOf(0.528f, 0.541f, 0.554f, 0.567f, 0.580f, 0.593f, 0.606f, 0.620f, 0.635f),
        16 to listOf(0.510f, 0.523f, 0.536f, 0.549f, 0.562f, 0.575f, 0.588f, 0.601f, 0.615f),
        18 to listOf(0.478f, 0.490f, 0.502f, 0.515f, 0.528f, 0.541f, 0.554f, 0.567f, 0.580f),
        20 to listOf(0.448f, 0.460f, 0.472f, 0.484f, 0.496f, 0.508f, 0.520f, 0.533f, 0.546f)
    )

    private val SORTED_KEYS = RTS_BASE_MATRIX.keys.sorted()

    fun rpeToRir(rpe: Float): Float = (10f - rpe).coerceIn(0f, 5f)

    fun rirToRpe(rir: Float): Float = (10f - rir).coerceIn(5f, 10f)

    /**
     * Looks up percentage of 1RM for [reps] (1..30) and [rpe] (5.0..10.0).
     * Interpolates intermediate reps (17, 19) and RPE steps cleanly.
     */
    fun lookupPct(reps: Int, rpe: Float): Float {
        if (reps <= 0) return 0f
        val clampedReps = reps.coerceIn(1, 30)
        val clampedRpe = rpe.coerceIn(5.0f, 10.0f)

        val pctAtRep = { r: Int ->
            if (clampedRpe < 6.0f) {
                // Extend below RPE 6.0 by ~0.028 per 1.0 RPE (~0.014 per 0.5 RPE)
                val p60 = interpolateColumn(r, 6.0f)
                val p65 = interpolateColumn(r, 6.5f)
                val step = (p65 - p60).coerceAtLeast(0.012f)
                (p60 - ((6.0f - clampedRpe) / 0.5f) * step).coerceAtLeast(0.25f)
            } else {
                interpolateColumn(r, clampedRpe)
            }
        }

        return if (clampedReps <= 20) {
            pctAtRep(clampedReps)
        } else {
            // Smooth slope extrapolation beyond 20 reps (~0.014 drop per rep)
            val p18 = pctAtRep(18)
            val p20 = pctAtRep(20)
            val perRepDrop = (p18 - p20) / 2f
            (p20 - (clampedReps - 20) * perRepDrop).coerceAtLeast(0.25f)
        }
    }

    private fun interpolateColumn(reps: Int, rpe: Float): Float {
        val exactRow = RTS_BASE_MATRIX[reps]
        val row = if (exactRow != null) {
            exactRow
        } else {
            val lowerKey = SORTED_KEYS.last { it < reps }
            val upperKey = SORTED_KEYS.first { it > reps }
            val t = (reps - lowerKey).toFloat() / (upperKey - lowerKey).toFloat()
            val lowRow = RTS_BASE_MATRIX.getValue(lowerKey)
            val highRow = RTS_BASE_MATRIX.getValue(upperKey)
            lowRow.indices.map { i -> lowRow[i] + (highRow[i] - lowRow[i]) * t }
        }

        val idxFloat = ((rpe - 6.0f) / 0.5f).coerceIn(0f, (RPE_COLUMNS.size - 1).toFloat())
        val lowIdx = idxFloat.toInt()
        val highIdx = (lowIdx + 1).coerceAtMost(RPE_COLUMNS.lastIndex)
        val frac = idxFloat - lowIdx
        return row[lowIdx] + (row[highIdx] - row[lowIdx]) * frac
    }

    fun calcE1RM(weightKg: Float, reps: Int, rpe: Float): Float? {
        if (weightKg <= 0f || reps <= 0 || rpe < 5.0f) return null
        val pct = lookupPct(reps, rpe)
        if (pct <= 0f) return null
        return ((weightKg / pct) * 10f).roundToInt() / 10f
    }

    fun recommendWeight(
        oneRepMax: Float,
        targetReps: Int,
        targetRpe: Float,
        stepKg: Float = 2.5f,
        minWeightKg: Float = 0f,
        maxWeightKg: Float = Float.MAX_VALUE
    ): Float {
        if (oneRepMax <= 0f || targetReps <= 0) return minWeightKg
        val pct = lookupPct(targetReps, targetRpe)
        val raw = oneRepMax * pct
        val safeStep = if (stepKg > 0f) stepKg else 2.5f
        val rounded = (raw / safeStep).roundToInt() * safeStep
        val clamped = rounded.coerceIn(minWeightKg, maxWeightKg)
        return (clamped * 100f).roundToInt() / 100f
    }

    fun evaluateAutoregulation(actualRpe: Float?, targetRpe: Float?): AutoregulationResult? {
        if (actualRpe == null || targetRpe == null) return null
        val diff = actualRpe - targetRpe
        return when {
            diff >= 1.0f - 1e-4f -> AutoregulationResult(
                action = AutoregulationAction.DECREASE,
                labelRu = "Сбавить -5%",
                recommendedMultiplier = 0.95f
            )
            diff <= -1.0f + 1e-4f -> AutoregulationResult(
                action = AutoregulationAction.INCREASE,
                labelRu = "Добавить +2.5%",
                recommendedMultiplier = 1.025f
            )
            else -> AutoregulationResult(
                action = AutoregulationAction.ON_TARGET,
                labelRu = "В цели",
                recommendedMultiplier = 1.0f
            )
        }
    }

    fun buildRepEstimateTable(
        oneRepMax: Float,
        stepKg: Float = 2.5f,
        repList: List<Int> = listOf(1, 2, 3, 4, 5, 6, 8, 10, 12, 15)
    ): List<RepEstimateRow> {
        if (oneRepMax <= 0f) return emptyList()
        return repList.map { r ->
            RepEstimateRow(
                reps = r,
                weightAtRpe10 = recommendWeight(oneRepMax, r, 10.0f, stepKg),
                weightAtRpe9 = recommendWeight(oneRepMax, r, 9.0f, stepKg),
                weightAtRpe8 = recommendWeight(oneRepMax, r, 8.0f, stepKg),
                weightAtRpe7 = recommendWeight(oneRepMax, r, 7.0f, stepKg)
            )
        }
    }

    fun formatRpeOrRir(rpe: Float, showRir: Boolean): String {
        return if (showRir) {
            val rir = rpeToRir(rpe)
            val txt = if (abs(rir - rir.roundToInt()) < 0.05f) rir.roundToInt().toString() else String.format("%.1f", rir)
            "RIR $txt"
        } else {
            "RPE ${String.format("%.1f", rpe)}"
        }
    }
}
