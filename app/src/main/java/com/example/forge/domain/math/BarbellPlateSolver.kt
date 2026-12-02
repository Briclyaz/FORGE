package com.example.forge.domain.math

import kotlinx.serialization.Serializable
import kotlin.math.abs
import kotlin.math.roundToInt

@Serializable
data class PlateSpec(
    val weightKg: Float,
    val maxPairs: Int? = null // null = unlimited pairs available
)

data class PlateLoadResult(
    val requestedTotalKg: Float,
    val actualTotalKg: Float,
    val barbellWeightKg: Float,
    val perSideKg: Float,
    val platesPerSide: List<Float>,
    val countsPerSide: Map<Float, Int>,
    val isExact: Boolean,
    val remainderPerSideKg: Float,
    val summaryRu: String
)

data class WarmupSetPlan(
    val label: String,
    val reps: Int,
    val weightKg: Float,
    val plateLoad: PlateLoadResult
)

/**
 * Solves barbell plate loading using integer quarter-kilogram units (0.25 kg)
 * to eliminate floating-point drift and support bounded plate inventories.
 */
object BarbellPlateSolver {

    val DEFAULT_PLATES: List<PlateSpec> = listOf(
        PlateSpec(25f, null),
        PlateSpec(20f, null),
        PlateSpec(15f, null),
        PlateSpec(10f, null),
        PlateSpec(5f, null),
        PlateSpec(2.5f, null),
        PlateSpec(1.25f, null)
    )

    val PROTOTYPE_GYM_PLATES: List<PlateSpec> = listOf(
        PlateSpec(20f, null),
        PlateSpec(15f, null),
        PlateSpec(10f, null),
        PlateSpec(5f, null),
        PlateSpec(2.5f, null),
        PlateSpec(1.25f, null)
    )

    private const val UNITS_PER_KG = 4 // 0.25 kg resolution

    fun solveForTotalWeight(
        targetTotalKg: Float,
        barbellWeightKg: Float,
        availablePlates: List<PlateSpec> = PROTOTYPE_GYM_PLATES
    ): PlateLoadResult {
        val barUnits = (barbellWeightKg * UNITS_PER_KG).roundToInt().coerceAtLeast(0)
        val targetUnits = (targetTotalKg * UNITS_PER_KG).roundToInt().coerceAtLeast(barUnits)
        val targetSideUnits = ((targetUnits - barUnits) / 2f).roundToInt().coerceAtLeast(0)

        val sortedSpecs = availablePlates
            .filter { it.weightKg > 0f && (it.maxPairs == null || it.maxPairs > 0) }
            .sortedByDescending { it.weightKg }

        if (targetSideUnits == 0 || sortedSpecs.isEmpty()) {
            return buildResult(
                requestedTotalKg = targetTotalKg,
                barbellWeightKg = barbellWeightKg,
                platesPerSide = emptyList(),
                targetSideUnits = targetSideUnits
            )
        }

        val unitSpecs = sortedSpecs.map {
            val u = (it.weightKg * UNITS_PER_KG).roundToInt()
            Triple(it.weightKg, u, it.maxPairs ?: (targetSideUnits / u.coerceAtLeast(1) + 1))
        }.filter { it.second > 0 }

        // Bounded search minimizing remainder first, then plate count (prefers heavier plates first)
        var bestSideUnits = 0
        var bestPlates: List<Float> = emptyList()
        var bestPlateCount = Int.MAX_VALUE

        fun search(idx: Int, currentUnits: Int, currentList: MutableList<Float>) {
            val diff = targetSideUnits - currentUnits
            val bestDiff = targetSideUnits - bestSideUnits
            if (diff < bestDiff || (diff == bestDiff && currentList.size < bestPlateCount)) {
                bestSideUnits = currentUnits
                bestPlates = currentList.toList()
                bestPlateCount = currentList.size
            }
            if (bestSideUnits == targetSideUnits && bestPlateCount <= 2) return
            if (idx >= unitSpecs.size || currentUnits == targetSideUnits) return

            // Prune if remaining max possible sum cannot beat bestSideUnits
            var maxPossible = currentUnits
            for (i in idx until unitSpecs.size) {
                maxPossible += unitSpecs[i].second * unitSpecs[i].third
            }
            if (maxPossible < bestSideUnits) return

            val (weight, unitVal, maxCnt) = unitSpecs[idx]
            val maxTake = minOf(maxCnt, (targetSideUnits - currentUnits) / unitVal)

            for (cnt in maxTake downTo 0) {
                repeat(cnt) { currentList.add(weight) }
                search(idx + 1, currentUnits + cnt * unitVal, currentList)
                repeat(cnt) { currentList.removeAt(currentList.lastIndex) }
                if (bestSideUnits == targetSideUnits && idx == 0 && cnt == maxTake) {
                    // Already found exact solution using max heaviest plates
                    break
                }
            }
        }

        search(0, 0, mutableListOf())

        return buildResult(
            requestedTotalKg = targetTotalKg,
            barbellWeightKg = barbellWeightKg,
            platesPerSide = bestPlates,
            targetSideUnits = targetSideUnits
        )
    }

    fun calcFromPlates(
        platesPerSide: List<Float>,
        barbellWeightKg: Float
    ): PlateLoadResult {
        val sorted = platesPerSide.filter { it > 0f }.sortedDescending()
        val perSide = sorted.sum()
        val total = barbellWeightKg + perSide * 2f
        val sideUnits = (perSide * UNITS_PER_KG).roundToInt()
        return buildResult(
            requestedTotalKg = total,
            barbellWeightKg = barbellWeightKg,
            platesPerSide = sorted,
            targetSideUnits = sideUnits
        )
    }

    fun buildWarmupSets(
        workWeightKg: Float,
        barbellWeightKg: Float,
        stepKg: Float = 2.5f,
        availablePlates: List<PlateSpec> = PROTOTYPE_GYM_PLATES
    ): List<WarmupSetPlan> {
        val safeWork = maxOf(barbellWeightKg, workWeightKg)
        val safeStep = if (stepKg > 0f) stepKg else 2.5f
        val roundToStep = { v: Float ->
            val r = ((v / safeStep).roundToInt() * safeStep).coerceAtLeast(barbellWeightKg)
            (r * 100f).roundToInt() / 100f
        }

        val candidates = listOf(
            Triple("Гриф", 12, barbellWeightKg),
            Triple("55%", 6, roundToStep(safeWork * 0.55f)),
            Triple("75%", 4, roundToStep(safeWork * 0.75f)),
            Triple("90%", 2, roundToStep(safeWork * 0.90f))
        )

        val result = mutableListOf<WarmupSetPlan>()
        val seenWeights = mutableSetOf<Float>()
        for ((label, reps, rawW) in candidates) {
            val solved = solveForTotalWeight(rawW, barbellWeightKg, availablePlates)
            val actualW = solved.actualTotalKg
            // Keep bar set always; skip higher warmup tiers if they collapse onto an already added weight or reach work weight
            if (label == "Гриф" || (actualW !in seenWeights && actualW < safeWork - 0.1f)) {
                seenWeights.add(actualW)
                result.add(
                    WarmupSetPlan(
                        label = label,
                        reps = reps,
                        weightKg = actualW,
                        plateLoad = solved
                    )
                )
            }
        }
        return result
    }

    private fun buildResult(
        requestedTotalKg: Float,
        barbellWeightKg: Float,
        platesPerSide: List<Float>,
        targetSideUnits: Int
    ): PlateLoadResult {
        val perSide = (platesPerSide.sum() * 100f).roundToInt() / 100f
        val actualTotal = ((barbellWeightKg + perSide * 2f) * 100f).roundToInt() / 100f
        val actualSideUnits = (perSide * UNITS_PER_KG).roundToInt()
        val remKg = ((targetSideUnits - actualSideUnits) / UNITS_PER_KG.toFloat() * 100f).roundToInt() / 100f
        val counts = linkedMapOf<Float, Int>()
        for (p in platesPerSide) {
            counts[p] = (counts[p] ?: 0) + 1
        }
        val summary = if (platesPerSide.isEmpty()) {
            "Пустой гриф"
        } else {
            counts.entries.joinToString(" + ") { (sz, cnt) ->
                val szStr = formatWeightShort(sz)
                if (cnt > 1) "$cnt×$szStr" else szStr
            } + " кг"
        }
        return PlateLoadResult(
            requestedTotalKg = requestedTotalKg,
            actualTotalKg = actualTotal,
            barbellWeightKg = barbellWeightKg,
            perSideKg = perSide,
            platesPerSide = platesPerSide,
            countsPerSide = counts,
            isExact = abs(remKg) < 0.01f,
            remainderPerSideKg = remKg,
            summaryRu = summary
        )
    }

    fun formatWeightShort(w: Float): String {
        val rounded = (w * 100f).roundToInt() / 100f
        return if (abs(rounded - rounded.roundToInt()) < 0.001f) {
            rounded.roundToInt().toString()
        } else {
            rounded.toString().trimEnd('0').trimEnd('.')
        }
    }
}
