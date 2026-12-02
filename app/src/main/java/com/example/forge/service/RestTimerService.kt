package com.example.forge.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.IBinder
import android.os.VibrationEffect
import android.os.VibratorManager
import androidx.core.app.NotificationCompat
import com.example.forge.MainActivity
import com.example.forge.domain.i18n.StringsRegistry
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.ceil
import kotlin.math.exp
import kotlin.math.sin

class RestTimerService : Service() {

    companion object {
        const val CHANNEL_TIMER = "forge_rest_timer"
        const val CHANNEL_DONE = "forge_rest_done"
        const val NOTIFICATION_ID = 1001
        const val DONE_NOTIFICATION_ID = 1002

        const val ACTION_START = "com.example.forge.TIMER_START"
        const val ACTION_PAUSE = "com.example.forge.TIMER_PAUSE"
        const val ACTION_ADD_15 = "com.example.forge.TIMER_ADD_15"
        const val ACTION_UPDATE = "com.example.forge.TIMER_UPDATE"
        const val ACTION_STOP = "com.example.forge.TIMER_STOP"
    }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var tickJob: Job? = null

    override fun onCreate() {
        super.onCreate()
        ensureChannels()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        ensureChannels()
        when (intent?.action) {
            ACTION_START, ACTION_UPDATE -> {
                startForeground(NOTIFICATION_ID, buildRunningNotification())
                startTicking()
            }
            ACTION_PAUSE -> {
                tickJob?.cancel()
                val nm = getSystemService(NotificationManager::class.java)
                nm.notify(NOTIFICATION_ID, buildRunningNotification())
            }
            ACTION_ADD_15 -> {
                RestTimerController.adjust(this, 15)
                val nm = getSystemService(NotificationManager::class.java)
                nm.notify(NOTIFICATION_ID, buildRunningNotification())
            }
            ACTION_STOP -> {
                tickJob?.cancel()
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
            }
        }
        return START_NOT_STICKY
    }

    private fun startTicking() {
        tickJob?.cancel()
        tickJob = scope.launch {
            while (isActive) {
                val st = RestTimerController.state.value
                if (!st.isRunning) break
                val diffMs = st.endTimeMillis - System.currentTimeMillis()
                if (diffMs <= 0L) {
                    RestTimerController.markFinished()
                    onTimerFinished(st)
                    break
                } else {
                    val leftSec = ceil(diffMs / 1000.0).toInt()
                    if (leftSec != st.remainingSeconds) {
                        RestTimerController.updateRemaining(leftSec)
                    }
                }
                delay(250L)
            }
        }
    }

    private fun onTimerFinished(st: RestTimerState) {
        if (st.hapticsEnabled) triggerVibration()
        if (st.soundEnabled) playSoftChime()

        val s = StringsRegistry.get(st.language)
        val nm = getSystemService(NotificationManager::class.java)
        val openIntent = PendingIntent.getActivity(
            this, 0,
            Intent(this, MainActivity::class.java).apply { flags = Intent.FLAG_ACTIVITY_SINGLE_TOP },
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val doneNotif = NotificationCompat.Builder(this, CHANNEL_DONE)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle(s.timer.notifDoneTitle)
            .setContentText(s.timer.notifDoneBody(st.label))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(openIntent)
            .build()
        nm.notify(DONE_NOTIFICATION_ID, doneNotif)

        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun buildRunningNotification(): Notification {
        val st = RestTimerController.state.value
        val s = StringsRegistry.get(st.language)
        val openIntent = PendingIntent.getActivity(
            this, 0,
            Intent(this, MainActivity::class.java).apply { flags = Intent.FLAG_ACTIVITY_SINGLE_TOP },
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val add15Intent = PendingIntent.getService(
            this, 1,
            Intent(this, RestTimerService::class.java).apply { action = ACTION_ADD_15 },
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val pauseOrResumeIntent = PendingIntent.getService(
            this, 2,
            Intent(this, RestTimerService::class.java).apply {
                action = if (st.isRunning) ACTION_PAUSE else ACTION_START
            },
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val stopIntent = PendingIntent.getService(
            this, 3,
            Intent(this, RestTimerService::class.java).apply { action = ACTION_STOP },
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val builder = NotificationCompat.Builder(this, CHANNEL_TIMER)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle("${st.label} · ${st.formatted}")
            .setContentText(if (st.isRunning) s.timer.notifActiveText else s.timer.notifPausedText)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setContentIntent(openIntent)
            .addAction(0, "+15${s.common.secShort}", add15Intent)
            .addAction(0, if (st.isRunning) s.timer.pauseBtn else s.timer.startBtn, pauseOrResumeIntent)
            .addAction(0, s.timer.stopBtn, stopIntent)

        if (st.isRunning && st.endTimeMillis > System.currentTimeMillis()) {
            builder.setWhen(st.endTimeMillis)
                .setUsesChronometer(true)
                .setChronometerCountDown(true)
        }
        return builder.build()
    }

    private fun triggerVibration() {
        runCatching {
            val vm = getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
            val effect = VibrationEffect.createWaveform(longArrayOf(0, 140, 80, 180), -1)
            vm.defaultVibrator.vibrate(effect)
        }
    }

    private fun playSoftChime() {
        scope.launch(Dispatchers.IO) {
            runCatching {
                val sampleRate = 22050
                val notes = listOf(784.0 to 0.16, 1046.5 to 0.24)
                val gapSamples = (0.06 * sampleRate).toInt()
                val totalSamples = notes.sumOf { (it.second * sampleRate).toInt() } + gapSamples
                val pcm = ShortArray(totalSamples)
                var offset = 0
                notes.forEachIndexed { idx, (freq, dur) ->
                    val count = (dur * sampleRate).toInt()
                    for (i in 0 until count) {
                        val t = i.toDouble() / sampleRate
                        val env = exp(-t * 8.0)
                        val sample = sin(2.0 * PI * freq * t) * env * 0.35
                        pcm[offset + i] = (sample * Short.MAX_VALUE).toInt().toShort()
                    }
                    offset += count
                    if (idx == 0) offset += gapSamples
                }
                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(pcm.size * 2)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()
                track.write(pcm, 0, pcm.size)
                track.play()
                delay(550L)
                track.release()
            }
        }
    }

    private fun ensureChannels() {
        val s = StringsRegistry.get(RestTimerController.state.value.language)
        val nm = getSystemService(NotificationManager::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val running = NotificationChannel(
                CHANNEL_TIMER,
                s.timer.channelRunningName,
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = s.timer.channelRunningDesc
                setShowBadge(false)
            }
            val done = NotificationChannel(
                CHANNEL_DONE,
                s.timer.channelDoneName,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = s.timer.channelDoneDesc
            }
            nm.createNotificationChannel(running)
            nm.createNotificationChannel(done)
        }
    }

    override fun onDestroy() {
        tickJob?.cancel()
        scope.cancel()
        super.onDestroy()
    }
}
