package com.antharjala.watch.ui.widget

import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.View
import androidx.annotation.ColorInt
import com.antharjala.watch.R

/**
 * Custom view for displaying groundwater depth as an animated vertical scale.
 * Shows water fill, depth levels, and stress indicators.
 */
class WaterDepthScaleView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textSize = 32f
        typeface = Typeface.DEFAULT_BOLD
    }
    private val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textSize = 24f
        color = Color.GRAY
    }

    // State variables
    var maxDepth: Float = 100f              // Maximum depth in feet
    var currentDepth: Float = 50f           // Current water depth
    var villageAvgDepth: Float = 55f        // Village average for comparison
    var animationProgress: Float = 0f       // 0 to 1 for animation
        set(value) {
            field = value.coerceIn(0f, 1f)
            invalidate()
        }

    private val warningThreshold = maxDepth * 0.3f  // Critical if below 30%

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val width = measuredWidth.toFloat()
        val height = measuredHeight.toFloat()
        val scaleX = 80f  // Scale horizontal position
        val scaleY = 100f  // Scale top position
        val scaleHeight = height - 200f  // Available height for scale

        // Background
        canvas.drawColor(resources.getColor(R.color.background, null))

        // Draw scale container (outline)
        drawScaleContainer(canvas, scaleX, scaleY, 120f, scaleHeight)

        // Draw water fill with animation
        drawWaterFill(canvas, scaleX, scaleY, 120f, scaleHeight)

        // Draw depth markers
        drawDepthMarkers(canvas, scaleX, scaleY, scaleHeight)

        // Draw labels
        drawLabels(canvas, scaleX, width)
    }

    private fun drawScaleContainer(
        canvas: Canvas,
        x: Float,
        y: Float,
        width: Float,
        height: Float
    ) {
        paint.apply {
            style = Paint.Style.STROKE
            strokeWidth = 3f
            color = Color.parseColor("#2196F3")
        }
        canvas.drawRoundRect(x, y, x + width, y + height, 8f, 8f, paint)

        // Draw bottom label
        paint.apply {
            style = Paint.Style.FILL
            color = Color.parseColor("#666666")
            textSize = 20f
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("Depth (feet)", x + width / 2, y + height + 40f, paint)
    }

    private fun drawWaterFill(
        canvas: Canvas,
        x: Float,
        y: Float,
        width: Float,
        height: Float
    ) {
        // Animated fill level
        val animatedDepth = currentDepth * animationProgress
        val fillRatio = animatedDepth / maxDepth
        val fillHeight = height * fillRatio

        // Determine fill color based on stress level
        @ColorInt val fillColor = when {
            currentDepth > maxDepth * 0.7f -> Color.parseColor("#4CAF50")  // Safe - Green
            currentDepth > maxDepth * 0.4f -> Color.parseColor("#FFC107")  // Medium - Yellow
            else -> Color.parseColor("#F44336")  // Critical - Red
        }

        // Draw water fill (gradient effect)
        val shader = LinearGradient(
            x, y + height,
            x, y + height - fillHeight,
            Color.parseColor("#1976D2"),
            fillColor,
            Shader.TileMode.CLAMP
        )
        paint.apply {
            style = Paint.Style.FILL
            shader = shader
            color = fillColor
        }

        // Fill from bottom
        canvas.drawRect(
            x + 4f,
            y + height - fillHeight,
            x + width - 4f,
            y + height - 4f,
            paint
        )

        // Water surface wave effect
        paint.apply {
            style = Paint.Style.STROKE
            strokeWidth = 2f
            color = Color.parseColor("#1976D2")
            shader = null
        }
        canvas.drawLine(
            x + 4f,
            y + height - fillHeight,
            x + width - 4f,
            y + height - fillHeight,
            paint
        )
    }

    private fun drawDepthMarkers(
        canvas: Canvas,
        x: Float,
        y: Float,
        height: Float
    ) {
        paint.apply {
            style = Paint.Style.STROKE
            strokeWidth = 2f
            color = Color.parseColor("#CCCCCC")
        }
        labelPaint.apply {
            textAlign = Paint.Align.RIGHT
            color = Color.parseColor("#666666")
        }

        // Draw markers at 25%, 50%, 75%, 100%
        for (percent in listOf(0.25f, 0.5f, 0.75f, 1.0f)) {
            val markerY = y + (height * (1f - percent))
            val depth = maxDepth * percent

            // Horizontal line
            canvas.drawLine(x + 110f, markerY, x + 125f, markerY, paint)

            // Depth label
            canvas.drawText(
                "${depth.toInt()}ft",
                x - 10f,
                markerY + 8f,
                labelPaint
            )
        }

        // Highlight warning threshold if critical
        if (currentDepth < warningThreshold) {
            val warningY = y + (height * (1f - (warningThreshold / maxDepth)))
            paint.apply {
                style = Paint.Style.STROKE
                strokeWidth = 3f
                color = Color.parseColor("#F44336")
            }
            canvas.drawLine(x + 80f, warningY, x + 130f, warningY, paint)
            labelPaint.apply {
                color = Color.parseColor("#F44336")
                textSize = 18f
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText("WARNING", x + 140f, warningY + 5f, labelPaint)
        }
    }

    private fun drawLabels(
        canvas: Canvas,
        scaleX: Float,
        width: Float
    ) {
        val padding = 20f

        // Current depth
        paint.apply {
            style = Paint.Style.FILL
            color = Color.parseColor("#212121")
            textSize = 28f
            textAlign = Paint.Align.LEFT
        }
        canvas.drawText(
            "Current: ${currentDepth.toInt()} ft",
            scaleX + 180f,
            100f,
            paint
        )

        // Village average
        paint.textSize = 20f
        paint.color = Color.parseColor("#666666")
        canvas.drawText(
            "Village Avg: ${villageAvgDepth.toInt()} ft",
            scaleX + 180f,
            150f,
            paint
        )

        // Status
        val status = when {
            currentDepth > maxDepth * 0.7f -> "✓ Safe"
            currentDepth > maxDepth * 0.4f -> "⚠ Medium Stress"
            else -> "⚠ Critical"
        }
        val statusColor = when {
            currentDepth > maxDepth * 0.7f -> Color.parseColor("#4CAF50")
            currentDepth > maxDepth * 0.4f -> Color.parseColor("#FFC107")
            else -> Color.parseColor("#F44336")
        }
        paint.apply {
            color = statusColor
            textSize = 24f
            typeface = Typeface.DEFAULT_BOLD
        }
        canvas.drawText(
            status,
            scaleX + 180f,
            200f,
            paint
        )
    }

    /**
     * Animate water level from current to target.
     */
    fun animateTo(targetDepth: Float) {
        currentDepth = targetDepth
        animateValue(0f, 1f, 1000) { progress ->
            animationProgress = progress
        }
    }

    private fun animateValue(from: Float, to: Float, duration: Long, onUpdate: (Float) -> Unit) {
        val startTime = System.currentTimeMillis()
        post(object : Runnable {
            override fun run() {
                val elapsed = System.currentTimeMillis() - startTime
                val progress = (elapsed.toFloat() / duration).coerceIn(0f, 1f)
                onUpdate(progress)

                if (progress < 1f) {
                    postDelayed(this, 16) // 60 FPS
                }
            }
        })
    }
}
