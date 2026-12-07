package com.example.forge.domain.export

import android.content.ClipData
import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.example.forge.data.local.entity.ExerciseEntity
import com.example.forge.data.local.entity.ProgramDayEntity
import com.example.forge.data.local.entity.ProgramEntity
import com.example.forge.data.local.entity.ProgramWithDays
import com.example.forge.data.local.entity.TemplateExerciseEntity
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File

@Serializable
data class ProgramSharePayload(
    val format: String = FORMAT_ID,
    val version: Int = 1,
    val exportedAt: Long = System.currentTimeMillis(),
    val program: ProgramEntity,
    val days: List<ProgramDayEntity>,
    val templates: List<TemplateExerciseEntity>,
    val customExercises: List<ExerciseEntity> = emptyList()
) {
    companion object {
        const val FORMAT_ID = "forge-program"
    }
}

object ProgramShareEngine {
    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    fun buildPayload(
        programWithDays: ProgramWithDays,
        allExercisesById: Map<String, ExerciseEntity>
    ): ProgramSharePayload {
        val sortedDays = programWithDays.days
            .sortedWith(compareBy<com.example.forge.data.local.entity.ProgramDayWithExercises> { it.day.weekNumber }.thenBy { it.day.dayOrder })
        val dayEntities = sortedDays.map { it.day }
        val templateEntities = sortedDays.flatMap { d ->
            d.exercises.sortedBy { it.template.orderIndex }.map { it.template }
        }
        val referencedExIds = templateEntities.map { it.exerciseId }.toSet()
        val customExercises = referencedExIds.mapNotNull { id ->
            allExercisesById[id]?.takeIf { it.isCustom }
        }
        return ProgramSharePayload(
            program = programWithDays.program.copy(isActive = false, isBuiltIn = false),
            days = dayEntities,
            templates = templateEntities,
            customExercises = customExercises
        )
    }

    fun encodeProgramJson(
        programWithDays: ProgramWithDays,
        allExercisesById: Map<String, ExerciseEntity>
    ): String = json.encodeToString(buildPayload(programWithDays, allExercisesById))

    fun decodeProgramJson(raw: String): ProgramSharePayload {
        val payload = json.decodeFromString<ProgramSharePayload>(raw)
        require(payload.format == ProgramSharePayload.FORMAT_ID) {
            "Unsupported program format: ${payload.format}"
        }
        return payload
    }

    fun shareProgramFile(
        context: Context,
        programWithDays: ProgramWithDays,
        allExercisesById: Map<String, ExerciseEntity>,
        chooserTitle: String
    ): Boolean {
        return runCatching {
            val content = encodeProgramJson(programWithDays, allExercisesById)
            val safeName = programWithDays.program.name
                .replace(Regex("[^A-Za-z0-9А-Яа-яЁё_\\-]+"), "_")
                .trim('_')
                .ifBlank { "Program" }
                .take(40)
            val sharesDir = File(context.cacheDir, "shares").apply { mkdirs() }
            val outFile = File(sharesDir, "FORGE_${safeName}.forge-program.json")
            outFile.writeText(content, Charsets.UTF_8)

            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                outFile
            )
            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/json"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "FORGE · ${programWithDays.program.name}")
                clipData = ClipData.newRawUri(outFile.name, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(sendIntent, chooserTitle).apply {
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
            true
        }.getOrDefault(false)
    }
}
