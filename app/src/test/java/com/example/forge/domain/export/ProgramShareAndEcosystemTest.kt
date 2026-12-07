package com.example.forge.domain.export

import com.example.forge.data.backup.AutoBackupManager
import com.example.forge.data.local.SeedCatalog
import com.example.forge.data.local.entity.ExerciseEntity
import com.example.forge.data.local.entity.ProgramDayEntity
import com.example.forge.data.local.entity.ProgramDayWithExercises
import com.example.forge.data.local.entity.ProgramEntity
import com.example.forge.data.local.entity.ProgramWithDays
import com.example.forge.data.local.entity.TemplateExerciseEntity
import com.example.forge.data.local.entity.TemplateExerciseWithInfo
import com.example.forge.domain.model.EquipmentType
import com.example.forge.domain.model.MuscleGroup
import com.example.forge.domain.model.SplitType
import com.example.forge.domain.model.WeightMode
import com.example.forge.worker.ReminderScheduler
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.ZoneOffset
import java.time.ZonedDateTime

class ProgramShareAndEcosystemTest {

    @Test
    fun programShareRoundTripPreservesDaysTemplatesAndCustomExercises() {
        val bench = SeedCatalog.defaultExercises().first { it.id == "bench" }
        val customEx = ExerciseEntity(
            id = "custom_seal_row",
            nameRu = "Тяга на горизонтальной скамье",
            nameEn = "Seal Row",
            primaryMuscle = MuscleGroup.BACK,
            equipment = EquipmentType.BARBELL,
            weightMode = WeightMode.BARBELL_TOTAL,
            isCustom = true
        )
        val allById = mapOf(bench.id to bench, customEx.id to customEx)

        val prog = ProgramEntity(
            id = "p1",
            name = "Strength 4d",
            description = "Heavy upper/lower",
            weeksCount = 4,
            splitType = SplitType.UPPER_LOWER,
            isActive = true,
            isBuiltIn = false
        )
        val day1 = ProgramDayEntity(id = "d1", programId = "p1", weekNumber = 1, dayOrder = 1, code = "A", title = "Upper")
        val tpl1 = TemplateExerciseEntity(id = "t1", programDayId = "d1", exerciseId = bench.id, orderIndex = 0, targetSets = 4, repMin = 5, repMax = 5)
        val tpl2 = TemplateExerciseEntity(id = "t2", programDayId = "d1", exerciseId = customEx.id, orderIndex = 1, targetSets = 3, repMin = 8, repMax = 10)

        val tree = ProgramWithDays(
            program = prog,
            days = listOf(
                ProgramDayWithExercises(
                    day = day1,
                    exercises = listOf(
                        TemplateExerciseWithInfo(tpl1, bench),
                        TemplateExerciseWithInfo(tpl2, customEx)
                    )
                )
            )
        )

        val encoded = ProgramShareEngine.encodeProgramJson(tree, allById)
        val decoded = ProgramShareEngine.decodeProgramJson(encoded)

        assertEquals(ProgramSharePayload.FORMAT_ID, decoded.format)
        assertEquals("Strength 4d", decoded.program.name)
        assertEquals(1, decoded.days.size)
        assertEquals(2, decoded.templates.size)
        // Only custom exercise is bundled; built-in bench is matched by ID
        assertEquals(1, decoded.customExercises.size)
        assertEquals("custom_seal_row", decoded.customExercises.first().id)
    }

    @Test
    fun autoBackupRotationKeepsNewestFourCopiesAndDeletesOlderOnes() {
        val names = listOf(
            "FORGE_AutoBackup_2026-05-01.json",
            "FORGE_AutoBackup_2026-05-08.json",
            "FORGE_AutoBackup_2026-05-15.json",
            "FORGE_AutoBackup_2026-05-22.json",
            "FORGE_AutoBackup_2026-05-29.json",
            "FORGE_AutoBackup_2026-06-05.json",
            "Unrelated_Notes.txt"
        )
        val toDelete = AutoBackupManager.selectFilesToDeleteForRotation(names, keepCount = 4)
        assertEquals(
            listOf("FORGE_AutoBackup_2026-05-08.json", "FORGE_AutoBackup_2026-05-01.json"),
            toDelete
        )
    }

    @Test
    fun reminderSchedulerComputesExactNextWorkoutAndDailyDelays() {
        // Monday 2026-06-15 19:00 UTC (already past 18:00)
        val mondayEvening = ZonedDateTime.of(2026, 6, 15, 19, 0, 0, 0, ZoneOffset.UTC)
        val monWedFri = ReminderScheduler.parseDaysCsv("1,3,5")
        assertEquals(setOf(1, 3, 5), monWedFri)

        // Next scheduled workout is Wednesday 18:00 -> 47 hours away
        val nextWorkoutDelay = ReminderScheduler.computeNextWorkoutDelayMillis(mondayEvening, monWedFri, hour = 18, minute = 0)
        assertNotNull(nextWorkoutDelay)
        assertEquals(47L * 3600_000L, nextWorkoutDelay!!)

        // Empty days set -> null
        assertNull(ReminderScheduler.computeNextWorkoutDelayMillis(mondayEvening, emptySet(), 18, 0))

        // Daily evening reminder at 21:00 from 19:00 -> 2 hours away
        val eveningDelay = ReminderScheduler.computeNextDailyDelayMillis(mondayEvening, hour = 21, minute = 0)
        assertEquals(2L * 3600_000L, eveningDelay)

        // Daily evening reminder at 18:00 from 19:00 -> tomorrow 18:00 (23 hours away)
        val tomorrowDelay = ReminderScheduler.computeNextDailyDelayMillis(mondayEvening, hour = 18, minute = 0)
        assertEquals(23L * 3600_000L, tomorrowDelay)
        assertTrue(ReminderScheduler.formatDaysCsv(setOf(5, 1, 3)) == "1,3,5")
    }
}
