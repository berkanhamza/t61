package com.takvim1.app

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Typeface
import android.os.Build
import java.time.LocalDate
import kotlin.math.max
import kotlin.math.min

object IconRenderer {

    // 1 = Pazartesi ... 7 = Pazar
    private val DAYS = arrayOf("PZT", "SAL", "ÇAR", "PER", "CUM", "CMT", "PAZ")

    private val baseCache = HashMap<String, Bitmap>()
    private val fontCache = HashMap<String, Typeface>()

    fun dayName(date: LocalDate): String = DAYS[date.dayOfWeek.value - 1]

    private fun base(ctx: Context, style: IconStyle): Bitmap =
        baseCache.getOrPut(style.asset) {
            ctx.assets.open(style.asset).use { BitmapFactory.decodeStream(it) }
        }

    private fun font(ctx: Context, spec: String): Typeface =
        fontCache.getOrPut(spec) {
            if (spec.startsWith("asset:")) {
                try {
                    Typeface.createFromAsset(ctx.assets, spec.removePrefix("asset:"))
                } catch (e: Exception) {
                    Typeface.DEFAULT_BOLD
                }
            } else {
                Typeface.create(spec, Typeface.NORMAL)
            }
        }

    /**
     * @param size   çıktı bitmap kenarı (px)
     * @param cellDp widget'ın ekranda kapladığı yaklaşık dp (köşe yuvarlaklığı hesabı için)
     */
    fun render(
        ctx: Context,
        style: IconStyle,
        size: Int,
        cellDp: Int,
        date: LocalDate = LocalDate.now()
    ): Bitmap {
        val base = base(ctx, style)
        val out = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val c = Canvas(out)

        val scale = size * 0.98f / max(base.width, base.height)
        val w = base.width * scale
        val h = base.height * scale
        val left = (size - w) / 2f
        val top = (size - h) / 2f
        val dst = RectF(left, top, left + w, top + h)
        c.drawBitmap(base, null, dst, Paint(Paint.FILTER_BITMAP_FLAG or Paint.ANTI_ALIAS_FLAG))

        fun region(r: RectF) = RectF(
            dst.left + r.left * dst.width(),
            dst.top + r.top * dst.height(),
            dst.left + r.right * dst.width(),
            dst.top + r.bottom * dst.height()
        )

        // Gün kısaltması: en geniş kısaltmaya göre sabit boyut
        drawFitted(
            c, dayName(date), DAYS.toList(), "H", region(style.head),
            style.headColor, font(ctx, style.headFont), style.headStroke, style.headShadow, size
        )
        // Ayın günü: "00" genişliğine göre sabit boyut
        drawFitted(
            c, date.dayOfMonth.toString(), listOf("00"), "0", region(style.num),
            style.numColor, font(ctx, style.numFont), style.numStroke, false, size
        )

        applySystemShape(ctx, out, c, dst, style, cellDp)
        return out
    }

    private fun drawFitted(
        c: Canvas,
        text: String,
        widthRefs: List<String>,
        heightRef: String,
        region: RectF,
        color: Int,
        tf: Typeface,
        stroke: Float,
        shadow: Boolean,
        canvasSize: Int
    ) {
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        p.typeface = tf
        p.color = color
        p.textSize = 100f
        if (stroke > 0f) {
            p.style = Paint.Style.FILL_AND_STROKE
            p.strokeJoin = Paint.Join.ROUND
            p.strokeWidth = 100f * stroke
        }
        val maxW = widthRefs.maxOf { p.measureText(it) }
        val hb = Rect()
        p.getTextBounds(heightRef, 0, heightRef.length, hb)
        val fit = min(region.width() / maxW, region.height() / hb.height().toFloat())
        val textSize = 100f * fit
        p.textSize = textSize
        if (stroke > 0f) p.strokeWidth = textSize * stroke
        if (shadow) p.setShadowLayer(canvasSize * 0.008f, 0f, canvasSize * 0.006f, 0x40000000)

        p.getTextBounds(heightRef, 0, heightRef.length, hb)
        val tw = p.measureText(text)
        val x = region.centerX() - tw / 2f
        val y = region.centerY() - (hb.top + hb.bottom) / 2f
        c.drawText(text, x, y, p)
    }

    /**
     * Android 12+ sistem widget köşe yuvarlaklığını okur; telefonun köşeleri
     * simgenin kendi köşesinden daha yuvarlaksa gövdenin köşelerini ona uydurur.
     */
    private fun applySystemShape(
        ctx: Context, out: Bitmap, c: Canvas, dst: RectF, style: IconStyle, cellDp: Int
    ) {
        if (Build.VERSION.SDK_INT < 31) return
        val res = ctx.resources
        val id = res.getIdentifier("system_app_widget_background_radius", "dimen", "android")
        if (id == 0) return
        val radiusPx = res.getDimension(id)
        if (radiusPx <= 0f) return
        val refPx = cellDp * res.displayMetrics.density
        var r = radiusPx / refPx * dst.width()
        r = min(r, dst.width() * 0.30f)

        val mask = Bitmap.createBitmap(out.width, out.height, Bitmap.Config.ARGB_8888)
        val mc = Canvas(mask)
        val mp = Paint(Paint.ANTI_ALIAS_FLAG)
        mp.color = Color.BLACK
        val bodyTop = dst.top + style.bodyTop * dst.height()
        if (bodyTop > 0f) mc.drawRect(0f, 0f, out.width.toFloat(), bodyTop + 1f, mp)
        mc.drawRoundRect(RectF(dst.left, bodyTop, dst.right, dst.bottom), r, r, mp)

        val cp = Paint()
        cp.xfermode = PorterDuffXfermode(PorterDuff.Mode.DST_IN)
        c.drawBitmap(mask, 0f, 0f, cp)
        mask.recycle()
    }
}
