package com.deploydulupulangnanti.batterycutness

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Typeface
import android.os.Build
import android.os.SystemClock
import android.text.format.DateFormat
import android.view.View
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas as ComposeCanvas
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import java.util.Date

internal const val TopStripHeightDp = 32

internal class BatteryOverlayView(context: Context) : View(context) {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFF392331.toInt()
        typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
    }
    private val detail = Path()
    private val artwork = CanvasDrawScope()
    private val drawingDensity = Density(resources.displayMetrics.density)
    private var mascot = mascots.first()
    private var shape = mascotShape(mascot)
    private var battery = BatteryReading()
    private var percentage = "—"
    private var timeLabel = ""
    private var motion = true
    private var screenOn = true
    private var startedAt = SystemClock.uptimeMillis()

    init {
        importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_NO
    }

    fun update(mascot: Mascot, reading: BatteryReading, moving: Boolean, screenOn: Boolean) {
        if (this.mascot != mascot) shape = mascotShape(mascot)
        if (this.mascot != mascot || battery.plugged != reading.plugged || !this.screenOn) {
            startedAt = SystemClock.uptimeMillis()
        }
        this.mascot = mascot
        battery = reading
        percentage = reading.level?.let { "$it%" } ?: "—"
        timeLabel = DateFormat.getTimeFormat(context).format(Date())
        motion = moving
        this.screenOn = screenOn
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        val w = width.toFloat()
        val h = height.toFloat()
        if (w <= 0f || h <= 0f) return
        val plugged = battery.plugged
        paint.color = if (plugged) 0xFFF9C4DD.toInt() else 0xFFFFE4EE.toInt()
        canvas.drawRect(0f, 0f, w, h, paint)
        paint.color = 0xFFD695AF.toInt()
        canvas.drawRect(0f, h - 1f, w, h, paint)

        val animate = motion && screenOn && isShown &&
            (Build.VERSION.SDK_INT < 26 || ValueAnimator.areAnimatorsEnabled())
        val duration = mascotLoopMillis(plugged)
        val phase = if (animate) ((SystemClock.uptimeMillis() - startedAt) % duration) / duration.toFloat() else null
        val illustrationSize = h * 1.05f
        canvas.save()
        canvas.translate((w - illustrationSize) / 2f, (h - illustrationSize) / 2f)
        artwork.draw(drawingDensity, LayoutDirection.Ltr, ComposeCanvas(canvas), Size(illustrationSize, illustrationSize)) {
            drawCompanion(mascot, shape, plugged, phase)
        }
        canvas.restore()

        textPaint.textSize = h * 0.42f
        val textY = (h - textPaint.ascent() - textPaint.descent()) / 2f
        textPaint.textAlign = Paint.Align.LEFT
        canvas.drawText(timeLabel, h * 0.42f, textY, textPaint)
        if (w > h * 7.5f) {
            drawSparkle(canvas, w / 2f - h * 0.88f, h * 0.43f, h * 0.12f, plugged)
            drawSparkle(canvas, w / 2f + h * 0.9f, h * 0.56f, h * 0.10f, plugged)
        }
        textPaint.textAlign = Paint.Align.RIGHT
        canvas.drawText(percentage, w - h * 1.55f, textY, textPaint)
        drawBattery(canvas, w, h)
        if (animate) postInvalidateDelayed(if (plugged) 42 else 67)
    }

    private fun drawSparkle(canvas: Canvas, x: Float, y: Float, radius: Float, plugged: Boolean) {
        val inside = radius * 0.24f
        detail.rewind()
        detail.moveTo(x, y - radius)
        detail.lineTo(x + inside, y - inside)
        detail.lineTo(x + radius, y)
        detail.lineTo(x + inside, y + inside)
        detail.lineTo(x, y + radius)
        detail.lineTo(x - inside, y + inside)
        detail.lineTo(x - radius, y)
        detail.lineTo(x - inside, y - inside)
        detail.close()
        paint.color = if (plugged) 0xFFA42B5F.toInt() else 0xFFB85B85.toInt()
        canvas.drawPath(detail, paint)
    }

    private fun drawBattery(canvas: Canvas, width: Float, height: Float) {
        val right = width - height * 0.44f
        val left = right - height * 0.9f
        val top = height * 0.27f
        val bottom = height * 0.73f
        val radius = height * 0.10f
        paint.color = 0xFF6F2C50.toInt()
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = height * 0.043f
        canvas.drawRoundRect(left, top, right, bottom, radius, radius, paint)
        paint.style = Paint.Style.FILL
        canvas.drawRoundRect(right, height * 0.42f, right + height * 0.105f, height * 0.58f, 2f, 2f, paint)
        val inset = height * 0.075f
        val fraction = (battery.level ?: 0) / 100f
        paint.color = if (battery.plugged) 0xFFB94077.toInt() else 0xFFC46C97.toInt()
        val fillRight = left + inset + (right - left - 2 * inset) * fraction
        canvas.drawRoundRect(left + inset, top + inset, fillRight, bottom - inset, radius / 2f, radius / 2f, paint)
        if (battery.plugged) {
            val x = (left + right) / 2f
            val y = height / 2f
            detail.rewind()
            detail.moveTo(x + height * 0.03f, y - height * 0.15f)
            detail.lineTo(x - height * 0.10f, y + height * 0.015f)
            detail.lineTo(x - height * 0.018f, y + height * 0.015f)
            detail.lineTo(x - height * 0.036f, y + height * 0.15f)
            detail.lineTo(x + height * 0.10f, y - height * 0.025f)
            detail.lineTo(x + height * 0.017f, y - height * 0.025f)
            detail.close()
            paint.color = 0xFFFFF5F8.toInt()
            canvas.drawPath(detail, paint)
        }
    }
}
