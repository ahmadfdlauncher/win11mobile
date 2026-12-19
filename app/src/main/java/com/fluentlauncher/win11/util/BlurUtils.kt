package com.fluentlauncher.win11.util

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.Shader
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

object BlurUtils {

    suspend fun generateBloomWallpaper(
        darkMode: Boolean,
        width: Int = 540,
        height: Int = 1170
    ): Bitmap = withContext(Dispatchers.Default) {
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val w = width.toFloat()
        val h = height.toFloat()

        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = if (darkMode) {
                LinearGradient(
                    0f, 0f, w, h,
                    intArrayOf(
                        Color.parseColor("#020818"),
                        Color.parseColor("#04163A"),
                        Color.parseColor("#08295F"),
                        Color.parseColor("#040D22")
                    ),
                    floatArrayOf(0f, 0.35f, 0.72f, 1f),
                    Shader.TileMode.CLAMP
                )
            } else {
                LinearGradient(
                    0f, 0f, w, h,
                    intArrayOf(
                        Color.parseColor("#D6E8FF"),
                        Color.parseColor("#EBF4FF"),
                        Color.parseColor("#C2DDFF"),
                        Color.parseColor("#B0CEFF")
                    ),
                    floatArrayOf(0f, 0.35f, 0.75f, 1f),
                    Shader.TileMode.CLAMP
                )
            }
        }
        canvas.drawRect(0f, 0f, w, h, bgPaint)

        val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                w * 0.50f, h * 0.48f, w * 0.85f,
                if (darkMode) {
                    intArrayOf(
                        Color.parseColor("#CC147BFF"),
                        Color.parseColor("#7721A6FF"),
                        Color.parseColor("#00001840")
                    )
                } else {
                    intArrayOf(
                        Color.parseColor("#CC6BB5FF"),
                        Color.parseColor("#663A8EFF"),
                        Color.parseColor("#00D6E8FF")
                    )
                },
                floatArrayOf(0f, 0.45f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, w, h, glowPaint)

        val petals = if (darkMode) {
            listOf(
                PetalSpec(0.50f, 0.52f, 0.46f, 0.30f, -32f, "#0F5FFF", "#3FD1FF"),
                PetalSpec(0.46f, 0.47f, 0.40f, 0.27f, 24f, "#1A86FF", "#7AF0FF"),
                PetalSpec(0.57f, 0.54f, 0.36f, 0.24f, 58f, "#0A3FC4", "#2AC4FF"),
                PetalSpec(0.40f, 0.55f, 0.35f, 0.22f, -68f, "#0046B8", "#5AE3FF"),
                PetalSpec(0.51f, 0.46f, 0.27f, 0.19f, 5f, "#43B2FF", "#C2F7FF")
            )
        } else {
            listOf(
                PetalSpec(0.50f, 0.52f, 0.46f, 0.30f, -32f, "#0B5ED7", "#53D0FF"),
                PetalSpec(0.46f, 0.47f, 0.40f, 0.27f, 24f, "#2181FF", "#8BE6FF"),
                PetalSpec(0.57f, 0.54f, 0.36f, 0.24f, 58f, "#0047B3", "#36B8FF"),
                PetalSpec(0.40f, 0.55f, 0.35f, 0.22f, -68f, "#1769E0", "#76DFFF"),
                PetalSpec(0.51f, 0.46f, 0.27f, 0.19f, 5f, "#5BC3FF", "#E0F8FF")
            )
        }

        petals.forEach { p ->
            canvas.save()
            val cx = w * p.cx
            val cy = h * p.cy
            val rx = w * p.rx
            val ry = h * p.ry
            canvas.rotate(p.angle, cx, cy)

            val path = Path().apply {
                moveTo(cx, cy - ry)
                cubicTo(cx + rx * 0.95f, cy - ry * 0.8f, cx + rx, cy + ry * 0.45f, cx, cy + ry * 0.82f)
                cubicTo(cx - rx, cy + ry * 0.45f, cx - rx * 0.95f, cy - ry * 0.8f, cx, cy - ry)
                close()
            }

            val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(
                    cx - rx * 0.6f, cy - ry,
                    cx + rx * 0.6f, cy + ry * 0.8f,
                    Color.parseColor(p.startHex),
                    Color.parseColor(p.endHex),
                    Shader.TileMode.CLAMP
                )
                alpha = if (darkMode) 175 else 190
            }
            canvas.drawPath(path, paint)

            val rimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 2.5f
                color = Color.argb(if (darkMode) 95 else 120, 220, 246, 255)
            }
            canvas.drawPath(path, rimPaint)
            canvas.restore()
        }

        bitmap
    }

    private data class PetalSpec(
        val cx: Float,
        val cy: Float,
        val rx: Float,
        val ry: Float,
        val angle: Float,
        val startHex: String,
        val endHex: String
    )

    suspend fun loadScaledBitmapFromFile(
        path: String,
        maxDimension: Int = 1440
    ): Bitmap? = withContext(Dispatchers.IO) {
        runCatching {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(path, bounds)
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return@withContext null

            var sample = 1
            while (max(bounds.outWidth / sample, bounds.outHeight / sample) > maxDimension) {
                sample *= 2
            }

            val opts = BitmapFactory.Options().apply {
                inSampleSize = sample
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
            BitmapFactory.decodeFile(path, opts)
        }.getOrNull()
    }

    suspend fun createBlurredBackdrop(
        source: Bitmap,
        radius: Int
    ): Bitmap = withContext(Dispatchers.Default) {
        val clampedRadius = radius.coerceIn(2, 28)
        val scaleFactor = 0.2f
        val targetW = max(16, (source.width * scaleFactor).roundToInt())
        val targetH = max(16, (source.height * scaleFactor).roundToInt())

        val scaled = Bitmap.createScaledBitmap(source, targetW, targetH, true)
        val pixels = IntArray(targetW * targetH)
        val temp = IntArray(targetW * targetH)
        scaled.getPixels(pixels, 0, targetW, 0, 0, targetW, targetH)

        val passRadius = max(1, (clampedRadius * 0.45f).roundToInt())
        repeat(3) {
            boxBlurHorizontal(pixels, temp, targetW, targetH, passRadius)
            boxBlurVertical(temp, pixels, targetW, targetH, passRadius)
        }

        val blurred = Bitmap.createBitmap(targetW, targetH, Bitmap.Config.ARGB_8888)
        blurred.setPixels(pixels, 0, targetW, 0, 0, targetW, targetH)
        if (scaled !== source) scaled.recycle()
        blurred
    }

    private fun boxBlurHorizontal(
        src: IntArray,
        dst: IntArray,
        w: Int,
        h: Int,
        radius: Int
    ) {
        val window = radius * 2 + 1
        for (y in 0 until h) {
            val rowOffset = y * w
            var rSum = 0
            var gSum = 0
            var bSum = 0

            for (i in -radius..radius) {
                val px = src[rowOffset + i.coerceIn(0, w - 1)]
                rSum += (px shr 16) and 0xFF
                gSum += (px shr 8) and 0xFF
                bSum += px and 0xFF
            }

            for (x in 0 until w) {
                dst[rowOffset + x] = (0xFF shl 24) or
                    ((rSum / window) shl 16) or
                    ((gSum / window) shl 8) or
                    (bSum / window)

                val pOut = src[rowOffset + max(0, x - radius)]
                val pIn = src[rowOffset + min(w - 1, x + radius + 1)]

                rSum += ((pIn shr 16) and 0xFF) - ((pOut shr 16) and 0xFF)
                gSum += ((pIn shr 8) and 0xFF) - ((pOut shr 8) and 0xFF)
                bSum += (pIn and 0xFF) - (pOut and 0xFF)
            }
        }
    }

    private fun boxBlurVertical(
        src: IntArray,
        dst: IntArray,
        w: Int,
        h: Int,
        radius: Int
    ) {
        val window = radius * 2 + 1
        for (x in 0 until w) {
            var rSum = 0
            var gSum = 0
            var bSum = 0

            for (i in -radius..radius) {
                val px = src[i.coerceIn(0, h - 1) * w + x]
                rSum += (px shr 16) and 0xFF
                gSum += (px shr 8) and 0xFF
                bSum += px and 0xFF
            }

            for (y in 0 until h) {
                dst[y * w + x] = (0xFF shl 24) or
                    ((rSum / window) shl 16) or
                    ((gSum / window) shl 8) or
                    (bSum / window)

                val pOut = src[max(0, y - radius) * w + x]
                val pIn = src[min(h - 1, y + radius + 1) * w + x]

                rSum += ((pIn shr 16) and 0xFF) - ((pOut shr 16) and 0xFF)
                gSum += ((pIn shr 8) and 0xFF) - ((pOut shr 8) and 0xFF)
                bSum += (pIn and 0xFF) - (pOut and 0xFF)
            }
        }
    }
}
