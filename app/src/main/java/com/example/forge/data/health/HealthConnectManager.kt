package com.example.forge.data.health

import android.content.Context
import androidx.activity.result.contract.ActivityResultContract
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.PermissionController
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.ExerciseSessionRecord
import androidx.health.connect.client.records.SleepSessionRecord
import androidx.health.connect.client.records.StepsRecord
import androidx.health.connect.client.records.WeightRecord
import androidx.health.connect.client.records.metadata.Metadata
import androidx.health.connect.client.request.ReadRecordsRequest
import androidx.health.connect.client.time.TimeRangeFilter
import com.example.forge.data.local.entity.DailyTrackerEntity
import com.example.forge.data.local.entity.WorkoutSessionWithDetails
import com.example.forge.data.repository.GymRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import kotlin.math.roundToInt

enum class HealthConnectAvailability {
    AVAILABLE,
    NOT_INSTALLED,
    NOT_SUPPORTED
}

data class HealthSyncResult(
    val daysUpdated: Int,
    val success: Boolean
)

object HealthConnectManager {

    val REQUIRED_PERMISSIONS: Set<String> = setOf(
        HealthPermission.getReadPermission(StepsRecord::class),
        HealthPermission.getReadPermission(SleepSessionRecord::class),
        HealthPermission.getReadPermission(WeightRecord::class),
        HealthPermission.getWritePermission(ExerciseSessionRecord::class)
    )

    fun checkAvailability(context: Context): HealthConnectAvailability {
        return runCatching {
            when (HealthConnectClient.getSdkStatus(context)) {
                HealthConnectClient.SDK_AVAILABLE -> HealthConnectAvailability.AVAILABLE
                HealthConnectClient.SDK_UNAVAILABLE_PROVIDER_UPDATE_REQUIRED -> HealthConnectAvailability.NOT_INSTALLED
                else -> HealthConnectAvailability.NOT_SUPPORTED
            }
        }.getOrDefault(HealthConnectAvailability.NOT_SUPPORTED)
    }

    fun createPermissionContract(): ActivityResultContract<Set<String>, Set<String>> =
        PermissionController.createRequestPermissionResultContract()

    suspend fun hasAllPermissions(context: Context): Boolean = withContext(Dispatchers.IO) {
        if (checkAvailability(context) != HealthConnectAvailability.AVAILABLE) return@withContext false
        runCatching {
            val client = HealthConnectClient.getOrCreate(context)
            val granted = client.permissionController.getGrantedPermissions()
            granted.containsAll(REQUIRED_PERMISSIONS)
        }.getOrDefault(false)
    }

    /**
     * Imports Steps, Sleep duration, and Body Weight from Health Connect over the last [daysBack] days
     * and merges them safely into Room's [DailyTrackerEntity] without overwriting manual nutrition data.
     */
    suspend fun syncRecentDaysToTracker(
        context: Context,
        repo: GymRepository,
        daysBack: Long = 7L
    ): HealthSyncResult = withContext(Dispatchers.IO) {
        if (checkAvailability(context) != HealthConnectAvailability.AVAILABLE) {
            return@withContext HealthSyncResult(0, false)
        }
        runCatching {
            val client = HealthConnectClient.getOrCreate(context)
            val granted = client.permissionController.getGrantedPermissions()
            val zone = ZoneId.systemDefault()
            val today = LocalDate.now(zone)
            val startInstant = today.minusDays(daysBack - 1).atStartOfDay(zone).toInstant()
            val endInstant = Instant.now()
            val range = TimeRangeFilter.between(startInstant, endInstant)

            val stepsByDay = mutableMapOf<Long, Int>()
            if (HealthPermission.getReadPermission(StepsRecord::class) in granted) {
                val res = client.readRecords(ReadRecordsRequest(StepsRecord::class, timeRangeFilter = range))
                for (rec in res.records) {
                    val ep = rec.endTime.atZone(zone).toLocalDate().toEpochDay()
                    stepsByDay[ep] = (stepsByDay[ep] ?: 0) + rec.count.toInt()
                }
            }

            val sleepMinutesByDay = mutableMapOf<Long, Long>()
            if (HealthPermission.getReadPermission(SleepSessionRecord::class) in granted) {
                val res = client.readRecords(ReadRecordsRequest(SleepSessionRecord::class, timeRangeFilter = range))
                for (rec in res.records) {
                    val mins = Duration.between(rec.startTime, rec.endTime).toMinutes().coerceIn(0L, 16 * 60L)
                    if (mins > 0L) {
                        val ep = rec.endTime.atZone(zone).toLocalDate().toEpochDay()
                        sleepMinutesByDay[ep] = (sleepMinutesByDay[ep] ?: 0L) + mins
                    }
                }
            }

            val weightByDay = mutableMapOf<Long, Pair<Instant, Float>>()
            if (HealthPermission.getReadPermission(WeightRecord::class) in granted) {
                val res = client.readRecords(ReadRecordsRequest(WeightRecord::class, timeRangeFilter = range))
                for (rec in res.records) {
                    val kg = rec.weight.inKilograms.toFloat()
                    if (kg in 25f..300f) {
                        val ep = rec.time.atZone(zone).toLocalDate().toEpochDay()
                        val existing = weightByDay[ep]
                        if (existing == null || rec.time.isAfter(existing.first)) {
                            val rounded = (kg * 10f).roundToInt() / 10f
                            weightByDay[ep] = rec.time to rounded
                        }
                    }
                }
            }

            val touchedDays = (stepsByDay.keys + sleepMinutesByDay.keys + weightByDay.keys).distinct()
            if (touchedDays.isEmpty()) return@runCatching HealthSyncResult(0, true)

            val existingMap = repo.trackerDays.first().associateBy { it.epochDay }
            var updatedCount = 0

            for (ep in touchedDays) {
                val cur = existingMap[ep] ?: DailyTrackerEntity(epochDay = ep)
                val hcSteps = stepsByDay[ep]
                val hcSleepHours = sleepMinutesByDay[ep]?.let { mins ->
                    ((mins / 60f) * 10f).roundToInt() / 10f
                }
                val hcWeight = weightByDay[ep]?.second

                val mergedSteps = when {
                    hcSteps == null -> cur.steps
                    cur.steps == null -> hcSteps
                    else -> maxOf(cur.steps, hcSteps)
                }
                val mergedSleep = hcSleepHours ?: cur.sleepHours
                val mergedWeight = cur.bodyWeightKg ?: hcWeight

                val next = cur.copy(
                    steps = mergedSteps,
                    sleepHours = mergedSleep,
                    bodyWeightKg = mergedWeight
                )
                if (next != cur) {
                    repo.saveTrackerDay(next)
                    updatedCount++
                }
            }
            HealthSyncResult(updatedCount, true)
        }.getOrElse {
            HealthSyncResult(0, false)
        }
    }

    /**
     * Writes a completed FORGE strength workout as an [ExerciseSessionRecord] to Health Connect.
     */
    suspend fun writeWorkoutSession(
        context: Context,
        session: WorkoutSessionWithDetails
    ): Boolean = withContext(Dispatchers.IO) {
        if (checkAvailability(context) != HealthConnectAvailability.AVAILABLE) return@withContext false
        runCatching {
            val client = HealthConnectClient.getOrCreate(context)
            val granted = client.permissionController.getGrantedPermissions()
            if (HealthPermission.getWritePermission(ExerciseSessionRecord::class) !in granted) {
                return@runCatching false
            }

            val startInstant = Instant.ofEpochMilli(session.session.startedAt)
            val rawEnd = session.session.finishedAt ?: System.currentTimeMillis()
            val endInstant = Instant.ofEpochMilli(maxOf(rawEnd, session.session.startedAt + 60_000L))
            val zone = ZoneId.systemDefault()
            val startOffset = zone.rules.getOffset(startInstant)
            val endOffset = zone.rules.getOffset(endInstant)

            val record = ExerciseSessionRecord(
                startTime = startInstant,
                startZoneOffset = startOffset,
                endTime = endInstant,
                endZoneOffset = endOffset,
                exerciseType = ExerciseSessionRecord.EXERCISE_TYPE_STRENGTH_TRAINING,
                title = "FORGE · ${session.session.title}",
                notes = session.session.notes.takeIf { it.isNotBlank() },
                metadata = Metadata.manualEntry()
            )
            client.insertRecords(listOf(record))
            true
        }.getOrDefault(false)
    }
}
