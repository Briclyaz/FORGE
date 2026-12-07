package com.example.forge.ui.components

import androidx.compose.animation.core.Animatable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.forge.domain.math.BarbellPlateSolver
import com.example.forge.domain.math.PlateLoadResult
import com.example.forge.domain.math.WarmupSetPlan
import com.example.forge.domain.model.WeightUnit
import com.example.forge.ui.theme.ForgeTheme

private data class PlateVisualStyle(
    val heightFrac: Float,
    val widthDp: Float,
    val bodyTop: Color,
    val bodyBottom: Color,
    val stripe: Color?,
    val text: Color,
    val label: String
)

/**
 * Titanium calibrated bumper plate aesthetic: dark metallic graphite & steel disks
 * with bevel sheen and crisp accent stripes, matching the Dark Carbon identity.
 */
private fun styleForTitaniumPlate(weight: Float, accent: Color): PlateVisualStyle = when (weight) {
    45f -> PlateVisualStyle(0.96f, 17f, Color(0xFF2B2F3D), Color(0xFF181A22), accent, Color(0xFFF5F6FA), "45")
    35f -> PlateVisualStyle(0.88f, 15f, Color(0xFF343949), Color(0xFF1D202A), Color(0xFFE2B96F), Color(0xFFF5F6FA), "35")
    25f -> PlateVisualStyle(0.92f, 16f, Color(0xFF2B2F3D), Color(0xFF181A22), accent, Color(0xFFF5F6FA), "25")
    20f -> PlateVisualStyle(0.86f, 15f, Color(0xFF343949), Color(0xFF1D202A), accent.copy(alpha = 0.78f), Color(0xFFF5F6FA), "20")
    15f -> PlateVisualStyle(0.76f, 14f, Color(0xFF3E4456), Color(0xFF252936), Color(0xFFE2B96F), Color(0xFFF5F6FA), "15")
    10f -> PlateVisualStyle(0.66f, 13f, accent, accent.copy(alpha = 0.75f), null, Color(0xFF090A0D), "10")
    5f -> PlateVisualStyle(0.54f, 11.5f, Color(0xFF565D73), Color(0xFF383D4C), Color(0xFF9CA3B5), Color(0xFFF5F6FA), "5")
    2.5f -> PlateVisualStyle(0.44f, 10.5f, Color(0xFF757D94), Color(0xFF4E5466), null, Color(0xFF090A0D), "2.5")
    1.25f -> PlateVisualStyle(0.35f, 9.5f, Color(0xFFA0A7BC), Color(0xFF6B7185), null, Color(0xFF090A0D), "1¼")
    else -> PlateVisualStyle(0.29f, 8.5f, Color(0xFFC5CBD9), Color(0xFF8C93A6), null, Color(0xFF090A0D), BarbellPlateSolver.formatWeightShort(weight))
}

@Composable
fun BarbellVisualizerCard(
    plateLoad: PlateLoadResult,
    weightUnit: WeightUnit = WeightUnit.KG,
    modifier: Modifier = Modifier
) {
    val p = ForgeTheme.palette
    val s = ForgeTheme.strings
    val measurer = rememberTextMeasurer()
    val slideAnim = remember { Animatable(1f) }
    LaunchedEffect(plateLoad.platesPerSide) {
        slideAnim.snapTo(0.86f)
        slideAnim.animateTo(1f, MotionSpecs.snappySpring())
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(p.bg)
            .border(0.8.dp, p.line, RoundedCornerShape(18.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(108.dp)
        ) {
            val cy = size.height * 0.44f
            val centerX = size.width / 2f
            val shaftH = 7.dp.toPx()
            val collarW = 7.dp.toPx()
            val collarH = 22.dp.toPx()
            val innerSpanHalf = size.width * 0.16f

            // Brushed steel shaft
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(Color(0xFF646A7D), Color(0xFF363A47))),
                topLeft = Offset(10.dp.toPx(), cy - shaftH / 2f),
                size = Size(size.width - 20.dp.toPx(), shaftH),
                cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
            )

            // Left & right inner collars
            val collarBrush = Brush.verticalGradient(listOf(Color(0xFF9CA3B5), Color(0xFF525869)))
            drawRoundRect(
                brush = collarBrush,
                topLeft = Offset(centerX - innerSpanHalf - collarW, cy - collarH / 2f),
                size = Size(collarW, collarH),
                cornerRadius = CornerRadius(2.5.dp.toPx(), 2.5.dp.toPx())
            )
            drawRoundRect(
                brush = collarBrush,
                topLeft = Offset(centerX + innerSpanHalf, cy - collarH / 2f),
                size = Size(collarW, collarH),
                cornerRadius = CornerRadius(2.5.dp.toPx(), 2.5.dp.toPx())
            )

            val maxPlates = 8
            val shown = plateLoad.platesPerSide.take(maxPlates)
            val animSlide = (1f - slideAnim.value) * 26.dp.toPx()
            var xr = centerX + innerSpanHalf + collarW + 2.5.dp.toPx() + animSlide
            var xl = centerX - innerSpanHalf - collarW - 2.5.dp.toPx() - animSlide
            val maxPlateH = size.height * 0.78f

            for (sz in shown) {
                val st = styleForTitaniumPlate(sz, p.accent)
                val wPx = st.widthDp.dp.toPx()
                val hPx = maxPlateH * st.heightFrac
                val yTop = cy - hPx / 2f

                // Right plate
                drawTitaniumPlate(
                    x = xr,
                    y = yTop,
                    w = wPx,
                    h = hPx,
                    style = st,
                    measurer = measurer,
                    border = p.bg
                )
                xr += wPx + 2.dp.toPx()

                // Left plate
                xl -= wPx
                drawTitaniumPlate(
                    x = xl,
                    y = yTop,
                    w = wPx,
                    h = hPx,
                    style = st,
                    measurer = measurer,
                    border = p.bg
                )
                xl -= 2.dp.toPx()
            }

            val unitLabel = s.weightUnitShort(weightUnit)
            val barLabel = s.plate.barOnCanvas(
                BarbellPlateSolver.formatWeightShort(plateLoad.barbellWeightKg),
                (plateLoad.platesPerSide.size - maxPlates).coerceAtLeast(0)
            ).let { if (weightUnit == WeightUnit.LB) it.replace(s.common.kg, unitLabel) else it }
            val measured = measurer.measure(
                text = barLabel,
                style = TextStyle(fontSize = 10.sp, color = p.ink3, fontWeight = FontWeight.Medium)
            )
            drawText(
                textLayoutResult = measured,
                topLeft = Offset(centerX - measured.size.width / 2f, size.height - measured.size.height - 2.dp.toPx())
            )
        }

        val unitLabel = s.weightUnitShort(weightUnit)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(p.line)
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val perSideTxt = s.plate.perSide(BarbellPlateSolver.formatWeightShort(plateLoad.perSideKg))
                .let { if (weightUnit == WeightUnit.LB) it.replace(s.common.kg, unitLabel) else it }
            val loadSummary = s.plateLoadSummary(plateLoad)
                .let { if (weightUnit == WeightUnit.LB) it.replace(s.common.kg, unitLabel) else it }
            Text(
                text = perSideTxt,
                fontSize = 12.sp,
                color = p.ink2,
                style = ForgeTheme.tabular
            )
            Text(
                text = loadSummary,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = p.accent,
                style = ForgeTheme.tabular
            )
        }

        if (!plateLoad.isExact) {
            val warnTxt = s.plate.nearestWeightWarning(BarbellPlateSolver.formatWeightShort(plateLoad.actualTotalKg))
                .let { if (weightUnit == WeightUnit.LB) it.replace(s.common.kg, unitLabel) else it }
            Text(
                text = warnTxt,
                fontSize = 11.sp,
                color = p.warning,
                style = ForgeTheme.tabular
            )
        }
    }
}

private fun DrawScope.drawTitaniumPlate(
    x: Float,
    y: Float,
    w: Float,
    h: Float,
    style: PlateVisualStyle,
    measurer: TextMeasurer,
    border: Color
) {
    val rad = 3.5.dp.toPx()
    drawRoundRect(
        color = border,
        topLeft = Offset(x - 0.8f, y - 0.8f),
        size = Size(w + 1.6f, h + 1.6f),
        cornerRadius = CornerRadius(rad, rad)
    )
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(style.bodyTop, style.bodyBottom)),
        topLeft = Offset(x, y),
        size = Size(w, h),
        cornerRadius = CornerRadius(rad, rad)
    )
    // Top bevel specular glint
    drawRoundRect(
        color = Color.White.copy(alpha = 0.16f),
        topLeft = Offset(x + 1f, y + 1f),
        size = Size((w - 2f).coerceAtLeast(1f), 2.dp.toPx()),
        cornerRadius = CornerRadius(rad, rad)
    )
    // Calibrated accent stripe on top & bottom edges
    if (style.stripe != null) {
        val stripeH = 3.dp.toPx()
        drawRect(
            color = style.stripe,
            topLeft = Offset(x + 1.5.dp.toPx(), y + 4.dp.toPx()),
            size = Size((w - 3.dp.toPx()).coerceAtLeast(1f), stripeH)
        )
        drawRect(
            color = style.stripe,
            topLeft = Offset(x + 1.5.dp.toPx(), y + h - 7.dp.toPx()),
            size = Size((w - 3.dp.toPx()).coerceAtLeast(1f), stripeH)
        )
    }

    val res = measurer.measure(
        text = style.label,
        style = TextStyle(fontSize = 8.sp, fontWeight = FontWeight.Bold, color = style.text)
    )
    if (res.size.width <= w + 2.dp.toPx()) {
        drawText(
            textLayoutResult = res,
            topLeft = Offset(x + (w - res.size.width) / 2f, y + (h - res.size.height) / 2f)
        )
    }
}

@Composable
fun WarmupSetsList(
    warmups: List<WarmupSetPlan>,
    weightUnit: WeightUnit = WeightUnit.KG,
    modifier: Modifier = Modifier
) {
    val p = ForgeTheme.palette
    val s = ForgeTheme.strings
    val unitLabel = s.weightUnitShort(weightUnit)
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = s.plate.warmupTitle,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            color = p.ink3
        )
        warmups.forEach { w ->
            val summary = s.plateLoadSummary(w.plateLoad)
                .let { if (weightUnit == WeightUnit.LB) it.replace(s.common.kg, unitLabel) else it }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(p.surfaceElevated)
                    .padding(horizontal = 12.dp, vertical = 9.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${s.warmupLabel(w.label)} · ${BarbellPlateSolver.formatWeightShort(w.weightKg)} $unitLabel × ${w.reps}",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = p.ink,
                    style = ForgeTheme.tabular
                )
                Text(
                    text = summary,
                    fontSize = 11.sp,
                    color = p.ink3,
                    style = ForgeTheme.tabular
                )
            }
        }
    }
}
