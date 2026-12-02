package com.example.forge.data.local

import com.example.forge.data.local.entity.ExerciseEntity
import com.example.forge.data.local.entity.GymProfileEntity
import com.example.forge.data.local.entity.ProgramDayEntity
import com.example.forge.data.local.entity.ProgramEntity
import com.example.forge.data.local.entity.TemplateExerciseEntity
import com.example.forge.domain.math.BarbellPlateSolver
import com.example.forge.domain.math.PlateSpec
import com.example.forge.domain.model.EquipmentType
import com.example.forge.domain.model.MuscleGroup
import com.example.forge.domain.model.ProgressionType
import com.example.forge.domain.model.SplitType
import com.example.forge.domain.model.WeightMode
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

object SeedCatalog {

    private val json = Json

    fun defaultGymProfiles(): List<GymProfileEntity> = listOf(
        GymProfileEntity(
            id = "gym_olympic",
            name = "Стандартный зал (гриф 20 кг)",
            barbellWeightKg = 20f,
            barbellStepKg = 2.5f,
            dumbbellStepKg = 2f,
            maxDumbbellKg = 50f,
            platesJson = json.encodeToString(BarbellPlateSolver.DEFAULT_PLATES),
            isActive = true
        ),
        GymProfileEntity(
            id = "gym_15kg",
            name = "Зал с грифом 15 кг",
            barbellWeightKg = 15f,
            barbellStepKg = 2.5f,
            dumbbellStepKg = 2f,
            maxDumbbellKg = 35f,
            platesJson = json.encodeToString(BarbellPlateSolver.PROTOTYPE_GYM_PLATES),
            isActive = false
        ),
        GymProfileEntity(
            id = "gym_home",
            name = "Домашний зал (лимит блинов)",
            barbellWeightKg = 15f,
            barbellStepKg = 2.5f,
            dumbbellStepKg = 2f,
            maxDumbbellKg = 24f,
            platesJson = json.encodeToString(
                listOf(
                    PlateSpec(15f, maxPairs = 1),
                    PlateSpec(10f, maxPairs = 2),
                    PlateSpec(5f, maxPairs = 2),
                    PlateSpec(2.5f, maxPairs = 2),
                    PlateSpec(1.25f, maxPairs = 2)
                )
            ),
            isActive = false
        )
    )

    private fun ex(
        id: String,
        ru: String,
        en: String,
        muscle: MuscleGroup,
        sec: String,
        eq: EquipmentType,
        mode: WeightMode,
        step: Float = 2.5f,
        barKg: Float? = null,
        mult: Int = 1,
        base: String? = null,
        coef: Float = 1.0f,
        pm: Float? = null,
        tip: String = ""
    ) = ExerciseEntity(
        id = id,
        nameRu = ru,
        nameEn = en,
        primaryMuscle = muscle,
        secondaryMusclesCsv = sec,
        equipment = eq,
        weightMode = mode,
        defaultStepKg = step,
        defaultBarKg = barKg,
        unilateralMultiplier = mult,
        instructionsRu = tip,
        baseExerciseId = base,
        baseCoef = coef,
        manual1RM = pm,
        isCustom = false,
        isFavorite = id in setOf("bench", "squat", "rdl", "deadlift", "ohp", "pullups")
    )

    /**
     * 124 offline exercises covering all major muscle groups & gym equipment.
     */
    fun defaultExercises(): List<ExerciseEntity> = listOf(
        // ==================== ГРУДЬ (CHEST) ====================
        ex("bench", "Жим штанги лёжа (средний хват)", "Barbell Bench Press", MuscleGroup.CHEST, "Трицепс, Передняя дельта", EquipmentType.BARBELL, WeightMode.BARBELL_TOTAL, 2.5f, tip = "Сведите лопатки, упритесь ногами в пол, опускайте гриф к нижней части груди под контролем."),
        ex("bench_pause", "Жим штанги лёжа с паузой 1 сек", "Paused Bench Press", MuscleGroup.CHEST, "Трицепс, Передняя дельта", EquipmentType.BARBELL, WeightMode.BARBELL_TOTAL, 2.5f, base = "bench", coef = 0.95f, tip = "Чёткая фиксация 1 сек на груди без отбива, взрывной жим вверх."),
        ex("bench_incline", "Жим штанги на наклонной скамье 30°", "Incline Barbell Bench Press", MuscleGroup.CHEST, "Передняя дельта, Трицепс", EquipmentType.BARBELL, WeightMode.BARBELL_TOTAL, 2.5f, base = "bench", coef = 0.82f, tip = "Угол скамьи 30°, опускание к верхней части груди."),
        ex("bench_decline", "Жим штанги на отрицательном наклоне", "Decline Barbell Bench Press", MuscleGroup.CHEST, "Трицепс", EquipmentType.BARBELL, WeightMode.BARBELL_TOTAL, 2.5f, base = "bench", coef = 1.05f, tip = "Локти под углом ~45° к корпусу."),
        ex("bench_wide", "Жим штанги широким хватом", "Wide Grip Bench Press", MuscleGroup.CHEST, "Передняя дельта", EquipmentType.BARBELL, WeightMode.BARBELL_TOTAL, 2.5f, base = "bench", coef = 0.96f, tip = "Уменьшенная амплитуда с акцентом на грудные."),
        ex("db_bench_flat", "Жим гантелей лёжа на горизонтальной", "Flat Dumbbell Press", MuscleGroup.CHEST, "Трицепс, Передняя дельта", EquipmentType.DUMBBELL, WeightMode.DUMBBELL_PER_HAND, 2f, mult = 2, base = "bench", coef = 0.36f, tip = "Опускайте гантели глубже грифа для растяжения грудных."),
        ex("db_incline", "Жим гантелей на наклонной 30°", "Incline Dumbbell Press", MuscleGroup.CHEST, "Передняя дельта, Трицепс", EquipmentType.DUMBBELL, WeightMode.DUMBBELL_PER_HAND, 2f, mult = 2, base = "bench", coef = 0.33f, tip = "Локти слегка впереди, не сводите гантели с ударом вверху."),
        ex("db_neutral", "Жим гантелей лёжа нейтральным хватом", "Neutral Grip Dumbbell Press", MuscleGroup.CHEST, "Трицепс", EquipmentType.DUMBBELL, WeightMode.DUMBBELL_PER_HAND, 2f, mult = 2, base = "bench", coef = 0.34f, tip = "Щадящий режим для плечевых суставов."),
        ex("db_fly", "Разведение гантелей лёжа", "Dumbbell Flyes", MuscleGroup.CHEST, "Передняя дельта", EquipmentType.DUMBBELL, WeightMode.DUMBBELL_PER_HAND, 2f, mult = 2, tip = "Лёгкий сгиб в локтях фиксирован, растяжение без рывка."),
        ex("db_fly_incline", "Разведение гантелей на наклонной 30°", "Incline Dumbbell Flyes", MuscleGroup.CHEST, "Передняя дельта", EquipmentType.DUMBBELL, WeightMode.DUMBBELL_PER_HAND, 2f, mult = 2, tip = "Акцент на верхнюю порцию грудных."),
        ex("cable_crossover_high", "Сведение в кроссовере (верхние блоки)", "High Cable Crossover", MuscleGroup.CHEST, "Передняя дельта", EquipmentType.CABLE, WeightMode.STACK_MACHINE, 2.5f, tip = "Сводите кисти перед нижней частью груди, пауза в пике."),
        ex("cable_crossover_low", "Сведение в кроссовере снизу вверх", "Low Cable Crossover", MuscleGroup.CHEST, "Передняя дельта", EquipmentType.CABLE, WeightMode.STACK_MACHINE, 2.5f, tip = "Траектория вверх к уровню подбородка."),
        ex("pec_deck", "Сведение рук в тренажёре «Бабочка»", "Pec Deck Machine", MuscleGroup.CHEST, "", EquipmentType.MACHINE, WeightMode.STACK_MACHINE, 5f, tip = "Лопатки прижаты к спинке на протяжении всего подхода."),
        ex("chest_press_machine", "Жим в тренажёре сидя (Хаммер)", "Machine Chest Press", MuscleGroup.CHEST, "Трицепс, Передняя дельта", EquipmentType.MACHINE, WeightMode.STACK_MACHINE, 5f, tip = "Настройте сиденье так, чтобы рукояти были на уровне середины груди."),
        ex("smith_incline_press", "Жим на наклонной 30° в Смите", "Smith Incline Press", MuscleGroup.CHEST, "Передняя дельта, Трицепс", EquipmentType.SMITH, WeightMode.BARBELL_TOTAL, 2.5f, barKg = 10f, tip = "Плавный подконтрольный негатив 2–3 секунды."),
        ex("dips_chest", "Отжимания на брусьях (акцент на грудь)", "Weighted Chest Dips", MuscleGroup.CHEST, "Трицепс, Передняя дельта", EquipmentType.BODYWEIGHT, WeightMode.BODYWEIGHT_ADDED, 2.5f, tip = "Лёгкий наклон корпуса вперёд, локти чуть в стороны."),
        ex("pushups", "Отжимания от пола (+ отягощение)", "Push-Ups", MuscleGroup.CHEST, "Трицепс, Кор", EquipmentType.BODYWEIGHT, WeightMode.BODYWEIGHT_ADDED, 2.5f, tip = "Тело в прямой линии, таз не провисает."),

        // ==================== СПИНА (BACK) ====================
        ex("deadlift", "Становая тяга (классическая)", "Conventional Deadlift", MuscleGroup.BACK, "Ноги, Ягодицы, Предплечья", EquipmentType.BARBELL, WeightMode.BARBELL_TOTAL, 2.5f, tip = "Гриф касается голеней, нейтральная спина, тяга ногами от пола."),
        ex("deadlift_sumo", "Становая тяга сумо", "Sumo Deadlift", MuscleGroup.BACK, "Ягодицы, Квадрицепс", EquipmentType.BARBELL, WeightMode.BARBELL_TOTAL, 2.5f, base = "deadlift", coef = 1.0f, tip = "Широкая постановка ног, колени направлены в сторону носков."),
        ex("bb_row", "Тяга штанги в наклоне к поясу", "Barbell Bent-Over Row", MuscleGroup.BACK, "Бицепс, Задняя дельта", EquipmentType.BARBELL, WeightMode.BARBELL_TOTAL, 2.5f, base = "bench", coef = 0.81f, tip = "Наклон 35–45°, тяните гриф к низу живота, сводя лопатки."),
        ex("pendlay_row", "Тяга Пендли (с пола)", "Pendlay Row", MuscleGroup.BACK, "Бицепс, Задняя дельта", EquipmentType.BARBELL, WeightMode.BARBELL_TOTAL, 2.5f, base = "bench", coef = 0.78f, tip = "Корпус параллелен полу, каждый повтор с полной остановкой на полу."),
        ex("tbar_row", "Тяга Т-грифа в наклоне", "T-Bar Row", MuscleGroup.BACK, "Бицепс, Задняя дельта", EquipmentType.BARBELL, WeightMode.BARBELL_TOTAL, 2.5f, barKg = 10f, tip = "Фокус на сведении лопаток, без раскачки поясницей."),
        ex("seal_row", "Тяга штанги лёжа на высокой скамье", "Seal Row", MuscleGroup.BACK, "Бицепс, Задняя дельта", EquipmentType.BARBELL, WeightMode.BARBELL_TOTAL, 2.5f, tip = "Полное исключение читинга поясницей."),
        ex("db_row_one_arm", "Тяга гантели в наклоне одной рукой", "One-Arm Dumbbell Row", MuscleGroup.BACK, "Бицепс, Задняя дельта", EquipmentType.DUMBBELL, WeightMode.UNILATERAL_SINGLE, 2f, tip = "Тяните локоть дугой к тазу, растягивая широчайшую внизу."),
        ex("db_row_chest_supported", "Тяга гантелей с упором грудью в скамью", "Chest-Supported Dumbbell Row", MuscleGroup.BACK, "Задняя дельта, Бицепс", EquipmentType.DUMBBELL, WeightMode.DUMBBELL_PER_HAND, 2f, mult = 2, tip = "Скамья под углом 30–45°, тяга локтями назад."),
        ex("pullups", "Подтягивания широким хватом", "Pull-Ups", MuscleGroup.BACK, "Бицепс, Кор", EquipmentType.BODYWEIGHT, WeightMode.BODYWEIGHT_ADDED, 2.5f, tip = "Тяните грудь к перекладине, опуская плечи вниз от ушей."),
        ex("chinups", "Подтягивания обратным хватом", "Chin-Ups", MuscleGroup.BACK, "Бицепс", EquipmentType.BODYWEIGHT, WeightMode.BODYWEIGHT_ADDED, 2.5f, tip = "Узкий или средний обратный хват, отличная нагрузка на бицепс и низ широчайших."),
        ex("lat_pulldown", "Тяга верхнего блока к груди", "Lat Pulldown", MuscleGroup.BACK, "Бицепс", EquipmentType.CABLE, WeightMode.STACK_MACHINE, 5f, base = "bench", coef = 0.77f, tip = "Не отклоняйтесь сильно назад, ведите локти вниз и чуть вперёд."),
        ex("lat_pulldown_close", "Тяга верхнего блока узким параллельным хватом", "Close-Grip Neutral Pulldown", MuscleGroup.BACK, "Бицепс", EquipmentType.CABLE, WeightMode.STACK_MACHINE, 5f, tip = "Растягивайте широчайшие в верхней точке."),
        ex("cable_row", "Тяга нижнего блока к поясу сидя", "Seated Cable Row", MuscleGroup.BACK, "Бицепс, Задняя дельта", EquipmentType.CABLE, WeightMode.STACK_MACHINE, 5f, base = "bench", coef = 0.77f, tip = "Спина ровная, движение начинается со сведения лопаток."),
        ex("cable_pullover", "Пулловер с канатом/прямой рукоятью в блоке", "Straight-Arm Cable Pulldown", MuscleGroup.BACK, "Трицепс (длинная), Кор", EquipmentType.CABLE, WeightMode.STACK_MACHINE, 2.5f, tip = "Изоляция широчайших без работы бицепса."),
        ex("machine_row_hammer", "Тяга в рычажном тренажёре (Хаммер)", "Hammer Strength Row", MuscleGroup.BACK, "Бицепс, Задняя дельта", EquipmentType.MACHINE, WeightMode.STACK_MACHINE, 5f, tip = "Можно выполнять поочерёдно каждой рукой."),
        ex("gravitron_pullup", "Подтягивания в гравитроне", "Assisted Pull-Up Machine", MuscleGroup.BACK, "Бицепс", EquipmentType.MACHINE, WeightMode.STACK_MACHINE, 5f, tip = "Указывайте вес противовеса."),
        ex("back_ext", "Разгибания спины в римском стуле (45°)", "Back Extension", MuscleGroup.BACK, "Ягодицы, Бицепс бедра", EquipmentType.BODYWEIGHT, WeightMode.BODYWEIGHT_ADDED, 2.5f, tip = "Без переразгибания в пояснице в верхней точке."),
        ex("bb_shrugs", "Шраги со штангой стоя", "Barbell Shrugs", MuscleGroup.BACK, "Предплечья", EquipmentType.BARBELL, WeightMode.BARBELL_TOTAL, 2.5f, tip = "Движение строго вверх, пауза 1 сек."),
        ex("db_shrugs", "Шраги с гантелями", "Dumbbell Shrugs", MuscleGroup.BACK, "Предплечья", EquipmentType.DUMBBELL, WeightMode.DUMBBELL_PER_HAND, 2f, mult = 2, tip = "Не вращайте плечами, только вертикальный подъём."),
        ex("rack_pull", "Тяга с плинтов / ограничителей", "Rack Pull", MuscleGroup.BACK, "Ягодицы, Трапеция", EquipmentType.BARBELL, WeightMode.BARBELL_TOTAL, 5f, tip = "Старт чуть ниже или на уровне колен."),

        // ==================== НОГИ И ЯГОДИЦЫ (LEGS & GLUTES) ====================
        ex("squat", "Приседания со штангой на спине", "Barbell Back Squat", MuscleGroup.LEGS, "Ягодицы, Кор", EquipmentType.BARBELL, WeightMode.BARBELL_TOTAL, 2.5f, tip = "Колени следуют по линии носков, глубина до параллели или ниже."),
        ex("front_squat", "Фронтальные приседания со штангой", "Front Squat", MuscleGroup.LEGS, "Кор, Ягодицы", EquipmentType.BARBELL, WeightMode.BARBELL_TOTAL, 2.5f, base = "squat", coef = 0.80f, tip = "Локти высоко, вертикальный корпус, акцент на квадрицепс."),
        ex("pause_squat", "Приседания со штангой с паузой 2 сек", "Paused Back Squat", MuscleGroup.LEGS, "Ягодицы, Кор", EquipmentType.BARBELL, WeightMode.BARBELL_TOTAL, 2.5f, base = "squat", coef = 0.88f, tip = "Пауза в нижней точке без расслабления корпуса."),
        ex("box_squat", "Приседания на тумбу/скамью", "Box Squat", MuscleGroup.LEGS, "Ягодицы, Задняя цепь", EquipmentType.BARBELL, WeightMode.BARBELL_TOTAL, 2.5f, base = "squat", coef = 0.90f, tip = "Контролируемое касание тумбы без плюхания."),
        ex("rdl", "Румынская тяга со штангой (RDL)", "Romanian Deadlift", MuscleGroup.LEGS, "Ягодицы, Спина", EquipmentType.BARBELL, WeightMode.BARBELL_TOTAL, 2.5f, base = "squat", coef = 0.915f, tip = "Отводите таз назад при слегка согнутых коленях, штанга скользит по бёдрам."),
        ex("stiff_deadlift", "Мёртвая тяга на прямых ногах", "Stiff-Legged Deadlift", MuscleGroup.LEGS, "Ягодицы, Поясница", EquipmentType.BARBELL, WeightMode.BARBELL_TOTAL, 2.5f, base = "squat", coef = 0.85f, tip = "Движение за счёт сгибания тазобедренного сустава."),
        ex("db_rdl", "Румынская тяга с гантелями", "Dumbbell RDL", MuscleGroup.LEGS, "Ягодицы", EquipmentType.DUMBBELL, WeightMode.DUMBBELL_PER_HAND, 2f, mult = 2, tip = "Гантели движутся вдоль передней поверхности ног."),
        ex("bulgarian", "Болгарские сплит-приседы с гантелями", "Bulgarian Split Squat", MuscleGroup.LEGS, "Ягодицы", EquipmentType.DUMBBELL, WeightMode.DUMBBELL_PER_HAND, 2f, mult = 2, base = "squat", coef = 0.25f, tip = "Вес на передней ноге, задняя нога только для баланса."),
        ex("goblet", "Кубковые приседания (гантель/гиря)", "Goblet Squat", MuscleGroup.LEGS, "Ягодицы, Кор", EquipmentType.KETTLEBELL, WeightMode.STACK_MACHINE, 2f, base = "squat", coef = 0.31f, tip = "Вес прижат к груди, локти стремятся между колен."),
        ex("lunges", "Выпады с гантелями", "Dumbbell Lunges", MuscleGroup.LEGS, "Ягодицы", EquipmentType.DUMBBELL, WeightMode.DUMBBELL_PER_HAND, 2f, mult = 2, base = "squat", coef = 0.19f, tip = "Угол в обоих коленях 90°, колено не заваливается внутрь."),
        ex("walking_lunges", "Шагающие выпады с гантелями", "Walking Lunges", MuscleGroup.LEGS, "Ягодицы", EquipmentType.DUMBBELL, WeightMode.DUMBBELL_PER_HAND, 2f, mult = 2, tip = "Плавный перенос веса вперёд без удара задним коленом о пол."),
        ex("bb_lunge", "Выпады со штангой на спине", "Barbell Reverse/Forward Lunge", MuscleGroup.LEGS, "Ягодицы", EquipmentType.BARBELL, WeightMode.BARBELL_TOTAL, 2.5f, tip = "Шаг назад даёт больше стабильности и нагрузки на ягодицу."),
        ex("leg_press", "Жим ногами в тренажёре (45°)", "Leg Press", MuscleGroup.LEGS, "Ягодицы", EquipmentType.MACHINE, WeightMode.STACK_MACHINE, 10f, tip = "Поясница и таз плотно прижаты к спинке, колени не выпрямлять до щелчка."),
        ex("hack_squat", "Гакк-приседания в тренажёре", "Hack Squat", MuscleGroup.LEGS, "Ягодицы", EquipmentType.MACHINE, WeightMode.STACK_MACHINE, 5f, tip = "Низкая постановка стоп — больше квадрицепс, высокая — ягодицы."),
        ex("smith_squat", "Приседания в тренажёре Смита", "Smith Machine Squat", MuscleGroup.LEGS, "Ягодицы", EquipmentType.SMITH, WeightMode.BARBELL_TOTAL, 2.5f, barKg = 10f, tip = "Стопы слегка вынесены вперёд."),
        ex("leg_extension", "Разгибания ног сидя в тренажёре", "Leg Extension", MuscleGroup.LEGS, "", EquipmentType.MACHINE, WeightMode.STACK_MACHINE, 5f, tip = "Пиковое сокращение вверху 1 сек, плавное опускание."),
        ex("leg_curl_lying", "Сгибания ног лёжа в тренажёре", "Lying Leg Curl", MuscleGroup.LEGS, "", EquipmentType.MACHINE, WeightMode.STACK_MACHINE, 5f, tip = "Таз прижат к скамье, не отрывайте его при сгибании."),
        ex("leg_curl_seated", "Сгибания ног сидя в тренажёре", "Seated Leg Curl", MuscleGroup.LEGS, "", EquipmentType.MACHINE, WeightMode.STACK_MACHINE, 5f, tip = "Максимальное растяжение бицепса бедра вверху."),
        ex("hyper", "Гиперэкстензия с гирей/блином у груди", "Weighted Hyperextension", MuscleGroup.GLUTES, "Бицепс бедра, Спина", EquipmentType.KETTLEBELL, WeightMode.STACK_MACHINE, 4f, base = "squat", coef = 0.22f, tip = "Акцент на ягодицы и заднюю поверхность бедра: лёгкое округление верха спины."),
        ex("hip_thrust_bb", "Ягодичный мостик со штангой (Hip Thrust)", "Barbell Hip Thrust", MuscleGroup.GLUTES, "Бицепс бедра", EquipmentType.BARBELL, WeightMode.BARBELL_TOTAL, 2.5f, tip = "Лопатки на скамье, голени вертикальны в верхней точке, подкрут таза."),
        ex("hip_thrust_machine", "Ягодичный мост в тренажёре", "Glute Drive Machine", MuscleGroup.GLUTES, "Бицепс бедра", EquipmentType.MACHINE, WeightMode.STACK_MACHINE, 5f, tip = "Пауза 1–2 сек в верхней точке."),
        ex("glute_kickback", "Отведение ноги назад в кроссовере", "Cable Glute Kickback", MuscleGroup.GLUTES, "", EquipmentType.CABLE, WeightMode.STACK_MACHINE, 2.5f, tip = "Без прогиба в пояснице, движение только в тазобедренном суставе."),
        ex("hip_abduction", "Разведение ног сидя в тренажёре", "Hip Abduction Machine", MuscleGroup.GLUTES, "", EquipmentType.MACHINE, WeightMode.STACK_MACHINE, 5f, tip = "Наклон корпуса чуть вперёд усиливает работу средней ягодичной."),
        ex("hip_adduction", "Сведение ног сидя в тренажёре", "Hip Adduction Machine", MuscleGroup.LEGS, "", EquipmentType.MACHINE, WeightMode.STACK_MACHINE, 5f, tip = "Плавная амплитуда без рывка."),
        ex("calf_raise_standing", "Подъём на носки стоя", "Standing Calf Raise", MuscleGroup.LEGS, "", EquipmentType.MACHINE, WeightMode.STACK_MACHINE, 5f, tip = "Пауза 1–2 сек в нижней растянутой точке."),
        ex("calf_raise_seated", "Подъём на носки сидя", "Seated Calf Raise", MuscleGroup.LEGS, "", EquipmentType.MACHINE, WeightMode.STACK_MACHINE, 5f, tip = "Работает камбаловидная мышца."),
        ex("step_up", "Зашагивания на тумбу с гантелями", "Dumbbell Step-Ups", MuscleGroup.GLUTES, "Квадрицепс", EquipmentType.DUMBBELL, WeightMode.DUMBBELL_PER_HAND, 2f, mult = 2, tip = "Не отталкивайтесь нижней ногой."),
        ex("kb_swing", "Махи гирей (Kettlebell Swing)", "Kettlebell Swing", MuscleGroup.GLUTES, "Задняя цепь, Кор", EquipmentType.KETTLEBELL, WeightMode.STACK_MACHINE, 4f, tip = "Взрывное разгибание таза, руки работают как верёвки."),

        // ==================== ДЕЛЬТЫ (SHOULDERS) ====================
        ex("ohp", "Армейский жим штанги стоя", "Overhead Barbell Press", MuscleGroup.SHOULDERS, "Трицепс, Кор", EquipmentType.BARBELL, WeightMode.BARBELL_TOTAL, 2.5f, base = "bench", coef = 0.65f, tip = "Напрягите ягодицы и пресс, штанга движется вертикально мимо лица."),
        ex("ohp_seated_bb", "Жим штанги сидя (в силовой раме)", "Seated Barbell Press", MuscleGroup.SHOULDERS, "Трицепс", EquipmentType.BARBELL, WeightMode.BARBELL_TOTAL, 2.5f, base = "bench", coef = 0.68f, tip = "Спинка чуть под наклоном 80–85°."),
        ex("db_shoulder_press", "Жим гантелей сидя", "Seated Dumbbell Shoulder Press", MuscleGroup.SHOULDERS, "Трицепс", EquipmentType.DUMBBELL, WeightMode.DUMBBELL_PER_HAND, 2f, mult = 2, base = "bench", coef = 0.26f, tip = "Локти выведены слегка вперёд (в плоскости лопатки)."),
        ex("arnold_press", "Жим Арнольда сидя", "Arnold Press", MuscleGroup.SHOULDERS, "Трицепс", EquipmentType.DUMBBELL, WeightMode.DUMBBELL_PER_HAND, 2f, mult = 2, tip = "Плавный разворот кистей от груди вверх."),
        ex("smith_ohp", "Жим в Смите сидя на плечи", "Smith Seated Shoulder Press", MuscleGroup.SHOULDERS, "Трицепс", EquipmentType.SMITH, WeightMode.BARBELL_TOTAL, 2.5f, barKg = 10f, tip = "Удобен для работы близко к отказу."),
        ex("machine_shoulder_press", "Жим на плечи в тренажёре", "Machine Shoulder Press", MuscleGroup.SHOULDERS, "Трицепс", EquipmentType.MACHINE, WeightMode.STACK_MACHINE, 5f, tip = "Опускайте рукояти до уровня подбородка."),
        ex("lat_raise", "Махи гантелями в стороны", "Dumbbell Lateral Raise", MuscleGroup.SHOULDERS, "", EquipmentType.DUMBBELL, WeightMode.DUMBBELL_PER_HAND, 1f, mult = 2, base = "bench", coef = 0.14f, tip = "Ведите локти в стороны-чуть вперёд, без раскачки корпусом."),
        ex("cable_lat_raise", "Отведение руки в сторону в кроссовере", "Cable Lateral Raise", MuscleGroup.SHOULDERS, "", EquipmentType.CABLE, WeightMode.UNILATERAL_SINGLE, 2.5f, tip = "Постоянное натяжение по всей амплитуде."),
        ex("machine_lat_raise", "Отведения в стороны в тренажёре", "Machine Lateral Raise", MuscleGroup.SHOULDERS, "", EquipmentType.MACHINE, WeightMode.STACK_MACHINE, 5f, tip = "Плечи опущены вниз, трапеция расслаблена."),
        ex("front_raise_db", "Подъёмы гантелей перед собой", "Dumbbell Front Raise", MuscleGroup.SHOULDERS, "", EquipmentType.DUMBBELL, WeightMode.DUMBBELL_PER_HAND, 2f, mult = 2, tip = "До уровня глаз, без инерции."),
        ex("upright_row", "Тяга штанги/EZ к груди широким хватом", "Wide-Grip Upright Row", MuscleGroup.SHOULDERS, "Трапеция", EquipmentType.BARBELL, WeightMode.BARBELL_TOTAL, 2.5f, tip = "Широкий хват снижает риск импинджмента плеча."),
        ex("face_pull", "Тяга каната к лицу (задняя дельта)", "Face Pull", MuscleGroup.SHOULDERS, "Верх спины", EquipmentType.CABLE, WeightMode.STACK_MACHINE, 2.5f, base = "bench", coef = 0.38f, tip = "Тяните кисти ко лбу, разводя локти и проворачивая плечи наружу."),
        ex("rear_delt_fly_db", "Разведение гантелей в наклоне (задняя дельта)", "Bent-Over Rear Delt Fly", MuscleGroup.SHOULDERS, "Верх спины", EquipmentType.DUMBBELL, WeightMode.DUMBBELL_PER_HAND, 1f, mult = 2, tip = "Локти слегка согнуты, движение в плоскости плеч."),
        ex("reverse_pec_deck", "Обратная бабочка (задняя дельта)", "Reverse Pec Deck", MuscleGroup.SHOULDERS, "Верх спины", EquipmentType.MACHINE, WeightMode.STACK_MACHINE, 5f, tip = "Не сводите лопатки слишком рано, тяните задней дельтой."),
        ex("cable_rear_delt", "Обратные разведения в кроссовере", "Cable Rear Delt Fly", MuscleGroup.SHOULDERS, "", EquipmentType.CABLE, WeightMode.STACK_MACHINE, 2.5f, tip = "Крест-накрест без рукоятей за тросы."),

        // ==================== РУКИ (BICEPS & TRICEPS) ====================
        ex("bb_curl", "Сгибание штанги стоя", "Barbell Bicep Curl", MuscleGroup.BICEPS, "Предплечья", EquipmentType.BARBELL, WeightMode.BARBELL_TOTAL, 2.5f, base = "bench", coef = 0.40f, tip = "Локти зафиксированы у корпуса, без закидывания спиной."),
        ex("ez_curl", "Сгибание EZ-штанги стоя", "EZ-Bar Curl", MuscleGroup.BICEPS, "Предплечья", EquipmentType.BARBELL, WeightMode.BARBELL_TOTAL, 2.5f, barKg = 8f, tip = "Анатомически комфортный хват для запястий."),
        ex("db_curl", "Сгибание рук с гантелями стоя", "Dumbbell Bicep Curl", MuscleGroup.BICEPS, "Предплечья", EquipmentType.DUMBBELL, WeightMode.DUMBBELL_PER_HAND, 2f, mult = 2, tip = "Супинация кисти при подъёме."),
        ex("incline_db_curl", "Сгибание рук с гантелями на наклонной скамье", "Incline Dumbbell Curl", MuscleGroup.BICEPS, "", EquipmentType.DUMBBELL, WeightMode.DUMBBELL_PER_HAND, 2f, mult = 2, tip = "Максимальное растяжение длинной головки бицепса."),
        ex("hammer", "«Молотки» с гантелями стоя", "Hammer Curl", MuscleGroup.BICEPS, "Брахиалис, Предплечья", EquipmentType.DUMBBELL, WeightMode.DUMBBELL_PER_HAND, 2f, mult = 2, base = "bench", coef = 0.19f, tip = "Нейтральный хват на всём протяжении движения."),
        ex("conc_curl", "Концентрированное сгибание с гантелью", "Concentration Curl", MuscleGroup.BICEPS, "", EquipmentType.DUMBBELL, WeightMode.UNILATERAL_SINGLE, 1f, base = "bench", coef = 0.17f, tip = "Локоть упирается во внутреннюю часть бедра."),
        ex("preacher_curl", "Сгибания на скамье Скотта (EZ/гантель)", "Preacher Curl", MuscleGroup.BICEPS, "", EquipmentType.BARBELL, WeightMode.BARBELL_TOTAL, 2.5f, barKg = 8f, tip = "Плечи плотно на подушке, не бросайте вес вниз."),
        ex("cable_curl", "Сгибания рук в нижнем блоке", "Cable Bicep Curl", MuscleGroup.BICEPS, "", EquipmentType.CABLE, WeightMode.STACK_MACHINE, 2.5f, tip = "Постоянное натяжение в нижней точке."),
        ex("bayesian_curl", "Байесовские сгибания в кроссовере", "Bayesian Cable Curl", MuscleGroup.BICEPS, "", EquipmentType.CABLE, WeightMode.UNILATERAL_SINGLE, 2.5f, tip = "Стойте спиной к блоку, локоть отведён чуть назад."),
        ex("reverse_curl", "Сгибания обратным хватом (EZ/штанга)", "Reverse Barbell Curl", MuscleGroup.BICEPS, "Предплечья", EquipmentType.BARBELL, WeightMode.BARBELL_TOTAL, 2.5f, barKg = 8f, tip = "Укрепляет брахиорадиалис и предплечья."),
        ex("tri_pushdown", "Разгибание на трицепс в блоке (канат/прямая)", "Cable Tricep Pushdown", MuscleGroup.TRICEPS, "", EquipmentType.CABLE, WeightMode.STACK_MACHINE, 2.5f, base = "bench", coef = 0.25f, tip = "Локти прижаты к бокам, полное выпрямление рук внизу."),
        ex("tri_overhead_cable", "Разгибания рук на трицепс из-за головы в блоке", "Overhead Cable Tricep Extension", MuscleGroup.TRICEPS, "", EquipmentType.CABLE, WeightMode.STACK_MACHINE, 2.5f, tip = "Сильное растяжение длинной головки трицепса."),
        ex("db_skull", "Французский жим с гантелями лёжа", "Dumbbell Skull Crusher", MuscleGroup.TRICEPS, "", EquipmentType.DUMBBELL, WeightMode.DUMBBELL_PER_HAND, 2f, mult = 2, base = "bench", coef = 0.17f, tip = "Нейтральный хват, опускайте гантели к ушам/за голову."),
        ex("ez_skull", "Французский жим с EZ-штангой лёжа", "EZ-Bar Skull Crusher", MuscleGroup.TRICEPS, "", EquipmentType.BARBELL, WeightMode.BARBELL_TOTAL, 2.5f, barKg = 8f, tip = "Плечи слегка наклонены назад для постоянного напряжения."),
        ex("close_grip_bench", "Жим штанги узким хватом", "Close-Grip Bench Press", MuscleGroup.TRICEPS, "Грудь, Передняя дельта", EquipmentType.BARBELL, WeightMode.BARBELL_TOTAL, 2.5f, base = "bench", coef = 0.88f, tip = "Хват на ширине плеч, локти вдоль корпуса."),
        ex("db_overhead_ext", "Разгибание одной гантели из-за головы", "Overhead Dumbbell Extension", MuscleGroup.TRICEPS, "", EquipmentType.DUMBBELL, WeightMode.STACK_MACHINE, 2f, tip = "Держите гантель двумя руками или поочерёдно одной."),
        ex("dips_triceps", "Отжимания на брусьях (акцент на трицепс)", "Tricep Dips", MuscleGroup.TRICEPS, "Грудь", EquipmentType.BODYWEIGHT, WeightMode.BODYWEIGHT_ADDED, 2.5f, tip = "Вертикальный корпус, локти направлены назад."),
        ex("bench_dips", "Обратные отжимания от скамьи", "Bench Dips", MuscleGroup.TRICEPS, "", EquipmentType.BODYWEIGHT, WeightMode.BODYWEIGHT_ADDED, 5f, tip = "Спина близко к скамье, не опускайтесь слишком глубоко, если дискомфорт в плечах."),
        ex("wrist_curl", "Сгибания кистей со штангой/гантелями", "Wrist Curl", MuscleGroup.BICEPS, "Предплечья", EquipmentType.BARBELL, WeightMode.BARBELL_TOTAL, 2.5f, tip = "Изоляция сгибателей предплечья."),

        // ==================== КОР / ПРЕСС (CORE) ====================
        ex("incline_crunch", "Скручивания на наклонной скамье", "Incline Sit-Ups / Crunches", MuscleGroup.CORE, "", EquipmentType.BODYWEIGHT, WeightMode.BODYWEIGHT_ADDED, 2.5f, tip = "Скручивайте грудной отдел к тазу, не тяните себя за шею."),
        ex("leg_raise", "Подъёмы ног / «Складка» на скамье", "Bench Leg Raises", MuscleGroup.CORE, "", EquipmentType.BODYWEIGHT, WeightMode.BODYWEIGHT_ADDED, 1f, tip = "Подкручивайте таз вверх, не бросайте ноги вниз."),
        ex("hanging_leg_raise", "Подъёмы ног в висе на перекладине", "Hanging Leg Raises", MuscleGroup.CORE, "Предплечья", EquipmentType.BODYWEIGHT, WeightMode.BODYWEIGHT_ADDED, 1f, tip = "Без раскачки, поднимайте колени/носки выше горизонтали."),
        ex("captains_chair_raise", "Подъёмы ног в упоре на локтях", "Captain's Chair Leg Raise", MuscleGroup.CORE, "", EquipmentType.BODYWEIGHT, WeightMode.BODYWEIGHT_ADDED, 1f, tip = "Поясница прижата к спинке."),
        ex("cable_crunch", "Скручивания в верхнем блоке («Молитва»)", "Cable Crunch", MuscleGroup.CORE, "", EquipmentType.CABLE, WeightMode.STACK_MACHINE, 2.5f, tip = "Таз неподвижен, скручивайте позвоночник, а не сгибайтесь в тазобедренном."),
        ex("ab_wheel", "Ролик для пресса (Ab Wheel)", "Ab Wheel Rollout", MuscleGroup.CORE, "Широчайшие, Плечи", EquipmentType.BODYWEIGHT, WeightMode.BODYWEIGHT_ADDED, 1f, tip = "Поясница не прогибается, держите пресс напряжённым."),
        ex("plank", "Планка (секунды / + вес)", "Plank", MuscleGroup.CORE, "Плечи, Ягодицы", EquipmentType.BODYWEIGHT, WeightMode.BODYWEIGHT_ADDED, 5f, tip = "Подкрутите таз, напрягите ягодицы и пресс."),
        ex("russian_twist", "Русский твист с блином/гантелью", "Russian Twist", MuscleGroup.CORE, "", EquipmentType.BODYWEIGHT, WeightMode.BODYWEIGHT_ADDED, 2.5f, tip = "Поворот грудного отдела, взгляд следует за руками."),
        ex("pallof_press", "Жим Паллофа в блоке (антиротация)", "Pallof Press", MuscleGroup.CORE, "", EquipmentType.CABLE, WeightMode.STACK_MACHINE, 2.5f, tip = "Удерживайте корпус от поворота к блоку."),
        ex("bicycle_crunch", "«Велосипед» на полу", "Bicycle Crunch", MuscleGroup.CORE, "", EquipmentType.BODYWEIGHT, WeightMode.BODYWEIGHT_ADDED, 1f, tip = "Медленный контроль каждой смены."),
        ex("side_plank", "Боковая планка", "Side Plank", MuscleGroup.CORE, "", EquipmentType.BODYWEIGHT, WeightMode.BODYWEIGHT_ADDED, 1f, tip = "Акцент на косые мышцы и стабилизаторы таза."),
        ex("woodchopper", "Дровосек в кроссовере", "Cable Woodchopper", MuscleGroup.CORE, "", EquipmentType.CABLE, WeightMode.STACK_MACHINE, 2.5f, tip = "Мощное вращение корпуса с фиксацией таза."),

        // ==================== КАРДИО / ФУНКЦИОНАЛ (CARDIO) ====================
        ex("treadmill", "Ходьба в гору на дорожке", "Incline Treadmill Walk", MuscleGroup.CARDIO, "Икры, Ягодицы", EquipmentType.CARDIO, WeightMode.CARDIO, 1f, tip = "Держите целевой пульс в зоне 2 (120–140 уд/мин), не держитесь руками за поручни."),
        ex("treadmill_run", "Бег на беговой дорожке", "Treadmill Run", MuscleGroup.CARDIO, "Ноги", EquipmentType.CARDIO, WeightMode.CARDIO, 1f, tip = "Ровный темп или интервальный протокол."),
        ex("elliptical", "Эллиптический тренажёр", "Elliptical Trainer", MuscleGroup.CARDIO, "Ноги, Руки", EquipmentType.CARDIO, WeightMode.CARDIO, 1f, tip = "Низкоударное кардио для суставов."),
        ex("stationary_bike", "Велотренажёр", "Stationary Bike", MuscleGroup.CARDIO, "Квадрицепс", EquipmentType.CARDIO, WeightMode.CARDIO, 1f, tip = "Настройте высоту седла под лёгкий сгиб колена внизу."),
        ex("rowing_machine", "Гребной тренажёр (Concept2)", "Rowing Machine", MuscleGroup.CARDIO, "Спина, Ноги", EquipmentType.CARDIO, WeightMode.CARDIO, 1f, tip = "Толчок ногами → наклон корпуса → тяга руками."),
        ex("stairmaster", "Степпер / Лестница (StairMaster)", "Stair Climber", MuscleGroup.CARDIO, "Ягодицы, Икры", EquipmentType.CARDIO, WeightMode.CARDIO, 1f, tip = "Полная постановка стопы на ступень."),
        ex("jump_rope", "Прыжки со скакалкой", "Jump Rope", MuscleGroup.CARDIO, "Икры, Плечи", EquipmentType.CARDIO, WeightMode.CARDIO, 1f, tip = "Прыжки на носках, вращение кистями."),
        ex("farmers_walk", "Прогулка фермера с гантелями/гирями", "Farmer's Walk", MuscleGroup.FULL_BODY, "Предплечья, Кор, Трапеция", EquipmentType.DUMBBELL, WeightMode.DUMBBELL_PER_HAND, 2f, mult = 2, tip = "Опущенные плечи, ровный быстрый шаг."),
        ex("burpees", "Бёрпи", "Burpees", MuscleGroup.FULL_BODY, "Грудь, Ноги", EquipmentType.BODYWEIGHT, WeightMode.CARDIO, 1f, tip = "Контролируемый темп и ровное дыхание."),
        ex("sled_push", "Толкание саней (Sled Push)", "Sled Push", MuscleGroup.FULL_BODY, "Ноги, Ягодицы", EquipmentType.MACHINE, WeightMode.STACK_MACHINE, 10f, tip = "Короткие мощные шаги с наклоном корпуса.")
    )

    // ==================== BUILT-IN STARTER PROGRAMS ====================

    data class SeedProgramBundle(
        val programs: List<ProgramEntity>,
        val days: List<ProgramDayEntity>,
        val templates: List<TemplateExerciseEntity>
    )

    fun defaultPrograms(): SeedProgramBundle {
        val programs = mutableListOf<ProgramEntity>()
        val days = mutableListOf<ProgramDayEntity>()
        val templates = mutableListOf<TemplateExerciseEntity>()

        fun addDay(
            programId: String,
            week: Int,
            order: Int,
            code: String,
            title: String,
            items: List<TemplateExerciseEntity>
        ) {
            val dayId = "${programId}_w${week}_d${order}"
            days.add(ProgramDayEntity(dayId, programId, week, order, code, title))
            templates.addAll(items.mapIndexed { idx, it -> it.copy(id = "${dayId}_$idx", programDayId = dayId, orderIndex = idx) })
        }

        fun t(
            exId: String,
            sets: Int,
            repMin: Int,
            repMax: Int = repMin,
            rpe: Float? = 8.0f,
            rest: Int = 90,
            block: String = "ПОДХОДЫ",
            ssGroup: String? = null,
            prog: ProgressionType = ProgressionType.DOUBLE_PROGRESSION,
            overrideW: Float? = null,
            note: String = ""
        ) = TemplateExerciseEntity(
            id = "",
            programDayId = "",
            exerciseId = exId,
            orderIndex = 0,
            supersetGroupId = ssGroup,
            blockLabel = block,
            targetSets = sets,
            repMin = repMin,
            repMax = repMax,
            targetRpe = rpe,
            restSeconds = rest,
            progressionType = prog,
            overrideWeightKg = overrideW,
            notes = note
        )

        // 1. Lossless migration of user's 3-Week Full-Body Сушка program from rpe_tracker_full_body.html
        val pCutId = "prog_fullbody_cut"
        programs.add(
            ProgramEntity(
                id = pCutId,
                name = "Full-Body Сушка (3 недели · RPE)",
                description = "Классическая 3-недельная программа А/Б/В с волновой прогрессией RPE, суперсетами, трисетами и кардио в конце тренировки.",
                weeksCount = 3,
                splitType = SplitType.FULL_BODY,
                isActive = true,
                isBuiltIn = true
            )
        )

        // Week 1
        addDay(pCutId, 1, 1, "А", "Жим + Присед + Спина", listOf(
            t("bench", 3, 8, 8, 6.5f, 150, "БАЗА 1", null, ProgressionType.WAVE_RPE, null, "Отдых 150с"),
            t("squat", 3, 8, 8, 6.5f, 150, "БАЗА 2", null, ProgressionType.WAVE_RPE, null, "Отдых 150с"),
            t("bb_row", 3, 9, 9, 7.0f, 0, "СУПЕРСЕТ 1А", "ss1", ProgressionType.WAVE_RPE, null, "Без паузы к 1Б"),
            t("lat_raise", 3, 14, 14, 8.0f, 75, "СУПЕРСЕТ 1Б", "ss1", ProgressionType.WAVE_RPE, null, "Отдых 75с после пары"),
            t("bb_curl", 2, 12, 12, 8.0f, 0, "ТРИСЕТ 1", "ts1", ProgressionType.WAVE_RPE, null, "Строгая техника"),
            t("tri_pushdown", 2, 14, 14, 8.0f, 0, "ТРИСЕТ 2", "ts1", ProgressionType.WAVE_RPE, null, "Канатная рукоять"),
            t("incline_crunch", 2, 18, 18, 8.0f, 60, "ТРИСЕТ 3", "ts1", ProgressionType.WAVE_RPE, 0f, "Свой вес · отдых 60с"),
            t("treadmill", 1, 15, 15, 6.0f, 0, "КАРДИО", null, ProgressionType.WAVE_RPE, null, "15 мин · наклон 10% · 5.0–5.5 км/ч · пульс 125–138")
        ))
        addDay(pCutId, 1, 2, "Б", "Задняя цепь + Верх", listOf(
            t("rdl", 3, 9, 9, 6.5f, 150, "БАЗА 1", null, ProgressionType.WAVE_RPE, null, "Отдых 150с"),
            t("db_incline", 3, 9, 9, 7.0f, 0, "СУПЕРСЕТ 1А", "ss1", ProgressionType.WAVE_RPE, null, "Наклон 30° · к 1Б"),
            t("lat_pulldown", 3, 9, 9, 7.0f, 75, "СУПЕРСЕТ 1Б", "ss1", ProgressionType.WAVE_RPE, null, "Отдых 75с после пары"),
            t("bulgarian", 3, 9, 9, 7.0f, 90, "НОГИ", null, ProgressionType.WAVE_RPE, null, "На каждую ногу · отдых 90с"),
            t("face_pull", 3, 15, 15, 7.5f, 0, "ТРИСЕТ 1", "ts1", ProgressionType.WAVE_RPE, null, "Задняя дельта"),
            t("db_skull", 2, 12, 12, 8.0f, 0, "ТРИСЕТ 2", "ts1", ProgressionType.WAVE_RPE, null, "Нейтральный хват"),
            t("hammer", 2, 12, 12, 8.0f, 60, "ТРИСЕТ 3", "ts1", ProgressionType.WAVE_RPE, null, "Отдых 60с после круга"),
            t("treadmill", 1, 15, 15, 6.0f, 0, "КАРДИО", null, ProgressionType.WAVE_RPE, null, "15 мин · наклон 10–12% · 5.2–5.5 км/ч")
        ))
        addDay(pCutId, 1, 3, "В", "Пауза 1 сек + Метаболик", listOf(
            t("bench_pause", 3, 6, 6, 7.0f, 150, "БАЗА 1", null, ProgressionType.WAVE_RPE, null, "Пауза 1 сек на груди · отдых 150с"),
            t("goblet", 3, 14, 14, 7.5f, 0, "СУПЕРСЕТ 1А", "ss1", ProgressionType.WAVE_RPE, null, "У груди · к 1Б"),
            t("cable_row", 3, 9, 9, 7.0f, 75, "СУПЕРСЕТ 1Б", "ss1", ProgressionType.WAVE_RPE, null, "Отдых 75с после пары"),
            t("db_neutral", 3, 10, 10, 7.5f, 0, "СУПЕРСЕТ 2А", "ss2", ProgressionType.WAVE_RPE, null, "Нейтральный хват · к 2Б"),
            t("lat_raise", 3, 14, 14, 8.0f, 75, "СУПЕРСЕТ 2Б", "ss2", ProgressionType.WAVE_RPE, null, "Отдых 75с после пары"),
            t("conc_curl", 2, 14, 14, 8.0f, 0, "ТРИСЕТ 1", "ts1", ProgressionType.WAVE_RPE, null, "На каждую руку"),
            t("tri_pushdown", 2, 14, 14, 8.0f, 0, "ТРИСЕТ 2", "ts1", ProgressionType.WAVE_RPE, null, "Прямая рукоять"),
            t("leg_raise", 3, 15, 15, 8.0f, 60, "ТРИСЕТ 3", "ts1", ProgressionType.WAVE_RPE, 0f, "Отдых 60с после круга"),
            t("treadmill", 1, 15, 15, 6.0f, 0, "КАРДИО", null, ProgressionType.WAVE_RPE, null, "15 мин · наклон 10–12% · 5.2–5.5 км/ч")
        ))

        // Week 2
        addDay(pCutId, 2, 1, "А", "Жим + Присед + Спина", listOf(
            t("bench", 3, 8, 8, 7.5f, 150, "БАЗА 1", null, ProgressionType.WAVE_RPE, null, "Отдых 150с"),
            t("squat", 3, 8, 8, 7.5f, 150, "БАЗА 2", null, ProgressionType.WAVE_RPE, null, "Отдых 150с"),
            t("bb_row", 3, 9, 9, 8.0f, 0, "СУПЕРСЕТ 1А", "ss1", ProgressionType.WAVE_RPE, null, "Без паузы к 1Б"),
            t("lat_raise", 3, 15, 15, 8.5f, 75, "СУПЕРСЕТ 1Б", "ss1", ProgressionType.WAVE_RPE, null, "Отдых 75с после пары"),
            t("bb_curl", 2, 12, 12, 8.5f, 0, "ТРИСЕТ 1", "ts1", ProgressionType.WAVE_RPE, null, "Строгая техника"),
            t("tri_pushdown", 2, 14, 14, 8.5f, 0, "ТРИСЕТ 2", "ts1", ProgressionType.WAVE_RPE, null, "Канатная рукоять"),
            t("incline_crunch", 2, 18, 18, 8.5f, 60, "ТРИСЕТ 3", "ts1", ProgressionType.WAVE_RPE, 5f, "Блин +5 кг · отдых 60с"),
            t("treadmill", 1, 15, 15, 6.0f, 0, "КАРДИО", null, ProgressionType.WAVE_RPE, null, "15 мин · наклон 10% · 5.0–5.5 км/ч")
        ))
        addDay(pCutId, 2, 2, "Б", "Задняя цепь + Объём ног", listOf(
            t("rdl", 3, 9, 9, 7.5f, 150, "БАЗА 1", null, ProgressionType.WAVE_RPE, null, "Отдых 150с"),
            t("db_incline", 3, 9, 9, 8.0f, 0, "СУПЕРСЕТ 1А", "ss1", ProgressionType.WAVE_RPE, null, "Наклон 30° · к 1Б"),
            t("lat_pulldown", 3, 9, 9, 8.0f, 75, "СУПЕРСЕТ 1Б", "ss1", ProgressionType.WAVE_RPE, null, "Отдых 75с после пары"),
            t("hyper", 3, 14, 14, 8.0f, 75, "НОГИ 1", null, ProgressionType.WAVE_RPE, null, "Гиря у груди · отдых 75с"),
            t("lunges", 2, 10, 10, 8.0f, 90, "НОГИ 2", null, ProgressionType.WAVE_RPE, null, "10 шагов/ногу · отдых 90с"),
            t("face_pull", 3, 15, 15, 8.0f, 0, "ТРИСЕТ 1", "ts1", ProgressionType.WAVE_RPE, null, "Задняя дельта"),
            t("db_skull", 2, 12, 12, 8.5f, 0, "ТРИСЕТ 2", "ts1", ProgressionType.WAVE_RPE, null, "Нейтральный хват"),
            t("hammer", 2, 12, 12, 8.5f, 60, "ТРИСЕТ 3", "ts1", ProgressionType.WAVE_RPE, null, "Отдых 60с после круга"),
            t("treadmill", 1, 15, 15, 6.0f, 0, "КАРДИО", null, ProgressionType.WAVE_RPE, null, "15 мин · наклон 10–12% · 5.2–5.5 км/ч")
        ))
        addDay(pCutId, 2, 3, "В", "Пауза 1 сек + Метаболик", listOf(
            t("bench_pause", 3, 6, 6, 8.0f, 150, "БАЗА 1", null, ProgressionType.WAVE_RPE, null, "Пауза 1 сек · отдых 150с"),
            t("goblet", 3, 15, 15, 8.0f, 0, "СУПЕРСЕТ 1А", "ss1", ProgressionType.WAVE_RPE, null, "У груди · к 1Б"),
            t("cable_row", 3, 9, 9, 8.0f, 75, "СУПЕРСЕТ 1Б", "ss1", ProgressionType.WAVE_RPE, null, "Отдых 75с после пары"),
            t("db_neutral", 3, 10, 10, 8.0f, 0, "СУПЕРСЕТ 2А", "ss2", ProgressionType.WAVE_RPE, null, "Нейтральный хват · к 2Б"),
            t("lat_raise", 3, 15, 15, 8.5f, 75, "СУПЕРСЕТ 2Б", "ss2", ProgressionType.WAVE_RPE, null, "Отдых 75с после пары"),
            t("conc_curl", 2, 14, 14, 8.5f, 0, "ТРИСЕТ 1", "ts1", ProgressionType.WAVE_RPE, null, "На каждую руку"),
            t("tri_pushdown", 2, 14, 14, 8.5f, 0, "ТРИСЕТ 2", "ts1", ProgressionType.WAVE_RPE, null, "Прямая рукоять"),
            t("leg_raise", 3, 15, 15, 8.5f, 60, "ТРИСЕТ 3", "ts1", ProgressionType.WAVE_RPE, 0f, "Отдых 60с после круга"),
            t("treadmill", 1, 15, 15, 6.0f, 0, "КАРДИО", null, ProgressionType.WAVE_RPE, null, "15 мин · наклон 10–12% · 5.2–5.5 км/ч")
        ))

        // Week 3
        addDay(pCutId, 3, 1, "А", "Силовая фиксация", listOf(
            t("bench", 3, 6, 6, 8.0f, 150, "БАЗА 1", null, ProgressionType.WAVE_RPE, null, "Отдых 150с"),
            t("squat", 3, 6, 6, 8.0f, 150, "БАЗА 2", null, ProgressionType.WAVE_RPE, null, "Отдых 150с"),
            t("bb_row", 3, 7, 7, 8.5f, 0, "СУПЕРСЕТ 1А", "ss1", ProgressionType.WAVE_RPE, null, "Без паузы к 1Б"),
            t("lat_raise", 3, 14, 14, 9.0f, 75, "СУПЕРСЕТ 1Б", "ss1", ProgressionType.WAVE_RPE, null, "Отдых 75с после пары"),
            t("bb_curl", 2, 10, 10, 9.0f, 0, "ТРИСЕТ 1", "ts1", ProgressionType.WAVE_RPE, null, "Строгая техника"),
            t("tri_pushdown", 2, 12, 12, 9.0f, 0, "ТРИСЕТ 2", "ts1", ProgressionType.WAVE_RPE, null, "Канатная рукоять"),
            t("incline_crunch", 2, 16, 16, 9.0f, 60, "ТРИСЕТ 3", "ts1", ProgressionType.WAVE_RPE, 10f, "Блин +10 кг · отдых 60с"),
            t("treadmill", 1, 15, 15, 6.0f, 0, "КАРДИО", null, ProgressionType.WAVE_RPE, null, "15 мин · наклон 10% · 5.0–5.5 км/ч")
        ))
        addDay(pCutId, 3, 2, "Б", "Задняя цепь + Сила", listOf(
            t("rdl", 3, 7, 7, 8.5f, 150, "БАЗА 1", null, ProgressionType.WAVE_RPE, null, "Отдых 150с"),
            t("db_incline", 3, 7, 7, 8.5f, 0, "СУПЕРСЕТ 1А", "ss1", ProgressionType.WAVE_RPE, null, "Наклон 30° · к 1Б"),
            t("lat_pulldown", 3, 7, 7, 8.5f, 75, "СУПЕРСЕТ 1Б", "ss1", ProgressionType.WAVE_RPE, null, "Отдых 75с после пары"),
            t("bulgarian", 3, 7, 7, 8.5f, 90, "НОГИ", null, ProgressionType.WAVE_RPE, null, "На каждую ногу · отдых 90с"),
            t("face_pull", 3, 15, 15, 8.5f, 0, "ТРИСЕТ 1", "ts1", ProgressionType.WAVE_RPE, null, "Задняя дельта"),
            t("db_skull", 2, 10, 10, 9.0f, 0, "ТРИСЕТ 2", "ts1", ProgressionType.WAVE_RPE, null, "Нейтральный хват"),
            t("hammer", 2, 10, 10, 9.0f, 60, "ТРИСЕТ 3", "ts1", ProgressionType.WAVE_RPE, null, "Отдых 60с после круга"),
            t("treadmill", 1, 15, 15, 6.0f, 0, "КАРДИО", null, ProgressionType.WAVE_RPE, null, "15 мин · наклон 10–12% · 5.2–5.5 км/ч")
        ))
        addDay(pCutId, 3, 3, "В", "Пауза 1 сек + Финал", listOf(
            t("bench_pause", 3, 5, 5, 8.5f, 150, "БАЗА 1", null, ProgressionType.WAVE_RPE, null, "Пауза 1 сек · отдых 150с"),
            t("goblet", 3, 15, 15, 8.5f, 0, "СУПЕРСЕТ 1А", "ss1", ProgressionType.WAVE_RPE, 35f, "Темп 3 сек вниз · к 1Б"),
            t("cable_row", 3, 7, 7, 8.5f, 75, "СУПЕРСЕТ 1Б", "ss1", ProgressionType.WAVE_RPE, null, "Отдых 75с после пары"),
            t("db_neutral", 3, 8, 8, 8.5f, 0, "СУПЕРСЕТ 2А", "ss2", ProgressionType.WAVE_RPE, null, "Нейтральный хват · к 2Б"),
            t("lat_raise", 3, 14, 14, 9.0f, 75, "СУПЕРСЕТ 2Б", "ss2", ProgressionType.WAVE_RPE, null, "Отдых 75с после пары"),
            t("conc_curl", 2, 10, 10, 9.0f, 0, "ТРИСЕТ 1", "ts1", ProgressionType.WAVE_RPE, null, "На каждую руку"),
            t("tri_pushdown", 2, 12, 12, 9.0f, 0, "ТРИСЕТ 2", "ts1", ProgressionType.WAVE_RPE, null, "Прямая рукоять"),
            t("leg_raise", 3, 18, 18, 9.0f, 60, "ТРИСЕТ 3", "ts1", ProgressionType.WAVE_RPE, 0f, "Отдых 60с после круга"),
            t("treadmill", 1, 15, 15, 6.0f, 0, "КАРДИО", null, ProgressionType.WAVE_RPE, null, "15 мин · наклон 10–12% · 5.2–5.5 км/ч")
        ))

        // 2. Universal Full-Body 3x/week
        val pFb = "prog_fullbody_base"
        programs.add(
            ProgramEntity(
                id = pFb,
                name = "Универсальный Full-Body (3× в нед.)",
                description = "Сбалансированная программа на всё тело с двойной прогрессией (8–12 повторений) для набора массы и силы.",
                weeksCount = 1,
                splitType = SplitType.FULL_BODY,
                isActive = false,
                isBuiltIn = true
            )
        )
        addDay(pFb, 1, 1, "А", "Full-Body A (Присед + Жим)", listOf(
            t("squat", 3, 6, 8, 8.0f, 150, "БАЗА"),
            t("bench", 3, 6, 8, 8.0f, 150, "БАЗА"),
            t("lat_pulldown", 3, 8, 12, 8.0f, 90, "СПИНА"),
            t("db_shoulder_press", 3, 8, 12, 8.0f, 90, "ПЛЕЧИ"),
            t("leg_curl_lying", 3, 10, 12, 8.5f, 75, "БИЦЕПС БЕДРА"),
            t("cable_crunch", 3, 12, 15, 8.5f, 60, "КОР")
        ))
        addDay(pFb, 1, 2, "Б", "Full-Body Б (Тяга + Верх)", listOf(
            t("rdl", 3, 8, 10, 8.0f, 150, "БАЗА"),
            t("db_incline", 3, 8, 12, 8.0f, 120, "ГРУДЬ"),
            t("cable_row", 3, 8, 12, 8.0f, 90, "СПИНА"),
            t("leg_press", 3, 10, 12, 8.5f, 120, "НОГИ"),
            t("lat_raise", 3, 12, 15, 8.5f, 60, "ДЕЛЬТЫ"),
            t("ez_curl", 3, 10, 12, 8.5f, 60, "РУКИ")
        ))

        // 3. Upper / Lower 4x/week
        val pUl = "prog_upper_lower"
        programs.add(
            ProgramEntity(
                id = pUl,
                name = "Верх / Низ (4× в нед.)",
                description = "Классический сплит для среднего и продвинутого уровня: 2 силовых дня и 2 гипертрофийных.",
                weeksCount = 1,
                splitType = SplitType.UPPER_LOWER,
                isActive = false,
                isBuiltIn = true
            )
        )
        addDay(pUl, 1, 1, "В1", "Верх (Сила)", listOf(
            t("bench", 4, 5, 6, 8.0f, 150, "ЖИМ"),
            t("bb_row", 4, 6, 8, 8.0f, 120, "ТЯГА"),
            t("ohp", 3, 6, 8, 8.0f, 120, "ПЛЕЧИ"),
            t("pullups", 3, 6, 10, 8.5f, 90, "СПИНА"),
            t("ez_skull", 3, 8, 12, 8.5f, 75, "ТРИЦЕПС"),
            t("bb_curl", 3, 8, 12, 8.5f, 75, "БИЦЕПС")
        ))
        addDay(pUl, 1, 2, "Н1", "Низ (Сила)", listOf(
            t("squat", 4, 5, 6, 8.0f, 180, "ПРИСЕД"),
            t("rdl", 3, 6, 8, 8.0f, 150, "ЗАДНЯЯ ЦЕПЬ"),
            t("leg_press", 3, 8, 12, 8.5f, 120, "КВАДРИЦЕПС"),
            t("leg_curl_seated", 3, 10, 12, 8.5f, 75, "БИЦЕПС БЕДРА"),
            t("calf_raise_standing", 4, 12, 15, 8.5f, 60, "ИКРЫ"),
            t("hanging_leg_raise", 3, 10, 15, 8.5f, 60, "ПРЕСС")
        ))
        addDay(pUl, 1, 3, "В2", "Верх (Объём)", listOf(
            t("db_incline", 3, 8, 12, 8.5f, 120, "ГРУДЬ"),
            t("lat_pulldown", 3, 8, 12, 8.5f, 90, "СПИНА"),
            t("pec_deck", 3, 12, 15, 8.5f, 75, "ГРУДЬ"),
            t("cable_row", 3, 10, 12, 8.5f, 90, "СПИНА"),
            t("lat_raise", 4, 12, 18, 9.0f, 60, "ДЕЛЬТЫ"),
            t("face_pull", 3, 15, 20, 8.5f, 60, "ЗАДНЯЯ ДЕЛЬТА")
        ))
        addDay(pUl, 1, 4, "Н2", "Низ (Объём)", listOf(
            t("hip_thrust_bb", 3, 8, 12, 8.5f, 120, "ЯГОДИЦЫ"),
            t("bulgarian", 3, 8, 12, 8.5f, 90, "НОГИ"),
            t("leg_extension", 3, 12, 15, 9.0f, 75, "КВАДРИЦЕПС"),
            t("leg_curl_lying", 3, 10, 15, 9.0f, 75, "БИЦЕПС БЕДРА"),
            t("calf_raise_seated", 4, 12, 18, 8.5f, 60, "ИКРЫ"),
            t("ab_wheel", 3, 10, 15, 8.5f, 60, "ПРЕСС")
        ))

        // 4. Push / Pull / Legs
        val pPpl = "prog_ppl"
        programs.add(
            ProgramEntity(
                id = pPpl,
                name = "Тяни / Толкай / Ноги (PPL)",
                description = "Популярный трёхдневный сплит с акцентом на гармоничную проработку всех мышечных групп.",
                weeksCount = 1,
                splitType = SplitType.PPL,
                isActive = false,
                isBuiltIn = true
            )
        )
        addDay(pPpl, 1, 1, "Push", "Толкай (Грудь, Плечи, Трицепс)", listOf(
            t("bench", 3, 6, 8, 8.0f, 150, "ГРУДЬ"),
            t("db_incline", 3, 8, 12, 8.5f, 120, "ГРУДЬ"),
            t("db_shoulder_press", 3, 8, 12, 8.0f, 90, "ПЛЕЧИ"),
            t("lat_raise", 4, 12, 15, 9.0f, 60, "СРЕДНЯЯ ДЕЛЬТА"),
            t("tri_pushdown", 3, 10, 14, 8.5f, 60, "ТРИЦЕПС"),
            t("tri_overhead_cable", 3, 10, 14, 8.5f, 60, "ТРИЦЕПС")
        ))
        addDay(pPpl, 1, 2, "Pull", "Тяни (Спина, Задняя дельта, Бицепс)", listOf(
            t("pullups", 3, 6, 10, 8.0f, 120, "СПИНА"),
            t("bb_row", 3, 8, 10, 8.0f, 120, "СПИНА"),
            t("cable_row", 3, 10, 12, 8.5f, 90, "СПИНА"),
            t("face_pull", 3, 15, 20, 8.5f, 60, "ЗАДНЯЯ ДЕЛЬТА"),
            t("ez_curl", 3, 8, 12, 8.5f, 60, "БИЦЕПС"),
            t("hammer", 3, 10, 12, 8.5f, 60, "БИЦЕПС")
        ))
        addDay(pPpl, 1, 3, "Legs", "Ноги и Кор", listOf(
            t("squat", 3, 6, 8, 8.0f, 150, "ПРИСЕД"),
            t("rdl", 3, 8, 10, 8.0f, 120, "ЗАДНЯЯ ЦЕПЬ"),
            t("leg_press", 3, 10, 12, 8.5f, 120, "НОГИ"),
            t("leg_curl_seated", 3, 10, 15, 8.5f, 75, "БИЦЕПС БЕДРА"),
            t("calf_raise_standing", 4, 12, 16, 8.5f, 60, "ИКРЫ"),
            t("cable_crunch", 3, 12, 15, 8.5f, 60, "ПРЕСС")
        ))

        // 5. Express 45-min supersets
        val pExp = "prog_express_45"
        programs.add(
            ProgramEntity(
                id = pExp,
                name = "Экспресс-зал 45 мин (Суперсеты)",
                description = "Короткие интенсивные тренировки на всё тело антагонистичными суперсетами для занятых дней.",
                weeksCount = 1,
                splitType = SplitType.FULL_BODY,
                isActive = false,
                isBuiltIn = true
            )
        )
        addDay(pExp, 1, 1, "А", "Суперсеты Антагонисты", listOf(
            t("db_bench_flat", 3, 8, 10, 8.0f, 0, "СУПЕРСЕТ 1А", "ss1"),
            t("cable_row", 3, 8, 10, 8.0f, 90, "СУПЕРСЕТ 1Б", "ss1"),
            t("goblet", 3, 10, 12, 8.0f, 0, "СУПЕРСЕТ 2А", "ss2"),
            t("leg_curl_lying", 3, 10, 12, 8.5f, 75, "СУПЕРСЕТ 2Б", "ss2"),
            t("lat_raise", 3, 12, 15, 8.5f, 0, "СУПЕРСЕТ 3А", "ss3"),
            t("tri_pushdown", 3, 12, 15, 8.5f, 60, "СУПЕРСЕТ 3Б", "ss3")
        ))

        return SeedProgramBundle(programs, days, templates)
    }
}
