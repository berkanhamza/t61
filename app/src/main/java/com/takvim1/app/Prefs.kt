package com.takvim1.app

import android.content.Context

object Prefs {
    private const val NAME = "takvim1"

    private fun sp(ctx: Context) = ctx.getSharedPreferences(NAME, Context.MODE_PRIVATE)

    /** Uygulama içinde seçili (yeni eklenecek widget'lar için) stil. */
    fun currentStyle(ctx: Context): Int = sp(ctx).getInt("style", 1)
    fun setCurrentStyle(ctx: Context, id: Int) = sp(ctx).edit().putInt("style", id).apply()

    /** Her widget'ın kendi stili; yoksa o anki seçili stil atanır. */
    fun widgetStyle(ctx: Context, widgetId: Int): Int {
        val s = sp(ctx)
        val key = "w_$widgetId"
        if (!s.contains(key)) s.edit().putInt(key, currentStyle(ctx)).apply()
        return s.getInt(key, 1)
    }
    fun setWidgetStyle(ctx: Context, widgetId: Int, style: Int) =
        sp(ctx).edit().putInt("w_$widgetId", style).apply()
    fun removeWidget(ctx: Context, widgetId: Int) =
        sp(ctx).edit().remove("w_$widgetId").apply()

    fun shortcutStyle(ctx: Context): Int = sp(ctx).getInt("shortcut_style", 1)
    fun setShortcutStyle(ctx: Context, id: Int) = sp(ctx).edit().putInt("shortcut_style", id).apply()

    fun setupDone(ctx: Context): Boolean = sp(ctx).getBoolean("setup_done", false)
    fun setSetupDone(ctx: Context, v: Boolean) = sp(ctx).edit().putBoolean("setup_done", v).apply()
}
