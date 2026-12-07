package com.example.forge.worker

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.forge.ForgeApp
import com.example.forge.MainActivity
import com.example.forge.R
import com.example.forge.domain.i18n.StringsRegistry
import com.example.forge.domain.math.WorkoutAnalyticsEngine
import kotlinx.coroutines.flow.first
import java.time.LocalDate
import java.time.ZonedDateTime

class ReminderWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    companion object {
        private const val CHANNEL_ID = "forge_reminders_channel"
        private const val NOTIF_ID_WORKOUT = 4101
        private const val NOTIF_ID_EVENING = 4102
    }

    override suspend fun doWork(): Result {
        val app = applicationContext as? ForgeApp ?: return Result.success()
        val prefs = app.preferencesRepository.preferencesFlow.first()
        val strings = StringsRegistry.get(prefs.language)
        val kind = inputData.getString(ReminderScheduler.KEY_REMINDER_KIND) ?: ReminderScheduler.KIND_WORKOUT
        val today = LocalDate.now()
        val todayEpoch = today.toEpochDay()

        when (kind) {
            ReminderScheduler.KIND_WORKOUT -> {
                if (prefs.workoutReminderEnabled) {
                    val sessions = app.repository.completedSessions.first()
                    val alreadyTrainedToday = sessions.any {
                        WorkoutAnalyticsEngine.sessionEpochDay(it.session.startedAt) == todayEpoch
                    }
                    if (!alreadyTrainedToday) {
                        postNotification(
                            notifId = NOTIF_ID_WORKOUT,
                            title = strings.ecosystem.reminderWorkoutNotifTitle,
                            body = strings.ecosystem.reminderWorkoutNotifBody,
                            channelName = strings.ecosystem.remindersChannelName,
                            channelDesc = strings.ecosystem.remindersChannelDesc
                        )
                    }
                }
            }
            ReminderScheduler.KIND_EVENING -> {
                if (prefs.eveningTrackerReminderEnabled && prefs.enableNutritionTracker) {
                    val todayEntry = app.repository.trackerDays.first().find { it.epochDay == todayEpoch }
                    val hasNutrition = (todayEntry?.proteinG ?: 0) > 0 ||
                        (todayEntry?.fatG ?: 0) > 0 ||
                        (todayEntry?.carbsG ?: 0) > 0
                    val hasWeight = todayEntry?.bodyWeightKg != null
                    if (!hasNutrition || !hasWeight) {
                        postNotification(
                            notifId = NOTIF_ID_EVENING,
                            title = strings.ecosystem.reminderEveningNotifTitle,
                            body = strings.ecosystem.reminderEveningNotifBody,
                            channelName = strings.ecosystem.remindersChannelName,
                            channelDesc = strings.ecosystem.remindersChannelDesc
                        )
                    }
                }
            }
        }

        // Schedule the next occurrence strictly in the future
        ReminderScheduler.sync(applicationContext, prefs, ZonedDateTime.now().plusMinutes(2))
        return Result.success()
    }

    private fun postNotification(
        notifId: Int,
        title: String,
        body: String,
        channelName: String,
        channelDesc: String
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                applicationContext,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }

        val nm = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channel = NotificationChannel(CHANNEL_ID, channelName, NotificationManager.IMPORTANCE_DEFAULT).apply {
            description = channelDesc
        }
        nm.createNotificationChannel(channel)

        val openIntent = Intent(applicationContext, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pi = PendingIntent.getActivity(
            applicationContext,
            notifId,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notif = NotificationCompat.Builder(applicationContext, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setContentIntent(pi)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()

        nm.notify(notifId, notif)
    }
}
