package com.opu.mylauncher

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.*

class HomeActivity : Activity() {

    private lateinit var clock: DepthClockView
    private lateinit var drawer: GridView
    private lateinit var root: FrameLayout
    private var apps: List<AppItem> = emptyList()

    data class AppItem(val label: String, val pkg: String, val icon: android.graphics.drawable.Drawable)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        startService(Intent(this, ChargeService::class.java))

        root = FrameLayout(this)

        clock = DepthClockView(this)
        root.addView(clock, FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 700).apply { topMargin = 160 })

        val hint = TextView(this).apply {
            text = "Swipe up for apps   |   Hold clock for settings"
            setTextColor(Color.argb(170, 255, 255, 255))
            textSize = 13f
            gravity = Gravity.CENTER
        }
        root.addView(hint, FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
            Gravity.BOTTOM).apply { bottomMargin = 90 })

        drawer = GridView(this).apply {
            numColumns = 4
            verticalSpacing = 28
            setPadding(24, 140, 24, 24)
            setBackgroundColor(Color.argb(235, 8, 8, 14))
            visibility = View.GONE
        }
        root.addView(drawer, FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT))

        clock.setOnLongClickListener {
            startActivity(Intent(this, SettingsActivity::class.java)); true
        }

        var downY = 0f
        root.setOnTouchListener { _, e ->
            when (e.action) {
                android.view.MotionEvent.ACTION_DOWN -> downY = e.y
                android.view.MotionEvent.ACTION_UP -> {
                    if (downY - e.y > 250) showDrawer()
                }
            }
            false
        }

        setContentView(root)
        loadApps()
    }

    private fun loadApps() {
        val pm = packageManager
        val main = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        apps = pm.queryIntentActivities(main, 0)
            .filter { it.activityInfo.packageName != packageName }
            .map { AppItem(it.loadLabel(pm).toString(), it.activityInfo.packageName, it.loadIcon(pm)) }
            .sortedBy { it.label.lowercase() }

        drawer.adapter = object : BaseAdapter() {
            override fun getCount() = apps.size
            override fun getItem(p: Int) = apps[p]
            override fun getItemId(p: Int) = p.toLong()
            override fun getView(p: Int, v: View?, parent: ViewGroup?): View {
                val a = apps[p]
                val col = LinearLayout(this@HomeActivity).apply {
                    orientation = LinearLayout.VERTICAL
                    gravity = Gravity.CENTER
                }
                val img = ImageView(this@HomeActivity).apply { setImageDrawable(a.icon) }
                col.addView(img, 130, 130)
                col.addView(TextView(this@HomeActivity).apply {
                    text = a.label
                    setTextColor(Color.WHITE)
                    textSize = 11f
                    maxLines = 1
                    gravity = Gravity.CENTER
                })
                return col
            }
        }
        drawer.setOnItemClickListener { _, _, p, _ ->
            packageManager.getLaunchIntentForPackage(apps[p].pkg)?.let { startActivity(it) }
            hideDrawer()
        }
    }

    private fun showDrawer() { drawer.visibility = View.VISIBLE }
    private fun hideDrawer() { drawer.visibility = View.GONE }

    override fun onBackPressed() {
        if (drawer.visibility == View.VISIBLE) hideDrawer()
    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        hideDrawer()
    }

    override fun onResume() {
        super.onResume()
        clock.invalidate()
    }
}
