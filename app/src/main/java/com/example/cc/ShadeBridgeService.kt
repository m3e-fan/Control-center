package com.example.cc

import android.accessibilityservice.AccessibilityService
import android.app.KeyguardManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.PixelFormat
import android.os.Build
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import kotlin.math.abs

/**
 * Faixa invisível sobre a barra de status (TYPE_ACCESSIBILITY_OVERLAY fica acima da status bar).
 * Estilo "dual shade" do Android 17:
 *  - arrastar p/ baixo na metade DIREITA  -> painel personalizado (CCService)
 *  - arrastar p/ baixo na metade ESQUERDA -> notificações oficiais
 * A faixa consome o toque, então o SystemUI não abre junto.
 */
class ShadeBridgeService : AccessibilityService() {

    private companion object {
        const val QS_ZONE_START = 0.5f
    }

    private lateinit var wm: WindowManager
    private var strip: View? = null

    private val screenReceiver = object : BroadcastReceiver() {
        override fun onReceive(c: Context, i: Intent) {
            when (i.action) {
                Intent.ACTION_SCREEN_OFF -> removeStrip()
                Intent.ACTION_USER_PRESENT -> addStrip()
            }
        }
    }

    override fun onServiceConnected() {
        wm = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        registerReceiver(screenReceiver, IntentFilter().apply {
            addAction(Intent.ACTION_SCREEN_OFF)
            addAction(Intent.ACTION_USER_PRESENT)
        })
        // Na tela de bloqueio o painel oficial continua valendo.
        val locked = (getSystemService(Context.KEYGUARD_SERVICE) as KeyguardManager).isKeyguardLocked
        if (!locked) addStrip()
    }

    private fun statusBarHeight(): Int {
        val id = resources.getIdentifier("status_bar_height", "dimen", "android")
        val h = if (id > 0) resources.getDimensionPixelSize(id) else 0
        return h.coerceAtLeast((24 * resources.displayMetrics.density).toInt())
    }

    private fun addStrip() {
        if (strip != null) return
        val slop = ViewConfiguration.get(this).scaledTouchSlop
        val v = object : View(this) {
            private var downX = 0f
            private var downY = 0f
            private var fired = false

            override fun onTouchEvent(e: MotionEvent): Boolean {
                when (e.actionMasked) {
                    MotionEvent.ACTION_DOWN -> { downX = e.rawX; downY = e.rawY; fired = false }
                    MotionEvent.ACTION_MOVE -> if (!fired) {
                        val dy = e.rawY - downY
                        val dx = e.rawX - downX
                        if (dy > slop * 2 && dy > abs(dx) && width > 0) {
                            fired = true
                            onPullDown(downX / width.toFloat())
                        }
                    }
                }
                return true
            }
        }
        val lp = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            statusBarHeight(),
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply { gravity = Gravity.TOP or Gravity.START }
        runCatching { wm.addView(v, lp); strip = v }
    }

    private fun removeStrip() {
        strip?.let { runCatching { wm.removeView(it) } }
        strip = null
    }

    private fun onPullDown(xFraction: Float) {
        if (xFraction >= QS_ZONE_START) {
            val cc = CCService.instance
            if (cc != null) cc.openPanel()
            else performGlobalAction(GLOBAL_ACTION_QUICK_SETTINGS) // serviço parado: usa o oficial
        } else {
            performGlobalAction(GLOBAL_ACTION_NOTIFICATIONS)
        }
    }

    /** Rede de segurança (melhor esforço): fecha o shade oficial se abrir com o seu painel aberto. */
    override fun onAccessibilityEvent(e: AccessibilityEvent) {
        if (!CCService.panelOpen) return
        if (e.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return
        if (e.packageName?.toString() != "com.android.systemui") return
        if (e.className?.toString()?.contains("NotificationShade", ignoreCase = true) == true &&
            Build.VERSION.SDK_INT >= 31) {
            performGlobalAction(GLOBAL_ACTION_DISMISS_NOTIFICATION_SHADE)
        }
    }

    override fun onInterrupt() {}

    override fun onDestroy() {
        runCatching { unregisterReceiver(screenReceiver) }
        removeStrip()
        super.onDestroy()
    }
} 
