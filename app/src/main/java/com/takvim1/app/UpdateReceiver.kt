package com.takvim1.app

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/** Gece yarısı, saat/tarih değişimi ve yeniden başlatmada widget'ları yeniler. */
class UpdateReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        WidgetUpdater.updateAll(context)
        WidgetUpdater.scheduleMidnight(context)
    }

    companion object {
        const val ACTION_MIDNIGHT = "com.takvim1.app.MIDNIGHT"
    }
}
