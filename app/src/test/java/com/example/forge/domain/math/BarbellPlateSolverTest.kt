package com.example.forge.domain.math

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BarbellPlateSolverTest {

    @Test
    fun solveForTotalWeight_exact15kgBarbell() {
        val res = BarbellPlateSolver.solveForTotalWeight(
            targetTotalKg = 85f,
            barbellWeightKg = 15f,
            availablePlates = BarbellPlateSolver.PROTOTYPE_GYM_PLATES
        )
        assertTrue(res.isExact)
        assertEquals(35f, res.perSideKg, 0.01f)
        assertEquals(listOf(20f, 15f), res.platesPerSide)
        assertEquals("20 + 15 кг", res.summaryRu)
    }

    @Test
    fun solveForTotalWeight_respectsLimitedPairs() {
        val limitedPlates = listOf(
            PlateSpec(20f, maxPairs = 1),
            PlateSpec(10f, maxPairs = 2),
            PlateSpec(5f, maxPairs = 2)
        )
        // Target 115 kg on 15 kg bar => 50 kg per side => 1x20 + 2x10 + 2x5 = 50 kg
        val res = BarbellPlateSolver.solveForTotalWeight(115f, 15f, limitedPlates)
        assertTrue(res.isExact)
        assertEquals(50f, res.perSideKg, 0.01f)
        assertEquals(listOf(20f, 10f, 10f, 5f, 5f), res.platesPerSide)

        // Target 135 kg (60/side) exceeds max 50/side => closest achievable 115 kg
        val capped = BarbellPlateSolver.solveForTotalWeight(135f, 15f, limitedPlates)
        assertFalse(capped.isExact)
        assertEquals(115f, capped.actualTotalKg, 0.01f)
    }

    @Test
    fun calcFromPlates_reverseMode() {
        val res = BarbellPlateSolver.calcFromPlates(listOf(20f, 10f, 2.5f), 20f)
        assertEquals(32.5f, res.perSideKg, 0.01f)
        assertEquals(85f, res.actualTotalKg, 0.01f)
    }

    @Test
    fun buildWarmupSets_deduplicatesLightBarbellWeights() {
        val sets = BarbellPlateSolver.buildWarmupSets(25f, 20f, 2.5f)
        // Bar (20 kg) is kept; 55% (13.75->20) & 75% (18.75->20) & 90% (22.5)
        assertEquals(20f, sets.first().weightKg, 0.01f)
        assertEquals(sets.map { it.weightKg }.distinct().size, sets.size)
    }
}
