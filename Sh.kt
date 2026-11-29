package com.example.cc
import android.content.pm.PackageManager
import android.util.Log
import rikka.shizuku.Shizuku
import kotlin.concurrent.thread

/** Runs shell commands as the Shizuku user (adb shell or root). */
object Sh {
    val ready get() = Shizuku.pingBinder() && Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED
    fun run(cmd: String) {
        if (!ready) return
        thread {
            try {
                // newProcess is private in Shizuku 13+, so call it by reflection
                val m = Shizuku::class.java.getDeclaredMethod(
                    "newProcess", Array<String>::class.java, Array<String>::class.java, String::class.java)
                m.isAccessible = true
                (m.invoke(null, arrayOf("sh", "-c", cmd), null, null) as Process).waitFor()
            } catch (e: Throwable) { Log.e("CC", "shell failed: $cmd", e) }
        }
    }
}
