package com.example.cc
import android.animation.ArgbEvaluator
import android.animation.ValueAnimator
import android.app.*
import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PixelFormat
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.hardware.camera2.CameraManager
import android.os.BatteryManager
import android.os.Build
import android.os.IBinder
import android.os.SystemClock
import android.provider.AlarmClock
import android.provider.Settings
import android.telephony.TelephonyManager
import android.util.Log
import android.view.*
import android.view.animation.DecelerateInterpolator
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
    const val LOCATION = "M12 2C8.13 2 5 5.13 5 9c0 5.25 7 13 7 13s7-7.75 7-13c0-3.87-3.13-7-7-7zm0 9.5c-1.38 0-2.5-1.12-2.5-2.5s1.12-2.5 2.5-2.5 2.5 1.12 2.5 2.5-1.12 2.5-2.5 2.5z"
    const val BATTERY = "M15.67 4H14V2h-4v2H8.33C7.6 4 7 4.6 7 5.33v15.33C7 21.4 7.6 22 8.33 22h7.33c.74 0 1.34-.6 1.34-1.33V5.33C17 4.6 16.4 4 15.67 4z"
    const val BRIGHT = "M20 8.69V4h-4.69L12 .69 8.69 4H4v4.69L.69 12 4 15.31V20h4.69L12 23.31 15.31 20H20v-4.69L23.31 12 20 8.69zM12 18c-.89 0-1.74-.2-2.5-.55C11.56 16.5 13 14.42 13 12s-1.44-4.5-3.5-5.45C10.26 6.2 11.11 6 12 6c3.31 0 6 2.69 6 6s-2.69 6-6 6z"
    const val PENCIL = "M3 17.25V21h3.75L17.81 9.94l-3.75-3.75L3 17.25zM20.71 7.04c.39-.39.39-1.02 0-1.41l-2.34-2.34c-.39-.39-1.02-.39-1.41 0l-1.83 1.83 3.75 3.75 1.83-1.83z"
    const val CHEVRON = "M10 6L8.59 7.41 13.17 12l-4.58 4.59L10 18l6-6z"
    const val CHECK = "M9 16.17L4.83 12l-1.42 1.41L9 19 21 7l-1.41-1.41z"
    const val SHARE = "M18 16.08c-.76 0-1.44.3-1.96.77L8.91 12.7c.05-.23.09-.46.09-.7s-.04-.47-.09-.7l7.05-4.11c.54.5 1.25.81 2.04.81 1.66 0 3-1.34 3-3s-1.34-3-3-3-3 1.34-3 3c0 .24.04.47.09.7L8.04 9.81C7.5 9.31 6.79 9 6 9c-1.66 0-3 1.34-3 3s1.34 3 3 3c.79 0 1.5-.31 2.04-.81l7.12 4.16c-.05.21-.08.43-.08.65 0 1.61 1.31 2.92 2.92 2.92 1.61 0 2.92-1.31 2.92-2.92s-1.31-2.92-2.92-2.92z"
    const val REC = "M12 4a8 8 0 1 0 0 16 8 8 0 0 0 0-16zm0 4a4 4 0 1 1 0 8 4 4 0 0 1 0-8z"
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

/** Capsule brightness bar: Primary fill, SurfaceContainer track, thin handle after the fill. */
class Slider(ctx: Context, private val on: Int, private val off: Int, private val knob: Int,
             start: Int, private val change: (Int) -> Unit) : View(ctx) {
    private var value = start.coerceIn(1, 255)
    private var disp = 0f
    private var last = 0L
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val rect = RectF()
    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        ValueAnimator.ofFloat(0f, value.toFloat()).apply {
            duration = 450; interpolator = DecelerateInterpolator()
            addUpdateListener { disp = it.animatedValue as Float; invalidate() }
        }.start()
    }
    override fun onDraw(c: Canvas) {
        val d = resources.displayMetrics.density
        val w = width.toFloat(); val h = height.toFloat()
        rect.set(0f, 0f, w, h)
        val clip = Path().apply { addRoundRect(rect, h / 2, h / 2, Path.Direction.CW) }
        c.save(); c.clipPath(clip)
        p.color = off; c.drawRect(rect, p)
        val x = w * disp / 255f
        p.color = on; c.drawRect(0f, 0f, x, h, p)
        c.restore()
        p.color = knob
        val tx = (x + 8f * d).coerceIn(12f * d, w - 10f * d)
        c.drawRoundRect(tx - 1.5f * d, 10f * d, tx + 1.5f * d, h - 10f * d, 2f * d, 2f * d, p)
    }
    override fun onTouchEvent(e: MotionEvent): Boolean {
        when (e.actionMasked) {
            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE, MotionEvent.ACTION_UP -> {
                parent?.requestDisallowInterceptTouchEvent(true)
                value = (e.x / width * 255).toInt().coerceIn(1, 255)
                disp = value.toFloat()
                invalidate()
                val now = SystemClock.uptimeMillis()
                if (e.actionMasked == MotionEvent.ACTION_UP || now - last > 100) { last = now; change(value) }
            }
        }
        return true
    }
}

class Tile(val icon: String, val label: String, val wide: Boolean, val toggle: Boolean, val showSub: Boolean,
           val read: () -> Boolean, val tap: () -> Unit)

class CCService : Service() {
    companion object {
        @Volatile var running = false
        /** Usado pelo ShadeBridgeService (mesmo processo) para abrir o painel sem Intent. */
        @Volatile var instance: CCService? = null
        @Volatile var panelOpen = false
    }

    /** Abre o painel (chamado pelo gesto na barra de status). */
    fun openPanel() { if (panel == null) safeShow() }

    private lateinit var wm: WindowManager
    private var edge: View? = null
    private var panel: View? = null
    private var torch = false
    private var recording = false
    private var mediaCard: MediaCard? = null
    private var lastTry = 0L

    private fun g(k: String) = Settings.Global.getInt(contentResolver, k, 0) == 1
    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
    private fun bg(c: Int, r: Int) = GradientDrawable().apply { setColor(c); cornerRadius = dp(r).toFloat() }
    private fun onOff(b: Boolean) = if (b) "enable" else "disable"
    private fun toast(s: String) = Toast.makeText(this, s, Toast.LENGTH_SHORT).show()
    private fun sysDim(n: String): Int {
        val id = resources.getIdentifier(n, "dimen", "android")
        return if (id > 0) resources.getDimensionPixelSize(id) else 0
    }
    private fun haptic(v: View) { v.performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK) }

    private fun open(i: Intent) {
        try { startActivity(i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) } catch (_: Exception) { toast("Indispon\u00edvel neste aparelho") }
        hidePanel()
    }

    private val tiles by lazy {
        val cam = getSystemService(CameraManager::class.java)
        listOf(
            Tile(Ic.WIFI, "Wi-Fi", false, true, false, { g("wifi_on") }, { Sh.run("svc wifi ${onOff(!g("wifi_on"))}") }),
            Tile(Ic.DATA, "Dados m\u00f3veis", false, true, false, { g("mobile_data") }, { Sh.run("svc data ${onOff(!g("mobile_data"))}") }),
            Tile(Ic.BT, "Bluetooth", true, true, false, { g("bluetooth_on") }, { Sh.run("svc bluetooth ${onOff(!g("bluetooth_on"))}") }),
            Tile(Ic.DND, "N\u00e3o perturbe", true, true, true,
                { Settings.Global.getInt(contentResolver, "zen_mode", 0) != 0 },
                { val on = Settings.Global.getInt(contentResolver, "zen_mode", 0) != 0
                  Sh.run("cmd notification set_dnd ${if (on) "off" else "on"}") }),
            Tile(Ic.SHARE, "Quick Share", true, false, false, { false }, {
                try {
                    startActivity(Intent().setClassName("com.google.android.gms", "com.google.android.gms.nearby.sharing.ReceiveSurfaceActivity")
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                } catch (_: Exception) { toast("Quick Share indispon\u00edvel") }
                hidePanel() }),
            Tile(Ic.TORCH, "Lanterna", false, true, false, { torch }, {
                torch = !torch; try { cam.setTorchMode(cam.cameraIdList[0], torch) } catch (_: Exception) {} }),
            Tile(Ic.PLANE, "Modo avi\u00e3o", false, true, false, { g("airplane_mode_on") },
                { Sh.run("cmd connectivity airplane-mode ${onOff(!g("airplane_mode_on"))}") }),
            Tile(Ic.ROTATE, "Rota\u00e7\u00e3o autom\u00e1tica", false, true, false,
                { Settings.System.getInt(contentResolver, "accelerometer_rotation", 0) == 1 },
                { val on = Settings.System.getInt(contentResolver, "accelerometer_rotation", 0) == 1
                  Sh.run("settings put system accelerometer_rotation ${if (on) 0 else 1}") }),
            Tile(Ic.BATTERY, "Economia de bateria", false, true, false, { g("low_power") },
                { Sh.run("settings put global low_power ${if (g("low_power")) 0 else 1}") }),
            Tile(Ic.CAST, "Transmitir tela", false, false, false, { false }, { open(Intent(Settings.ACTION_CAST_SETTINGS)) }),
            Tile(Ic.ALARM, "Alarme", false, false, false, { false }, { open(Intent(AlarmClock.ACTION_SHOW_ALARMS)) }),
            Tile(Ic.LOCATION, "Localiza\u00e7\u00e3o", false, true, false,
                { Settings.Secure.getInt(contentResolver, "location_mode", 0) != 0 },
                { val on = Settings.Secure.getInt(contentResolver, "location_mode", 0) != 0
                  Sh.run("settings put secure location_mode ${if (on) 0 else 3}") }),
            Tile(Ic.REC, "Gravar tela", false, true, false, { recording }, {
                if (!recording) {
                    recording = true
                    Sh.run("mkdir -p /sdcard/Movies; screenrecord --time-limit 180 /sdcard/Movies/CC_\$(date +%s).mp4")
                    hidePanel()
                } else { recording = false; Sh.run("pkill -2 screenrecord") } })
        )
    }

    override fun onBind(i: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        running = true
        instance = this
        wm = getSystemService(WINDOW_SERVICE) as WindowManager
        val ch = NotificationChannel("cc", "Control Center", NotificationManager.IMPORTANCE_MIN)
        getSystemService(NotificationManager::class.java).createNotificationChannel(ch)
        startForeground(1, Notification.Builder(this, "cc").setSmallIcon(android.R.drawable.ic_menu_manage)
            .setContentTitle("Control Center").build())
        try { addEdge() } catch (e: Throwable) {
            Toast.makeText(this, "Handle: ${e.javaClass.simpleName}: ${e.message}", Toast.LENGTH_LONG).show()
        }
        // Religa o gesto da barra de status se o sistema o desligou (precisa do grant via Shizuku)
        runCatching { ShadeSetup.enable(this) }
    }

    private fun lp(h: Int, focus: Boolean = false) = WindowManager.LayoutParams(
        WindowManager.LayoutParams.MATCH_PARENT, h,
        WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
        WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
            (if (focus) 0 else WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE), PixelFormat.TRANSLUCENT
    ).apply { gravity = Gravity.TOP }

    /** Pull handle at the top: a downward drag opens the panel. */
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
        if (System.currentTimeMillis() - lastTry < 1500) return
        lastTry = System.currentTimeMillis()
        try { showPanel() } catch (e: Throwable) {
            Log.e("CC", "showPanel failed", e)
            removeNow()
            Toast.makeText(this, "${e.javaClass.simpleName}: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun removeNow() {
        mediaCard?.stop(); mediaCard = null
        panel?.let { try { wm.removeView(it) } catch (_: Exception) {} }; panel = null; panelOpen = false
    }

    private fun hidePanel() {
        val p = panel ?: return
        val mc = mediaCard
        panel = null; mediaCard = null; panelOpen = false
        p.animate().alpha(0f).setDuration(160).withEndAction {
            mc?.stop(); try { wm.removeView(p) } catch (_: Exception) {}
        }.start()
    }

    private fun tileView(t: Tile): View {
        val on = Pal.primary(this); val off = Pal.surfaceContainer(this)
        val ink = Pal.onPrimary(this); val txt = Pal.onSurface(this)
        val box = LinearLayout(this).apply { isClickable = true; contentDescription = t.label }
        val shape = GradientDrawable().apply { setColor(off); cornerRadius = dp(28).toFloat() }
        box.background = shape
        val holderShape = GradientDrawable()
        val icon = IconView(this, t.icon, txt)
        val sub = TextView(this).apply { textSize = 11f; setTextColor(Pal.onSurfaceVariant(this@CCService)) }
        if (t.wide) {
            box.gravity = Gravity.CENTER_VERTICAL; box.setPadding(dp(7), 0, dp(10), 0)
            val holder = FrameLayout(this).apply { background = holderShape }
            holder.addView(icon, FrameLayout.LayoutParams(dp(22), dp(22), Gravity.CENTER))
            box.addView(holder, LinearLayout.LayoutParams(dp(42), dp(42)))
            val colv = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(10), 0, 0, 0) }
            colv.addView(TextView(this).apply {
                text = t.label; textSize = 14f; setTextColor(txt); maxLines = 1
                typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL) })
            if (t.showSub) colv.addView(sub)
            box.addView(colv, LinearLayout.LayoutParams(0, -2, 1f))
        } else {
            box.gravity = Gravity.CENTER
            box.addView(icon, LinearLayout.LayoutParams(dp(26), dp(26)))
        }

        val ev = ArgbEvaluator()
        var curBg = 0; var curIc = txt; var curR = 0f
        fun look(b: Int, i: Int, r: Float) {
            curBg = b; curIc = i; curR = r
            if (t.wide) { holderShape.setColor(b); holderShape.cornerRadius = r } else { shape.setColor(b); shape.cornerRadius = r }
            icon.tint(i)
        }
        fun render(s: Boolean, animate: Boolean) {
            val tb = if (s) on else if (t.wide) (on and 0x00FFFFFF) else off
            val ti = if (s) ink else txt
            val tr = dp(if (t.wide) 14 else if (s) 18 else 28).toFloat()
            if (t.showSub) sub.text = if (s) "Ativado" else "Desativado"
            if (!animate) { look(tb, ti, tr); return }
            val fb = curBg; val fi = curIc; val fr = curR
            ValueAnimator.ofFloat(0f, 1f).apply {
                duration = 240
                addUpdateListener { a ->
                    val f = a.animatedFraction
                    look(ev.evaluate(f, fb, tb) as Int, ev.evaluate(f, fi, ti) as Int, fr + (tr - fr) * f)
                }
            }.start()
        }
        render(t.read(), false)

        box.setOnTouchListener { v, e ->
            when (e.actionMasked) {
                MotionEvent.ACTION_DOWN -> v.animate().scaleX(0.94f).scaleY(0.94f).setDuration(90).start()
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> v.animate().scaleX(1f).scaleY(1f).setDuration(140).start()
            }
            false
        }
        box.setOnClickListener { v ->
            haptic(v)
            t.tap()
            if (t.toggle) {
                v.postDelayed({ render(t.read(), true) }, 400)
                v.postDelayed({ render(t.read(), true) }, 1400)
            }
        }
        return box
    }

    private fun showPanel() {
        val blur = Build.VERSION.SDK_INT >= 31 && wm.isCrossWindowBlurEnabled
        val alpha = if (blur) 0xCC else 0xF4
        val root = FrameLayout(this).apply {
            setBackgroundColor((Pal.surface(this@CCService) and 0x00FFFFFF) or (alpha shl 24))
            setOnClickListener { hidePanel() }
        }
        val col = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), sysDim("status_bar_height") + dp(16), dp(16), dp(16))
        }

        // header: clock + date on the left, carrier and indicators on the right
        val head = LinearLayout(this).apply { gravity = Gravity.TOP }
        val left = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        left.addView(TextClock(this).apply {
            format12Hour = "HH:mm"; format24Hour = "HH:mm"; textSize = 36f; setTextColor(Pal.onSurface(context))
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL) })
        left.addView(TextClock(this).apply {
            format12Hour = "EEE, MMM d"; format24Hour = "EEE, MMM d"; textSize = 13f; setTextColor(Pal.onSurfaceVariant(context)) })
        head.addView(left, LinearLayout.LayoutParams(0, -2, 1f))
        val right = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; gravity = Gravity.END }
        val carrier = try { getSystemService(TelephonyManager::class.java)?.networkOperatorName ?: "" } catch (_: Exception) { "" }
        right.addView(TextView(this).apply { text = carrier; textSize = 13f; setTextColor(Pal.onSurface(context)); gravity = Gravity.END })
        val ind = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL or Gravity.END; setPadding(0, dp(6), 0, 0) }
        fun small(p: String) = ind.addView(IconView(this, p, Pal.onSurface(this)), LinearLayout.LayoutParams(dp(15), dp(15)).apply { marginEnd = dp(6) })
        if (g("airplane_mode_on")) small(Ic.PLANE) else if (g("wifi_on")) small(Ic.WIFI)
        small(Ic.BATTERY)
        val bat = getSystemService(BatteryManager::class.java).getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
        ind.addView(TextView(this).apply { text = "$bat%"; textSize = 12f; setTextColor(Pal.onSurface(context)) })
        right.addView(ind)
        head.addView(right)
        col.addView(head)

        // brightness: capsule + auto-brightness button
        val start = Settings.System.getInt(contentResolver, Settings.System.SCREEN_BRIGHTNESS, 128)
        val sRow = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL }
        sRow.addView(Slider(this, Pal.primary(this), Pal.surfaceContainer(this), Pal.onSurface(this), start) { v ->
            Sh.run("settings put system screen_brightness_mode 0; settings put system screen_brightness $v")
        }, LinearLayout.LayoutParams(0, dp(40), 1f))
        val auto = FrameLayout(this).apply {
            isClickable = true; contentDescription = "Brilho autom\u00e1tico"
            setOnClickListener { haptic(it); Sh.run("settings put system screen_brightness_mode 1"); toast("Brilho autom\u00e1tico") }
        }
        auto.addView(IconView(this, Ic.BRIGHT, Pal.onSurface(this)), FrameLayout.LayoutParams(dp(22), dp(22), Gravity.CENTER))
        sRow.addView(auto, LinearLayout.LayoutParams(dp(44), dp(44)).apply { marginStart = dp(6) })
        col.addView(sRow, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(18); bottomMargin = dp(12) })

        // tile grid (4 columns, wide tiles take 2)
        var row: LinearLayout? = null
        var used = 0
        tiles.forEach { t ->
            val span = if (t.wide) 2 else 1
            if (row == null || used + span > 4) { row = LinearLayout(this).also { col.addView(it) }; used = 0 }
            used += span
            row!!.addView(tileView(t), LinearLayout.LayoutParams(0, dp(56), span.toFloat()).apply { setMargins(dp(4), dp(4), dp(4), dp(4)) })
        }

        // edit shortcut opens the app's setup screen
        val edit = LinearLayout(this).apply { gravity = Gravity.END }
        val pencil = FrameLayout(this).apply {
            isClickable = true; contentDescription = "Configura\u00e7\u00f5es do app"
            setOnClickListener { haptic(it); open(Intent(this@CCService, MainActivity::class.java)) }
        }
        pencil.addView(IconView(this, Ic.PENCIL, Pal.onSurface(this)), FrameLayout.LayoutParams(dp(20), dp(20), Gravity.CENTER))
        edit.addView(pencil, LinearLayout.LayoutParams(dp(40), dp(40)).apply { marginEnd = dp(4) })
        col.addView(edit)

        mediaCard = MediaCard(this, ::dp).also { it.start()
            col.addView(it.view, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(8) }) }

        root.addView(col, FrameLayout.LayoutParams(-1, -2, Gravity.TOP))

        // footer: status pill, settings, power
        val bar = LinearLayout(this).apply {
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(16), 0, dp(16), sysDim("navigation_bar_height") + dp(12))
        }
        val pill = LinearLayout(this).apply {
            gravity = Gravity.CENTER_VERTICAL; background = bg(Pal.surfaceContainer(this@CCService), 24)
            setPadding(dp(16), 0, dp(12), 0); isClickable = true
            setOnClickListener { haptic(it); open(Intent(this@CCService, MainActivity::class.java)) }
        }
        pill.addView(IconView(this, Ic.INFO, Pal.onSurfaceVariant(this)), LinearLayout.LayoutParams(dp(18), dp(18)))
        pill.addView(TextView(this).apply {
            text = if (Sh.ready) "Shizuku conectado" else "Shizuku desconectado"
            textSize = 13f; setTextColor(Pal.onSurface(context)); setPadding(dp(10), 0, 0, 0) }, LinearLayout.LayoutParams(0, -2, 1f))
        pill.addView(IconView(this, Ic.CHEVRON, Pal.onSurfaceVariant(this)), LinearLayout.LayoutParams(dp(18), dp(18)))
        bar.addView(pill, LinearLayout.LayoutParams(0, dp(48), 1f))
        val gear = FrameLayout(this).apply {
            isClickable = true; contentDescription = "Configura\u00e7\u00f5es"
            setOnClickListener { haptic(it); open(Intent(Settings.ACTION_SETTINGS)) }
        }
        gear.addView(IconView(this, Ic.GEAR, Pal.onSurface(this)), FrameLayout.LayoutParams(dp(24), dp(24), Gravity.CENTER))
        bar.addView(gear, LinearLayout.LayoutParams(dp(48), dp(48)).apply { setMargins(dp(8), 0, dp(8), 0) })
        val power = FrameLayout(this).apply {
            background = bg(Pal.primary(this@CCService), 24); isClickable = true; contentDescription = "Bloquear tela"
            setOnClickListener { haptic(it); Sh.run("input keyevent 26"); hidePanel() }
        }
        power.addView(IconView(this, Ic.POWER, Pal.onPrimary(this)), FrameLayout.LayoutParams(dp(24), dp(24), Gravity.CENTER))
        bar.addView(power, LinearLayout.LayoutParams(dp(48), dp(48)))
        root.addView(bar, FrameLayout.LayoutParams(-1, -2, Gravity.BOTTOM))

        panel = root
        panelOpen = true
        val wp = lp(WindowManager.LayoutParams.MATCH_PARENT, true)
        if (blur) { wp.flags = wp.flags or WindowManager.LayoutParams.FLAG_BLUR_BEHIND; wp.blurBehindRadius = dp(40) }
        wm.addView(root, wp)

        // open animation
        root.alpha = 0f; col.translationY = -dp(36).toFloat(); bar.translationY = dp(24).toFloat()
        root.animate().alpha(1f).setDuration(200).start()
        col.animate().translationY(0f).setDuration(280).setInterpolator(DecelerateInterpolator()).start()
        bar.animate().translationY(0f).setDuration(280).setInterpolator(DecelerateInterpolator()).start()
    }

    override fun onDestroy() {
        running = false
        instance = null
        panelOpen = false
        removeNow(); edge?.let { try { wm.removeView(it) } catch (_: Exception) {} }
        super.onDestroy()
    }
} 
