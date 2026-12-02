package com.example.forge.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.forge.ui.theme.ForgeTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun SplashOverlay(
    visible: Boolean,
    accentColor: Color,
    bgColor: Color = Color(0xFF090A0D),
    onFinished: () -> Unit
) {
    val plateScale = remember { Animatable(0.84f) }
    val plateAlpha = remember { Animatable(0f) }
    val monogramProgress = remember { Animatable(0f) }
    val strikeProgress = remember { Animatable(0f) }
    val emberGlow = remember { Animatable(0f) }
    val textProgress = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        launch {
            plateAlpha.animateTo(1f, tween(durationMillis = 280, easing = FastOutSlowInEasing))
        }
        launch {
            plateScale.animateTo(
                1f,
                spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        }
        launch {
            delay(100L)
            monogramProgress.animateTo(1f, tween(durationMillis = 320, easing = FastOutSlowInEasing))
        }
        launch {
            delay(220L)
            strikeProgress.animateTo(1f, tween(durationMillis = 260, easing = FastOutSlowInEasing))
            emberGlow.animateTo(1f, tween(durationMillis = 220, easing = FastOutSlowInEasing))
        }
        launch {
            delay(300L)
            textProgress.animateTo(1f, tween(durationMillis = 360, easing = FastOutSlowInEasing))
        }
        delay(1080L)
        onFinished()
    }

    AnimatedVisibility(
        visible = visible,
        exit = fadeOut(animationSpec = tween(260, easing = FastOutSlowInEasing))
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(bgColor)
                .clickable(
                    indication = null,
                    interactionSource = remember { MutableInteractionSource() }
                ) { onFinished() },
            contentAlignment = Alignment.Center
        ) {
            // Ambient forged ember glow
            Canvas(modifier = Modifier.fillMaxSize()) {
                val glowRadius = size.minDimension * (0.38f + 0.08f * emberGlow.value)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            accentColor.copy(alpha = 0.24f * plateAlpha.value + 0.10f * emberGlow.value),
                            accentColor.copy(alpha = 0.06f * plateAlpha.value),
                            Color.Transparent
                        ),
                        center = center,
                        radius = glowRadius
                    ),
                    radius = glowRadius,
                    center = center
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Canvas(modifier = Modifier.size(132.dp)) {
                    val s = size.width / 108f
                    fun px(v: Float) = v * s

                    val cx = size.width / 2f
                    val cy = size.height / 2f

                    scale(scale = plateScale.value, pivot = Offset(cx, cy)) {
                        val pAlpha = plateAlpha.value

                        // Octagonal forged weight plate
                        val platePath = Path().apply {
                            moveTo(px(34f), px(25f))
                            lineTo(px(74f), px(25f))
                            lineTo(px(83f), px(34f))
                            lineTo(px(83f), px(74f))
                            lineTo(px(74f), px(83f))
                            lineTo(px(34f), px(83f))
                            lineTo(px(25f), px(74f))
                            lineTo(px(25f), px(34f))
                            close()
                        }
                        drawPath(
                            path = platePath,
                            color = Color(0xFF13161E).copy(alpha = pAlpha)
                        )
                        drawPath(
                            path = platePath,
                            color = Color(0xFF2D3342).copy(alpha = pAlpha),
                            style = Stroke(width = px(1.6f), join = StrokeJoin.Miter)
                        )

                        // Inner calibrated precision ring
                        val innerPath = Path().apply {
                            moveTo(px(36.5f), px(28f))
                            lineTo(px(71.5f), px(28f))
                            lineTo(px(80f), px(36.5f))
                            lineTo(px(80f), px(71.5f))
                            lineTo(px(71.5f), px(80f))
                            lineTo(px(36.5f), px(80f))
                            lineTo(px(28f), px(71.5f))
                            lineTo(px(28f), px(36.5f))
                            close()
                        }
                        drawPath(
                            path = innerPath,
                            color = accentColor.copy(alpha = 0.25f * pAlpha),
                            style = Stroke(width = px(0.9f))
                        )

                        // Calibrated side plate notches
                        val notchAlpha = (0.35f + 0.65f * strikeProgress.value) * pAlpha
                        drawRect(
                            color = accentColor.copy(alpha = notchAlpha),
                            topLeft = Offset(px(29f), px(47f)),
                            size = androidx.compose.ui.geometry.Size(px(2.2f), px(14f))
                        )
                        drawRect(
                            color = accentColor.copy(alpha = notchAlpha),
                            topLeft = Offset(px(76.8f), px(47f)),
                            size = androidx.compose.ui.geometry.Size(px(2.2f), px(14f))
                        )

                        // Bold chamfered Titanium "F" body
                        val mProg = monogramProgress.value
                        if (mProg > 0.01f) {
                            val shiftY = (1f - mProg) * px(8f)
                            val fBody = Path().apply {
                                moveTo(px(43f), px(34f) + shiftY)
                                lineTo(px(71f), px(34f) + shiftY)
                                lineTo(px(67f), px(43f) + shiftY)
                                lineTo(px(49f), px(43f) + shiftY)
                                lineTo(px(49f), px(71f) + shiftY)
                                lineTo(px(46f), px(74f) + shiftY)
                                lineTo(px(39f), px(74f) + shiftY)
                                lineTo(px(39f), px(38f) + shiftY)
                                close()
                            }
                            drawPath(
                                path = fBody,
                                brush = Brush.linearGradient(
                                    colors = listOf(
                                        Color(0xFFFFFFFF).copy(alpha = mProg),
                                        Color(0xFFD5DAE6).copy(alpha = mProg)
                                    ),
                                    start = Offset(px(39f), px(34f)),
                                    end = Offset(px(68f), px(74f))
                                )
                            )
                        }

                        // Neon-Orange forged middle strike
                        val stProg = strikeProgress.value
                        if (stProg > 0.01f) {
                            val endTopX = px(51f) + px(14.5f) * stProg
                            val endBotX = px(51f) + px(11f) * stProg
                            val strikePath = Path().apply {
                                moveTo(px(51f), px(50.5f))
                                lineTo(endTopX, px(50.5f))
                                lineTo(endBotX, px(58.5f))
                                lineTo(px(51f), px(58.5f))
                                close()
                            }
                            drawPath(
                                path = strikePath,
                                brush = Brush.linearGradient(
                                    colors = listOf(
                                        Color(0xFFFF8A5B).copy(alpha = stProg),
                                        accentColor.copy(alpha = stProg)
                                    ),
                                    start = Offset(px(51f), px(50.5f)),
                                    end = Offset(px(65.5f), px(58.5f))
                                )
                            )
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.graphicsLayer {
                        alpha = textProgress.value
                        translationY = (1f - textProgress.value) * 18f
                    }
                ) {
                    Text(
                        text = "F O R G E",
                        fontSize = 30.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 5.sp,
                        color = Color(0xFFF5F6FA)
                    )
                    Spacer(Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .width(36.dp)
                            .height(2.dp)
                            .background(accentColor)
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = ForgeTheme.strings.splash.tagline,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 2.2.sp,
                        color = Color(0xFF9CA3B5)
                    )
                }
            }
        }
    }
}
