package com.opu.mylauncher

import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.View

class BatteryView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : View(context, attrs) {

    var level = 0
    var charging = false
    private var phase = 0f

    private val outline = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE; strokeWidth = 8f; color = Color.WHITE
    }
    private val fill = Paint(Paint.ANTI_ALIAS_FLAG)
    private val cap = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
    private val txt = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE; textAlign = Paint.Align.CENTER
        typeface = Typeface.create("sans-serif-black", Typeface.NORMAL)
    }

    private val anim = object : Runnable {
        override fun run() {
            phase += 0.06f
            invalidate()
            postDelayed(this, 33)
        }
    }

    override fun onAttachedToWindow() { super.onAttachedToWindow(); post(anim) }
    override fun onDetachedFromWindow() { removeCallbacks(anim); super.onDetachedFromWindow() }

    override fun onDraw(canvas: Canvas) {
        val w = width.toFloat()
        val h = height.toFloat()
        val body = RectF(w * 0.12f, h * 0.06f, w * 0.88f, h * 0.96f)
        val r = w * 0.10f
        canvas.drawRoundRect(RectF(w * 0.36f, 0f, w * 0.64f, h * 0.06f), 8f, 8f, cap)

        val inner = RectF(body.left + 10, body.top + 10, body.right - 10, body.bottom - 10)
        val levelTop = inner.bottom - inner.height() * (level / 100f)

        canvas.save()
        val clip = Path().apply { addRoundRect(inner, r, r, Path.Direction.CW) }
        canvas.clipPath(clip)

        val c1 = when {
            level <= 20 -> Color.rgb(255, 70, 70)
            level <= 50 -> Color.rgb(255, 190, 60)
            else -> Color.rgb(60, 230, 130)
        }
        fill.shader = LinearGradient(0f, levelTop, 0f, inner.bottom, c1, Color.argb(200, 20, 90, 60), Shader.TileMode.CLAMP)

        // wavy top that moves while charging
        val path = Path()
        path.moveTo(inner.left, inner.bottom)
        path.lineTo(inner.left, levelTop)
        val amp = if (charging) 14f else 3f
        var x = inner.left
        while (x <= inner.right) {
            val y = levelTop + (Math.sin((x / inner.width()) * 6.28 * 1.5 + phase) * amp).toFloat()
            path.lineTo(x, y)
            x += 6f
        }
        path.lineTo(inner.right, inner.bottom)
        path.close()
        canvas.drawPath(path, fill)
        canvas.restore()

        canvas.drawRoundRect(body, r, r, outline)

        txt.textSize = w * 0.26f
        canvas.drawText("$level%", w / 2f, h / 2f + w * 0.09f, txt)
    }
}
