package com.takvim1.app

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Typeface
import android.net.Uri
import android.os.Bundle
import android.os.PowerManager
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

class SettingsActivity : Activity() {

    private lateinit var batteryStatus: TextView

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(24), dp(20), dp(20))
        }

        root.addView(TextView(this).apply {
            text = "Ayarlar"
            textSize = 26f
            setTypeface(typeface, Typeface.BOLD)
            setTextColor(getColor(R.color.ink))
        })
        root.addView(TextView(this).apply {
            text = "Widget'ın her gün gece yarısı kendiliğinden güncellenmesi için telefonun uygulamayı " +
                "arka planda kapatmaması gerekir. Aşağıdaki ayarları yap; her satırdaki düğme seni " +
                "doğrudan ilgili ekrana götürür."
            textSize = 14f
            setTextColor(getColor(R.color.muted))
            setPadding(0, dp(8), 0, dp(16))
        })

        batteryStatus = addItem(
            root,
            "Pil optimizasyonunu kapat",
            "Takvim1 için \"Kısıtlama yok / Optimizasyon yapma\" seç.",
            "Aç"
        ) { requestIgnoreBattery() }

        addItem(
            root,
            "Otomatik başlatma / Arka planda çalıştır",
            "Takvim1'e otomatik başlatma ve arka planda çalışma iznini ver (vivo: Otomatik başlatma).",
            "Aç"
        ) { openAutoStart() }

        addItem(
            root,
            "Yüksek arka plan güç tüketimi",
            "vivo/iQOO: Takvim1'e \"Yüksek arka plan güç tüketimine izin ver\" seçeneğini aç.",
            "Aç"
        ) { openHighPower() }

        addItem(
            root,
            "Uygulama bilgisi",
            "Pil → Kısıtlama yok; izinler ve bildirimler buradan kontrol edilir.",
            "Aç"
        ) { openAppDetails() }

        val btns = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, dp(16), 0, 0)
        }
        btns.addView(Button(this).apply {
            text = "Ayarları yaptım, bir daha gösterme"
            isAllCaps = false
            setOnClickListener {
                Prefs.setSetupDone(this@SettingsActivity, true)
                finish()
            }
        })
        btns.addView(Button(this).apply {
            text = "Sonra"
            isAllCaps = false
            setOnClickListener { finish() }
        })
        root.addView(btns)

        setContentView(ScrollView(this).apply {
            setBackgroundColor(getColor(R.color.bg))
            addView(root)
        })
    }

    override fun onResume() {
        super.onResume()
        val ok = isIgnoringBattery()
        batteryStatus.text = if (ok) "✓ Tamam" else "Gerekli"
        batteryStatus.setTextColor(if (ok) 0xFF188038.toInt() else 0xFFC5221F.toInt())
    }

    /** Başlık + açıklama + durum + tek tıkla git düğmesi içeren kart. Durum TextView'ını döndürür. */
    private fun addItem(
        parent: LinearLayout, title: String, desc: String, action: String, onClick: () -> Unit
    ): TextView {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundResource(R.drawable.bg_item)
            setPadding(dp(16), dp(14), dp(16), dp(14))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(12) }
        }
        val top = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        top.addView(TextView(this).apply {
            text = title
            textSize = 16f
            setTypeface(typeface, Typeface.BOLD)
            setTextColor(getColor(R.color.ink))
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        })
        val status = TextView(this).apply {
            textSize = 13f
            setTypeface(typeface, Typeface.BOLD)
        }
        top.addView(status)
        card.addView(top)
        card.addView(TextView(this).apply {
            text = desc
            textSize = 13f
            setTextColor(getColor(R.color.muted))
            setPadding(0, dp(4), 0, dp(8))
        })
        card.addView(Button(this).apply {
            text = action
            isAllCaps = false
            setOnClickListener { onClick() }
        })
        parent.addView(card)
        return status
    }

    private fun isIgnoringBattery(): Boolean {
        val pm = getSystemService(Context.POWER_SERVICE) as PowerManager
        return pm.isIgnoringBatteryOptimizations(packageName)
    }

    private fun requestIgnoreBattery() {
        val direct = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS)
            .setData(Uri.parse("package:$packageName"))
        val list = Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)
        if (!tryStart(direct) && !tryStart(list)) openAppDetails()
    }

    private fun openAutoStart() {
        val candidates = listOf(
            // vivo / iQOO
            comp("com.vivo.permissionmanager", "com.vivo.permissionmanager.activity.BgStartUpManagerActivity"),
            comp("com.iqoo.secure", "com.iqoo.secure.ui.phoneoptimize.AddWhiteListActivity"),
            comp("com.iqoo.secure", "com.iqoo.secure.ui.phoneoptimize.BgStartUpManager"),
            comp("com.vivo.permissionmanager", "com.vivo.permissionmanager.activity.PurviewTabActivity"),
            // diğer markalar
            comp("com.miui.securitycenter", "com.miui.permcenter.autostart.AutoStartManagementActivity"),
            comp("com.coloros.safecenter", "com.coloros.safecenter.permission.startup.StartupAppListActivity"),
            comp("com.huawei.systemmanager", "com.huawei.systemmanager.startupmgr.ui.StartupNormalAppListActivity")
        )
        for (i in candidates) if (tryStart(i)) return
        openAppDetails()
    }

    private fun openHighPower() {
        val candidates = listOf(
            comp("com.vivo.abe", "com.vivo.applicationbehaviorengine.ui.ExcessivePowerManagerActivity"),
            comp("com.iqoo.powersaving", "com.iqoo.powersaving.PowerSavingManagerActivity")
        )
        for (i in candidates) if (tryStart(i)) return
        if (!tryStart(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))) openAppDetails()
    }

    private fun openAppDetails() {
        val i = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$packageName"))
        if (!tryStart(i)) Toast.makeText(this, "Ayarlar açılamadı", Toast.LENGTH_SHORT).show()
    }

    private fun comp(pkg: String, cls: String) =
        Intent().setComponent(ComponentName(pkg, cls))

    private fun tryStart(intent: Intent): Boolean = try {
        startActivity(intent)
        true
    } catch (e: ActivityNotFoundException) {
        false
    } catch (e: SecurityException) {
        false
    } catch (e: Exception) {
        false
    }
}
