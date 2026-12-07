package com.example.forge.ui.components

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.forge.domain.model.ExerciseTimerMode
import com.example.forge.service.ExerciseTimerController
import com.example.forge.service.IntervalPhase
import com.example.forge.ui.theme.ForgeTheme

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExerciseTimerPane(
    bottomPaddingDp: Int = 116
) {
    val p = ForgeTheme.palette
    val s = ForgeTheme.strings
    val c = s.coaching
    val context = LocalContext.current
    val timer by ExerciseTimerController.state.collectAsState()

    val phaseColor = when (timer.phase) {
        IntervalPhase.WORK -> p.accent
        IntervalPhase.REST -> p.success
        IntervalPhase.DONE -> p.warning
    }
    val phaseLabel = when (timer.phase) {
        IntervalPhase.WORK -> c.timerPhaseWork
        IntervalPhase.REST -> c.timerPhaseRest
        IntervalPhase.DONE -> c.timerPhaseDone
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = bottomPaddingDp.dp)
    ) {
        item {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ExerciseTimerMode.entries.forEach { mode ->
                    val selected = timer.mode == mode
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(11.dp))
                            .background(if (selected) p.accentSoft else p.surface)
                            .border(1.dp, if (selected) p.accent else p.lineStrong, RoundedCornerShape(11.dp))
                            .clickable { ExerciseTimerController.selectMode(mode) }
                            .padding(horizontal = 12.dp, vertical = 7.dp)
                    ) {
                        Text(
                            text = c.exerciseTimerModeName(mode),
                            fontSize = 12.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) p.accent else p.ink2
                        )
                    }
                }
            }
        }

        item {
            ForgeCard(borderColor = if (timer.isRunning) phaseColor.copy(alpha = 0.65f) else null) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (timer.mode != ExerciseTimerMode.STOPWATCH) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(phaseColor.copy(alpha = 0.16f))
                                .padding(horizontal = 10.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = phaseLabel,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.9.sp,
                                color = phaseColor
                            )
                        }
                    }

                    Text(
                        text = timer.formattedTime,
                        fontSize = 52.sp,
                        fontWeight = FontWeight.Bold,
                        color = p.ink,
                        style = ForgeTheme.tabular
                    )

                    if (timer.mode == ExerciseTimerMode.EMOM || timer.mode == ExerciseTimerMode.TABATA) {
                        Text(
                            text = c.timerRoundLine(timer.currentRound, timer.totalRounds),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = p.ink2,
                            style = ForgeTheme.tabular
                        )
                    } else if (timer.mode == ExerciseTimerMode.AMRAP) {
                        Text(
                            text = c.timerAmrapRounds(timer.amrapRounds),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = p.accent,
                            style = ForgeTheme.tabular
                        )
                    }

                    LinearProgressIndicator(
                        progress = { timer.progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = phaseColor,
                        trackColor = p.surfaceElevated
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { ExerciseTimerController.toggleRun(context) },
                            modifier = Modifier.weight(1f).height(46.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = p.accent, contentColor = p.onAccent)
                        ) {
                            Icon(
                                imageVector = if (timer.isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (timer.isRunning) s.timer.pauseBtn else s.timer.startBtn,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                        OutlinedButton(
                            onClick = { ExerciseTimerController.reset() },
                            modifier = Modifier.height(46.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = null, tint = p.ink2, modifier = Modifier.size(18.dp))
                        }
                    }

                    if (timer.mode == ExerciseTimerMode.AMRAP) {
                        OutlinedButton(
                            onClick = { ExerciseTimerController.incrementAmrapRound(1) },
                            modifier = Modifier.fillMaxWidth().height(42.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, tint = p.accent, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(c.timerAddRoundBtn, color = p.accent, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }
                }
            }
        }

        // Quick configuration presets for the active timer mode
        if (timer.mode == ExerciseTimerMode.COUNTDOWN) {
            item {
                ForgeCard {
                    Text(c.timerDurationSecLabel, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = p.ink2)
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                        listOf(30, 45, 60, 90, 120).forEach { sec ->
                            TimerPresetChip("${sec}s", timer.targetSeconds == sec, Modifier.weight(1f)) {
                                ExerciseTimerController.configureCountdown(sec)
                            }
                        }
                    }
                }
            }
        } else if (timer.mode == ExerciseTimerMode.AMRAP) {
            item {
                ForgeCard {
                    Text(c.timerDurationSecLabel, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = p.ink2)
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                        listOf(5, 8, 10, 12, 15).forEach { min ->
                            TimerPresetChip("${min}m", timer.targetSeconds == min * 60, Modifier.weight(1f)) {
                                ExerciseTimerController.configureCountdown(min * 60)
                            }
                        }
                    }
                }
            }
        } else if (timer.mode == ExerciseTimerMode.EMOM) {
            item {
                ForgeCard {
                    Text(c.timerRoundsLabel, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = p.ink2)
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                        listOf(6, 8, 10, 12, 15).forEach { r ->
                            TimerPresetChip("${r}×60s", timer.totalRounds == r && timer.workSeconds == 60, Modifier.weight(1f)) {
                                ExerciseTimerController.configureIntervals(60, 0, r)
                            }
                        }
                    }
                }
            }
        } else if (timer.mode == ExerciseTimerMode.TABATA) {
            item {
                ForgeCard {
                    Text("${c.timerWorkSecLabel} / ${c.timerRestSecLabel} / ${c.timerRoundsLabel}", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = p.ink2)
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                        listOf(
                            Triple(20, 10, 8),
                            Triple(30, 15, 8),
                            Triple(40, 20, 6)
                        ).forEach { (w, r, cnt) ->
                            val selected = timer.workSeconds == w && timer.restSeconds == r && timer.totalRounds == cnt
                            TimerPresetChip("${w}/${r}×${cnt}", selected, Modifier.weight(1f)) {
                                ExerciseTimerController.configureIntervals(w, r, cnt)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TimerPresetChip(
    label: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val p = ForgeTheme.palette
    Box(
        modifier = modifier
            .height(36.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) p.accentSoft else p.surfaceElevated)
            .border(0.9.dp, if (selected) p.accent else p.lineStrong, RoundedCornerShape(10.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) p.accent else p.ink2,
            style = ForgeTheme.tabular
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExerciseTimerBottomSheet(
    onDismiss: () -> Unit
) {
    val p = ForgeTheme.palette
    val c = ForgeTheme.strings.coaching
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = p.bg,
        contentColor = p.ink
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .height(480.dp)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(c.exerciseTimerTitle, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = p.ink)
            ExerciseTimerPane(bottomPaddingDp = 24)
        }
    }
}
