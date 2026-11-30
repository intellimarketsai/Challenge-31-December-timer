package com.challenge.timer

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.widget.RemoteViews

class CountdownWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        updateAll(context)
    }

    companion object {
        fun updateAll(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val component = android.content.ComponentName(context, CountdownWidgetProvider::class.java)
            for (id in manager.getAppWidgetIds(component)) {
                val views = RemoteViews(context.packageName, R.layout.countdown_widget)
                val now = java.time.ZonedDateTime.now()
                views.setTextViewText(R.id.widget_countdown, TimerCore.formatted(now))
                views.setTextViewText(R.id.widget_caption, TimerCore.label(now))
                manager.updateAppWidget(id, views)
            }
        }
    }
}
