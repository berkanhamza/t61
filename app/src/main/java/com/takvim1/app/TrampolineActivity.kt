package com.takvim1.app

import android.app.Activity
import android.os.Bundle

class TrampolineActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            startActivity(ShortcutHelper.calendarIntent(this))
        } catch (e: Exception) {
        }
        finish()
    }
}