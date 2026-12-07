package com.example.forge.data.media

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import kotlin.math.max

/**
 * Stores progress photos privately inside app-internal filesDir/progress_photos/
 * so they remain completely hidden from Android's public Gallery and other apps.
 */
object ProgressPhotoStore {
    private const val DIR_NAME = "progress_photos"
    private const val MAX_EDGE_PX = 1440

    fun resolveFile(context: Context, relativePath: String): File =
        File(context.filesDir, relativePath)

    suspend fun importFromUri(
        context: Context,
        sourceUri: Uri,
        photoId: String
    ): String? = withContext(Dispatchers.IO) {
        runCatching {
            val dir = File(context.filesDir, DIR_NAME).apply { mkdirs() }
            val outFile = File(dir, "$photoId.jpg")

            // Decode bounds first for memory-safe downsampling
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(sourceUri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, bounds)
            }
            val longest = max(bounds.outWidth, bounds.outHeight)
            var sampleSize = 1
            while (longest / sampleSize > MAX_EDGE_PX * 2) {
                sampleSize *= 2
            }

            val orientation = context.contentResolver.openInputStream(sourceUri)?.use { stream ->
                runCatching {
                    ExifInterface(stream).getAttributeInt(
                        ExifInterface.TAG_ORIENTATION,
                        ExifInterface.ORIENTATION_NORMAL
                    )
                }.getOrDefault(ExifInterface.ORIENTATION_NORMAL)
            } ?: ExifInterface.ORIENTATION_NORMAL

            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            val rawBitmap = context.contentResolver.openInputStream(sourceUri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOpts)
            } ?: return@withContext null

            val orientedBitmap = applyExifOrientation(rawBitmap, orientation)
            if (orientedBitmap !== rawBitmap) rawBitmap.recycle()

            val finalBitmap = scaleDownIfNeeded(orientedBitmap, MAX_EDGE_PX)
            FileOutputStream(outFile).use { fos ->
                finalBitmap.compress(Bitmap.CompressFormat.JPEG, 86, fos)
            }
            if (finalBitmap !== orientedBitmap) finalBitmap.recycle()
            orientedBitmap.recycle()

            "$DIR_NAME/$photoId.jpg"
        }.getOrNull()
    }

    fun deleteFile(context: Context, relativePath: String) {
        runCatching {
            val file = resolveFile(context, relativePath)
            if (file.exists()) file.delete()
        }
    }

    private fun applyExifOrientation(src: Bitmap, orientation: Int): Bitmap {
        val matrix = Matrix()
        when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
            ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
            ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
            ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.postScale(-1f, 1f)
            ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.postScale(1f, -1f)
            ExifInterface.ORIENTATION_TRANSPOSE -> {
                matrix.postRotate(90f)
                matrix.postScale(-1f, 1f)
            }
            ExifInterface.ORIENTATION_TRANSVERSE -> {
                matrix.postRotate(270f)
                matrix.postScale(-1f, 1f)
            }
            else -> return src
        }
        return runCatching {
            Bitmap.createBitmap(src, 0, 0, src.width, src.height, matrix, true)
        }.getOrDefault(src)
    }

    private fun scaleDownIfNeeded(src: Bitmap, maxEdge: Int): Bitmap {
        val w = src.width
        val h = src.height
        val longest = max(w, h)
        if (longest <= maxEdge || longest <= 0) return src
        val ratio = maxEdge.toFloat() / longest.toFloat()
        val nw = (w * ratio).toInt().coerceAtLeast(1)
        val nh = (h * ratio).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(src, nw, nh, true)
    }
}
