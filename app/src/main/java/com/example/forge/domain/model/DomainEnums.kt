package com.example.forge.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class MuscleGroup(val labelRu: String) {
    CHEST("Грудь"),
    BACK("Спина"),
    LEGS("Ноги"),
    GLUTES("Ягодицы"),
    SHOULDERS("Дельты"),
    BICEPS("Бицепс"),
    TRICEPS("Трицепс"),
    CORE("Кор"),
    CARDIO("Кардио"),
    FULL_BODY("Всё тело")
}

@Serializable
enum class EquipmentType(val labelRu: String) {
    BARBELL("Штанга"),
    DUMBBELL("Гантели"),
    KETTLEBELL("Гиря"),
    CABLE("Блок"),
    MACHINE("Тренажёр"),
    SMITH("Смит"),
    BODYWEIGHT("Свой вес"),
    CARDIO("Кардио")
}

@Serializable
enum class WeightMode(val labelRu: String) {
    BARBELL_TOTAL("Общий вес штанги"),
    DUMBBELL_PER_HAND("Вес одной гантели (×2)"),
    UNILATERAL_SINGLE("На одну сторону/руку"),
    BODYWEIGHT_ADDED("Свой вес + доп. вес"),
    STACK_MACHINE("Вес на блоке/тренажёре"),
    CARDIO("Время / дистанция")
}

@Serializable
enum class SetType(val shortLabel: String, val labelRu: String) {
    WARMUP("W", "Разминка"),
    WORKING("•", "Рабочий"),
    DROPSET("D", "Дроп-сет"),
    FAILURE("F", "До отказа")
}

@Serializable
enum class ProgressionType(val labelRu: String) {
    WAVE_RPE("Волна RPE"),
    DOUBLE_PROGRESSION("Двойная прогрессия (повт. → вес)"),
    LINEAR("Линейная (+шаг веса)"),
    PERCENT_1RM("% от 1RM")
}

@Serializable
enum class SplitType(val labelRu: String) {
    FULL_BODY("Full-Body"),
    UPPER_LOWER("Верх / Низ"),
    PPL("Тяни / Толкай / Ноги"),
    CUSTOM("Своя программа")
}

@Serializable
enum class Gender(val labelRu: String) {
    MALE("Мужской"),
    FEMALE("Женский")
}

@Serializable
enum class IntensityMetric(val labelRu: String) {
    RPE("RPE (6–10)"),
    RIR("RIR (0–4)")
}

@Serializable
enum class ThemeMode(val labelRu: String) {
    CARBON("Глубокий Карбон"),
    AMOLED("Чистый AMOLED")
}

@Serializable
enum class AccentOption(val labelRu: String, val hex: Long) {
    NEON_ORANGE("Неон-Оранж", 0xFFFF5A1F),
    ELECTRIC_CYAN("Электрик-Циан", 0xFF38BDF8),
    TITANIUM_GOLD("Титановое Золото", 0xFFE2B96F),
    CRIMSON_PULSE("Коралл-Маджента", 0xFFFF2E63),
    VOLT_LIME("Ультра-Вольт", 0xFFD4FF00)
}

@Serializable
enum class TrainingGoal(val labelRu: String, val subtitleRu: String) {
    FAT_LOSS("Сушка и рельеф", "Дефицит ккал, сохранение силы и высокий белок"),
    MUSCLE_GAIN("Набор массы", "Умеренный профицит и гипертрофия 8–12 повт."),
    RECOMPOSITION("Рекомпозиция", "Баланс калорий: минус жир, плюс тонус мышц"),
    STRENGTH("Сила и база", "Акцент на базовые движения 3–6 повт. по RPE"),
    TONE_HEALTH("Тонус и ОФП", "Комфортные тренировки для здоровья и энергии")
}

@Serializable
enum class ExperienceLevel(val labelRu: String, val shortRu: String) {
    BEGINNER("Новичок (< 6 мес)", "Новичок"),
    INTERMEDIATE("Средний (0.5–2 г)", "Средний"),
    ADVANCED("Продвинутый (2+ г)", "Профи")
}

@Serializable
enum class GymEquipmentAccess(val labelRu: String, val subtitleRu: String) {
    FULL_GYM("Полный зал", "Штанги, гантели, блоки и тренажёры"),
    BARBELL_DUMBBELL("Штанга и гантели", "Стойка, скамья, гриф и гантельный ряд"),
    DUMBBELL_ONLY("Только гантели", "Скамья/пол и набор гантелей"),
    BODYWEIGHT_HOME("Свой вес / турник", "Без железа: турник, брусья, пол")
}

@Serializable
enum class UpdateChannel {
    STABLE,
    BETA;

    companion object {
        fun defaultForVersion(versionName: String): UpdateChannel =
            if (versionName.contains("beta", ignoreCase = true) ||
                versionName.contains("alpha", ignoreCase = true) ||
                versionName.contains("rc", ignoreCase = true) ||
                versionName.contains("preview", ignoreCase = true)
            ) BETA else STABLE
    }
}

@Serializable
enum class WeightUnit {
    KG,
    LB
}

enum class ExerciseTimerMode {
    STOPWATCH,
    COUNTDOWN,
    EMOM,
    TABATA,
    AMRAP
}
