package com.example.forge.service

import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat
import com.example.forge.domain.i18n.AppLanguage
import com.example.forge.domain.i18n.StringsRegistry
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlin.math.ceil

data class RestTimerState(
    val isPanelOpen: Boolean = false,
    val isRunning: Boolean = false,
    val totalSeconds: Int = 90,
    val remainingSeconds: Int = 90,
    val endTimeMillis: Long = 0L,
    val label: String = StringsRegistry.get(AppLanguage.systemDefault()).timer.defaultRestLabel,
    val soundEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val language: AppLanguage = AppLanguage.systemDefault()
) {
    val progress: Float
        get() = if (totalSeconds > 0) (remainingSeconds.toFloat() / totalSeconds.toFloat()).coerceIn(0f, 1f) else 0f

    val formatted: String
        get() {
            val safe = remainingSeconds.coerceAtLeast(0)
            val m = safe / 60
            val s = safe % 60
            return "%02d:%02d".format(m, s)
        }
}

object RestTimerController {
    private val _state = MutableStateFlow(RestTimerState())
    val state: StateFlow<RestTimerState> = _state.asStateFlow()

    fun configureFeedback(
        soundEnabled: Boolean,
        hapticsEnabled: Boolean,
        language: AppLanguage = _state.value.language
    ) {
        val defaultRu = StringsRegistry.get(AppLanguage.RU).timer.defaultRestLabel
        val defaultEn = StringsRegistry.get(AppLanguage.EN).timer.defaultRestLabel
        _state.update {
            val updatedLabel = if (it.label == defaultRu || it.label == defaultEn) {
                StringsRegistry.get(language).timer.defaultRestLabel
            } else it.label
            it.copy(soundEnabled = soundEnabled, hapticsEnabled = hapticsEnabled, language = language, label = updatedLabel)
        }
    }

    fun togglePanel(forceOpen: Boolean? = null) {
        _state.update { it.copy(isPanelOpen = forceOpen ?: !it.isPanelOpen) }
    }

    fun start(
        context: Context,
        seconds: Int,
        label: String = StringsRegistry.get(_state.value.language).timer.defaultRestLabel
    ) {
        val safeSec = seconds.coerceAtLeast(5)
        val end = System.currentTimeMillis() + safeSec * 1000L
        _state.update {
            it.copy(
                isPanelOpen = true,
                isRunning = true,
                totalSeconds = safeSec,
                remainingSeconds = safeSec,
                endTimeMillis = end,
                label = label
            )
        }
        sendServiceAction(context, RestTimerService.ACTION_START)
    }

    fun toggleRun(context: Context) {
        val cur = _state.value
        if (cur.isRunning) {
            pause(context)
        } else {
            val rem = if (cur.remainingSeconds <= 0) cur.totalSeconds else cur.remainingSeconds
            val end = System.currentTimeMillis() + rem * 1000L
            _state.update {
                it.copy(isRunning = true, remainingSeconds = rem, endTimeMillis = end)
            }
            sendServiceAction(context, RestTimerService.ACTION_START)
        }
    }

    fun pause(context: Context) {
        val cur = _state.value
        val rem = if (cur.isRunning && cur.endTimeMillis > 0L) {
            ceil((cur.endTimeMillis - System.currentTimeMillis()) / 1000.0).toInt().coerceAtLeast(0)
        } else cur.remainingSeconds
        _state.update { it.copy(isRunning = false, remainingSeconds = rem, endTimeMillis = 0L) }
        sendServiceAction(context, RestTimerService.ACTION_PAUSE)
    }

    fun adjust(context: Context, deltaSeconds: Int) {
        val cur = _state.value
        val newRem = (cur.remainingSeconds + deltaSeconds).coerceAtLeast(5)
        val newTotal = maxOf(cur.totalSeconds, newRem)
        val newEnd = if (cur.isRunning) System.currentTimeMillis() + newRem * 1000L else 0L
        _state.update {
            it.copy(totalSeconds = newTotal, remainingSeconds = newRem, endTimeMillis = newEnd)
        }
        if (cur.isRunning) {
            sendServiceAction(context, RestTimerService.ACTION_UPDATE)
        }
    }

    fun reset(context: Context) {
        _state.update {
            it.copy(isRunning = false, remainingSeconds = it.totalSeconds, endTimeMillis = 0L)
        }
        sendServiceAction(context, RestTimerService.ACTION_STOP)
    }

    internal fun updateRemaining(secondsLeft: Int) {
        _state.update { it.copy(remainingSeconds = secondsLeft.coerceAtLeast(0)) }
    }

    internal fun markFinished() {
        _state.update { it.copy(isRunning = false, remainingSeconds = 0, endTimeMillis = 0L) }
    }

    private fun sendServiceAction(context: Context, action: String) {
        val intent = Intent(context, RestTimerService::class.java).apply { this.action = action }
        runCatching {
            if (action == RestTimerService.ACTION_START) {
                ContextCompat.startForegroundService(context, intent)
            } else {
                context.startService(intent)
            }
        }
    }
}
