package com.example.forge.data.local

import android.content.Context
import com.example.forge.data.local.entity.ExerciseEntity
import com.example.forge.domain.model.EquipmentType
import com.example.forge.domain.model.MuscleGroup
import com.example.forge.domain.model.WeightMode
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
data class SeedMediaPatch(
    val mediaKey: String? = null,
    val instructionsEn: String = ""
)

@Serializable
data class AssetExerciseDto(
    val id: String,
    val nameRu: String,
    val nameEn: String,
    val primaryMuscle: String,
    val secondaryMusclesCsv: String = "",
    val equipment: String,
    val weightMode: String,
    val defaultStepKg: Float = 2.5f,
    val unilateralMultiplier: Int = 1,
    val instructionsRu: String = "",
    val instructionsEn: String = "",
    val mediaKey: String? = null
)

@Serializable
data class AssetCatalogPayload(
    val seedMedia: Map<String, SeedMediaPatch> = emptyMap(),
    val extraExercises: List<AssetExerciseDto> = emptyList()
)

object ExerciseAssetCatalog {
    private val json = Json { ignoreUnknownKeys = true }

    fun load(context: Context): AssetCatalogPayload? {
        return runCatching {
            val raw = context.assets.open("exercises_catalog.json").bufferedReader().use { it.readText() }
            json.decodeFromString<AssetCatalogPayload>(raw)
        }.getOrNull()
    }

    fun toEntity(dto: AssetExerciseDto): ExerciseEntity? {
        val muscle = runCatching { MuscleGroup.valueOf(dto.primaryMuscle) }.getOrNull() ?: return null
        val eq = runCatching { EquipmentType.valueOf(dto.equipment) }.getOrNull() ?: return null
        val mode = runCatching { WeightMode.valueOf(dto.weightMode) }.getOrNull() ?: return null
        return ExerciseEntity(
            id = dto.id,
            nameRu = dto.nameRu,
            nameEn = dto.nameEn,
            primaryMuscle = muscle,
            secondaryMusclesCsv = dto.secondaryMusclesCsv,
            equipment = eq,
            weightMode = mode,
            defaultStepKg = dto.defaultStepKg,
            defaultBarKg = null,
            unilateralMultiplier = dto.unilateralMultiplier,
            instructionsRu = dto.instructionsRu,
            instructionsEn = dto.instructionsEn,
            mediaKey = dto.mediaKey,
            isCustom = false,
            isFavorite = false
        )
    }
}
