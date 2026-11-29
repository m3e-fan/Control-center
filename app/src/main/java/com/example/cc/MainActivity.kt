package com.example.cc
import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.*
import rikka.shizuku.Shizuku

class MainActivity : Activity() {
    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        val col = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(48, 96, 48, 48) }
        fun btn(t: String, f: () -> Unit) = col.addView(Button(this).apply { text = t; setOnClickListener { f() } })
        val status = TextView(this).also { col.addView(it) }
        btn("1. Allow draw over apps") {
            startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
        }
        btn("2. Grant Shizuku access") {
            if (!Shizuku.pingBinder()) Toast.makeText(this, "Start Shizuku first", Toast.LENGTH_LONG).show()
            else Shizuku.requestPermission(1)
        }
        btn("3. Start control center") {
            startForegroundService(Intent(this, CCService::class.java))
        }
        btn("4. Allow notification access (media card)") {
            startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
        }
        btn("Stop") { stopService(Intent(this, CCService::class.java)) }
        status.text = "Swipe down from the very top edge of the screen to open the panel."
        setContentView(col)
    }
}
