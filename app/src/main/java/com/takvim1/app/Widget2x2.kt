package com.takvim1.app

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context

class Widget2x2 : AppWidgetProvider() {
    override fun onUpdate(context: Context, mgr: AppWidgetManager, ids: IntArray) {
        WidgetUpdater.update2x2(context, mgr, ids)
        WidgetUpdater.scheduleMidnight(context)
    }

    override fun onEnabled(context: Context) = WidgetUpdater.scheduleMidnight(context)

    override fun onDeleted(context: Context, ids: IntArray) {
        ids.forEach { Prefs.removeWidget(context, it) }
    }
}
