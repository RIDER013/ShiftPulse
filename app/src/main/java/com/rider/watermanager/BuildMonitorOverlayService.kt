package com.rider.watermanager

import android.app.Service
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.TextView
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import kotlin.concurrent.thread

class BuildMonitorOverlayService : Service() {
    private lateinit var wm: WindowManager
    private var panel: TextView? = null
    private var params: WindowManager.LayoutParams? = null
    private val handler = Handler(Looper.getMainLooper())
    private var lastTap = 0L
    private var dragging = false
    private var startX = 0
    private var startY = 0
    private var initialX = 0
    private var initialY = 0
    private var stopped = false

    private val refresh = object : Runnable {
        override fun run() {
            loadRuns()
            if (!stopped) handler.postDelayed(this, 60_000L)
        }
    }

    override fun onCreate() {
        super.onCreate()
        val channelId = "rider_build_monitor"
        val manager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        if (android.os.Build.VERSION.SDK_INT >= 26) {
            manager.createNotificationChannel(NotificationChannel(channelId, "RIDER Build Monitor", NotificationManager.IMPORTANCE_LOW))
        }
        val notification = if (android.os.Build.VERSION.SDK_INT >= 26) {
            Notification.Builder(this, channelId)
                .setSmallIcon(android.R.drawable.stat_sys_download_done)
                .setContentTitle("RIDER Live Build Monitor")
                .setContentText("Floating GitHub Actions status is active")
                .setOngoing(true)
                .build()
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(this)
                .setSmallIcon(android.R.drawable.stat_sys_download_done)
                .setContentTitle("RIDER Live Build Monitor")
                .setContentText("Floating GitHub Actions status is active")
                .setOngoing(true)
                .build()
        }
        startForeground(77, notification)
        wm = getSystemService(WINDOW_SERVICE) as WindowManager
        val view = TextView(this).apply {
            text = "RIDER LIVE BUILD MONITOR\nLoading GitHub Actions…\nDrag from this panel • Double-tap to close"
            setTextColor(Color.WHITE)
            textSize = 13f
            setPadding(24, 20, 24, 20)
            setBackgroundColor(0xDD17191D.toInt())
            setOnTouchListener { v, event ->
                val lp = params ?: return@setOnTouchListener false
                when (event.action) {
                    MotionEvent.ACTION_DOWN -> {
                        val now = System.currentTimeMillis()
                        if (now - lastTap < 350L) {
                            stopSelf()
                            return@setOnTouchListener true
                        }
                        lastTap = now
                        startX = event.rawX.toInt()
                        startY = event.rawY.toInt()
                        initialX = lp.x
                        initialY = lp.y
                        dragging = true
                        true
                    }
                    MotionEvent.ACTION_MOVE -> {
                        if (dragging) {
                            lp.x = initialX + event.rawX.toInt() - startX
                            lp.y = initialY + event.rawY.toInt() - startY
                            runCatching { wm.updateViewLayout(v, lp) }
                        }
                        true
                    }
                    MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> { dragging = false; true }
                    else -> true
                }
            }
        }
        panel = view
        params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 18
            y = 140
        }
        runCatching { wm.addView(view, params) }.onFailure { stopSelf() }
        handler.post(refresh)
    }

    private fun loadRuns() {
        thread(name = "rider-build-monitor") {
            val result = runCatching {
                val connection = URL("https://api.github.com/repos/RIDER013/Water-Manager-/actions/runs?per_page=8").openConnection() as HttpURLConnection
                connection.connectTimeout = 10_000
                connection.readTimeout = 10_000
                connection.setRequestProperty("Accept", "application/vnd.github+json")
                connection.setRequestProperty("User-Agent", "RIDER-Water-Manager-Build-Monitor")
                try {
                    val body = connection.inputStream.bufferedReader().use { it.readText() }
                    val runs = JSONObject(body).optJSONArray("workflow_runs")
                    if (runs == null || runs.length() == 0) "No GitHub Actions runs found."
                    else buildString {
                        append("RIDER LIVE BUILD MONITOR\n")
                        for (i in 0 until minOf(5, runs.length())) {
                            val run = runs.getJSONObject(i)
                            val name = run.optString("name", "Workflow")
                            val number = run.optInt("run_number", 0)
                            val status = run.optString("status", "unknown")
                            val conclusion = run.optString("conclusion", "")
                            val branch = run.optString("head_branch", "")
                            append("#").append(number).append(" ").append(name).append("\n")
                            append(if (status == "completed") conclusion.uppercase() else status.uppercase())
                            if (branch.isNotBlank()) append(" • ").append(branch)
                            append("\n")
                        }
                        append("Auto refresh: 60 sec\nDrag to move • Double-tap to close")
                    }
                } finally { connection.disconnect() }
            }.getOrElse { "RIDER LIVE BUILD MONITOR\nGitHub status unavailable: ${it.message ?: "network error"}\nRetrying in 60 sec" }
            handler.post { panel?.text = result }
        }
    }

    override fun onDestroy() {
        stopped = true
        handler.removeCallbacksAndMessages(null)
        panel?.let { view -> runCatching { wm.removeView(view) } }
        panel = null
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
