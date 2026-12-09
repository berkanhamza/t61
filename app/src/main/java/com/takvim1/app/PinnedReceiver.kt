package com.takvim1.app

import android.appwidget.AppWidgetManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/** Ana ekrana widget eklendiğinde sistemin çağırdığı geri çağrı. */
class PinnedReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val id = intent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID)
        val style = intent.getIntExtra(EXTRA_STYLE, Prefs.currentStyle(context))
        if (id != AppWidgetManager.INVALID_APPWIDGET_ID) {
            Prefs.setWidgetStyle(context, id, style)
        }
        WidgetUpdater.updateAll(context)
        WidgetUpdater.scheduleMidnight(context)
    }

    companion object {
        const val EXTRA_STYLE = "style"
    }
}
