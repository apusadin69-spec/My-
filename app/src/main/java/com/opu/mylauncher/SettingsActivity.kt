package com.opu.mylauncher

import android.app.Activity
import android.graphics.Color
import android.os.Bundle
import android.view.ViewGroup
import android.widget.*

class SettingsActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.rgb(12, 12, 18))
            setPadding(40, 80, 40, 40)
        }

        fun label(t: String) = TextView(this).apply {
            text = t; setTextColor(Color.WHITE); textSize = 16f; setPadding(0, 30, 0, 10)
        }

        val preview = DepthClockView(this)
        root.addView(preview, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 520))

        // size
        root.addView(label("Clock size"))
        val size = SeekBar(this).apply {
            max = 120
            progress = Prefs.clockSize(this@SettingsActivity) - 60
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(s: SeekBar?, p: Int, u: Boolean) {
                    Prefs.setClockSize(this@SettingsActivity, p + 60); preview.invalidate()
                }
                override fun onStartTrackingTouch(s: SeekBar?) {}
                override fun onStopTrackingTouch(s: SeekBar?) {}
            })
        }
        root.addView(size)

        // colors
        root.addView(label("Clock color"))
        val colors = intArrayOf(
            Color.WHITE, Color.rgb(255, 80, 80), Color.rgb(80, 220, 255),
            Color.rgb(120, 255, 150), Color.rgb(255, 210, 70), Color.rgb(200, 120, 255)
        )
        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        for (c in colors) {
            val b = Button(this).apply {
                setBackgroundColor(c)
                setOnClickListener {
                    Prefs.setClockColor(this@SettingsActivity, c); preview.invalidate()
                }
            }
            row.addView(b, LinearLayout.LayoutParams(0, 110, 1f).apply { setMargins(6, 0, 6, 0) })
        }
        root.addView(row)

        // font
        root.addView(label("Clock font"))
        val fontBtn = Button(this).apply {
            text = "Change font"
            setOnClickListener {
                val next = (Prefs.clockFont(this@SettingsActivity) + 1) % 4
                Prefs.setClockFont(this@SettingsActivity, next); preview.invalidate()
            }
        }
        root.addView(fontBtn)

        // 24 hour
        val sw = Switch(this).apply {
            text = "24 hour clock"
            setTextColor(Color.WHITE)
            isChecked = Prefs.clock24(this@SettingsActivity)
            setOnCheckedChangeListener { _, v ->
                Prefs.setClock24(this@SettingsActivity, v); preview.invalidate()
            }
        }
        root.addView(sw)

        setContentView(root)
    }
}
