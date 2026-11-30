package com.challenge.timer

import android.Manifest
import android.app.Activity
import android.app.AlarmManager
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Button
import android.os.Handler
import android.os.Looper
import java.time.ZonedDateTime

class MainActivity : Activity() {
    private val handler = Handler(Looper.getMainLooper())
    private lateinit var countdown: TextView
    private lateinit var caption: TextView

    private val ticker = object : Runnable {
        override fun run() {
            val now = ZonedDateTime.now()
            countdown.text = TimerCore.formatted(now)
            caption.text = TimerCore.label(now)
            CountdownWidgetProvider.updateAll(this@MainActivity)
            handler.postDelayed(this, 1000)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(24, 32, 24, 32)
            setBackgroundColor(0xFF171717.toInt())
        }
        val title = TextView(this).apply {
            text = "31 DECEMBER CHALLENGE"
            textSize = 20f
            setTextColor(0xFFFFFFFF.toInt())
            gravity = Gravity.CENTER
        }
        countdown = TextView(this).apply {
            textSize = 34f
            setTextColor(0xFFFFFFFF.toInt())
            gravity = Gravity.CENTER
            setPadding(0, 28, 0, 12)
        }
        caption = TextView(this).apply {
            textSize = 16f
            setTextColor(0xFFBDBDBD.toInt())
            gravity = Gravity.CENTER
        }
        val info = TextView(this).apply {
            text = "1 DECEMBER 00:00  →  31 DECEMBER 23:59"
            textSize = 13f
            setTextColor(0xFFBDBDBD.toInt())
            gravity = Gravity.CENTER
            setPadding(0, 24, 0, 24)
        }
        val permissionButton = Button(this).apply {
            text = "Enable lock-screen countdown & alarm"
            setOnClickListener { requestPermissionsAndSchedule() }
        }
        root.addView(title)
        root.addView(countdown)
        root.addView(caption)
        root.addView(info)
        root.addView(permissionButton)
        setContentView(root)
        requestNotificationPermission()
        AlarmReceiver.schedule(this)
        handler.post(ticker)
    }

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 10)
        }
    }

    private fun requestPermissionsAndSchedule() {
        requestNotificationPermission()
        if (Build.VERSION.SDK_INT >= 31) {
            val alarm = getSystemService(ALARM_SERVICE) as AlarmManager
            if (!alarm.canScheduleExactAlarms()) {
                startActivity(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:$packageName")))
            }
        }
        AlarmReceiver.schedule(this)
    }

    override fun onDestroy() {
        handler.removeCallbacks(ticker)
        super.onDestroy()
    }
}
