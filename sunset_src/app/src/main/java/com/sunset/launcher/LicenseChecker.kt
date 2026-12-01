package com.sunset.launcher

import android.content.Context
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.os.Build

const val MC_PACKAGE = "com.mojang.minecraftpe"

sealed class LicenseResult {
    data class Ok(val info: PackageInfo, val installer: String?) : LicenseResult()
    object NotInstalled : LicenseResult()
    data class Untrusted(val installer: String?) : LicenseResult()
}

/**
 * Basic ownership check: Minecraft must be installed from a real store.
 * This is not DRM. The game still enforces its own license.
 */
object LicenseChecker {
    private val trustedInstallers = setOf(
        "com.android.vending",
        "com.amazon.venezia",
        "com.sec.android.app.samsungapps"
    )

    fun check(context: Context): LicenseResult {
        val pm = context.packageManager
        val info = try {
            pm.getPackageInfo(MC_PACKAGE, 0)
        } catch (e: PackageManager.NameNotFoundException) {
            return LicenseResult.NotInstalled
        }
        val installer = if (Build.VERSION.SDK_INT >= 30) {
            pm.getInstallSourceInfo(MC_PACKAGE).installingPackageName
        } else {
            @Suppress("DEPRECATION") pm.getInstallerPackageName(MC_PACKAGE)
        }
        return if (installer in trustedInstallers) LicenseResult.Ok(info, installer)
        else LicenseResult.Untrusted(installer)
    }
}
