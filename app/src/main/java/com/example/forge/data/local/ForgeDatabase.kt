package com.example.forge.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.forge.data.local.dao.ExerciseDao
import com.example.forge.data.local.dao.GymProfileDao
import com.example.forge.data.local.dao.ProgramDao
import com.example.forge.data.local.dao.TrackerDao
import com.example.forge.data.local.dao.WorkoutDao
import com.example.forge.data.local.entity.BodyMeasurementEntity
import com.example.forge.data.local.entity.DailyTrackerEntity
import com.example.forge.data.local.entity.ExerciseEntity
import com.example.forge.data.local.entity.GymProfileEntity
import com.example.forge.data.local.entity.MealPresetEntity
import com.example.forge.data.local.entity.ProgramDayEntity
import com.example.forge.data.local.entity.ProgramEntity
import com.example.forge.data.local.entity.ProgressPhotoEntity
import com.example.forge.data.local.entity.SessionExerciseEntity
import com.example.forge.data.local.entity.SetLogEntity
import com.example.forge.data.local.entity.TemplateExerciseEntity
import com.example.forge.data.local.entity.WorkoutSessionEntity

@Database(
    entities = [
        GymProfileEntity::class,
        ExerciseEntity::class,
        ProgramEntity::class,
        ProgramDayEntity::class,
        TemplateExerciseEntity::class,
        WorkoutSessionEntity::class,
        SessionExerciseEntity::class,
        SetLogEntity::class,
        DailyTrackerEntity::class,
        BodyMeasurementEntity::class,
        ProgressPhotoEntity::class,
        MealPresetEntity::class
    ],
    version = 5,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class ForgeDatabase : RoomDatabase() {
    abstract fun gymProfileDao(): GymProfileDao
    abstract fun exerciseDao(): ExerciseDao
    abstract fun programDao(): ProgramDao
    abstract fun workoutDao(): WorkoutDao
    abstract fun trackerDao(): TrackerDao

    companion object {
        @Volatile
        private var INSTANCE: ForgeDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE exercises ADD COLUMN instructionsEn TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE exercises ADD COLUMN mediaKey TEXT")
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE exercises ADD COLUMN personalNotes TEXT NOT NULL DEFAULT ''")
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE workout_sessions ADD COLUMN readinessScore INTEGER")
                db.execSQL("ALTER TABLE workout_sessions ADD COLUMN isDeload INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE programs ADD COLUMN deloadEveryWeeks INTEGER NOT NULL DEFAULT 0")
            }
        }

        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `progress_photos` (
                        `id` TEXT NOT NULL,
                        `epochDay` INTEGER NOT NULL,
                        `poseTag` TEXT NOT NULL,
                        `relativePath` TEXT NOT NULL,
                        `note` TEXT NOT NULL,
                        `linkedWeightKg` REAL,
                        `linkedBodyFatPct` REAL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `meal_presets` (
                        `id` TEXT NOT NULL,
                        `name` TEXT NOT NULL,
                        `proteinG` INTEGER NOT NULL,
                        `fatG` INTEGER NOT NULL,
                        `carbsG` INTEGER NOT NULL,
                        `createdAt` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
            }
        }

        fun getInstance(context: Context): ForgeDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    ForgeDatabase::class.java,
                    "forge.db"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5)
                    .build().also { INSTANCE = it }
            }
        }
    }
}
