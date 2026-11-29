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
        listOf(
            Tile("\uD83D\uDCF6", "Wi-Fi", { (applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager).isWifiEnabled },
                { Sh.run("svc wifi ${if (it) "enable" else "disable"}") }),
            Tile("\uD83D\uDCE1", "Data", { g("mobile_data") }, { Sh.run("svc data ${if (it) "enable" else "disable"}") }),
            Tile("\uD83D\uDD35", "Bluetooth", { g("bluetooth_on") }, { Sh.run("svc bluetooth ${if (it) "enable" else "disable"}") }),
            Tile("\u2708\uFE0F", "Airplane", { g("airplane_mode_on") },
                { Sh.run("cmd connectivity airplane-mode ${if (it) "enable" else "disable"}") }),
            Tile("\uD83D\uDD26", "Flashlight", { torch }, {
                torch = it; try { cam.setTorchMode(cam.cameraIdList[0], it) } catch (_: Exception) {} }),
            Tile("\uD83D\uDD04", "Rotate",
                { Settings.System.getInt(contentResolver, "accelerometer_rotation", 0) == 1 },
                { Sh.run("settings put system accelerometer_rotation ${if (it) 1 else 0}") }),
            Tile("\uD83D\uDD15", "DND", { Settings.Global.getInt(contentResolver, "zen_mode", 0) != 0 },
                { Sh.run("cmd notification set_dnd ${if (it) "on" else "off"}") }),
            Tile("\uD83D\uDD12", "Lock", { false }, { Sh.run("input keyevent 26") })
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

    /** Opens the panel; if something fails, shows the error on screen instead of crashing. */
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

    private fun showPanel() {
        val root = FrameLayout(this).apply { setBackgroundColor(Pal.panel(this@CCService) and 0x00FFFFFF or (0xF0 shl 24)); setOnClickListener { hidePanel() } }
        val col = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(16), dp(48), dp(16), dp(24)) }

        col.addView(TextClock(this).apply { format12Hour = "HH:mm"; format24Hour = "HH:mm"; textSize = 44f; setTextColor(Pal.text(context)) })
        col.addView(TextClock(this).apply { format12Hour = "EEE, MMM d"; format24Hour = "EEE, MMM d"; setTextColor(Pal.sub(context)) })

        val max = 255
        col.addView(SeekBar(this).apply {
            this.max = max
            progress = Settings.System.getInt(contentResolver, Settings.System.SCREEN_BRIGHTNESS, 128)
            setPadding(0, dp(24), 0, dp(24))
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(s: SeekBar, p: Int, user: Boolean) {
                    if (user) Sh.run("settings put system screen_brightness_mode 0; settings put system screen_brightness $p")
                }
                override fun onStartTrackingTouch(s: SeekBar) {}
                override fun onStopTrackingTouch(s: SeekBar) {}
            })
        })

        val on = Pal.primary(this); val off = Pal.off(this)
        var row: LinearLayout? = null
        tiles.forEachIndexed { i, t ->
            if (i % 4 == 0) row = LinearLayout(this).also { col.addView(it) }
            val tv = TextView(this).apply {
                gravity = Gravity.CENTER; textSize = 20f
                text = "${t.icon}\n"; append(android.text.SpannableString(t.label).also {
                    it.setSpan(android.text.style.RelativeSizeSpan(.5f), 0, it.length, 0) })
                fun paint() { val s = t.read(); background = bg(if (s) on else off, if (s) 22 else 34)
                    setTextColor(if (s) Pal.onPrimary(context) else Pal.text(context)) }
                paint()
                setOnClickListener { t.set(!t.read()); postDelayed({ paint() }, 400); if (t.label == "Lock") hidePanel() }
            }
            row!!.addView(tv, LinearLayout.LayoutParams(0, dp(72), 1f).apply { setMargins(dp(5), dp(5), dp(5), dp(5)) })
        }

        mediaCard = MediaCard(this, ::dp).also { it.start()
            col.addView(it.view, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(12) }) }

        if (!Sh.ready) col.addView(TextView(this).apply {
            text = "Shizuku is not running or not granted. Toggles that need it will do nothing."
            setTextColor(Color.parseColor("#FFB4A9")); setPadding(0, dp(16), 0, 0) })

        root.addView(col)
        panel = root
        wm.addView(root, lp(WindowManager.LayoutParams.MATCH_PARENT, true))
    }

    override fun onDestroy() { hidePanel(); edge?.let { wm.removeView(it) }; super.onDestroy() }
}
