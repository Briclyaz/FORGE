package com.example.forge.widget

import android.content.Context
import androidx.glance.appwidget.updateAll

object ForgeWidgetUpdater {
    suspend fun refreshAll(context: Context) {
        runCatching { WorkoutSummaryWidget().updateAll(context) }
        runCatching { DailyTrackerWidget().updateAll(context) }
    }
}
