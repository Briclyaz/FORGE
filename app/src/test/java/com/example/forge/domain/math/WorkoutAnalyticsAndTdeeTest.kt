package com.example.forge.domain.math

import com.example.forge.data.local.SeedCatalog
import com.example.forge.data.local.entity.DailyTrackerEntity
import com.example.forge.data.local.entity.SessionExerciseEntity
import com.example.forge.data.local.entity.SessionExerciseWithDetails
import com.example.forge.data.local.entity.SetLogEntity
import com.example.forge.data.local.entity.WorkoutSessionEntity
import com.example.forge.data.local.entity.WorkoutSessionWithDetails
import com.example.forge.domain.model.SetType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.ZoneOffset

class WorkoutAnalyticsAndTdeeTest {

    private val catalog = SeedCatalog.defaultExercises().associateBy { it.id }
    private val utc = ZoneOffset.UTC

    private fun makeSessionOnDate(
        id: String,
        date: LocalDate,
        exerciseId: String = "bench",
        weightKg: Float = 80f,
        reps: Int = 8,
        setsCount: Int = 3,
        rpe: Float = 8.5f
    ): WorkoutSessionWithDetails {
        val ts = date.atTime(10, 0).toInstant(utc).toEpochMilli()
        val ex = catalog.getValue(exerciseId)
        val seId = "${id}_se"
        val session = WorkoutSessionEntity(
            id = id,
            title = "Session $id",
            startedAt = ts,
            finishedAt = ts + 3600_000L,
            isCompleted = true
        )
        val se = SessionExerciseEntity(id = seId, sessionId = id, exerciseId = ex.id, orderIndex = 0)
        val logs = (0 until setsCount).map { idx ->
            SetLogEntity(
                id = "${seId}_s$idx",
                sessionExerciseId = seId,
                setIndex = idx,
                setType = SetType.WORKING,
                weightKg = weightKg,
                reps = reps,
                rpe = rpe,
                isCompleted = true
            )
        }
        return WorkoutSessionWithDetails(session, listOf(SessionExerciseWithDetails(se, ex, logs)))
    }

    @Test
    fun heatmapProduces112MondayToSundayCellsWithIntensityLevels() {
        val today = LocalDate.of(2026, 6, 17) // Wednesday
        val sessions = listOf(
            makeSessionOnDate("light", today.minusDays(10), weightKg = 40f, reps = 8, setsCount = 2),   // 640 kg
            makeSessionOnDate("med", today.minusDays(5), weightKg = 80f, reps = 8, setsCount = 4),      // 2560 kg
            makeSessionOnDate("heavy", today.minusDays(1), weightKg = 120f, reps = 8, setsCount = 6)    // 5760 kg
        )

        val cells = WorkoutAnalyticsEngine.buildActivityHeatmap(sessions, weeksCount = 16, today = today, zone = utc)

        assertEquals(16 * 7, cells.size)
        assertEquals(DayOfWeek.MONDAY, LocalDate.ofEpochDay(cells.first().epochDay).dayOfWeek)
        assertEquals(DayOfWeek.SUNDAY, LocalDate.ofEpochDay(cells.last().epochDay).dayOfWeek)

        val lightCell = cells.first { it.epochDay == today.minusDays(10).toEpochDay() }
        val heavyCell = cells.first { it.epochDay == today.minusDays(1).toEpochDay() }
        val restCell = cells.first { it.epochDay == today.minusDays(2).toEpochDay() }

        assertEquals(0, restCell.intensityLevel)
        assertEquals(1, lightCell.sessionCount)
        assertTrue("Heavier day must have higher or equal intensity", heavyCell.intensityLevel >= lightCell.intensityLevel)
        assertEquals(3, heavyCell.intensityLevel)
    }

    @Test
    fun weeklyStreakCountsConsecutiveWeeksAndAllowsRestDays() {
        // Wednesday of a known week
        val today = LocalDate.of(2026, 6, 17)
        val thisMon = LocalDate.of(2026, 6, 15)
        val prevMon1 = thisMon.minusWeeks(1)
        val prevMon2 = thisMon.minusWeeks(2)
        // Gap at minusWeeks(3)
        // Older 3-week streak at minusWeeks(4), (5), (6)
        val oldMon4 = thisMon.minusWeeks(4)
        val oldMon5 = thisMon.minusWeeks(5)
        val oldMon6 = thisMon.minusWeeks(6)

        val sessions = listOf(
            // Current week: 2 of 3 done (in progress, should NOT break previous streak!)
            makeSessionOnDate("cw1", thisMon),
            makeSessionOnDate("cw2", thisMon.plusDays(2)),
            // Last week: 3 days (Mon, Wed, Fri -> rest days Tue/Thu/Sat/Sun don't break)
            makeSessionOnDate("w1a", prevMon1),
            makeSessionOnDate("w1b", prevMon1.plusDays(2)),
            makeSessionOnDate("w1c", prevMon1.plusDays(4)),
            // 2 weeks ago: 3 days
            makeSessionOnDate("w2a", prevMon2),
            makeSessionOnDate("w2b", prevMon2.plusDays(3)),
            makeSessionOnDate("w2c", prevMon2.plusDays(5)),
            // Older 3-week streak (3 workouts/week)
            makeSessionOnDate("o4a", oldMon4), makeSessionOnDate("o4b", oldMon4.plusDays(2)), makeSessionOnDate("o4c", oldMon4.plusDays(4)),
            makeSessionOnDate("o5a", oldMon5), makeSessionOnDate("o5b", oldMon5.plusDays(2)), makeSessionOnDate("o5c", oldMon5.plusDays(4)),
            makeSessionOnDate("o6a", oldMon6), makeSessionOnDate("o6b", oldMon6.plusDays(2)), makeSessionOnDate("o6c", oldMon6.plusDays(4))
        )

        val summary = WorkoutAnalyticsEngine.computeWeeklyStreak(sessions, weeklyTargetDays = 3, today = today, zone = utc)
        assertEquals(2, summary.thisWeekDone)
        assertEquals(3, summary.weeklyTargetDays)
        assertEquals(2, summary.currentStreakWeeks)
        assertEquals(3, summary.bestStreakWeeks)

        // Adding 3rd workout this week promotes currentStreak from 2 -> 3
        val withThird = sessions + makeSessionOnDate("cw3", thisMon.plusDays(4))
        val updated = WorkoutAnalyticsEngine.computeWeeklyStreak(withThird, weeklyTargetDays = 3, today = today, zone = utc)
        assertEquals(3, updated.thisWeekDone)
        assertEquals(3, updated.currentStreakWeeks)
        assertEquals(3, updated.bestStreakWeeks)
    }

    @Test
    fun periodComparisonComputesRolling28dAndCalendarMonthDeltasAndTopGains() {
        val today = LocalDate.of(2026, 6, 20)
        val sessions = listOf(
            // Previous 28d (Apr 26..May 23) AND previous calendar month (May)
            makeSessionOnDate("p1", LocalDate.of(2026, 5, 10), exerciseId = "bench", weightKg = 80f, reps = 8, setsCount = 3),
            makeSessionOnDate("p2", LocalDate.of(2026, 5, 18), exerciseId = "squat", weightKg = 100f, reps = 5, setsCount = 3),
            // Current 28d (May 24..Jun 20) AND current calendar month (June)
            makeSessionOnDate("c1", LocalDate.of(2026, 6, 5), exerciseId = "bench", weightKg = 90f, reps = 8, setsCount = 4),
            makeSessionOnDate("c2", LocalDate.of(2026, 6, 10), exerciseId = "squat", weightKg = 105f, reps = 5, setsCount = 4),
            makeSessionOnDate("c3", LocalDate.of(2026, 6, 18), exerciseId = "bench", weightKg = 95f, reps = 8, setsCount = 4)
        )
        val tracker = listOf(
            DailyTrackerEntity(epochDay = LocalDate.of(2026, 5, 12).toEpochDay(), bodyWeightKg = 82.0f),
            DailyTrackerEntity(epochDay = LocalDate.of(2026, 6, 15).toEpochDay(), bodyWeightKg = 80.5f)
        )

        val report28 = WorkoutAnalyticsEngine.comparePeriods(sessions, tracker, ComparisonWindow.ROLLING_28D, today = today, zone = utc)
        assertEquals(3, report28.currentWorkouts)
        assertEquals(2, report28.previousWorkouts)
        assertTrue(report28.currentTonnageKg > report28.previousTonnageKg)

        val reportMonth = WorkoutAnalyticsEngine.comparePeriods(sessions, tracker, ComparisonWindow.CALENDAR_MONTH, today = today, zone = utc)
        assertEquals(3, reportMonth.currentWorkouts)
        assertEquals(2, reportMonth.previousWorkouts)
        assertEquals(12, reportMonth.currentSets)
        assertEquals(6, reportMonth.previousSets)
        assertNotNull(reportMonth.avgBodyWeightCurrentKg)
        assertNotNull(reportMonth.avgBodyWeightPreviousKg)
        assertEquals(80.5f, reportMonth.avgBodyWeightCurrentKg!!, 0.01f)
        assertEquals(82.0f, reportMonth.avgBodyWeightPreviousKg!!, 0.01f)
        assertEquals(2, reportMonth.topE1rmGains.size)
        assertEquals("bench", reportMonth.topE1rmGains.first().exerciseId)
        assertTrue("Bench e1RM delta should be positive", reportMonth.topE1rmGains.first().deltaKg > 10f)
    }

    @Test
    fun adaptiveTdeeRequiresMinimumLoggedDaysAndSpan() {
        val today = LocalDate.of(2026, 6, 20).toEpochDay()
        val shortData = (0..4).map { offset ->
            DailyTrackerEntity(
                epochDay = today - offset,
                bodyWeightKg = 80f,
                proteinG = 160,
                fatG = 60,
                carbsG = 220
            )
        }
        val report = AdaptiveTdeeEngine.evaluate(
            trackerDays = shortData,
            currentTrainTargetKcal = 2400,
            currentRestTargetKcal = 2100,
            currentTrainBaseTdee = 2700,
            currentRestBaseTdee = 2400,
            todayEpochDay = today
        )
        assertFalse(report.hasEnoughData)
        assertEquals(5, report.loggedIntakeDays)
    }

    @Test
    fun adaptiveTdeeEstimatesRealExpenditureAndClampsStepTo250Kcal() {
        val today = LocalDate.of(2026, 6, 20).toEpochDay()
        // 15 days span (day -14 to day 0), eating 2400 kcal/day (P=160, F=60, C=305 -> 640+540+1220=2400)
        // Weight drops steadily by 1.0 kg over 14 days (~550 kcal/day deficit => real TDEE ≈ 2950 kcal)
        val entries = (0..14).map { i ->
            val ep = today - 14 + i
            val w = 81.0f - (i / 14f) * 1.0f
            DailyTrackerEntity(
                epochDay = ep,
                bodyWeightKg = w,
                proteinG = 160,
                fatG = 60,
                carbsG = 305
            )
        }

        val report = AdaptiveTdeeEngine.evaluate(
            trackerDays = entries,
            currentTrainTargetKcal = 2200,
            currentRestTargetKcal = 2000,
            currentTrainBaseTdee = 2600,
            currentRestBaseTdee = 2400,
            todayEpochDay = today
        )

        assertTrue(report.hasEnoughData)
        assertEquals(2400, report.avgIntakeKcal)
        assertTrue("Real TDEE should be higher than 2500 base", report.estimatedRealTdee >= 2800)
        assertEquals(250, report.suggestedDeltaKcal) // Clamped to +250 max step
        assertEquals(2450, report.recommendedTrainKcal)
        assertEquals(2250, report.recommendedRestKcal)

        // When base TDEE already matches real TDEE closely -> suggestedDelta = 0
        val onTrack = AdaptiveTdeeEngine.evaluate(
            trackerDays = entries,
            currentTrainTargetKcal = 2400,
            currentRestTargetKcal = 2200,
            currentTrainBaseTdee = report.estimatedRealTdee,
            currentRestBaseTdee = report.estimatedRealTdee,
            todayEpochDay = today
        )
        assertTrue(onTrack.hasEnoughData)
        assertEquals(0, onTrack.suggestedDeltaKcal)
    }
}
