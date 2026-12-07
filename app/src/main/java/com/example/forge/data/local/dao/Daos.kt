package com.example.forge.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.forge.data.local.entity.BodyMeasurementEntity
import com.example.forge.data.local.entity.DailyTrackerEntity
import com.example.forge.data.local.entity.ExerciseEntity
import com.example.forge.data.local.entity.GymProfileEntity
import com.example.forge.data.local.entity.MealPresetEntity
import com.example.forge.data.local.entity.ProgramDayEntity
import com.example.forge.data.local.entity.ProgramEntity
import com.example.forge.data.local.entity.ProgramWithDays
import com.example.forge.data.local.entity.ProgressPhotoEntity
import com.example.forge.data.local.entity.SessionExerciseEntity
import com.example.forge.data.local.entity.SetLogEntity
import com.example.forge.data.local.entity.TemplateExerciseEntity
import com.example.forge.data.local.entity.WorkoutSessionEntity
import com.example.forge.data.local.entity.WorkoutSessionWithDetails
import kotlinx.coroutines.flow.Flow

@Dao
interface GymProfileDao {
    @Query("SELECT * FROM gym_profiles ORDER BY isActive DESC, name ASC")
    fun observeAll(): Flow<List<GymProfileEntity>>

    @Query("SELECT * FROM gym_profiles WHERE isActive = 1 LIMIT 1")
    fun observeActive(): Flow<GymProfileEntity?>

    @Query("SELECT * FROM gym_profiles")
    suspend fun getAll(): List<GymProfileEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(profile: GymProfileEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(profiles: List<GymProfileEntity>)

    @Query("UPDATE gym_profiles SET isActive = (id = :id)")
    suspend fun setActive(id: String)

    @Query("DELETE FROM gym_profiles WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Dao
interface ExerciseDao {
    @Query("SELECT * FROM exercises ORDER BY isFavorite DESC, nameRu ASC")
    fun observeAll(): Flow<List<ExerciseEntity>>

    @Query("SELECT * FROM exercises")
    suspend fun getAll(): List<ExerciseEntity>

    @Query("SELECT * FROM exercises WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): ExerciseEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(exercise: ExerciseEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAllIgnore(exercises: List<ExerciseEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(exercises: List<ExerciseEntity>)

    @Query("UPDATE exercises SET isFavorite = NOT isFavorite WHERE id = :id")
    suspend fun toggleFavorite(id: String)

    @Query("UPDATE exercises SET manual1RM = :oneRm WHERE id = :id")
    suspend fun updateManual1RM(id: String, oneRm: Float?)

    @Query("UPDATE exercises SET personalBest1RM = :best1Rm WHERE id = :id")
    suspend fun updatePersonalBest(id: String, best1Rm: Float?)

    @Query("UPDATE exercises SET baseCoef = :coef WHERE id = :id")
    suspend fun updateBaseCoef(id: String, coef: Float)

    @Query("UPDATE exercises SET mediaKey = :mediaKey, instructionsEn = :instructionsEn WHERE id = :id")
    suspend fun updateMediaAndEn(id: String, mediaKey: String?, instructionsEn: String)

    @Query("UPDATE exercises SET nameRu = :nameRu, instructionsRu = :instructionsRu WHERE id = :id AND isCustom = 0")
    suspend fun updateLocalizedRu(id: String, nameRu: String, instructionsRu: String)

    @Query("UPDATE exercises SET personalNotes = :notes WHERE id = :id")
    suspend fun updatePersonalNotes(id: String, notes: String)

    @Query("DELETE FROM exercises WHERE id = :id AND isCustom = 1")
    suspend fun deleteCustom(id: String)
}

@Dao
interface ProgramDao {
    @Transaction
    @Query("SELECT * FROM programs ORDER BY isActive DESC, createdAt DESC")
    fun observeAllWithDays(): Flow<List<ProgramWithDays>>

    @Transaction
    @Query("SELECT * FROM programs WHERE isActive = 1 LIMIT 1")
    fun observeActiveProgram(): Flow<ProgramWithDays?>

    @Query("SELECT * FROM programs")
    suspend fun getAllPrograms(): List<ProgramEntity>

    @Query("SELECT * FROM program_days")
    suspend fun getAllDays(): List<ProgramDayEntity>

    @Query("SELECT * FROM template_exercises")
    suspend fun getAllTemplates(): List<TemplateExerciseEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProgram(program: ProgramEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDays(days: List<ProgramDayEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTemplateExercises(items: List<TemplateExerciseEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTemplateExercise(item: TemplateExerciseEntity)

    @Query("UPDATE programs SET isActive = (id = :programId)")
    suspend fun setActiveProgram(programId: String)

    @Query("UPDATE programs SET deloadEveryWeeks = :weeks WHERE id = :programId")
    suspend fun updateDeloadEveryWeeks(programId: String, weeks: Int)

    @Query("DELETE FROM programs WHERE id = :programId")
    suspend fun deleteProgram(programId: String)

    @Query("DELETE FROM program_days WHERE id = :dayId")
    suspend fun deleteDay(dayId: String)

    @Query("DELETE FROM template_exercises WHERE id = :templateId")
    suspend fun deleteTemplateExercise(templateId: String)
}

@Dao
interface WorkoutDao {
    @Transaction
    @Query("SELECT * FROM workout_sessions WHERE isCompleted = 0 ORDER BY startedAt DESC LIMIT 1")
    fun observeActiveSession(): Flow<WorkoutSessionWithDetails?>

    @Transaction
    @Query("SELECT * FROM workout_sessions WHERE isCompleted = 1 ORDER BY startedAt DESC")
    fun observeCompletedSessions(): Flow<List<WorkoutSessionWithDetails>>

    @Transaction
    @Query("SELECT * FROM workout_sessions WHERE id = :sessionId LIMIT 1")
    fun observeSessionById(sessionId: String): Flow<WorkoutSessionWithDetails?>

    @Transaction
    @Query("SELECT * FROM workout_sessions WHERE id = :sessionId LIMIT 1")
    suspend fun getSessionById(sessionId: String): WorkoutSessionWithDetails?

    @Query("SELECT * FROM workout_sessions")
    suspend fun getAllSessions(): List<WorkoutSessionEntity>

    @Query("SELECT * FROM session_exercises")
    suspend fun getAllSessionExercises(): List<SessionExerciseEntity>

    @Query("SELECT * FROM set_logs")
    suspend fun getAllSetLogs(): List<SetLogEntity>

    @Transaction
    @Query(
        """
        SELECT se.* FROM session_exercises se
        INNER JOIN workout_sessions ws ON se.sessionId = ws.id
        WHERE se.exerciseId = :exerciseId AND ws.isCompleted = 1
        ORDER BY ws.startedAt DESC
        LIMIT 1
        """
    )
    suspend fun getLastCompletedSessionExercise(exerciseId: String): SessionExerciseEntity?

    @Query("SELECT * FROM set_logs WHERE sessionExerciseId = :sessionExerciseId ORDER BY setIndex ASC")
    suspend fun getSetsForSessionExercise(sessionExerciseId: String): List<SetLogEntity>

    @Query(
        """
        SELECT sl.* FROM set_logs sl
        INNER JOIN session_exercises se ON sl.sessionExerciseId = se.id
        INNER JOIN workout_sessions ws ON se.sessionId = ws.id
        WHERE se.exerciseId = :exerciseId
          AND ws.isCompleted = 1
          AND sl.isCompleted = 1
        """
    )
    suspend fun getCompletedSetsForExercise(exerciseId: String): List<SetLogEntity>

    @Query("UPDATE workout_sessions SET notes = :notes WHERE id = :sessionId")
    suspend fun updateSessionNotes(sessionId: String, notes: String)

    @Query("UPDATE session_exercises SET notes = :notes WHERE id = :sessionExerciseId")
    suspend fun updateSessionExerciseNotes(sessionExerciseId: String, notes: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSession(session: WorkoutSessionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSessionExercise(item: SessionExerciseEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSessionExercises(items: List<SessionExerciseEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSetLog(setLog: SetLogEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSetLogs(setLogs: List<SetLogEntity>)

    @Update
    suspend fun updateSetLog(setLog: SetLogEntity)

    @Query("DELETE FROM set_logs WHERE id = :setId")
    suspend fun deleteSetLog(setId: String)

    @Query("DELETE FROM session_exercises WHERE id = :sessionExerciseId")
    suspend fun deleteSessionExercise(sessionExerciseId: String)

    @Query("DELETE FROM workout_sessions WHERE id = :sessionId")
    suspend fun deleteSession(sessionId: String)

    @Query("UPDATE workout_sessions SET isCompleted = 1, finishedAt = :finishedAt WHERE id = :sessionId")
    suspend fun completeSession(sessionId: String, finishedAt: Long)
}

@Dao
interface TrackerDao {
    @Query("SELECT * FROM daily_tracker ORDER BY epochDay DESC")
    fun observeAllDays(): Flow<List<DailyTrackerEntity>>

    @Query("SELECT * FROM daily_tracker WHERE epochDay = :epochDay LIMIT 1")
    fun observeDay(epochDay: Long): Flow<DailyTrackerEntity?>

    @Query("SELECT * FROM daily_tracker ORDER BY epochDay ASC")
    suspend fun getAllDays(): List<DailyTrackerEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDay(day: DailyTrackerEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDays(days: List<DailyTrackerEntity>)

    @Query("SELECT * FROM body_measurements ORDER BY epochDay DESC")
    fun observeAllMeasurements(): Flow<List<BodyMeasurementEntity>>

    @Query("SELECT * FROM body_measurements ORDER BY epochDay ASC")
    suspend fun getAllMeasurements(): List<BodyMeasurementEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMeasurement(item: BodyMeasurementEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMeasurements(items: List<BodyMeasurementEntity>)

    @Query("DELETE FROM body_measurements WHERE id = :id")
    suspend fun deleteMeasurement(id: String)

    @Query("SELECT * FROM progress_photos ORDER BY epochDay DESC, id DESC")
    fun observeAllPhotos(): Flow<List<ProgressPhotoEntity>>

    @Query("SELECT * FROM progress_photos ORDER BY epochDay ASC")
    suspend fun getAllPhotos(): List<ProgressPhotoEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPhoto(photo: ProgressPhotoEntity)

    @Query("DELETE FROM progress_photos WHERE id = :id")
    suspend fun deletePhoto(id: String)

    @Query("SELECT * FROM meal_presets ORDER BY createdAt ASC")
    fun observeAllMealPresets(): Flow<List<MealPresetEntity>>

    @Query("SELECT * FROM meal_presets ORDER BY createdAt ASC")
    suspend fun getAllMealPresets(): List<MealPresetEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMealPreset(preset: MealPresetEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMealPresets(presets: List<MealPresetEntity>)

    @Query("DELETE FROM meal_presets WHERE id = :id")
    suspend fun deleteMealPreset(id: String)
}
