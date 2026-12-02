package com.example.forge.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.forge.ui.theme.ForgeTheme
import kotlin.math.roundToInt

data class ChartPoint(val label: String, val value: Float)

@Composable
fun LineTrendChart(
    primary: List<ChartPoint>,
    secondary: List<ChartPoint?> = emptyList(),
    unitSuffix: String = ForgeTheme.strings.common.kg,
    modifier: Modifier = Modifier
) {
    val p = ForgeTheme.palette
    val s = ForgeTheme.strings
    val measurer = rememberTextMeasurer()

    if (primary.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(140.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(s.charts.insufficientData, fontSize = 12.sp, color = p.ink3)
        }
        return
    }

    val allVals = primary.map { it.value } + secondary.mapNotNull { it?.value }
    val minV = (allVals.minOrNull() ?: 0f)
    val maxV = (allVals.maxOrNull() ?: 100f)
    val span = (maxV - minV).coerceAtLeast(2f)
    val yMin = minV - span * 0.15f
    val yMax = maxV + span * 0.15f

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(160.dp)
            .padding(top = 8.dp, bottom = 4.dp)
    ) {
        val leftPad = 38.dp.toPx()
        val bottomPad = 20.dp.toPx()
        val w = size.width - leftPad - 8.dp.toPx()
        val h = size.height - bottomPad - 8.dp.toPx()

        // Horizontal grid lines (3 lines)
        for (i in 0..2) {
            val frac = i / 2f
            val y = 8.dp.toPx() + h * (1f - frac)
            drawLine(
                color = p.line,
                start = Offset(leftPad, y),
                end = Offset(leftPad + w, y),
                strokeWidth = 1.dp.toPx()
            )
            val valAtLine = yMin + (yMax - yMin) * frac
            val lbl = measurer.measure(
                text = "${(valAtLine * 10f).roundToInt() / 10f}",
                style = TextStyle(fontSize = 10.sp, color = p.ink3)
            )
            drawText(lbl, topLeft = Offset(0f, y - lbl.size.height / 2f))
        }

        fun toX(idx: Int, count: Int): Float =
            if (count <= 1) leftPad + w / 2f else leftPad + (idx.toFloat() / (count - 1)) * w

        fun toY(v: Float): Float =
            8.dp.toPx() + h * (1f - ((v - yMin) / (yMax - yMin)).coerceIn(0f, 1f))

        // Secondary dashed trend line
        val secPts = secondary.mapIndexedNotNull { idx, pt ->
            pt?.let { Offset(toX(idx, primary.size), toY(it.value)) }
        }
        if (secPts.size >= 2) {
            val path = Path().apply {
                moveTo(secPts.first().x, secPts.first().y)
                secPts.drop(1).forEach { lineTo(it.x, it.y) }
            }
            drawPath(
                path = path,
                color = p.ink2,
                style = Stroke(
                    width = 1.6.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f))
                )
            )
        }

        // Primary line + area fill
        val pts = primary.mapIndexed { idx, pt -> Offset(toX(idx, primary.size), toY(pt.value)) }
        if (pts.size >= 2) {
            val linePath = Path().apply {
                moveTo(pts.first().x, pts.first().y)
                pts.drop(1).forEach { lineTo(it.x, it.y) }
            }
            val fillPath = Path().apply {
                addPath(linePath)
                lineTo(pts.last().x, 8.dp.toPx() + h)
                lineTo(pts.first().x, 8.dp.toPx() + h)
                close()
            }
            drawPath(
                path = fillPath,
                brush = Brush.verticalGradient(
                    colors = listOf(p.accent.copy(alpha = 0.25f), Color.Transparent),
                    startY = 8.dp.toPx(),
                    endY = 8.dp.toPx() + h
                )
            )
            drawPath(
                path = linePath,
                color = p.accent,
                style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round)
            )
        }

        pts.forEach { pt ->
            drawCircle(color = p.bg, radius = 4.dp.toPx(), center = pt)
            drawCircle(color = p.accent, radius = 2.8.dp.toPx(), center = pt)
        }

        // X labels (first, mid, last)
        val labelIndices = listOf(0, primary.lastIndex / 2, primary.lastIndex).distinct()
        for (idx in labelIndices) {
            val res = measurer.measure(
                text = primary[idx].label,
                style = TextStyle(fontSize = 10.sp, color = p.ink3)
            )
            val x = (toX(idx, primary.size) - res.size.width / 2f)
                .coerceIn(leftPad, size.width - res.size.width)
            drawText(res, topLeft = Offset(x, size.height - res.size.height))
        }
    }
}

@Composable
fun BarChartCard(
    bars: List<ChartPoint>,
    barColorForPoint: ((ChartPoint) -> Color)? = null,
    targetLineValue: Float? = null,
    modifier: Modifier = Modifier
) {
    val p = ForgeTheme.palette
    val s = ForgeTheme.strings
    val measurer = rememberTextMeasurer()

    if (bars.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(130.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(s.common.noData, fontSize = 12.sp, color = p.ink3)
        }
        return
    }

    val maxVal = maxOf(bars.maxOf { it.value }, targetLineValue ?: 0f, 1f) * 1.15f
    val defaultAccent = p.accent

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(150.dp)
            .padding(top = 8.dp)
    ) {
        val bottomPad = 20.dp.toPx()
        val h = size.height - bottomPad - 8.dp.toPx()
        val stepW = size.width / bars.size.coerceAtLeast(1)
        val barW = (stepW * 0.56f).coerceAtMost(34.dp.toPx())

        drawLine(
            color = p.line,
            start = Offset(0f, 8.dp.toPx() + h),
            end = Offset(size.width, 8.dp.toPx() + h),
            strokeWidth = 1.dp.toPx()
        )

        bars.forEachIndexed { idx, pt ->
            val barH = (pt.value / maxVal).coerceIn(0f, 1f) * h
            val x = idx * stepW + (stepW - barW) / 2f
            val y = 8.dp.toPx() + h - barH
            drawRoundRect(
                color = barColorForPoint?.invoke(pt) ?: defaultAccent,
                topLeft = Offset(x, y),
                size = Size(barW, barH),
                cornerRadius = CornerRadius(5.dp.toPx(), 5.dp.toPx())
            )
            if (bars.size <= 10 || idx % ((bars.size / 6).coerceAtLeast(1)) == 0) {
                val res = measurer.measure(
                    text = pt.label,
                    style = TextStyle(fontSize = 9.sp, color = p.ink3)
                )
                drawText(
                    res,
                    topLeft = Offset(
                        (x + barW / 2f - res.size.width / 2f).coerceIn(0f, size.width - res.size.width),
                        size.height - res.size.height
                    )
                )
            }
        }

        if (targetLineValue != null && targetLineValue > 0f) {
            val ty = 8.dp.toPx() + h * (1f - (targetLineValue / maxVal).coerceIn(0f, 1f))
            drawLine(
                color = p.ink2,
                start = Offset(0f, ty),
                end = Offset(size.width, ty),
                strokeWidth = 1.4.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f))
            )
        }
    }
}

@Composable
fun MacroDonutRow(
    proteinG: Float,
    fatG: Float,
    carbsG: Float,
    modifier: Modifier = Modifier
) {
    val p = ForgeTheme.palette
    val pCal = (proteinG * 4f).coerceAtLeast(0f)
    val fCal = (fatG * 9f).coerceAtLeast(0f)
    val cCal = (carbsG * 4f).coerceAtLeast(0f)
    val total = (pCal + fCal + cCal).coerceAtLeast(1f)

    val pPct = ((pCal / total) * 100f).roundToInt()
    val fPct = ((fCal / total) * 100f).roundToInt()
    val cPct = (100 - pPct - fPct).coerceAtLeast(0)

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Canvas(modifier = Modifier.size(104.dp)) {
            val stroke = 16.dp.toPx()
            val arcSize = Size(size.width - stroke, size.height - stroke)
            val topLeft = Offset(stroke / 2f, stroke / 2f)
            var start = -90f
            val slices = listOf(
                (pCal / total) * 360f to p.accent,
                (fCal / total) * 360f to Color(0xFFE2B96F),
                (cCal / total) * 360f to Color(0xFF64748B)
            )
            slices.forEach { (sweep, clr) ->
                if (sweep > 0.5f) {
                    drawArc(
                        color = clr,
                        startAngle = start,
                        sweepAngle = sweep - 2f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = stroke, cap = StrokeCap.Butt)
                    )
                    start += sweep
                }
            }
        }

        val s = ForgeTheme.strings
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            LegendItem(color = p.accent, label = s.charts.protein, value = "$pPct% (${proteinG.roundToInt()} ${s.common.g})")
            LegendItem(color = Color(0xFFE2B96F), label = s.charts.fat, value = "$fPct% (${fatG.roundToInt()} ${s.common.g})")
            LegendItem(color = Color(0xFF64748B), label = s.charts.carbs, value = "$cPct% (${carbsG.roundToInt()} ${s.common.g})")
        }
    }
}

@Composable
private fun LegendItem(color: Color, label: String, value: String) {
    val p = ForgeTheme.palette
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(color))
        Text(text = label, fontSize = 12.sp, color = p.ink2)
        Text(text = value, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = p.ink, style = ForgeTheme.tabular)
    }
}

@Composable
fun HorizontalVolumeBars(
    items: List<Pair<String, Int>>,
    modifier: Modifier = Modifier
) {
    val p = ForgeTheme.palette
    val s = ForgeTheme.strings
    val maxSets = (items.maxOfOrNull { it.second } ?: 1).coerceAtLeast(1)

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items.forEach { (muscle, setsCount) ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = muscle,
                    fontSize = 12.sp,
                    color = p.ink2,
                    modifier = Modifier.weight(0.28f)
                )
                Box(
                    modifier = Modifier
                        .weight(0.56f)
                        .height(10.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(p.surfaceElevated)
                        .border(1.dp, p.line, RoundedCornerShape(6.dp))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth((setsCount.toFloat() / maxSets).coerceIn(0.05f, 1f))
                            .height(10.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(p.accent)
                    )
                }
                Text(
                    text = s.charts.setsSuffix(setsCount),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = p.ink,
                    style = ForgeTheme.tabular,
                    modifier = Modifier.weight(0.16f)
                )
            }
        }
    }
}
