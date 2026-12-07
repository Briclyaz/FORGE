package com.example.forge.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.forge.data.local.entity.ExerciseEntity
import com.example.forge.data.local.entity.GymProfileEntity
import com.example.forge.data.preferences.UserPreferences
import com.example.forge.domain.math.BarbellPlateSolver
import com.example.forge.domain.math.RtsRpeEngine
import com.example.forge.domain.math.WeightUnitConverter
import com.example.forge.domain.model.IntensityMetric
import com.example.forge.domain.model.WeightUnit
import com.example.forge.ui.AppViewModel
import com.example.forge.ui.components.BarbellVisualizerCard
import com.example.forge.ui.components.ExerciseTimerPane
import com.example.forge.ui.components.ForgeCard
import com.example.forge.ui.components.RpePickerBottomSheet
import com.example.forge.ui.components.SegmentedRow
import com.example.forge.ui.components.WarmupSetsList
import com.example.forge.ui.theme.ForgeTheme
import kotlin.math.roundToInt

@Composable
fun ToolsScreen(
    vm: AppViewModel,
    gymProfiles: List<GymProfileEntity>,
    activeGymProfile: GymProfileEntity?,
    exercises: List<ExerciseEntity>,
    prefs: UserPreferences,
    modifier: Modifier = Modifier
) {
    val s = ForgeTheme.strings
    val unit = prefs.weightUnit
    val unitLabel = s.weightUnitShort(unit)
    var subTab by remember { mutableIntStateOf(0) } // 0 = Plates, 1 = RPE/1RM, 2 = Exercise Timers

    val barDisplay = BarbellPlateSolver.formatWeightShort(
        WeightUnitConverter.displayBarbell(activeGymProfile?.barbellWeightKg ?: 20f, unit)
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SegmentedRow(
            items = listOf(
                s.tools.platesTab("$barDisplay $unitLabel"),
                s.tools.rpeTab,
                s.tools.timersTab
            ),
            selectedIndex = subTab,
            onSelect = { subTab = it }
        )

        when (subTab) {
            0 -> PlateCalculatorPane(
                vm = vm,
                gymProfiles = gymProfiles,
                activeGymProfile = activeGymProfile,
                exercises = exercises,
                weightUnit = unit
            )
            1 -> RpeCalculatorPane(
                vm = vm,
                activeGymProfile = activeGymProfile,
                prefs = prefs
            )
            else -> ExerciseTimerPane()
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PlateCalculatorPane(
    vm: AppViewModel,
    gymProfiles: List<GymProfileEntity>,
    activeGymProfile: GymProfileEntity?,
    exercises: List<ExerciseEntity>,
    weightUnit: WeightUnit
) {
    val p = ForgeTheme.palette
    val s = ForgeTheme.strings
    val unitLabel = s.weightUnitShort(weightUnit)
    val haptics = LocalHapticFeedback.current
    val bb = WeightUnitConverter.displayBarbell(activeGymProfile?.barbellWeightKg ?: 20f, weightUnit)
    val step = WeightUnitConverter.displayStep(activeGymProfile?.barbellStepKg ?: 2.5f, weightUnit)
    val plates = remember(activeGymProfile, weightUnit) {
        WeightUnitConverter.platesForUnit(vm.parseActivePlates(), weightUnit)
    }

    var reverseMode by remember { mutableIntStateOf(0) } // 0 = Target Weight -> Plates, 1 = Tap Plates -> Total
    var weightInput by remember(bb, weightUnit) {
        mutableStateOf(if (weightUnit == WeightUnit.LB) "185" else "85")
    }
    val manualPlates = remember(weightUnit) { mutableStateListOf<Float>() }

    val targetW = weightInput.replace(',', '.').toFloatOrNull() ?: bb
    val solved = remember(reverseMode, targetW, bb, plates, manualPlates.toList()) {
        if (reverseMode == 0) {
            BarbellPlateSolver.solveForTotalWeight(targetW, bb, plates)
        } else {
            BarbellPlateSolver.calcFromPlates(manualPlates.toList(), bb)
        }
    }
    val warmups = remember(solved.actualTotalKg, bb, step, plates) {
        BarbellPlateSolver.buildWarmupSets(solved.actualTotalKg, bb, step, plates)
    }

    val bench1RMDisplay = remember(exercises, weightUnit) {
        exercises.find { it.id == "bench" }?.let { vm.getEffective1RM(it) }?.let { WeightUnitConverter.toDisplay(it, weightUnit) }
    }
    val squat1RMDisplay = remember(exercises, weightUnit) {
        exercises.find { it.id == "squat" }?.let { vm.getEffective1RM(it) }?.let { WeightUnitConverter.toDisplay(it, weightUnit) }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 116.dp)
    ) {
        // Gym Profile Switcher
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(gymProfiles, key = { it.id }) { gp ->
                    FilterChipBox(s.gymProfileName(gp), gp.id == activeGymProfile?.id) {
                        vm.setActiveGymProfile(gp.id)
                    }
                }
            }
        }

        item {
            ForgeCard {
                SegmentedRow(
                    items = listOf(s.tools.modeTargetToPlates, s.tools.modeManualLoad),
                    selectedIndex = reverseMode,
                    onSelect = { reverseMode = it }
                )

                Spacer(Modifier.height(12.dp))

                if (reverseMode == 0) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(p.surfaceElevated)
                                .border(1.dp, p.lineStrong, RoundedCornerShape(12.dp))
                                .clickable {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    val next = (targetW - step).coerceAtLeast(bb)
                                    weightInput = BarbellPlateSolver.formatWeightShort(next)
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text("−", fontSize = 20.sp, color = p.ink)
                        }

                        CompactNumericBox(
                            value = weightInput,
                            placeholder = "85",
                            isDecimal = true,
                            onValueChange = { weightInput = it },
                            modifier = Modifier.weight(1f).height(44.dp)
                        )

                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(p.surfaceElevated)
                                .border(1.dp, p.lineStrong, RoundedCornerShape(12.dp))
                                .clickable {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    weightInput = BarbellPlateSolver.formatWeightShort(targetW + step)
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text("+", fontSize = 20.sp, color = p.ink)
                        }
                    }

                    Spacer(Modifier.height(10.dp))
                    val presets = if (weightUnit == WeightUnit.LB) {
                        listOf(95f, 135f, 185f, 205f, 225f, 275f, 315f)
                    } else {
                        listOf(40f, 60f, 80f, 85f, 92.5f, 100f, 117.5f, 140f)
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(presets) { preset ->
                            FilterChipBox(
                                label = BarbellPlateSolver.formatWeightShort(preset),
                                selected = kotlin.math.abs(targetW - preset) < 0.05f
                            ) {
                                weightInput = BarbellPlateSolver.formatWeightShort(preset)
                            }
                        }
                    }
                } else {
                    // Reverse Tap-to-Load Mode
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(s.tools.totalBarWeightLabel, fontSize = 11.sp, color = p.ink3)
                            Text(
                                text = "${BarbellPlateSolver.formatWeightShort(solved.actualTotalKg)} $unitLabel",
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = p.accent,
                                style = ForgeTheme.tabular
                            )
                        }
                        if (manualPlates.isNotEmpty()) {
                            TextButton(onClick = { manualPlates.clear() }) {
                                Text(s.tools.stripAllBtn, color = p.danger, fontSize = 12.sp)
                            }
                        }
                    }

                    Spacer(Modifier.height(6.dp))
                    Text(s.tools.tapPlateToAddHint, fontSize = 11.sp, color = p.ink2)
                    Spacer(Modifier.height(8.dp))

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        plates.forEach { spec ->
                            val currentCount = manualPlates.count { kotlin.math.abs(it - spec.weightKg) < 0.01f }
                            val canAdd = spec.maxPairs == null || currentCount < spec.maxPairs
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (canAdd) p.surfaceElevated else p.bg)
                                    .border(1.dp, if (canAdd) p.lineStrong else p.line, RoundedCornerShape(10.dp))
                                    .clickable(enabled = canAdd) {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        manualPlates.add(spec.weightKg)
                                    }
                                    .padding(horizontal = 12.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = "+${BarbellPlateSolver.formatWeightShort(spec.weightKg)} $unitLabel",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (canAdd) p.ink else p.ink3,
                                    style = ForgeTheme.tabular
                                )
                            }
                        }
                    }

                    if (manualPlates.isNotEmpty()) {
                        Spacer(Modifier.height(8.dp))
                        Text(s.tools.onSideTapToRemove, fontSize = 11.sp, color = p.ink3)
                        Spacer(Modifier.height(6.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            manualPlates.forEachIndexed { idx, w ->
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(p.accent.copy(alpha = 0.16f))
                                        .border(1.dp, p.accent, RoundedCornerShape(8.dp))
                                        .clickable { manualPlates.removeAt(idx) }
                                        .padding(horizontal = 9.dp, vertical = 5.dp)
                                ) {
                                    Text("${BarbellPlateSolver.formatWeightShort(w)} ×", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = p.accent)
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))
                BarbellVisualizerCard(plateLoad = solved, weightUnit = weightUnit)

                if (bench1RMDisplay != null || squat1RMDisplay != null) {
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        bench1RMDisplay?.let {
                            val pct = ((solved.actualTotalKg / it) * 100f).roundToInt()
                            Text(s.tools.bench1RmPct(pct), fontSize = 11.sp, color = p.ink2, style = ForgeTheme.tabular)
                        }
                        squat1RMDisplay?.let {
                            val pct = ((solved.actualTotalKg / it) * 100f).roundToInt()
                            Text(s.tools.squat1RmPct(pct), fontSize = 11.sp, color = p.ink2, style = ForgeTheme.tabular)
                        }
                    }
                }
            }
        }

        item {
            ForgeCard {
                WarmupSetsList(warmups = warmups, weightUnit = weightUnit)
            }
        }
    }
}

@Composable
private fun RpeCalculatorPane(
    vm: AppViewModel,
    activeGymProfile: GymProfileEntity?,
    prefs: UserPreferences
) {
    val p = ForgeTheme.palette
    val s = ForgeTheme.strings
    val unit = prefs.weightUnit
    val unitLabel = s.weightUnitShort(unit)
    val showRir = prefs.intensityMetric == IntensityMetric.RIR
    val step = WeightUnitConverter.displayStep(activeGymProfile?.barbellStepKg ?: 2.5f, unit)

    var calcWeight by remember(unit) { mutableStateOf(if (unit == WeightUnit.LB) "185" else "85") }
    var calcReps by remember { mutableStateOf("8") }
    var calcRpe by remember { mutableStateOf(8.0f) }
    var showRpeSheet by remember { mutableStateOf(false) }

    val wVal = calcWeight.replace(',', '.').toFloatOrNull() ?: 0f
    val rVal = (calcReps.toIntOrNull() ?: 8).coerceIn(1, 30)
    val e1rm = remember(wVal, rVal, calcRpe) { RtsRpeEngine.calcE1RM(wVal, rVal, calcRpe) }
    val pct = remember(rVal, calcRpe) { (RtsRpeEngine.lookupPct(rVal, calcRpe) * 1000f).roundToInt() / 10f }

    var targetReps by remember { mutableStateOf("5") }
    var targetRpe by remember { mutableStateOf(8.5f) }
    var showTargetRpeSheet by remember { mutableStateOf(false) }
    val recWeight = remember(e1rm, targetReps, targetRpe, step) {
        e1rm?.let { RtsRpeEngine.recommendWeight(it, targetReps.toIntOrNull() ?: 5, targetRpe, step) }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 116.dp)
    ) {
        item {
            ForgeCard {
                Text(s.tools.calcTitle, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = p.ink)
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Column(modifier = Modifier.weight(1f)) {
                        val wLbl = if (unit == WeightUnit.LB) s.tools.weightKgLabel.replace(s.common.kg, unitLabel) else s.tools.weightKgLabel
                        Text(wLbl, fontSize = 10.sp, color = p.ink3, modifier = Modifier.padding(bottom = 3.dp))
                        CompactNumericBox(calcWeight, if (unit == WeightUnit.LB) "185" else "85", true, { calcWeight = it }, Modifier.fillMaxWidth())
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(s.tools.repsLabel, fontSize = 10.sp, color = p.ink3, modifier = Modifier.padding(bottom = 3.dp))
                        CompactNumericBox(calcReps, "8", false, { calcReps = it }, Modifier.fillMaxWidth())
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(if (showRir) "RIR" else "RPE", fontSize = 10.sp, color = p.ink3, modifier = Modifier.padding(bottom = 3.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(38.dp)
                                .clip(RoundedCornerShape(9.dp))
                                .background(p.surfaceElevated)
                                .border(1.dp, p.lineStrong, RoundedCornerShape(9.dp))
                                .clickable { showRpeSheet = true },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = RtsRpeEngine.formatRpeOrRir(calcRpe, showRir),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = p.ink,
                                style = ForgeTheme.tabular
                            )
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(p.surfaceElevated)
                        .border(1.dp, p.lineStrong, RoundedCornerShape(12.dp))
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(s.tools.estimatedMaxTitle, fontSize = 12.sp, color = p.ink2)
                        Text(s.tools.pctOf1Rm("$pct"), fontSize = 11.sp, color = p.ink3, style = ForgeTheme.tabular)
                    }
                    Text(
                        text = e1rm?.let { "${BarbellPlateSolver.formatWeightShort(it)} $unitLabel" } ?: "—",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = p.accent,
                        style = ForgeTheme.tabular
                    )
                }

                if (e1rm != null) {
                    Spacer(Modifier.height(12.dp))
                    Text(s.tools.targetWorkWeightHint, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = p.ink2)
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        CompactNumericBox(targetReps, "5", false, { targetReps = it }, Modifier.weight(1f))
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(38.dp)
                                .clip(RoundedCornerShape(9.dp))
                                .background(p.surfaceElevated)
                                .border(1.dp, p.lineStrong, RoundedCornerShape(9.dp))
                                .clickable { showTargetRpeSheet = true },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(RtsRpeEngine.formatRpeOrRir(targetRpe, showRir), fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = p.ink)
                        }
                        Text(
                            text = recWeight?.let { "→ ${BarbellPlateSolver.formatWeightShort(it)} ${s.common.kg}" } ?: "—",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = p.accent,
                            style = ForgeTheme.tabular
                        )
                    }
                }
            }
        }

        if (e1rm != null) {
            item {
                val rows = remember(e1rm, step) { RtsRpeEngine.buildRepEstimateTable(e1rm, step) }
                ForgeCard {
                    Text(s.tools.predictedWeightsTitle, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = p.ink)
                    Spacer(Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp)) {
                        Text(s.tools.colReps, fontSize = 10.sp, color = p.ink3, modifier = Modifier.weight(1f))
                        Text("RPE 10", fontSize = 10.sp, color = p.ink3, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                        Text("RPE 9", fontSize = 10.sp, color = p.ink3, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                        Text("RPE 8", fontSize = 10.sp, color = p.ink3, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                        Text("RPE 7", fontSize = 10.sp, color = p.ink3, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                    }
                    rows.forEach { row ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(0.5.dp, p.line)
                                .padding(vertical = 6.dp)
                        ) {
                            Text("${row.reps}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = p.ink, modifier = Modifier.weight(1f), style = ForgeTheme.tabular)
                            Text(BarbellPlateSolver.formatWeightShort(row.weightAtRpe10), fontSize = 12.sp, color = p.ink2, modifier = Modifier.weight(1f), textAlign = TextAlign.Center, style = ForgeTheme.tabular)
                            Text(BarbellPlateSolver.formatWeightShort(row.weightAtRpe9), fontSize = 12.sp, color = p.ink2, modifier = Modifier.weight(1f), textAlign = TextAlign.Center, style = ForgeTheme.tabular)
                            Text(BarbellPlateSolver.formatWeightShort(row.weightAtRpe8), fontSize = 12.sp, color = p.accent, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f), textAlign = TextAlign.Center, style = ForgeTheme.tabular)
                            Text(BarbellPlateSolver.formatWeightShort(row.weightAtRpe7), fontSize = 12.sp, color = p.ink2, modifier = Modifier.weight(1f), textAlign = TextAlign.Center, style = ForgeTheme.tabular)
                        }
                    }
                }
            }
        }
    }

    if (showRpeSheet) {
        RpePickerBottomSheet(calcRpe, showRir, { it?.let { calcRpe = it } }, { showRpeSheet = false })
    }
    if (showTargetRpeSheet) {
        RpePickerBottomSheet(targetRpe, showRir, { it?.let { targetRpe = it } }, { showTargetRpeSheet = false })
    }
}
