package com.example.forge.domain.math

import com.example.forge.data.local.entity.DailyTrackerEntity
import com.example.forge.data.local.entity.ProgramWithDays
import com.example.forge.data.local.entity.WorkoutSessionWithDetails
import com.example.forge.domain.model.SetType
import com.example.forge.domain.model.WeightMode
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.TemporalAdjusters
import kotlin.math.roundToInt

data class HeatmapDayCell(
    val epochDay: Long,
    val sessionCount: Int,
    val tonnageKg: Int,
    val intensityLevel: Int // 0 = rest, 1 = light, 2 = moderate, 3 = heavy
)

data class WeeklyStreakSummary(
    val currentStreakWeeks: Int,
    val bestStreakWeeks: Int,
    val thisWeekDone: Int,
    val weeklyTargetDays: Int
)

enum class ComparisonWindow {
    ROLLING_28D,
    CALENDAR_MONTH
}

data class ExerciseE1rmGain(
    val exerciseId: String,
    val previousE1rmKg: Float,
    val currentE1rmKg: Float,
    val deltaKg: Float
)

data class PeriodComparisonReport(
    val currentWorkouts: Int,
    val previousWorkouts: Int,
    val currentTonnageKg: Int,
    val previousTonnageKg: Int,
    val currentSets: Int,
    val previousSets: Int,
    val avgBodyWeightCurrentKg: Float?,
    val avgBodyWeightPreviousKg: Float?,
    val topE1rmGains: List<ExerciseE1rmGain>
)

object WorkoutAnalyticsEngine {

    fun sessionEpochDay(startedAtMillis: Long, zone: ZoneId = ZoneId.systemDefault()): Long =
        Instant.ofEpochMilli(startedAtMillis).atZone(zone).toLocalDate().toEpochDay()

    fun sessionTonnageKg(ws: WorkoutSessionWithDetails): Int = ws.exercises.sumOf { ex ->
        val mult = ex.exercise.unilateralMultiplier
        ex.sets.sumOf { st ->
            if (st.isCompleted && ex.exercise.weightMode != WeightMode.CARDIO && st.setType != SetType.WARMUP) {
                (st.weightKg * st.reps * mult).toDouble()
            } else 0.0
        }
    }.roundToInt()

    fun sessionWorkingSets(ws: WorkoutSessionWithDetails): Int = ws.exercises.sumOf { ex ->
        ex.sets.count { it.isCompleted && it.setType != SetType.WARMUP }
    }

    /**
     * Builds a Mon..Sun aligned 16-week (112-day) activity grid ending on the Sunday of the current week.
     */
    fun buildActivityHeatmap(
        completedSessions: List<WorkoutSessionWithDetails>,
        weeksCount: Int = 16,
        today: LocalDate = LocalDate.now(),
        zone: ZoneId = ZoneId.systemDefault()
    ): List<HeatmapDayCell> {
        val currentWeekMonday = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        val startMonday = currentWeekMonday.minusWeeks((weeksCount - 1).coerceAtLeast(1).toLong())
        val endSunday = currentWeekMonday.plusDays(6)

        val byDay = completedSessions.groupBy { sessionEpochDay(it.session.startedAt, zone) }
        val nonZeroTonnages = byDay.values.map { list -> list.sumOf { sessionTonnageKg(it) } }.filter { it > 0 }.sorted()
        val p33 = nonZeroTonnages.getOrNull((nonZeroTonnages.size * 0.33).toInt()) ?: 2500
        val p66 = nonZeroTonnages.getOrNull((nonZeroTonnages.size * 0.66).toInt()) ?: 6000

        val cells = mutableListOf<HeatmapDayCell>()
        var cursor = startMonday
        while (!cursor.isAfter(endSunday)) {
            val ep = cursor.toEpochDay()
            val list = byDay[ep].orEmpty()
            val ton = list.sumOf { sessionTonnageKg(it) }
            val level = when {
                list.isEmpty() -> 0
                ton >= p66 && ton > 0 -> 3
                ton >= p33 && ton > 0 -> 2
                else -> 1
            }
            cells.add(HeatmapDayCell(ep, list.size, ton, level))
            cursor = cursor.plusDays(1)
        }
        return cells
    }

    fun inferWeeklyTargetDays(activeProgram: ProgramWithDays?): Int {
        if (activeProgram == null) return 3
        val weeks = activeProgram.program.weeksCount.coerceAtLeast(1)
        val days = activeProgram.days.size
        if (days <= 0) return 3
        return ((days.toFloat() / weeks.toFloat()).roundToInt()).coerceIn(2, 6)
    }

    /**
     * Smart weekly streak: counts consecutive ISO weeks (Mon..Sun) meeting weeklyTargetDays.
     * Rest days inside a week never break the streak; the in-progress week adds +1 once target is reached.
     */
    fun computeWeeklyStreak(
        completedSessions: List<WorkoutSessionWithDetails>,
        weeklyTargetDays: Int,
        today: LocalDate = LocalDate.now(),
        zone: ZoneId = ZoneId.systemDefault()
    ): WeeklyStreakSummary {
        val target = weeklyTargetDays.coerceIn(1, 7)
        val currentMonday = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))

        // Distinct workout days per week-start Monday
        val daysPerWeekStart = mutableMapOf<LocalDate, MutableSet<LocalDate>>()
        for (ws in completedSessions) {
            val d = Instant.ofEpochMilli(ws.session.startedAt).atZone(zone).toLocalDate()
            val mon = d.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
            daysPerWeekStart.getOrPut(mon) { mutableSetOf() }.add(d)
        }

        val thisWeekDone = daysPerWeekStart[currentMonday]?.size ?: 0
        if (daysPerWeekStart.isEmpty()) {
            return WeeklyStreakSummary(0, 0, 0, target)
        }

        // Compute current streak walking backward from last completed week (plus current week if already met)
        var currentStreak = if (thisWeekDone >= target) 1 else 0
        var weekCursor = currentMonday.minusWeeks(1)
        while ((daysPerWeekStart[weekCursor]?.size ?: 0) >= target) {
            currentStreak++
            weekCursor = weekCursor.minusWeeks(1)
        }

        // Compute all-time best streak across observed range
        val earliestMonday = daysPerWeekStart.keys.minOrNull() ?: currentMonday
        var bestStreak = currentStreak
        var running = 0
        var scan = earliestMonday
        while (!scan.isAfter(currentMonday)) {
            if ((daysPerWeekStart[scan]?.size ?: 0) >= target) {
                running++
                if (running > bestStreak) bestStreak = running
            } else if (scan.isBefore(currentMonday)) {
                running = 0
            }
            scan = scan.plusWeeks(1)
        }

        return WeeklyStreakSummary(
            currentStreakWeeks = currentStreak,
            bestStreakWeeks = bestStreak,
            thisWeekDone = thisWeekDone,
            weeklyTargetDays = target
        )
    }

    fun comparePeriods(
        completedSessions: List<WorkoutSessionWithDetails>,
        trackerDays: List<DailyTrackerEntity>,
        window: ComparisonWindow,
        today: LocalDate = LocalDate.now(),
        zone: ZoneId = ZoneId.systemDefault()
    ): PeriodComparisonReport {
        val (curStart, curEnd, prevStart, prevEnd) = when (window) {
            ComparisonWindow.ROLLING_28D -> {
                val cEnd = today
                val cStart = today.minusDays(27)
                val pEnd = cStart.minusDays(1)
                val pStart = pEnd.minusDays(27)
                Quad(cStart.toEpochDay(), cEnd.toEpochDay(), pStart.toEpochDay(), pEnd.toEpochDay())
            }
            ComparisonWindow.CALENDAR_MONTH -> {
                val cStart = today.withDayOfMonth(1)
                val cEnd = today
                val prevMonth = cStart.minusMonths(1)
                val pStart = prevMonth.withDayOfMonth(1)
                val pEnd = cStart.minusDays(1)
                Quad(cStart.toEpochDay(), cEnd.toEpochDay(), pStart.toEpochDay(), pEnd.toEpochDay())
            }
        }

        val curSessions = completedSessions.filter {
            val d = sessionEpochDay(it.session.startedAt, zone)
            d in curStart..curEnd
        }
        val prevSessions = completedSessions.filter {
            val d = sessionEpochDay(it.session.startedAt, zone)
            d in prevStart..prevEnd
        }

        fun bestE1rmByExercise(list: List<WorkoutSessionWithDetails>): Map<String, Float> {
            val map = mutableMapOf<String, Float>()
            for (ws in list) {
                for (ex in ws.exercises) {
                    if (ex.exercise.weightMode == WeightMode.CARDIO) continue
                    val best = ex.sets
                        .filter { it.isCompleted && it.setType != SetType.WARMUP && it.weightKg > 0f && it.reps > 0 }
                        .mapNotNull { st -> RtsRpeEngine.calcE1RM(st.weightKg, st.reps, st.rpe ?: 9.5f) }
                        .maxOrNull() ?: continue
                    val existing = map[ex.exercise.id]
                    if (existing == null || best > existing) {
                        map[ex.exercise.id] = best
                    }
                }
            }
            return map
        }

        val curBest = bestE1rmByExercise(curSessions)
        val prevBest = bestE1rmByExercise(prevSessions)
        val gains = curBest.mapNotNull { (exId, curVal) ->
            val prevVal = prevBest[exId] ?: return@mapNotNull null
            val delta = ((curVal - prevVal) * 10f).roundToInt() / 10f
            if (delta == 0f) return@mapNotNull null
            ExerciseE1rmGain(exId, prevVal, curVal, delta)
        }.sortedByDescending { it.deltaKg }.take(3)

        val avgBwCur = trackerDays
            .filter { it.epochDay in curStart..curEnd && it.bodyWeightKg != null }
            .mapNotNull { it.bodyWeightKg }
            .takeIf { it.isNotEmpty() }
            ?.average()?.toFloat()
        val avgBwPrev = trackerDays
            .filter { it.epochDay in prevStart..prevEnd && it.bodyWeightKg != null }
            .mapNotNull { it.bodyWeightKg }
            .takeIf { it.isNotEmpty() }
            ?.average()?.toFloat()

        return PeriodComparisonReport(
            currentWorkouts = curSessions.size,
            previousWorkouts = prevSessions.size,
            currentTonnageKg = curSessions.sumOf { sessionTonnageKg(it) },
            previousTonnageKg = prevSessions.sumOf { sessionTonnageKg(it) },
            currentSets = curSessions.sumOf { sessionWorkingSets(it) },
            previousSets = prevSessions.sumOf { sessionWorkingSets(it) },
            avgBodyWeightCurrentKg = avgBwCur,
            avgBodyWeightPreviousKg = avgBwPrev,
            topE1rmGains = gains
        )
    }

    private data class Quad(val a: Long, val b: Long, val c: Long, val d: Long)
}
