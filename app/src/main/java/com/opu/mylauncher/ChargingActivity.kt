package com.opu.mylauncher

import android.app.Activity
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Color
import android.graphics.Typeface
import android.os.BatteryManager
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.TextView

class ChargingActivity : Activity() {

    private lateinit var battery: BatteryView
    private lateinit var info: TextView
    private lateinit var status: TextView

    private val receiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            update(intent)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setShowWhenLocked(true)
        setTurnScreenOn(true)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setBackgroundColor(Color.BLACK)
            setPadding(40, 40, 40, 40)
        }

        val clock = DepthClockView(this)
        root.addView(clock, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 0, 1.2f))

        battery = BatteryView(this)
        root.addView(battery, LinearLayout.LayoutParams(360, 560).apply {
            gravity = Gravity.CENTER_HORIZONTAL
        })

        status = TextView(this).apply {
            setTextColor(Color.WHITE)
            textSize = 20f
            gravity = Gravity.CENTER
            setPadding(0, 30, 0, 10)
        }
        root.addView(status)

        info = TextView(this).apply {
            setTextColor(Color.rgb(120, 255, 180))
            textSize = 30f
            typeface = Typeface.create("sans-serif-black", Typeface.NORMAL)
            gravity = Gravity.CENTER
        }
        root.addView(info)

        root.setOnClickListener { finish() }
        setContentView(root)
    }

    override fun onResume() {
        super.onResume()
        val i = registerReceiver(receiver, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        if (i != null) update(i)
    }

    override fun onPause() {
        unregisterReceiver(receiver)
        super.onPause()
    }

    private fun update(intent: Intent) {
        val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, 0)
        val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100)
        val pct = level * 100 / scale
        val plugged = intent.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0)
        val volts = intent.getIntExtra(BatteryManager.EXTRA_VOLTAGE, 0) / 1000.0
        val temp = intent.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) / 10.0

        val bm = getSystemService(Context.BATTERY_SERVICE) as BatteryManager
        val microAmps = bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CURRENT_NOW)
        val amps = Math.abs(microAmps) / 1_000_000.0
        val watts = amps * volts

        val charging = plugged != 0
        battery.level = pct
        battery.charging = charging
        status.text = if (charging) "Charging" else "Not charging"
        info.text = String.format("%.1f W   %.2f A   %.2f V\n%.1f C", watts, amps, volts, temp)

        if (!charging) finish()
    }
}
