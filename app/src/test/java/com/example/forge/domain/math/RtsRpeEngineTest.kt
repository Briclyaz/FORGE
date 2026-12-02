package com.example.forge.domain.math

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RtsRpeEngineTest {

    @Test
    fun lookupPct_matchesStandardRtsValues() {
        assertEquals(1.000f, RtsRpeEngine.lookupPct(1, 10.0f), 0.001f)
        assertEquals(0.863f, RtsRpeEngine.lookupPct(5, 10.0f), 0.001f)
        assertEquals(0.739f, RtsRpeEngine.lookupPct(8, 8.0f), 0.001f)
        assertEquals(0.680f, RtsRpeEngine.lookupPct(10, 8.0f), 0.001f)
    }

    @Test
    fun lookupPct_interpolatesIntermediateRepsAndRpe() {
        val p16 = RtsRpeEngine.lookupPct(16, 8.0f)
        val p17 = RtsRpeEngine.lookupPct(17, 8.0f)
        val p18 = RtsRpeEngine.lookupPct(18, 8.0f)
        assertTrue(p17 < p16 && p17 > p18)
        assertEquals((p16 + p18) / 2f, p17, 0.002f)

        val p25 = RtsRpeEngine.lookupPct(25, 8.0f)
        assertTrue(p25 >= 0.25f && p25 < RtsRpeEngine.lookupPct(20, 8.0f))
    }

    @Test
    fun calcE1RM_and_recommendWeight_roundCorrectly() {
        val e1rm = RtsRpeEngine.calcE1RM(100f, 5, 8.0f)
        assertNotNull(e1rm)
        assertEquals(123.3f, e1rm!!, 0.2f)

        val rec = RtsRpeEngine.recommendWeight(120f, 8, 8.0f, stepKg = 2.5f, minWeightKg = 15f)
        // 120 * 0.739 = 88.68 -> rounds to 87.5 or 90.0 (nearest 2.5 is 87.5)
        assertEquals(87.5f, rec, 0.01f)
    }

    @Test
    fun rpeToRir_and_autoregulation() {
        assertEquals(2.0f, RtsRpeEngine.rpeToRir(8.0f), 0.01f)
        assertEquals(8.0f, RtsRpeEngine.rirToRpe(2.0f), 0.01f)

        assertNull(RtsRpeEngine.evaluateAutoregulation(null, 8.0f))
        assertEquals(
            AutoregulationAction.DECREASE,
            RtsRpeEngine.evaluateAutoregulation(9.0f, 8.0f)?.action
        )
        assertEquals(
            AutoregulationAction.INCREASE,
            RtsRpeEngine.evaluateAutoregulation(7.0f, 8.0f)?.action
        )
        assertEquals(
            AutoregulationAction.ON_TARGET,
            RtsRpeEngine.evaluateAutoregulation(8.0f, 8.0f)?.action
        )
    }
}
