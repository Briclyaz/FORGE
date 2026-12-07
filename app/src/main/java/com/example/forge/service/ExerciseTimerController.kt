package com.example.forge.service

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.VibrationEffect
import android.os.VibratorManager
import com.example.forge.domain.model.ExerciseTimerMode
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin

enum class IntervalPhase {
    WORK,
    REST,
    DONE
}

data class ExerciseTimerState(
    val mode: ExerciseTimerMode = ExerciseTimerMode.STOPWATCH,
    val isRunning: Boolean = false,
    val elapsedSeconds: Int = 0,
    val remainingSeconds: Int = 60,
    val targetSeconds: Int = 60,
    val workSeconds: Int = 20,
    val restSeconds: Int = 10,
    val totalRounds: Int = 8,
    val currentRound: Int = 1,
    val phase: IntervalPhase = IntervalPhase.WORK,
    val amrapRounds: Int = 0,
    val soundEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true
) {
    val displaySeconds: Int
        get() = if (mode == ExerciseTimerMode.STOPWATCH) elapsedSeconds else remainingSeconds.coerceAtLeast(0)

    val formattedTime: String
        get() {
            val safe = displaySeconds.coerceAtLeast(0)
            val m = safe / 60
            val s = safe % 60
            return "%02d:%02d".format(m, s)
        }

    val progress: Float
        get() = when (mode) {
            ExerciseTimerMode.STOPWATCH -> ((elapsedSeconds % 60) / 60f)
            ExerciseTimerMode.COUNTDOWN, ExerciseTimerMode.AMRAP ->
                if (targetSeconds > 0) (remainingSeconds.toFloat() / targetSeconds.toFloat()).coerceIn(0f, 1f) else 0f
            ExerciseTimerMode.EMOM ->
                if (workSeconds > 0) (remainingSeconds.toFloat() / workSeconds.toFloat()).coerceIn(0f, 1f) else 0f
            ExerciseTimerMode.TABATA -> {
                val denom = if (phase == IntervalPhase.WORK) workSeconds else restSeconds
                if (denom > 0) (remainingSeconds.toFloat() / denom.toFloat()).coerceIn(0f, 1f) else 0f
            }
        }
}

object ExerciseTimerController {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var tickJob: Job? = null

    private val _state = MutableStateFlow(ExerciseTimerState())
    val state: StateFlow<ExerciseTimerState> = _state.asStateFlow()

    fun configureFeedback(soundEnabled: Boolean, hapticsEnabled: Boolean) {
        _state.update { it.copy(soundEnabled = soundEnabled, hapticsEnabled = hapticsEnabled) }
    }

    fun selectMode(mode: ExerciseTimerMode) {
        stopInternal()
        _state.update { cur ->
            when (mode) {
                ExerciseTimerMode.STOPWATCH -> cur.copy(
                    mode = mode, isRunning = false, elapsedSeconds = 0, phase = IntervalPhase.WORK
                )
                ExerciseTimerMode.COUNTDOWN -> cur.copy(
                    mode = mode, isRunning = false, targetSeconds = 60, remainingSeconds = 60, phase = IntervalPhase.WORK
                )
                ExerciseTimerMode.EMOM -> cur.copy(
                    mode = mode, isRunning = false, workSeconds = 60, totalRounds = 10, currentRound = 1,
                    remainingSeconds = 60, phase = IntervalPhase.WORK
                )
                ExerciseTimerMode.TABATA -> cur.copy(
                    mode = mode, isRunning = false, workSeconds = 20, restSeconds = 10, totalRounds = 8,
                    currentRound = 1, remainingSeconds = 20, phase = IntervalPhase.WORK
                )
                ExerciseTimerMode.AMRAP -> cur.copy(
                    mode = mode, isRunning = false, targetSeconds = 600, remainingSeconds = 600,
                    amrapRounds = 0, phase = IntervalPhase.WORK
                )
            }
        }
    }

    fun configureCountdown(seconds: Int) {
        stopInternal()
        val safe = seconds.coerceIn(5, 3600)
        _state.update {
            it.copy(
                isRunning = false,
                targetSeconds = safe,
                remainingSeconds = safe,
                phase = IntervalPhase.WORK,
                amrapRounds = if (it.mode == ExerciseTimerMode.AMRAP) 0 else it.amrapRounds
            )
        }
    }

    fun configureIntervals(workSec: Int, restSec: Int, rounds: Int) {
        stopInternal()
        val safeWork = workSec.coerceIn(5, 600)
        val safeRest = restSec.coerceIn(0, 300)
        val safeRounds = rounds.coerceIn(1, 60)
        _state.update {
            it.copy(
                isRunning = false,
                workSeconds = safeWork,
                restSeconds = safeRest,
                totalRounds = safeRounds,
                currentRound = 1,
                remainingSeconds = safeWork,
                phase = IntervalPhase.WORK
            )
        }
    }

    fun incrementAmrapRound(delta: Int = 1) {
        _state.update { it.copy(amrapRounds = (it.amrapRounds + delta).coerceAtLeast(0)) }
    }

    fun toggleRun(context: Context) {
        val cur = _state.value
        if (cur.isRunning) {
            stopInternal()
            _state.update { it.copy(isRunning = false) }
            return
        }
        if (cur.phase == IntervalPhase.DONE) {
            reset()
        }
        _state.update { it.copy(isRunning = true) }
        val appCtx = context.applicationContext
        tickJob?.cancel()
        tickJob = scope.launch {
            while (true) {
                delay(1000L)
                val st = _state.value
                if (!st.isRunning) break
                stepOneSecond(appCtx, st)
            }
        }
    }

    fun reset() {
        stopInternal()
        _state.update { cur ->
            when (cur.mode) {
                ExerciseTimerMode.STOPWATCH -> cur.copy(isRunning = false, elapsedSeconds = 0, phase = IntervalPhase.WORK)
                ExerciseTimerMode.COUNTDOWN -> cur.copy(isRunning = false, remainingSeconds = cur.targetSeconds, phase = IntervalPhase.WORK)
                ExerciseTimerMode.EMOM -> cur.copy(isRunning = false, currentRound = 1, remainingSeconds = cur.workSeconds, phase = IntervalPhase.WORK)
                ExerciseTimerMode.TABATA -> cur.copy(isRunning = false, currentRound = 1, remainingSeconds = cur.workSeconds, phase = IntervalPhase.WORK)
                ExerciseTimerMode.AMRAP -> cur.copy(isRunning = false, remainingSeconds = cur.targetSeconds, amrapRounds = 0, phase = IntervalPhase.WORK)
            }
        }
    }

    private fun stopInternal() {
        tickJob?.cancel()
        tickJob = null
    }

    private fun stepOneSecond(context: Context, st: ExerciseTimerState) {
        when (st.mode) {
            ExerciseTimerMode.STOPWATCH -> {
                _state.update { it.copy(elapsedSeconds = it.elapsedSeconds + 1) }
            }
            ExerciseTimerMode.COUNTDOWN, ExerciseTimerMode.AMRAP -> {
                val next = st.remainingSeconds - 1
                if (next <= 0) {
                    stopInternal()
                    _state.update { it.copy(isRunning = false, remainingSeconds = 0, phase = IntervalPhase.DONE) }
                    playCue(context, st, isFinish = true)
                } else {
                    _state.update { it.copy(remainingSeconds = next) }
                    if (next in 1..3) playCue(context, st, isFinish = false, highPitch = false)
                }
            }
            ExerciseTimerMode.EMOM -> {
                val next = st.remainingSeconds - 1
                if (next <= 0) {
                    if (st.currentRound >= st.totalRounds) {
                        stopInternal()
                        _state.update { it.copy(isRunning = false, remainingSeconds = 0, phase = IntervalPhase.DONE) }
                        playCue(context, st, isFinish = true)
                    } else {
                        _state.update {
                            it.copy(currentRound = it.currentRound + 1, remainingSeconds = it.workSeconds)
                        }
                        playCue(context, st, isFinish = false, highPitch = true)
                    }
                } else {
                    _state.update { it.copy(remainingSeconds = next) }
                    if (next in 1..3) playCue(context, st, isFinish = false, highPitch = false)
                }
            }
            ExerciseTimerMode.TABATA -> {
                val next = st.remainingSeconds - 1
                if (next <= 0) {
                    if (st.phase == IntervalPhase.WORK) {
                        if (st.currentRound >= st.totalRounds && st.restSeconds <= 0) {
                            stopInternal()
                            _state.update { it.copy(isRunning = false, remainingSeconds = 0, phase = IntervalPhase.DONE) }
                            playCue(context, st, isFinish = true)
                        } else if (st.restSeconds > 0 && st.currentRound < st.totalRounds) {
                            _state.update { it.copy(phase = IntervalPhase.REST, remainingSeconds = it.restSeconds) }
                            playCue(context, st, isFinish = false, highPitch = false)
                        } else {
                            stopInternal()
                            _state.update { it.copy(isRunning = false, remainingSeconds = 0, phase = IntervalPhase.DONE) }
                            playCue(context, st, isFinish = true)
                        }
                    } else {
                        _state.update {
                            it.copy(
                                phase = IntervalPhase.WORK,
                                currentRound = it.currentRound + 1,
                                remainingSeconds = it.workSeconds
                            )
                        }
                        playCue(context, st, isFinish = false, highPitch = true)
                    }
                } else {
                    _state.update { it.copy(remainingSeconds = next) }
                    if (next in 1..3) playCue(context, st, isFinish = false, highPitch = false)
                }
            }
        }
    }

    private fun playCue(
        context: Context,
        st: ExerciseTimerState,
        isFinish: Boolean,
        highPitch: Boolean = true
    ) {
        if (st.hapticsEnabled) {
            runCatching {
                val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                val vibrator = vm?.defaultVibrator
                val effect = if (isFinish) {
                    VibrationEffect.createWaveform(longArrayOf(0, 140, 80, 220), -1)
                } else {
                    VibrationEffect.createOneShot(60L, VibrationEffect.DEFAULT_AMPLITUDE)
                }
                vibrator?.vibrate(effect)
            }
        }
        if (st.soundEnabled) {
            scope.launch(Dispatchers.IO) {
                runCatching {
                    val notes = when {
                        isFinish -> listOf(880.0 to 0.14, 1174.7 to 0.24)
                        highPitch -> listOf(987.8 to 0.12)
                        else -> listOf(587.3 to 0.08)
                    }
                    playSynthesizedNotes(notes)
                }
            }
        }
    }

    private fun playSynthesizedNotes(notes: List<Pair<Double, Double>>) {
        val sampleRate = 22050
        val totalSamples = notes.sumOf { (sampleRate * it.second).toInt() }
        val pcm = ShortArray(totalSamples)
        var offset = 0
        for ((freq, dur) in notes) {
            val count = (sampleRate * dur).toInt()
            for (i in 0 until count) {
                val env = (1.0 - i.toDouble() / count).coerceIn(0.0, 1.0)
                val sample = sin(2.0 * PI * freq * i / sampleRate) * env * 0.5
                pcm[offset + i] = (sample * Short.MAX_VALUE).toInt().toShort()
            }
            offset += count
        }
        val track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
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
        Thread.sleep((notes.sumOf { it.second } * 1000).toLong() + 80L)
        track.release()
    }
}
