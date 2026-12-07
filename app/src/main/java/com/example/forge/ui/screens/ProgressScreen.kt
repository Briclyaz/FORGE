package com.example.forge.ui.screens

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.forge.data.local.entity.BodyMeasurementEntity
import com.example.forge.data.local.entity.DailyTrackerEntity
import com.example.forge.data.local.entity.ExerciseEntity
import com.example.forge.data.local.entity.MealPresetEntity
import com.example.forge.data.local.entity.ProgramWithDays
import com.example.forge.data.local.entity.ProgressPhotoEntity
import com.example.forge.data.local.entity.SessionExerciseWithDetails
import com.example.forge.data.local.entity.SetLogEntity
import com.example.forge.data.local.entity.WorkoutSessionWithDetails
import com.example.forge.data.preferences.UserPreferences
import com.example.forge.domain.i18n.AppLanguage
import com.example.forge.domain.math.AdaptiveTdeeEngine
import com.example.forge.domain.math.BarbellPlateSolver
import com.example.forge.domain.math.BodyMetricsEngine
import com.example.forge.domain.math.MuscleRecoveryEngine
import com.example.forge.domain.math.RtsRpeEngine
import com.example.forge.domain.math.WeightUnitConverter
import com.example.forge.domain.model.Gender
import com.example.forge.domain.model.IntensityMetric
import com.example.forge.domain.model.SetType
import com.example.forge.domain.model.WeightMode
import com.example.forge.domain.model.WeightUnit
import com.example.forge.ui.AppViewModel
import com.example.forge.ui.components.ActivityHeatmapCard
import com.example.forge.ui.components.BarChartCard
import com.example.forge.ui.components.ChartPoint
import com.example.forge.ui.components.GymKeypadBottomSheet
import com.example.forge.ui.components.HorizontalVolumeBars
import com.example.forge.ui.components.LineTrendChart
import com.example.forge.ui.components.MacroDonutRow
import com.example.forge.ui.components.MuscleHeatmapCard
import com.example.forge.ui.components.MuscleImbalanceCard
import com.example.forge.ui.components.ForgeCard
import com.example.forge.ui.components.PeriodComparisonCard
import com.example.forge.ui.components.ProgressPhotoSection
import com.example.forge.ui.components.RpePickerBottomSheet
import com.example.forge.ui.components.SegmentedRow
import com.example.forge.ui.theme.ForgeTheme
import java.text.SimpleDateFormat
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.TextStyle
import java.util.Date
import java.util.Locale
import java.util.UUID
import kotlin.math.roundToInt

@Composable
fun ProgressScreen(
    vm: AppViewModel,
    activeProgram: ProgramWithDays?,
    completedSessions: List<WorkoutSessionWithDetails>,
    exercises: List<ExerciseEntity>,
    trackerDays: List<DailyTrackerEntity>,
    measurements: List<BodyMeasurementEntity>,
    progressPhotos: List<ProgressPhotoEntity>,
    mealPresets: List<MealPresetEntity>,
    prefs: UserPreferences,
    onOpenWorkoutTab: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val s = ForgeTheme.strings
    val tabs = remember(s, prefs.enableNutritionTracker, prefs.enableBodyMeasurements) {
        buildList {
            add(s.progress.tabAnalytics)
            if (prefs.enableNutritionTracker) add(s.progress.tabTracker)
            if (prefs.enableBodyMeasurements) add(s.progress.tabMeasurements)
        }
    }
    var selectedIdx by remember(tabs.size) { mutableIntStateOf(0) }
    val safeIdx = selectedIdx.coerceIn(0, tabs.lastIndex)

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (tabs.size > 1) {
            SegmentedRow(
                items = tabs,
                selectedIndex = safeIdx,
                onSelect = { selectedIdx = it }
            )
        }

        when (tabs[safeIdx]) {
            s.progress.tabAnalytics -> AnalyticsPane(
                vm = vm,
                activeProgram = activeProgram,
                completedSessions = completedSessions,
                exercises = exercises,
                trackerDays = trackerDays,
                prefs = prefs,
                onOpenWorkoutTab = onOpenWorkoutTab
            )
            s.progress.tabTracker -> TrackerPane(
                vm = vm,
                completedSessions = completedSessions,
                trackerDays = trackerDays,
                mealPresets = mealPresets,
                prefs = prefs
            )
            s.progress.tabMeasurements -> MeasurementsPane(
                vm = vm,
                measurements = measurements,
                trackerDays = trackerDays,
                progressPhotos = progressPhotos,
                prefs = prefs
            )
        }
    }
}

@Composable
private fun AnalyticsPane(
    vm: AppViewModel,
    activeProgram: ProgramWithDays?,
    completedSessions: List<WorkoutSessionWithDetails>,
    exercises: List<ExerciseEntity>,
    trackerDays: List<DailyTrackerEntity>,
    prefs: UserPreferences,
    onOpenWorkoutTab: () -> Unit
) {
    val p = ForgeTheme.palette
    val s = ForgeTheme.strings
    val fmt = remember { SimpleDateFormat("dd.MM", Locale.getDefault()) }
    var inspectedSessionId by remember { mutableStateOf<String?>(null) }

    val now = System.currentTimeMillis()
    val sevenDaysAgo = now - 7L * 24 * 3600 * 1000L

    val recent7dTonnage = remember(completedSessions) {
        completedSessions.filter { it.session.startedAt >= sevenDaysAgo }.sumOf { ws ->
            ws.exercises.sumOf { ex ->
                val mult = ex.exercise.unilateralMultiplier
                ex.sets.sumOf { st ->
                    if (st.isCompleted && ex.exercise.weightMode != WeightMode.CARDIO && st.setType != SetType.WARMUP)
                        (st.weightKg * st.reps * mult).toDouble() else 0.0
                }
            }
        }.toInt()
    }

    val muscleSets7d = remember(completedSessions, s) {
        val counts = linkedMapOf<String, Int>()
        completedSessions.filter { it.session.startedAt >= sevenDaysAgo }.forEach { ws ->
            ws.exercises.forEach { ex ->
                if (ex.exercise.weightMode != WeightMode.CARDIO) {
                    val doneWorking = ex.sets.count { it.isCompleted && it.setType != SetType.WARMUP }
                    if (doneWorking > 0) {
                        val key = s.enums.muscleGroup(ex.exercise.primaryMuscle)
                        counts[key] = (counts[key] ?: 0) + doneWorking
                    }
                }
            }
        }
        counts.entries.sortedByDescending { it.value }.map { it.key to it.value }
    }

    val latestWeight = remember(trackerDays, prefs.startWeightKg) {
        trackerDays.sortedByDescending { it.epochDay }.firstOrNull { it.bodyWeightKg != null }?.bodyWeightKg
            ?: prefs.startWeightKg
    }
    val bench1RM = remember(exercises) {
        exercises.find { it.id == "bench" }?.let { vm.getEffective1RM(it) } ?: 0f
    }
    val strengthIndex = if (latestWeight > 0f && bench1RM > 0f) bench1RM / latestWeight else 0f

    // Exercises that have logged history (fallback to main compound lifts)
    val chartableExercises = remember(completedSessions, exercises) {
        val loggedIds = completedSessions.flatMap { s -> s.exercises.map { it.exercise.id } }.toSet()
        val withLogs = exercises.filter { it.id in loggedIds && it.weightMode != WeightMode.CARDIO }
        if (withLogs.isNotEmpty()) withLogs else exercises.filter { it.id in setOf("bench", "squat", "rdl", "deadlift", "ohp") }
    }
    var selectedChartExId by remember(chartableExercises) {
        mutableStateOf(chartableExercises.firstOrNull()?.id ?: "bench")
    }

    val unit = prefs.weightUnit
    val unitLabel = s.weightUnitShort(unit)
    val exercisesById = remember(exercises) { exercises.associateBy { it.id } }
    val muscleStatuses = remember(completedSessions) {
        MuscleRecoveryEngine.analyzeRecoveryAndVolume(completedSessions)
    }
    val imbalanceMetrics = remember(completedSessions) {
        MuscleRecoveryEngine.analyzeImbalances(completedSessions)
    }

    val e1rmSeries = remember(completedSessions, selectedChartExId, unit) {
        completedSessions
            .sortedBy { it.session.startedAt }
            .mapNotNull { s ->
                val ex = s.exercises.find { it.exercise.id == selectedChartExId } ?: return@mapNotNull null
                val best = ex.sets
                    .filter { it.isCompleted && it.setType != SetType.WARMUP && it.weightKg > 0f && it.reps > 0 }
                    .mapNotNull { st -> RtsRpeEngine.calcE1RM(st.weightKg, st.reps, st.rpe ?: 9.5f) }
                    .maxOrNull() ?: return@mapNotNull null
                ChartPoint(fmt.format(Date(s.session.startedAt)), WeightUnitConverter.toDisplay(best, unit))
            }
    }

    val sessionTonnageBars = remember(completedSessions, unit) {
        completedSessions.take(10).reversed().map { s ->
            val tonKg = s.exercises.sumOf { ex ->
                val mult = ex.exercise.unilateralMultiplier
                ex.sets.sumOf { st ->
                    if (st.isCompleted && ex.exercise.weightMode != WeightMode.CARDIO && st.setType != SetType.WARMUP)
                        (st.weightKg * st.reps * mult).toDouble() else 0.0
                }
            }.toFloat()
            val tonDisp = if (unit == WeightUnit.LB) tonKg * WeightUnitConverter.KG_TO_LB else tonKg
            ChartPoint(fmt.format(Date(s.session.startedAt)), tonDisp)
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 116.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    KpiTile(s.progress.kpiWorkoutsTitle, "${completedSessions.size}", s.progress.kpiWorkoutsSub, Modifier.weight(1f))
                    KpiTile(
                        s.progress.kpiTonnage7dTitle,
                        "${WeightUnitConverter.formatTonnage(recent7dTonnage, unit)} $unitLabel",
                        s.progress.kpiTonnage7dSub,
                        Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    KpiTile(s.progress.kpiPrsTitle, "${exercises.count { it.personalBest1RM != null }}", s.progress.kpiPrsSub, Modifier.weight(1f))
                    KpiTile(
                        s.progress.kpiBenchIndexTitle,
                        if (strengthIndex > 0f) String.format("%.2f×", strengthIndex) else "—",
                        if (bench1RM > 0f) "1RM ${WeightUnitConverter.formatValue(bench1RM, unit)} $unitLabel" else s.progress.kpiBenchIndexSubEmpty,
                        Modifier.weight(1f)
                    )
                }
            }
        }

        // Activity Heatmap Calendar & Weekly Streaks (16 weeks)
        item {
            ActivityHeatmapCard(
                completedSessions = completedSessions,
                activeProgram = activeProgram,
                weightUnit = unit,
                onOpenSession = { sessionId -> inspectedSessionId = sessionId }
            )
        }

        // Period Comparison (28d vs prev 28d / This Month vs Last Month)
        item {
            PeriodComparisonCard(
                completedSessions = completedSessions,
                trackerDays = trackerDays,
                exercisesById = exercisesById,
                weightUnit = unit
            )
        }

        // Muscle Recovery & 7d Volume Heatmap
        item {
            MuscleHeatmapCard(statuses = muscleStatuses)
        }

        // 14d Muscle Balance & Symmetry
        item {
            MuscleImbalanceCard(metrics = imbalanceMetrics)
        }

        if (muscleSets7d.isNotEmpty()) {
            item {
                ForgeCard {
                    Text(s.progress.volume7dTitle, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = p.ink)
                    Spacer(Modifier.height(10.dp))
                    HorizontalVolumeBars(items = muscleSets7d)
                }
            }
        }

        item {
            ForgeCard {
                Text(s.progress.e1rmProgressionTitle, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = p.ink)
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(chartableExercises, key = { it.id }) { ex ->
                        FilterChipBox(s.exerciseName(ex).take(22), selectedChartExId == ex.id) {
                            selectedChartExId = ex.id
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
                LineTrendChart(primary = e1rmSeries)
            }
        }

        if (sessionTonnageBars.isNotEmpty()) {
            item {
                ForgeCard {
                    Text(s.progress.recentTonnageTitle, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = p.ink)
                    Spacer(Modifier.height(6.dp))
                    BarChartCard(bars = sessionTonnageBars)
                }
            }
        }

        if (prefs.enableNutritionTracker && trackerDays.isNotEmpty()) {
            val sortedDays = trackerDays.sortedBy { it.epochDay }.takeLast(21)
            val weightsByDay = sortedDays.mapNotNull { d -> d.bodyWeightKg?.let { d.epochDay to it } }.toMap()
            val weightPoints = sortedDays.mapNotNull { d ->
                d.bodyWeightKg?.let { ChartPoint(LocalDate.ofEpochDay(d.epochDay).toString().takeLast(5), it) }
            }
            val trendPoints = sortedDays.mapNotNull { d ->
                if (d.bodyWeightKg == null) null else {
                    BodyMetricsEngine.calcMovingTrend(weightsByDay, d.epochDay, 5)?.let { t ->
                        ChartPoint(LocalDate.ofEpochDay(d.epochDay).toString().takeLast(5), t)
                    }
                }
            }
            val kcalBars = sortedDays.mapNotNull { d ->
                val has = d.proteinG != null || d.fatG != null || d.carbsG != null
                if (!has) null else {
                    val kcal = ((d.proteinG ?: 0) * 4 + (d.fatG ?: 0) * 9 + (d.carbsG ?: 0) * 4).toFloat()
                    ChartPoint(LocalDate.ofEpochDay(d.epochDay).toString().takeLast(5), kcal)
                }
            }
            val avgP = sortedDays.mapNotNull { it.proteinG }.average().takeIf { !it.isNaN() }?.toFloat() ?: prefs.trainTargetP.toFloat()
            val avgF = sortedDays.mapNotNull { it.fatG }.average().takeIf { !it.isNaN() }?.toFloat() ?: prefs.trainTargetF.toFloat()
            val avgC = sortedDays.mapNotNull { it.carbsG }.average().takeIf { !it.isNaN() }?.toFloat()
                ?: ((prefs.trainTargetKcal - prefs.trainTargetP * 4 - prefs.trainTargetF * 9) / 4f).coerceAtLeast(0f)

            if (weightPoints.isNotEmpty()) {
                item {
                    ForgeCard {
                        Text(s.progress.bodyWeightTrendTitle, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = p.ink)
                        LineTrendChart(primary = weightPoints, secondary = trendPoints)
                    }
                }
            }

            if (kcalBars.isNotEmpty()) {
                item {
                    ForgeCard {
                        Text(s.progress.kcalFactVsTargetTitle, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = p.ink)
                        BarChartCard(
                            bars = kcalBars,
                            barColorForPoint = { pt -> if (pt.value > prefs.trainTargetKcal + 150) p.danger else p.accent },
                            targetLineValue = prefs.trainTargetKcal.toFloat()
                        )
                    }
                }
            }

            item {
                ForgeCard {
                    Text(s.progress.avgMacroSplitTitle, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = p.ink)
                    Spacer(Modifier.height(10.dp))
                    MacroDonutRow(proteinG = avgP, fatG = avgF, carbsG = avgC)
                }
            }
        }

        item {
            Text(s.progress.historyHeader, fontSize = 11.sp, letterSpacing = 0.8.sp, color = p.ink3, fontWeight = FontWeight.Bold)
        }

        if (completedSessions.isEmpty()) {
            item {
                ForgeCard {
                    Text(s.progress.historyEmpty, fontSize = 12.sp, color = p.ink2)
                }
            }
        } else {
            items(completedSessions, key = { it.session.id }) { ws ->
                val doneSets = ws.exercises.sumOf { ex -> ex.sets.count { it.isCompleted } }
                val ton = ws.exercises.sumOf { ex ->
                    val mult = ex.exercise.unilateralMultiplier
                    ex.sets.sumOf { st ->
                        if (st.isCompleted && ex.exercise.weightMode != WeightMode.CARDIO && st.setType != SetType.WARMUP)
                            (st.weightKg * st.reps * mult).toDouble() else 0.0
                    }
                }.toInt()
                val durMin = (((ws.session.finishedAt ?: ws.session.startedAt) - ws.session.startedAt) / 60000L).toInt().coerceAtLeast(1)

                ForgeCard(modifier = Modifier.clickable { inspectedSessionId = ws.session.id }) {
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
                                Text(ws.session.title, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = p.ink)
                                if (ws.session.isDeload) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(p.warning.copy(alpha = 0.18f))
                                            .padding(horizontal = 6.dp, vertical = 1.dp)
                                    ) {
                                        Text(s.coaching.deloadBadge, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = p.warning)
                                    }
                                }
                                ws.session.readinessScore?.let { rScore ->
                                    Text(
                                        text = s.coaching.readinessBadgeShort(rScore),
                                        fontSize = 10.sp,
                                        color = p.ink3,
                                        style = ForgeTheme.tabular
                                    )
                                }
                            }
                            Text(
                                text = s.progress.sessionRowMeta(fmt.format(Date(ws.session.startedAt)), durMin, doneSets),
                                fontSize = 11.sp,
                                color = p.ink3,
                                style = ForgeTheme.tabular
                            )
                            if (ws.session.notes.isNotBlank()) {
                                Text(
                                    text = ws.session.notes,
                                    fontSize = 11.sp,
                                    color = p.ink2,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(top = 2.dp)
                                )
                            }
                        }
                        Text(
                            text = "${WeightUnitConverter.formatTonnage(ton, unit)} $unitLabel",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = p.accent,
                            style = ForgeTheme.tabular
                        )
                    }
                }
            }
        }
    }

    val inspectedSession = inspectedSessionId?.let { id ->
        completedSessions.find { it.session.id == id }
    }
    if (inspectedSession != null) {
        SessionHistoryDetailSheet(
            vm = vm,
            session = inspectedSession,
            showRir = prefs.intensityMetric == IntensityMetric.RIR,
            weightUnit = unit,
            onRepeat = {
                vm.repeatCompletedWorkout(inspectedSession)
                inspectedSessionId = null
                onOpenWorkoutTab()
            },
            onDeleted = { inspectedSessionId = null },
            onDismiss = { inspectedSessionId = null }
        )
    }
}

private data class HistoryKeypadTarget(
    val exercise: ExerciseEntity,
    val setLog: SetLogEntity,
    val isWeight: Boolean,
    val stepKg: Float
)

@Composable
private fun KpiTile(title: String, value: String, sub: String, modifier: Modifier = Modifier) {
    val p = ForgeTheme.palette
    ForgeCard(modifier = modifier) {
        Text(title, fontSize = 11.sp, color = p.ink3)
        Text(value, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = p.ink, style = ForgeTheme.tabular, modifier = Modifier.padding(top = 2.dp))
        Text(sub, fontSize = 11.sp, color = p.ink2, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SessionHistoryDetailSheet(
    vm: AppViewModel,
    session: WorkoutSessionWithDetails,
    showRir: Boolean,
    weightUnit: WeightUnit,
    onRepeat: () -> Unit,
    onDeleted: () -> Unit,
    onDismiss: () -> Unit
) {
    val p = ForgeTheme.palette
    val s = ForgeTheme.strings
    val context = LocalContext.current
    val unitLabel = s.weightUnitShort(weightUnit)
    val fmt = remember { SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()) }
    var isEditing by remember(session.session.id) { mutableStateOf(false) }
    var showDeleteConfirm by remember(session.session.id) { mutableStateOf(false) }
    var sessionNoteText by remember(session.session.id, session.session.notes) { mutableStateOf(session.session.notes) }
    var keypadTarget by remember { mutableStateOf<HistoryKeypadTarget?>(null) }
    var rpeTarget by remember { mutableStateOf<Pair<ExerciseEntity, SetLogEntity>?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = p.surface,
        contentColor = p.ink
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 26.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(session.session.title, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = p.ink)
                    Text(fmt.format(Date(session.session.startedAt)), fontSize = 12.sp, color = p.ink3)
                }
                IconButton(onClick = { showDeleteConfirm = true }, modifier = Modifier.size(36.dp)) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = s.progress.deleteHistoryBtn,
                        tint = p.danger,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onRepeat,
                    modifier = Modifier.weight(1f).height(40.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = p.accent, contentColor = p.onAccent),
                    contentPadding = PaddingValues(horizontal = 12.dp)
                ) {
                    Icon(Icons.Rounded.Replay, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(s.progress.repeatWorkoutBtn, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = { isEditing = !isEditing },
                    modifier = Modifier.weight(1f).height(40.dp),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = null,
                        tint = if (isEditing) p.accent else p.ink,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (isEditing) s.progress.doneEditingBtn else s.progress.editHistoryBtn,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isEditing) p.accent else p.ink
                    )
                }
            }

            OutlinedButton(
                onClick = { vm.shareWorkoutCard(context, session.session.id) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(40.dp),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, p.accent.copy(alpha = 0.55f))
            ) {
                Icon(Icons.Rounded.Share, contentDescription = null, tint = p.accent, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(s.analytics.shareWorkoutCardBtn, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = p.accent)
            }

            if (isEditing) {
                OutlinedTextField(
                    value = sessionNoteText,
                    onValueChange = {
                        sessionNoteText = it
                        vm.updateSessionNotes(session.session.id, it)
                    },
                    label = { Text(s.progress.sessionNoteLabel) },
                    placeholder = { Text(s.progress.sessionNotePlaceholder, fontSize = 12.sp, color = p.ink3) },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 1,
                    maxLines = 3
                )
            } else if (session.session.notes.isNotBlank()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(p.surfaceElevated)
                        .border(0.8.dp, p.lineStrong, RoundedCornerShape(12.dp))
                        .padding(10.dp)
                ) {
                    Text(session.session.notes, fontSize = 12.sp, color = p.ink2, lineHeight = 17.sp)
                }
            }

            session.exercises.sortedBy { it.sessionExercise.orderIndex }.forEach { exItem ->
                HistoryExerciseCard(
                    exItem = exItem,
                    isEditing = isEditing,
                    showRir = showRir,
                    weightUnit = weightUnit,
                    stepKg = vm.resolveStep(exItem.exercise),
                    onUpdateExerciseNote = { vm.updateSessionExerciseNotes(exItem.sessionExercise.id, it) },
                    onUpdateSet = { st -> vm.updateHistorySet(st, exItem.exercise.id) },
                    onDeleteSet = { setId -> vm.deleteHistorySet(setId, exItem.exercise.id) },
                    onAddSet = {
                        val sorted = exItem.sets.sortedBy { it.setIndex }
                        vm.addHistorySet(exItem.sessionExercise.id, exItem.exercise.id, sorted.lastOrNull(), sorted.size)
                    },
                    onOpenKeypad = { setLog, isWeight, step ->
                        keypadTarget = HistoryKeypadTarget(exItem.exercise, setLog, isWeight, step)
                    },
                    onOpenRpe = { setLog -> rpeTarget = exItem.exercise to setLog }
                )
            }
        }
    }

    keypadTarget?.let { target ->
        val exTitle = s.exerciseName(target.exercise)
        GymKeypadBottomSheet(
            title = if (target.isWeight) s.workout.keypadWeightTitle(exTitle) else s.workout.keypadRepsTitle(exTitle),
            initialValue = if (target.isWeight) WeightUnitConverter.toDisplay(target.setLog.weightKg, weightUnit) else target.setLog.reps.toFloat(),
            isDecimal = target.isWeight,
            unitSuffix = if (target.isWeight) unitLabel else s.common.repsShort,
            stepDelta = if (target.isWeight) WeightUnitConverter.displayStep(target.stepKg, weightUnit) else 1f,
            onConfirm = { newVal ->
                val updated = if (target.isWeight) {
                    target.setLog.copy(weightKg = WeightUnitConverter.fromDisplay(newVal, weightUnit), isCompleted = true)
                } else {
                    target.setLog.copy(reps = newVal.toInt().coerceAtLeast(0), isCompleted = true)
                }
                vm.updateHistorySet(updated, target.exercise.id)
            },
            onDismiss = { keypadTarget = null }
        )
    }

    rpeTarget?.let { (ex, setLog) ->
        RpePickerBottomSheet(
            currentRpe = setLog.rpe,
            showRir = showRir,
            onSelect = { newRpe ->
                vm.updateHistorySet(setLog.copy(rpe = newRpe, isCompleted = true), ex.id)
            },
            onDismiss = { rpeTarget = null }
        )
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            containerColor = p.surface,
            title = { Text(s.progress.deleteSessionConfirmTitle, color = p.ink, fontWeight = FontWeight.SemiBold) },
            text = { Text(s.progress.deleteSessionConfirmBody, color = p.ink2) },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteConfirm = false
                    vm.deleteCompletedSession(session)
                    onDeleted()
                }) {
                    Text(s.progress.deleteHistoryBtn, color = p.danger, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text(s.common.cancel, color = p.ink)
                }
            }
        )
    }
}

@Composable
private fun HistoryExerciseCard(
    exItem: SessionExerciseWithDetails,
    isEditing: Boolean,
    showRir: Boolean,
    weightUnit: WeightUnit,
    stepKg: Float,
    onUpdateExerciseNote: (String) -> Unit,
    onUpdateSet: (SetLogEntity) -> Unit,
    onDeleteSet: (String) -> Unit,
    onAddSet: () -> Unit,
    onOpenKeypad: (SetLogEntity, Boolean, Float) -> Unit,
    onOpenRpe: (SetLogEntity) -> Unit
) {
    val p = ForgeTheme.palette
    val s = ForgeTheme.strings
    val unitLabel = s.weightUnitShort(weightUnit)
    var exNote by remember(exItem.sessionExercise.id, exItem.sessionExercise.notes) {
        mutableStateOf(exItem.sessionExercise.notes)
    }
    val visibleSets = remember(exItem.sets, isEditing) {
        val sorted = exItem.sets.sortedBy { it.setIndex }
        if (isEditing) sorted else sorted.filter { it.isCompleted }
    }

    ForgeCard(backgroundColor = p.surfaceElevated, borderColor = p.lineStrong) {
        Text(s.exerciseName(exItem.exercise), fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = p.ink)
        if (isEditing) {
            Spacer(Modifier.height(6.dp))
            OutlinedTextField(
                value = exNote,
                onValueChange = {
                    exNote = it
                    onUpdateExerciseNote(it)
                },
                placeholder = { Text(s.progress.exerciseNotePlaceholder, fontSize = 11.sp, color = p.ink3) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        } else if (exItem.sessionExercise.notes.isNotBlank()) {
            Text(
                text = s.templateNote(exItem.sessionExercise.notes),
                fontSize = 11.sp,
                color = p.ink3,
                modifier = Modifier.padding(top = 2.dp)
            )
        }

        Spacer(Modifier.height(6.dp))
        visibleSets.forEachIndexed { idx, st ->
            if (!isEditing) {
                val typePrefix = if (st.setType == SetType.WORKING) "${idx + 1}." else "${st.setType.shortLabel}."
                val rpeStr = st.rpe?.let { r ->
                    if (showRir) " @ RIR ${String.format("%.1f", RtsRpeEngine.rpeToRir(r))}"
                    else " @ RPE ${String.format("%.1f", r)}"
                }.orEmpty()
                val e1rm = if (st.setType != SetType.WARMUP) st.rpe?.let { RtsRpeEngine.calcE1RM(st.weightKg, st.reps, it) } else null
                val e1Str = e1rm?.let { " · e1RM ${WeightUnitConverter.formatValue(it, weightUnit)}" }.orEmpty()
                Text(
                    text = "$typePrefix ${WeightUnitConverter.formatValue(st.weightKg, weightUnit)} $unitLabel × ${st.reps}$rpeStr$e1Str",
                    fontSize = 12.sp,
                    color = if (st.setType == SetType.WARMUP) p.ink3 else p.ink2,
                    style = ForgeTheme.tabular
                )
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val badgeText = if (st.setType == SetType.WORKING) "${idx + 1}" else st.setType.shortLabel
                    val badgeColor = when (st.setType) {
                        SetType.WARMUP -> p.warning
                        SetType.DROPSET -> p.success
                        SetType.FAILURE -> p.danger
                        SetType.WORKING -> p.ink
                    }
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(p.surface)
                            .border(0.8.dp, p.lineStrong, RoundedCornerShape(8.dp))
                            .clickable {
                                val order = SetType.entries
                                val next = order[(order.indexOf(st.setType) + 1) % order.size]
                                onUpdateSet(st.copy(setType = next))
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(badgeText, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = badgeColor, style = ForgeTheme.tabular)
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(34.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(p.surface)
                            .border(0.8.dp, p.lineStrong, RoundedCornerShape(8.dp))
                            .clickable { onOpenKeypad(st, true, stepKg) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${WeightUnitConverter.formatValue(st.weightKg, weightUnit)} $unitLabel",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = p.ink,
                            style = ForgeTheme.tabular
                        )
                    }
                    Box(
                        modifier = Modifier
                            .weight(0.7f)
                            .height(34.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(p.surface)
                            .border(0.8.dp, p.lineStrong, RoundedCornerShape(8.dp))
                            .clickable { onOpenKeypad(st, false, 1f) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${st.reps} ${s.common.repsShort}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = p.ink,
                            style = ForgeTheme.tabular
                        )
                    }
                    Box(
                        modifier = Modifier
                            .weight(0.75f)
                            .height(34.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(p.surface)
                            .border(0.8.dp, p.lineStrong, RoundedCornerShape(8.dp))
                            .clickable { onOpenRpe(st) },
                        contentAlignment = Alignment.Center
                    ) {
                        val rpeLabel = st.rpe?.let { r ->
                            if (showRir) "RIR ${String.format("%.1f", RtsRpeEngine.rpeToRir(r))}"
                            else "@${String.format("%.1f", r)}"
                        } ?: "—"
                        Text(rpeLabel, fontSize = 11.sp, color = if (st.rpe != null) p.ink else p.ink3, style = ForgeTheme.tabular)
                    }
                    IconButton(onClick = { onDeleteSet(st.id) }, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Rounded.Close, contentDescription = s.common.removeContentDesc, tint = p.danger, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }

        if (isEditing) {
            Spacer(Modifier.height(4.dp))
            TextButton(onClick = onAddSet, contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp)) {
                Text(s.progress.addSetShortBtn, color = p.accent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun TrackerPane(
    vm: AppViewModel,
    completedSessions: List<WorkoutSessionWithDetails>,
    trackerDays: List<DailyTrackerEntity>,
    mealPresets: List<MealPresetEntity>,
    prefs: UserPreferences
) {
    val p = ForgeTheme.palette
    val s = ForgeTheme.strings
    val todayEpoch = remember { LocalDate.now().toEpochDay() }
    var selectedEpoch by remember { mutableLongStateOf(todayEpoch) }
    var showAddMealPresetDialog by remember { mutableStateOf(false) }

    val adaptiveReport = remember(trackerDays, prefs.trainTargetKcal, prefs.restTargetKcal, prefs.trainBaseTdee, prefs.restBaseTdee, todayEpoch) {
        AdaptiveTdeeEngine.evaluate(
            trackerDays = trackerDays,
            currentTrainTargetKcal = prefs.trainTargetKcal,
            currentRestTargetKcal = prefs.restTargetKcal,
            currentTrainBaseTdee = prefs.trainBaseTdee,
            currentRestBaseTdee = prefs.restBaseTdee,
            todayEpochDay = todayEpoch
        )
    }

    val trainingEpochDays = remember(completedSessions) {
        completedSessions.map {
            Instant.ofEpochMilli(it.session.startedAt).atZone(ZoneId.systemDefault()).toLocalDate().toEpochDay()
        }.toSet()
    }

    val daysRange = remember(todayEpoch) { ((todayEpoch - 14)..(todayEpoch + 6)).toList() }
    val dayMap = remember(trackerDays) { trackerDays.associateBy { it.epochDay } }
    val current = dayMap[selectedEpoch] ?: DailyTrackerEntity(epochDay = selectedEpoch)

    val isTrain = current.isTrainingDayOverride ?: (selectedEpoch in trainingEpochDays)
    val targetKcal = if (isTrain) prefs.trainTargetKcal else prefs.restTargetKcal
    val targetSteps = if (isTrain) prefs.trainTargetSteps else prefs.restTargetSteps
    val baseTdee = if (isTrain) prefs.trainBaseTdee else prefs.restBaseTdee

    val weightsMap = remember(trackerDays) {
        trackerDays.mapNotNull { d -> d.bodyWeightKg?.let { d.epochDay to it } }.toMap()
    }
    val latestW = remember(trackerDays, selectedEpoch, prefs.startWeightKg) {
        trackerDays.filter { it.epochDay <= selectedEpoch && it.bodyWeightKg != null }
            .maxByOrNull { it.epochDay }?.bodyWeightKg ?: prefs.startWeightKg
    }
    val trend5 = remember(weightsMap, selectedEpoch) {
        BodyMetricsEngine.calcMovingTrend(weightsMap, selectedEpoch, 5)
    }
    val summary = remember(current, latestW, targetKcal, baseTdee) {
        BodyMetricsEngine.calcNutritionSummary(
            proteinG = current.proteinG,
            fatG = current.fatG,
            carbsG = current.carbsG,
            steps = current.steps,
            bodyWeightKg = latestW,
            targetKcal = targetKcal,
            baseTdeeWithoutSteps = baseTdee
        )
    }

    var wTxt by remember(selectedEpoch, current.bodyWeightKg) { mutableStateOf(current.bodyWeightKg?.let { BarbellPlateSolver.formatWeightShort(it) } ?: "") }
    var stepsTxt by remember(selectedEpoch, current.steps) { mutableStateOf(current.steps?.toString() ?: "") }
    var pTxt by remember(selectedEpoch, current.proteinG) { mutableStateOf(current.proteinG?.toString() ?: "") }
    var fTxt by remember(selectedEpoch, current.fatG) { mutableStateOf(current.fatG?.toString() ?: "") }
    var cTxt by remember(selectedEpoch, current.carbsG) { mutableStateOf(current.carbsG?.toString() ?: "") }
    var sleepTxt by remember(selectedEpoch, current.sleepHours) { mutableStateOf(current.sleepHours?.toString() ?: "") }
    var waterTxt by remember(selectedEpoch, current.waterLiters) { mutableStateOf(current.waterLiters?.toString() ?: "") }
    var noteTxt by remember(selectedEpoch, current.note) { mutableStateOf(current.note) }

    fun pushUpdate(
        w: Float? = wTxt.replace(',', '.').toFloatOrNull(),
        st: Int? = stepsTxt.toIntOrNull(),
        pr: Int? = pTxt.toIntOrNull(),
        fa: Int? = fTxt.toIntOrNull(),
        ca: Int? = cTxt.toIntOrNull(),
        sl: Float? = sleepTxt.replace(',', '.').toFloatOrNull(),
        wa: Float? = waterTxt.replace(',', '.').toFloatOrNull(),
        no: String = noteTxt,
        trainOverride: Boolean? = current.isTrainingDayOverride
    ) {
        vm.saveTrackerDay(
            DailyTrackerEntity(
                epochDay = selectedEpoch,
                bodyWeightKg = w,
                proteinG = pr,
                fatG = fa,
                carbsG = ca,
                steps = st,
                sleepHours = sl,
                waterLiters = wa,
                isTrainingDayOverride = trainOverride,
                note = no
            )
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 116.dp)
    ) {
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(daysRange) { ep ->
                    val dt = LocalDate.ofEpochDay(ep)
                    val active = ep == selectedEpoch
                    val hasTrain = ep in trainingEpochDays
                    val wd = dt.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.forLanguageTag(s.language.localeTag))
                    Column(
                        modifier = Modifier
                            .width(54.dp)
                            .height(60.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (active) p.surfaceElevated else p.surface)
                            .border(1.dp, if (active) p.accent else p.line, RoundedCornerShape(12.dp))
                            .clickable { selectedEpoch = ep },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(wd, fontSize = 10.sp, color = p.ink3)
                        Text("${dt.dayOfMonth}.${dt.monthValue}", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = if (active) p.ink else p.ink2, style = ForgeTheme.tabular)
                        Box(modifier = Modifier.padding(top = 2.dp).size(5.dp).clip(CircleShape).background(if (hasTrain) p.accent else Color.Transparent))
                    }
                }
            }
        }

        item {
            val dt = LocalDate.ofEpochDay(selectedEpoch)
            ForgeCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("${dt.dayOfMonth}.${dt.monthValue}.${dt.year}", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = p.ink, style = ForgeTheme.tabular)
                        Text(s.progress.trackerGoalLine(targetKcal, targetSteps), fontSize = 11.sp, color = p.ink3, style = ForgeTheme.tabular)
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(9.dp))
                            .background(p.surfaceElevated)
                            .border(1.dp, p.lineStrong, RoundedCornerShape(9.dp))
                            .clickable { pushUpdate(trainOverride = !isTrain) }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = if (isTrain) s.progress.trainingDayBadge else s.progress.restDayBadge,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isTrain) p.accent else p.ink2
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    LabeledInput(s.progress.weightKgLabel, wTxt, "${BarbellPlateSolver.formatWeightShort(latestW)}", Modifier.weight(1f)) {
                        wTxt = it; pushUpdate(w = it.replace(',', '.').toFloatOrNull())
                    }
                    LabeledInput(s.progress.stepsLabel, stepsTxt, "$targetSteps", Modifier.weight(1f)) {
                        stepsTxt = it; pushUpdate(st = it.toIntOrNull())
                    }
                }

                Spacer(Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(38.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(p.surfaceElevated)
                        .border(1.dp, p.lineStrong, RoundedCornerShape(10.dp))
                        .clickable {
                            val next = (stepsTxt.toIntOrNull() ?: 0) + prefs.quickStepPreset
                            stepsTxt = next.toString()
                            vm.addQuickSteps(selectedEpoch, current, prefs.quickStepPreset)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(s.progress.quickStepsBtn(prefs.quickStepPreset), fontSize = 12.sp, fontWeight = FontWeight.Medium, color = p.accent)
                }

                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    LabeledInput(s.progress.proteinGLabel, pTxt, "${prefs.trainTargetP}", Modifier.weight(1f)) {
                        pTxt = it; pushUpdate(pr = it.toIntOrNull())
                    }
                    LabeledInput(s.progress.fatGLabel, fTxt, "${prefs.trainTargetF}", Modifier.weight(1f)) {
                        fTxt = it; pushUpdate(fa = it.toIntOrNull())
                    }
                    LabeledInput(s.progress.carbsGLabel, cTxt, "160", Modifier.weight(1f)) {
                        cTxt = it; pushUpdate(ca = it.toIntOrNull())
                    }
                }

                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    LabeledInput(s.progress.sleepHoursLabel, sleepTxt, "7.5", Modifier.weight(1f)) {
                        sleepTxt = it; pushUpdate(sl = it.replace(',', '.').toFloatOrNull())
                    }
                    LabeledInput(s.progress.waterLitersLabel, waterTxt, "2.5", Modifier.weight(1f)) {
                        waterTxt = it; pushUpdate(wa = it.replace(',', '.').toFloatOrNull())
                    }
                }

                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = noteTxt,
                    onValueChange = { noteTxt = it; pushUpdate(no = it) },
                    label = { Text(s.progress.feelingNoteLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MiniStatTile(
                        s.progress.statKcalTitle,
                        summary.kcal?.toString() ?: "—",
                        summary.diffKcal?.let { "${if (it > 0) "+" else ""}$it ${s.common.kcal}" } ?: "—",
                        if ((summary.diffKcal ?: 0) <= 120) p.accent else p.danger,
                        Modifier.weight(1f)
                    )
                    MiniStatTile(
                        s.progress.statTrend5dTitle,
                        trend5?.let { String.format("%.1f", it) } ?: "—",
                        summary.proteinPerKg?.let { "${String.format("%.1f", it)} ${s.common.g}/${s.common.kg}" } ?: s.progress.proteinFallbackSub,
                        p.ink2,
                        Modifier.weight(1f)
                    )
                    MiniStatTile(
                        s.progress.statDeficitTitle,
                        summary.estimatedDeficit?.toString() ?: "—",
                        summary.estimatedFatLossGrams?.let { s.progress.deficitFatSub(it) } ?: s.progress.deficitMinKcalSub,
                        if ((summary.estimatedDeficit ?: 0) >= 0) p.accent else p.ink2,
                        Modifier.weight(1f)
                    )
                }
            }
        }

        // Quick 1-Tap Meal Presets Card
        item {
            ForgeCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = s.analytics.mealPresetsTitle,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = p.ink
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(9.dp))
                            .background(p.accentSoft)
                            .border(0.8.dp, p.accent.copy(alpha = 0.5f), RoundedCornerShape(9.dp))
                            .clickable { showAddMealPresetDialog = true }
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = s.analytics.addMealPresetBtn,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = p.accent
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                if (mealPresets.isEmpty()) {
                    val starters = remember(s.language) { starterMealTemplates(s.language) }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(starters) { tmpl ->
                            val kcal = BodyMetricsEngine.calcKcal(tmpl.p, tmpl.f, tmpl.c)
                            Column(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(p.surfaceElevated)
                                    .border(0.8.dp, p.lineStrong, RoundedCornerShape(12.dp))
                                    .clickable {
                                        vm.saveMealPreset(tmpl.name, tmpl.p, tmpl.f, tmpl.c)
                                    }
                                    .padding(horizontal = 11.dp, vertical = 8.dp)
                            ) {
                                Text("+ ${tmpl.name}", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = p.ink)
                                Text(
                                    text = "$kcal ${s.common.kcal} · ${tmpl.p}/${tmpl.f}/${tmpl.c}",
                                    fontSize = 10.sp,
                                    color = p.ink3,
                                    style = ForgeTheme.tabular
                                )
                            }
                        }
                    }
                } else {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(mealPresets, key = { it.id }) { preset ->
                            val kcal = BodyMetricsEngine.calcKcal(preset.proteinG, preset.fatG, preset.carbsG)
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(p.surfaceElevated)
                                    .border(0.8.dp, p.lineStrong, RoundedCornerShape(12.dp))
                                    .clickable {
                                        vm.applyMealPresetToDay(selectedEpoch, current, preset)
                                    }
                                    .padding(start = 11.dp, top = 8.dp, bottom = 8.dp, end = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Column {
                                    Text(
                                        text = preset.name,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = p.ink,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "+$kcal ${s.common.kcal} · ${preset.proteinG}/${preset.fatG}/${preset.carbsG}",
                                        fontSize = 10.sp,
                                        color = p.accent,
                                        style = ForgeTheme.tabular
                                    )
                                }
                                IconButton(
                                    onClick = { vm.deleteMealPreset(preset.id) },
                                    modifier = Modifier.size(22.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = s.common.removeContentDesc,
                                        tint = p.ink3,
                                        modifier = Modifier.size(13.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Adaptive TDEE Recommendation Card
        item {
            val unit = prefs.weightUnit
            val unitLabel = s.weightUnitShort(unit)
            ForgeCard(borderColor = if (adaptiveReport.hasEnoughData && adaptiveReport.suggestedDeltaKcal != 0) p.accent.copy(alpha = 0.5f) else null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = p.accent,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = s.analytics.adaptiveTdeeTitle,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = p.ink
                    )
                }
                Spacer(Modifier.height(6.dp))
                if (!adaptiveReport.hasEnoughData) {
                    val progressDays = minOf(adaptiveReport.loggedIntakeDays, adaptiveReport.weighInsCount)
                    Text(
                        text = s.analytics.adaptiveTdeeNotEnoughData(progressDays, adaptiveReport.minRequiredDays),
                        fontSize = 12.sp,
                        color = p.ink2
                    )
                } else {
                    val dispDelta = WeightUnitConverter.toDisplay(adaptiveReport.weightChangeKg, unit)
                    val dwStr = String.format(
                        Locale.US,
                        "%s%.1f %s",
                        if (dispDelta > 0.05f) "+" else "",
                        dispDelta,
                        unitLabel
                    )
                    Text(
                        text = s.analytics.adaptiveTdeeRealLine(
                            adaptiveReport.estimatedRealTdee,
                            adaptiveReport.avgIntakeKcal,
                            dwStr
                        ),
                        fontSize = 12.sp,
                        color = p.ink2,
                        style = ForgeTheme.tabular
                    )
                    Spacer(Modifier.height(8.dp))
                    if (adaptiveReport.suggestedDeltaKcal == 0) {
                        Text(
                            text = s.analytics.adaptiveTdeeOnTrack,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = p.accent
                        )
                    } else {
                        val deltaSigned = "${if (adaptiveReport.suggestedDeltaKcal > 0) "+" else ""}${adaptiveReport.suggestedDeltaKcal}"
                        Button(
                            onClick = { vm.applyAdaptiveTdee(adaptiveReport) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(40.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = p.accent, contentColor = p.onAccent)
                        ) {
                            Text(
                                text = s.analytics.adaptiveTdeeApplyBtn(deltaSigned),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAddMealPresetDialog) {
        AddMealPresetDialog(
            onSave = { name, pr, fa, ca ->
                vm.saveMealPreset(name, pr, fa, ca)
                showAddMealPresetDialog = false
            },
            onDismiss = { showAddMealPresetDialog = false }
        )
    }
}

private data class StarterMealTemplate(val name: String, val p: Int, val f: Int, val c: Int)

private fun starterMealTemplates(lang: AppLanguage): List<StarterMealTemplate> = when (lang) {
    AppLanguage.RU -> listOf(
        StarterMealTemplate("Протеин + банан", 30, 3, 30),
        StarterMealTemplate("Курица + рис", 42, 8, 60),
        StarterMealTemplate("Овсянка + 3 яйца", 28, 18, 45)
    )
    AppLanguage.EN -> listOf(
        StarterMealTemplate("Whey + Banana", 30, 3, 30),
        StarterMealTemplate("Chicken & Rice", 42, 8, 60),
        StarterMealTemplate("Oats + 3 Eggs", 28, 18, 45)
    )
}

@Composable
private fun AddMealPresetDialog(
    onSave: (name: String, p: Int, f: Int, c: Int) -> Unit,
    onDismiss: () -> Unit
) {
    val p = ForgeTheme.palette
    val s = ForgeTheme.strings
    val starters = remember(s.language) { starterMealTemplates(s.language) }
    var name by remember { mutableStateOf("") }
    var pTxt by remember { mutableStateOf("") }
    var fTxt by remember { mutableStateOf("") }
    var cTxt by remember { mutableStateOf("") }

    val pv = pTxt.toIntOrNull() ?: 0
    val fv = fTxt.toIntOrNull() ?: 0
    val cv = cTxt.toIntOrNull() ?: 0
    val kcal = BodyMetricsEngine.calcKcal(pv, fv, cv)

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = p.surface,
        title = { Text(s.analytics.mealPresetDialogTitle, color = p.ink, fontWeight = FontWeight.SemiBold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(s.analytics.mealPresetNameLabel) },
                    placeholder = { Text(s.analytics.mealPresetNameHint, fontSize = 12.sp, color = p.ink3) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    LabeledInput(s.progress.proteinGLabel, pTxt, "30", Modifier.weight(1f)) { pTxt = it }
                    LabeledInput(s.progress.fatGLabel, fTxt, "10", Modifier.weight(1f)) { fTxt = it }
                    LabeledInput(s.progress.carbsGLabel, cTxt, "45", Modifier.weight(1f)) { cTxt = it }
                }
                if (kcal > 0) {
                    Text(
                        text = "= $kcal ${s.common.kcal}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = p.accent,
                        style = ForgeTheme.tabular
                    )
                }
                Text(s.analytics.mealPresetQuickTemplatesLabel, fontSize = 11.sp, color = p.ink3)
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    starters.forEach { tmpl ->
                        val tKcal = BodyMetricsEngine.calcKcal(tmpl.p, tmpl.f, tmpl.c)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(9.dp))
                                .background(p.surfaceElevated)
                                .clickable {
                                    name = tmpl.name
                                    pTxt = tmpl.p.toString()
                                    fTxt = tmpl.f.toString()
                                    cTxt = tmpl.c.toString()
                                }
                                .padding(horizontal = 10.dp, vertical = 7.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(tmpl.name, fontSize = 12.sp, color = p.ink)
                            Text(
                                "$tKcal ${s.common.kcal}",
                                fontSize = 11.sp,
                                color = p.ink3,
                                style = ForgeTheme.tabular
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank() && (pv > 0 || fv > 0 || cv > 0)) {
                        onSave(name, pv, fv, cv)
                    }
                },
                enabled = name.isNotBlank() && (pv > 0 || fv > 0 || cv > 0),
                colors = ButtonDefaults.buttonColors(containerColor = p.accent, contentColor = p.onAccent)
            ) { Text(s.common.save) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(s.common.cancel, color = p.ink2) }
        }
    )
}

@Composable
private fun LabeledInput(
    label: String,
    value: String,
    placeholder: String,
    modifier: Modifier = Modifier,
    onChange: (String) -> Unit
) {
    val p = ForgeTheme.palette
    Column(modifier = modifier) {
        Text(label, fontSize = 10.sp, color = p.ink3, modifier = Modifier.padding(bottom = 3.dp))
        CompactNumericBox(
            value = value,
            placeholder = placeholder,
            isDecimal = true,
            onValueChange = onChange,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun MiniStatTile(title: String, main: String, sub: String, subColor: Color, modifier: Modifier = Modifier) {
    val p = ForgeTheme.palette
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(p.surfaceElevated)
            .padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(title, fontSize = 10.sp, color = p.ink3)
        Text(main, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = p.ink, style = ForgeTheme.tabular)
        Text(sub, fontSize = 10.sp, color = subColor, style = ForgeTheme.tabular)
    }
}

@Composable
private fun MeasurementsPane(
    vm: AppViewModel,
    measurements: List<BodyMeasurementEntity>,
    trackerDays: List<DailyTrackerEntity>,
    progressPhotos: List<ProgressPhotoEntity>,
    prefs: UserPreferences
) {
    val p = ForgeTheme.palette
    val s = ForgeTheme.strings
    var showAddDialog by remember { mutableStateOf(false) }

    val latestW = remember(trackerDays, prefs.startWeightKg) {
        trackerDays.sortedByDescending { it.epochDay }.firstOrNull { it.bodyWeightKg != null }?.bodyWeightKg
            ?: prefs.startWeightKg
    }
    val latestMeas = measurements.maxByOrNull { it.epochDay }
    val navy = remember(latestMeas, prefs.gender, prefs.heightCm, latestW) {
        if (latestMeas?.waistCm == null || latestMeas.neckCm == null) null
        else BodyMetricsEngine.calcUSNavyBodyFat(
            gender = prefs.gender,
            heightCm = prefs.heightCm,
            waistCm = latestMeas.waistCm,
            neckCm = latestMeas.neckCm,
            hipCm = latestMeas.hipCm,
            bodyWeightKg = latestW
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 116.dp)
    ) {
        item {
            ForgeCard(borderColor = p.accent.copy(alpha = 0.4f)) {
                Text(
                    text = s.progress.bodyCompHeader(s.enums.gender(prefs.gender)),
                    fontSize = 10.sp,
                    letterSpacing = 0.8.sp,
                    color = p.accent,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(8.dp))
                if (navy == null) {
                    Text(
                        text = if (prefs.gender == Gender.FEMALE) s.progress.navyFemaleHint else s.progress.navyMaleHint,
                        fontSize = 12.sp,
                        color = p.ink2
                    )
                } else {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        MiniStatTile(s.progress.statBodyFatPct, "${navy.bodyFatPct}%", s.progress.statHeightSub(prefs.heightCm.roundToInt()), p.ink3, Modifier.weight(1f))
                        MiniStatTile(s.progress.statLeanMass, "${navy.leanBodyMassKg} ${s.common.kg}", "LBM", p.accent, Modifier.weight(1f))
                        MiniStatTile(s.progress.statFatMass, "${navy.fatMassKg} ${s.common.kg}", s.progress.atWeightSub("$latestW"), p.ink3, Modifier.weight(1f))
                    }
                }
            }
        }

        item {
            ProgressPhotoSection(
                photos = progressPhotos,
                weightUnit = prefs.weightUnit,
                latestWeightKg = latestW.takeIf { it > 0f },
                latestBodyFatPct = navy?.bodyFatPct,
                onAddPhoto = { uri, pose, ep, w, bf ->
                    vm.importProgressPhoto(uri, pose, ep, w, bf)
                },
                onDeletePhoto = { vm.deleteProgressPhoto(it) }
            )
        }

        item {
            Button(
                onClick = { showAddDialog = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = p.accent, contentColor = p.onAccent)
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text(s.progress.addMeasurementBtn, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
        }

        items(measurements, key = { it.id }) { m ->
            val dt = LocalDate.ofEpochDay(m.epochDay)
            ForgeCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("${dt.dayOfMonth}.${dt.monthValue}.${dt.year} ${if (m.label.isNotBlank()) "· ${m.label}" else ""}", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = p.ink)
                    IconButton(onClick = { vm.deleteMeasurement(m.id) }, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = s.common.removeContentDesc, tint = p.danger, modifier = Modifier.size(16.dp))
                    }
                }
                Spacer(Modifier.height(6.dp))
                val parts = listOfNotNull(
                    m.waistCm?.let { "${s.progress.measWaist}: $it" },
                    m.chestCm?.let { "${s.progress.measChest}: $it" },
                    m.bicepsCm?.let { "${s.progress.measBiceps}: $it" },
                    m.thighCm?.let { "${s.progress.measThigh}: $it" },
                    m.neckCm?.let { "${s.progress.measNeck}: $it" },
                    m.hipCm?.let { "${s.progress.measHip}: $it" }
                )
                Text(parts.joinToString(" · ").ifEmpty { s.progress.noValues }, fontSize = 12.sp, color = p.ink2, style = ForgeTheme.tabular)
            }
        }
    }

    if (showAddDialog) {
        AddMeasurementDialog(
            isFemale = prefs.gender == Gender.FEMALE,
            onSave = { item ->
                vm.saveMeasurement(item)
                showAddDialog = false
            },
            onDismiss = { showAddDialog = false }
        )
    }
}

@Composable
private fun AddMeasurementDialog(
    isFemale: Boolean,
    onSave: (BodyMeasurementEntity) -> Unit,
    onDismiss: () -> Unit
) {
    val p = ForgeTheme.palette
    val s = ForgeTheme.strings
    var label by remember { mutableStateOf("") }
    var waist by remember { mutableStateOf("") }
    var chest by remember { mutableStateOf("") }
    var biceps by remember { mutableStateOf("") }
    var thigh by remember { mutableStateOf("") }
    var neck by remember { mutableStateOf("") }
    var hip by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = p.surface,
        title = { Text(s.progress.newMeasurementTitle, color = p.ink, fontWeight = FontWeight.SemiBold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(value = label, onValueChange = { label = it }, label = { Text(s.progress.measurementLabelHint) }, singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = waist, onValueChange = { waist = it }, label = { Text(s.progress.measWaist) }, modifier = Modifier.weight(1f), singleLine = true)
                    OutlinedTextField(value = neck, onValueChange = { neck = it }, label = { Text(s.progress.measNeck) }, modifier = Modifier.weight(1f), singleLine = true)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = chest, onValueChange = { chest = it }, label = { Text(s.progress.measChest) }, modifier = Modifier.weight(1f), singleLine = true)
                    OutlinedTextField(value = biceps, onValueChange = { biceps = it }, label = { Text(s.progress.measBiceps) }, modifier = Modifier.weight(1f), singleLine = true)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = thigh, onValueChange = { thigh = it }, label = { Text(s.progress.measThigh) }, modifier = Modifier.weight(1f), singleLine = true)
                    if (isFemale) {
                        OutlinedTextField(value = hip, onValueChange = { hip = it }, label = { Text(s.progress.measHip) }, modifier = Modifier.weight(1f), singleLine = true)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        BodyMeasurementEntity(
                            id = UUID.randomUUID().toString(),
                            epochDay = LocalDate.now().toEpochDay(),
                            label = label,
                            waistCm = waist.replace(',', '.').toFloatOrNull(),
                            chestCm = chest.replace(',', '.').toFloatOrNull(),
                            bicepsCm = biceps.replace(',', '.').toFloatOrNull(),
                            thighCm = thigh.replace(',', '.').toFloatOrNull(),
                            neckCm = neck.replace(',', '.').toFloatOrNull(),
                            hipCm = hip.replace(',', '.').toFloatOrNull()
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = p.accent, contentColor = p.onAccent)
            ) { Text(s.common.save) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(s.common.cancel, color = p.ink2) } }
    )
}
