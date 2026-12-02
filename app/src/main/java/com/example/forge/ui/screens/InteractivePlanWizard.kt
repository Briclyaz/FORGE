package com.example.forge.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.forge.data.local.entity.ExerciseEntity
import com.example.forge.data.preferences.UserPreferences
import com.example.forge.domain.i18n.AppLanguage
import com.example.forge.domain.math.BarbellPlateSolver
import com.example.forge.domain.math.EstimatedBenchmarks
import com.example.forge.domain.math.GeneratedDayDraft
import com.example.forge.domain.math.GeneratedExerciseSlot
import com.example.forge.domain.math.PlanGenerationInput
import com.example.forge.domain.math.PlanGeneratorEngine
import com.example.forge.domain.model.ExperienceLevel
import com.example.forge.domain.model.Gender
import com.example.forge.domain.model.GymEquipmentAccess
import com.example.forge.domain.model.IntensityMetric
import com.example.forge.domain.model.ProgressionType
import com.example.forge.domain.model.TrainingGoal
import com.example.forge.ui.AppViewModel
import com.example.forge.ui.components.ForgeCard
import com.example.forge.ui.components.SegmentedRow
import com.example.forge.ui.theme.ForgeTheme
import kotlin.math.roundToInt

@Composable
fun InteractivePlanWizard(
    vm: AppViewModel,
    prefs: UserPreferences,
    allExercises: List<ExerciseEntity>,
    isFirstLaunch: Boolean,
    onSkipOrClose: () -> Unit,
    onCustomEmptyCreated: () -> Unit,
    modifier: Modifier = Modifier
) {
    val p = ForgeTheme.palette
    val s = ForgeTheme.strings
    val haptics = LocalHapticFeedback.current
    val exById = remember(allExercises) { allExercises.associateBy { it.id } }

    var step by remember { mutableIntStateOf(0) } // 0..3

    // User inputs initialized from prefs
    var userName by remember {
        mutableStateOf(if (prefs.userName == "Атлет" || prefs.userName == "Athlete") "" else prefs.userName)
    }
    var gender by remember { mutableStateOf(prefs.gender) }
    var ageFloat by remember { mutableFloatStateOf(prefs.age.toFloat().coerceIn(14f, 75f)) }
    var heightFloat by remember { mutableFloatStateOf(prefs.heightCm.coerceIn(140f, 215f)) }
    var weightFloat by remember { mutableFloatStateOf(prefs.startWeightKg.coerceIn(40f, 160f)) }

    var goal by remember { mutableStateOf(TrainingGoal.FAT_LOSS) }
    var experience by remember { mutableStateOf(ExperienceLevel.INTERMEDIATE) }
    var daysPerWeek by remember { mutableIntStateOf(3) }
    var equipmentAccess by remember { mutableStateOf(GymEquipmentAccess.FULL_GYM) }
    var barbellWeightKg by remember { mutableFloatStateOf(20f) }
    var metric by remember { mutableStateOf(prefs.intensityMetric) }
    var enableNutrition by remember { mutableStateOf(prefs.enableNutritionTracker) }
    var enableMeasurements by remember { mutableStateOf(prefs.enableBodyMeasurements) }

    val genInput = remember(gender, ageFloat, heightFloat, weightFloat, goal, experience, daysPerWeek, equipmentAccess) {
        PlanGenerationInput(
            gender = gender,
            age = ageFloat.roundToInt(),
            heightCm = heightFloat.roundToInt().toFloat(),
            weightKg = (weightFloat * 2f).roundToInt() / 2f,
            goal = goal,
            experience = experience,
            daysPerWeek = daysPerWeek,
            equipmentAccess = equipmentAccess
        )
    }

    val generatedPlan = remember(genInput, prefs.language) {
        PlanGeneratorEngine.generatePlan(genInput, prefs.language)
    }

    // Editable copy of days & benchmarks for Step 4 customization
    var editableDays by remember(generatedPlan) { mutableStateOf(generatedPlan.days) }
    var customBenchmarks by remember(generatedPlan) { mutableStateOf(generatedPlan.benchmarks) }
    var selectedPreviewDayIdx by remember(editableDays.size) { mutableIntStateOf(0) }

    LaunchedEffect(generatedPlan) {
        editableDays = generatedPlan.days
        customBenchmarks = generatedPlan.benchmarks
        selectedPreviewDayIdx = 0
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Wizard Progress Header + Quick Language Pill
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = s.wizard.stepHeader(step + 1, 4),
                    fontSize = 10.sp,
                    letterSpacing = 0.9.sp,
                    fontWeight = FontWeight.Bold,
                    color = p.accent
                )
                Text(
                    text = when (step) {
                        0 -> s.wizard.stepTitleGoal
                        1 -> s.wizard.stepTitleAnthro
                        2 -> s.wizard.stepTitleGym
                        else -> s.wizard.stepTitlePlan
                    },
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = p.ink
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(p.surfaceElevated)
                        .border(0.8.dp, p.lineStrong, RoundedCornerShape(10.dp))
                        .padding(2.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    AppLanguage.entries.forEach { lang ->
                        val active = prefs.language == lang
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (active) p.accent else androidx.compose.ui.graphics.Color.Transparent)
                                .clickable { vm.setLanguage(lang, showToast = false) }
                                .padding(horizontal = 7.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = lang.shortCode,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (active) p.onAccent else p.ink2
                            )
                        }
                    }
                }
                TextButton(onClick = onSkipOrClose, contentPadding = PaddingValues(horizontal = 8.dp)) {
                    Text(
                        text = if (isFirstLaunch) s.common.skip else s.common.close,
                        color = p.ink3,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        // 4-Segment Progress Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            (0..3).forEach { i ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(if (i <= step) p.accent else p.surfaceElevated)
                        .clickable { if (i < step) step = i }
                )
            }
        }

        AnimatedContent(
            targetState = step,
            label = "wizard_step",
            modifier = Modifier.weight(1f)
        ) { currentStep ->
            when (currentStep) {
                0 -> StepGoalAndLevel(
                    selectedLanguage = prefs.language,
                    onLanguageChange = { vm.setLanguage(it, showToast = false) },
                    goal = goal,
                    onGoalChange = { goal = it },
                    experience = experience,
                    onExperienceChange = { experience = it },
                    onNext = { step = 1 }
                )
                1 -> StepAnthropometry(
                    userName = userName,
                    onNameChange = { userName = it },
                    gender = gender,
                    onGenderChange = { gender = it },
                    ageFloat = ageFloat,
                    onAgeChange = { ageFloat = it },
                    heightFloat = heightFloat,
                    onHeightChange = { heightFloat = it },
                    weightFloat = weightFloat,
                    onWeightChange = { weightFloat = it },
                    nutritionPreview = generatedPlan.nutrition,
                    onBack = { step = 0 },
                    onNext = { step = 2 }
                )
                2 -> StepScheduleAndGym(
                    daysPerWeek = daysPerWeek,
                    onDaysChange = { daysPerWeek = it },
                    equipmentAccess = equipmentAccess,
                    onEquipmentChange = { equipmentAccess = it },
                    barbellWeightKg = barbellWeightKg,
                    onBarbellChange = { barbellWeightKg = it },
                    metric = metric,
                    onMetricChange = { metric = it },
                    enableNutrition = enableNutrition,
                    onNutritionToggle = { enableNutrition = it },
                    enableMeasurements = enableMeasurements,
                    onMeasurementsToggle = { enableMeasurements = it },
                    splitLabel = s.enums.splitType(generatedPlan.splitType),
                    onBack = { step = 1 },
                    onNext = { step = 3 }
                )
                else -> StepPlanPreviewAndEdit(
                    plan = generatedPlan,
                    editableDays = editableDays,
                    onDaysUpdated = { editableDays = it },
                    selectedDayIdx = selectedPreviewDayIdx,
                    onSelectDayIdx = { selectedPreviewDayIdx = it },
                    benchmarks = customBenchmarks,
                    onBenchmarksChange = { customBenchmarks = it },
                    allExercises = allExercises,
                    exById = exById,
                    enableNutrition = enableNutrition,
                    onBack = { step = 2 },
                    onApplyPlan = {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        vm.applyGeneratedPlan(
                            userName = userName,
                            input = genInput,
                            plan = generatedPlan,
                            customDays = editableDays,
                            benchmarks = customBenchmarks,
                            barbellWeightKg = barbellWeightKg,
                            intensityMetric = metric,
                            enableNutrition = enableNutrition,
                            enableMeasurements = enableMeasurements,
                            startEmptyCustom = false
                        )
                    },
                    onBuildFromScratch = {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        vm.applyGeneratedPlan(
                            userName = userName,
                            input = genInput,
                            plan = generatedPlan,
                            customDays = editableDays,
                            benchmarks = customBenchmarks,
                            barbellWeightKg = barbellWeightKg,
                            intensityMetric = metric,
                            enableNutrition = enableNutrition,
                            enableMeasurements = enableMeasurements,
                            startEmptyCustom = true
                        )
                        onCustomEmptyCreated()
                    }
                )
            }
        }
    }
}

@Composable
private fun StepGoalAndLevel(
    selectedLanguage: AppLanguage,
    onLanguageChange: (AppLanguage) -> Unit,
    goal: TrainingGoal,
    onGoalChange: (TrainingGoal) -> Unit,
    experience: ExperienceLevel,
    onExperienceChange: (ExperienceLevel) -> Unit,
    onNext: () -> Unit
) {
    val p = ForgeTheme.palette
    val s = ForgeTheme.strings
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(bottom = 116.dp)
    ) {
        item {
            ForgeCard {
                Text(s.wizard.languageCardTitle, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = p.ink)
                Text(s.wizard.languageCardSubtitle, fontSize = 11.sp, color = p.ink3, modifier = Modifier.padding(top = 2.dp))
                Spacer(Modifier.height(8.dp))
                SegmentedRow(
                    items = AppLanguage.entries.map { it.nativeName },
                    selectedIndex = AppLanguage.entries.indexOf(selectedLanguage).coerceAtLeast(0),
                    onSelect = { idx -> onLanguageChange(AppLanguage.entries[idx]) }
                )
            }
        }

        item {
            Text(s.wizard.primaryGoalLabel, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = p.ink2)
        }
        items(TrainingGoal.entries) { g ->
            val selected = g == goal
            val (goalTitle, goalSub) = s.enums.trainingGoal(g)
            ForgeCard(
                borderColor = if (selected) p.accent else null,
                backgroundColor = if (selected) p.surfaceElevated else p.surface,
                modifier = Modifier.clickable { onGoalChange(g) }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = goalTitle,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (selected) p.accent else p.ink
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(text = goalSub, fontSize = 12.sp, color = p.ink2)
                    }
                    if (selected) {
                        Box(
                            modifier = Modifier
                                .size(26.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(p.accent),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Check, contentDescription = null, tint = p.onAccent, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }

        item {
            Spacer(Modifier.height(4.dp))
            Text(s.wizard.experienceLabel, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = p.ink2)
            Spacer(Modifier.height(6.dp))
            SegmentedRow(
                items = ExperienceLevel.entries.map { s.enums.experienceLevel(it).second },
                selectedIndex = ExperienceLevel.entries.indexOf(experience),
                onSelect = { onExperienceChange(ExperienceLevel.entries[it]) }
            )
            Text(
                text = s.enums.experienceLevel(experience).first,
                fontSize = 11.sp,
                color = p.ink3,
                modifier = Modifier.padding(top = 6.dp)
            )
        }

        item {
            Spacer(Modifier.height(4.dp))
            Button(
                onClick = onNext,
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(15.dp),
                colors = ButtonDefaults.buttonColors(containerColor = p.accent, contentColor = p.onAccent)
            ) {
                Text(s.wizard.nextToAnthro, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.width(6.dp))
                Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
private fun StepAnthropometry(
    userName: String,
    onNameChange: (String) -> Unit,
    gender: Gender,
    onGenderChange: (Gender) -> Unit,
    ageFloat: Float,
    onAgeChange: (Float) -> Unit,
    heightFloat: Float,
    onHeightChange: (Float) -> Unit,
    weightFloat: Float,
    onWeightChange: (Float) -> Unit,
    nutritionPreview: com.example.forge.domain.math.GeneratedNutritionPlan,
    onBack: () -> Unit,
    onNext: () -> Unit
) {
    val p = ForgeTheme.palette
    val s = ForgeTheme.strings
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 116.dp)
    ) {
        item {
            ForgeCard {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Gender.entries.forEach { g ->
                        FilterChipBox(s.enums.gender(g), gender == g) { onGenderChange(g) }
                    }
                }
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = userName,
                    onValueChange = onNameChange,
                    label = { Text(s.wizard.nameFieldLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        item {
            SliderMetricCard(
                label = s.wizard.ageLabel,
                valueText = s.wizard.ageValue(ageFloat.roundToInt()),
                value = ageFloat,
                range = 14f..75f,
                onValueChange = onAgeChange,
                onStep = { d -> onAgeChange((ageFloat + d).coerceIn(14f, 75f)) }
            )
        }

        item {
            SliderMetricCard(
                label = s.wizard.heightLabel,
                valueText = "${heightFloat.roundToInt()} ${s.common.cm}",
                value = heightFloat,
                range = 140f..215f,
                onValueChange = onHeightChange,
                onStep = { d -> onHeightChange((heightFloat + d).coerceIn(140f, 215f)) }
            )
        }

        item {
            val roundedW = (weightFloat * 2f).roundToInt() / 2f
            SliderMetricCard(
                label = s.wizard.bodyWeightLabel,
                valueText = "${BarbellPlateSolver.formatWeightShort(roundedW)} ${s.common.kg}",
                value = weightFloat,
                range = 40f..160f,
                stepDelta = 0.5f,
                onValueChange = onWeightChange,
                onStep = { d -> onWeightChange((weightFloat + d).coerceIn(40f, 160f)) }
            )
        }

        item {
            ForgeCard(borderColor = p.accent.copy(alpha = 0.45f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(s.wizard.bmiLabel, fontSize = 10.sp, color = p.ink3, fontWeight = FontWeight.Bold)
                        Text("${nutritionPreview.bmi}", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = p.ink, style = ForgeTheme.tabular)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(s.wizard.tdeeLabel, fontSize = 10.sp, color = p.ink3, fontWeight = FontWeight.Bold)
                        Text("~${nutritionPreview.trainBaseTdee} ${s.common.kcal}", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = p.accent, style = ForgeTheme.tabular)
                    }
                }
            }
        }

        item {
            WizardNavButtons(onBack = onBack, nextText = s.wizard.nextToGym, onNext = onNext)
        }
    }
}

@Composable
private fun SliderMetricCard(
    label: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    stepDelta: Float = 1f,
    onValueChange: (Float) -> Unit,
    onStep: (Float) -> Unit
) {
    val p = ForgeTheme.palette
    ForgeCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(label, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = p.ink2)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .background(p.surfaceElevated)
                        .border(0.8.dp, p.lineStrong, RoundedCornerShape(9.dp))
                        .clickable { onStep(-stepDelta) },
                    contentAlignment = Alignment.Center
                ) { Text("−", color = p.ink, fontWeight = FontWeight.Bold) }

                Text(valueText, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = p.accent, style = ForgeTheme.tabular)

                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .background(p.surfaceElevated)
                        .border(0.8.dp, p.lineStrong, RoundedCornerShape(9.dp))
                        .clickable { onStep(stepDelta) },
                    contentAlignment = Alignment.Center
                ) { Text("+", color = p.ink, fontWeight = FontWeight.Bold) }
            }
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = p.accent,
                activeTrackColor = p.accent,
                inactiveTrackColor = p.surfaceElevated
            )
        )
    }
}

@Composable
private fun StepScheduleAndGym(
    daysPerWeek: Int,
    onDaysChange: (Int) -> Unit,
    equipmentAccess: GymEquipmentAccess,
    onEquipmentChange: (GymEquipmentAccess) -> Unit,
    barbellWeightKg: Float,
    onBarbellChange: (Float) -> Unit,
    metric: IntensityMetric,
    onMetricChange: (IntensityMetric) -> Unit,
    enableNutrition: Boolean,
    onNutritionToggle: (Boolean) -> Unit,
    enableMeasurements: Boolean,
    onMeasurementsToggle: (Boolean) -> Unit,
    splitLabel: String,
    onBack: () -> Unit,
    onNext: () -> Unit
) {
    val p = ForgeTheme.palette
    val s = ForgeTheme.strings
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 116.dp)
    ) {
        item {
            ForgeCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(s.wizard.workoutsPerWeek, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = p.ink)
                    Text(s.wizard.splitPrefix(splitLabel), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = p.accent)
                }
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(2, 3, 4, 5, 6).forEach { d ->
                        val active = d == daysPerWeek
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(42.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (active) p.accentSoft else p.surfaceElevated)
                                .border(0.9.dp, if (active) p.accent else p.lineStrong, RoundedCornerShape(12.dp))
                                .clickable { onDaysChange(d) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "$d",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (active) p.accent else p.ink,
                                style = ForgeTheme.tabular
                            )
                        }
                    }
                }
            }
        }

        item {
            Text(s.wizard.availableEquipment, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = p.ink2)
        }

        items(GymEquipmentAccess.entries) { eq ->
            val selected = eq == equipmentAccess
            val (eqTitle, eqSub) = s.enums.gymEquipmentAccess(eq)
            ForgeCard(
                borderColor = if (selected) p.accent else null,
                backgroundColor = if (selected) p.surfaceElevated else p.surface,
                modifier = Modifier.clickable { onEquipmentChange(eq) }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(eqTitle, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = if (selected) p.accent else p.ink)
                        Text(eqSub, fontSize = 11.sp, color = p.ink2)
                    }
                    if (selected) {
                        Icon(Icons.Rounded.Check, contentDescription = null, tint = p.accent, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }

        item {
            ForgeCard {
                if (equipmentAccess == GymEquipmentAccess.FULL_GYM || equipmentAccess == GymEquipmentAccess.BARBELL_DUMBBELL) {
                    Text(s.wizard.primaryBarbell, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = p.ink)
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChipBox(s.wizard.bar20Kg, barbellWeightKg == 20f) { onBarbellChange(20f) }
                        FilterChipBox(s.wizard.bar15Kg, barbellWeightKg == 15f) { onBarbellChange(15f) }
                    }
                    Spacer(Modifier.height(10.dp))
                }

                Text(s.wizard.effortScale, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = p.ink)
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IntensityMetric.entries.forEach { m ->
                        FilterChipBox(s.enums.intensityMetric(m), metric == m) { onMetricChange(m) }
                    }
                }

                Spacer(Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(s.wizard.toggleNutrition, fontSize = 13.sp, color = p.ink)
                    Switch(checked = enableNutrition, onCheckedChange = onNutritionToggle, colors = SwitchDefaults.colors(checkedThumbColor = p.onAccent, checkedTrackColor = p.accent))
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(s.wizard.toggleMeasurements, fontSize = 13.sp, color = p.ink)
                    Switch(checked = enableMeasurements, onCheckedChange = onMeasurementsToggle, colors = SwitchDefaults.colors(checkedThumbColor = p.onAccent, checkedTrackColor = p.accent))
                }
            }
        }

        item {
            WizardNavButtons(onBack = onBack, nextText = s.wizard.generatePlanCta, onNext = onNext)
        }
    }
}

@Composable
private fun StepPlanPreviewAndEdit(
    plan: com.example.forge.domain.math.GeneratedPlanResult,
    editableDays: List<GeneratedDayDraft>,
    onDaysUpdated: (List<GeneratedDayDraft>) -> Unit,
    selectedDayIdx: Int,
    onSelectDayIdx: (Int) -> Unit,
    benchmarks: EstimatedBenchmarks,
    onBenchmarksChange: (EstimatedBenchmarks) -> Unit,
    allExercises: List<ExerciseEntity>,
    exById: Map<String, ExerciseEntity>,
    enableNutrition: Boolean,
    onBack: () -> Unit,
    onApplyPlan: () -> Unit,
    onBuildFromScratch: () -> Unit
) {
    val p = ForgeTheme.palette
    val s = ForgeTheme.strings
    val safeDayIdx = selectedDayIdx.coerceIn(0, (editableDays.size - 1).coerceAtLeast(0))
    val currentDay = editableDays.getOrNull(safeDayIdx)

    var showBenchmarks by remember { mutableStateOf(false) }
    var swapSlotIdx by remember { mutableStateOf<Int?>(null) }
    var showAddExerciseModal by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 120.dp)
    ) {
        if (enableNutrition) {
            item {
                ForgeCard(borderColor = p.accent.copy(alpha = 0.5f)) {
                    Text(s.wizard.nutritionPlanHeader, fontSize = 10.sp, letterSpacing = 0.8.sp, color = p.accent, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(s.wizard.trainingDay, fontSize = 11.sp, color = p.ink3)
                            Text("${plan.nutrition.trainKcal} ${s.common.kcal}", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = p.ink, style = ForgeTheme.tabular)
                        }
                        Column {
                            Text(s.wizard.restDay, fontSize = 11.sp, color = p.ink3)
                            Text("${plan.nutrition.restKcal} ${s.common.kcal}", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = p.ink, style = ForgeTheme.tabular)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(s.wizard.macrosHeader, fontSize = 11.sp, color = p.ink3)
                            Text(
                                "${plan.nutrition.proteinG}/${plan.nutrition.fatG}/${plan.nutrition.trainCarbsG}${s.common.g}",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = p.accent,
                                style = ForgeTheme.tabular
                            )
                        }
                    }
                }
            }
        }

        // Optional Benchmarks Adjustment
        item {
            ForgeCard {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showBenchmarks = !showBenchmarks },
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(s.wizard.knownBenchmarksTitle, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = p.ink)
                        Text(
                            s.wizard.knownBenchmarksSummary(
                                BarbellPlateSolver.formatWeightShort(benchmarks.bench1RM),
                                BarbellPlateSolver.formatWeightShort(benchmarks.squat1RM)
                            ),
                            fontSize = 11.sp,
                            color = p.ink3,
                            style = ForgeTheme.tabular
                        )
                    }
                    Icon(
                        imageVector = if (showBenchmarks) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                        contentDescription = null,
                        tint = p.ink2
                    )
                }

                if (showBenchmarks) {
                    Spacer(Modifier.height(10.dp))
                    BenchmarkStepperRow(s.wizard.bench1RmLabel, benchmarks.bench1RM) {
                        onBenchmarksChange(benchmarks.copy(bench1RM = it))
                    }
                    Spacer(Modifier.height(6.dp))
                    BenchmarkStepperRow(s.wizard.squat1RmLabel, benchmarks.squat1RM) {
                        onBenchmarksChange(benchmarks.copy(squat1RM = it))
                    }
                    Spacer(Modifier.height(6.dp))
                    BenchmarkStepperRow(s.wizard.deadlift1RmLabel, benchmarks.deadlift1RM) {
                        onBenchmarksChange(benchmarks.copy(deadlift1RM = it))
                    }
                }
            }
        }

        item {
            Column {
                Text(s.wizard.suggestedProgramHeader, fontSize = 10.sp, letterSpacing = 0.8.sp, color = p.ink3, fontWeight = FontWeight.Bold)
                Text(plan.programName, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = p.ink)
                Text(s.wizard.customizeHint, fontSize = 11.sp, color = p.ink2)
            }
        }

        // Day selector pills
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                itemsIndexed(editableDays) { idx, d ->
                    FilterChipBox("${d.code}: ${d.title.take(18)}", idx == safeDayIdx) {
                        onSelectDayIdx(idx)
                    }
                }
            }
        }

        if (currentDay != null) {
            itemsIndexed(currentDay.exercises) { exIdx, slot ->
                val ex = exById[slot.exerciseId]
                val repStr = if (slot.repMin == slot.repMax) "${slot.repMin}" else "${slot.repMin}–${slot.repMax}"
                ForgeCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(s.blockLabel(slot.blockLabel), fontSize = 10.sp, color = p.accent, fontWeight = FontWeight.Bold)
                            Text(ex?.let { s.exerciseName(it) } ?: slot.exerciseId, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = p.ink)
                            Text(
                                s.wizard.slotSummary(slot.sets, repStr, String.format("%.1f", slot.targetRpe), slot.restSeconds),
                                fontSize = 11.sp,
                                color = p.ink2,
                                style = ForgeTheme.tabular
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(p.surfaceElevated)
                                    .border(0.8.dp, p.lineStrong, RoundedCornerShape(10.dp))
                                    .clickable { swapSlotIdx = exIdx },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.SwapHoriz, contentDescription = s.common.swapContentDesc, tint = p.ink, modifier = Modifier.size(17.dp))
                            }
                            if (currentDay.exercises.size > 1) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(p.surfaceElevated)
                                        .border(0.8.dp, p.lineStrong, RoundedCornerShape(10.dp))
                                        .clickable {
                                            val updatedEx = currentDay.exercises.toMutableList().apply { removeAt(exIdx) }
                                            val updatedDays = editableDays.toMutableList().apply {
                                                set(safeDayIdx, currentDay.copy(exercises = updatedEx))
                                            }
                                            onDaysUpdated(updatedDays)
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = s.common.removeContentDesc, tint = p.danger, modifier = Modifier.size(17.dp))
                                }
                            }
                        }
                    }
                }
            }

            item {
                OutlinedButton(
                    onClick = { showAddExerciseModal = true },
                    modifier = Modifier.fillMaxWidth().height(42.dp),
                    shape = RoundedCornerShape(13.dp),
                    border = BorderStroke(1.dp, p.lineStrong)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, tint = p.accent, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(s.wizard.addExerciseFromDb(allExercises.size), fontSize = 12.sp, color = p.ink, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onBack,
                        modifier = Modifier.weight(0.35f).height(48.dp),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, p.lineStrong)
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = s.common.back, tint = p.ink2, modifier = Modifier.size(18.dp))
                    }
                    Button(
                        onClick = onApplyPlan,
                        modifier = Modifier.weight(0.65f).height(48.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = p.accent, contentColor = p.onAccent)
                    ) {
                        Text(s.wizard.acceptPlanCta, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                }

                TextButton(
                    onClick = onBuildFromScratch,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(s.wizard.buildFromScratchCta, color = p.ink2, fontSize = 12.sp)
                }
            }
        }
    }

    swapSlotIdx?.let { idx ->
        if (currentDay != null) {
            val curEx = exById[currentDay.exercises[idx].exerciseId]
            ExercisePickerModal(
                exercises = allExercises,
                title = s.wizard.swapModalTitle(curEx?.let { s.exerciseName(it) }.orEmpty()),
                initialMuscleFilter = curEx?.primaryMuscle,
                onSelect = { newEx ->
                    val updatedList = currentDay.exercises.toMutableList()
                    updatedList[idx] = updatedList[idx].copy(
                        exerciseId = newEx.id,
                        blockLabel = s.enums.muscleGroup(newEx.primaryMuscle).uppercase()
                    )
                    val updatedDays = editableDays.toMutableList().apply {
                        set(safeDayIdx, currentDay.copy(exercises = updatedList))
                    }
                    onDaysUpdated(updatedDays)
                    swapSlotIdx = null
                },
                onDismiss = { swapSlotIdx = null }
            )
        }
    }

    if (showAddExerciseModal && currentDay != null) {
        ExercisePickerModal(
            exercises = allExercises,
            title = s.wizard.addModalTitle(currentDay.title),
            onSelect = { newEx ->
                val newSlot = GeneratedExerciseSlot(
                    exerciseId = newEx.id,
                    blockLabel = s.enums.muscleGroup(newEx.primaryMuscle).uppercase(),
                    sets = 3,
                    repMin = 8,
                    repMax = 12,
                    targetRpe = 8.0f,
                    restSeconds = 90,
                    progressionType = ProgressionType.DOUBLE_PROGRESSION
                )
                val updatedDays = editableDays.toMutableList().apply {
                    set(safeDayIdx, currentDay.copy(exercises = currentDay.exercises + newSlot))
                }
                onDaysUpdated(updatedDays)
                showAddExerciseModal = false
            },
            onDismiss = { showAddExerciseModal = false }
        )
    }
}

@Composable
private fun BenchmarkStepperRow(
    label: String,
    valueKg: Float,
    onChange: (Float) -> Unit
) {
    val p = ForgeTheme.palette
    val s = ForgeTheme.strings
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, fontSize = 12.sp, color = p.ink2)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(p.surfaceElevated)
                    .border(0.8.dp, p.lineStrong, RoundedCornerShape(9.dp))
                    .clickable { onChange((valueKg - 2.5f).coerceAtLeast(15f)) },
                contentAlignment = Alignment.Center
            ) { Text("−", color = p.ink, fontWeight = FontWeight.Bold) }

            Text(
                text = "${BarbellPlateSolver.formatWeightShort(valueKg)} ${s.common.kg}",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = p.ink,
                style = ForgeTheme.tabular
            )

            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(p.surfaceElevated)
                    .border(0.8.dp, p.lineStrong, RoundedCornerShape(9.dp))
                    .clickable { onChange((valueKg + 2.5f).coerceAtMost(350f)) },
                contentAlignment = Alignment.Center
            ) { Text("+", color = p.ink, fontWeight = FontWeight.Bold) }
        }
    }
}

@Composable
private fun WizardNavButtons(
    onBack: () -> Unit,
    nextText: String,
    onNext: () -> Unit
) {
    val p = ForgeTheme.palette
    val s = ForgeTheme.strings
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        OutlinedButton(
            onClick = onBack,
            modifier = Modifier.weight(0.32f).height(48.dp),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, p.lineStrong)
        ) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = s.common.back, tint = p.ink2, modifier = Modifier.size(18.dp))
        }
        Button(
            onClick = onNext,
            modifier = Modifier.weight(0.68f).height(48.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = p.accent, contentColor = p.onAccent)
        ) {
            Text(nextText, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.width(6.dp))
            Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
        }
    }
}
