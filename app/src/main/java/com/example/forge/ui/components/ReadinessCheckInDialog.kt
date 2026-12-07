package com.example.forge.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.forge.domain.math.MuscleRecoveryEngine
import com.example.forge.domain.math.ReadinessTier
import com.example.forge.ui.theme.ForgeTheme

data class ReadinessLaunchChoice(
    val readinessScore: Int?,
    val isDeload: Boolean,
    val weightMultiplier: Float,
    val rpeDelta: Float
)

@Composable
fun ReadinessCheckInDialog(
    initialDeload: Boolean,
    onConfirm: (ReadinessLaunchChoice) -> Unit,
    onDismiss: () -> Unit
) {
    val p = ForgeTheme.palette
    val c = ForgeTheme.strings.coaching
    var sleep by remember { mutableIntStateOf(4) }
    var energy by remember { mutableIntStateOf(4) }
    var recovery by remember { mutableIntStateOf(4) }

    val eval = remember(sleep, energy, recovery) {
        MuscleRecoveryEngine.evaluateReadiness(sleep, energy, recovery)
    }

    val tierColor = when (eval.tier) {
        ReadinessTier.HIGH -> p.success
        ReadinessTier.NORMAL -> p.accent
        ReadinessTier.LOW -> p.warning
        ReadinessTier.FATIGUED -> p.danger
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = p.surface,
        title = {
            Text(
                text = c.readinessDialogTitle,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = p.ink
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                ReadinessScaleRow(c.readinessSleepLabel, sleep) { sleep = it }
                ReadinessScaleRow(c.readinessEnergyLabel, energy) { energy = it }
                ReadinessScaleRow(c.readinessRecoveryLabel, recovery) { recovery = it }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(tierColor.copy(alpha = 0.14f))
                        .border(0.8.dp, tierColor.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                        .padding(10.dp)
                ) {
                    Text(
                        text = c.readinessTierSummary(eval.tier, eval.scorePct),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = tierColor,
                        lineHeight = 17.sp
                    )
                }
            }
        },
        confirmButton = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Button(
                    onClick = {
                        onConfirm(
                            ReadinessLaunchChoice(
                                readinessScore = eval.scorePct,
                                isDeload = initialDeload,
                                weightMultiplier = 1.0f,
                                rpeDelta = 0f
                            )
                        )
                    },
                    modifier = Modifier.fillMaxWidth().height(44.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = p.accent, contentColor = p.onAccent)
                ) {
                    Text(
                        text = if (initialDeload) c.readinessStartDeloadBtn else c.readinessStartPlannedBtn,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }

                if (!initialDeload && (eval.tier == ReadinessTier.LOW || eval.tier == ReadinessTier.FATIGUED)) {
                    OutlinedButton(
                        onClick = {
                            onConfirm(
                                ReadinessLaunchChoice(
                                    readinessScore = eval.scorePct,
                                    isDeload = eval.suggestDeload,
                                    weightMultiplier = eval.suggestedWeightMultiplier,
                                    rpeDelta = eval.suggestedRpeDelta
                                )
                            )
                        },
                        modifier = Modifier.fillMaxWidth().height(40.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = if (eval.suggestDeload) c.readinessStartDeloadBtn else c.readinessStartLightBtn,
                            color = tierColor,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(
                        onClick = {
                            onConfirm(
                                ReadinessLaunchChoice(
                                    readinessScore = null,
                                    isDeload = initialDeload,
                                    weightMultiplier = 1.0f,
                                    rpeDelta = 0f
                                )
                            )
                        }
                    ) {
                        Text(c.readinessSkipBtn, fontSize = 12.sp, color = p.ink3)
                    }
                }
            }
        }
    )
}

@Composable
private fun ReadinessScaleRow(
    label: String,
    value: Int,
    onSelect: (Int) -> Unit
) {
    val p = ForgeTheme.palette
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Text(label, fontSize = 12.sp, color = p.ink2, fontWeight = FontWeight.Medium)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            (1..5).forEach { score ->
                val selected = score == value
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (selected) p.accentSoft else p.surfaceElevated)
                        .border(1.dp, if (selected) p.accent else p.lineStrong, RoundedCornerShape(10.dp))
                        .clickable { onSelect(score) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = score.toString(),
                        fontSize = 13.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        color = if (selected) p.accent else p.ink2,
                        style = ForgeTheme.tabular
                    )
                }
            }
        }
    }
}
