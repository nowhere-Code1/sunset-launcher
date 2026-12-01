package com.sunset.launcher

import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import java.io.File

class MainActivity : AppCompatActivity() {
    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setBackgroundColor(Color.parseColor("#0E0F13"))
            setPadding(dp(24), dp(24), dp(24), dp(24))
        }
        val card = MaterialCardView(this).apply {
            radius = dp(20).toFloat()
            cardElevation = dp(16).toFloat()
            setCardBackgroundColor(Color.parseColor("#1A1C23"))
            strokeColor = Color.parseColor("#3A2A22")
            strokeWidth = dp(1)
        }
        val inner = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(24), dp(24), dp(24), dp(24))
        }
        val title = TextView(this).apply {
            text = "Sunset Launcher — BETA"
            textSize = 24f
            setTextColor(Color.parseColor("#FF8A4C"))
        }
        val status = TextView(this).apply {
            text = "Beta preview mode is active. You can test the launcher interface and diagnostics. Minecraft launching and game loading are disabled in this preview."
            textSize = 14f
            setTextColor(Color.parseColor("#C2C5D0"))
            setPadding(0, dp(12), 0, dp(20))
        }
        val diagnostics = MaterialButton(this).apply { text = "Run diagnostics" }
        val output = TextView(this).apply {
            textSize = 12f
            setTextColor(Color.parseColor("#9AA0B0"))
            setTextIsSelectable(true)
            setPadding(0, dp(16), 0, 0)
        }
        inner.addView(title)
        inner.addView(status)
        inner.addView(diagnostics)
        inner.addView(ScrollView(this).apply { addView(output) }, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(240)))
        card.addView(inner)
        root.addView(card, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT))
        setContentView(root)

        diagnostics.setOnClickListener {
            val pm = packageManager
            val installed = try {
                val info = if (android.os.Build.VERSION.SDK_INT >= 33)
                    pm.getPackageInfo(MC_PACKAGE, PackageManager.PackageInfoFlags.of(0))
                else @Suppress("DEPRECATION") pm.getPackageInfo(MC_PACKAGE, 0)
                "Detected Minecraft package: ${info.packageName}\nVersion: ${info.versionName ?: "unknown"}\nVersion code: ${if (android.os.Build.VERSION.SDK_INT >= 28) info.longVersionCode else @Suppress("DEPRECATION") info.versionCode}"
            } catch (_: PackageManager.NameNotFoundException) { "Minecraft package: not detected" }
            val crashFile = File(filesDir, "last_crash.txt")
            val previousCrash = if (crashFile.exists()) crashFile.readText().also { crashFile.delete() } else "No saved launcher crash log"
            output.text = "BETA DIAGNOSTICS\nAndroid: ${android.os.Build.VERSION.RELEASE} (API ${android.os.Build.VERSION.SDK_INT})\nDevice ABI: ${android.os.Build.SUPPORTED_ABIS.joinToString()}\n$installed\n\nGame loader: disabled in beta preview\nGame launch: disabled in beta preview\n\n$previousCrash"
        }
        val crashFile = File(filesDir, "last_crash.txt")
        if (crashFile.exists()) output.text = "Previous launcher crash:\n${crashFile.readText()}".also { crashFile.delete() }
    }
}
