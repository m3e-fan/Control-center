package com.example.cc
import android.app.Activity
import android.content.Intent
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.*
import rikka.shizuku.Shizuku

class MainActivity : Activity() {
    private lateinit var list: LinearLayout
    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
    private fun shape(c: Int, r: Int) = GradientDrawable().apply { setColor(c); cornerRadius = dp(r).toFloat() }

    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        val bg = Pal.surface(this)
        window.statusBarColor = bg; window.navigationBarColor = bg
        val scroll = ScrollView(this).apply { setBackgroundColor(bg); isFillViewport = true }
        list = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(20), dp(56), dp(20), dp(32)) }
        scroll.addView(list)
        setContentView(scroll)
    }

    override fun onResume() { super.onResume(); render() }

    private fun step(n: Int, title: String, desc: String, done: Boolean, action: String, f: () -> Unit) {
        val card = LinearLayout(this).apply {
            gravity = Gravity.CENTER_VERTICAL; background = shape(Pal.surfaceContainer(this@MainActivity), 24)
            setPadding(dp(16), dp(16), dp(16), dp(16))
        }
        val dot = FrameLayout(this).apply { background = shape(if (done) Pal.primary(this@MainActivity) else Pal.secondaryContainer(this@MainActivity), 16) }
        if (done) dot.addView(IconView(this, Ic.CHECK, Pal.onPrimary(this)), FrameLayout.LayoutParams(dp(18), dp(18), Gravity.CENTER))
        else dot.addView(TextView(this).apply { text = "$n"; gravity = Gravity.CENTER; setTextColor(Pal.onSecondaryContainer(context)) },
            FrameLayout.LayoutParams(-1, -1))
        card.addView(dot, LinearLayout.LayoutParams(dp(32), dp(32)))
        val col = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(14), 0, dp(8), 0) }
        col.addView(TextView(this).apply { text = title; textSize = 16f; setTextColor(Pal.onSurface(context)); typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL) })
        col.addView(TextView(this).apply { text = desc; textSize = 13f; setTextColor(Pal.onSurfaceVariant(context)) })
        card.addView(col, LinearLayout.LayoutParams(0, -2, 1f))
        if (!done) card.addView(TextView(this).apply {
            text = action; textSize = 13f; setTextColor(Pal.onPrimary(context)); background = shape(Pal.primary(context), 20)
            setPadding(dp(16), dp(10), dp(16), dp(10)); setOnClickListener { f() }
        })
        list.addView(card, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(10) })
    }

    private fun render() {
        list.removeAllViews()
        list.addView(TextView(this).apply {
            text = "Centro de Controle"; textSize = 32f; setTextColor(Pal.onSurface(context))
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
        })
        list.addView(TextView(this).apply {
            text = "Puxe para baixo no canto direito da barra de status ou a partir das duas linhas no topo."
            textSize = 14f; setTextColor(Pal.onSurfaceVariant(context)); setPadding(0, dp(6), 0, dp(24))
        })
        val overlay = Settings.canDrawOverlays(this)
        val shz = Sh.ready
        val notif = Settings.Secure.getString(contentResolver, "enabled_notification_listeners")?.contains(packageName) == true

        step(1, "Desenhar sobre outros apps", "Necess\u00e1rio para mostrar o painel.", overlay, "Permitir") {
            startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
        }
        step(2, "Acesso do Shizuku", "Controla Wi-Fi, dados, brilho e outros atalhos.", shz, "Permitir") {
            if (!Shizuku.pingBinder()) {
                Toast.makeText(this, "Abra o Shizuku e inicie o servi\u00e7o", Toast.LENGTH_LONG).show()
                packageManager.getLaunchIntentForPackage("moe.shizuku.privileged.api")?.let { startActivity(it) }
            } else Shizuku.requestPermission(1)
        }
        step(3, "Acesso \u00e0s notifica\u00e7\u00f5es", "Mostra o player de m\u00fasica no painel.", notif, "Permitir") {
            startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
        }

        val acc = Settings.Secure.getString(contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES)
            ?.contains("$packageName/") == true
        step(4, "Gesto na barra de status", "Direita abre este painel; esquerda abre as notifica\u00e7\u00f5es.", acc, "Ativar") {
            if (Sh.ready) ShadeSetup.grantAndEnable(this) { runOnUiThread { render() } }
            else {
                Toast.makeText(this, "Ative \"Control Center (gesto)\" em Acessibilidade", Toast.LENGTH_LONG).show()
                startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            }
        }

        val running = CCService.running
        list.addView(TextView(this).apply {
            text = if (running) "Parar" else "Iniciar centro de controle"
            gravity = Gravity.CENTER; textSize = 16f
            setTextColor(if (running) Pal.onSecondaryContainer(context) else Pal.onPrimary(context))
            background = shape(if (running) Pal.secondaryContainer(context) else Pal.primary(context), 28)
            setPadding(0, dp(18), 0, dp(18))
            setOnClickListener {
                if (running) stopService(Intent(this@MainActivity, CCService::class.java))
                else if (!overlay) Toast.makeText(context, "Permita desenhar sobre outros apps primeiro", Toast.LENGTH_LONG).show()
                else startForegroundService(Intent(this@MainActivity, CCService::class.java))
                postDelayed({ render() }, 500)
            }
        }, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(14) })
    }
} 
