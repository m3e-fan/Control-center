package com.example.cc

import android.content.ComponentName
import android.content.Context
import android.provider.Settings
import kotlin.concurrent.thread

/** Usa o Shizuku só para conceder WRITE_SECURE_SETTINGS e ligar o serviço de gesto. */
object ShadeSetup {

    /** Roda em background; `done` é chamado fora da main thread. */
    fun grantAndEnable(ctx: Context, done: (Boolean) -> Unit = {}) {
        val app = ctx.applicationContext
        thread {
            Sh.runWait("pm grant ${app.packageName} android.permission.WRITE_SECURE_SETTINGS")
            done(enable(app))
        }
    }

    /** Liga o ShadeBridgeService. Só funciona depois do grant. */
    fun enable(ctx: Context): Boolean = runCatching {
        val me = ComponentName(ctx, ShadeBridgeService::class.java).flattenToString()
        val cr = ctx.contentResolver
        val cur = Settings.Secure.getString(cr, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES).orEmpty()
        if (!cur.split(':').contains(me)) {
            Settings.Secure.putString(cr, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES,
                if (cur.isEmpty()) me else "$cur:$me")
        }
        Settings.Secure.putInt(cr, Settings.Secure.ACCESSIBILITY_ENABLED, 1)
        true
    }.getOrDefault(false)
} 
