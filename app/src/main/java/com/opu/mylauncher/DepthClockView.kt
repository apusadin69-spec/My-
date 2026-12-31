package com.opu.mylauncher

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.util.AttributeSet
import android.view.View
import java.util.Calendar

class DepthClockView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : View(context, attrs) {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { textAlign = Paint.Align.CENTER }
    private val ticker = object : Runnable {
        override fun run() {
            invalidate()
            postDelayed(this, 1000)
        }
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        post(ticker)
    }

    override fun onDetachedFromWindow() {
        removeCallbacks(ticker)
        super.onDetachedFromWindow()
    }

    private fun fontFor(i: Int): Typeface = when (i) {
        1 -> Typeface.create("sans-serif-light", Typeface.NORMAL)
        2 -> Typeface.create("serif", Typeface.BOLD)
        3 -> Typeface.create("monospace", Typeface.BOLD)
        else -> Typeface.create("sans-serif-black", Typeface.NORMAL)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val c = Calendar.getInstance()
        val is24 = Prefs.clock24(context)
        var h = c.get(if (is24) Calendar.HOUR_OF_DAY else Calendar.HOUR)
        if (!is24 && h == 0) h = 12
        val m = c.get(Calendar.MINUTE)
        val text = String.format("%02d:%02d", h, m)

        val size = Prefs.clockSize(context) * resources.displayMetrics.density
        paint.textSize = size
        paint.typeface = fontFor(Prefs.clockFont(context))
        val cx = width / 2f
        val cy = height / 2f + size / 3f
        val color = Prefs.clockColor(context)

        // depth layers: dark shadow stack going back
        val layers = 14
        for (i in layers downTo 1) {
            val a = (110 * (1f - i / (layers + 1f))).toInt()
            paint.color = Color.argb(a, 0, 0, 0)
            paint.clearShadowLayer()
            canvas.drawText(text, cx + i * 2.2f, cy + i * 2.8f, paint)
        }
        // soft glow
        paint.color = color
        paint.setShadowLayer(size / 6f, 0f, 0f, color)
        canvas.drawText(text, cx, cy, paint)
        paint.clearShadowLayer()
        // bright face on top
        paint.color = color
        canvas.drawText(text, cx, cy, paint)

        // date line
        paint.textSize = size / 6f
        paint.typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
        paint.color = Color.argb(200, Color.red(color), Color.green(color), Color.blue(color))
        val date = android.text.format.DateFormat.format("EEEE, d MMMM", c).toString()
        canvas.drawText(date, cx, cy + size / 2.2f, paint)
    }
}
