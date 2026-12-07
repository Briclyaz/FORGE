package com.example.forge.data.local.entity

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation
import com.example.forge.domain.model.EquipmentType
import com.example.forge.domain.model.MuscleGroup
import com.example.forge.domain.model.ProgressionType
import com.example.forge.domain.model.SetType
import com.example.forge.domain.model.SplitType
import com.example.forge.domain.model.WeightMode
import kotlinx.serialization.Serializable

@Serializable
@Entity(tableName = "gym_profiles")
data class GymProfileEntity(
    @PrimaryKey val id: String,
    val name: String,
    val barbellWeightKg: Float = 20f,
    val barbellStepKg: Float = 2.5f,
    val dumbbellStepKg: Float = 2f,
    val maxDumbbellKg: Float = 40f,
    val platesJson: String, // JSON list of PlateSpec
    val isActive: Boolean = false
)

@Serializable
@Entity(tableName = "exercises")
data class ExerciseEntity(
    @PrimaryKey val id: String,
    val nameRu: String,
    val nameEn: String = "",
    val primaryMuscle: MuscleGroup,
    val secondaryMusclesCsv: String = "",
    val equipment: EquipmentType,
    val weightMode: WeightMode,
    val defaultStepKg: Float = 2.5f,
    val defaultBarKg: Float? = null, // null = inherit from active GymProfile
    val unilateralMultiplier: Int = 1,
    val instructionsRu: String = "",
    val instructionsEn: String = "",
    val personalNotes: String = "",
    val mediaKey: String? = null,
    val baseExerciseId: String? = null,
    val baseCoef: Float = 1.0f,
    val manual1RM: Float? = null,
    val personalBest1RM: Float? = null,
    val isCustom: Boolean = false,
    val isFavorite: Boolean = false
)

@Serializable
@Entity(tableName = "programs")
data class ProgramEntity(
    @PrimaryKey val id: String,
    val name: String,
    val description: String = "",
    val weeksCount: Int = 1,
    val splitType: SplitType = SplitType.CUSTOM,
    val isActive: Boolean = false,
    val isBuiltIn: Boolean = false,
    val deloadEveryWeeks: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)

@Serializable
@Entity(
    tableName = "program_days",
    foreignKeys = [
        ForeignKey(
            entity = ProgramEntity::class,
            parentColumns = ["id"],
            childColumns = ["programId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("programId")]
)
data class ProgramDayEntity(
    @PrimaryKey val id: String,
    val programId: String,
    val weekNumber: Int,
    val dayOrder: Int,
    val code: String,
    val title: String
)

@Serializable
@Entity(
    tableName = "template_exercises",
    foreignKeys = [
        ForeignKey(
            entity = ProgramDayEntity::class,
            parentColumns = ["id"],
            childColumns = ["programDayId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = ExerciseEntity::class,
            parentColumns = ["id"],
            childColumns = ["exerciseId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("programDayId"), Index("exerciseId")]
)
data class TemplateExerciseEntity(
    @PrimaryKey val id: String,
    val programDayId: String,
    val exerciseId: String,
    val orderIndex: Int,
    val supersetGroupId: String? = null,
    val blockLabel: String = "ПОДХОДЫ",
    val targetSets: Int = 3,
    val repMin: Int = 8,
    val repMax: Int = 10,
    val targetRpe: Float? = 8.0f,
    val restSeconds: Int = 90,
    val progressionType: ProgressionType = ProgressionType.DOUBLE_PROGRESSION,
    val overrideWeightKg: Float? = null,
    val notes: String = ""
)

@Serializable
@Entity(tableName = "workout_sessions")
data class WorkoutSessionEntity(
    @PrimaryKey val id: String,
    val programDayId: String? = null,
    val title: String,
    val startedAt: Long,
    val finishedAt: Long? = null,
    val isCompleted: Boolean = false,
    val gymProfileId: String? = null,
    val notes: String = "",
    val readinessScore: Int? = null,
    val isDeload: Boolean = false
)

@Serializable
@Entity(
    tableName = "session_exercises",
    foreignKeys = [
        ForeignKey(
            entity = WorkoutSessionEntity::class,
            parentColumns = ["id"],
            childColumns = ["sessionId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = ExerciseEntity::class,
            parentColumns = ["id"],
            childColumns = ["exerciseId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("sessionId"), Index("exerciseId")]
)
data class SessionExerciseEntity(
    @PrimaryKey val id: String,
    val sessionId: String,
    val exerciseId: String,
    val orderIndex: Int,
    val supersetGroupId: String? = null,
    val blockLabel: String = "",
    val restSeconds: Int = 90,
    val targetRpe: Float? = null,
    val targetRepMin: Int = 8,
    val targetRepMax: Int = 12,
    val progressionType: ProgressionType = ProgressionType.DOUBLE_PROGRESSION,
    val notes: String = ""
)

@Serializable
@Entity(
    tableName = "set_logs",
    foreignKeys = [
        ForeignKey(
            entity = SessionExerciseEntity::class,
            parentColumns = ["id"],
            childColumns = ["sessionExerciseId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("sessionExerciseId")]
)
data class SetLogEntity(
    @PrimaryKey val id: String,
    val sessionExerciseId: String,
    val setIndex: Int,
    val setType: SetType = SetType.WORKING,
    val weightKg: Float = 0f,
    val reps: Int = 0,
    val rpe: Float? = null,
    val isCompleted: Boolean = false,
    val completedAt: Long? = null
)

@Serializable
@Entity(tableName = "daily_tracker")
data class DailyTrackerEntity(
    @PrimaryKey val epochDay: Long,
    val bodyWeightKg: Float? = null,
    val proteinG: Int? = null,
    val fatG: Int? = null,
    val carbsG: Int? = null,
    val steps: Int? = null,
    val sleepHours: Float? = null,
    val waterLiters: Float? = null,
    val isTrainingDayOverride: Boolean? = null,
    val note: String = ""
)

@Serializable
@Entity(tableName = "body_measurements")
data class BodyMeasurementEntity(
    @PrimaryKey val id: String,
    val epochDay: Long,
    val label: String = "",
    val waistCm: Float? = null,
    val chestCm: Float? = null,
    val bicepsCm: Float? = null,
    val thighCm: Float? = null,
    val neckCm: Float? = null,
    val hipCm: Float? = null
)

@Serializable
@Entity(tableName = "progress_photos")
data class ProgressPhotoEntity(
    @PrimaryKey val id: String,
    val epochDay: Long,
    val poseTag: String = "FRONT", // FRONT, SIDE, BACK
    val relativePath: String,
    val note: String = "",
    val linkedWeightKg: Float? = null,
    val linkedBodyFatPct: Float? = null
)

@Serializable
@Entity(tableName = "meal_presets")
data class MealPresetEntity(
    @PrimaryKey val id: String,
    val name: String,
    val proteinG: Int,
    val fatG: Int,
    val carbsG: Int,
    val createdAt: Long = System.currentTimeMillis()
)

// Relation POJOs for rich UI rendering

data class TemplateExerciseWithInfo(
    @Embedded val template: TemplateExerciseEntity,
    @Relation(parentColumn = "exerciseId", entityColumn = "id")
    val exercise: ExerciseEntity
)

data class ProgramDayWithExercises(
    @Embedded val day: ProgramDayEntity,
    @Relation(
        entity = TemplateExerciseEntity::class,
        parentColumn = "id",
        entityColumn = "programDayId"
    )
    val exercises: List<TemplateExerciseWithInfo>
)

data class ProgramWithDays(
    @Embedded val program: ProgramEntity,
    @Relation(
        entity = ProgramDayEntity::class,
        parentColumn = "id",
        entityColumn = "programId"
    )
    val days: List<ProgramDayWithExercises>
)

data class SessionExerciseWithDetails(
    @Embedded val sessionExercise: SessionExerciseEntity,
    @Relation(parentColumn = "exerciseId", entityColumn = "id")
    val exercise: ExerciseEntity,
    @Relation(parentColumn = "id", entityColumn = "sessionExerciseId")
    val sets: List<SetLogEntity>
)

data class WorkoutSessionWithDetails(
    @Embedded val session: WorkoutSessionEntity,
    @Relation(
        entity = SessionExerciseEntity::class,
        parentColumn = "id",
        entityColumn = "sessionId"
    )
    val exercises: List<SessionExerciseWithDetails>
)
