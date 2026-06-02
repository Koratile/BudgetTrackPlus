package com.example.budgettrackplus.viewmodels

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.util.AttributeSet
import android.util.Log
import android.view.MotionEvent
import android.view.View
import android.widget.Toast
import androidx.core.graphics.toColorInt
import java.util.Locale
import kotlin.math.atan2
import kotlin.math.hypot

class DonutChartView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val centerTextPaint = Paint(Paint.ANTI_ALIAS_FLAG)

    private var chartData: Map<String, Double> = emptyMap()
    private val colors = mutableListOf<Int>()

    private var centerX = 0f
    private var centerY = 0f
    private var radius = 0f

    private var selectedSliceIndex = -1

    companion object {
        private const val TAG = "DonutChartView"
        private val DEFAULT_COLORS = listOf(
            "#1A6B5A".toColorInt(),  // Teal - primary
            "#E8A020".toColorInt(),  // Amber - accent
            "#2E86AB".toColorInt(),  // Blue
            "#A23B72".toColorInt(),  // Purple
            "#F18F01".toColorInt(),  // Orange
            "#73AB84".toColorInt(),  // Green
            "#C73E1D".toColorInt(),  // Red
            "#3D5A80".toColorInt()   // Navy
        )
    }

    init {
        setupPaints()
        Log.d(TAG, "DonutChartView initialized")
    }

    private fun setupPaints() {
        paint.style = Paint.Style.FILL

        textPaint.color = Color.WHITE
        textPaint.textSize = 40f
        textPaint.textAlign = Paint.Align.CENTER

        centerTextPaint.color = Color.WHITE
        centerTextPaint.textSize = 48f
        centerTextPaint.textAlign = Paint.Align.CENTER
        centerTextPaint.typeface = Typeface.DEFAULT_BOLD
    }

    fun setData(data: Map<String, Double>) {
        Log.d(TAG, "Setting donut chart data: ${data.size} categories")
        chartData = data.filter { it.value > 0 }
        generateColors()
        invalidate()  // Redraw the view
    }

    private fun generateColors() {
        colors.clear()

        chartData.keys.forEachIndexed { index, _ ->
            val color = if (index < DEFAULT_COLORS.size) {
                DEFAULT_COLORS[index]
            } else {
                // Generate random color if we run out
                Color.HSVToColor(floatArrayOf((index * 45f) % 360f, 0.7f, 0.8f))
            }
            colors.add(color)
        }

        Log.d(TAG, "Generated ${colors.size} colors for chart")
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        centerX = (w / 2).toFloat()
        centerY = (h / 2).toFloat()
        radius = (minOf(w, h) / 2.5f)
        Log.d(TAG, "Chart sized: center=($centerX, $centerY), radius=$radius")
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        if (chartData.isEmpty()) {
            drawEmptyState(canvas)
            return
        }

        drawDonutChart(canvas)
        drawCenterText(canvas)
        drawLegend(canvas)
    }

    private fun drawDonutChart(canvas: Canvas) {
        val total = chartData.values.sum()
        if (total == 0.0) return

        var startAngle = -90f  // Start from top

        val donutHoleRadius = radius * 0.6f

        // Draw background circle (for the hole effect)
        paint.color = "#1E1E1E".toColorInt()
        canvas.drawCircle(centerX, centerY, donutHoleRadius, paint)

        chartData.values.forEachIndexed { index, value ->
            val sweepAngle = (value / total * 360).toFloat()

            // Create the arc path
            val rect = RectF(
                centerX - radius,
                centerY - radius,
                centerX + radius,
                centerY + radius
            )

            paint.color = colors.getOrElse(index) { DEFAULT_COLORS[0] }

            // Draw the donut slice
            canvas.drawArc(rect, startAngle, sweepAngle, true, paint)

            // Draw the inner hole on top to create donut effect
            canvas.drawCircle(centerX, centerY, donutHoleRadius, paint)

            // Draw highlight if selected
            if (selectedSliceIndex == index) {
                paint.color = Color.argb(80, 255, 255, 255)
                canvas.drawArc(rect, startAngle, sweepAngle, true, paint)
                canvas.drawCircle(centerX, centerY, donutHoleRadius, paint)
            }

            startAngle += sweepAngle
        }
    }

    private fun drawCenterText(canvas: Canvas) {
        val total = chartData.values.sum()
        val formattedTotal = String.Companion.format(Locale.getDefault(), "R %.0f", total)

        // Draw total amount
        centerTextPaint.textSize = 48f
        centerTextPaint.color = Color.WHITE
        canvas.drawText(formattedTotal, centerX, centerY - 15, centerTextPaint)

        // Draw "Total" label
        textPaint.textSize = 26f
        textPaint.color = Color.parseColor("#A0A0A0")
        canvas.drawText("Total", centerX, centerY + 30, textPaint)

        Log.d(TAG, "Drew center text: $formattedTotal")
    }

    private fun drawLegend(canvas: Canvas) {
        val legendStartY = centerY + radius + 40f
        val legendX = centerX - (radius * 0.8f)
        val itemHeight = 40f

        var currentY = legendStartY

        // Calculate total to show percentages
        val total = chartData.values.sum()

        chartData.entries.take(5).forEachIndexed { index, entry ->
            val percentage = if (total > 0) (entry.value / total * 100).toInt() else 0

            // Draw color box
            paint.color = colors.getOrElse(index) { DEFAULT_COLORS[0] }
            canvas.drawRect(legendX, currentY, legendX + 25, currentY + 25, paint)

            // Draw category name and percentage
            textPaint.textSize = 28f
            textPaint.color = Color.WHITE
            val label = "${entry.key} - ${percentage}% (${formatCurrency(entry.value)})"
            canvas.drawText(label, legendX + 35, currentY + 20, textPaint)

            currentY += itemHeight
        }

        if (chartData.size > 5) {
            textPaint.textSize = 24f
            textPaint.color = Color.parseColor("#A0A0A0")
            canvas.drawText("+ ${chartData.size - 5} more categories", legendX + 35, currentY + 20, textPaint)
        }
    }

    private fun drawEmptyState(canvas: Canvas) {
        // Draw empty circle outline
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 8f
        paint.color = Color.parseColor("#444444")
        canvas.drawCircle(centerX, centerY, radius, paint)

        // Draw empty message
        paint.style = Paint.Style.FILL
        textPaint.textSize = 32f
        textPaint.color = Color.parseColor("#888888")
        canvas.drawText("No spending data", centerX, centerY, textPaint)
        canvas.drawText("Add expenses to see chart", centerX, centerY + 50, textPaint)

        Log.d(TAG, "Drew empty state on donut chart")
    }

    private fun formatCurrency(amount: Double): String {
        return String.Companion.format(Locale.getDefault(), "R %.0f", amount)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.action) {
            MotionEvent.ACTION_DOWN -> {
                val x = event.x
                val y = event.y
                val distanceFromCenter = hypot((x - centerX).toDouble(), (y - centerY).toDouble())

                // Check if touch is within donut ring (not center hole)
                if (distanceFromCenter in (radius * 0.6)..(radius.toDouble())) {
                    val angle = calculateAngle(x, y)
                    selectedSliceIndex = getSliceIndexAtAngle(angle)
                    invalidate()  // Redraw with highlight
                    Log.d(TAG, "User tapped slice at index: $selectedSliceIndex")

                    // Show toast with category info
                    if (selectedSliceIndex >= 0 && selectedSliceIndex < chartData.values.size) {
                        val category = chartData.keys.elementAt(selectedSliceIndex)
                        val amount = chartData.values.elementAt(selectedSliceIndex)
                        Toast.makeText(context, "$category: ${formatCurrency(amount)}", Toast.LENGTH_SHORT).show()
                    }
                    performClick()
                    return true
                }
            }
        }
        return super.onTouchEvent(event)
    }

    override fun performClick(): Boolean {
        return super.performClick()
    }

    private fun calculateAngle(x: Float, y: Float): Float {
        val dx = x - centerX
        val dy = y - centerY
        var angle = Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())).toFloat()
        angle = (angle + 360 + 90) % 360  // Offset to start from top
        return angle
    }

    private fun getSliceIndexAtAngle(angle: Float): Int {
        val total = chartData.values.sum()
        if (total == 0.0) return -1

        var currentAngle = 0f

        for ((index, value) in chartData.values.withIndex()) {
            val sweepAngle = (value / total * 360).toFloat()
            if (angle >= currentAngle && angle < currentAngle + sweepAngle) {
                return index
            }
            currentAngle += sweepAngle
        }
        return -1
    }
}