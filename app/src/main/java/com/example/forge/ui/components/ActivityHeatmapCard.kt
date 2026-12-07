package com.example.forge.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.forge.data.local.entity.DailyTrackerEntity
import com.example.forge.data.local.entity.ExerciseEntity
import com.example.forge.data.local.entity.ProgramWithDays
import com.example.forge.data.local.entity.WorkoutSessionWithDetails
import com.example.forge.domain.math.ComparisonWindow
import com.example.forge.domain.math.WeightUnitConverter
import com.example.forge.domain.math.WorkoutAnalyticsEngine
import com.example.forge.domain.model.WeightUnit
import com.example.forge.ui.theme.ForgeTheme
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale
import kotlin.math.abs

@Composable
fun ActivityHeatmapCard(
    completedSessions: List<WorkoutSessionWithDetails>,
    activeProgram: ProgramWithDays?,
    weightUnit: WeightUnit,
    onOpenSession: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val p = ForgeTheme.palette
    val s = ForgeTheme.strings
    val today = remember { LocalDate.now() }
    val todayEpoch = remember(today) { today.toEpochDay() }
    val dateFmt = remember { DateTimeFormatter.ofPattern("dd.MM.yyyy") }
    val locale = remember(s.language) { Locale.forLanguageTag(s.language.localeTag) }

    val weeklyTarget = remember(activeProgram) {
        WorkoutAnalyticsEngine.inferWeeklyTargetDays(activeProgram)
    }
    val streak = remember(completedSessions, weeklyTarget, today) {
        WorkoutAnalyticsEngine.computeWeeklyStreak(completedSessions, weeklyTarget, today)
    }
    val cells = remember(completedSessions, today) {
        WorkoutAnalyticsEngine.buildActivityHeatmap(completedSessions, weeksCount = 16, today = today)
    }
    val sessionsByDay = remember(completedSessions) {
        completedSessions.groupBy { WorkoutAnalyticsEngine.sessionEpochDay(it.session.startedAt) }
    }

    var selectedEpoch by remember(cells) {
        val lastActive = cells.lastOrNull { it.sessionCount > 0 }?.epochDay
        mutableStateOf(lastActive ?: todayEpoch)
    }
    val selectedCell = cells.find { it.epochDay == selectedEpoch }
    val selectedDaySessions = sessionsByDay[selectedEpoch].orEmpty()

    val weeks = remember(cells) { cells.chunked(7) }
    val dayInitials = remember(locale) {
        listOf(
            DayOfWeek.MONDAY,
            DayOfWeek.TUESDAY,
            DayOfWeek.WEDNESDAY,
            DayOfWeek.THURSDAY,
            DayOfWeek.FRIDAY,
            DayOfWeek.SATURDAY,
            DayOfWeek.SUNDAY
        ).map { it.getDisplayName(TextStyle.NARROW, locale).uppercase(locale) }
    }

    ForgeCard(modifier = modifier) {
        Text(
            text = s.analytics.activityHeatmapTitle,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = p.ink
        )
        Spacer(Modifier.height(8.dp))

        // Smart Weekly Streak pills
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            StreakPill(
                label = s.analytics.streakCurrentLabel(streak.currentStreakWeeks),
                highlighted = streak.currentStreakWeeks > 0,
                showFlame = streak.currentStreakWeeks > 0,
                modifier = Modifier.weight(1f)
            )
            StreakPill(
                label = s.analytics.streakBestLabel(streak.bestStreakWeeks),
                highlighted = false,
                showFlame = false,
                modifier = Modifier.weight(1f)
            )
            StreakPill(
                label = s.analytics.streakThisWeekLabel(streak.thisWeekDone, streak.weeklyTargetDays),
                highlighted = streak.thisWeekDone >= streak.weeklyTargetDays,
                showFlame = false,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(Modifier.height(12.dp))

        // 16-week Mon..Sun matrix fitted cleanly across screen width
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(3.dp),
            verticalAlignment = Alignment.Top
        ) {
            Column(
                modifier = Modifier.width(14.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                dayInitials.forEachIndexed { rowIdx, ch ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        if (rowIdx == 0 || rowIdx == 2 || rowIdx == 4 || rowIdx == 6) {
                            Text(
                                text = ch,
                                fontSize = 8.sp,
                                color = p.ink3,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }

            weeks.forEach { weekCells ->
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    weekCells.forEach { cell ->
                        val isFuture = cell.epochDay > todayEpoch
                        val isSelected = cell.epochDay == selectedEpoch
                        val isToday = cell.epochDay == todayEpoch
                        val cellColor = when {
                            isFuture -> p.surfaceElevated.copy(alpha = 0.28f)
                            cell.intensityLevel == 0 -> p.surfaceElevated
                            cell.intensityLevel == 1 -> p.accent.copy(alpha = 0.36f)
                            cell.intensityLevel == 2 -> p.accent.copy(alpha = 0.68f)
                            else -> p.accent
                        }
                        val borderColor = when {
                            isSelected -> p.ink
                            isToday -> p.ink3
                            else -> Color.Transparent
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(4.dp))
                                .background(cellColor)
                                .then(
                                    if (borderColor != Color.Transparent) {
                                        Modifier.border(1.dp, borderColor, RoundedCornerShape(4.dp))
                                    } else {
                                        Modifier
                                    }
                                )
                                .clickable(enabled = !isFuture) {
                                    selectedEpoch = cell.epochDay
                                }
                        )
                    }
                }
            }
        }

        // Selected day details strip
        if (selectedCell != null) {
            Spacer(Modifier.height(10.dp))
            val dtStr = LocalDate.ofEpochDay(selectedCell.epochDay).format(dateFmt)
            val unitLabel = s.weightUnitShort(weightUnit)
            val detailLine = if (selectedCell.sessionCount == 0) {
                "$dtStr · ${s.analytics.heatmapRestDay}"
            } else {
                val tonStr = "${WeightUnitConverter.formatTonnage(selectedCell.tonnageKg, weightUnit)} $unitLabel"
                s.analytics.heatmapSelectedDayLine(dtStr, selectedCell.sessionCount, tonStr)
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(p.surfaceElevated)
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = detailLine,
                    fontSize = 11.sp,
                    color = if (selectedCell.sessionCount > 0) p.ink else p.ink3,
                    style = ForgeTheme.tabular,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                val firstSess = selectedDaySessions.firstOrNull()
                if (firstSess != null) {
                    Spacer(Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(p.accentSoft)
                            .clickable { onOpenSession(firstSess.session.id) }
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = s.analytics.heatmapOpenSessionBtn,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = p.accent
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StreakPill(
    label: String,
    highlighted: Boolean,
    showFlame: Boolean,
    modifier: Modifier = Modifier
) {
    val p = ForgeTheme.palette
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (highlighted) p.accentSoft else p.surfaceElevated)
            .border(
                0.8.dp,
                if (highlighted) p.accent.copy(alpha = 0.5f) else p.line,
                RoundedCornerShape(10.dp)
            )
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        if (showFlame) {
            Icon(
                imageVector = Icons.Rounded.LocalFireDepartment,
                contentDescription = null,
                tint = p.accent,
                modifier = Modifier.size(13.dp)
            )
            Spacer(Modifier.width(3.dp))
        }
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (highlighted) p.accent else p.ink2,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = ForgeTheme.tabular
        )
    }
}

@Composable
fun PeriodComparisonCard(
    completedSessions: List<WorkoutSessionWithDetails>,
    trackerDays: List<DailyTrackerEntity>,
    exercisesById: Map<String, ExerciseEntity>,
    weightUnit: WeightUnit,
    modifier: Modifier = Modifier
) {
    val p = ForgeTheme.palette
    val s = ForgeTheme.strings
    val unitLabel = s.weightUnitShort(weightUnit)
    var windowIdx by remember { mutableIntStateOf(0) }
    val window = if (windowIdx == 0) ComparisonWindow.ROLLING_28D else ComparisonWindow.CALENDAR_MONTH

    val report = remember(completedSessions, trackerDays, window) {
        WorkoutAnalyticsEngine.comparePeriods(
            completedSessions = completedSessions,
            trackerDays = trackerDays,
            window = window
        )
    }

    ForgeCard(modifier = modifier) {
        Text(
            text = s.analytics.periodCompareTitle,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = p.ink
        )
        Spacer(Modifier.height(8.dp))
        SegmentedRow(
            items = listOf(s.analytics.periodWindow28d, s.analytics.periodWindowMonth),
            selectedIndex = windowIdx,
            onSelect = { windowIdx = it }
        )
        Spacer(Modifier.height(10.dp))

        val workoutsDelta = report.currentWorkouts - report.previousWorkouts
        val setsDelta = report.currentSets - report.previousSets
        val tonnageDeltaKg = report.currentTonnageKg - report.previousTonnageKg
        val bwDeltaKg = if (report.avgBodyWeightCurrentKg != null && report.avgBodyWeightPreviousKg != null) {
            report.avgBodyWeightCurrentKg - report.avgBodyWeightPreviousKg
        } else null

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ComparisonMetricTile(
                    label = s.analytics.periodWorkoutsLabel,
                    value = "${report.currentWorkouts}",
                    deltaText = formatSignedInt(workoutsDelta),
                    deltaColor = deltaColor(workoutsDelta.toFloat(), p.accent, p.danger, p.ink3),
                    modifier = Modifier.weight(1f)
                )
                ComparisonMetricTile(
                    label = s.analytics.periodTonnageLabel,
                    value = "${WeightUnitConverter.formatTonnage(report.currentTonnageKg, weightUnit)} $unitLabel",
                    deltaText = formatSignedTonnage(tonnageDeltaKg, weightUnit, unitLabel),
                    deltaColor = deltaColor(tonnageDeltaKg.toFloat(), p.accent, p.danger, p.ink3),
                    modifier = Modifier.weight(1f)
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ComparisonMetricTile(
                    label = s.analytics.periodSetsLabel,
                    value = "${report.currentSets}",
                    deltaText = formatSignedInt(setsDelta),
                    deltaColor = deltaColor(setsDelta.toFloat(), p.accent, p.danger, p.ink3),
                    modifier = Modifier.weight(1f)
                )
                ComparisonMetricTile(
                    label = s.analytics.periodAvgWeightLabel,
                    value = report.avgBodyWeightCurrentKg?.let {
                        "${WeightUnitConverter.formatValue(it, weightUnit)} $unitLabel"
                    } ?: "—",
                    deltaText = bwDeltaKg?.let { d ->
                        val disp = WeightUnitConverter.toDisplay(d, weightUnit)
                        val sign = if (disp > 0.05f) "+" else ""
                        String.format(Locale.US, "%s%.1f %s", sign, disp, unitLabel)
                    } ?: "—",
                    deltaColor = p.ink2,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        if (report.topE1rmGains.isNotEmpty()) {
            Spacer(Modifier.height(10.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.TrendingUp,
                    contentDescription = null,
                    tint = p.accent,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = s.analytics.periodTopGainsHeader,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = p.ink2
                )
            }
            Spacer(Modifier.height(6.dp))
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                report.topE1rmGains.forEach { gain ->
                    val exName = exercisesById[gain.exerciseId]?.let { s.exerciseName(it) } ?: gain.exerciseId
                    val prevStr = WeightUnitConverter.formatValue(gain.previousE1rmKg, weightUnit)
                    val curStr = WeightUnitConverter.formatValue(gain.currentE1rmKg, weightUnit)
                    val deltaDisp = WeightUnitConverter.toDisplay(gain.deltaKg, weightUnit)
                    val deltaStr = String.format(
                        Locale.US,
                        "%s%.1f %s",
                        if (deltaDisp > 0f) "+" else "",
                        deltaDisp,
                        unitLabel
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(p.surfaceElevated)
                            .padding(horizontal = 10.dp, vertical = 7.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = exName,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = p.ink,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "$prevStr → $curStr $unitLabel",
                                fontSize = 10.sp,
                                color = p.ink3,
                                style = ForgeTheme.tabular
                            )
                        }
                        Text(
                            text = deltaStr,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (gain.deltaKg >= 0f) p.accent else p.danger,
                            style = ForgeTheme.tabular
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ComparisonMetricTile(
    label: String,
    value: String,
    deltaText: String,
    deltaColor: Color,
    modifier: Modifier = Modifier
) {
    val p = ForgeTheme.palette
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(p.surfaceElevated)
            .padding(horizontal = 10.dp, vertical = 9.dp)
    ) {
        Text(label, fontSize = 10.sp, color = p.ink3, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Spacer(Modifier.height(2.dp))
        Text(
            text = value,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = p.ink,
            style = ForgeTheme.tabular,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = deltaText,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            color = deltaColor,
            style = ForgeTheme.tabular
        )
    }
}

private fun formatSignedInt(delta: Int): String = when {
    delta > 0 -> "+$delta"
    delta < 0 -> "$delta"
    else -> "0"
}

private fun formatSignedTonnage(deltaKg: Int, unit: WeightUnit, unitLabel: String): String {
    if (deltaKg == 0) return "0 $unitLabel"
    val sign = if (deltaKg > 0) "+" else "-"
    val mag = WeightUnitConverter.formatTonnage(abs(deltaKg), unit)
    return "$sign$mag $unitLabel"
}

private fun deltaColor(delta: Float, pos: Color, neg: Color, neutral: Color): Color = when {
    delta > 0.01f -> pos
    delta < -0.01f -> neg
    else -> neutral
}
