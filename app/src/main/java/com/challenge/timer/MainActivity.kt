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
import android.widget.EditText
import android.os.Handler
import android.os.Looper
import android.text.InputType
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
            setPadding(24, 24, 24, 24)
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
            setPadding(0, 20, 0, 8)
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
            setPadding(0, 16, 0, 12)
        }
        val permissionButton = Button(this).apply {
            text = "Enable lock-screen countdown & alarm"
            setOnClickListener { requestPermissionsAndSchedule() }
        }
        val shieldTitle = TextView(this).apply {
            text = "DECEMBER DIGITAL SHIELD"
            textSize = 18f
            setTextColor(0xFFFFFFFF.toInt())
            gravity = Gravity.CENTER
            setPadding(0, 22, 0, 6)
        }
        val shieldInfo = TextView(this).apply {
            text = "Best-effort screen guard for Shorts/Reels and websites. App screens can change, so test it before relying on it."
            textSize = 12f
            setTextColor(0xFFBDBDBD.toInt())
            gravity = Gravity.CENTER
        }
        val accessibilityButton = Button(this).apply {
            text = "Open Accessibility settings"
            setOnClickListener {
                startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            }
        }
        val siteLabel = TextView(this).apply {
            text = "Distracting website domains (comma-separated)"
            textSize = 13f
            setTextColor(0xFFFFFFFF.toInt())
            setPadding(0, 12, 0, 4)
        }
        val websites = EditText(this).apply {
            hint = "example.com, another-site.com"
            setTextColor(0xFFFFFFFF.toInt())
            setHintTextColor(0xFFBDBDBD.toInt())
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE
            minLines = 2
            setText(getSharedPreferences("shield", MODE_PRIVATE).getString("domains", ""))
        }
        val saveSites = Button(this).apply {
            text = "Save website list"
            setOnClickListener {
                getSharedPreferences("shield", MODE_PRIVATE).edit()
                    .putString("domains", websites.text.toString()).apply()
                android.widget.Toast.makeText(this@MainActivity, "Website list saved", android.widget.Toast.LENGTH_SHORT).show()
            }
        }
        val note = TextView(this).apply {
            text = "During Dec 1–31, the service presses Back only when it can identify a selected Shorts/Reels tab or a saved domain in a supported browser. It does not inspect video content, block all network traffic, or guarantee every app version. Accessibility permission is required."
            textSize = 11f
            setTextColor(0xFF9E9E9E.toInt())
            gravity = Gravity.CENTER
            setPadding(0, 8, 0, 0)
        }
        root.addView(title)
        root.addView(countdown)
        root.addView(caption)
        root.addView(info)
        root.addView(permissionButton)
        root.addView(shieldTitle)
        root.addView(shieldInfo)
        root.addView(accessibilityButton)
        root.addView(siteLabel)
        root.addView(websites)
        root.addView(saveSites)
        root.addView(note)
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