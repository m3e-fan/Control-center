package com.example.cc
import android.content.Context
import android.content.res.Configuration
import android.graphics.Color
import android.os.Build

/**
 * Material You (Monet) roles, read from the system dynamic palette (Android 12+).
 * Follows light/dark theme. Below Android 12 it uses a neutral Material baseline (blue-gray), not random colors.
 */
object Pal {
    private fun night(c: Context) =
        (c.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES

    private fun role(c: Context, dark: Int, light: Int, fd: String, fl: String): Int {
        val n = night(c)
        return if (Build.VERSION.SDK_INT >= 31) c.getColor(if (n) dark else light) else Color.parseColor(if (n) fd else fl)
    }

    fun primary(c: Context) = role(c, android.R.color.system_accent1_200, android.R.color.system_accent1_600, "#A8C7FA", "#0B57D0")
    fun onPrimary(c: Context) = role(c, android.R.color.system_accent1_800, android.R.color.system_accent1_0, "#062E6F", "#FFFFFF")
    fun primaryContainer(c: Context) = role(c, android.R.color.system_accent1_700, android.R.color.system_accent1_100, "#0842A0", "#D3E3FD")
    fun onPrimaryContainer(c: Context) = role(c, android.R.color.system_accent1_100, android.R.color.system_accent1_900, "#D3E3FD", "#041E49")
    fun secondaryContainer(c: Context) = role(c, android.R.color.system_accent2_700, android.R.color.system_accent2_100, "#3B4A5E", "#DCE3EE")
    fun onSecondaryContainer(c: Context) = role(c, android.R.color.system_accent2_100, android.R.color.system_accent2_900, "#DCE3EE", "#121C2B")
    fun surface(c: Context) = role(c, android.R.color.system_neutral1_900, android.R.color.system_neutral1_50, "#131314", "#F8F9FA")
    fun surfaceContainer(c: Context) = role(c, android.R.color.system_neutral1_800, android.R.color.system_neutral1_100, "#262829", "#E9EEF6")
    fun onSurface(c: Context) = role(c, android.R.color.system_neutral1_100, android.R.color.system_neutral1_900, "#E3E3E3", "#1F1F1F")
    fun onSurfaceVariant(c: Context) = role(c, android.R.color.system_neutral2_200, android.R.color.system_neutral2_700, "#C4C7C5", "#444746")

    // names used by MediaCard
    fun panel(c: Context) = surface(c)
    fun off(c: Context) = surfaceContainer(c)
    fun card(c: Context) = secondaryContainer(c)
    fun text(c: Context) = onSurface(c)
    fun sub(c: Context) = onSurfaceVariant(c)
}
