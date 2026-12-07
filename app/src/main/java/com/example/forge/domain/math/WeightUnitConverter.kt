package com.example.forge.domain.math

import com.example.forge.domain.model.WeightUnit
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Canonical storage stays in kilograms inside Room so backups and formulas stay lossless.
 * This converter handles display/input conversion and imperial plate defaults for LB mode.
 */
object WeightUnitConverter {
    const val KG_TO_LB = 2.2046226f

    val DEFAULT_LB_PLATES: List<PlateSpec> = listOf(
        PlateSpec(45f, null),
        PlateSpec(35f, null),
        PlateSpec(25f, null),
        PlateSpec(10f, null),
        PlateSpec(5f, null),
        PlateSpec(2.5f, null)
    )

    fun toDisplay(kg: Float, unit: WeightUnit): Float = when (unit) {
        WeightUnit.KG -> (kg * 100f).roundToInt() / 100f
        WeightUnit.LB -> {
            val rawLb = kg * KG_TO_LB
            // Round to nearest 0.5 lb for crisp gym display while avoiding drift
            (rawLb * 2f).roundToInt() / 2f
        }
    }

    fun fromDisplay(displayVal: Float, unit: WeightUnit): Float = when (unit) {
        WeightUnit.KG -> displayVal.coerceAtLeast(0f)
        WeightUnit.LB -> ((displayVal.coerceAtLeast(0f) / KG_TO_LB) * 100f).roundToInt() / 100f
    }

    fun formatValue(kg: Float, unit: WeightUnit): String =
        BarbellPlateSolver.formatWeightShort(toDisplay(kg, unit))

    fun formatTonnage(tonnageKg: Int, unit: WeightUnit): String = when (unit) {
        WeightUnit.KG -> tonnageKg.toString()
        WeightUnit.LB -> (tonnageKg * KG_TO_LB).roundToInt().toString()
    }

    fun displayStep(stepKg: Float, unit: WeightUnit): Float = when (unit) {
        WeightUnit.KG -> stepKg
        WeightUnit.LB -> when {
            stepKg <= 0.75f -> 1f
            stepKg <= 1.5f -> 2.5f
            stepKg <= 3f -> 5f
            else -> ((stepKg * KG_TO_LB) / 2.5f).roundToInt().coerceAtLeast(1) * 2.5f
        }
    }

    fun displayBarbell(barKg: Float, unit: WeightUnit): Float = when (unit) {
        WeightUnit.KG -> barKg
        WeightUnit.LB -> when {
            abs(barKg - 20f) < 0.6f -> 45f
            abs(barKg - 15f) < 0.6f -> 35f
            abs(barKg - 10f) < 0.6f -> 25f
            else -> ((barKg * KG_TO_LB) / 5f).roundToInt().coerceAtLeast(1) * 5f
        }
    }

    fun platesForUnit(kgPlates: List<PlateSpec>, unit: WeightUnit): List<PlateSpec> = when (unit) {
        WeightUnit.KG -> kgPlates
        WeightUnit.LB -> DEFAULT_LB_PLATES
    }
}
