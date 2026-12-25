package com.example.engine

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import android.net.Uri
import androidx.exifinterface.media.ExifInterface
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

data class ProcessedImageResult(
    val bitmap: Bitmap,
    val rotationDegrees: Int,
    val enhanced: Boolean,
    val penMarksFilteredPercent: Float
)

object ImageProcessor {
    private const val MAX_DIMENSION = 1800

    fun prepareBitmapForOcr(
        context: Context,
        uri: Uri,
        suppressPenMarks: Boolean = true,
        stretchContrast: Boolean = true
    ): ProcessedImageResult? {
        val resolver = context.contentResolver
        val rotation = readExifRotation(context, uri)

        val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, boundsOpts)
        }
        if (boundsOpts.outWidth <= 0 || boundsOpts.outHeight <= 0) return null

        val sampleSize = computeInSampleSize(boundsOpts.outWidth, boundsOpts.outHeight, MAX_DIMENSION)
        val decodeOpts = BitmapFactory.Options().apply {
            inSampleSize = sampleSize
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        val decoded = resolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, decodeOpts)
        } ?: return null

        val rotated = if (rotation != 0) {
            val matrix = Matrix().apply { postRotate(rotation.toFloat()) }
            val r = Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, matrix, true)
            if (r !== decoded) decoded.recycle()
            r
        } else {
            decoded
        }

        // Downscale strictly to MAX_DIMENSION on longest side and composite onto pure white paper background
        val longest = max(rotated.width, rotated.height)
        val targetW: Int
        val targetH: Int
        if (longest > MAX_DIMENSION) {
            val ratio = MAX_DIMENSION.toFloat() / longest.toFloat()
            targetW = max(1, (rotated.width * ratio).roundToInt())
            targetH = max(1, (rotated.height * ratio).roundToInt())
        } else {
            targetW = rotated.width
            targetH = rotated.height
        }

        val scaled = if (targetW != rotated.width || targetH != rotated.height) {
            val s = Bitmap.createScaledBitmap(rotated, targetW, targetH, true)
            if (s !== rotated) rotated.recycle()
            s
        } else {
            rotated
        }

        val composited = Bitmap.createBitmap(scaled.width, scaled.height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(composited)
        canvas.drawColor(Color.WHITE)
        canvas.drawBitmap(scaled, 0f, 0f, null)
        if (scaled !== composited) scaled.recycle()

        val pixelCount = composited.width * composited.height
        val pixels = IntArray(pixelCount)
        composited.getPixels(pixels, 0, composited.width, 0, 0, composited.width, composited.height)

        var filteredCount = 0
        var minLum = 255
        var maxLum = 0
        val hsv = FloatArray(3)

        if (suppressPenMarks || stretchContrast) {
            for (i in 0 until pixelCount) {
                val p = pixels[i]
                val r = (p shr 16) and 0xFF
                val g = (p shr 8) and 0xFF
                val b = p and 0xFF

                if (suppressPenMarks) {
                    Color.RGBToHSV(r, g, b, hsv)
                    val sat = hsv[1]
                    val value = hsv[2]
                    val hue = hsv[0]
                    // Suppress blue/red ballpoint ink, ticks, circles, underlines, and neon highlighters
                    val isNeonHighlighter = sat >= 0.30f && value >= 0.72f
                    val isColoredPenInk = sat >= 0.36f && value >= 0.22f && (
                        hue in 175f..285f || // blue/indigo/violet ballpoint
                        hue <= 28f || hue >= 325f || // red/pink/magenta ink
                        hue in 75f..165f // green ink/marker
                    )
                    if (isNeonHighlighter || isColoredPenInk) {
                        pixels[i] = Color.WHITE
                        filteredCount++
                        minLum = min(minLum, 255)
                        maxLum = 255
                        continue
                    }
                }

                if (stretchContrast) {
                    val lum = (0.299f * r + 0.587f * g + 0.114f * b).roundToInt()
                    if (lum < minLum) minLum = lum
                    if (lum > maxLum) maxLum = lum
                }
            }

            if (stretchContrast && maxLum - minLum in 25..220) {
                val range = (maxLum - minLum).toFloat()
                for (i in 0 until pixelCount) {
                    val p = pixels[i]
                    if (p == Color.WHITE) continue
                    val r = (p shr 16) and 0xFF
                    val g = (p shr 8) and 0xFF
                    val b = p and 0xFF
                    val nr = (((r - minLum) / range) * 255f).roundToInt().coerceIn(0, 255)
                    val ng = (((g - minLum) / range) * 255f).roundToInt().coerceIn(0, 255)
                    val nb = (((b - minLum) / range) * 255f).roundToInt().coerceIn(0, 255)
                    pixels[i] = Color.rgb(nr, ng, nb)
                }
            }

            composited.setPixels(pixels, 0, composited.width, 0, 0, composited.width, composited.height)
        }

        val percent = if (pixelCount > 0) (filteredCount * 100f) / pixelCount else 0f
        return ProcessedImageResult(
            bitmap = composited,
            rotationDegrees = rotation,
            enhanced = suppressPenMarks || stretchContrast,
            penMarksFilteredPercent = percent
        )
    }

    private fun readExifRotation(context: Context, uri: Uri): Int {
        return runCatching {
            context.contentResolver.openInputStream(uri)?.use { stream ->
                val exif = ExifInterface(stream)
                when (exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
                    ExifInterface.ORIENTATION_ROTATE_90 -> 90
                    ExifInterface.ORIENTATION_ROTATE_180 -> 180
                    ExifInterface.ORIENTATION_ROTATE_270 -> 270
                    else -> 0
                }
            } ?: 0
        }.getOrDefault(0)
    }

    private fun computeInSampleSize(width: Int, height: Int, maxDim: Int): Int {
        var inSampleSize = 1
        val longest = max(width, height)
        while ((longest / inSampleSize) > maxDim * 2) {
            inSampleSize *= 2
        }
        return inSampleSize
    }
}
