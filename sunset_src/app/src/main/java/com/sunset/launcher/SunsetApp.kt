package com.sunset.launcher

import android.app.Application
import android.content.Context
import java.io.File

class SunsetApp : Application() {
    override fun attachBaseContext(base: Context) {
        super.attachBaseContext(base)
        // Beta preview intentionally does not load or launch Minecraft.
    }

    override fun onCreate() {
        super.onCreate()
        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            try { File(filesDir, "last_crash.txt").writeText(throwable.stackTraceToString()) } catch (_: Throwable) {}
            previous?.uncaughtException(thread, throwable)
        }
    }
}
