package com.example.cc
import android.app.*
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.hardware.camera2.CameraManager
import android.net.wifi.WifiManager
import android.os.IBinder
import android.provider.Settings
import android.util.Log
import android.view.*
import android.widget.*

class Tile(val icon: String, val label: String, val read: () -> Boolean, val set: (Boolean) -> Unit)

class CCService : Service() {
    private lateinit var wm: WindowManager
    private var edge: View? = null
    private var panel: View? = null
    private var torch = false
    private var mediaCard: MediaCard? = null
    private var lastTry = 0L

    private fun g(k: String) = Settings.Global.getInt(contentResolver, k, 0) == 1
    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
    private fun bg(c: Int, r: Int) = GradientDrawable().apply { setColor(c); cornerRadius = dp(r).toFloat() }

    private val tiles by lazy {
        val cam = getSystemService(CameraManager::class.java)
