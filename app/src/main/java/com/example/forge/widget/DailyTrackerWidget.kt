package com.example.forge.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.updateAll
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.example.forge.ForgeApp
import com.example.forge.MainActivity
import com.example.forge.data.local.entity.DailyTrackerEntity
import com.example.forge.domain.i18n.StringsRegistry
import com.example.forge.domain.math.BodyMetricsEngine
import com.example.forge.domain.math.WorkoutAnalyticsEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.util.Locale
import kotlin.math.roundToInt

private data class TrackerWidgetSnapshot(
    val accentHex: Long,
    val headerLabel: String,
    val kcalLine: String,
    val proteinLine: String,
    val stepsLine: String,
    val waterLine: String,
    val addWaterBtn: String,
    val addStepsBtn: String
)

class DailyTrackerWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val snapshot = withContext(Dispatchers.IO) {
            val app = context.applicationContext as ForgeApp
            val prefs = app.preferencesRepository.preferencesFlow.first()
            val s = StringsRegistry.get(prefs.language)
            val todayEpoch = LocalDate.now().toEpochDay()
            val todayEntry = app.repository.trackerDays.first().find { it.epochDay == todayEpoch }
            val completed = app.repository.completedSessions.first()
            val trainedToday = completed.any {
                WorkoutAnalyticsEngine.sessionEpochDay(it.session.startedAt) == todayEpoch
            }
            val isTrain = todayEntry?.isTrainingDayOverride ?: trainedToday
            val targetKcal = if (isTrain) prefs.trainTargetKcal else prefs.restTargetKcal

            val kcal = BodyMetricsEngine.calcKcal(todayEntry?.proteinG, todayEntry?.fatG, todayEntry?.carbsG)
            val protein = todayEntry?.proteinG ?: 0
            val steps = todayEntry?.steps ?: 0
            val water = todayEntry?.waterLiters ?: 0f
            val waterStr = String.format(Locale.US, "%.2f", water).trimEnd('0').trimEnd('.')

            TrackerWidgetSnapshot(
                accentHex = prefs.accentOption.hex,
                headerLabel = s.ecosystem.widgetTodayHeader,
                kcalLine = s.ecosystem.widgetKcalLabel(kcal, targetKcal),
                proteinLine = s.ecosystem.widgetProteinShort(protein),
                stepsLine = s.ecosystem.widgetStepsShort(steps),
                waterLine = s.ecosystem.widgetWaterShort(waterStr.ifBlank { "0" }),
                addWaterBtn = s.ecosystem.widgetAddWaterBtn,
                addStepsBtn = s.ecosystem.widgetAddStepsBtn
            )
        }

        provideContent {
            DailyTrackerWidgetContent(snapshot)
        }
    }
}

@Composable
private fun DailyTrackerWidgetContent(data: TrackerWidgetSnapshot) {
    val bg = Color(0xFF13151B)
    val surfaceElev = Color(0xFF1E222D)
    val accent = Color(data.accentHex)
    val ink = Color(0xFFF5F6FA)
    val ink2 = Color(0xFF9CA3B5)

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .cornerRadius(20.dp)
            .background(bg)
            .padding(14.dp),
        verticalAlignment = Alignment.Vertical.CenterVertically
    ) {
        Row(
            modifier = GlanceModifier
                .fillMaxWidth()
                .clickable(actionStartActivity<MainActivity>()),
            verticalAlignment = Alignment.Vertical.CenterVertically
        ) {
            Text(
                text = "FORGE · ${data.headerLabel}",
                style = TextStyle(
                    color = ColorProvider(accent),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            )
            Spacer(GlanceModifier.defaultWeight())
            Text(
                text = data.proteinLine,
                style = TextStyle(color = ColorProvider(ink2), fontSize = 11.sp, fontWeight = FontWeight.Medium)
            )
        }

        Spacer(GlanceModifier.height(5.dp))
        Text(
            text = data.kcalLine,
            style = TextStyle(
                color = ColorProvider(ink),
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            ),
            maxLines = 1,
            modifier = GlanceModifier.clickable(actionStartActivity<MainActivity>())
        )
        Spacer(GlanceModifier.height(2.dp))
        Text(
            text = "${data.stepsLine} · ${data.waterLine}",
            style = TextStyle(color = ColorProvider(ink2), fontSize = 11.sp),
            maxLines = 1,
            modifier = GlanceModifier.clickable(actionStartActivity<MainActivity>())
        )

        Spacer(GlanceModifier.height(10.dp))
        Row(modifier = GlanceModifier.fillMaxWidth()) {
            Box(
                modifier = GlanceModifier
                    .defaultWeight()
                    .height(34.dp)
                    .cornerRadius(11.dp)
                    .background(surfaceElev)
                    .clickable(actionRunCallback<AddWaterActionCallback>()),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = data.addWaterBtn,
                    style = TextStyle(
                        color = ColorProvider(accent),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
            Spacer(GlanceModifier.width(8.dp))
            Box(
                modifier = GlanceModifier
                    .defaultWeight()
                    .height(34.dp)
                    .cornerRadius(11.dp)
                    .background(surfaceElev)
                    .clickable(actionRunCallback<AddStepsActionCallback>()),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = data.addStepsBtn,
                    style = TextStyle(
                        color = ColorProvider(accent),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        }
    }
}

class AddWaterActionCallback : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        withContext(Dispatchers.IO) {
            val app = context.applicationContext as ForgeApp
            val today = LocalDate.now().toEpochDay()
            val cur = app.repository.trackerDays.first().find { it.epochDay == today }
                ?: DailyTrackerEntity(epochDay = today)
            val nextWater = (((cur.waterLiters ?: 0f) + 0.25f) * 100f).roundToInt() / 100f
            app.repository.saveTrackerDay(cur.copy(waterLiters = nextWater))
        }
        DailyTrackerWidget().updateAll(context)
    }
}

class AddStepsActionCallback : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        withContext(Dispatchers.IO) {
            val app = context.applicationContext as ForgeApp
            val today = LocalDate.now().toEpochDay()
            val cur = app.repository.trackerDays.first().find { it.epochDay == today }
                ?: DailyTrackerEntity(epochDay = today)
            app.repository.saveTrackerDay(cur.copy(steps = (cur.steps ?: 0) + 1000))
        }
        DailyTrackerWidget().updateAll(context)
    }
}

class DailyTrackerWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = DailyTrackerWidget()
}
