package com.example.forge.domain

import com.example.forge.data.local.SeedCatalog
import com.example.forge.data.local.entity.DailyTrackerEntity
import com.example.forge.domain.export.ExportEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayInputStream
import java.util.zip.ZipInputStream

class SeedAndExportTest {

    @Test
    fun seedCatalog_hasOver120UniqueExercises_andValidProgramReferences() {
        val exercises = SeedCatalog.defaultExercises()
        assertTrue("Expected >= 120 exercises, got ${exercises.size}", exercises.size >= 120)

        val ids = exercises.map { it.id }.toSet()
        assertEquals("Exercise IDs must be unique", exercises.size, ids.size)

        val bundle = SeedCatalog.defaultPrograms()
        assertTrue(bundle.programs.size >= 5)
        for (tpl in bundle.templates) {
            assertTrue("Missing exercise ${tpl.exerciseId} referenced in template ${tpl.id}", tpl.exerciseId in ids)
        }

        // Verify user's 3-week Full-Body Cut program has all 3 weeks x 3 days = 9 days
        val cutDays = bundle.days.filter { it.programId == "prog_fullbody_cut" }
        assertEquals(9, cutDays.size)
    }

    @Test
    fun exportEngine_buildsValidXlsxZip() {
        val bytes = ExportEngine.buildXlsxBytes(
            sessions = emptyList(),
            sessionExercises = emptyList(),
            setLogs = emptyList(),
            exercisesById = emptyMap(),
            trackerDays = listOf(DailyTrackerEntity(epochDay = 20000L, bodyWeightKg = 80.5f, proteinG = 160, fatG = 60, carbsG = 180)),
            measurements = emptyList()
        )
        assertTrue(bytes.isNotEmpty())
        val entries = mutableListOf<String>()
        ZipInputStream(ByteArrayInputStream(bytes)).use { zis ->
            var entry = zis.nextEntry
            while (entry != null) {
                entries.add(entry.name)
                entry = zis.nextEntry
            }
        }
        assertTrue("[Content_Types].xml" in entries)
        assertTrue("xl/workbook.xml" in entries)
        assertTrue("xl/worksheets/sheet1.xml" in entries)
        assertTrue("xl/worksheets/sheet2.xml" in entries)
        assertTrue("xl/worksheets/sheet3.xml" in entries)
    }
}
