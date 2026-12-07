package com.example.forge.domain.math

import com.example.forge.data.local.entity.ExerciseEntity
import com.example.forge.domain.model.EquipmentType
import com.example.forge.domain.model.WeightMode

/**
 * Ranks substitute exercises when swapping during a workout (e.g., busy rack or machine).
 * Prioritizes exact primary muscle match, shared secondary muscles, and alternative equipment.
 */
object ExerciseSimilarityEngine {

    private val STATION_BOUND_EQUIPMENT = setOf(
        EquipmentType.BARBELL,
        EquipmentType.SMITH,
        EquipmentType.MACHINE,
        EquipmentType.CABLE
    )

    fun suggestAlternatives(
        source: ExerciseEntity,
        catalog: List<ExerciseEntity>,
        limit: Int = 5
    ): List<ExerciseEntity> {
        if (limit <= 0) return emptyList()
        val sourceSecondary = parseTokens(source.secondaryMusclesCsv)
        val preferAlternativeEquipment = source.equipment in STATION_BOUND_EQUIPMENT

        return catalog
            .asSequence()
            .filter { it.id != source.id }
            .filter { it.primaryMuscle == source.primaryMuscle }
            .filter {
                (source.weightMode == WeightMode.CARDIO) == (it.weightMode == WeightMode.CARDIO)
            }
            .map { candidate ->
                var score = 100
                val candSecondary = parseTokens(candidate.secondaryMusclesCsv)
                val sharedSecondary = sourceSecondary.intersect(candSecondary).size
                score += sharedSecondary * 18

                if (preferAlternativeEquipment && candidate.equipment != source.equipment) {
                    score += 22
                } else if (!preferAlternativeEquipment && candidate.equipment == source.equipment) {
                    score += 10
                }

                if (source.baseExerciseId != null &&
                    (candidate.id == source.baseExerciseId || candidate.baseExerciseId == source.baseExerciseId)
                ) {
                    score += 15
                }
                if (candidate.baseExerciseId == source.id) {
                    score += 15
                }
                if (candidate.isFavorite) {
                    score += 8
                }
                candidate to score
            }
            .sortedWith(compareByDescending<Pair<ExerciseEntity, Int>> { it.second }.thenBy { it.first.nameRu })
            .take(limit)
            .map { it.first }
            .toList()
    }

    private fun parseTokens(csv: String): Set<String> =
        csv.split(',', ';', '/', '·')
            .map { it.trim().lowercase() }
            .filter { it.isNotEmpty() }
            .toSet()
}
