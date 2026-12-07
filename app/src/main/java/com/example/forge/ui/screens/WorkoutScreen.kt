package com.example.forge.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AvTimer
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PlayCircleOutline
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.forge.data.local.entity.ExerciseEntity
import com.example.forge.data.local.entity.ProgramDayWithExercises
import com.example.forge.data.local.entity.ProgramWithDays
import com.example.forge.data.local.entity.SessionExerciseWithDetails
import com.example.forge.data.local.entity.SetLogEntity
import com.example.forge.data.local.entity.WorkoutSessionWithDetails
import com.example.forge.data.preferences.UserPreferences
import com.example.forge.domain.math.AutoregulationAction
import com.example.forge.domain.math.BarbellPlateSolver
import com.example.forge.domain.math.ExerciseSimilarityEngine
import com.example.forge.domain.math.HistoricalSetSample
import com.example.forge.domain.math.MuscleRecoveryEngine
import com.example.forge.domain.math.PlateSpec
import com.example.forge.domain.math.ProgressionEngine
import com.example.forge.domain.math.RtsRpeEngine
import com.example.forge.domain.math.WeightUnitConverter
import com.example.forge.domain.model.EquipmentType
import com.example.forge.domain.model.IntensityMetric
import com.example.forge.domain.model.MuscleGroup
import com.example.forge.domain.model.SetType
import com.example.forge.domain.model.WeightMode
import com.example.forge.domain.model.WeightUnit
import com.example.forge.ui.AppViewModel
import com.example.forge.ui.WorkoutFinishSummary
import com.example.forge.ui.components.BarbellVisualizerCard
import com.example.forge.ui.components.ExerciseTechniqueBottomSheet
import com.example.forge.ui.components.ExerciseTimerBottomSheet
import com.example.forge.ui.components.GymKeypadBottomSheet
import com.example.forge.ui.components.MotionSpecs
import com.example.forge.ui.components.ForgeCard
import com.example.forge.ui.components.ReadinessCheckInDialog
import com.example.forge.ui.components.RpePickerBottomSheet
import com.example.forge.ui.components.WarmupSetsList
import com.example.forge.ui.components.pressBounce
import com.example.forge.ui.theme.ForgeTheme
import kotlinx.coroutines.delay

@Composable
fun WorkoutScreen(
    vm: AppViewModel,
    activeSession: WorkoutSessionWithDetails?,
    activeProgram: ProgramWithDays?,
    completedSessions: List<WorkoutSessionWithDetails>,
    allExercises: List<ExerciseEntity>,
    previousSetsCache: Map<String, List<SetLogEntity>>,
    prefs: UserPreferences,
    finishSummary: WorkoutFinishSummary?,
    showWizard: Boolean,
    onOpenProgramsTab: () -> Unit,
    modifier: Modifier = Modifier
) {
    val p = ForgeTheme.palette
    val s = ForgeTheme.strings
    val context = LocalContext.current

    val unit = prefs.weightUnit
    val unitLabel = s.weightUnitShort(unit)

    if (finishSummary != null) {
        AlertDialog(
            onDismissRequest = { vm.dismissFinishSummary() },
            containerColor = p.surface,
            titleContentColor = p.ink,
            textContentColor = p.ink2,
            title = { Text(s.workout.finishTitle, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(finishSummary.title, color = p.ink, fontWeight = FontWeight.SemiBold)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        SummaryStat(s.workout.statTime, "${finishSummary.durationMinutes} ${s.common.minShort}")
                        SummaryStat(s.workout.statSets, "${finishSummary.completedSets}")
                        SummaryStat(
                            s.workout.statTonnage,
                            "${WeightUnitConverter.formatTonnage(finishSummary.totalTonnageKg, unit)} $unitLabel"
                        )
                    }
                    if (finishSummary.newPrCount > 0) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(p.accentSoft)
                                .padding(10.dp)
                        ) {
                            Text(
                                text = s.workout.newPrsBanner(finishSummary.newPrCount),
                                color = p.accent,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                    }
                    OutlinedButton(
                        onClick = {
                            vm.shareWorkoutCard(context, finishSummary.sessionId, finishSummary.newPrCount)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(40.dp),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, p.accent.copy(alpha = 0.55f))
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Share,
                            contentDescription = null,
                            tint = p.accent,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = s.analytics.shareWorkoutCardBtn,
                            color = p.accent,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { vm.dismissFinishSummary() },
                    colors = ButtonDefaults.buttonColors(containerColor = p.accent, contentColor = p.onAccent)
                ) {
                    Text(s.workout.greatCta, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    if (activeSession == null) {
        if (showWizard) {
            InteractivePlanWizard(
                vm = vm,
                prefs = prefs,
                allExercises = allExercises,
                isFirstLaunch = !prefs.onboardingCompleted,
                onSkipOrClose = {
                    if (!prefs.onboardingCompleted) vm.skipInitialWizard() else vm.closePlanWizard()
                },
                onCustomEmptyCreated = onOpenProgramsTab,
                modifier = modifier
            )
        } else {
            PreWorkoutDashboard(
                activeProgram = activeProgram,
                completedSessions = completedSessions,
                prefs = prefs,
                onStartDay = { day, isDeload, readiness, weightMult, rpeDelta ->
                    vm.startDayWorkout(day, isDeload, readiness, weightMult, rpeDelta)
                },
                onStartEmpty = { isDeload, readiness ->
                    vm.startEmptyWorkout(isDeload, readiness)
                },
                onUpdateDeloadWeeks = { progId, weeks ->
                    vm.updateProgramDeloadEveryWeeks(progId, weeks)
                },
                onOpenWizard = { vm.openPlanWizard() },
                onOpenPrograms = onOpenProgramsTab,
                modifier = modifier
            )
        }
    } else {
        ActiveWorkoutView(
            vm = vm,
            session = activeSession,
            allExercises = allExercises,
            previousSetsCache = previousSetsCache,
            prefs = prefs,
            modifier = modifier
        )
    }
}

@Composable
private fun SummaryStat(label: String, value: String) {
    val p = ForgeTheme.palette
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, fontSize = 11.sp, color = p.ink3)
        Text(value, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = p.ink, style = ForgeTheme.tabular)
    }
}

private sealed interface PendingWorkoutStart {
    data class ProgramDay(val day: ProgramDayWithExercises, val isDeload: Boolean) : PendingWorkoutStart
    data class Empty(val isDeload: Boolean) : PendingWorkoutStart
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PreWorkoutDashboard(
    activeProgram: ProgramWithDays?,
    completedSessions: List<WorkoutSessionWithDetails>,
    prefs: UserPreferences,
    onStartDay: (ProgramDayWithExercises, Boolean, Int?, Float, Float) -> Unit,
    onStartEmpty: (Boolean, Int?) -> Unit,
    onUpdateDeloadWeeks: (String, Int) -> Unit,
    onOpenWizard: () -> Unit,
    onOpenPrograms: () -> Unit,
    modifier: Modifier = Modifier
) {
    val p = ForgeTheme.palette
    val s = ForgeTheme.strings
    val c = s.coaching
    val unit = prefs.weightUnit
    val unitLabel = s.weightUnitShort(unit)

    val mesocycle = remember(activeProgram, completedSessions) {
        MuscleRecoveryEngine.analyzeMesocycle(activeProgram, completedSessions)
    }
    var selectedWeek by remember(activeProgram?.program?.id, mesocycle.currentWeek) {
        mutableIntStateOf(mesocycle.currentWeek)
    }
    var deloadMode by remember(activeProgram?.program?.id, mesocycle.deloadRecommended) {
        mutableStateOf(mesocycle.deloadRecommended)
    }
    var pendingStart by remember { mutableStateOf<PendingWorkoutStart?>(null) }

    fun triggerDayStart(day: ProgramDayWithExercises) {
        if (prefs.enableReadinessCheckIn) {
            pendingStart = PendingWorkoutStart.ProgramDay(day, deloadMode)
        } else {
            onStartDay(day, deloadMode, null, 1.0f, 0f)
        }
    }

    fun triggerEmptyStart() {
        if (prefs.enableReadinessCheckIn) {
            pendingStart = PendingWorkoutStart.Empty(deloadMode)
        } else {
            onStartEmpty(deloadMode, null)
        }
    }

    val now = System.currentTimeMillis()
    val sevenDaysAgo = now - 7L * 24 * 3600 * 1000L
    val weekSessions = remember(completedSessions) {
        completedSessions.filter { it.session.startedAt >= sevenDaysAgo }
    }
    val weekTonnage = remember(weekSessions) {
        weekSessions.sumOf { s ->
            s.exercises.sumOf { ex ->
                val mult = ex.exercise.unilateralMultiplier
                ex.sets.sumOf { st ->
                    if (st.isCompleted && ex.exercise.weightMode != WeightMode.CARDIO && st.setType != SetType.WARMUP)
                        (st.weightKg * st.reps * mult).toDouble() else 0.0
                }
            }
        }.toInt()
    }

    val suggestedHeroDay = mesocycle.nextSuggestedDay

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 116.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Hero Card: Next Recommended Workout + Mesocycle + Deload
        if (suggestedHeroDay != null) {
            item {
                val heroMuscles = suggestedHeroDay.exercises
                    .map { s.enums.muscleGroup(it.exercise.primaryMuscle) }
                    .distinct()
                    .take(4)
                val totalSets = suggestedHeroDay.exercises.sumOf { it.template.targetSets }
                val cycleProgress = if (mesocycle.totalDaysInCycle > 0) {
                    (mesocycle.completedDayIdsInCycle.size.toFloat() / mesocycle.totalDaysInCycle.toFloat()).coerceIn(0f, 1f)
                } else 0f

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    color = p.surface,
                    border = BorderStroke(
                        1.dp,
                        Brush.verticalGradient(
                            listOf(
                                (if (deloadMode) p.warning else p.accent).copy(alpha = 0.7f),
                                p.line
                            )
                        )
                    )
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(
                                        (if (deloadMode) p.warning else p.accent).copy(alpha = 0.16f),
                                        Color.Transparent
                                    ),
                                    radius = 520f
                                )
                            )
                            .padding(18.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = s.workout.todayInGymHeader(
                                            suggestedHeroDay.day.weekNumber,
                                            s.dayCodeDisplay(suggestedHeroDay.day.code)
                                        ),
                                        fontSize = 10.sp,
                                        letterSpacing = 0.9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (deloadMode) p.warning else p.accent
                                    )
                                    if (deloadMode) {
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(p.warning.copy(alpha = 0.2f))
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text(c.deloadBadge, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = p.warning)
                                        }
                                    }
                                }
                                Text(
                                    text = s.workout.exercisesSetsCount(suggestedHeroDay.exercises.size, totalSets),
                                    fontSize = 11.sp,
                                    color = p.ink2,
                                    style = ForgeTheme.tabular
                                )
                            }

                            Text(
                                text = s.programDayTitle(suggestedHeroDay.day),
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = p.ink
                            )

                            // Mesocycle progress bar
                            if (mesocycle.totalDaysInCycle > 0) {
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = c.mesocycleProgressLine(
                                            mesocycle.currentWeek,
                                            mesocycle.totalWeeks,
                                            mesocycle.completedDayIdsInCycle.size,
                                            mesocycle.totalDaysInCycle
                                        ),
                                        fontSize = 11.sp,
                                        color = p.ink3,
                                        style = ForgeTheme.tabular
                                    )
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(4.dp)
                                            .clip(RoundedCornerShape(2.dp))
                                            .background(p.surfaceElevated)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth(cycleProgress.coerceAtLeast(0.03f))
                                                .height(4.dp)
                                                .clip(RoundedCornerShape(2.dp))
                                                .background(if (deloadMode) p.warning else p.accent)
                                        )
                                    }
                                }
                            }

                            if (mesocycle.deloadRecommended) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(p.warning.copy(alpha = 0.14f))
                                        .border(0.8.dp, p.warning.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                                        .padding(horizontal = 10.dp, vertical = 7.dp)
                                ) {
                                    Text(
                                        text = c.deloadRecommendedBanner,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = p.warning
                                    )
                                }
                            }

                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                heroMuscles.forEach { m ->
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(9.dp))
                                            .background(p.surfaceElevated)
                                            .border(0.6.dp, p.lineStrong, RoundedCornerShape(9.dp))
                                            .padding(horizontal = 9.dp, vertical = 4.dp)
                                    ) {
                                        Text(m, fontSize = 11.sp, color = p.ink2, fontWeight = FontWeight.Medium)
                                    }
                                }
                            }

                            // Deload toggle row
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (deloadMode) p.warning.copy(alpha = 0.14f) else p.surfaceElevated)
                                    .border(0.8.dp, if (deloadMode) p.warning else p.lineStrong, RoundedCornerShape(12.dp))
                                    .clickable { deloadMode = !deloadMode }
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = c.deloadToggleLabel,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (deloadMode) p.warning else p.ink
                                    )
                                    Text(c.deloadToggleHint, fontSize = 10.sp, color = p.ink3)
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (deloadMode) p.warning else p.surface)
                                        .border(0.8.dp, if (deloadMode) p.warning else p.lineStrong, RoundedCornerShape(8.dp))
                                        .padding(horizontal = 9.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = if (deloadMode) s.common.yes else s.common.no,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (deloadMode) p.onAccent else p.ink3
                                    )
                                }
                            }

                            Button(
                                onClick = { triggerDayStart(suggestedHeroDay) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp),
                                shape = RoundedCornerShape(15.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (deloadMode) p.warning else p.accent,
                                    contentColor = p.onAccent
                                )
                            ) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(20.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(s.workout.startWorkoutCta, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // Compact Metrics + Quick Free Workout Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ForgeCard(modifier = Modifier.weight(1f)) {
                    Text(s.workout.last7DaysHeader, fontSize = 10.sp, letterSpacing = 0.8.sp, color = p.ink3, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(4.dp))
                    Text(s.workout.workoutsCount(weekSessions.size), fontSize = 18.sp, fontWeight = FontWeight.Bold, color = p.ink, style = ForgeTheme.tabular)
                    Text(
                        text = "${WeightUnitConverter.formatTonnage(weekTonnage, unit)} $unitLabel",
                        fontSize = 12.sp,
                        color = p.accent,
                        fontWeight = FontWeight.SemiBold,
                        style = ForgeTheme.tabular
                    )
                }

                ForgeCard(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { triggerEmptyStart() }
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Rounded.Bolt, contentDescription = null, tint = p.accent, modifier = Modifier.size(14.dp))
                        Text(s.workout.freeWorkoutHeader, fontSize = 10.sp, letterSpacing = 0.8.sp, color = p.accent, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(s.workout.emptyStartTitle, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = p.ink)
                    Text(s.workout.emptyStartSub, fontSize = 12.sp, color = p.ink2)
                }
            }
        }

        if (activeProgram != null) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(s.workout.programHeader, fontSize = 10.sp, letterSpacing = 0.8.sp, color = p.ink3, fontWeight = FontWeight.Bold)
                            Text(s.programName(activeProgram.program), fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = p.ink)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(p.accentSoft)
                                    .border(0.8.dp, p.accent.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                                    .clickable { onOpenWizard() }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(s.workout.planWizardBtn, color = p.accent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                            TextButton(onClick = onOpenPrograms, contentPadding = PaddingValues(horizontal = 6.dp)) {
                                Text(s.workout.switchProgramBtn, color = p.ink2, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }

                    // Auto-Deload schedule selector chips
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        item {
                            Text(c.deloadScheduleLabel, fontSize = 10.sp, color = p.ink3, modifier = Modifier.padding(end = 2.dp))
                        }
                        items(listOf(0, 4, 5, 6)) { wks ->
                            val label = if (wks == 0) c.deloadScheduleManual else c.deloadScheduleEveryNWeeks(wks)
                            FilterChipBox(label, activeProgram.program.deloadEveryWeeks == wks) {
                                onUpdateDeloadWeeks(activeProgram.program.id, wks)
                            }
                        }
                    }
                }
            }

            if (activeProgram.program.weeksCount > 1) {
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items((1..activeProgram.program.weeksCount).toList()) { week ->
                            val selected = week == selectedWeek
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (selected) p.accentSoft else p.surface)
                                    .border(1.dp, if (selected) p.accent else p.line, RoundedCornerShape(12.dp))
                                    .clickable { selectedWeek = week }
                                    .padding(horizontal = 14.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = s.workout.weekTab(week),
                                    fontSize = 12.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (selected) p.accent else p.ink3
                                )
                            }
                        }
                    }
                }
            }

            val weekDays = activeProgram.days
                .filter { it.day.weekNumber == selectedWeek }
                .sortedBy { it.day.dayOrder }

            items(weekDays, key = { it.day.id }) { dayItem ->
                val isDoneInCycle = dayItem.day.id in mesocycle.completedDayIdsInCycle
                ForgeCard(borderColor = if (isDoneInCycle) p.success.copy(alpha = 0.45f) else null) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = s.workout.dayPrefix(s.dayCodeDisplay(dayItem.day.code)),
                                    fontSize = 10.sp,
                                    letterSpacing = 0.8.sp,
                                    color = p.accent,
                                    fontWeight = FontWeight.Bold
                                )
                                if (isDoneInCycle) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(p.success.copy(alpha = 0.16f))
                                            .padding(horizontal = 6.dp, vertical = 1.dp)
                                    ) {
                                        Text("✓ ${c.dayCompletedBadge}", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = p.success)
                                    }
                                }
                            }
                            Text(
                                text = s.programDayTitle(dayItem.day),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = p.ink
                            )
                        }
                        Button(
                            onClick = { triggerDayStart(dayItem) },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = p.surfaceElevated, contentColor = p.ink),
                            border = BorderStroke(1.dp, p.lineStrong),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Text(s.workout.startDayBtn, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }

                    Spacer(Modifier.height(8.dp))
                    val sortedEx = dayItem.exercises.sortedBy { it.template.orderIndex }
                    sortedEx.take(4).forEach { ex ->
                        val repStr = if (ex.template.repMin == ex.template.repMax) "${ex.template.repMin}" else "${ex.template.repMin}-${ex.template.repMax}"
                        Text(
                            text = "• ${s.exerciseName(ex.exercise)} (${ex.template.targetSets}×$repStr)",
                            fontSize = 12.sp,
                            color = p.ink2,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (sortedEx.size > 4) {
                        Text(
                            text = s.workout.moreExercises(sortedEx.size - 4),
                            fontSize = 11.sp,
                            color = p.ink3,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                }
            }
        }
    }

    pendingStart?.let { pending ->
        val initDeload = when (pending) {
            is PendingWorkoutStart.ProgramDay -> pending.isDeload
            is PendingWorkoutStart.Empty -> pending.isDeload
        }
        ReadinessCheckInDialog(
            initialDeload = initDeload,
            onConfirm = { choice ->
                when (pending) {
                    is PendingWorkoutStart.ProgramDay -> onStartDay(
                        pending.day,
                        choice.isDeload,
                        choice.readinessScore,
                        choice.weightMultiplier,
                        choice.rpeDelta
                    )
                    is PendingWorkoutStart.Empty -> onStartEmpty(choice.isDeload, choice.readinessScore)
                }
                pendingStart = null
            },
            onDismiss = { pendingStart = null }
        )
    }
}

private data class KeypadTarget(
    val sessionExercise: SessionExerciseWithDetails,
    val setLog: SetLogEntity,
    val isWeight: Boolean,
    val stepKg: Float
)

@Composable
private fun ActiveWorkoutView(
    vm: AppViewModel,
    session: WorkoutSessionWithDetails,
    allExercises: List<ExerciseEntity>,
    previousSetsCache: Map<String, List<SetLogEntity>>,
    prefs: UserPreferences,
    modifier: Modifier = Modifier
) {
    val p = ForgeTheme.palette
    val s = ForgeTheme.strings
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current

    var showAddExercisePicker by remember { mutableStateOf(false) }
    var swapTarget by remember { mutableStateOf<SessionExerciseWithDetails?>(null) }
    var barbellSheetData by remember { mutableStateOf<Pair<Float, ExerciseEntity>?>(null) }
    var rpeSheetTarget by remember { mutableStateOf<Triple<SessionExerciseWithDetails, SetLogEntity, Boolean>?>(null) }
    var keypadTarget by remember { mutableStateOf<KeypadTarget?>(null) }
    var showDiscardConfirm by remember { mutableStateOf(false) }
    var techniqueExercise by remember { mutableStateOf<ExerciseEntity?>(null) }
    var showSessionNotesDialog by remember { mutableStateOf(false) }
    var notesTarget by remember { mutableStateOf<SessionExerciseWithDetails?>(null) }
    var showExerciseTimerSheet by remember { mutableStateOf(false) }

    val sortedExercises = remember(session) {
        session.exercises.sortedBy { it.sessionExercise.orderIndex }
    }

    val totalSets = sortedExercises.sumOf { it.sets.size }
    val doneSets = sortedExercises.sumOf { ex -> ex.sets.count { it.isCompleted } }
    val totalTonnage = sortedExercises.sumOf { ex ->
        val mult = ex.exercise.unilateralMultiplier
        ex.sets.sumOf { s ->
            if (s.isCompleted && ex.exercise.weightMode != WeightMode.CARDIO && s.setType != SetType.WARMUP) {
                (s.weightKg * s.reps * mult).toDouble()
            } else 0.0
        }
    }.toInt()

    val showRir = prefs.intensityMetric == IntensityMetric.RIR
    val weightUnit = prefs.weightUnit
    val unitLabel = s.weightUnitShort(weightUnit)

    Column(modifier = modifier.fillMaxSize()) {
        ActiveSessionTelemetryBar(
            sessionId = session.session.id,
            startedAt = session.session.startedAt,
            title = session.session.title,
            doneSets = doneSets,
            totalSets = totalSets,
            totalTonnageKg = totalTonnage,
            weightUnit = weightUnit,
            isDeload = session.session.isDeload,
            readinessScore = session.session.readinessScore,
            hasNotes = session.session.notes.isNotBlank(),
            onOpenExerciseTimer = { showExerciseTimerSheet = true },
            onOpenNotes = { showSessionNotesDialog = true },
            onDiscard = { showDiscardConfirm = true },
            onFinish = { vm.finishActiveWorkout() }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 120.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            itemsIndexed(sortedExercises, key = { _, it -> it.sessionExercise.id }) { idx, exItem ->
                val prevSets = previousSetsCache[exItem.exercise.id].orEmpty()
                val step = vm.resolveStep(exItem.exercise)
                val barKg = vm.resolveBarbellWeight(exItem.exercise)
                val plates = vm.parseActivePlates()
                val eff1rm = vm.getEffective1RM(exItem.exercise)

                ActiveExerciseCard(
                    item = exItem,
                    previousSets = prevSets,
                    stepKg = step,
                    barbellWeightKg = barKg,
                    availablePlates = plates,
                    derivedOneRepMax = eff1rm,
                    showRir = showRir,
                    weightUnit = weightUnit,
                    canMoveUp = idx > 0,
                    canMoveDown = idx < sortedExercises.lastIndex,
                    onMoveUp = { vm.moveSessionExercise(idx, -1) },
                    onMoveDown = { vm.moveSessionExercise(idx, 1) },
                    onUpdateSet = { updated, justDone ->
                        if (justDone && prefs.hapticsEnabled) {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        }
                        vm.updateSet(context, exItem.sessionExercise, exItem.exercise, updated, justDone)
                    },
                    onOpenWeightKeypad = { setLog ->
                        keypadTarget = KeypadTarget(exItem, setLog, isWeight = true, stepKg = step)
                    },
                    onOpenRepsKeypad = { setLog ->
                        keypadTarget = KeypadTarget(exItem, setLog, isWeight = false, stepKg = 1f)
                    },
                    onOpenRpePicker = { setLog ->
                        rpeSheetTarget = Triple(exItem, setLog, showRir)
                    },
                    onAddSet = {
                        val sorted = exItem.sets.sortedBy { it.setIndex }
                        vm.addSet(exItem.sessionExercise.id, sorted.lastOrNull(), sorted.size)
                    },
                    onAddWarmup = { vm.addWarmupSets(exItem) },
                    onOpenNotes = { notesTarget = exItem },
                    onSwapExercise = { swapTarget = exItem },
                    onDeleteExercise = { vm.deleteSessionExercise(exItem.sessionExercise.id) },
                    onOpenBarbellModal = { w -> barbellSheetData = w to exItem.exercise },
                    onShowTechnique = { techniqueExercise = exItem.exercise }
                )
            }

            item {
                OutlinedButton(
                    onClick = { showAddExercisePicker = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, p.lineStrong)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, tint = p.accent)
                    Spacer(Modifier.width(6.dp))
                    Text(s.workout.addExerciseBtn, color = p.ink, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }

    keypadTarget?.let { target ->
        val setLog = target.setLog
        val exTitle = s.exerciseName(target.sessionExercise.exercise)
        GymKeypadBottomSheet(
            title = if (target.isWeight) s.workout.keypadWeightTitle(exTitle) else s.workout.keypadRepsTitle(exTitle),
            initialValue = if (target.isWeight) WeightUnitConverter.toDisplay(setLog.weightKg, weightUnit) else setLog.reps.toFloat(),
            isDecimal = target.isWeight,
            unitSuffix = if (target.isWeight) unitLabel else s.common.repsShort,
            stepDelta = if (target.isWeight) WeightUnitConverter.displayStep(target.stepKg, weightUnit) else 1f,
            onConfirm = { newVal ->
                val updated = if (target.isWeight) {
                    setLog.copy(weightKg = WeightUnitConverter.fromDisplay(newVal, weightUnit))
                } else {
                    setLog.copy(reps = newVal.toInt().coerceAtLeast(0))
                }
                vm.updateSet(
                    context,
                    target.sessionExercise.sessionExercise,
                    target.sessionExercise.exercise,
                    updated,
                    justCompleted = false
                )
            },
            onDismiss = { keypadTarget = null }
        )
    }

    if (showAddExercisePicker) {
        ExercisePickerModal(
            exercises = allExercises,
            title = s.workout.addToWorkoutTitle,
            onSelect = {
                vm.addExerciseToActiveSession(it)
                showAddExercisePicker = false
            },
            onDismiss = { showAddExercisePicker = false }
        )
    }

    swapTarget?.let { target ->
        ExercisePickerModal(
            exercises = allExercises,
            title = s.workout.swapExerciseTitle(s.exerciseName(target.exercise)),
            initialMuscleFilter = target.exercise.primaryMuscle,
            swapSource = target.exercise,
            onSelect = { newEx ->
                vm.swapExerciseInActiveSession(target.sessionExercise, newEx)
                swapTarget = null
            },
            onDismiss = { swapTarget = null }
        )
    }

    rpeSheetTarget?.let { (exItem, setLog, useRir) ->
        RpePickerBottomSheet(
            currentRpe = setLog.rpe,
            showRir = useRir,
            onSelect = { newRpe ->
                vm.updateSet(
                    context,
                    exItem.sessionExercise,
                    exItem.exercise,
                    setLog.copy(rpe = newRpe),
                    justCompleted = false
                )
            },
            onDismiss = { rpeSheetTarget = null }
        )
    }

    barbellSheetData?.let { (workWeight, ex) ->
        val barKg = vm.resolveBarbellWeight(ex)
        val stepKg = vm.resolveStep(ex)
        val plates = vm.parseActivePlates()
        InlineBarbellBottomSheet(
            initialWeightKg = workWeight.coerceAtLeast(barKg),
            barbellWeightKg = barKg,
            stepKg = stepKg,
            availablePlates = plates,
            exerciseName = s.exerciseName(ex),
            weightUnit = weightUnit,
            onDismiss = { barbellSheetData = null }
        )
    }

    if (showExerciseTimerSheet) {
        ExerciseTimerBottomSheet(onDismiss = { showExerciseTimerSheet = false })
    }

    techniqueExercise?.let { ex ->
        ExerciseTechniqueBottomSheet(
            exercise = ex,
            onDismiss = { techniqueExercise = null }
        )
    }

    if (showSessionNotesDialog) {
        var noteInput by remember(session.session.id, session.session.notes) { mutableStateOf(session.session.notes) }
        AlertDialog(
            onDismissRequest = { showSessionNotesDialog = false },
            containerColor = p.surface,
            title = { Text(s.workout.sessionNotesTitle, color = p.ink, fontWeight = FontWeight.SemiBold) },
            text = {
                OutlinedTextField(
                    value = noteInput,
                    onValueChange = { noteInput = it },
                    placeholder = { Text(s.workout.sessionNotesHint, fontSize = 12.sp, color = p.ink3) },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3,
                    maxLines = 6
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        vm.updateSessionNotes(session.session.id, noteInput, showToast = true)
                        showSessionNotesDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = p.accent, contentColor = p.onAccent)
                ) { Text(s.common.save) }
            },
            dismissButton = {
                TextButton(onClick = { showSessionNotesDialog = false }) { Text(s.common.cancel, color = p.ink2) }
            }
        )
    }

    notesTarget?.let { target ->
        var personalInput by remember(target.exercise.id, target.exercise.personalNotes) {
            mutableStateOf(target.exercise.personalNotes)
        }
        var sessionExInput by remember(target.sessionExercise.id, target.sessionExercise.notes) {
            mutableStateOf(target.sessionExercise.notes)
        }
        AlertDialog(
            onDismissRequest = { notesTarget = null },
            containerColor = p.surface,
            title = {
                Column {
                    Text(s.workout.exerciseNotesDialogTitle, color = p.ink, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                    Text(s.exerciseName(target.exercise), color = p.accent, fontSize = 12.sp)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = personalInput,
                        onValueChange = { personalInput = it },
                        label = { Text(s.workout.personalCueLabel, fontSize = 11.sp) },
                        placeholder = { Text(s.workout.personalCueHint, fontSize = 12.sp, color = p.ink3) },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2,
                        maxLines = 4
                    )
                    OutlinedTextField(
                        value = sessionExInput,
                        onValueChange = { sessionExInput = it },
                        label = { Text(s.workout.sessionNoteLabel, fontSize = 11.sp) },
                        placeholder = { Text(s.workout.sessionNoteHint, fontSize = 12.sp, color = p.ink3) },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2,
                        maxLines = 4
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        vm.updateExercisePersonalNotes(target.exercise.id, personalInput)
                        vm.updateSessionExerciseNotes(target.sessionExercise.id, sessionExInput)
                        vm.emitToast(s.toast.notesSaved)
                        notesTarget = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = p.accent, contentColor = p.onAccent)
                ) { Text(s.common.save) }
            },
            dismissButton = {
                TextButton(onClick = { notesTarget = null }) { Text(s.common.cancel, color = p.ink2) }
            }
        )
    }

    if (showDiscardConfirm) {
        AlertDialog(
            onDismissRequest = { showDiscardConfirm = false },
            containerColor = p.surface,
            title = { Text(s.workout.discardTitle, color = p.ink, fontWeight = FontWeight.SemiBold) },
            text = { Text(s.workout.discardMessage, color = p.ink2) },
            confirmButton = {
                TextButton(onClick = {
                    showDiscardConfirm = false
                    vm.discardActiveWorkout()
                }) {
                    Text(s.workout.discardConfirm, color = p.danger, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDiscardConfirm = false }) {
                    Text(s.workout.discardContinue, color = p.ink)
                }
            }
        )
    }
}

@Composable
private fun ActiveExerciseCard(
    item: SessionExerciseWithDetails,
    previousSets: List<SetLogEntity>,
    stepKg: Float,
    barbellWeightKg: Float,
    availablePlates: List<PlateSpec>,
    derivedOneRepMax: Float?,
    showRir: Boolean,
    weightUnit: WeightUnit,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onUpdateSet: (SetLogEntity, Boolean) -> Unit,
    onOpenWeightKeypad: (SetLogEntity) -> Unit,
    onOpenRepsKeypad: (SetLogEntity) -> Unit,
    onOpenRpePicker: (SetLogEntity) -> Unit,
    onAddSet: () -> Unit,
    onAddWarmup: () -> Unit,
    onOpenNotes: () -> Unit,
    onSwapExercise: () -> Unit,
    onDeleteExercise: () -> Unit,
    onOpenBarbellModal: (Float) -> Unit,
    onShowTechnique: () -> Unit
) {
    val p = ForgeTheme.palette
    val s = ForgeTheme.strings
    val unitLabel = s.weightUnitShort(weightUnit)
    val ex = item.exercise
    val se = item.sessionExercise
    val sortedSets = item.sets.sortedBy { it.setIndex }
    val allDone = sortedSets.isNotEmpty() && sortedSets.all { it.isCompleted }
    val firstIncompleteId = sortedSets.firstOrNull { !it.isCompleted }?.id
    val isSuperset = se.supersetGroupId != null
    val isBarbell = ex.equipment == EquipmentType.BARBELL || ex.equipment == EquipmentType.SMITH
    val hasWarmupAlready = sortedSets.any { it.setType == SetType.WARMUP }

    val activeRefWeight = sortedSets.lastOrNull { it.weightKg > 0f }?.weightKg ?: barbellWeightKg
    val plateSummary = remember(activeRefWeight, barbellWeightKg, availablePlates, weightUnit) {
        if (isBarbell) {
            val dispW = WeightUnitConverter.toDisplay(activeRefWeight, weightUnit)
            val dispBar = WeightUnitConverter.displayBarbell(barbellWeightKg, weightUnit)
            val dispPlates = WeightUnitConverter.platesForUnit(availablePlates, weightUnit)
            BarbellPlateSolver.solveForTotalWeight(dispW, dispBar, dispPlates)
        } else null
    }
    val progressionRec = remember(previousSets, se.targetRepMin, se.targetRepMax, se.targetRpe, stepKg, se.progressionType, derivedOneRepMax) {
        if (ex.weightMode != WeightMode.CARDIO && previousSets.isNotEmpty()) {
            ProgressionEngine.suggestNextTarget(
                previousWorkingSets = previousSets.map { HistoricalSetSample(it.weightKg, it.reps, it.rpe) },
                repMin = se.targetRepMin,
                repMax = se.targetRepMax,
                targetRpe = se.targetRpe,
                stepKg = stepKg,
                progressionType = se.progressionType,
                derivedOneRepMax = derivedOneRepMax
            )
        } else null
    }
    val canOfferWarmup = !hasWarmupAlready && ex.weightMode != WeightMode.CARDIO &&
        (isBarbell || sortedSets.any { it.setType != SetType.WARMUP && it.weightKg > stepKg })

    val latestCompletedWithRpe = sortedSets.lastOrNull { it.isCompleted && it.rpe != null && it.weightKg > 0f && it.reps > 0 }
        ?: sortedSets.lastOrNull { it.rpe != null && it.weightKg > 0f && it.reps > 0 }

    ForgeCard(
        borderColor = when {
            allDone -> p.accent.copy(alpha = 0.6f)
            isSuperset -> p.warning.copy(alpha = 0.5f)
            else -> null
        }
    ) {
        // Header row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (se.blockLabel.isNotBlank()) {
                        Text(
                            text = s.blockLabel(se.blockLabel),
                            fontSize = 10.sp,
                            letterSpacing = 0.8.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSuperset) p.warning else p.accent
                        )
                    }
                    Text(
                        text = s.enums.weightMode(ex.weightMode),
                        fontSize = 10.sp,
                        color = p.ink3
                    )
                }
                Text(
                    text = s.exerciseName(ex),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = p.ink,
                    modifier = Modifier.padding(top = 2.dp)
                )
                if (ex.personalNotes.isNotBlank()) {
                    Box(
                        modifier = Modifier
                            .padding(top = 4.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(p.accentSoft)
                            .clickable { onOpenNotes() }
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = ex.personalNotes,
                            fontSize = 11.sp,
                            color = p.accent,
                            fontWeight = FontWeight.Medium,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                if (se.notes.isNotBlank()) {
                    Text(
                        text = s.templateNote(se.notes),
                        fontSize = 11.sp,
                        color = p.ink2,
                        modifier = Modifier
                            .padding(top = 3.dp)
                            .clickable { onOpenNotes() }
                    )
                }
                if (progressionRec != null) {
                    val weightStr = if (progressionRec.suggestedWeightKg > 0f) {
                        WeightUnitConverter.formatValue(progressionRec.suggestedWeightKg, weightUnit)
                    } else ""
                    val dispStepStr = BarbellPlateSolver.formatWeightShort(WeightUnitConverter.displayStep(stepKg, weightUnit))
                    val reasonText = s.progressionReason(progressionRec, dispStepStr).let { raw ->
                        if (weightUnit == WeightUnit.LB) raw.replace(s.common.kg, unitLabel) else raw
                    }
                    val badgeTxt = s.workout.progressionTargetBadge(weightStr, progressionRec.suggestedReps, reasonText).let { raw ->
                        if (weightUnit == WeightUnit.LB) raw.replace(s.common.kg, unitLabel) else raw
                    }
                    Text(
                        text = badgeTxt,
                        fontSize = 11.sp,
                        color = p.success,
                        fontWeight = FontWeight.Medium,
                        style = ForgeTheme.tabular,
                        modifier = Modifier.padding(top = 3.dp)
                    )
                }
            }

            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (isBarbell && plateSummary != null) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(p.accentSoft)
                                .border(0.8.dp, p.accent.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                                .clickable { onOpenBarbellModal(activeRefWeight) }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = if (plateSummary.perSideKg > 0f)
                                    s.workout.perSideShort(BarbellPlateSolver.formatWeightShort(plateSummary.perSideKg))
                                        .let { if (weightUnit == WeightUnit.LB) it.replace(s.common.kg, unitLabel) else it }
                                else s.plate.emptyBarShort,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = p.accent,
                                style = ForgeTheme.tabular
                            )
                        }
                    }
                    IconButton(onClick = onShowTechnique, modifier = Modifier.size(30.dp)) {
                        Icon(Icons.Rounded.PlayCircleOutline, contentDescription = s.catalog.techniqueHeader, tint = p.accent, modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = onOpenNotes, modifier = Modifier.size(30.dp)) {
                        val hasAnyNotes = ex.personalNotes.isNotBlank() || se.notes.isNotBlank()
                        Icon(
                            imageVector = Icons.Rounded.EditNote,
                            contentDescription = s.workout.notesContentDesc,
                            tint = if (hasAnyNotes) p.accent else p.ink2,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (canMoveUp) {
                        IconButton(onClick = onMoveUp, modifier = Modifier.size(28.dp)) {
                            Icon(Icons.Rounded.KeyboardArrowUp, contentDescription = s.workout.moveUpContentDesc, tint = p.ink3, modifier = Modifier.size(18.dp))
                        }
                    }
                    if (canMoveDown) {
                        IconButton(onClick = onMoveDown, modifier = Modifier.size(28.dp)) {
                            Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = s.workout.moveDownContentDesc, tint = p.ink3, modifier = Modifier.size(18.dp))
                        }
                    }
                    IconButton(onClick = onSwapExercise, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Rounded.SwapHoriz, contentDescription = s.common.swapContentDesc, tint = p.ink2, modifier = Modifier.size(17.dp))
                    }
                    IconButton(onClick = onDeleteExercise, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = s.common.removeContentDesc, tint = p.ink3, modifier = Modifier.size(17.dp))
                    }
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        if (ex.weightMode != WeightMode.CARDIO) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(s.workout.colSet, fontSize = 10.sp, color = p.ink3, modifier = Modifier.width(32.dp), textAlign = TextAlign.Center)
                Text(s.workout.colPrev, fontSize = 10.sp, color = p.ink3, modifier = Modifier.weight(0.24f), textAlign = TextAlign.Center)
                Text(unitLabel.uppercase(), fontSize = 10.sp, color = p.ink3, modifier = Modifier.weight(0.26f), textAlign = TextAlign.Center)
                Text(s.workout.colReps, fontSize = 10.sp, color = p.ink3, modifier = Modifier.weight(0.18f), textAlign = TextAlign.Center)
                Text(if (showRir) "RIR" else "RPE", fontSize = 10.sp, color = p.ink3, modifier = Modifier.weight(0.18f), textAlign = TextAlign.Center)
                Spacer(Modifier.width(42.dp))
            }
            Spacer(Modifier.height(4.dp))
        }

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            var workingCounter = 0
            sortedSets.forEach { setLog ->
                val isWorkingLike = setLog.setType != SetType.WARMUP
                val displayNum = if (isWorkingLike) {
                    workingCounter++
                    workingCounter
                } else 0
                val prev = if (isWorkingLike) previousSets.getOrNull(displayNum - 1) else null
                if (ex.weightMode == WeightMode.CARDIO) {
                    CardioSetRow(
                        setLog = setLog,
                        onOpenRepsKeypad = { onOpenRepsKeypad(setLog) },
                        onUpdate = onUpdateSet
                    )
                } else {
                    SetLogRow(
                        setLog = setLog,
                        displayIndex = displayNum.coerceAtLeast(1),
                        isActiveFocus = setLog.id == firstIncompleteId,
                        prevSet = prev,
                        showRir = showRir,
                        weightUnit = weightUnit,
                        onUpdate = onUpdateSet,
                        onOpenWeightKeypad = { onOpenWeightKeypad(setLog) },
                        onOpenRepsKeypad = { onOpenRepsKeypad(setLog) },
                        onOpenRpePicker = { onOpenRpePicker(setLog) }
                    )
                }
            }
        }

        if (latestCompletedWithRpe != null && ex.weightMode != WeightMode.CARDIO) {
            val e1rm = RtsRpeEngine.calcE1RM(
                latestCompletedWithRpe.weightKg,
                latestCompletedWithRpe.reps,
                latestCompletedWithRpe.rpe!!
            )
            val auto = RtsRpeEngine.evaluateAutoregulation(latestCompletedWithRpe.rpe, se.targetRpe)
            if (e1rm != null || auto != null) {
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (auto != null) {
                        val (bg, fg) = when (auto.action) {
                            AutoregulationAction.DECREASE -> p.danger.copy(alpha = 0.16f) to p.danger
                            AutoregulationAction.INCREASE -> p.warning.copy(alpha = 0.16f) to p.warning
                            AutoregulationAction.ON_TARGET -> p.accentSoft to p.accent
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(9.dp))
                                .background(bg)
                                .padding(horizontal = 9.dp, vertical = 4.dp)
                        ) {
                            Text(s.autoregulationLabel(auto.action), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = fg)
                        }
                    } else {
                        Spacer(Modifier.width(1.dp))
                    }
                    if (e1rm != null) {
                        val e1Txt = s.workout.e1rmPrefix(WeightUnitConverter.formatValue(e1rm, weightUnit))
                            .let { if (weightUnit == WeightUnit.LB) it.replace(s.common.kg, unitLabel) else it }
                        Text(
                            text = e1Txt,
                            fontSize = 12.sp,
                            color = p.ink2,
                            fontWeight = FontWeight.SemiBold,
                            style = ForgeTheme.tabular
                        )
                    }
                }
            }
        }

        if (ex.weightMode != WeightMode.CARDIO) {
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (canOfferWarmup) {
                    Box(
                        modifier = Modifier
                            .weight(0.85f)
                            .height(38.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(p.warning.copy(alpha = 0.14f))
                            .border(0.8.dp, p.warning.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                            .clickable { onAddWarmup() },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(s.workout.addWarmupBtn, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = p.warning)
                    }
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(38.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(p.surfaceElevated)
                        .border(0.8.dp, p.lineStrong, RoundedCornerShape(12.dp))
                        .clickable { onAddSet() },
                    contentAlignment = Alignment.Center
                ) {
                    Text(s.workout.addSetBtn, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = p.ink2)
                }
            }
        }
    }
}

@Composable
private fun SetLogRow(
    setLog: SetLogEntity,
    displayIndex: Int,
    isActiveFocus: Boolean,
    prevSet: SetLogEntity?,
    showRir: Boolean,
    weightUnit: WeightUnit,
    onUpdate: (SetLogEntity, Boolean) -> Unit,
    onOpenWeightKeypad: () -> Unit,
    onOpenRepsKeypad: () -> Unit,
    onOpenRpePicker: () -> Unit
) {
    val p = ForgeTheme.palette
    val haptics = LocalHapticFeedback.current

    val rowBg = when {
        setLog.isCompleted -> p.accent.copy(alpha = 0.10f)
        isActiveFocus -> p.surfaceElevated.copy(alpha = 0.7f)
        else -> Color.Transparent
    }
    val rowBorder = when {
        isActiveFocus && !setLog.isCompleted -> p.accent.copy(alpha = 0.45f)
        else -> Color.Transparent
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(13.dp))
            .background(rowBg)
            .border(0.8.dp, rowBorder, RoundedCornerShape(13.dp))
            .padding(horizontal = 4.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        val badgeText = if (setLog.setType == SetType.WORKING) "$displayIndex" else setLog.setType.shortLabel
        val badgeColor = when (setLog.setType) {
            SetType.WARMUP -> p.warning
            SetType.DROPSET -> p.success
            SetType.FAILURE -> p.danger
            SetType.WORKING -> if (isActiveFocus) p.accent else p.ink
        }
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(p.surfaceElevated)
                .border(0.8.dp, p.lineStrong, RoundedCornerShape(10.dp))
                .clickable {
                    val order = SetType.entries
                    val next = order[(order.indexOf(setLog.setType) + 1) % order.size]
                    onUpdate(setLog.copy(setType = next), false)
                },
            contentAlignment = Alignment.Center
        ) {
            Text(badgeText, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = badgeColor, style = ForgeTheme.tabular)
        }

        val prevLabel = if (prevSet != null && prevSet.weightKg > 0f) {
            "${WeightUnitConverter.formatValue(prevSet.weightKg, weightUnit)}×${prevSet.reps}"
        } else "—"
        Box(
            modifier = Modifier
                .weight(0.24f)
                .height(42.dp)
                .clip(RoundedCornerShape(10.dp))
                .clickable(enabled = prevSet != null) {
                    if (prevSet != null) {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onUpdate(setLog.copy(weightKg = prevSet.weightKg, reps = prevSet.reps), false)
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Text(prevLabel, fontSize = 11.sp, color = p.ink3, style = ForgeTheme.tabular, maxLines = 1)
        }

        // Weight Cell -> Opens Custom Gym Keypad Sheet
        Box(
            modifier = Modifier
                .weight(0.26f)
                .height(42.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(p.surfaceElevated)
                .border(0.8.dp, if (isActiveFocus) p.lineStrong else p.line, RoundedCornerShape(10.dp))
                .clickable { onOpenWeightKeypad() },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = if (setLog.weightKg > 0f) WeightUnitConverter.formatValue(setLog.weightKg, weightUnit) else "0",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = if (setLog.weightKg > 0f) p.ink else p.ink3,
                style = ForgeTheme.tabular
            )
        }

        // Reps Cell -> Opens Custom Gym Keypad Sheet
        Box(
            modifier = Modifier
                .weight(0.18f)
                .height(42.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(p.surfaceElevated)
                .border(0.8.dp, if (isActiveFocus) p.lineStrong else p.line, RoundedCornerShape(10.dp))
                .clickable { onOpenRepsKeypad() },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = if (setLog.reps > 0) setLog.reps.toString() else "0",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = if (setLog.reps > 0) p.ink else p.ink3,
                style = ForgeTheme.tabular
            )
        }

        // RPE / RIR Cell
        Box(
            modifier = Modifier
                .weight(0.18f)
                .height(42.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(p.surfaceElevated)
                .border(0.8.dp, p.lineStrong, RoundedCornerShape(10.dp))
                .clickable { onOpenRpePicker() },
            contentAlignment = Alignment.Center
        ) {
            val txt = setLog.rpe?.let { r ->
                if (showRir) {
                    val rir = RtsRpeEngine.rpeToRir(r)
                    if (rir % 1f == 0f) rir.toInt().toString() else String.format("%.1f", rir)
                } else {
                    String.format("%.1f", r)
                }
            } ?: "—"
            Text(
                text = txt,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (setLog.rpe != null) p.ink else p.ink3,
                style = ForgeTheme.tabular
            )
        }

        // Complete Check Circle (spring animated color + pressBounce)
        val checkInteraction = remember { MutableInteractionSource() }
        val checkBg by animateColorAsState(
            targetValue = if (setLog.isCompleted) p.accent else p.surfaceElevated,
            animationSpec = MotionSpecs.fluidTween(200),
            label = "check_bg"
        )
        val checkBorder by animateColorAsState(
            targetValue = if (setLog.isCompleted) p.accent else p.lineStrong,
            animationSpec = MotionSpecs.fluidTween(200),
            label = "check_border"
        )
        Box(
            modifier = Modifier
                .size(42.dp)
                .pressBounce(checkInteraction, pressedScale = 0.88f)
                .clip(CircleShape)
                .background(checkBg)
                .border(1.dp, checkBorder, CircleShape)
                .clickable(
                    interactionSource = checkInteraction,
                    indication = null
                ) {
                    val nextDone = !setLog.isCompleted
                    onUpdate(
                        setLog.copy(
                            isCompleted = nextDone,
                            completedAt = if (nextDone) System.currentTimeMillis() else null
                        ),
                        nextDone
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = ForgeTheme.strings.common.completedContentDesc,
                tint = if (setLog.isCompleted) p.onAccent else p.ink3,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun ActiveSessionTelemetryBar(
    sessionId: String,
    startedAt: Long,
    title: String,
    doneSets: Int,
    totalSets: Int,
    totalTonnageKg: Int,
    weightUnit: WeightUnit,
    isDeload: Boolean,
    readinessScore: Int?,
    hasNotes: Boolean,
    onOpenExerciseTimer: () -> Unit,
    onOpenNotes: () -> Unit,
    onDiscard: () -> Unit,
    onFinish: () -> Unit
) {
    val p = ForgeTheme.palette
    val s = ForgeTheme.strings
    val unitLabel = s.weightUnitShort(weightUnit)
    var elapsedSec by remember(sessionId) {
        mutableIntStateOf(((System.currentTimeMillis() - startedAt) / 1000L).toInt().coerceAtLeast(0))
    }
    LaunchedEffect(sessionId) {
        while (true) {
            elapsedSec = ((System.currentTimeMillis() - startedAt) / 1000L).toInt().coerceAtLeast(0)
            delay(1000L)
        }
    }
    val targetPct = if (totalSets > 0) doneSets.toFloat() / totalSets.toFloat() else 0f
    val animPct by animateFloatAsState(
        targetValue = targetPct,
        animationSpec = MotionSpecs.snappySpring(),
        label = "session_progress"
    )
    val dispTonnage = if (weightUnit == WeightUnit.LB) {
        (totalTonnageKg * WeightUnitConverter.KG_TO_LB).toInt()
    } else totalTonnageKg
    val telemetryTxt = s.workout.telemetryLine(elapsedSec / 60, doneSets, totalSets, dispTonnage).let { raw ->
        if (weightUnit == WeightUnit.LB) raw.replace(s.common.kg, unitLabel) else raw
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        shape = RoundedCornerShape(18.dp),
        color = p.surface,
        border = BorderStroke(0.8.dp, if (isDeload) p.warning.copy(alpha = 0.65f) else p.lineStrong)
    ) {
        Column(modifier = Modifier.clip(RoundedCornerShape(18.dp))) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text(
                            text = title,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = p.ink,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (isDeload) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(p.warning.copy(alpha = 0.2f))
                                    .padding(horizontal = 5.dp, vertical = 1.dp)
                            ) {
                                Text(s.coaching.deloadBadge, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = p.warning)
                            }
                        }
                        if (readinessScore != null) {
                            Text(
                                text = s.coaching.readinessBadgeShort(readinessScore),
                                fontSize = 10.sp,
                                color = p.ink3,
                                style = ForgeTheme.tabular
                            )
                        }
                    }
                    Text(
                        text = telemetryTxt,
                        fontSize = 11.sp,
                        color = p.ink2,
                        style = ForgeTheme.tabular
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onOpenExerciseTimer, modifier = Modifier.size(32.dp)) {
                        Icon(
                            imageVector = Icons.Rounded.AvTimer,
                            contentDescription = s.coaching.exerciseTimerContentDesc,
                            tint = p.ink2,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    IconButton(onClick = onOpenNotes, modifier = Modifier.size(32.dp)) {
                        Icon(
                            imageVector = Icons.Rounded.EditNote,
                            contentDescription = s.workout.notesContentDesc,
                            tint = if (hasNotes) p.accent else p.ink2,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    TextButton(
                        onClick = onDiscard,
                        contentPadding = PaddingValues(horizontal = 6.dp)
                    ) {
                        Text(s.workout.discardShort, color = p.danger, fontSize = 12.sp)
                    }
                    Button(
                        onClick = onFinish,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = p.accent, contentColor = p.onAccent),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(s.workout.finishWorkoutBtn, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .background(p.surfaceElevated)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animPct)
                        .height(3.dp)
                        .background(if (isDeload) p.warning else p.accent)
                )
            }
        }
    }
}

@Composable
private fun CardioSetRow(
    setLog: SetLogEntity,
    onOpenRepsKeypad: () -> Unit,
    onUpdate: (SetLogEntity, Boolean) -> Unit
) {
    val p = ForgeTheme.palette
    val s = ForgeTheme.strings
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(s.workout.cardioTimeLabel, fontSize = 13.sp, color = p.ink2)
        Box(
            modifier = Modifier
                .width(78.dp)
                .height(42.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(p.surfaceElevated)
                .border(0.8.dp, p.lineStrong, RoundedCornerShape(10.dp))
                .clickable { onOpenRepsKeypad() },
            contentAlignment = Alignment.Center
        ) {
            Text("${if (setLog.reps > 0) setLog.reps else 15}", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = p.ink, style = ForgeTheme.tabular)
        }
        Spacer(Modifier.weight(1f))
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(if (setLog.isCompleted) p.accent else p.surfaceElevated)
                .border(1.dp, if (setLog.isCompleted) p.accent else p.lineStrong, CircleShape)
                .clickable {
                    val next = !setLog.isCompleted
                    onUpdate(setLog.copy(isCompleted = next, completedAt = if (next) System.currentTimeMillis() else null), next)
                },
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Rounded.Check, contentDescription = null, tint = if (setLog.isCompleted) p.onAccent else p.ink3)
        }
    }
}

@Composable
fun CompactNumericBox(
    value: String,
    placeholder: String,
    isDecimal: Boolean,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val p = ForgeTheme.palette
    Box(
        modifier = modifier
            .height(40.dp)
            .clip(RoundedCornerShape(11.dp))
            .background(p.surfaceElevated)
            .border(0.8.dp, p.lineStrong, RoundedCornerShape(11.dp))
            .padding(horizontal = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        BasicTextField(
            value = value,
            onValueChange = { next ->
                if (next.length <= 6) onValueChange(next)
            },
            singleLine = true,
            cursorBrush = SolidColor(p.accent),
            keyboardOptions = KeyboardOptions(
                keyboardType = if (isDecimal) KeyboardType.Decimal else KeyboardType.Number
            ),
            textStyle = TextStyle(
                color = p.ink,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                fontFeatureSettings = "tnum"
            ),
            decorationBox = { inner ->
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxWidth()) {
                    if (value.isEmpty()) {
                        Text(placeholder, fontSize = 13.sp, color = p.ink3, textAlign = TextAlign.Center)
                    }
                    inner()
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InlineBarbellBottomSheet(
    initialWeightKg: Float,
    barbellWeightKg: Float,
    stepKg: Float,
    availablePlates: List<PlateSpec>,
    exerciseName: String,
    weightUnit: WeightUnit = WeightUnit.KG,
    onDismiss: () -> Unit
) {
    val p = ForgeTheme.palette
    val s = ForgeTheme.strings
    val unitLabel = s.weightUnitShort(weightUnit)
    val barDisp = WeightUnitConverter.displayBarbell(barbellWeightKg, weightUnit)
    val stepDisp = WeightUnitConverter.displayStep(stepKg, weightUnit)
    val platesDisp = remember(availablePlates, weightUnit) {
        WeightUnitConverter.platesForUnit(availablePlates, weightUnit)
    }
    var weight by remember(weightUnit) {
        mutableStateOf(WeightUnitConverter.toDisplay(initialWeightKg, weightUnit).coerceAtLeast(barDisp))
    }
    val solved = remember(weight, barDisp, platesDisp) {
        BarbellPlateSolver.solveForTotalWeight(weight, barDisp, platesDisp)
    }
    val warmups = remember(weight, barDisp, stepDisp, platesDisp) {
        BarbellPlateSolver.buildWarmupSets(weight, barDisp, stepDisp, platesDisp)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = p.surface,
        contentColor = p.ink
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 26.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(exerciseName, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = p.ink)

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .background(p.surfaceElevated)
                        .border(0.8.dp, p.lineStrong, RoundedCornerShape(13.dp))
                        .clickable { weight = (weight - stepDisp).coerceAtLeast(barDisp) },
                    contentAlignment = Alignment.Center
                ) {
                    Text("−", fontSize = 20.sp, color = p.ink, fontWeight = FontWeight.Medium)
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .background(p.surfaceElevated)
                        .border(1.dp, p.accent.copy(alpha = 0.55f), RoundedCornerShape(13.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${BarbellPlateSolver.formatWeightShort(weight)} $unitLabel",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = p.ink,
                        style = ForgeTheme.tabular
                    )
                }

                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .background(p.surfaceElevated)
                        .border(0.8.dp, p.lineStrong, RoundedCornerShape(13.dp))
                        .clickable { weight += stepDisp },
                    contentAlignment = Alignment.Center
                ) {
                    Text("+", fontSize = 20.sp, color = p.ink, fontWeight = FontWeight.Medium)
                }
            }

            BarbellVisualizerCard(plateLoad = solved, weightUnit = weightUnit)
            WarmupSetsList(warmups = warmups, weightUnit = weightUnit)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExercisePickerModal(
    exercises: List<ExerciseEntity>,
    title: String,
    initialMuscleFilter: MuscleGroup? = null,
    swapSource: ExerciseEntity? = null,
    onSelect: (ExerciseEntity) -> Unit,
    onDismiss: () -> Unit
) {
    val p = ForgeTheme.palette
    val s = ForgeTheme.strings
    var query by remember { mutableStateOf("") }
    var selectedMuscle by remember { mutableStateOf(initialMuscleFilter) }

    val alternatives = remember(swapSource, exercises) {
        if (swapSource != null) {
            ExerciseSimilarityEngine.suggestAlternatives(swapSource, exercises, limit = 5)
        } else emptyList()
    }
    val showAlternatives = swapSource != null && query.isBlank() &&
        (selectedMuscle == null || selectedMuscle == swapSource.primaryMuscle) &&
        alternatives.isNotEmpty()
    val altIds = remember(alternatives) { alternatives.map { it.id }.toSet() }

    val filtered = remember(exercises, query, selectedMuscle, s, showAlternatives, altIds, swapSource) {
        exercises.filter { ex ->
            if (swapSource != null && ex.id == swapSource.id) return@filter false
            if (showAlternatives && ex.id in altIds) return@filter false
            val matchMuscle = selectedMuscle == null || ex.primaryMuscle == selectedMuscle
            val q = query.trim().lowercase()
            val matchQuery = q.isEmpty() || s.exerciseName(ex).lowercase().contains(q) || ex.nameRu.lowercase().contains(q) || ex.nameEn.lowercase().contains(q)
            matchMuscle && matchQuery
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = p.surface,
        contentColor = p.ink
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .height(540.dp)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(title, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = p.ink)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(p.surfaceElevated)
                    .border(0.8.dp, p.lineStrong, RoundedCornerShape(13.dp))
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Rounded.Search, contentDescription = null, tint = p.ink3, modifier = Modifier.size(18.dp))
                BasicTextField(
                    value = query,
                    onValueChange = { query = it },
                    singleLine = true,
                    cursorBrush = SolidColor(p.accent),
                    textStyle = TextStyle(color = p.ink, fontSize = 14.sp),
                    modifier = Modifier.weight(1f),
                    decorationBox = { inner ->
                        if (query.isEmpty()) Text(s.workout.searchExerciseHint, fontSize = 13.sp, color = p.ink3)
                        inner()
                    }
                )
            }

            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                item {
                    FilterChipBox(s.workout.filterAll, selectedMuscle == null) { selectedMuscle = null }
                }
                items(MuscleGroup.entries) { m ->
                    FilterChipBox(s.enums.muscleGroup(m), selectedMuscle == m) {
                        selectedMuscle = if (selectedMuscle == m) null else m
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                contentPadding = PaddingValues(bottom = 20.dp)
            ) {
                if (showAlternatives) {
                    item {
                        Text(
                            text = s.workout.smartAlternativesHeader,
                            fontSize = 10.sp,
                            letterSpacing = 0.8.sp,
                            fontWeight = FontWeight.Bold,
                            color = p.accent,
                            modifier = Modifier.padding(top = 2.dp, bottom = 2.dp)
                        )
                    }
                    items(alternatives, key = { "alt_${it.id}" }) { ex ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(p.accentSoft)
                                .border(0.9.dp, p.accent.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                                .clickable { onSelect(ex) }
                                .padding(horizontal = 12.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(s.exerciseName(ex), fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = p.ink)
                                Text("${s.enums.muscleGroup(ex.primaryMuscle)} · ${s.enums.equipmentType(ex.equipment)}", fontSize = 11.sp, color = p.accent)
                            }
                            Icon(Icons.Rounded.SwapHoriz, contentDescription = null, tint = p.accent, modifier = Modifier.size(16.dp))
                        }
                    }
                    if (filtered.isNotEmpty()) {
                        item {
                            Text(
                                text = s.workout.allExercisesHeader,
                                fontSize = 10.sp,
                                letterSpacing = 0.8.sp,
                                fontWeight = FontWeight.Bold,
                                color = p.ink3,
                                modifier = Modifier.padding(top = 8.dp, bottom = 2.dp)
                            )
                        }
                    }
                }
                items(filtered, key = { it.id }) { ex ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(p.surfaceElevated)
                            .border(0.8.dp, p.line, RoundedCornerShape(14.dp))
                            .clickable { onSelect(ex) }
                            .padding(horizontal = 12.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(s.exerciseName(ex), fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = p.ink)
                            Text("${s.enums.muscleGroup(ex.primaryMuscle)} · ${s.enums.equipmentType(ex.equipment)}", fontSize = 11.sp, color = p.ink3)
                        }
                        Icon(Icons.Rounded.FitnessCenter, contentDescription = null, tint = p.accent, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun FilterChipBox(label: String, selected: Boolean, onClick: () -> Unit) {
    val p = ForgeTheme.palette
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(11.dp))
            .background(if (selected) p.accentSoft else p.surfaceElevated)
            .border(0.8.dp, if (selected) p.accent else p.lineStrong, RoundedCornerShape(11.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 11.dp, vertical = 7.dp)
    ) {
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) p.accent else p.ink2
        )
    }
}
