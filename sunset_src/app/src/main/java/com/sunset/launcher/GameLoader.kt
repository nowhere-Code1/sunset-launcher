package com.sunset.launcher

import android.content.Context
import android.content.ContextWrapper
import android.content.res.AssetManager
import android.os.Build
import dalvik.system.PathClassLoader
import org.lsposed.hiddenapibypass.HiddenApiBypass

/**
 * Makes the installed (licensed) Minecraft runnable inside this process:
 *  1. builds a class loader over the game's APK + split APKs and native lib dirs
 *  2. swaps it in as this app's class loader, so the manifest entry
 *     com.mojang.minecraftpe.MainActivity resolves to the game's real class
 *  3. adds the game's APKs to our AssetManager so the game finds its assets
 *
 * Runs once per process from SunsetApp.attachBaseContext.
 */
object GameLoader {
    @Volatile var ready = false
    @Volatile var error: String? = null

    fun prepare(base: Context) {
        try {
            if (LicenseChecker.check(base) !is LicenseResult.Ok) {
                error = "Minecraft not found or not from a trusted store"
                return
            }
            if (Build.VERSION.SDK_INT >= 28) HiddenApiBypass.addHiddenApiExemptions("L")

            val ai = base.packageManager.getApplicationInfo(MC_PACKAGE, 0)
            val apks = listOf(ai.sourceDir) + (ai.splitSourceDirs?.toList() ?: emptyList())

            val libs = mutableListOf<String>()
            ai.nativeLibraryDir?.let { libs += it }
            for (apk in apks) for (abi in Build.SUPPORTED_ABIS) libs += "$apk!/lib/$abi"

            val loader = PathClassLoader(
                apks.joinToString(":"),
                libs.joinToString(":"),
                base.classLoader
            )
            swapClassLoader(base, loader)

            val addAssetPath = AssetManager::class.java.getMethod("addAssetPath", String::class.java)
            for (apk in apks) addAssetPath.invoke(base.assets, apk)

            ready = true
        } catch (t: Throwable) {
            error = t.stackTraceToString()
        }
    }

    private fun swapClassLoader(base: Context, loader: ClassLoader) {
        var c: Context = base
        while (c is ContextWrapper && c.baseContext != null) c = c.baseContext
        val pkgInfo = c.javaClass.getDeclaredField("mPackageInfo")
            .apply { isAccessible = true }.get(c)!!
        pkgInfo.javaClass.getDeclaredField("mClassLoader")
            .apply { isAccessible = true }.set(pkgInfo, loader)
    }
}
