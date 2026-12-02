package com.example.forge.domain.math

import com.example.forge.domain.i18n.AppLanguage
import com.example.forge.domain.i18n.StringsRegistry
import com.example.forge.domain.model.ExperienceLevel
import com.example.forge.domain.model.Gender
import com.example.forge.domain.model.GymEquipmentAccess
import com.example.forge.domain.model.ProgressionType
import com.example.forge.domain.model.SplitType
import com.example.forge.domain.model.TrainingGoal
import kotlin.math.roundToInt

data class PlanGenerationInput(
    val gender: Gender = Gender.MALE,
    val age: Int = 26,
    val heightCm: Float = 176f,
    val weightKg: Float = 80f,
    val goal: TrainingGoal = TrainingGoal.MUSCLE_GAIN,
    val experience: ExperienceLevel = ExperienceLevel.INTERMEDIATE,
    val daysPerWeek: Int = 3,
    val equipmentAccess: GymEquipmentAccess = GymEquipmentAccess.FULL_GYM
)

data class GeneratedNutritionPlan(
    val trainKcal: Int,
    val restKcal: Int,
    val proteinG: Int,
    val fatG: Int,
    val trainCarbsG: Int,
    val restCarbsG: Int,
    val trainSteps: Int,
    val restSteps: Int,
    val trainBaseTdee: Int,
    val restBaseTdee: Int,
    val bmi: Float
)

data class EstimatedBenchmarks(
    val bench1RM: Float,
    val squat1RM: Float,
    val deadlift1RM: Float
)

data class GeneratedExerciseSlot(
    val exerciseId: String,
    val blockLabel: String,
    val sets: Int,
    val repMin: Int,
    val repMax: Int,
    val targetRpe: Float,
    val restSeconds: Int,
    val progressionType: ProgressionType,
    val notes: String = ""
)

data class GeneratedDayDraft(
    val code: String,
    val title: String,
    val exercises: List<GeneratedExerciseSlot>
)

data class GeneratedPlanResult(
    val programName: String,
    val description: String,
    val splitType: SplitType,
    val weeksCount: Int,
    val days: List<GeneratedDayDraft>,
    val nutrition: GeneratedNutritionPlan,
    val benchmarks: EstimatedBenchmarks
)

object PlanGeneratorEngine {

    fun calcNutritionAndBmi(input: PlanGenerationInput): GeneratedNutritionPlan {
        val hMeters = (input.heightCm / 100f).coerceAtLeast(1.0f)
        val bmi = ((input.weightKg / (hMeters * hMeters)) * 10f).roundToInt() / 10f

        val bmr = 10f * input.weightKg + 6.25f * input.heightCm - 5f * input.age +
            if (input.gender == Gender.MALE) 5f else -161f

        val restBase = (bmr * 1.25f).roundToInt()
        val trainBase = restBase + 300

        val restSteps = if (input.goal == TrainingGoal.FAT_LOSS) 9500 else 8000
        val trainSteps = if (input.goal == TrainingGoal.FAT_LOSS) 10500 else 9000

        val restTdee = (restBase + restSteps * 0.045f).roundToInt()
        val trainTdee = (trainBase + trainSteps * 0.045f).roundToInt()

        val factor = when (input.goal) {
            TrainingGoal.FAT_LOSS -> 0.82f
            TrainingGoal.MUSCLE_GAIN -> 1.12f
            TrainingGoal.RECOMPOSITION -> 0.98f
            TrainingGoal.STRENGTH -> 1.08f
            TrainingGoal.TONE_HEALTH -> 1.00f
        }

        val trainKcal = ((trainTdee * factor) / 50f).roundToInt() * 50
        val restKcal = ((restTdee * factor) / 50f).roundToInt() * 50

        val protPerKg = when (input.goal) {
            TrainingGoal.FAT_LOSS, TrainingGoal.RECOMPOSITION -> 2.0f
            TrainingGoal.MUSCLE_GAIN, TrainingGoal.STRENGTH -> 1.8f
            TrainingGoal.TONE_HEALTH -> 1.6f
        }
        val proteinG = (input.weightKg * protPerKg).roundToInt().coerceIn(80, 260)
        val fatG = (input.weightKg * 0.8f).roundToInt().coerceIn(45, 130)

        val trainCarbsG = ((trainKcal - proteinG * 4 - fatG * 9) / 4f).roundToInt().coerceAtLeast(40)
        val restCarbsG = ((restKcal - proteinG * 4 - fatG * 9) / 4f).roundToInt().coerceAtLeast(40)

        return GeneratedNutritionPlan(
            trainKcal = trainKcal,
            restKcal = restKcal,
            proteinG = proteinG,
            fatG = fatG,
            trainCarbsG = trainCarbsG,
            restCarbsG = restCarbsG,
            trainSteps = trainSteps,
            restSteps = restSteps,
            trainBaseTdee = trainBase,
            restBaseTdee = restBase,
            bmi = bmi
        )
    }

    fun estimateSafeBenchmarks(input: PlanGenerationInput): EstimatedBenchmarks {
        val bw = input.weightKg.coerceIn(40f, 150f)
        val round25 = { v: Float -> ((v / 2.5f).roundToInt() * 2.5f).coerceAtLeast(15f) }

        val (benchMult, squatMult, deadMult) = when (input.gender) {
            Gender.MALE -> when (input.experience) {
                ExperienceLevel.BEGINNER -> Triple(0.65f, 0.85f, 1.05f)
                ExperienceLevel.INTERMEDIATE -> Triple(1.00f, 1.30f, 1.60f)
                ExperienceLevel.ADVANCED -> Triple(1.30f, 1.70f, 2.05f)
            }
            Gender.FEMALE -> when (input.experience) {
                ExperienceLevel.BEGINNER -> Triple(0.40f, 0.65f, 0.80f)
                ExperienceLevel.INTERMEDIATE -> Triple(0.65f, 1.00f, 1.25f)
                ExperienceLevel.ADVANCED -> Triple(0.90f, 1.35f, 1.65f)
            }
        }
        return EstimatedBenchmarks(
            bench1RM = round25(bw * benchMult),
            squat1RM = round25(bw * squatMult),
            deadlift1RM = round25(bw * deadMult)
        )
    }

    fun generatePlan(
        input: PlanGenerationInput,
        language: AppLanguage = AppLanguage.RU
    ): GeneratedPlanResult {
        val s = StringsRegistry.get(language)
        val nutrition = calcNutritionAndBmi(input)
        val benchmarks = estimateSafeBenchmarks(input)

        val splitType = when {
            input.daysPerWeek <= 3 -> SplitType.FULL_BODY
            input.daysPerWeek == 4 -> SplitType.UPPER_LOWER
            else -> SplitType.PPL
        }

        val setsBase = when (input.experience) {
            ExperienceLevel.BEGINNER -> 3
            ExperienceLevel.INTERMEDIATE -> 3
            ExperienceLevel.ADVANCED -> 4
        }
        val setsIso = if (input.experience == ExperienceLevel.BEGINNER) 2 else 3

        val (repMinMain, repMaxMain, rpeMain, restMain) = when (input.goal) {
            TrainingGoal.STRENGTH -> listOf(3, 5, 8.0f, 180)
            TrainingGoal.FAT_LOSS -> listOf(8, 10, 7.5f, 120)
            TrainingGoal.MUSCLE_GAIN -> listOf(6, 10, 8.0f, 150)
            TrainingGoal.RECOMPOSITION -> listOf(8, 12, 8.0f, 120)
            TrainingGoal.TONE_HEALTH -> listOf(10, 12, 7.0f, 90)
        }
        val rMinMain = repMinMain as Int
        val rMaxMain = repMaxMain as Int
        val rpeM = rpeMain as Float
        val restM = restMain as Int

        val (rMinAcc, rMaxAcc, rpeAcc) = when (input.goal) {
            TrainingGoal.STRENGTH -> Triple(6, 10, 8.0f)
            TrainingGoal.FAT_LOSS -> Triple(12, 15, 8.5f)
            TrainingGoal.MUSCLE_GAIN -> Triple(10, 14, 8.5f)
            TrainingGoal.RECOMPOSITION -> Triple(10, 14, 8.0f)
            TrainingGoal.TONE_HEALTH -> Triple(12, 15, 7.5f)
        }

        val prog = if (input.goal == TrainingGoal.STRENGTH || input.goal == TrainingGoal.FAT_LOSS) {
            ProgressionType.WAVE_RPE
        } else {
            ProgressionType.DOUBLE_PROGRESSION
        }

        // Equipment-safe exercise mapping
        fun pick(full: String, barDb: String, dbOnly: String, bw: String): String = when (input.equipmentAccess) {
            GymEquipmentAccess.FULL_GYM -> full
            GymEquipmentAccess.BARBELL_DUMBBELL -> barDb
            GymEquipmentAccess.DUMBBELL_ONLY -> dbOnly
            GymEquipmentAccess.BODYWEIGHT_HOME -> bw
        }

        val squatEx = pick("squat", "squat", "goblet", "bulgarian")
        val hingeEx = pick("rdl", "rdl", "db_rdl", "back_ext")
        val benchEx = pick("bench", "bench", "db_bench_flat", "pushups")
        val inclineEx = pick("db_incline", "db_incline", "db_incline", "dips_chest")
        val rowEx = pick("bb_row", "bb_row", "db_row_one_arm", "pullups")
        val vertPullEx = pick("lat_pulldown", "pullups", "db_row_chest_supported", "chinups")
        val cableRowEx = pick("cable_row", "db_row_chest_supported", "db_row_one_arm", "pullups")
        val ohpEx = pick("ohp", "ohp", "db_shoulder_press", "pushups")
        val latRaiseEx = pick("lat_raise", "lat_raise", "lat_raise", "plank")
        val rearDeltEx = pick("face_pull", "rear_delt_fly_db", "rear_delt_fly_db", "side_plank")
        val curlEx = pick("ez_curl", "bb_curl", "hammer", "chinups")
        val triEx = pick("tri_pushdown", "db_skull", "db_skull", "dips_triceps")
        val quadIsoEx = pick("leg_press", "bulgarian", "bulgarian", "lunges")
        val hamIsoEx = pick("leg_curl_lying", "db_rdl", "db_rdl", "back_ext")
        val coreEx = pick("cable_crunch", "incline_crunch", "russian_twist", "hanging_leg_raise")
        val cardioEx = pick("treadmill", "jump_rope", "burpees", "burpees")

        fun slot(
            id: String,
            block: String,
            sets: Int,
            rMin: Int,
            rMax: Int,
            rpe: Float,
            rest: Int,
            note: String = ""
        ) = GeneratedExerciseSlot(id, s.blockLabel(block), sets, rMin, rMax, rpe, rest, prog, note)

        val addCardioFinisher = input.goal == TrainingGoal.FAT_LOSS || input.goal == TrainingGoal.TONE_HEALTH

        val days: List<GeneratedDayDraft> = when (splitType) {
            SplitType.FULL_BODY -> {
                val dayA = GeneratedDayDraft(
                    code = s.dayCodeDisplay("А"),
                    title = s.planGen.fullBodyA,
                    exercises = buildList {
                        add(slot(squatEx, "БАЗА 1", setsBase, rMinMain, rMaxMain, rpeM, restM))
                        add(slot(benchEx, "БАЗА 2", setsBase, rMinMain, rMaxMain, rpeM, restM))
                        add(slot(vertPullEx, "СПИНА", setsBase, rMinAcc, rMaxAcc, rpeAcc, 90))
                        add(slot(latRaiseEx, "ДЕЛЬТЫ", setsIso, rMinAcc, rMaxAcc, rpeAcc, 60))
                        add(slot(curlEx, "РУКИ", setsIso, rMinAcc, rMaxAcc, rpeAcc, 60))
                        if (addCardioFinisher) add(slot(cardioEx, "КАРДИО", 1, 15, 15, 6.0f, 0, s.planGen.cardioNote15MinZone2))
                    }
                )
                val dayB = GeneratedDayDraft(
                    code = s.dayCodeDisplay("Б"),
                    title = s.planGen.fullBodyB,
                    exercises = buildList {
                        add(slot(hingeEx, "БАЗА 1", setsBase, rMinMain, rMaxMain, rpeM, restM))
                        add(slot(inclineEx, "ГРУДЬ", setsBase, rMinAcc, rMaxAcc, rpeAcc, 105))
                        add(slot(rowEx, "СПИНА", setsBase, rMinMain, rMaxMain, rpeM, 120))
                        add(slot(quadIsoEx, "НОГИ", setsIso, rMinAcc, rMaxAcc, rpeAcc, 90))
                        add(slot(triEx, "ТРИЦЕПС", setsIso, rMinAcc, rMaxAcc, rpeAcc, 60))
                        add(slot(coreEx, "КОР", setsIso, 12, 18, 8.0f, 60))
                    }
                )
                val dayC = GeneratedDayDraft(
                    code = s.dayCodeDisplay("В"),
                    title = s.planGen.fullBodyC,
                    exercises = buildList {
                        add(slot(ohpEx, "БАЗА 1", setsBase, rMinMain, rMaxMain, rpeM, restM))
                        add(slot(quadIsoEx, "НОГИ", setsBase, rMinAcc, rMaxAcc, rpeAcc, 105))
                        add(slot(cableRowEx, "СПИНА", setsBase, rMinAcc, rMaxAcc, rpeAcc, 90))
                        add(slot(hamIsoEx, "БИЦЕПС БЕДРА", setsIso, rMinAcc, rMaxAcc, rpeAcc, 75))
                        add(slot(rearDeltEx, "ЗАДНЯЯ ДЕЛЬТА", setsIso, 14, 18, 8.0f, 60))
                        if (addCardioFinisher) add(slot(cardioEx, "КАРДИО", 1, 15, 15, 6.0f, 0, s.planGen.cardioNote15MinZone2))
                    }
                )
                if (input.daysPerWeek <= 2) listOf(dayA, dayB) else listOf(dayA, dayB, dayC)
            }

            SplitType.UPPER_LOWER -> listOf(
                GeneratedDayDraft(
                    code = s.dayCodeDisplay("В1"),
                    title = s.planGen.upperStrength,
                    exercises = listOf(
                        slot(benchEx, "ГРУДЬ", setsBase, rMinMain, rMaxMain, rpeM, restM),
                        slot(rowEx, "СПИНА", setsBase, rMinMain, rMaxMain, rpeM, 120),
                        slot(ohpEx, "ПЛЕЧИ", setsBase, rMinAcc, rMaxAcc, rpeAcc, 105),
                        slot(vertPullEx, "СПИНА", setsIso, rMinAcc, rMaxAcc, rpeAcc, 90),
                        slot(triEx, "ТРИЦЕПС", setsIso, rMinAcc, rMaxAcc, rpeAcc, 60),
                        slot(curlEx, "БИЦЕПС", setsIso, rMinAcc, rMaxAcc, rpeAcc, 60)
                    )
                ),
                GeneratedDayDraft(
                    code = s.dayCodeDisplay("Н1"),
                    title = s.planGen.lowerStrength,
                    exercises = listOf(
                        slot(squatEx, "ПРИСЕД", setsBase, rMinMain, rMaxMain, rpeM, restM),
                        slot(hingeEx, "ЗАДНЯЯ ЦЕПЬ", setsBase, rMinMain, rMaxMain, rpeM, 135),
                        slot(quadIsoEx, "КВАДРИЦЕПС", setsIso, rMinAcc, rMaxAcc, rpeAcc, 90),
                        slot(hamIsoEx, "БИЦЕПС БЕДРА", setsIso, rMinAcc, rMaxAcc, rpeAcc, 75),
                        slot(coreEx, "КОР", setsIso, 12, 18, 8.0f, 60)
                    )
                ),
                GeneratedDayDraft(
                    code = s.dayCodeDisplay("В2"),
                    title = s.planGen.upperVolume,
                    exercises = listOf(
                        slot(inclineEx, "ГРУДЬ", setsBase, rMinAcc, rMaxAcc, rpeAcc, 105),
                        slot(cableRowEx, "СПИНА", setsBase, rMinAcc, rMaxAcc, rpeAcc, 90),
                        slot(latRaiseEx, "СРЕДНЯЯ ДЕЛЬТА", setsBase, 12, 16, 8.5f, 60),
                        slot(rearDeltEx, "ЗАДНЯЯ ДЕЛЬТА", setsIso, 14, 18, 8.5f, 60),
                        slot(curlEx, "БИЦЕПС", setsIso, rMinAcc, rMaxAcc, rpeAcc, 60)
                    )
                ),
                GeneratedDayDraft(
                    code = s.dayCodeDisplay("Н2"),
                    title = s.planGen.lowerVolume,
                    exercises = buildList {
                        add(slot(hingeEx, "ЯГОДИЦЫ", setsBase, rMinAcc, rMaxAcc, rpeAcc, 120))
                        add(slot(quadIsoEx, "НОГИ", setsBase, rMinAcc, rMaxAcc, rpeAcc, 90))
                        add(slot(hamIsoEx, "БИЦЕПС БЕДРА", setsIso, rMinAcc, rMaxAcc, rpeAcc, 75))
                        add(slot(coreEx, "КОР", setsIso, 12, 18, 8.5f, 60))
                        if (addCardioFinisher) add(slot(cardioEx, "КАРДИО", 1, 15, 15, 6.0f, 0))
                    }
                )
            )

            SplitType.PPL -> {
                val push = GeneratedDayDraft(
                    code = "Push",
                    title = s.planGen.pushTitle,
                    exercises = listOf(
                        slot(benchEx, "ГРУДЬ", setsBase, rMinMain, rMaxMain, rpeM, restM),
                        slot(inclineEx, "ВЕРХ ГРУДИ", setsBase, rMinAcc, rMaxAcc, rpeAcc, 105),
                        slot(ohpEx, "ПЛЕЧИ", setsBase, rMinAcc, rMaxAcc, rpeAcc, 90),
                        slot(latRaiseEx, "СРЕДНЯЯ ДЕЛЬТА", setsIso, 12, 16, 8.5f, 60),
                        slot(triEx, "ТРИЦЕПС", setsIso, rMinAcc, rMaxAcc, rpeAcc, 60)
                    )
                )
                val pull = GeneratedDayDraft(
                    code = "Pull",
                    title = s.planGen.pullTitle,
                    exercises = listOf(
                        slot(vertPullEx, "ВЕРТИК. ТЯГА", setsBase, rMinAcc, rMaxAcc, rpeAcc, 105),
                        slot(rowEx, "ГОРИЗ. ТЯГА", setsBase, rMinMain, rMaxMain, rpeM, 120),
                        slot(cableRowEx, "СПИНА", setsIso, rMinAcc, rMaxAcc, rpeAcc, 90),
                        slot(rearDeltEx, "ЗАДНЯЯ ДЕЛЬТА", setsIso, 14, 18, 8.5f, 60),
                        slot(curlEx, "БИЦЕПС", setsIso, rMinAcc, rMaxAcc, rpeAcc, 60)
                    )
                )
                val legs = GeneratedDayDraft(
                    code = "Legs",
                    title = s.planGen.legsTitle,
                    exercises = buildList {
                        add(slot(squatEx, "ПРИСЕД", setsBase, rMinMain, rMaxMain, rpeM, restM))
                        add(slot(hingeEx, "ЗАДНЯЯ ЦЕПЬ", setsBase, rMinAcc, rMaxAcc, rpeAcc, 120))
                        add(slot(quadIsoEx, "КВАДРИЦЕПС", setsIso, rMinAcc, rMaxAcc, rpeAcc, 90))
                        add(slot(hamIsoEx, "БИЦЕПС БЕДРА", setsIso, rMinAcc, rMaxAcc, rpeAcc, 75))
                        add(slot(coreEx, "КОР", setsIso, 12, 18, 8.5f, 60))
                        if (addCardioFinisher) add(slot(cardioEx, "КАРДИО", 1, 15, 15, 6.0f, 0))
                    }
                )
                if (input.daysPerWeek == 5) {
                    listOf(
                        push, pull, legs,
                        push.copy(code = s.planGen.upperAccentCode, title = s.planGen.upperAccentTitle),
                        legs.copy(code = s.planGen.lowerAccentCode, title = s.planGen.lowerAccentTitle)
                    )
                } else {
                    listOf(push, pull, legs)
                }
            }

            SplitType.CUSTOM -> emptyList()
        }

        val (goalTitle, _) = s.enums.trainingGoal(input.goal)
        val (_, expShort) = s.enums.experienceLevel(input.experience)
        val (eqTitle, _) = s.enums.gymEquipmentAccess(input.equipmentAccess)
        val name = s.planGen.programNameFormat(goalTitle, s.enums.splitType(splitType), input.daysPerWeek)
        val desc = s.planGen.programDescFormat(expShort, eqTitle.lowercase(), nutrition.trainKcal)

        return GeneratedPlanResult(
            programName = name,
            description = desc,
            splitType = splitType,
            weeksCount = if (prog == ProgressionType.WAVE_RPE) 3 else 1,
            days = days,
            nutrition = nutrition,
            benchmarks = benchmarks
        )
    }
}
