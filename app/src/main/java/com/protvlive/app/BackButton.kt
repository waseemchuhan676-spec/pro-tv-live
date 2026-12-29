package com.protvlive.app

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.view.View
import android.widget.LinearLayout

/**
 * v2.0 (user screenshot): top back button "IJ BACK" jaisa lag raha tha
 * kyunke bundled font mein ← glyph nahi hai. Ab arrow font se nahi,
 * Canvas se draw hota hai — gol glass button, safed professional
 * arrow, har phone par aik jaisa. Sirf arrow, "BACK" text nahi.
 */
class BackArrowView(context: Context) : View(context) {
    private val density = resources.displayMetrics.density
    private fun dp(v: Float) = v * density
    private val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }
    private val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = dp(1.2f)
        color = Color.parseColor("#8A6D1F")
    }
    private val arrowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = dp(2.6f)
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
        color = Color.WHITE
    }

    init {
        isClickable = true
        isFocusable = true
        contentDescription = "Back"
    }

    override fun setPressed(pressed: Boolean) {
        super.setPressed(pressed)
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val cx = width / 2f
        val cy = height / 2f
        val r = minOf(width, height) / 2f - dp(1f)
        // Gol glass button: dabane par gehra ho jata hai.
        bgPaint.color = if (isPressed) Color.parseColor("#0A1E46")
            else Color.parseColor("#1B3565")
        canvas.drawCircle(cx, cy, r, bgPaint)
        canvas.drawCircle(cx, cy, r - dp(0.6f), borderPaint)
        // Professional arrow: seedhi shaft + saaf head, center mein.
        val shaftHalf = dp(8f)
        val head = dp(6.5f)
        val path = Path().apply {
            moveTo(cx + shaftHalf, cy)
            lineTo(cx - shaftHalf, cy)
            moveTo(cx - shaftHalf + head, cy - head)
            lineTo(cx - shaftHalf, cy)
            lineTo(cx - shaftHalf + head, cy + head)
        }
        canvas.drawPath(path, arrowPaint)
    }
}

fun backArrowButton(context: Context, onClick: () -> Unit): BackArrowView {
    val d = context.resources.displayMetrics.density
    return BackArrowView(context).apply {
        layoutParams = LinearLayout.LayoutParams((44 * d).toInt(), (44 * d).toInt())
            .apply { rightMargin = (10 * d).toInt() }
        setOnClickListener { onClick() }
    }
}
