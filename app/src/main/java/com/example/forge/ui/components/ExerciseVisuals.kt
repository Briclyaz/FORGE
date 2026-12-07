package com.example.forge.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.forge.data.local.entity.ExerciseEntity
import com.example.forge.domain.i18n.AppLanguage
import com.example.forge.domain.math.BarbellPlateSolver
import com.example.forge.domain.math.ImbalanceMetric
import com.example.forge.domain.math.ImbalanceStatus
import com.example.forge.domain.math.MuscleRecoveryEngine
import com.example.forge.domain.math.MuscleStatus
import com.example.forge.domain.math.VolumeZone
import com.example.forge.domain.model.MuscleGroup
import com.example.forge.ui.theme.ForgeTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

private object ExerciseMediaCache {
    private val cache = LruCache<String, Bitmap>(64)

    fun loadFrame(context: Context, mediaKey: String, frame: Int): Bitmap? {
        val key = "$mediaKey/$frame"
        cache.get(key)?.let { return it }
        val bmp = runCatching {
            context.assets.open("exercises/$mediaKey/$frame.webp").use { stream ->
                BitmapFactory.decodeStream(stream)
            }
        }.getOrNull() ?: return null
        cache.put(key, bmp)
        return bmp
    }
}

@Composable
private fun rememberExerciseFrame(mediaKey: String?, frame: Int): Bitmap? {
    val context = LocalContext.current
    val state by produceState<Bitmap?>(initialValue = null, key1 = mediaKey, key2 = frame) {
        value = if (mediaKey.isNullOrBlank()) {
            null
        } else {
            withContext(Dispatchers.IO) {
                ExerciseMediaCache.loadFrame(context.applicationContext, mediaKey, frame)
            }
        }
    }
    return state
}

@Composable
fun ExerciseThumbnail(
    mediaKey: String?,
    modifier: Modifier = Modifier,
    size: Dp = 46.dp
) {
    val p = ForgeTheme.palette
    val bmp = rememberExerciseFrame(mediaKey, 0)
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(10.dp))
            .background(p.surfaceElevated)
            .border(1.dp, p.lineStrong, RoundedCornerShape(10.dp)),
        contentAlignment = Alignment.Center
    ) {
        if (bmp != null) {
            Image(
                bitmap = bmp.asImageBitmap(),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Icon(
                imageVector = Icons.Rounded.FitnessCenter,
                contentDescription = null,
                tint = p.ink3,
                modifier = Modifier.size(size * 0.45f)
            )
        }
    }
}

@Composable
fun ExerciseAnimatedPreview(
    mediaKey: String?,
    modifier: Modifier = Modifier
) {
    val p = ForgeTheme.palette
    val frame0 = rememberExerciseFrame(mediaKey, 0)
    val frame1 = rememberExerciseFrame(mediaKey, 1)
    var playing by remember { mutableStateOf(true) }
    var activeFrame by remember { mutableIntStateOf(0) }

    LaunchedEffect(mediaKey, playing, frame1 != null) {
        if (playing && frame1 != null) {
            while (true) {
                delay(850L)
                activeFrame = if (activeFrame == 0) 1 else 0
            }
        } else {
            activeFrame = 0
        }
    }

    Box(
        modifier = modifier
            .height(176.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(if (frame0 != null) Color.White else p.surfaceElevated)
            .border(1.dp, p.lineStrong, RoundedCornerShape(14.dp))
            .clickable(enabled = frame1 != null) { playing = !playing },
        contentAlignment = Alignment.Center
    ) {
        if (frame0 != null) {
            Crossfade(
                targetState = activeFrame,
                animationSpec = tween(260),
                label = "exerciseFrameCrossfade"
            ) { idx ->
                val bmp = if (idx == 1 && frame1 != null) frame1 else frame0
                Image(
                    bitmap = bmp.asImageBitmap(),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(6.dp)
                )
            }
            if (frame1 != null) {
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(8.dp)
                        .clip(CircleShape)
                        .background(p.bg.copy(alpha = 0.78f))
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = if (playing) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        tint = p.ink,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "${activeFrame + 1}/2",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = p.ink
                    )
                }
            }
        } else {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.FitnessCenter,
                    contentDescription = null,
                    tint = p.ink3,
                    modifier = Modifier.size(32.dp)
                )
                Text(
                    text = "—",
                    fontSize = 12.sp,
                    color = p.ink3
                )
            }
        }
    }
}

private enum class MuscleZone {
    CHEST, SHOULDERS, BICEPS, FOREARMS, ABS, QUADS,
    TRAPS, BACK, TRICEPS, LOWER_BACK, GLUTES, HAMSTRINGS, CALVES
}

private fun resolveZones(primary: MuscleGroup, secondaryCsv: String): Pair<Set<MuscleZone>, Set<MuscleZone>> {
    val pri = when (primary) {
        MuscleGroup.CHEST -> setOf(MuscleZone.CHEST)
        MuscleGroup.BACK -> setOf(MuscleZone.BACK, MuscleZone.TRAPS, MuscleZone.LOWER_BACK)
        MuscleGroup.LEGS -> setOf(MuscleZone.QUADS, MuscleZone.HAMSTRINGS, MuscleZone.CALVES)
        MuscleGroup.GLUTES -> setOf(MuscleZone.GLUTES)
        MuscleGroup.SHOULDERS -> setOf(MuscleZone.SHOULDERS)
        MuscleGroup.BICEPS -> setOf(MuscleZone.BICEPS, MuscleZone.FOREARMS)
        MuscleGroup.TRICEPS -> setOf(MuscleZone.TRICEPS)
        MuscleGroup.CORE -> setOf(MuscleZone.ABS)
        MuscleGroup.CARDIO -> setOf(MuscleZone.QUADS, MuscleZone.CALVES)
        MuscleGroup.FULL_BODY -> setOf(
            MuscleZone.CHEST, MuscleZone.BACK, MuscleZone.SHOULDERS,
            MuscleZone.QUADS, MuscleZone.GLUTES, MuscleZone.ABS
        )
    }
    val low = secondaryCsv.lowercase()
    val sec = buildSet {
        if ("груд" in low || "chest" in low || "pec" in low) add(MuscleZone.CHEST)
        if ("дельт" in low || "плеч" in low || "shoulder" in low) add(MuscleZone.SHOULDERS)
        if ("бицепс" in low && "бедра" !in low || "bicep" in low) add(MuscleZone.BICEPS)
        if ("предплеч" in low || "forearm" in low) add(MuscleZone.FOREARMS)
        if ("трицепс" in low || "tricep" in low) add(MuscleZone.TRICEPS)
        if ("пресс" in low || "кор" in low || "abs" in low || "core" in low) add(MuscleZone.ABS)
        if ("трапец" in low || "trap" in low) add(MuscleZone.TRAPS)
        if ("спин" in low || "широч" in low || "back" in low || "lat" in low) add(MuscleZone.BACK)
        if ("поясниц" in low || "lower back" in low) add(MuscleZone.LOWER_BACK)
        if ("ягодиц" in low || "glute" in low) add(MuscleZone.GLUTES)
        if ("квадрицепс" in low || "ног" in low || "quad" in low) add(MuscleZone.QUADS)
        if ("бицепс бедра" in low || "задн" in low && "бедр" in low || "hamstring" in low) add(MuscleZone.HAMSTRINGS)
        if ("икр" in low || "голен" in low || "calv" in low) add(MuscleZone.CALVES)
    } - pri
    return pri to sec
}

@Composable
fun MuscleMapDiagram(
    primaryMuscle: MuscleGroup,
    secondaryMusclesCsv: String,
    modifier: Modifier = Modifier
) {
    val p = ForgeTheme.palette
    val lang = ForgeTheme.strings.language
    val (pri, sec) = remember(primaryMuscle, secondaryMusclesCsv) {
        resolveZones(primaryMuscle, secondaryMusclesCsv)
    }
    val neutralFill = p.surfaceHighlight
    val strokeColor = p.lineStrong
    val priColor = p.accent
    val secColor = p.accent.copy(alpha = 0.36f)

    fun colorFor(zone: MuscleZone): Color = when (zone) {
        in pri -> priColor
        in sec -> secColor
        else -> neutralFill
    }

    Column(
        modifier = modifier
            .height(176.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(p.surfaceElevated)
            .border(1.dp, p.lineStrong, RoundedCornerShape(14.dp))
            .padding(horizontal = 8.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            val halfW = size.width / 2f
            drawFrontBody(
                cx = halfW * 0.5f,
                h = size.height,
                stroke = strokeColor,
                headFill = neutralFill,
                colorFor = ::colorFor
            )
            drawBackBody(
                cx = halfW * 1.5f,
                h = size.height,
                stroke = strokeColor,
                headFill = neutralFill,
                colorFor = ::colorFor
            )
        }
        Spacer(Modifier.height(4.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Text(
                text = if (lang == AppLanguage.RU) "Спереди" else "Front",
                fontSize = 10.sp,
                color = p.ink3,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = if (lang == AppLanguage.RU) "Сзади" else "Back",
                fontSize = 10.sp,
                color = p.ink3,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

private fun DrawScope.drawPart(
    x: Float,
    y: Float,
    w: Float,
    h: Float,
    fill: Color,
    stroke: Color,
    radius: Float = 8f
) {
    val tl = Offset(x, y)
    val sz = Size(w, h)
    val cr = CornerRadius(radius, radius)
    drawRoundRect(color = fill, topLeft = tl, size = sz, cornerRadius = cr)
    drawRoundRect(color = stroke, topLeft = tl, size = sz, cornerRadius = cr, style = Stroke(width = 1.5f))
}

private fun DrawScope.drawFrontBody(
    cx: Float,
    h: Float,
    stroke: Color,
    headFill: Color,
    colorFor: (MuscleZone) -> Color
) {
    val u = h / 100f
    // Head
    drawCircle(color = headFill, radius = 6.5f * u, center = Offset(cx, 8.5f * u))
    drawCircle(color = stroke, radius = 6.5f * u, center = Offset(cx, 8.5f * u), style = Stroke(1.5f))

    // Shoulders
    drawPart(cx - 17f * u, 18f * u, 7f * u, 9f * u, colorFor(MuscleZone.SHOULDERS), stroke, 6f)
    drawPart(cx + 10f * u, 18f * u, 7f * u, 9f * u, colorFor(MuscleZone.SHOULDERS), stroke, 6f)

    // Chest
    drawPart(cx - 10f * u, 18f * u, 9.5f * u, 13f * u, colorFor(MuscleZone.CHEST), stroke, 6f)
    drawPart(cx + 0.5f * u, 18f * u, 9.5f * u, 13f * u, colorFor(MuscleZone.CHEST), stroke, 6f)

    // Abs / Core
    drawPart(cx - 8f * u, 32f * u, 16f * u, 21f * u, colorFor(MuscleZone.ABS), stroke, 6f)

    // Biceps & Forearms
    drawPart(cx - 17.5f * u, 28f * u, 6f * u, 12f * u, colorFor(MuscleZone.BICEPS), stroke, 5f)
    drawPart(cx + 11.5f * u, 28f * u, 6f * u, 12f * u, colorFor(MuscleZone.BICEPS), stroke, 5f)
    drawPart(cx - 18f * u, 41f * u, 5f * u, 13f * u, colorFor(MuscleZone.FOREARMS), stroke, 5f)
    drawPart(cx + 13f * u, 41f * u, 5f * u, 13f * u, colorFor(MuscleZone.FOREARMS), stroke, 5f)

    // Quads
    drawPart(cx - 9.5f * u, 55f * u, 8.5f * u, 23f * u, colorFor(MuscleZone.QUADS), stroke, 7f)
    drawPart(cx + 1f * u, 55f * u, 8.5f * u, 23f * u, colorFor(MuscleZone.QUADS), stroke, 7f)

    // Calves (front lower leg)
    drawPart(cx - 8.5f * u, 79f * u, 6.5f * u, 18f * u, colorFor(MuscleZone.CALVES), stroke, 6f)
    drawPart(cx + 2f * u, 79f * u, 6.5f * u, 18f * u, colorFor(MuscleZone.CALVES), stroke, 6f)
}

private fun DrawScope.drawBackBody(
    cx: Float,
    h: Float,
    stroke: Color,
    headFill: Color,
    colorFor: (MuscleZone) -> Color
) {
    val u = h / 100f
    // Head
    drawCircle(color = headFill, radius = 6.5f * u, center = Offset(cx, 8.5f * u))
    drawCircle(color = stroke, radius = 6.5f * u, center = Offset(cx, 8.5f * u), style = Stroke(1.5f))

    // Traps
    drawPart(cx - 9f * u, 15.5f * u, 18f * u, 7f * u, colorFor(MuscleZone.TRAPS), stroke, 6f)

    // Rear Shoulders
    drawPart(cx - 17f * u, 18f * u, 7f * u, 9f * u, colorFor(MuscleZone.SHOULDERS), stroke, 6f)
    drawPart(cx + 10f * u, 18f * u, 7f * u, 9f * u, colorFor(MuscleZone.SHOULDERS), stroke, 6f)

    // Lats / Back
    drawPart(cx - 10f * u, 23f * u, 20f * u, 17f * u, colorFor(MuscleZone.BACK), stroke, 7f)

    // Lower back
    drawPart(cx - 7.5f * u, 41f * u, 15f * u, 9f * u, colorFor(MuscleZone.LOWER_BACK), stroke, 5f)

    // Triceps & Forearms
    drawPart(cx - 17.5f * u, 28f * u, 6f * u, 12f * u, colorFor(MuscleZone.TRICEPS), stroke, 5f)
    drawPart(cx + 11.5f * u, 28f * u, 6f * u, 12f * u, colorFor(MuscleZone.TRICEPS), stroke, 5f)
    drawPart(cx - 18f * u, 41f * u, 5f * u, 13f * u, colorFor(MuscleZone.FOREARMS), stroke, 5f)
    drawPart(cx + 13f * u, 41f * u, 5f * u, 13f * u, colorFor(MuscleZone.FOREARMS), stroke, 5f)

    // Glutes
    drawPart(cx - 9.5f * u, 51f * u, 9f * u, 11f * u, colorFor(MuscleZone.GLUTES), stroke, 7f)
    drawPart(cx + 0.5f * u, 51f * u, 9f * u, 11f * u, colorFor(MuscleZone.GLUTES), stroke, 7f)

    // Hamstrings
    drawPart(cx - 9f * u, 63f * u, 8f * u, 16f * u, colorFor(MuscleZone.HAMSTRINGS), stroke, 6f)
    drawPart(cx + 1f * u, 63f * u, 8f * u, 16f * u, colorFor(MuscleZone.HAMSTRINGS), stroke, 6f)

    // Calves
    drawPart(cx - 8.5f * u, 80f * u, 6.5f * u, 17f * u, colorFor(MuscleZone.CALVES), stroke, 6f)
    drawPart(cx + 2f * u, 80f * u, 6.5f * u, 17f * u, colorFor(MuscleZone.CALVES), stroke, 6f)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExerciseTechniqueBottomSheet(
    exercise: ExerciseEntity,
    onDismiss: () -> Unit
) {
    val p = ForgeTheme.palette
    val s = ForgeTheme.strings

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
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column {
                Text(
                    text = "${s.enums.muscleGroup(exercise.primaryMuscle)} · ${s.enums.equipmentType(exercise.equipment)}",
                    fontSize = 11.sp,
                    color = p.accent,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = s.exerciseName(exercise),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = p.ink
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ExerciseAnimatedPreview(
                    mediaKey = exercise.mediaKey,
                    modifier = Modifier.weight(1.15f)
                )
                MuscleMapDiagram(
                    primaryMuscle = exercise.primaryMuscle,
                    secondaryMusclesCsv = exercise.secondaryMusclesCsv,
                    modifier = Modifier.weight(1f)
                )
            }

            if (exercise.secondaryMusclesCsv.isNotBlank()) {
                Text(
                    text = s.catalog.secondaryMusclesLabel(s.secondaryMuscles(exercise.secondaryMusclesCsv)),
                    fontSize = 12.sp,
                    color = p.ink2
                )
            }

            val cues = s.exerciseInstructions(exercise)
            if (cues.isNotBlank()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(p.surfaceElevated)
                        .border(1.dp, p.lineStrong, RoundedCornerShape(12.dp))
                        .padding(12.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = s.catalog.techniqueHeader,
                            fontSize = 10.sp,
                            letterSpacing = 0.8.sp,
                            color = p.ink3,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = cues,
                            fontSize = 13.sp,
                            color = p.ink,
                            lineHeight = 18.sp
                        )
                    }
                }
            }
        }
    }
}

private fun zoneToMuscleGroup(zone: MuscleZone): MuscleGroup = when (zone) {
    MuscleZone.CHEST -> MuscleGroup.CHEST
    MuscleZone.SHOULDERS -> MuscleGroup.SHOULDERS
    MuscleZone.BICEPS, MuscleZone.FOREARMS -> MuscleGroup.BICEPS
    MuscleZone.TRICEPS -> MuscleGroup.TRICEPS
    MuscleZone.ABS -> MuscleGroup.CORE
    MuscleZone.TRAPS, MuscleZone.BACK, MuscleZone.LOWER_BACK -> MuscleGroup.BACK
    MuscleZone.GLUTES -> MuscleGroup.GLUTES
    MuscleZone.QUADS, MuscleZone.HAMSTRINGS, MuscleZone.CALVES -> MuscleGroup.LEGS
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MuscleHeatmapCard(
    statuses: Map<MuscleGroup, MuscleStatus>,
    modifier: Modifier = Modifier
) {
    val p = ForgeTheme.palette
    val s = ForgeTheme.strings
    val c = s.coaching
    var modeIdx by remember { mutableIntStateOf(0) } // 0 = Recovery, 1 = Volume 7d
    var selectedMuscle by remember { mutableStateOf(MuscleGroup.CHEST) }

    fun colorForStatus(st: MuscleStatus?): Color {
        if (st == null) return p.surfaceHighlight
        return if (modeIdx == 0) {
            when {
                st.recoveryPct >= 80 -> p.success.copy(alpha = 0.78f)
                st.recoveryPct >= 45 -> p.warning.copy(alpha = 0.82f)
                else -> p.danger.copy(alpha = 0.85f)
            }
        } else {
            when (st.volumeZone) {
                VolumeZone.UNDER_MEV -> p.surfaceHighlight
                VolumeZone.OPTIMAL_MAV -> p.accent.copy(alpha = 0.82f)
                VolumeZone.OVER_MRV -> p.danger.copy(alpha = 0.85f)
            }
        }
    }

    ForgeCard(modifier = modifier) {
        Text(c.heatmapTitle, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = p.ink)
        Spacer(Modifier.height(8.dp))
        SegmentedRow(
            items = listOf(c.heatmapModeRecovery, c.heatmapModeVolume),
            selectedIndex = modeIdx,
            onSelect = { modeIdx = it }
        )
        Spacer(Modifier.height(10.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(196.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(p.surfaceElevated)
                .border(1.dp, p.lineStrong, RoundedCornerShape(14.dp))
                .padding(horizontal = 8.dp, vertical = 8.dp)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val halfW = size.width / 2f
                val strokeColor = p.lineStrong
                val headFill = p.surfaceHighlight
                val colorFor: (MuscleZone) -> Color = { z ->
                    val mg = zoneToMuscleGroup(z)
                    val base = colorForStatus(statuses[mg])
                    if (mg == selectedMuscle) base else base.copy(alpha = base.alpha * 0.72f)
                }
                drawFrontBody(halfW * 0.5f, size.height, strokeColor, headFill, colorFor)
                drawBackBody(halfW * 1.5f, size.height, strokeColor, headFill, colorFor)
            }
        }

        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (modeIdx == 0) {
                HeatmapLegendDot(p.success, c.recoveryFresh)
                HeatmapLegendDot(p.warning, c.recoveryRecovering)
                HeatmapLegendDot(p.danger, c.recoveryFatigued)
            } else {
                HeatmapLegendDot(p.surfaceHighlight, "< MEV")
                HeatmapLegendDot(p.accent, "MAV")
                HeatmapLegendDot(p.danger, "> MRV")
            }
        }

        Spacer(Modifier.height(10.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            MuscleRecoveryEngine.TRACKED_MUSCLES.forEach { mg ->
                val st = statuses[mg]
                val selected = mg == selectedMuscle
                val dotColor = colorForStatus(st)
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (selected) p.accentSoft else p.surfaceElevated)
                        .border(0.9.dp, if (selected) p.accent else p.lineStrong, RoundedCornerShape(10.dp))
                        .clickable { selectedMuscle = mg }
                        .padding(horizontal = 9.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(dotColor))
                    Text(
                        text = s.enums.muscleGroup(mg),
                        fontSize = 11.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        color = if (selected) p.accent else p.ink2
                    )
                    if (st != null) {
                        Text(
                            text = if (modeIdx == 0) "${st.recoveryPct}%" else BarbellPlateSolver.formatWeightShort(st.effectiveSets7d),
                            fontSize = 10.sp,
                            color = p.ink3,
                            style = ForgeTheme.tabular
                        )
                    }
                }
            }
        }

        statuses[selectedMuscle]?.let { st ->
            Spacer(Modifier.height(10.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(p.surfaceElevated)
                    .border(0.8.dp, p.lineStrong, RoundedCornerShape(12.dp))
                    .padding(11.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(s.enums.muscleGroup(st.muscle), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = p.ink)
                        Text(
                            text = c.volumeZoneLabel(st.volumeZone),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = when (st.volumeZone) {
                                VolumeZone.UNDER_MEV -> p.ink3
                                VolumeZone.OPTIMAL_MAV -> p.success
                                VolumeZone.OVER_MRV -> p.danger
                            }
                        )
                    }
                    Text(
                        text = c.muscleDetailRecoveryLine(st.recoveryPct, st.hoursSinceTrained),
                        fontSize = 11.sp,
                        color = p.ink2,
                        style = ForgeTheme.tabular
                    )
                    Text(
                        text = c.muscleDetailVolumeLine(
                            BarbellPlateSolver.formatWeightShort(st.effectiveSets7d),
                            st.mev.toInt(),
                            st.mavHigh.toInt(),
                            st.mrv.toInt()
                        ),
                        fontSize = 11.sp,
                        color = p.ink3,
                        style = ForgeTheme.tabular
                    )
                }
            }
        }
    }
}

@Composable
private fun HeatmapLegendDot(color: Color, label: String) {
    val p = ForgeTheme.palette
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(color))
        Text(label, fontSize = 10.sp, color = p.ink3)
    }
}

@Composable
fun MuscleImbalanceCard(
    metrics: List<ImbalanceMetric>,
    modifier: Modifier = Modifier
) {
    val p = ForgeTheme.palette
    val c = ForgeTheme.strings.coaching

    ForgeCard(modifier = modifier) {
        Text(c.imbalanceCardTitle, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = p.ink)
        Spacer(Modifier.height(10.dp))
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            metrics.forEach { m ->
                val (leftLabel, rightLabel) = c.imbalancePairLabels(m.kind)
                val total = (m.leftSets + m.rightSets).coerceAtLeast(0.01f)
                val leftFrac = if (m.status == ImbalanceStatus.NO_DATA) 0.5f else (m.leftSets / total).coerceIn(0.08f, 0.92f)
                val statusColor = when (m.status) {
                    ImbalanceStatus.BALANCED -> p.success
                    ImbalanceStatus.NO_DATA -> p.ink3
                    else -> p.warning
                }

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "$leftLabel: ${BarbellPlateSolver.formatWeightShort(m.leftSets)}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = p.ink,
                            style = ForgeTheme.tabular
                        )
                        Text(
                            text = "$rightLabel: ${BarbellPlateSolver.formatWeightShort(m.rightSets)}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = p.ink,
                            style = ForgeTheme.tabular
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(p.surfaceElevated),
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(leftFrac)
                                .height(7.dp)
                                .background(if (m.status == ImbalanceStatus.NO_DATA) p.lineStrong else p.accent)
                        )
                        Box(
                            modifier = Modifier
                                .weight((1f - leftFrac).coerceAtLeast(0.08f))
                                .height(7.dp)
                                .background(if (m.status == ImbalanceStatus.NO_DATA) p.lineStrong else p.success.copy(alpha = 0.85f))
                        )
                    }
                    Text(
                        text = c.imbalanceAdvice(m.kind, m.status),
                        fontSize = 11.sp,
                        color = statusColor
                    )
                }
            }
        }
    }
}


