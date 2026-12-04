package com.example.forge.domain.i18n

import com.example.forge.data.local.entity.ExerciseEntity
import com.example.forge.data.local.entity.GymProfileEntity
import com.example.forge.data.local.entity.ProgramDayEntity
import com.example.forge.data.local.entity.ProgramEntity

/**
 * Translation pack for seeded/built-in exercises, programs, gym profiles, and template metadata.
 *
 * Adding a new language to the catalog:
 * Create a new `ExerciseLanguagePack` mapping exercise IDs to localized names & cues
 * and register it in [extraPacksByLang]. Unmapped entries fall back automatically to English.
 */
data class ExerciseLanguagePack(
    val namesById: Map<String, String> = emptyMap(),
    val tipsById: Map<String, String> = emptyMap()
)

object ExerciseCatalogI18n {

    /** Register future exercise translation packs here (e.g. AppLanguage.DE to GermanExercisePack). */
    private val extraPacksByLang: Map<AppLanguage, ExerciseLanguagePack> = emptyMap()

    fun exerciseName(ex: ExerciseEntity, lang: AppLanguage): String {
        extraPacksByLang[lang]?.namesById?.get(ex.id)?.let { return it }
        return when (lang) {
            AppLanguage.RU -> ex.nameRu.ifBlank { ex.nameEn }
            AppLanguage.EN -> ex.nameEn.ifBlank { ex.nameRu }
        }
    }

    fun exerciseInstructions(ex: ExerciseEntity, lang: AppLanguage): String {
        extraPacksByLang[lang]?.tipsById?.get(ex.id)?.let { return it }
        return when (lang) {
            AppLanguage.RU -> ex.instructionsRu
            AppLanguage.EN -> ex.instructionsEn.ifBlank { tipEnById[ex.id] ?: ex.instructionsRu }
        }
    }

    fun secondaryMuscles(csv: String, lang: AppLanguage): String {
        if (csv.isBlank() || lang == AppLanguage.RU) return csv
        return csv.split(',')
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .joinToString(", ") { token -> secondaryEnMap[token] ?: token }
    }

    fun gymProfileName(profile: GymProfileEntity, lang: AppLanguage): String {
        if (lang == AppLanguage.RU) return profile.name
        return gymProfileEnNames[profile.id] ?: profile.name
    }

    fun programName(program: ProgramEntity, lang: AppLanguage): String {
        if (lang == AppLanguage.RU) return program.name
        return programEnNames[program.id] ?: program.name
    }

    fun programDescription(program: ProgramEntity, lang: AppLanguage): String {
        if (lang == AppLanguage.RU) return program.description
        return programEnDescs[program.id] ?: program.description
    }

    fun programDayTitle(day: ProgramDayEntity, lang: AppLanguage): String {
        if (lang == AppLanguage.RU) return day.title
        return dayTitleEnMap[day.title] ?: day.title
    }

    fun dayCode(rawCode: String, lang: AppLanguage): String {
        if (lang == AppLanguage.RU) return rawCode
        return dayCodeEnMap[rawCode] ?: rawCode
    }

    fun blockLabel(raw: String, lang: AppLanguage): String {
        if (lang == AppLanguage.RU || raw.isBlank()) return raw
        return blockLabelEnMap[raw.uppercase()] ?: raw
    }

    fun templateNote(raw: String, lang: AppLanguage): String {
        if (lang == AppLanguage.RU || raw.isBlank()) return raw
        return templateNoteEnMap[raw] ?: raw
    }

    fun translateProgressionReason(reasonRu: String, stepStr: String): String = when {
        reasonRu == "Расчёт по ПМ и RPE" -> "Calculated from 1RM & RPE"
        reasonRu == "Первая тренировка" -> "First session baseline"
        reasonRu.startsWith("Все подходы ≥") -> "All sets ≥ top reps → +$stepStr kg"
        reasonRu.startsWith("Добрать повторения к ") -> "Build reps toward ${reasonRu.removePrefix("Добрать повторения к ")}"
        reasonRu.startsWith("Линейный шаг") -> "Linear progression +$stepStr kg"
        reasonRu == "Повторить прошлый вес" -> "Repeat previous weight"
        reasonRu == "По волне RPE" -> "Per RPE wave"
        reasonRu == "От расчётного 1RM" -> "From estimated 1RM"
        reasonRu == "Сбавить -5%" -> "Drop -5%"
        reasonRu == "Добавить +2.5%" -> "Add +2.5%"
        reasonRu == "В цели" -> "On target"
        else -> reasonRu
    }

    private val gymProfileEnNames = mapOf(
        "gym_olympic" to "Standard Gym (20 kg Bar)",
        "gym_15kg" to "15 kg Barbell Gym",
        "gym_home" to "Home Gym (Plate Limit)"
    )

    private val programEnNames = mapOf(
        "prog_fullbody_cut" to "Full-Body Cut (3 Weeks · RPE)",
        "prog_fullbody_base" to "Universal Full-Body (3×/wk)",
        "prog_upper_lower" to "Upper / Lower (4×/wk)",
        "prog_ppl" to "Push / Pull / Legs (PPL)",
        "prog_express_45" to "Express 45-Min (Supersets)"
    )

    private val programEnDescs = mapOf(
        "prog_fullbody_cut" to "Classic 3-week A/B/C program with RPE wave progression, supersets, trisets, and finisher cardio.",
        "prog_fullbody_base" to "Balanced full-body routine using double progression (8–12 reps) for lean mass and strength.",
        "prog_upper_lower" to "Classic intermediate-to-advanced 4-day split with 2 strength and 2 hypertrophy sessions.",
        "prog_ppl" to "Popular 3-day split targeting balanced hypertrophy across all major muscle groups.",
        "prog_express_45" to "Short high-density full-body sessions using antagonistic supersets for busy days."
    )

    private val dayCodeEnMap = mapOf(
        "А" to "A",
        "Б" to "B",
        "В" to "C",
        "В1" to "U1",
        "В2" to "U2",
        "Н1" to "L1",
        "Н2" to "L2",
        "Верх" to "Upper",
        "Низ" to "Lower"
    )

    private val dayTitleEnMap = mapOf(
        "Жим + Присед + Спина" to "Bench + Squat + Back",
        "Задняя цепь + Верх" to "Posterior Chain + Upper",
        "Пауза 1 сек + Метаболик" to "1s Pause + Metabolic",
        "Задняя цепь + Объём ног" to "Posterior Chain + Leg Volume",
        "Силовая фиксация" to "Strength Peak",
        "Задняя цепь + Сила" to "Posterior Chain + Strength",
        "Пауза 1 сек + Финал" to "1s Pause + Finale",
        "Full-Body A (Присед + Жим)" to "Full-Body A (Squat + Bench)",
        "Full-Body Б (Тяга + Верх)" to "Full-Body B (Hinge + Upper)",
        "Верх (Сила)" to "Upper (Strength)",
        "Низ (Сила)" to "Lower (Strength)",
        "Верх (Объём)" to "Upper (Hypertrophy)",
        "Низ (Объём)" to "Lower (Hypertrophy)",
        "Толкай (Грудь, Плечи, Трицепс)" to "Push (Chest, Delts, Triceps)",
        "Тяни (Спина, Задняя дельта, Бицепс)" to "Pull (Back, Rear Delts, Biceps)",
        "Ноги и Кор" to "Legs & Core",
        "Суперсеты Антагонисты" to "Antagonist Supersets",
        "Full-Body A · Присед и Жим" to "Full-Body A · Squat & Bench",
        "Full-Body Б · Тяга и Верх" to "Full-Body B · Hinge & Upper",
        "Full-Body В · Плечи и Объём" to "Full-Body C · Shoulders & Volume",
        "Верх (Акцент)" to "Upper (Focus)",
        "Низ (Акцент)" to "Lower (Focus)"
    )

    private val blockLabelEnMap = mapOf(
        "ПОДХОДЫ" to "SETS",
        "БАЗА" to "COMPOUND",
        "БАЗА 1" to "MAIN 1",
        "БАЗА 2" to "MAIN 2",
        "СУПЕРСЕТ 1А" to "SUPERSET 1A",
        "СУПЕРСЕТ 1Б" to "SUPERSET 1B",
        "СУПЕРСЕТ 2А" to "SUPERSET 2A",
        "СУПЕРСЕТ 2Б" to "SUPERSET 2B",
        "СУПЕРСЕТ 3А" to "SUPERSET 3A",
        "СУПЕРСЕТ 3Б" to "SUPERSET 3B",
        "ТРИСЕТ 1" to "TRISET 1",
        "ТРИСЕТ 2" to "TRISET 2",
        "ТРИСЕТ 3" to "TRISET 3",
        "КАРДИО" to "CARDIO",
        "СПИНА" to "BACK",
        "НОГИ" to "LEGS",
        "НОГИ 1" to "LEGS 1",
        "НОГИ 2" to "LEGS 2",
        "ПЛЕЧИ" to "SHOULDERS",
        "БИЦЕПС БЕДРА" to "HAMSTRINGS",
        "КОР" to "CORE",
        "ГРУДЬ" to "CHEST",
        "ВЕРХ ГРУДИ" to "UPPER CHEST",
        "ДЕЛЬТЫ" to "DELTS",
        "СРЕДНЯЯ ДЕЛЬТА" to "SIDE DELTS",
        "ЗАДНЯЯ ДЕЛЬТА" to "REAR DELTS",
        "РУКИ" to "ARMS",
        "ЖИМ" to "PRESS",
        "ТЯГА" to "ROW",
        "ТРИЦЕПС" to "TRICEPS",
        "БИЦЕПС" to "BICEPS",
        "ПРИСЕД" to "SQUAT",
        "ЗАДНЯЯ ЦЕПЬ" to "POSTERIOR",
        "КВАДРИЦЕПС" to "QUADS",
        "ИКРЫ" to "CALVES",
        "ПРЕСС" to "ABS",
        "ЯГОДИЦЫ" to "GLUTES",
        "ВЕРТИК. ТЯГА" to "VERT. PULL",
        "ГОРИЗ. ТЯГА" to "HORIZ. ROW",
        "ВСЁ ТЕЛО" to "FULL BODY"
    )

    private val templateNoteEnMap = mapOf(
        "Отдых 150с" to "Rest 150s",
        "Без паузы к 1Б" to "No rest before 1B",
        "Отдых 75с после пары" to "Rest 75s after pair",
        "Строгая техника" to "Strict form",
        "Канатная рукоять" to "Rope attachment",
        "Свой вес · отдых 60с" to "Bodyweight · rest 60s",
        "15 мин · наклон 10% · 5.0–5.5 км/ч · пульс 125–138" to "15 min · incline 10% · 5.0–5.5 km/h · HR 125–138",
        "15 мин · наклон 10% · 5.0–5.5 км/ч" to "15 min · incline 10% · 5.0–5.5 km/h",
        "Наклон 30° · к 1Б" to "30° incline · go to 1B",
        "На каждую ногу · отдых 90с" to "Per leg · rest 90s",
        "Задняя дельта" to "Rear delts",
        "Нейтральный хват" to "Neutral grip",
        "Отдых 60с после круга" to "Rest 60s after triset",
        "15 мин · наклон 10–12% · 5.2–5.5 км/ч" to "15 min · incline 10–12% · 5.2–5.5 km/h",
        "Пауза 1 сек на груди · отдых 150с" to "1s pause on chest · rest 150s",
        "Пауза 1 сек · отдых 150с" to "1s pause · rest 150s",
        "У груди · к 1Б" to "Goblet hold · go to 1B",
        "Нейтральный хват · к 2Б" to "Neutral grip · go to 2B",
        "На каждую руку" to "Per arm",
        "Прямая рукоять" to "Straight bar attachment",
        "Блин +5 кг · отдых 60с" to "Plate +5 kg · rest 60s",
        "Блин +10 кг · отдых 60с" to "Plate +10 kg · rest 60s",
        "Гиря у груди · отдых 75с" to "Kettlebell at chest · rest 75s",
        "10 шагов/ногу · отдых 90с" to "10 steps/leg · rest 90s",
        "Темп 3 сек вниз · к 1Б" to "3s eccentric tempo · go to 1B",
        "15 мин · зона 2" to "15 min · Zone 2"
    )

    private val secondaryEnMap = mapOf(
        "Трицепс" to "Triceps",
        "Передняя дельта" to "Front Delt",
        "Кор" to "Core",
        "Ноги" to "Legs",
        "Ягодицы" to "Glutes",
        "Предплечья" to "Forearms",
        "Квадрицепс" to "Quads",
        "Бицепс" to "Biceps",
        "Задняя дельта" to "Rear Delt",
        "Трицепс (длинная)" to "Triceps (Long Head)",
        "Бицепс бедра" to "Hamstrings",
        "Трапеция" to "Traps",
        "Задняя цепь" to "Posterior Chain",
        "Спина" to "Back",
        "Поясница" to "Lower Back",
        "Трапеция" to "Traps",
        "Верх спины" to "Upper Back",
        "Брахиалис" to "Brachialis",
        "Грудь" to "Chest",
        "Широчайшие" to "Lats",
        "Плечи" to "Shoulders",
        "Икры" to "Calves",
        "Руки" to "Arms"
    )

    /** English technique cues matching every built-in exercise ID in SeedCatalog. */
    val tipEnById: Map<String, String> = mapOf(
        // CHEST
        "bench" to "Retract and depress shoulder blades, drive feet into floor, lower bar to lower chest under control.",
        "bench_pause" to "Hold a crisp 1-second pause on the chest with zero bounce, then press explosively.",
        "bench_incline" to "Set bench to 30°, lower barbell cleanly toward upper chest.",
        "bench_decline" to "Keep elbows tucked at ~45° from torso.",
        "bench_wide" to "Slightly reduced ROM to emphasize pec stretch and tension.",
        "db_bench_flat" to "Lower dumbbells slightly deeper than a barbell for full pec stretch.",
        "db_incline" to "Keep elbows slightly tucked; avoid clanging dumbbells together at lockout.",
        "db_neutral" to "Shoulder-friendly neutral wrist path.",
        "db_fly" to "Maintain a slight fixed elbow bend; control the stretch without jerking.",
        "db_fly_incline" to "Focus stretch and squeeze across upper pec fibers.",
        "cable_crossover_high" to "Bring handles together in front of lower chest with a peak squeeze.",
        "cable_crossover_low" to "Sweep hands upward toward chin height to target upper chest.",
        "pec_deck" to "Keep upper back and scapulae glued to the pad throughout.",
        "chest_press_machine" to "Adjust seat so handles align with mid-chest.",
        "smith_incline_press" to "Use a smooth 2–3 second controlled eccentric.",
        "dips_chest" to "Lean torso slightly forward and flare elbows gently.",
        "pushups" to "Keep a rigid plank line from head to heels without hip sag.",

        // BACK
        "deadlift" to "Keep bar over mid-foot touching shins, neutral spine, push the floor away with legs.",
        "deadlift_sumo" to "Take a wide stance with toes angled out; track knees over toes.",
        "bb_row" to "Hinge 35–45°, pull barbell toward lower abs while squeezing shoulder blades.",
        "pendlay_row" to "Torso parallel to floor; reset bar to a dead stop on the floor each rep.",
        "tbar_row" to "Focus on scapular retraction without lower-back swing.",
        "seal_row" to "Chest-supported on high bench to eliminate all lower-back momentum.",
        "db_row_one_arm" to "Row elbow back in an arc toward your hip, stretching the lat at the bottom.",
        "db_row_chest_supported" to "Bench set at 30–45°, pull elbows cleanly back.",
        "pullups" to "Pull upper chest toward the bar while depressing shoulders away from ears.",
        "chinups" to "Narrow or shoulder-width underhand grip; hits lower lats and biceps hard.",
        "lat_pulldown" to "Avoid excessive backward lean; drive elbows down and slightly forward.",
        "lat_pulldown_close" to "Let shoulder blades elevate smoothly at the top for full lat stretch.",
        "cable_row" to "Keep chest tall; initiate every rep by pulling shoulder blades back.",
        "cable_pullover" to "Sweep straight arms down to isolate lats without biceps involvement.",
        "machine_row_hammer" to "Can be performed bilaterally or single-arm for deeper stretch.",
        "gravitron_pullup" to "Enter counterweight setting as load.",
        "back_ext" to "Hinge smoothly without hyperextending lumbar spine at the top.",
        "bb_shrugs" to "Pull traps straight up toward ears; hold 1 second at top.",
        "db_shrugs" to "Elevate straight up—avoid rolling shoulders.",
        "rack_pull" to "Start just below or at knee height from safety pins.",

        // LEGS & GLUTES
        "squat" to "Track knees over toes and descend to parallel or below under control.",
        "front_squat" to "Keep elbows high and torso upright to bias quads.",
        "pause_squat" to "Hold a 2-second pause in the hole without losing core tightness.",
        "box_squat" to "Touch the box gently with control—do not plop down.",
        "rdl" to "Push hips straight back with a slight knee bend while bar skims down thighs.",
        "stiff_deadlift" to "Emphasize hip hinge with minimal knee flexion for hamstrings.",
        "db_rdl" to "Keep dumbbells close to the front of your legs throughout.",
        "bulgarian" to "Keep weight centered on the front foot; rear leg is for balance only.",
        "goblet" to "Hold weight tight to chest; track elbows inside knees at the bottom.",
        "lunges" to "Aim for ~90° angles in both knees without caving front knee inward.",
        "walking_lunges" to "Transfer weight smoothly forward without tapping back knee hard.",
        "bb_lunge" to "Stepping backward improves stability and glute recruitment.",
        "leg_press" to "Keep lower back and pelvis planted against pad; do not lock knees aggressively.",
        "hack_squat" to "Lower foot placement biases quads; higher stance emphasizes glutes.",
        "smith_squat" to "Place feet slightly forward of the bar path.",
        "leg_extension" to "Pause 1 second at full peak contraction; lower slowly.",
        "leg_curl_lying" to "Press hips down into pad—avoid lifting pelvis during curls.",
        "leg_curl_seated" to "Allow full hamstring stretch at the top of each rep.",
        "hyper" to "Round upper back slightly to keep tension on glutes and hamstrings.",
        "hip_thrust_bb" to "Rest shoulder blades on bench, shins vertical at top, tuck pelvis at lockout.",
        "hip_thrust_machine" to "Hold 1–2 seconds at peak hip extension.",
        "glute_kickback" to "Avoid arching lower back; isolate movement at the hip joint.",
        "hip_abduction" to "Leaning torso slightly forward increases glute medius activation.",
        "hip_adduction" to "Use full smooth range without bouncing off stops.",
        "calf_raise_standing" to "Pause 1–2 seconds in the full bottom stretch before driving up.",
        "calf_raise_seated" to "Targets the soleus with bent knees.",
        "step_up" to "Drive through the top leg heel; avoid pushing off with the bottom foot.",
        "kb_swing" to "Explosive hip snap; arms act purely as ropes.",

        // SHOULDERS
        "ohp" to "Brace glutes and abs tight; press barbell vertically past the face.",
        "ohp_seated_bb" to "Set upright bench at 80–85° for shoulder comfort.",
        "db_shoulder_press" to "Keep elbows slightly angled forward in the scapular plane.",
        "arnold_press" to "Rotate palms smoothly as you press from chest overhead.",
        "smith_ohp" to "Fixed path ideal for safe high-effort hypertrophy sets.",
        "machine_shoulder_press" to "Lower handles evenly down to chin/ear level.",
        "lat_raise" to "Lead with elbows out and slightly forward; avoid torso swing.",
        "cable_lat_raise" to "Provides constant resistance through the bottom stretch.",
        "machine_lat_raise" to "Keep shoulders depressed away from ears to minimize upper traps.",
        "front_raise_db" to "Raise smoothly to eye level without momentum.",
        "upright_row" to "Use a wider grip to avoid shoulder impingement.",
        "face_pull" to "Pull rope toward forehead while driving elbows out and rotating externally.",
        "rear_delt_fly_db" to "Keep slight elbow bend; sweep arms wide in shoulder plane.",
        "reverse_pec_deck" to "Pull with rear delts rather than slamming shoulder blades together early.",
        "cable_rear_delt" to "Grab opposite cables criss-cross without attachments.",

        // ARMS
        "bb_curl" to "Pin elbows at your sides without swinging your lower back.",
        "ez_curl" to "Semi-supinated angle reduces wrist strain.",
        "db_curl" to "Supinate wrists smoothly as dumbbells rise.",
        "incline_db_curl" to "Maximizes stretch on the long head of the biceps.",
        "hammer" to "Maintain a neutral palms-facing grip throughout.",
        "conc_curl" to "Brace elbow solidly against the inner thigh.",
        "preacher_curl" to "Keep backs of upper arms planted on pad; control the negative.",
        "cable_curl" to "Maintains constant biceps tension at the bottom.",
        "bayesian_curl" to "Step slightly forward facing away from cable for deep biceps stretch.",
        "reverse_curl" to "Strengthens brachioradialis and forearms.",
        "tri_pushdown" to "Lock elbows at your sides and achieve full extension at bottom.",
        "tri_overhead_cable" to "Deep overhead stretch targets the triceps long head.",
        "db_skull" to "Neutral grip; lower dumbbells cleanly beside ears/behind head.",
        "ez_skull" to "Angle upper arms slightly back for continuous triceps tension.",
        "close_grip_bench" to "Shoulder-width grip with elbows tucked along torso.",
        "db_overhead_ext" to "Hold one dumbbell with both hands or perform single-arm.",
        "dips_triceps" to "Stay upright with elbows pointed straight back.",
        "bench_dips" to "Keep back close to bench and avoid excessive depth if shoulders feel tight.",
        "wrist_curl" to "Isolate forearm flexors with controlled wrist range.",

        // CORE
        "incline_crunch" to "Curl ribcage toward pelvis without pulling on your neck.",
        "leg_raise" to "Tilt pelvis upward at top; lower legs slowly without dropping.",
        "hanging_leg_raise" to "Eliminate body swing; raise knees or toes above horizontal.",
        "captains_chair_raise" to "Keep lower back pressed against pad throughout.",
        "cable_crunch" to "Keep hips fixed and flex lumbar/thoracic spine toward knees.",
        "ab_wheel" to "Prevent lower-back sag by locking ribs down and glutes tight.",
        "plank" to "Tuck pelvis posteriorly and brace glutes and abs hard.",
        "russian_twist" to "Rotate through upper torso while eyes follow hands.",
        "pallof_press" to "Resist cable rotation by bracing obliques and glutes.",
        "bicycle_crunch" to "Perform slow controlled rotations on every side.",
        "side_plank" to "Focus on obliques and lateral hip stability.",
        "woodchopper" to "Powerful controlled torso rotation with stable hips.",

        // CARDIO & FULL BODY
        "treadmill" to "Keep heart rate in Zone 2 (120–140 bpm) without holding the handrails.",
        "treadmill_run" to "Steady aerobic pace or structured intervals.",
        "elliptical" to "Low-impact steady-state cardio.",
        "stationary_bike" to "Set seat height for a slight knee bend at bottom pedal stroke.",
        "rowing_machine" to "Drive with legs → hinge torso back → finish arm pull.",
        "stairmaster" to "Place full foot on each step without leaning heavily on rails.",
        "jump_rope" to "Bounce lightly on balls of feet with compact wrist turns.",
        "farmers_walk" to "Keep shoulders packed down and take brisk, controlled steps.",
        "burpees" to "Maintain steady breathing and consistent rhythm.",
        "sled_push" to "Take short powerful strides with strong forward lean."
    )
}
