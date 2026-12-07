package com.example.forge.worker

import android.content.Context
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.example.forge.data.preferences.UserPreferences
import java.time.Duration
import java.time.ZonedDateTime
import java.util.concurrent.TimeUnit

object ReminderScheduler {
    const val WORK_WORKOUT_REMINDER = "forge_workout_reminder"
    const val WORK_EVENING_REMINDER = "forge_evening_tracker_reminder"
    const val KEY_REMINDER_KIND = "reminder_kind"
    const val KIND_WORKOUT = "workout"
    const val KIND_EVENING = "evening"

    fun parseDaysCsv(csv: String): Set<Int> = csv
        .split(",")
        .mapNotNull { it.trim().toIntOrNull() }
        .filter { it in 1..7 }
        .toSet()

    fun formatDaysCsv(days: Set<Int>): String = days
        .filter { it in 1..7 }
        .sorted()
        .joinToString(",")

    /**
     * Computes milliseconds until the next scheduled weekday & wall-clock hour:minute strictly after [now].
     * Days use ISO numbering (1 = Monday .. 7 = Sunday).
     */
    fun computeNextWorkoutDelayMillis(
        now: ZonedDateTime,
        daysIso: Set<Int>,
        hour: Int,
        minute: Int
    ): Long? {
        if (daysIso.isEmpty()) return null
        val h = hour.coerceIn(0, 23)
        val m = minute.coerceIn(0, 59)
        for (offset in 0L..7L) {
            val candidate = now.toLocalDate()
                .plusDays(offset)
                .atTime(h, m)
                .atZone(now.zone)
            if (candidate.dayOfWeek.value in daysIso && candidate.isAfter(now.plusSeconds(30))) {
                return Duration.between(now, candidate).toMillis().coerceAtLeast(60_000L)
            }
        }
        return null
    }

    /**
     * Computes milliseconds until the next daily occurrence of [hour]:[minute] strictly after [now].
     */
    fun computeNextDailyDelayMillis(
        now: ZonedDateTime,
        hour: Int,
        minute: Int
    ): Long {
        val h = hour.coerceIn(0, 23)
        val m = minute.coerceIn(0, 59)
        var candidate = now.toLocalDate().atTime(h, m).atZone(now.zone)
        if (!candidate.isAfter(now.plusSeconds(30))) {
            candidate = candidate.plusDays(1)
        }
        return Duration.between(now, candidate).toMillis().coerceAtLeast(60_000L)
    }

    fun sync(context: Context, prefs: UserPreferences, now: ZonedDateTime = ZonedDateTime.now()) {
        val wm = WorkManager.getInstance(context)

        val workoutDays = parseDaysCsv(prefs.workoutReminderDaysCsv)
        val workoutDelay = if (prefs.workoutReminderEnabled) {
            computeNextWorkoutDelayMillis(now, workoutDays, prefs.workoutReminderHour, prefs.workoutReminderMinute)
        } else null

        if (workoutDelay != null) {
            val req = OneTimeWorkRequestBuilder<ReminderWorker>()
                .setInitialDelay(workoutDelay, TimeUnit.MILLISECONDS)
                .setInputData(Data.Builder().putString(KEY_REMINDER_KIND, KIND_WORKOUT).build())
                .build()
            wm.enqueueUniqueWork(WORK_WORKOUT_REMINDER, ExistingWorkPolicy.REPLACE, req)
        } else {
            wm.cancelUniqueWork(WORK_WORKOUT_REMINDER)
        }

        if (prefs.eveningTrackerReminderEnabled && prefs.enableNutritionTracker) {
            val eveningDelay = computeNextDailyDelayMillis(
                now,
                prefs.eveningTrackerReminderHour,
                prefs.eveningTrackerReminderMinute
            )
            val req = OneTimeWorkRequestBuilder<ReminderWorker>()
                .setInitialDelay(eveningDelay, TimeUnit.MILLISECONDS)
                .setInputData(Data.Builder().putString(KEY_REMINDER_KIND, KIND_EVENING).build())
                .build()
            wm.enqueueUniqueWork(WORK_EVENING_REMINDER, ExistingWorkPolicy.REPLACE, req)
        } else {
            wm.cancelUniqueWork(WORK_EVENING_REMINDER)
        }
    }
}
