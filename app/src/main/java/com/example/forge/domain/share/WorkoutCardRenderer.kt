package com.example.forge.domain.share

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import androidx.core.content.FileProvider
import com.example.forge.data.local.entity.WorkoutSessionWithDetails
import com.example.forge.domain.i18n.AppStrings
import com.example.forge.domain.math.BarbellPlateSolver
import com.example.forge.domain.math.RtsRpeEngine
import com.example.forge.domain.math.WeightUnitConverter
import com.example.forge.domain.math.WorkoutAnalyticsEngine
import com.example.forge.domain.model.AccentOption
import com.example.forge.domain.model.SetType
import com.example.forge.domain.model.WeightMode
import com.example.forge.domain.model.WeightUnit
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Renders a crisp 1080x1350 dark FORGE workout summary PNG card locally on-device
 * and shares it through Android ShareSheet via FileProvider.
 */
object WorkoutCardRenderer {

    private const val WIDTH = 1080
    private const val HEIGHT = 1350

    fun renderAndShare(
        context: Context,
        session: WorkoutSessionWithDetails,
        strings: AppStrings,
        accent: AccentOption,
        weightUnit: WeightUnit,
        newPrCount: Int = 0
    ): Boolean {
        return runCatching {
            val bitmap = renderBitmap(session, strings, accent, weightUnit, newPrCount)
            val sharesDir = File(context.cacheDir, "shares").apply { mkdirs() }
            val outFile = File(sharesDir, "FORGE_Workout_${session.session.id.take(8)}.png")
            FileOutputStream(outFile).use { fos ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 95, fos)
            }
            bitmap.recycle()

            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                outFile
            )
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "FORGE · ${session.session.title}")
                clipData = ClipData.newRawUri(outFile.name, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(shareIntent, strings.analytics.shareWorkoutCardBtn).apply {
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
            true
        }.getOrDefault(false)
    }

    internal fun renderBitmap(
        session: WorkoutSessionWithDetails,
        strings: AppStrings,
        accent: AccentOption,
        weightUnit: WeightUnit,
        newPrCount: Int
    ): Bitmap {
        val bmp = Bitmap.createBitmap(WIDTH, HEIGHT, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)

        val accentInt = accent.hex.toInt()
        val bgTop = 0xFF0A0B0F.toInt()
        val bgBottom = 0xFF12151E.toInt()
        val cardFill = 0xFF171A24.toInt()
        val cardStroke = 0xFF282D3D.toInt()
        val ink = 0xFFF5F6FA.toInt()
        val ink2 = 0xFFA7B0C4.toInt()
        val ink3 = 0xFF6B748A.toInt()

        // Background gradient
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(0f, 0f, 0f, HEIGHT.toFloat(), bgTop, bgBottom, Shader.TileMode.CLAMP)
        }
        canvas.drawRect(0f, 0f, WIDTH.toFloat(), HEIGHT.toFloat(), bgPaint)

        // Subtle top accent glow bar
        val accentPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accentInt }
        canvas.drawRoundRect(RectF(64f, 64f, 200f, 76f), 6f, 6f, accentPaint)

        val boldType = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        val medType = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)

        val brandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accentInt
            textSize = 36f
            typeface = boldType
            letterSpacing = 0.16f
        }
        canvas.drawText("FORGE", 64f, 134f, brandPaint)

        val dateFmt = SimpleDateFormat("dd.MM.yyyy · HH:mm", Locale.getDefault())
        val datePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = ink3
            textSize = 28f
            typeface = medType
        }
        canvas.drawText(dateFmt.format(Date(session.session.startedAt)), 64f, 178f, datePaint)

        // Session Title
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = ink
            textSize = 54f
            typeface = boldType
        }
        val titleText = ellipsize(session.session.title, titlePaint, WIDTH - 128f)
        canvas.drawText(titleText, 64f, 256f, titlePaint)

        var y = 300f
        if (session.session.isDeload || newPrCount > 0) {
            val badgeText = when {
                newPrCount > 0 -> strings.workout.newPrsBanner(newPrCount)
                else -> strings.coaching.deloadBadge
            }
            val badgeBg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = (accentInt and 0x00FFFFFF) or 0x2E000000
            }
            val badgeTxtPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = accentInt
                textSize = 28f
                typeface = boldType
            }
            val tw = badgeTxtPaint.measureText(badgeText)
            canvas.drawRoundRect(RectF(64f, y, 64f + tw + 44f, y + 54f), 16f, 16f, badgeBg)
            canvas.drawText(badgeText, 86f, y + 37f, badgeTxtPaint)
            y += 76f
        }

        // 3 KPI tiles
        val durMin = (((session.session.finishedAt ?: System.currentTimeMillis()) - session.session.startedAt) / 60_000L)
            .toInt().coerceAtLeast(1)
        val totalSets = session.exercises.sumOf { ex -> ex.sets.count { it.isCompleted } }
        val tonnageKg = WorkoutAnalyticsEngine.sessionTonnageKg(session)
        val unitLabel = strings.weightUnitShort(weightUnit)
        val tonnageDisplay = "${WeightUnitConverter.formatTonnage(tonnageKg, weightUnit)} $unitLabel"

        val kpis = listOf(
            strings.workout.statTime to "$durMin ${strings.common.minShort}",
            strings.workout.statSets to totalSets.toString(),
            strings.workout.statTonnage to tonnageDisplay
        )

        val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = cardFill }
        val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = cardStroke
            style = Paint.Style.STROKE
            strokeWidth = 2.5f
        }
        val kpiLabelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = ink3; textSize = 24f; typeface = medType }
        val kpiValuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = ink; textSize = 40f; typeface = boldType }

        val gap = 20f
        val tileW = (WIDTH - 128f - gap * 2f) / 3f
        kpis.forEachIndexed { idx, (label, value) ->
            val left = 64f + idx * (tileW + gap)
            val rect = RectF(left, y, left + tileW, y + 148f)
            canvas.drawRoundRect(rect, 24f, 24f, cardPaint)
            canvas.drawRoundRect(rect, 24f, 24f, strokePaint)
            canvas.drawText(label, left + 24f, y + 52f, kpiLabelPaint)
            val fitVal = ellipsize(value, kpiValuePaint, tileW - 44f)
            canvas.drawText(fitVal, left + 24f, y + 114f, kpiValuePaint)
        }
        y += 184f

        // Muscle volume breakdown card
        val muscleSets = linkedMapOf<String, Int>()
        for (ex in session.exercises) {
            val done = ex.sets.count { it.isCompleted && it.setType != SetType.WARMUP }
            if (done > 0) {
                val mName = strings.enums.muscleGroup(ex.exercise.primaryMuscle)
                muscleSets[mName] = (muscleSets[mName] ?: 0) + done
            }
        }
        val topMuscles = muscleSets.entries.sortedByDescending { it.value }.take(4)
        if (topMuscles.isNotEmpty()) {
            val blockH = 74f + topMuscles.size * 58f
            val mRect = RectF(64f, y, WIDTH - 64f, y + blockH)
            canvas.drawRoundRect(mRect, 24f, 24f, cardPaint)
            canvas.drawRoundRect(mRect, 24f, 24f, strokePaint)

            val secTitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = ink2
                textSize = 26f
                typeface = boldType
            }
            canvas.drawText(strings.analytics.shareMusclesWorked, 92f, y + 48f, secTitlePaint)

            val maxSets = topMuscles.maxOf { it.value }.coerceAtLeast(1)
            val barTrackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF222735.toInt() }
            val namePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = ink; textSize = 27f; typeface = medType }
            val valPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accentInt; textSize = 27f; typeface = boldType }

            var rowY = y + 96f
            topMuscles.forEach { (mName, cnt) ->
                canvas.drawText(mName, 92f, rowY, namePaint)
                val barLeft = 360f
                val barRight = WIDTH - 200f
                val barTop = rowY - 22f
                val barBot = rowY - 4f
                canvas.drawRoundRect(RectF(barLeft, barTop, barRight, barBot), 9f, 9f, barTrackPaint)
                val fillRight = barLeft + (barRight - barLeft) * (cnt.toFloat() / maxSets.toFloat())
                canvas.drawRoundRect(RectF(barLeft, barTop, fillRight.coerceAtLeast(barLeft + 18f), barBot), 9f, 9f, accentPaint)
                canvas.drawText("$cnt", WIDTH - 140f, rowY, valPaint)
                rowY += 56f
            }
            y += blockH + 28f
        }

        // Top exercises highlight card
        val topExercises = session.exercises
            .sortedBy { it.sessionExercise.orderIndex }
            .filter { ex -> ex.sets.any { it.isCompleted } }
            .take(5)
        if (topExercises.isNotEmpty() && y < HEIGHT - 220f) {
            val exBlockH = (74f + topExercises.size * 68f).coerceAtMost(HEIGHT - 110f - y)
            val eRect = RectF(64f, y, WIDTH - 64f, y + exBlockH)
            canvas.drawRoundRect(eRect, 24f, 24f, cardPaint)
            canvas.drawRoundRect(eRect, 24f, 24f, strokePaint)

            val exTitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = ink2; textSize = 26f; typeface = boldType }
            canvas.drawText(strings.analytics.shareTopLifts, 92f, y + 48f, exTitlePaint)

            val exNamePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = ink; textSize = 28f; typeface = boldType }
            val exStatPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = ink2; textSize = 25f; typeface = medType }

            var exY = y + 102f
            for (ex in topExercises) {
                if (exY > y + exBlockH - 20f) break
                val working = ex.sets.filter { it.isCompleted && it.setType != SetType.WARMUP }
                val bestSet = working.maxByOrNull { st ->
                    RtsRpeEngine.calcE1RM(st.weightKg, st.reps, st.rpe ?: 9.5f) ?: (st.weightKg * st.reps)
                } ?: ex.sets.firstOrNull { it.isCompleted }
                val exName = ellipsize(strings.exerciseName(ex.exercise), exNamePaint, 540f)
                canvas.drawText(exName, 92f, exY, exNamePaint)

                if (bestSet != null) {
                    val statTxt = if (ex.exercise.weightMode == WeightMode.CARDIO) {
                        "${bestSet.reps} ${strings.common.minShort}"
                    } else {
                        val wStr = WeightUnitConverter.formatValue(bestSet.weightKg, weightUnit)
                        "${working.size.coerceAtLeast(1)}× · $wStr $unitLabel × ${bestSet.reps}"
                    }
                    val sw = exStatPaint.measureText(statTxt)
                    canvas.drawText(statTxt, WIDTH - 92f - sw, exY, exStatPaint)
                }
                exY += 64f
            }
        }

        // Footer
        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = ink3
            textSize = 24f
            typeface = medType
        }
        canvas.drawText("FORGE · Offline Strength Assistant", 64f, HEIGHT - 48f, footerPaint)

        return bmp
    }

    private fun ellipsize(text: String, paint: Paint, maxWidth: Float): String {
        if (paint.measureText(text) <= maxWidth) return text
        var end = text.length
        while (end > 1 && paint.measureText(text.substring(0, end) + "…") > maxWidth) {
            end--
        }
        return text.substring(0, end) + "…"
    }
}
