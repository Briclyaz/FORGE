package com.example.forge.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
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
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.example.forge.ForgeApp
import com.example.forge.MainActivity
import com.example.forge.domain.i18n.StringsRegistry
import com.example.forge.domain.math.MuscleRecoveryEngine
import com.example.forge.domain.math.WorkoutAnalyticsEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

private data class WorkoutWidgetSnapshot(
    val accentHex: Long,
    val headerLabel: String,
    val streakLine: String,
    val programName: String,
    val nextDayTitle: String,
    val startLabel: String
)

class WorkoutSummaryWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val snapshot = withContext(Dispatchers.IO) {
            val app = context.applicationContext as ForgeApp
            val prefs = app.preferencesRepository.preferencesFlow.first()
            val s = StringsRegistry.get(prefs.language)
            val activeProgram = app.repository.activeProgram.first()
            val completed = app.repository.completedSessions.first()

            val targetDays = WorkoutAnalyticsEngine.inferWeeklyTargetDays(activeProgram)
            val streak = WorkoutAnalyticsEngine.computeWeeklyStreak(completed, targetDays)
            val meso = MuscleRecoveryEngine.analyzeMesocycle(activeProgram, completed)

            val progTitle = activeProgram?.let { s.programName(it.program) } ?: "FORGE"
            val nextDay = meso.nextSuggestedDay?.let { d ->
                "${s.dayCodeDisplay(d.day.code)} · ${s.programDayTitle(d.day)}"
            } ?: s.ecosystem.widgetFreeWorkout

            WorkoutWidgetSnapshot(
                accentHex = prefs.accentOption.hex,
                headerLabel = s.ecosystem.widgetNextWorkout,
                streakLine = s.ecosystem.widgetStreakShort(
                    streak.currentStreakWeeks,
                    streak.thisWeekDone,
                    streak.weeklyTargetDays
                ),
                programName = progTitle,
                nextDayTitle = nextDay,
                startLabel = s.ecosystem.widgetStartBtn
            )
        }

        provideContent {
            WorkoutWidgetContent(snapshot)
        }
    }
}

@Composable
private fun WorkoutWidgetContent(data: WorkoutWidgetSnapshot) {
    val bg = Color(0xFF13151B)
    val accent = Color(data.accentHex)
    val ink = Color(0xFFF5F6FA)
    val ink2 = Color(0xFF9CA3B5)
    val onAccent = Color(0xFF090A0D)

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .cornerRadius(20.dp)
            .background(bg)
            .clickable(actionStartActivity<MainActivity>())
            .padding(14.dp),
        verticalAlignment = Alignment.Vertical.CenterVertically
    ) {
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.Vertical.CenterVertically
        ) {
            Text(
                text = "FORGE",
                style = TextStyle(
                    color = ColorProvider(accent),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            )
            Spacer(GlanceModifier.defaultWeight())
            Text(
                text = data.streakLine,
                style = TextStyle(
                    color = ColorProvider(ink2),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
            )
        }

        Spacer(GlanceModifier.height(6.dp))
        Text(
            text = data.headerLabel,
            style = TextStyle(color = ColorProvider(ink2), fontSize = 10.sp),
            maxLines = 1
        )
        Text(
            text = data.nextDayTitle,
            style = TextStyle(
                color = ColorProvider(ink),
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            ),
            maxLines = 1
        )
        Text(
            text = data.programName,
            style = TextStyle(color = ColorProvider(ink2), fontSize = 11.sp),
            maxLines = 1
        )

        Spacer(GlanceModifier.height(10.dp))
        Box(
            modifier = GlanceModifier
                .fillMaxWidth()
                .height(34.dp)
                .cornerRadius(11.dp)
                .background(accent)
                .clickable(actionStartActivity<MainActivity>()),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = data.startLabel,
                style = TextStyle(
                    color = ColorProvider(onAccent),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            )
        }
    }
}

class WorkoutSummaryWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = WorkoutSummaryWidget()
}
