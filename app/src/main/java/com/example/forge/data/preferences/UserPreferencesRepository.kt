package com.example.forge.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.forge.BuildConfig
import com.example.forge.domain.i18n.AppLanguage
import com.example.forge.domain.model.AccentOption
import com.example.forge.domain.model.Gender
import com.example.forge.domain.model.IntensityMetric
import com.example.forge.domain.model.ThemeMode
import com.example.forge.domain.model.UpdateChannel
import com.example.forge.domain.model.WeightUnit
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.Serializable

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "forge_prefs")

@Serializable
data class UserPreferences(
    val onboardingCompleted: Boolean = false,
    val language: AppLanguage = AppLanguage.systemDefault(),
    val userName: String = "Атлет",
    val gender: Gender = Gender.MALE,
    val heightCm: Float = 175f,
    val age: Int = 25,
    val startWeightKg: Float = 80f,
    val themeMode: ThemeMode = ThemeMode.CARBON,
    val accentOption: AccentOption = AccentOption.NEON_ORANGE,
    val intensityMetric: IntensityMetric = IntensityMetric.RPE,
    val enableNutritionTracker: Boolean = true,
    val enableBodyMeasurements: Boolean = true,
    val autoStartRestTimer: Boolean = true,
    val defaultRestSeconds: Int = 90,
    val hapticsEnabled: Boolean = true,
    val soundEnabled: Boolean = true,
    val trainTargetKcal: Int = 2200,
    val trainTargetP: Int = 160,
    val trainTargetF: Int = 70,
    val trainTargetSteps: Int = 10000,
    val trainBaseTdee: Int = 2300,
    val restTargetKcal: Int = 1950,
    val restTargetP: Int = 160,
    val restTargetF: Int = 70,
    val restTargetSteps: Int = 8500,
    val restBaseTdee: Int = 2000,
    val quickStepPreset: Int = 5000,
    val autoCheckUpdates: Boolean = true,
    val updateChannel: UpdateChannel = UpdateChannel.defaultForVersion(BuildConfig.VERSION_NAME),
    val skippedUpdateTag: String = "",
    val keepScreenOnDuringWorkout: Boolean = false,
    val weightUnit: WeightUnit = WeightUnit.KG,
    val enableReadinessCheckIn: Boolean = true,
    val healthConnectEnabled: Boolean = false,
    val autoBackupEnabled: Boolean = false,
    val autoBackupTreeUri: String = "",
    val lastAutoBackupAt: Long = 0L,
    val workoutReminderEnabled: Boolean = false,
    val workoutReminderDaysCsv: String = "1,3,5",
    val workoutReminderHour: Int = 18,
    val workoutReminderMinute: Int = 0,
    val eveningTrackerReminderEnabled: Boolean = false,
    val eveningTrackerReminderHour: Int = 21,
    val eveningTrackerReminderMinute: Int = 0
)

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val LANGUAGE = stringPreferencesKey("app_language")
        val USER_NAME = stringPreferencesKey("user_name")
        val GENDER = stringPreferencesKey("gender")
        val HEIGHT_CM = floatPreferencesKey("height_cm")
        val AGE = intPreferencesKey("age")
        val START_WEIGHT = floatPreferencesKey("start_weight")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val ACCENT = stringPreferencesKey("accent")
        val INTENSITY_METRIC = stringPreferencesKey("intensity_metric")
        val ENABLE_NUTRITION = booleanPreferencesKey("enable_nutrition")
        val ENABLE_MEASUREMENTS = booleanPreferencesKey("enable_measurements")
        val AUTO_TIMER = booleanPreferencesKey("auto_timer")
        val DEFAULT_REST = intPreferencesKey("default_rest")
        val HAPTICS = booleanPreferencesKey("haptics")
        val SOUND = booleanPreferencesKey("sound")
        val TRAIN_KCAL = intPreferencesKey("train_kcal")
        val TRAIN_P = intPreferencesKey("train_p")
        val TRAIN_F = intPreferencesKey("train_f")
        val TRAIN_STEPS = intPreferencesKey("train_steps")
        val TRAIN_TDEE = intPreferencesKey("train_tdee")
        val REST_KCAL = intPreferencesKey("rest_kcal")
        val REST_P = intPreferencesKey("rest_p")
        val REST_F = intPreferencesKey("rest_f")
        val REST_STEPS = intPreferencesKey("rest_steps")
        val REST_TDEE = intPreferencesKey("rest_tdee")
        val QUICK_STEP = intPreferencesKey("quick_step")
        val AUTO_CHECK_UPDATES = booleanPreferencesKey("auto_check_updates")
        val UPDATE_CHANNEL = stringPreferencesKey("update_channel")
        val SKIPPED_UPDATE_TAG = stringPreferencesKey("skipped_update_tag")
        val KEEP_SCREEN_ON = booleanPreferencesKey("keep_screen_on")
        val WEIGHT_UNIT = stringPreferencesKey("weight_unit")
        val ENABLE_READINESS_CHECKIN = booleanPreferencesKey("enable_readiness_checkin")
        val HEALTH_CONNECT_ENABLED = booleanPreferencesKey("health_connect_enabled")
        val AUTO_BACKUP_ENABLED = booleanPreferencesKey("auto_backup_enabled")
        val AUTO_BACKUP_TREE_URI = stringPreferencesKey("auto_backup_tree_uri")
        val LAST_AUTO_BACKUP_AT = longPreferencesKey("last_auto_backup_at")
        val WORKOUT_REMINDER_ENABLED = booleanPreferencesKey("workout_reminder_enabled")
        val WORKOUT_REMINDER_DAYS = stringPreferencesKey("workout_reminder_days")
        val WORKOUT_REMINDER_HOUR = intPreferencesKey("workout_reminder_hour")
        val WORKOUT_REMINDER_MINUTE = intPreferencesKey("workout_reminder_minute")
        val EVENING_REMINDER_ENABLED = booleanPreferencesKey("evening_reminder_enabled")
        val EVENING_REMINDER_HOUR = intPreferencesKey("evening_reminder_hour")
        val EVENING_REMINDER_MINUTE = intPreferencesKey("evening_reminder_minute")
    }

    private val defaultChannel = UpdateChannel.defaultForVersion(BuildConfig.VERSION_NAME)

    private fun fromPrefs(p: Preferences): UserPreferences = UserPreferences(
        onboardingCompleted = p[Keys.ONBOARDING_COMPLETED] ?: false,
        language = enumOr(p[Keys.LANGUAGE], AppLanguage.systemDefault()),
        userName = p[Keys.USER_NAME] ?: "Атлет",
        gender = enumOr(p[Keys.GENDER], Gender.MALE),
        heightCm = p[Keys.HEIGHT_CM] ?: 175f,
        age = p[Keys.AGE] ?: 25,
        startWeightKg = p[Keys.START_WEIGHT] ?: 80f,
        themeMode = enumOr(p[Keys.THEME_MODE], ThemeMode.CARBON),
        accentOption = enumOr(p[Keys.ACCENT], AccentOption.NEON_ORANGE),
        intensityMetric = enumOr(p[Keys.INTENSITY_METRIC], IntensityMetric.RPE),
        enableNutritionTracker = p[Keys.ENABLE_NUTRITION] ?: true,
        enableBodyMeasurements = p[Keys.ENABLE_MEASUREMENTS] ?: true,
        autoStartRestTimer = p[Keys.AUTO_TIMER] ?: true,
        defaultRestSeconds = p[Keys.DEFAULT_REST] ?: 90,
        hapticsEnabled = p[Keys.HAPTICS] ?: true,
        soundEnabled = p[Keys.SOUND] ?: true,
        trainTargetKcal = p[Keys.TRAIN_KCAL] ?: 2200,
        trainTargetP = p[Keys.TRAIN_P] ?: 160,
        trainTargetF = p[Keys.TRAIN_F] ?: 70,
        trainTargetSteps = p[Keys.TRAIN_STEPS] ?: 10000,
        trainBaseTdee = p[Keys.TRAIN_TDEE] ?: 2300,
        restTargetKcal = p[Keys.REST_KCAL] ?: 1950,
        restTargetP = p[Keys.REST_P] ?: 160,
        restTargetF = p[Keys.REST_F] ?: 70,
        restTargetSteps = p[Keys.REST_STEPS] ?: 8500,
        restBaseTdee = p[Keys.REST_TDEE] ?: 2000,
        quickStepPreset = p[Keys.QUICK_STEP] ?: 5000,
        autoCheckUpdates = p[Keys.AUTO_CHECK_UPDATES] ?: true,
        updateChannel = enumOr(p[Keys.UPDATE_CHANNEL], defaultChannel),
        skippedUpdateTag = p[Keys.SKIPPED_UPDATE_TAG] ?: "",
        keepScreenOnDuringWorkout = p[Keys.KEEP_SCREEN_ON] ?: false,
        weightUnit = enumOr(p[Keys.WEIGHT_UNIT], WeightUnit.KG),
        enableReadinessCheckIn = p[Keys.ENABLE_READINESS_CHECKIN] ?: true,
        healthConnectEnabled = p[Keys.HEALTH_CONNECT_ENABLED] ?: false,
        autoBackupEnabled = p[Keys.AUTO_BACKUP_ENABLED] ?: false,
        autoBackupTreeUri = p[Keys.AUTO_BACKUP_TREE_URI] ?: "",
        lastAutoBackupAt = p[Keys.LAST_AUTO_BACKUP_AT] ?: 0L,
        workoutReminderEnabled = p[Keys.WORKOUT_REMINDER_ENABLED] ?: false,
        workoutReminderDaysCsv = p[Keys.WORKOUT_REMINDER_DAYS] ?: "1,3,5",
        workoutReminderHour = p[Keys.WORKOUT_REMINDER_HOUR] ?: 18,
        workoutReminderMinute = p[Keys.WORKOUT_REMINDER_MINUTE] ?: 0,
        eveningTrackerReminderEnabled = p[Keys.EVENING_REMINDER_ENABLED] ?: false,
        eveningTrackerReminderHour = p[Keys.EVENING_REMINDER_HOUR] ?: 21,
        eveningTrackerReminderMinute = p[Keys.EVENING_REMINDER_MINUTE] ?: 0
    )

    val preferencesFlow: Flow<UserPreferences> = context.dataStore.data.map(::fromPrefs)

    suspend fun update(transform: (UserPreferences) -> UserPreferences) {
        context.dataStore.edit { prefs ->
            val current = fromPrefs(prefs)
            val updated = transform(current)
            prefs[Keys.ONBOARDING_COMPLETED] = updated.onboardingCompleted
            prefs[Keys.LANGUAGE] = updated.language.name
            prefs[Keys.USER_NAME] = updated.userName
            prefs[Keys.GENDER] = updated.gender.name
            prefs[Keys.HEIGHT_CM] = updated.heightCm
            prefs[Keys.AGE] = updated.age
            prefs[Keys.START_WEIGHT] = updated.startWeightKg
            prefs[Keys.THEME_MODE] = updated.themeMode.name
            prefs[Keys.ACCENT] = updated.accentOption.name
            prefs[Keys.INTENSITY_METRIC] = updated.intensityMetric.name
            prefs[Keys.ENABLE_NUTRITION] = updated.enableNutritionTracker
            prefs[Keys.ENABLE_MEASUREMENTS] = updated.enableBodyMeasurements
            prefs[Keys.AUTO_TIMER] = updated.autoStartRestTimer
            prefs[Keys.DEFAULT_REST] = updated.defaultRestSeconds
            prefs[Keys.HAPTICS] = updated.hapticsEnabled
            prefs[Keys.SOUND] = updated.soundEnabled
            prefs[Keys.TRAIN_KCAL] = updated.trainTargetKcal
            prefs[Keys.TRAIN_P] = updated.trainTargetP
            prefs[Keys.TRAIN_F] = updated.trainTargetF
            prefs[Keys.TRAIN_STEPS] = updated.trainTargetSteps
            prefs[Keys.TRAIN_TDEE] = updated.trainBaseTdee
            prefs[Keys.REST_KCAL] = updated.restTargetKcal
            prefs[Keys.REST_P] = updated.restTargetP
            prefs[Keys.REST_F] = updated.restTargetF
            prefs[Keys.REST_STEPS] = updated.restTargetSteps
            prefs[Keys.REST_TDEE] = updated.restBaseTdee
            prefs[Keys.QUICK_STEP] = updated.quickStepPreset
            prefs[Keys.AUTO_CHECK_UPDATES] = updated.autoCheckUpdates
            prefs[Keys.UPDATE_CHANNEL] = updated.updateChannel.name
            prefs[Keys.SKIPPED_UPDATE_TAG] = updated.skippedUpdateTag
            prefs[Keys.KEEP_SCREEN_ON] = updated.keepScreenOnDuringWorkout
            prefs[Keys.WEIGHT_UNIT] = updated.weightUnit.name
            prefs[Keys.ENABLE_READINESS_CHECKIN] = updated.enableReadinessCheckIn
            prefs[Keys.HEALTH_CONNECT_ENABLED] = updated.healthConnectEnabled
            prefs[Keys.AUTO_BACKUP_ENABLED] = updated.autoBackupEnabled
            prefs[Keys.AUTO_BACKUP_TREE_URI] = updated.autoBackupTreeUri
            prefs[Keys.LAST_AUTO_BACKUP_AT] = updated.lastAutoBackupAt
            prefs[Keys.WORKOUT_REMINDER_ENABLED] = updated.workoutReminderEnabled
            prefs[Keys.WORKOUT_REMINDER_DAYS] = updated.workoutReminderDaysCsv
            prefs[Keys.WORKOUT_REMINDER_HOUR] = updated.workoutReminderHour
            prefs[Keys.WORKOUT_REMINDER_MINUTE] = updated.workoutReminderMinute
            prefs[Keys.EVENING_REMINDER_ENABLED] = updated.eveningTrackerReminderEnabled
            prefs[Keys.EVENING_REMINDER_HOUR] = updated.eveningTrackerReminderHour
            prefs[Keys.EVENING_REMINDER_MINUTE] = updated.eveningTrackerReminderMinute
        }
    }

    private inline fun <reified T : Enum<T>> enumOr(raw: String?, fallback: T): T {
        if (raw == null) return fallback
        return runCatching { enumValueOf<T>(raw) }.getOrDefault(fallback)
    }
}
