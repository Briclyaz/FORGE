package com.example.forge.domain.export

import com.example.forge.data.local.entity.BodyMeasurementEntity
import com.example.forge.data.local.entity.DailyTrackerEntity
import com.example.forge.data.local.entity.ExerciseEntity
import com.example.forge.data.local.entity.GymProfileEntity
import com.example.forge.data.local.entity.MealPresetEntity
import com.example.forge.data.local.entity.ProgramDayEntity
import com.example.forge.data.local.entity.ProgramEntity
import com.example.forge.data.local.entity.SessionExerciseEntity
import com.example.forge.data.local.entity.SetLogEntity
import com.example.forge.data.local.entity.TemplateExerciseEntity
import com.example.forge.data.local.entity.WorkoutSessionEntity
import com.example.forge.data.preferences.UserPreferences
import com.example.forge.domain.i18n.AppLanguage
import com.example.forge.domain.i18n.StringsRegistry
import com.example.forge.domain.math.RtsRpeEngine
import com.example.forge.domain.math.WeightUnitConverter
import com.example.forge.domain.model.WeightUnit
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.ByteArrayOutputStream
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.util.Date
import java.util.Locale
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

@Serializable
data class FullBackupPayload(
    val schemaVersion: Int = 1,
    val exportedAtMillis: Long = System.currentTimeMillis(),
    val preferences: UserPreferences,
    val gymProfiles: List<GymProfileEntity>,
    val exercises: List<ExerciseEntity>,
    val programs: List<ProgramEntity>,
    val programDays: List<ProgramDayEntity>,
    val templateExercises: List<TemplateExerciseEntity>,
    val workoutSessions: List<WorkoutSessionEntity>,
    val sessionExercises: List<SessionExerciseEntity>,
    val setLogs: List<SetLogEntity>,
    val dailyTracker: List<DailyTrackerEntity>,
    val bodyMeasurements: List<BodyMeasurementEntity>,
    val mealPresets: List<MealPresetEntity> = emptyList()
)

object ExportEngine {

    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    fun encodeBackupJson(payload: FullBackupPayload): String = json.encodeToString(payload)

    fun decodeBackupJson(raw: String): FullBackupPayload = json.decodeFromString(raw)

    /**
     * Generates a valid multi-sheet Excel (.xlsx) workbook using pure OOXML + ZipOutputStream
     * with zero external dependencies, 100% offline.
     */
    fun buildXlsxBytes(
        sessions: List<WorkoutSessionEntity>,
        sessionExercises: List<SessionExerciseEntity>,
        setLogs: List<SetLogEntity>,
        exercisesById: Map<String, ExerciseEntity>,
        trackerDays: List<DailyTrackerEntity>,
        measurements: List<BodyMeasurementEntity>,
        language: AppLanguage = AppLanguage.RU,
        weightUnit: WeightUnit = WeightUnit.KG
    ): ByteArray {
        val s = StringsRegistry.get(language)
        val unitLabel = s.weightUnitShort(weightUnit)
        val dateFmt = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())
        val exBySession = sessionExercises.groupBy { it.sessionId }
        val setsByEx = setLogs.groupBy { it.sessionExerciseId }

        // Sheet 1: Workouts & Sets
        val workoutHeaders = s.export.workoutHeaders.map { h ->
            if (weightUnit == WeightUnit.LB) h.replace("(кг)", "($unitLabel)").replace("(kg)", "($unitLabel)") else h
        }
        val workoutRows = mutableListOf<List<Any>>(workoutHeaders)
        for (ws in sessions.sortedByDescending { it.startedAt }) {
            val dt = dateFmt.format(Date(ws.startedAt))
            for (se in exBySession[ws.id].orEmpty().sortedBy { it.orderIndex }) {
                val ex = exercisesById[se.exerciseId]
                val mult = ex?.unilateralMultiplier ?: 1
                for (st in setsByEx[se.id].orEmpty().sortedBy { it.setIndex }) {
                    val e1rmKg = st.rpe?.let { RtsRpeEngine.calcE1RM(st.weightKg, st.reps, it) }
                    val e1rmDisplay: Any = e1rmKg?.let { WeightUnitConverter.toDisplay(it, weightUnit) } ?: ""
                    val tonnageKg = if (st.isCompleted) (st.weightKg * st.reps * mult).toInt() else 0
                    val tonnageDisplay = if (weightUnit == WeightUnit.LB) {
                        (tonnageKg * WeightUnitConverter.KG_TO_LB).toInt()
                    } else tonnageKg
                    workoutRows.add(
                        listOf(
                            dt,
                            ws.title,
                            s.blockLabel(se.blockLabel),
                            ex?.let { s.exerciseName(it) } ?: se.exerciseId,
                            ex?.primaryMuscle?.let { s.enums.muscleGroup(it) } ?: "",
                            st.setIndex + 1,
                            s.enums.setType(st.setType),
                            WeightUnitConverter.toDisplay(st.weightKg, weightUnit),
                            st.reps,
                            st.rpe ?: "",
                            e1rmDisplay,
                            tonnageDisplay,
                            if (st.isCompleted) s.common.yes else s.common.no
                        )
                    )
                }
            }
        }

        // Sheet 2: Daily Tracker
        val trackerHeaders = s.export.trackerHeaders.map { h ->
            if (weightUnit == WeightUnit.LB) h.replace("(кг)", "($unitLabel)").replace("(kg)", "($unitLabel)") else h
        }
        val trackerRows = mutableListOf<List<Any>>(trackerHeaders)
        for (d in trackerDays.sortedByDescending { it.epochDay }) {
            val kcal = if (d.proteinG != null || d.fatG != null || d.carbsG != null) {
                (d.proteinG ?: 0) * 4 + (d.fatG ?: 0) * 9 + (d.carbsG ?: 0) * 4
            } else ""
            trackerRows.add(
                listOf(
                    LocalDate.ofEpochDay(d.epochDay).toString(),
                    d.bodyWeightKg?.let { WeightUnitConverter.toDisplay(it, weightUnit) } ?: "",
                    d.proteinG ?: "",
                    d.fatG ?: "",
                    d.carbsG ?: "",
                    kcal,
                    d.steps ?: "",
                    d.sleepHours ?: "",
                    d.waterLiters ?: "",
                    d.note
                )
            )
        }

        // Sheet 3: Body Measurements
        val measRows = mutableListOf<List<Any>>(s.export.measurementHeaders)
        for (m in measurements.sortedByDescending { it.epochDay }) {
            measRows.add(
                listOf(
                    LocalDate.ofEpochDay(m.epochDay).toString(),
                    m.label,
                    m.waistCm ?: "",
                    m.chestCm ?: "",
                    m.bicepsCm ?: "",
                    m.thighCm ?: "",
                    m.neckCm ?: "",
                    m.hipCm ?: ""
                )
            )
        }

        val sheets = listOf(
            s.export.sheetWorkouts to workoutRows,
            s.export.sheetTracker to trackerRows,
            s.export.sheetMeasurements to measRows
        )

        val baos = ByteArrayOutputStream()
        ZipOutputStream(baos).use { zip ->
            fun addEntry(path: String, content: String) {
                zip.putNextEntry(ZipEntry(path))
                zip.write(content.toByteArray(Charsets.UTF_8))
                zip.closeEntry()
            }

            val sheetTypesXml = sheets.indices.joinToString("\n") { i ->
                """<Override PartName="/xl/worksheets/sheet${i + 1}.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml"/>"""
            }
            addEntry(
                "[Content_Types].xml",
                """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
                <Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">
                  <Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/>
                  <Default Extension="xml" ContentType="application/xml"/>
                  <Override PartName="/xl/workbook.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml"/>
                  <Override PartName="/xl/styles.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.styles+xml"/>
                  $sheetTypesXml
                </Types>""".trimIndent()
            )

            addEntry(
                "_rels/.rels",
                """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
                <Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
                  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="xl/workbook.xml"/>
                </Relationships>""".trimIndent()
            )

            val sheetRels = sheets.indices.joinToString("\n") { i ->
                """<Relationship Id="rId${i + 1}" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet" Target="worksheets/sheet${i + 1}.xml"/>"""
            }
            addEntry(
                "xl/_rels/workbook.xml.rels",
                """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
                <Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
                  $sheetRels
                  <Relationship Id="rIdStyle" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/styles" Target="styles.xml"/>
                </Relationships>""".trimIndent()
            )

            val sheetsXml = sheets.mapIndexed { i, (name, _) ->
                """<sheet name="${escapeXml(name)}" sheetId="${i + 1}" r:id="rId${i + 1}"/>"""
            }.joinToString("\n")
            addEntry(
                "xl/workbook.xml",
                """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
                <workbook xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main" xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships">
                  <sheets>$sheetsXml</sheets>
                </workbook>""".trimIndent()
            )

            addEntry(
                "xl/styles.xml",
                """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
                <styleSheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">
                  <fonts count="2">
                    <font><sz val="11"/><name val="Calibri"/></font>
                    <font><b/><sz val="11"/><name val="Calibri"/></font>
                  </fonts>
                  <fills count="2"><fill><patternFill patternType="none"/></fill><fill><patternFill patternType="gray125"/></fill></fills>
                  <borders count="1"><border><left/><right/><top/><bottom/><diagonal/></border></borders>
                  <cellStyleXfs count="1"><xf numFmtId="0" fontId="0" fillId="0" borderId="0"/></cellStyleXfs>
                  <cellXfs count="2">
                    <xf numFmtId="0" fontId="0" fillId="0" borderId="0" xfId="0"/>
                    <xf numFmtId="0" fontId="1" fillId="0" borderId="0" xfId="0" applyFont="1"/>
                  </cellXfs>
                </styleSheet>""".trimIndent()
            )

            sheets.forEachIndexed { idx, (_, rows) ->
                addEntry("xl/worksheets/sheet${idx + 1}.xml", buildSheetXml(rows))
            }
        }
        return baos.toByteArray()
    }

    private fun buildSheetXml(rows: List<List<Any>>): String {
        val sb = StringBuilder()
        sb.append("""<?xml version="1.0" encoding="UTF-8" standalone="yes"?>""")
        sb.append("""<worksheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main"><sheetData>""")
        rows.forEachIndexed { rIdx, row ->
            val rowNum = rIdx + 1
            val styleAttr = if (rIdx == 0) """ s="1"""" else ""
            sb.append("""<row r="$rowNum">""")
            row.forEachIndexed { cIdx, value ->
                val ref = colRef(cIdx) + rowNum
                when (value) {
                    is Number -> sb.append("""<c r="$ref"$styleAttr><v>$value</v></c>""")
                    else -> {
                        val txt = value.toString()
                        if (txt.isNotEmpty()) {
                            sb.append("""<c r="$ref" t="inlineStr"$styleAttr><is><t>${escapeXml(txt)}</t></is></c>""")
                        }
                    }
                }
            }
            sb.append("</row>")
        }
        sb.append("</sheetData></worksheet>")
        return sb.toString()
    }

    private fun colRef(index: Int): String {
        var n = index
        val sb = StringBuilder()
        while (n >= 0) {
            sb.append(('A' + (n % 26)))
            n = n / 26 - 1
        }
        return sb.reverse().toString()
    }

    private fun escapeXml(s: String): String = buildString(s.length) {
        for (ch in s) {
            when (ch) {
                '&' -> append("&amp;")
                '<' -> append("&lt;")
                '>' -> append("&gt;")
                '"' -> append("&quot;")
                '\'' -> append("&apos;")
                else -> if (ch.code >= 0x20 || ch == '\n' || ch == '\r' || ch == '\t') append(ch)
            }
        }
    }
}
