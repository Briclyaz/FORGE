package com.example.forge.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.forge.domain.math.BarbellPlateSolver
import com.example.forge.domain.math.RtsRpeEngine
import com.example.forge.service.RestTimerState
import com.example.forge.ui.theme.ForgeTheme
import kotlin.math.abs
import kotlin.math.round

@Composable
fun ForgeCard(
    modifier: Modifier = Modifier,
    borderColor: Color? = null,
    backgroundColor: Color = ForgeTheme.palette.surface,
    content: @Composable ColumnScope.() -> Unit
) {
    val p = ForgeTheme.palette
    val borderBrush = if (borderColor != null) {
        Brush.verticalGradient(listOf(borderColor, borderColor.copy(alpha = 0.45f)))
    } else {
        Brush.verticalGradient(listOf(p.specularTop, p.line))
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = backgroundColor,
        border = BorderStroke(0.8.dp, borderBrush)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            content = content
        )
    }
}

@Composable
fun SegmentedRow(
    items: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val p = ForgeTheme.palette
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(p.surface)
            .border(0.8.dp, Brush.verticalGradient(listOf(p.specularTop, p.line)), RoundedCornerShape(16.dp))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        items.forEachIndexed { idx, label ->
            val selected = idx == selectedIndex
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (selected) p.surfaceElevated else Color.Transparent)
                    .then(
                        if (selected) Modifier.border(
                            0.8.dp,
                            Brush.verticalGradient(listOf(p.specularTop, p.lineStrong)),
                            RoundedCornerShape(12.dp)
                        ) else Modifier
                    )
                    .clickable { onSelect(idx) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    color = if (selected) p.ink else p.ink3,
                    fontSize = 12.sp,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun RestTimerFloatingPanel(
    state: RestTimerState,
    onToggleRun: () -> Unit,
    onAdjust: (Int) -> Unit,
    onPreset: (Int) -> Unit,
    onReset: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val p = ForgeTheme.palette
    val s = ForgeTheme.strings
    val haptics = LocalHapticFeedback.current
    val animatedProgress by animateFloatAsState(
        targetValue = state.progress,
        animationSpec = tween(durationMillis = 320, easing = LinearEasing),
        label = "timer_progress"
    )
    val borderColor by animateColorAsState(
        targetValue = if (state.isRunning) p.accent.copy(alpha = 0.7f) else p.lineStrong,
        animationSpec = MotionSpecs.fluidTween(240),
        label = "timer_border"
    )

    AnimatedVisibility(
        visible = state.isPanelOpen,
        enter = fadeIn(MotionSpecs.fluidTween(220)) + slideInVertically(MotionSpecs.snappySpring()) { it / 2 },
        exit = fadeOut(MotionSpecs.fluidTween(180)) + slideOutVertically(MotionSpecs.snappySpring()) { it / 2 },
        modifier = modifier
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            shape = RoundedCornerShape(22.dp),
            color = p.surface,
            border = BorderStroke(1.dp, borderColor),
            shadowElevation = 12.dp
        ) {
            Column(modifier = Modifier.clip(RoundedCornerShape(22.dp))) {
                // Live Activity progress bar (60/90/120/144Hz smooth interpolation)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                        .background(p.surfaceElevated)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(animatedProgress)
                            .height(3.dp)
                            .background(p.accent)
                    )
                }

                Column(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Row 1: Label + Reset / Close (using Box to avoid M3 IconButton 48dp min-size overlap)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = state.label.uppercase(),
                            fontSize = 11.sp,
                            letterSpacing = 0.9.sp,
                            color = if (state.isRunning) p.accent else p.ink2,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 10.dp)
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(p.surfaceElevated)
                                    .border(0.8.dp, p.lineStrong, RoundedCornerShape(10.dp))
                                    .clickable {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onReset()
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.Refresh, contentDescription = s.common.reset, tint = p.ink2, modifier = Modifier.size(17.dp))
                            }
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(p.surfaceElevated)
                                    .border(0.8.dp, p.lineStrong, RoundedCornerShape(10.dp))
                                    .clickable { onClose() },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.Close, contentDescription = s.common.close, tint = p.ink2, modifier = Modifier.size(17.dp))
                            }
                        }
                    }

                    // Row 2: Countdown + (+10с, +30с, Pause/Start)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = state.formatted,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (state.remainingSeconds == 0) p.accent else p.ink,
                            style = ForgeTheme.tabular
                        )

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            listOf(10, 30).forEach { delta ->
                                Box(
                                    modifier = Modifier
                                        .height(38.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(p.surfaceElevated)
                                        .border(0.8.dp, p.lineStrong, RoundedCornerShape(12.dp))
                                        .clickable {
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onAdjust(delta)
                                        }
                                        .padding(horizontal = 10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("+${delta}${s.common.secShort}", color = p.ink, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, style = ForgeTheme.tabular)
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .height(38.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(p.accent)
                                    .clickable {
                                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                        onToggleRun()
                                    }
                                    .padding(horizontal = 14.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Icon(
                                        imageVector = if (state.isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                        contentDescription = null,
                                        tint = p.onAccent,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = if (state.isRunning) s.timer.pauseBtn else s.timer.startBtn,
                                        color = p.onAccent,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    // Row 3: Minute presets (1m, 2m, 5m)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(60 to s.timer.preset1Min, 120 to s.timer.preset2Min, 300 to s.timer.preset5Min).forEach { (sec, label) ->
                            val isActive = state.totalSeconds == sec && state.isRunning
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(36.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isActive) p.accentSoft else p.surfaceElevated)
                                    .border(
                                        0.8.dp,
                                        if (isActive) p.accent else p.lineStrong,
                                        RoundedCornerShape(12.dp)
                                    )
                                    .clickable {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onPreset(sec)
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    color = if (isActive) p.accent else p.ink2,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    style = ForgeTheme.tabular
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Custom Gym-friendly Keypad & Stepper BottomSheet for 1-handed weight/reps entry without system keyboard clutter.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GymKeypadBottomSheet(
    title: String,
    initialValue: Float,
    isDecimal: Boolean,
    unitSuffix: String,
    stepDelta: Float,
    onConfirm: (Float) -> Unit,
    onDismiss: () -> Unit
) {
    val p = ForgeTheme.palette
    val s = ForgeTheme.strings
    val haptics = LocalHapticFeedback.current
    var text by remember(initialValue) {
        mutableStateOf(
            if (initialValue > 0f) BarbellPlateSolver.formatWeightShort(initialValue) else ""
        )
    }

    fun applyDelta(delta: Float) {
        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        val cur = text.replace(',', '.').toFloatOrNull() ?: 0f
        val next = (cur + delta).coerceAtLeast(0f)
        text = BarbellPlateSolver.formatWeightShort(next)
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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(title, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = p.ink2)
                Text(
                    text = "${text.ifEmpty { "0" }} $unitSuffix",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = p.accent,
                    style = ForgeTheme.tabular
                )
            }

            // Quick +/- Stepper Chips
            val deltas = if (isDecimal) {
                listOf(-10f, -5f, -stepDelta, stepDelta, 5f, 10f)
            } else {
                listOf(-3f, -1f, 1f, 3f, 5f)
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                deltas.forEach { d ->
                    val lbl = (if (d > 0) "+" else "") + BarbellPlateSolver.formatWeightShort(d)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(38.dp)
                            .clip(RoundedCornerShape(11.dp))
                            .background(p.surfaceElevated)
                            .border(1.dp, p.lineStrong, RoundedCornerShape(11.dp))
                            .clickable { applyDelta(d) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(lbl, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = p.ink, style = ForgeTheme.tabular)
                    }
                }
            }

            // Custom 3x4 Keypad
            val keys = listOf(
                listOf("1", "2", "3"),
                listOf("4", "5", "6"),
                listOf("7", "8", "9"),
                listOf(if (isDecimal) "." else "C", "0", "DEL")
            )
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                keys.forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        row.forEach { key ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(p.surfaceElevated)
                                    .border(0.8.dp, p.lineStrong, RoundedCornerShape(14.dp))
                                    .clickable {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        when (key) {
                                            "DEL" -> if (text.isNotEmpty()) text = text.dropLast(1)
                                            "C" -> text = ""
                                            "." -> if (!text.contains('.')) text = if (text.isEmpty()) "0." else "$text."
                                            else -> if (text.length < 6) text += key
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                if (key == "DEL") {
                                    Icon(Icons.AutoMirrored.Rounded.Backspace, contentDescription = s.common.delete, tint = p.ink2, modifier = Modifier.size(20.dp))
                                } else {
                                    Text(key, fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = p.ink, style = ForgeTheme.tabular)
                                }
                            }
                        }
                    }
                }
            }

            Button(
                onClick = {
                    val result = text.replace(',', '.').toFloatOrNull() ?: 0f
                    onConfirm(result)
                    onDismiss()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = p.accent, contentColor = p.onAccent)
            ) {
                Text(ForgeTheme.strings.common.done, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RpePickerBottomSheet(
    currentRpe: Float?,
    showRir: Boolean,
    onSelect: (Float?) -> Unit,
    onDismiss: () -> Unit
) {
    val p = ForgeTheme.palette
    val s = ForgeTheme.strings
    val descriptions = s.rpe.descriptions

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = p.surface,
        contentColor = p.ink
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (showRir) s.rpe.chooseRir else s.rpe.chooseRpe,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = p.ink
                )
                if (currentRpe != null) {
                    Text(
                        text = s.common.clear,
                        fontSize = 12.sp,
                        color = p.danger,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable {
                                onSelect(null)
                                onDismiss()
                            }
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(Modifier.height(4.dp))

            RtsRpeEngine.RPE_COLUMNS.reversed().forEach { rpe ->
                val selected = currentRpe != null && abs(currentRpe - rpe) < 0.05f
                val rir = RtsRpeEngine.rpeToRir(rpe)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (selected) p.accentSoft else p.surfaceElevated)
                        .border(1.dp, if (selected) p.accent else p.lineStrong, RoundedCornerShape(14.dp))
                        .clickable {
                            onSelect(rpe)
                            onDismiss()
                        }
                        .padding(horizontal = 14.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = if (showRir) "RIR ${formatHalf(rir)}" else "RPE ${String.format("%.1f", rpe)}",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (selected) p.accent else p.ink,
                            style = ForgeTheme.tabular,
                            modifier = Modifier.width(74.dp)
                        )
                        Text(
                            text = descriptions[rpe].orEmpty(),
                            fontSize = 12.sp,
                            color = p.ink2
                        )
                    }
                    Text(
                        text = if (showRir) "RPE ${String.format("%.1f", rpe)}" else "RIR ${formatHalf(rir)}",
                        fontSize = 11.sp,
                        color = p.ink3,
                        style = ForgeTheme.tabular
                    )
                }
            }
        }
    }
}

private fun formatHalf(v: Float): String {
    val r = round(v * 2f) / 2f
    return if (abs(r - r.toInt()) < 0.05f) r.toInt().toString() else String.format("%.1f", r)
}
