package com.takvim1.app

import android.app.Activity
import android.app.AlertDialog
import android.app.Dialog
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.view.WindowManager
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.PopupMenu
import android.widget.Toast

class MainActivity : Activity() {

    private lateinit var preview: ImageView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        preview = findViewById(R.id.preview)
        preview.setOnClickListener { showPicker() }
        findViewById<View>(R.id.changeBtn).setOnClickListener { showPicker() }
        findViewById<View>(R.id.addBtn).setOnClickListener { showSizeDialog() }

        findViewById<ImageButton>(R.id.menuBtn).setOnClickListener { v ->
            val menu = PopupMenu(this, v)
            menu.menu.add(0, 1, 0, "Ayarlar")
            menu.setOnMenuItemClickListener {
                startActivity(Intent(this, SettingsActivity::class.java))
                true
            }
            menu.show()
        }

        refreshPreview()
        WidgetUpdater.updateAll(this)
        WidgetUpdater.scheduleMidnight(this)

        // İlk açılışta ve ayarlar tamamlanmadıysa her açılışta öneri ekranı
        if (savedInstanceState == null && !Prefs.setupDone(this)) {
            startActivity(Intent(this, SettingsActivity::class.java))
        }
    }

    private fun refreshPreview() {
        val style = IconStyle.byId(Prefs.currentStyle(this))
        preview.setImageBitmap(IconRenderer.render(this, style, 600, 140))
    }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    /** Alta açılan, şeffaf, yan yana simge seçici. */
    private fun showPicker() {
        val dialog = Dialog(this)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(dp(12), dp(20), dp(12), dp(28))
            setBackgroundResource(R.drawable.bg_picker)
        }
        for (style in IconStyle.ALL) {
            val iv = ImageView(this).apply {
                setImageBitmap(IconRenderer.render(this@MainActivity, style, 360, 140))
                layoutParams = LinearLayout.LayoutParams(0, dp(110), 1f).apply {
                    setMargins(dp(6), 0, dp(6), 0)
                }
                scaleType = ImageView.ScaleType.FIT_CENTER
                setOnClickListener {
                    Prefs.setCurrentStyle(this@MainActivity, style.id)
                    refreshPreview()
                    dialog.dismiss()
                }
            }
            row.addView(iv)
        }
        dialog.setContentView(row)
        dialog.window?.apply {
            setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            setGravity(Gravity.BOTTOM)
            addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)
            setDimAmount(0.45f)
        }
        dialog.show()
    }

    private fun showSizeDialog() {
        AlertDialog.Builder(this)
            .setTitle("Widget boyutu")
            .setItems(arrayOf("1x1", "2x2", "Kısayol (uygulama gibi, sistem yazısıyla)")) { _, which ->
                when (which) {
                    0 -> pinWidget(Widget1x1::class.java)
                    1 -> pinWidget(Widget2x2::class.java)
                    else -> {
                        if (!ShortcutHelper.requestPin(this)) {
                            Toast.makeText(this, "Bu telefon kısayol eklemeyi desteklemiyor.", Toast.LENGTH_LONG).show()
                        }
                    }
                }
            }
            .setNegativeButton("Vazgeç", null)
            .show()
    }

    private fun pinWidget(cls: Class<*>) {
        val mgr = AppWidgetManager.getInstance(this)
        if (Build.VERSION.SDK_INT >= 26 && mgr.isRequestPinAppWidgetSupported) {
            val cb = Intent(this, PinnedReceiver::class.java)
                .putExtra(PinnedReceiver.EXTRA_STYLE, Prefs.currentStyle(this))
            val pi = PendingIntent.getBroadcast(
                this, 7, cb,
                PendingIntent.FLAG_UPDATE_CURRENT or
                    (if (Build.VERSION.SDK_INT >= 31) PendingIntent.FLAG_MUTABLE else 0)
            )
            mgr.requestPinAppWidget(ComponentName(this, cls), null, pi)
        } else {
            Toast.makeText(
                this,
                "Ana ekrana uzun bas > Widget'lar > Takvim1 yolunu kullan.",
                Toast.LENGTH_LONG
            ).show()
        }
    }
}
