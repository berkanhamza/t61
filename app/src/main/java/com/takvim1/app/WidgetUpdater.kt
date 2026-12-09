package com.takvim1.app

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.widget.RemoteViews
import java.time.LocalDate
import java.time.ZoneId

object WidgetUpdater {

    private const val PX_1X1 = 256
    private const val PX_2X2 = 400

    fun updateAll(ctx: Context) {
        val mgr = AppWidgetManager.getInstance(ctx)
        for (id in mgr.getAppWidgetIds(ComponentName(ctx, Widget1x1::class.java))) {
            update(ctx, mgr, id, PX_1X1, 64, 20f)
        }
        for (id in mgr.getAppWidgetIds(ComponentName(ctx, Widget2x2::class.java))) {
            update(ctx, mgr, id, PX_2X2, 140, 22f)
        }
        ShortcutHelper.updateAll(ctx)
    }

    fun update1x1(ctx: Context, mgr: AppWidgetManager, ids: IntArray) =
        ids.forEach { update(ctx, mgr, it, PX_1X1, 64, 20f) }

    fun update2x2(ctx: Context, mgr: AppWidgetManager, ids: IntArray) =
        ids.forEach { update(ctx, mgr, it, PX_2X2, 140, 22f) }

    private fun update(ctx: Context, mgr: AppWidgetManager, id: Int, px: Int, cellDp: Int, labelSp: Float) {
        val style = IconStyle.byId(Prefs.widgetStyle(ctx, id))
        val bmp = IconRenderer.render(ctx, style, px, cellDp)
        val rv = RemoteViews(ctx.packageName, R.layout.widget_icon)
        rv.setImageViewBitmap(R.id.icon, bmp)
        rv.setTextViewTextSize(R.id.label, android.util.TypedValue.COMPLEX_UNIT_SP, labelSp)
        rv.setOnClickPendingIntent(R.id.root, calendarPendingIntent(ctx))
        mgr.updateAppWidget(id, rv)
    }

    /** Varsayılan takvim uygulamasını açan PendingIntent. */
    private fun calendarPendingIntent(ctx: Context): PendingIntent {
        val flags = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        val main = Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_CALENDAR)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        val resolvable = try {
            ctx.packageManager.resolveActivity(main, 0) != null
        } catch (e: Exception) {
            false
        }
        val intent = if (resolvable) {
            main
        } else {
            Intent(Intent.ACTION_VIEW, Uri.parse("content://com.android.calendar/time/${System.currentTimeMillis()}"))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return PendingIntent.getActivity(ctx, 0, intent, flags)
    }

    /** Bir sonraki gece yarısı için alarm kurar. */
    fun scheduleMidnight(ctx: Context) {
        val am = ctx.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pi = PendingIntent.getBroadcast(
            ctx, 1,
            Intent(ctx, UpdateReceiver::class.java).setAction(UpdateReceiver.ACTION_MIDNIGHT),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val at = LocalDate.now().plusDays(1)
            .atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli() + 1000L
        try {
            if (Build.VERSION.SDK_INT < 31 || am.canScheduleExactAlarms()) {
                am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi)
            } else {
                am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi)
            }
        } catch (e: SecurityException) {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi)
        }
    }
}
