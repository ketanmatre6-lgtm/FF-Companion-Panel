package com.example.ffcompanion

import android.app.*
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.GridLayout
import android.widget.Toast
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class OverlayService : Service() {
    private lateinit var wm: WindowManager
    private var panel: View? = null
    private var lastTap = 0L
    private var shots = 0
    private var quickPairs = 0
    private var markers = 0
    private var minimized = false

    override fun onCreate() {
        super.onCreate()
        createNotification()
        wm = getSystemService(WINDOW_SERVICE) as WindowManager
        showPanel()
    }

    private fun createNotification() {
        val channelId = "ff_companion_overlay"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(channelId, "Companion overlay", NotificationManager.IMPORTANCE_LOW)
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
        val notification = Notification.Builder(this, channelId)
            .setContentTitle("FF Companion Panel")
            .setContentText("Floating practice panel is active")
            .setSmallIcon(android.R.drawable.ic_menu_info_details)
            .build()
        startForeground(7, notification)
    }

    @Suppress("DEPRECATION")
    private fun showPanel() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(14, 12, 14, 12)
            setBackgroundColor(Color.rgb(7, 20, 38))
        }
        val body = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        val header = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        val title = TextView(this).apply {
            text = "FF COMPANION"; textSize = 15f; setTextColor(Color.rgb(34,184,255))
            setPadding(4, 8, 12, 8)
        }
        val minimize = Button(this).apply {
            text = "—"
            setOnClickListener {
                minimized = !minimized
                body.visibility = if (minimized) View.GONE else View.VISIBLE
                text = if (minimized) "+" else "—"
            }
        }
        val close = Button(this).apply { text = "×"; setOnClickListener { stopSelf() } }
        header.addView(title, LinearLayout.LayoutParams(0, -2, 1f))
        header.addView(minimize)
        header.addView(close)
        root.addView(header)

        val status = TextView(this).apply {
            text = "Practice pairs: 0  |  Shots: 0"
            textSize = 12f; setTextColor(Color.WHITE); setPadding(5, 8, 5, 8)
        }
        body.addView(status)

        val practice = Button(this).apply {
            text = "DOUBLE-TAP PRACTICE"
            setOnClickListener {
                val now = System.currentTimeMillis()
                shots++
                if (lastTap > 0 && now - lastTap <= 350) quickPairs++
                lastTap = now
                status.text = "Practice pairs: $quickPairs  |  Taps: $shots"
                Toast.makeText(this@OverlayService, "Practice tap recorded", Toast.LENGTH_SHORT).show()
            }
        }
        body.addView(practice)

        val mapTitle = TextView(this).apply {
            text = "MANUAL MAP MARKERS"; textSize = 13f
            setTextColor(Color.rgb(34,184,255)); setPadding(5, 10, 5, 4)
        }
        body.addView(mapTitle)
        val mapHint = TextView(this).apply {
            text = "Tap a grid square to add a note for a location you can already see."
            textSize = 11f; setTextColor(Color.LTGRAY); setPadding(5, 2, 5, 6)
        }
        body.addView(mapHint)
        val grid = GridLayout(this).apply { columnCount = 4 }
        for (i in 1..16) {
            val cell = Button(this).apply {
                text = "Mark $i"
                textSize = 10f
                setOnClickListener {
                    markers++
                    val time = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
                    Toast.makeText(this@OverlayService, "Manual marker $i saved at $time", Toast.LENGTH_SHORT).show()
                }
            }
            grid.addView(cell, GridLayout.LayoutParams().apply {
                width = 0; height = 92
                columnSpec = GridLayout.spec((i - 1) % 4, 1f)
                rowSpec = GridLayout.spec((i - 1) / 4)
                setMargins(2, 2, 2, 2)
            })
        }
        body.addView(grid)
        val disclaimer = TextView(this).apply {
            text = "Practice + manual notes only. No auto-fire, hidden enemy tracking, game memory access, or ban-evasion."
            textSize = 10f; setTextColor(Color.LTGRAY); setPadding(5, 8, 5, 2)
        }
        body.addView(disclaimer)
        root.addView(body)

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            else WindowManager.LayoutParams.TYPE_PHONE,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply { gravity = Gravity.TOP or Gravity.END; x = 12; y = 150 }

        header.setOnTouchListener(object : View.OnTouchListener {
            private var startX = 0
            private var startY = 0
            private var touchX = 0f
            private var touchY = 0f
            override fun onTouch(v: View, event: MotionEvent): Boolean {
                when (event.action) {
                    MotionEvent.ACTION_DOWN -> {
                        startX = params.x; startY = params.y
                        touchX = event.rawX; touchY = event.rawY
                        return true
                    }
                    MotionEvent.ACTION_MOVE -> {
                        params.x = startX + (touchX - event.rawX).toInt()
                        params.y = startY + (event.rawY - touchY).toInt()
                        wm.updateViewLayout(root, params)
                        return true
                    }
                }
                return false
            }
        })
        panel = root
        wm.addView(root, params)
    }

    override fun onDestroy() {
        panel?.let { try { wm.removeView(it) } catch (_: Exception) {} }
        panel = null
        stopForeground(STOP_FOREGROUND_REMOVE)
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
