package com.opu.mylauncher

import android.content.Context

object Prefs {
    private fun sp(c: Context) = c.getSharedPreferences("launcher", Context.MODE_PRIVATE)

    fun clockColor(c: Context) = sp(c).getInt("clockColor", 0xFFFFFFFF.toInt())
    fun setClockColor(c: Context, v: Int) = sp(c).edit().putInt("clockColor", v).apply()

    fun clockSize(c: Context) = sp(c).getInt("clockSize", 120)
    fun setClockSize(c: Context, v: Int) = sp(c).edit().putInt("clockSize", v).apply()

    fun clock24(c: Context) = sp(c).getBoolean("clock24", false)
    fun setClock24(c: Context, v: Boolean) = sp(c).edit().putBoolean("clock24", v).apply()

    fun clockFont(c: Context) = sp(c).getInt("clockFont", 0)
    fun setClockFont(c: Context, v: Int) = sp(c).edit().putInt("clockFont", v).apply()
}
