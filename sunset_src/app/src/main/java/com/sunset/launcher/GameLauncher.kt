package com.sunset.launcher

import android.content.Context
import android.content.Intent

object GameLauncher {
    /** Starts the game's own MainActivity inside this process. Returns an error or null. */
    fun launch(context: Context): String? {
        if (!GameLoader.ready) return GameLoader.error ?: "Game loader is not ready"
        return try {
            val intent = Intent().setClassName(context.packageName, "com.mojang.minecraftpe.MainActivity")
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
            null
        } catch (t: Throwable) {
            t.stackTraceToString()
        }
    }
}
