package com.example.cc
import android.content.Context
import android.graphics.Color
import android.os.Build

/** Material You (dynamic color) palette read from the phone's wallpaper colors. Android 12+; green fallback below. */
object Pal {
    private fun r(c: Context, id: Int, fb: String) = if (Build.VERSION.SDK_INT >= 31) c.getColor(id) else Color.parseColor(fb)
    fun panel(c: Context) = r(c, android.R.color.system_neutral1_900, "#1C2A1F")
    fun off(c: Context) = r(c, android.R.color.system_neutral2_800, "#1A241C")
    fun card(c: Context) = r(c, android.R.color.system_accent2_800, "#2B3B2D")
    fun primary(c: Context) = r(c, android.R.color.system_accent1_200, "#A9D3A0")
    fun onPrimary(c: Context) = r(c, android.R.color.system_accent1_800, "#0F2A14")
    fun text(c: Context) = r(c, android.R.color.system_neutral1_50, "#F0F5EE")
    fun sub(c: Context) = r(c, android.R.color.system_neutral2_300, "#A9B8A8")
}
