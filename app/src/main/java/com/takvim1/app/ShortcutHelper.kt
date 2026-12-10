package com.takvim1.app

import android.content.Context
import android.content.Intent
import android.content.pm.ShortcutInfo
import android.content.pm.ShortcutManager
import android.graphics.drawable.Icon
import android.net.Uri

object ShortcutHelper {
    private const val ID = "takvim_day"

    fun calendarIntent(ctx: Context): Intent {
        val main = Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_CALENDAR)
        val ai = try {
            ctx.packageManager.resolveActivity(main, 0)?.activityInfo
        } catch (e: Exception) {
            null
        }
        return if (ai != null && ai.packageName != "android") {
            Intent(Intent.ACTION_MAIN)
                .addCategory(Intent.CATEGORY_LAUNCHER)
                .setClassName(ai.packageName, ai.name)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        } else {
            Intent(Intent.ACTION_VIEW, Uri.parse("content://com.android.calendar/time/${System.currentTimeMillis()}"))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }

    private fun info(ctx: Context, styleId: Int): ShortcutInfo {
        val bmp = IconRenderer.render(ctx, IconStyle.byId(styleId), 288, 64)
        return ShortcutInfo.Builder(ctx, ID)
            .setShortLabel("Takvim")
            .setLongLabel("Takvim")
            .setIcon(Icon.createWithBitmap(bmp))
            .setIntent(
                Intent(ctx, TrampolineActivity::class.java)
                    .setAction(Intent.ACTION_MAIN)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
            .build()
    }

    fun requestPin(ctx: Context): Boolean {
        val sm = ctx.getSystemService(ShortcutManager::class.java) ?: return false
        if (!sm.isRequestPinShortcutSupported) return false
        val style = Prefs.currentStyle(ctx)
        Prefs.setShortcutStyle(ctx, style)
        return sm.requestPinShortcut(info(ctx, style), null)
    }

    fun updateAll(ctx: Context) {
        try {
            val sm = ctx.getSystemService(ShortcutManager::class.java) ?: return
            if (sm.pinnedShortcuts.any { it.id == ID }) {
                sm.updateShortcuts(listOf(info(ctx, Prefs.shortcutStyle(ctx))))
            }
        } catch (e: Exception) {
        }
    }
}