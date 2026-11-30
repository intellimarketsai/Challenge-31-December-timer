package com.challenge.timer

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import java.time.ZonedDateTime

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        createChannel(context)
        if (intent.action == ACTION_FINISH) {
            val notification = NotificationCompat.Builder(context, CHANNEL)
                .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
                .setContentTitle("Time's up!")
                .setContentText("31 December Challenge complete.")
                .setPriority(NotificationCompat.PRIORITY_MAX)
                .setCategory(NotificationCompat.CATEGORY_ALARM)
                .setAutoCancel(true)
                .build()
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.notify(FINISH_ID, notification)
            return
        }
        updateNotification(context)
        CountdownWidgetProvider.updateAll(context)
        scheduleNextTick(context)
    }

    companion object {
        const val CHANNEL = "challenge_countdown"
        const val ACTION_TICK = "com.challenge.timer.TICK"
        const val ACTION_FINISH = "com.challenge.timer.FINISH"
        const val FINISH_ID = 32
        private const val TICK_ID = 31

        fun createChannel(context: Context) {
            if (Build.VERSION.SDK_INT >= 26) {
                val channel = NotificationChannel(CHANNEL, "Challenge countdown", NotificationManager.IMPORTANCE_LOW)
                channel.description = "Your December challenge countdown"
                val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                manager.createNotificationChannel(channel)
                val alarmChannel = NotificationChannel("challenge_alarm", "Times up alarm", NotificationManager.IMPORTANCE_HIGH)
                alarmChannel.description = "Rings when the challenge ends"
                val alarmManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                alarmManager.createNotificationChannel(alarmChannel)
            }
        }

        fun updateNotification(context: Context) {
            val now = ZonedDateTime.now()
            val builder = NotificationCompat.Builder(context, CHANNEL)
                .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
                .setContentTitle("31 December Challenge")
                .setContentText("${TimerCore.formatted(now)} · ${TimerCore.label(now)}")
                .setOngoing(true)
                .setOnlyAlertOnce(true)
                .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                .setPriority(NotificationCompat.PRIORITY_LOW)
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.notify(TICK_ID, builder.build())
        }

        fun schedule(context: Context) {
            createChannel(context)
            updateNotification(context)
            scheduleNextTick(context)
            val finish = TimerCore.end().toInstant().toEpochMilli()
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            val intent = Intent(context, AlarmReceiver::class.java).setAction(ACTION_FINISH)
            val pending = PendingIntent.getBroadcast(context, 2, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
            if (Build.VERSION.SDK_INT < 31 || alarmManager.canScheduleExactAlarms()) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, finish, pending)
            } else {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, finish, pending)
            }
        }

        private fun scheduleNextTick(context: Context) {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            val intent = Intent(context, AlarmReceiver::class.java).setAction(ACTION_TICK)
            val pending = PendingIntent.getBroadcast(context, 1, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
            val next = (System.currentTimeMillis() / 60000L + 1) * 60000L
            if (Build.VERSION.SDK_INT < 31 || alarmManager.canScheduleExactAlarms()) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, next, pending)
            } else {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, next, pending)
            }
        }
    }
}
