package com.example.ffcompanion

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.graphics.Color
import android.view.Gravity

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val bg = Color.rgb(7, 20, 38)
        val cyan = Color.rgb(34, 184, 255)
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(28, 32, 28, 32)
            setBackgroundColor(bg)
        }
        fun text(value: String, size: Float, color: Int) = TextView(this).apply {
            text = value; textSize = size; setTextColor(color); gravity = Gravity.CENTER
            setPadding(8, 12, 8, 12)
        }
        layout.addView(text("FF COMPANION PANEL", 25f, cyan))
        layout.addView(text("Practice tools + manual map markers", 15f, Color.WHITE))
        layout.addView(text(
            "This is an independent companion overlay. It does not connect to, read, or modify Free Fire.",
            13f, Color.LTGRAY
        ))
        val permission = Button(this).apply {
            text = "1. Grant floating-window permission"
            setOnClickListener {
                if (!Settings.canDrawOverlays(this@MainActivity)) {
                    val intent = Intent(
                        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:$packageName")
                    )
                    startActivity(intent)
                } else {
                    text = "Overlay permission already granted"
                }
            }
        }
        layout.addView(permission)
        val start = Button(this).apply {
            text = "2. Start floating panel"
            setOnClickListener {
                if (!Settings.canDrawOverlays(this@MainActivity)) {
                    permission.performClick()
                } else {
                    val intent = Intent(this@MainActivity, OverlayService::class.java)
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) startForegroundService(intent)
                    else startService(intent)
                }
            }
        }
        layout.addView(start)
        val stop = Button(this).apply {
            text = "Stop floating panel"
            setOnClickListener { stopService(Intent(this@MainActivity, OverlayService::class.java)) }
        }
        layout.addView(stop)
        setContentView(layout)
    }
}
