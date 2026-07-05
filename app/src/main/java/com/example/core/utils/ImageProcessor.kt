package com.example.core.utils

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.RadialGradient
import android.graphics.Shader
import com.example.domain.model.EditorParams
import com.example.domain.model.FilterType
import kotlin.math.max
import kotlin.math.min

object ImageProcessor {

    /**
     * Applies manual editing parameters and filters to the source bitmap and returns a modified copy.
     */
    fun applyAdjustments(source: Bitmap, params: EditorParams): Bitmap {
        val result = Bitmap.createBitmap(source.width, source.height, source.config ?: Bitmap.Config.ARGB_8888)
        val canvas = Canvas(result)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)

        // Combine basic adjustments into a single ColorMatrix to optimize performance
        val matrix = ColorMatrix()
        
        // 1. Exposure & Brightness
        val exposureScale = 1.0f + params.exposure
        val brightnessOffset = params.brightness * 255f
        val expBrightMatrix = ColorMatrix(floatArrayOf(
            exposureScale, 0f, 0f, 0f, brightnessOffset,
            0f, exposureScale, 0f, 0f, brightnessOffset,
            0f, 0f, exposureScale, 0f, brightnessOffset,
            0f, 0f, 0f, 1f, 0f
        ))
        matrix.postConcat(expBrightMatrix)

        // 2. Contrast
        val contrastScale = params.contrast + 1.0f
        val contrastOffset = 128f * (1.0f - contrastScale)
        val contrastMatrix = ColorMatrix(floatArrayOf(
            contrastScale, 0f, 0f, 0f, contrastOffset,
            0f, contrastScale, 0f, 0f, contrastOffset,
            0f, 0f, contrastScale, 0f, contrastOffset,
            0f, 0f, 0f, 1f, 0f
        ))
        matrix.postConcat(contrastMatrix)

        // 3. Saturation & Vibrance (vibrance acts as a boosted saturation slider for simplicity)
        val satMatrix = ColorMatrix()
        val finalSat = (params.saturation + params.vibrance * 0.5f) + 1.0f
        satMatrix.setSaturation(finalSat)
        matrix.postConcat(satMatrix)

        // 4. Tint and Color Balance
        val tempR = if (params.temperature > 0) params.temperature * 30f else 0f
        val tempB = if (params.temperature < 0) -params.temperature * 30f else 0f
        val tintG = params.tint * 20f
        val balanceMatrix = ColorMatrix(floatArrayOf(
            1f, 0f, 0f, 0f, tempR,
            0f, 1f, 0f, 0f, tintG,
            0f, 0f, 1f, 0f, tempB,
            0f, 0f, 0f, 1f, 0f
        ))
        matrix.postConcat(balanceMatrix)

        // Apply filters directly into the matrix if any
        applyFilterMatrix(params.activeFilter, params.filterIntensity, matrix)

        // Apply the consolidated color matrix filter
        paint.colorFilter = ColorMatrixColorFilter(matrix)
        canvas.drawBitmap(source, 0f, 0f, paint)

        // 5. Vignette (radial dark overlay)
        if (params.vignette > 0f) {
            val vignettePaint = Paint(Paint.ANTI_ALIAS_FLAG)
            val cx = source.width / 2f
            val cy = source.height / 2f
            val radius = max(source.width, source.height) * 0.8f
            
            val colors = intArrayOf(
                Color.TRANSPARENT,
                Color.argb((params.vignette * 180).toInt(), 0, 0, 0),
                Color.argb((params.vignette * 240).toInt(), 0, 0, 0)
            )
            val stops = floatArrayOf(0.3f, 0.7f, 1.0f)
            
            val vignetteGradient = RadialGradient(cx, cy, radius, colors, stops, Shader.TileMode.CLAMP)
            vignettePaint.shader = vignetteGradient
            vignettePaint.xfermode = PorterDuffXfermode(PorterDuff.Mode.SRC_OVER)
            canvas.drawRect(0f, 0f, source.width.toFloat(), source.height.toFloat(), vignettePaint)
        }

        // 6. Grain simulation (subtle noise dots)
        if (params.grain > 0f) {
            val grainPaint = Paint(Paint.ANTI_ALIAS_FLAG)
            val numDots = (source.width * source.height * 0.05f * params.grain).toInt()
            val random = java.util.Random(1337)
            grainPaint.color = Color.argb((params.grain * 45).toInt(), 255, 255, 255)
            
            for (i in 0 until min(numDots, 150000)) {
                val rx = random.nextFloat() * source.width
                val ry = random.nextFloat() * source.height
                val rRadius = 1f + random.nextFloat() * 1.5f
                canvas.drawCircle(rx, ry, rRadius, grainPaint)
            }
        }

        // 7. Fade (lift blacks)
        if (params.fade > 0f) {
            val fadePaint = Paint(Paint.ANTI_ALIAS_FLAG)
            fadePaint.color = Color.argb((params.fade * 40).toInt(), 128, 128, 128)
            fadePaint.xfermode = PorterDuffXfermode(PorterDuff.Mode.LIGHTEN)
            canvas.drawRect(0f, 0f, source.width.toFloat(), source.height.toFloat(), fadePaint)
        }

        return result
    }

    private fun applyFilterMatrix(filter: FilterType, intensity: Float, baseMatrix: ColorMatrix) {
        val filterMatrix = when (filter) {
            FilterType.NONE -> return
            FilterType.CINEMATIC -> ColorMatrix(floatArrayOf(
                0.95f, 0.05f, 0f, 0f, 0f,
                0f, 1.1f, 0f, 0f, -10f,
                0.05f, 0f, 0.85f, 0f, 10f,
                0f, 0f, 0f, 1f, 0f
            ))
            FilterType.FILM -> ColorMatrix(floatArrayOf(
                0.9f, 0.1f, 0.05f, 0f, 15f,
                0.05f, 0.95f, 0f, 0f, 5f,
                0f, 0.1f, 0.8f, 0f, 25f,
                0f, 0f, 0f, 1f, 0f
            ))
            FilterType.VINTAGE -> ColorMatrix(floatArrayOf(
                0.85f, 0.1f, 0f, 0f, 20f,
                0.05f, 0.85f, 0.1f, 0f, 10f,
                0f, 0.1f, 0.75f, 0f, -5f,
                0f, 0f, 0f, 1f, 0f
            ))
            FilterType.BW -> ColorMatrix(floatArrayOf(
                0.299f, 0.587f, 0.114f, 0f, 0f,
                0.299f, 0.587f, 0.114f, 0f, 0f,
                0.299f, 0.587f, 0.114f, 0f, 0f,
                0f, 0f, 0f, 1f, 0f
            ))
            FilterType.CYBERPUNK -> ColorMatrix(floatArrayOf(
                0.7f, 0.1f, 0.2f, 0f, 40f,
                0.1f, 0.6f, 0.3f, 0f, -20f,
                0.3f, 0.1f, 1.2f, 0f, 50f,
                0f, 0f, 0f, 1f, 0f
            ))
            FilterType.RETRO -> ColorMatrix(floatArrayOf(
                0.9f, 0f, 0f, 0f, 30f,
                0f, 0.85f, 0f, 0f, 15f,
                0f, 0f, 0.7f, 0f, -10f,
                0f, 0f, 0f, 1f, 0f
            ))
            FilterType.PORTRAIT -> ColorMatrix(floatArrayOf(
                1.05f, 0f, 0f, 0f, 5f,
                0f, 0.98f, 0f, 0f, 2f,
                0f, 0f, 0.95f, 0f, -2f,
                0f, 0f, 0f, 1f, 0f
            ))
            FilterType.WEDDING -> ColorMatrix(floatArrayOf(
                1.02f, 0.02f, 0.01f, 0f, 8f,
                0.01f, 1.03f, 0.01f, 0f, 5f,
                0.01f, 0.02f, 1.05f, 0f, 2f,
                0f, 0f, 0f, 1f, 0f
            ))
            FilterType.FASHION -> ColorMatrix(floatArrayOf(
                1.1f, 0f, 0f, 0f, 10f,
                0f, 1.05f, 0f, 0f, 5f,
                0f, 0f, 1.02f, 0f, 0f,
                0f, 0f, 0f, 1f, 0f
            ))
            FilterType.BEAUTY -> ColorMatrix(floatArrayOf(
                1.05f, 0.05f, 0f, 0f, 15f,
                0f, 1.02f, 0.03f, 0f, 10f,
                0f, 0f, 1.0f, 0f, 5f,
                0f, 0f, 0f, 1f, 0f
            ))
            FilterType.STREET -> ColorMatrix(floatArrayOf(
                0.95f, 0.05f, 0f, 0f, -5f,
                0.05f, 0.95f, 0f, 0f, -5f,
                0f, 0.05f, 1.05f, 0f, 10f,
                0f, 0f, 0f, 1f, 0f
            ))
            FilterType.TRAVEL -> ColorMatrix(floatArrayOf(
                1.05f, 0f, 0.05f, 0f, 12f,
                0f, 1.08f, 0f, 0f, 10f,
                0f, 0.02f, 1.02f, 0f, 5f,
                0f, 0f, 0f, 1f, 0f
            ))
            FilterType.FOOD -> ColorMatrix(floatArrayOf(
                1.1f, 0.05f, 0f, 0f, 15f,
                0.05f, 1.1f, 0f, 0f, 15f,
                0f, 0f, 0.95f, 0f, -10f,
                0f, 0f, 0f, 1f, 0f
            ))
            FilterType.NIGHT -> ColorMatrix(floatArrayOf(
                0.8f, 0.1f, 0.1f, 0f, -10f,
                0.05f, 0.85f, 0.1f, 0f, -15f,
                0.1f, 0.1f, 1.15f, 0f, 25f,
                0f, 0f, 0f, 1f, 0f
            ))
            FilterType.NATURE -> ColorMatrix(floatArrayOf(
                0.9f, 0.1f, 0f, 0f, -5f,
                0f, 1.15f, 0.05f, 0f, 10f,
                0.05f, 0f, 0.9f, 0f, -5f,
                0f, 0f, 0f, 1f, 0f
            ))
            FilterType.LUXURY -> ColorMatrix(floatArrayOf(
                1.05f, 0f, 0f, 0f, 20f,
                0f, 1.0f, 0.05f, 0f, 15f,
                0f, 0f, 0.85f, 0f, 5f,
                0f, 0f, 0f, 1f, 0f
            ))
            FilterType.INSTAGRAM -> ColorMatrix(floatArrayOf(
                0.98f, 0.02f, 0f, 0f, 10f,
                0f, 1.02f, 0.02f, 0f, 12f,
                0f, 0f, 1.05f, 0f, 5f,
                0f, 0f, 0f, 1f, 0f
            ))
        }

        // Interpolate between base matrix and filter matrix based on filter intensity
        val resultMatrix = ColorMatrix()
        val baseArr = baseMatrix.array
        val filterArr = filterMatrix.array
        val blendedArr = FloatArray(20)
        
        for (i in 0 until 20) {
            blendedArr[i] = baseArr[i] * (1f - intensity) + filterArr[i] * intensity
        }
        
        resultMatrix.set(blendedArr)
        baseMatrix.set(resultMatrix)
    }
}
