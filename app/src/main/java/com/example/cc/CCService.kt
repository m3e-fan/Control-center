package com.example.cc
import android.app.*
import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PixelFormat
import android.graphics.RectF
import android.graphics.drawable.GradientDrawable
import android.hardware.camera2.CameraManager
import android.os.IBinder
import android.os.SystemClock
import android.provider.AlarmClock
import android.provider.Settings
import android.util.Log
import android.view.*
import android.widget.*
import androidx.core.graphics.PathParser

/** Material icon outlines (24x24 viewBox). */
object Ic {
    const val WIFI = "M1 9l2 2c4.97-4.97 13.03-4.97 18 0l2-2C16.93 2.93 7.08 2.93 1 9zm8 8l3 3 3-3c-1.65-1.66-4.34-1.66-6 0zm-4-4l2 2c2.76-2.76 7.24-2.76 10 0l2-2C15.14 9.14 8.87 9.14 5 13z"
    const val DATA = "M2 22h20V2z"
    const val BT = "M17.71 7.71L12 2h-1v7.59L6.41 5 5 6.41 10.59 12 5 17.59 6.41 19 11 14.41V22h1l5.71-5.71-4.3-4.29 4.3-4.29zM13 5.83l1.88 1.88L13 9.59V5.83zm1.88 10.46L13 18.17v-3.76l1.88 1.88z"
    const val DND = "M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm5 11H7v-2h10v2z"
    const val ROTATE = "M12 6v3l4-4-4-4v3c-4.42 0-8 3.58-8 8 0 1.57.46 3.03 1.24 4.26L6.7 14.8A5.87 5.87 0 0 1 6 12c0-3.31 2.69-6 6-6zm6.76 1.74L17.3 9.2c.44.84.7 1.79.7 2.8 0 3.31-2.69 6-6 6v-3l-4 4 4 4v-3c4.42 0 8-3.58 8-8 0-1.57-.46-3.03-1.24-4.26z"
    const val TORCH = "M8 2h8v4l-2 3v13h-4V9L8 6z"
    const val PLANE = "M21 16v-2l-8-5V3.5c0-.83-.67-1.5-1.5-1.5S10 2.67 10 3.5V9l-8 5v2l8-2.5V19l-2 1.5V22l3.5-1 3.5 1v-1.5L13 19v-5.5l8 2.5z"
    const val ALARM = "M22 5.72l-4.6-3.86-1.29 1.53 4.6 3.86L22 5.72zM7.88 3.39L6.6 1.86 2 5.71l1.29 1.53 4.59-3.85zM12.5 8H11v6l4.75 2.85.75-1.23-4-2.37V8zM12 4c-4.97 0-9 4.03-9 9s4.02 9 9 9c4.97 0 9-4.03 9-9s-4.03-9-9-9zm0 16c-3.87 0-7-3.13-7-7s3.13-7 7-7 7 3.13 7 7-3.13 7-7 7z"
    const val CAST = "M1 18v3h3c0-1.66-1.34-3-3-3zm0-4v2c2.76 0 5 2.24 5 5h2c0-3.87-3.13-7-7-7zm0-4v2c4.97 0 9 4.03 9 9h2c0-6.08-4.93-11-11-11zm20-7H3c-1.1 0-2 .9-2 2v3h2V5h18v14h-7v2h7c1.1 0 2-.9 2-2V5c0-1.1-.9-2-2-2z"
    const val POWER = "M13 3h-2v10h2V3zm4.83 2.17l-1.42 1.42C17.99 7.86 19 9.81 19 12c0 3.87-3.13 7-7 7s-7-3.13-7-7c0-2.19 1.01-4.14 2.58-5.42L6.17 5.17C4.23 6.82 3 9.26 3 12c0 4.97 4.03 9 9 9s9-4.03 9-9c0-2.74-1.23-5.18-3.17-6.83z"
    const val GEAR = "M19.14 12.94c.04-.3.06-.61.06-.94 0-.32-.02-.64-.07-.94l2.03-1.58c.18-.14.23-.41.12-.61l-1.92-3.32c-.12-.22-.37-.29-.59-.22l-2.39.96c-.5-.38-1.03-.7-1.62-.94l-.36-2.54c-.04-.24-.24-.41-.48-.41h-3.84c-.24 0-.43.17-.47.41l-.36 2.54c-.59.24-1.13.57-1.62.94l-2.39-.96c-.22-.08-.47 0-.59.22L2.74 8.87c-.12.21-.08.47.12.61l2.03 1.58c-.05.3-.09.63-.09.94s.02.64.07.94l-2.03 1.58c-.18.14-.23.41-.12.61l1.92 3.32c.12.22.37.29.59.22l2.39-.96c.5.38 1.03.7 1.62.94l.36 2.54c.05.24.24.41.48.41h3.84c.24 0 .44-.17.47-.41l.36-2.54c.59-.24 1.13-.56 1.62-.94l2.39.96c.22.08.47 0 .59-.22l1.92-3.32c.12-.22.07-.47-.12-.61l-2.01-1.58zM12 15.6c-1.98 0-3.6-1.62-3.6-3.6s1.62-3.6 3.6-3.6 3.6 1.62 3.6 3.6-1.62 3.6-3.6 3.6z"
    const val INFO = "M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm1 15h-2v-6h2v6zm0-8h-2V7h2v2z"
}

class IconView(ctx: Context, d: String, private var color: Int) : View(ctx) {
    private val path = PathParser.createPathFromPathData(d).apply { fillType = Path.FillType.EVEN_ODD }
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    fun tint(c: Int) { color = c; invalidate() }
    override fun onDraw(c: Canvas) {
        val s = minOf(width, height) / 24f
        paint.color = color
        c.save()
        c.translate((width - 24 * s) / 2f, (height - 24 * s) / 2f)
        c.scale(s, s)
        c.drawPath(path, paint)
        c.restore()
    }
}

class Slider(ctx: Context, private val on: Int, private val off: Int, private val knob: Int,
             start: Int, private val change: (Int) -> Unit) : View(ctx) {
    private var value = start.coerceIn(1, 255)
    private var last = 0L
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val rect = RectF()
    override fun onDraw(c: Canvas) {
        val d = resources.displayMetrics.density
        val w = width.toFloat(); val h = height.toFloat()
        rect.set(0f, 0f, w, h)
        val clip = Path().apply { addRoundRect(rect, h / 2, h / 2, Path.Direction.CW) }
        c.save(); c.clipPath(clip)
        p.color = off; c.drawRect(rect, p)
        val x = w * value / 255f
        p.color = on; c.drawRect(0f, 0f, x, h, p)
        c.restore()
        p.color = knob
        val tx = x.coerceIn(12f * d, w - 12f * d)
        c.drawRoundRect(tx - 2f * d, 12f * d, tx + 2f * d, h - 12f * d, 2f * d, 2f * d, p)
    }
    override fun onTouchEvent(e: MotionEvent): Boolean {
        when (e.actionMasked) {
            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE, MotionEvent.ACTION_UP -> {
                value = (e.x / width * 255).toInt().coerceIn(1, 255)
                invalidate()
                val now = SystemClock.uptimeMillis()
                if (e.actionMasked == MotionEvent.ACTION_UP || now - last > 120) { last = now; change(value) }
            }
        }
        return true
    }
}

class Tile(val icon: String, val label: String, val wide: Boolean, val toggle: Boolean,
           val read: () -> Boolean, val tap: () -> Unit)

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
    private fun onOff(b: Boolean) = if (b) "enable" else "disable"

    private fun open(i: Intent) {
        try { startActivity(i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) } catch (_: Exception) {}
        hidePanel()
    }

    private val tiles by lazy {
        val cam = getSystemService(CameraManager::class.java)
        listOf(
            Tile(Ic.WIFI, "Wi-Fi", false, true, { g("wifi_on") }, { Sh.run("svc wifi ${onOff(!g("wifi_on"))}") }),
            Tile(Ic.DATA, "Data", false, true, { g("mobile_data") }, { Sh.run("svc data ${onOff(!g("mobile_data"))}") }),
            Tile(Ic.BT, "Bluetooth", true, true, { g("bluetooth_on") }, { Sh.run("svc bluetooth ${onOff(!g("bluetooth_on"))}") }),
            Tile(Ic.DND, "Do Not Disturb", true, true,
                { Settings.Global.getInt(contentResolver, "zen_mode", 0) != 0 },
                { val on = Settings.Global.getInt(contentResolver, "zen_mode", 0) != 0
                  Sh.run("cmd notification set_dnd ${if (on) "off" else "on"}") }),
            Tile(Ic.ROTATE, "Auto-rotate", true, true,
                { Settings.System.getInt(contentResolver, "accelerometer_rotation", 0) == 1 },
                { val on = Settings.System.getInt(contentResolver, "accelerometer_rotation", 0) == 1
                  Sh.run("settings put system accelerometer_rotation ${if (on) 0 else 1}") }),
            Tile(Ic.TORCH, "Flashlight", false, true, { torch }, {
                torch = !torch; try { cam.setTorchMode(cam.cameraIdList[0], torch) } catch (_: Exception) {} }),
            Tile(Ic.PLANE, "Airplane", false, true, { g("airplane_mode_on") },
                { Sh.run("cmd connectivity airplane-mode ${onOff(!g("airplane_mode_on"))}") }),
            Tile(Ic.ALARM, "Alarm", false, false, { false }, { open(Intent(AlarmClock.ACTION_SHOW_ALARMS)) }),
            Tile(Ic.CAST, "Cast", false, false, { false }, { open(Intent(Settings.ACTION_CAST_SETTINGS)) })
        )
    }

    override fun onBind(i: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        wm = getSystemService(WINDOW_SERVICE) as WindowManager
        val ch = NotificationChannel("cc", "Control Center", NotificationManager.IMPORTANCE_MIN)
        getSystemService(NotificationManager::class.java).createNotificationChannel(ch)
        startForeground(1, Notification.Builder(this, "cc").setSmallIcon(android.R.drawable.ic_menu_manage)
            .setContentTitle("Control Center running").build())
        try { addEdge() } catch (e: Throwable) {
            Toast.makeText(this, "Handle: ${e.javaClass.simpleName}: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun lp(h: Int, focus: Boolean = false) = WindowManager.LayoutParams(
        WindowManager.LayoutParams.MATCH_PARENT, h,
        WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
        WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
            (if (focus) 0 else WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE), PixelFormat.TRANSLUCENT
    ).apply { gravity = Gravity.TOP }

    /** Visible pull handle at the top; a downward drag opens the panel. */
    private fun addEdge() {
        var y0 = 0f
        fun line(w: Int) = View(this).apply {
            background = bg(Pal.primary(this@CCService), 2)
            alpha = 0.7f
            layoutParams = LinearLayout.LayoutParams(dp(w), dp(4)).apply { topMargin = dp(4) }
        }
        edge = FrameLayout(this).apply {
            val box = LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER_HORIZONTAL
                addView(line(56)); addView(line(32))
            }
            addView(box, FrameLayout.LayoutParams(-1, -2, Gravity.TOP))
            setOnTouchListener { _, e ->
                when (e.action) {
                    MotionEvent.ACTION_DOWN -> y0 = e.rawY
                    MotionEvent.ACTION_MOVE -> if (e.rawY - y0 > dp(30) && panel == null) safeShow()
                }
                true
            }
        }
        wm.addView(edge, lp(dp(32)))
    }

    private fun safeShow() {
        if (System.currentTimeMillis() - lastTry < 2000) return
        lastTry = System.currentTimeMillis()
        try { showPanel() } catch (e: Throwable) {
            Log.e("CC", "showPanel failed", e)
            mediaCard?.stop(); mediaCard = null; panel = null
            Toast.makeText(this, "${e.javaClass.simpleName}: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun hidePanel() { mediaCard?.stop(); mediaCard = null; panel?.let { wm.removeView(it) }; panel = null }

    private fun tileView(t: Tile): View {
        val on = Pal.primary(this); val off = Pal.off(this); val ink = Pal.onPrimary(this); val txt = Pal.text(this)
        val box = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL }
        val icon = IconView(this, t.icon, txt)
        val holder = FrameLayout(this)
        val sub = TextView(this).apply { textSize = 11f; setTextColor(Pal.sub(this@CCService)) }
        if (t.wide) {
            box.setPadding(dp(8), 0, dp(8), 0)
            holder.addView(icon, FrameLayout.LayoutParams(dp(26), dp(26), Gravity.CENTER))
            box.addView(holder, LinearLayout.LayoutParams(dp(48), dp(48)))
            val col = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(10), 0, 0, 0) }
            col.addView(TextView(this).apply { text = t.label; textSize = 14f; setTextColor(txt); maxLines = 1 })
            col.addView(sub)
            box.addView(col, LinearLayout.LayoutParams(0, -2, 1f))
        } else {
            box.gravity = Gravity.CENTER
            box.addView(icon, LinearLayout.LayoutParams(dp(28), dp(28)))
        }
        fun paint() {
            val s = t.read()
            if (t.wide) {
                box.background = bg(off, 32)
                holder.background = bg(if (s) on else 0x22FFFFFF, 16)
                icon.tint(if (s) ink else txt)
                sub.text = if (s) "On" else "Off"
            } else {
                box.background = bg(if (s) on else off, if (s) 22 else 32)
                icon.tint(if (s) ink else txt)
            }
        }
        paint()
        box.setOnClickListener { t.tap(); box.postDelayed({ paint() }, 400) }
        return box
    }

    private fun showPanel() {
        val root = FrameLayout(this).apply {
            setBackgroundColor(Pal.panel(this@CCService) and 0x00FFFFFF or (0xEE shl 24))
            setOnClickListener { hidePanel() }
        }
        val col = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(16), dp(48), dp(16), dp(24)) }

        col.addView(TextClock(this).apply { format12Hour = "HH:mm"; format24Hour = "HH:mm"; textSize = 44f; setTextColor(Pal.text(context)) })
        col.addView(TextClock(this).apply { format12Hour = "EEE, MMM d"; format24Hour = "EEE, MMM d"; setTextColor(Pal.sub(context)) })

        val start = Settings.System.getInt(contentResolver, Settings.System.SCREEN_BRIGHTNESS, 128)
        col.addView(Slider(this, Pal.primary(this), Pal.off(this), Pal.text(this), start) { v ->
            Sh.run("settings put system screen_brightness_mode 0; settings put system screen_brightness $v")
        }, LinearLayout.LayoutParams(-1, dp(52)).apply { topMargin = dp(20); bottomMargin = dp(16) })

        var row: LinearLayout? = null
        var used = 0
        tiles.forEach { t ->
            val span = if (t.wide) 2 else 1
            if (row == null || used + span > 4) { row = LinearLayout(this).also { col.addView(it) }; used = 0 }
            used += span
            row!!.addView(tileView(t), LinearLayout.LayoutParams(0, dp(64), span.toFloat()).apply { setMargins(dp(4), dp(4), dp(4), dp(4)) })
        }

        mediaCard = MediaCard(this, ::dp).also { it.start()
            col.addView(it.view, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(12) }) }

        root.addView(col, FrameLayout.LayoutParams(-1, -2, Gravity.TOP))

        // bottom bar: Shizuku status, settings, power
        val bar = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL; setPadding(dp(16), 0, dp(16), dp(24)) }
        val pill = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL; background = bg(Pal.off(this@CCService), 24); setPadding(dp(16), 0, dp(16), 0) }
        pill.addView(IconView(this, Ic.INFO, Pal.sub(this)), LinearLayout.LayoutParams(dp(18), dp(18)))
        pill.addView(TextView(this).apply {
            text = if (Sh.ready) "Shizuku connected" else "Shizuku not running"
            textSize = 13f; setTextColor(Pal.text(context)); setPadding(dp(10), 0, 0, 0) })
        bar.addView(pill, LinearLayout.LayoutParams(0, dp(48), 1f))
        val gear = FrameLayout(this).apply { setOnClickListener { open(Intent(Settings.ACTION_SETTINGS)) } }
        gear.addView(IconView(this, Ic.GEAR, Pal.text(this)), FrameLayout.LayoutParams(dp(24), dp(24), Gravity.CENTER))
        bar.addView(gear, LinearLayout.LayoutParams(dp(48), dp(48)).apply { setMargins(dp(8), 0, dp(8), 0) })
        val power = FrameLayout(this).apply {
            background = bg(Pal.primary(this@CCService), 24)
            setOnClickListener { Sh.run("input keyevent 26"); hidePanel() }
        }
        power.addView(IconView(this, Ic.POWER, Pal.onPrimary(this)), FrameLayout.LayoutParams(dp(24), dp(24), Gravity.CENTER))
        bar.addView(power, LinearLayout.LayoutParams(dp(48), dp(48)))
        root.addView(bar, FrameLayout.LayoutParams(-1, -2, Gravity.BOTTOM))

        panel = root
        wm.addView(root, lp(WindowManager.LayoutParams.MATCH_PARENT, true))
    }

    override fun onDestroy() { hidePanel(); edge?.let { wm.removeView(it) }; super.onDestroy() }
}
