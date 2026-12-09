package com.takvim1.app

import android.graphics.RectF

/**
 * Bir simge stili. Bölgeler (head/num) simge görselinin içindeki 0..1 arası oransal koordinatlardır.
 * head = gün kısaltması (SAL), num = ayın günü (12).
 */
data class IconStyle(
    val id: Int,
    val asset: String,
    val head: RectF,
    val num: RectF,
    val bodyTop: Float,          // halkaların bittiği, gövdenin başladığı oran
    val headColor: Int,
    val numColor: Int,
    val headFont: String,        // "asset:fonts/x.ttf" veya sistem font adı
    val numFont: String,
    val headStroke: Float,       // yazıyı kalınlaştırma (yazı boyutuna oran)
    val numStroke: Float,
    val headShadow: Boolean
) {
    companion object {
        val ALL: List<IconStyle> = listOf(
            IconStyle(
                id = 1, asset = "stil1.png",
                head = RectF(0.2915f, 0.2076f, 0.7137f, 0.3642f),
                num = RectF(0.2431f, 0.4923f, 0.7595f, 0.8814f),
                bodyTop = 0.10f,
                headColor = 0xFFFFFFFF.toInt(), numColor = 0xFF22262F.toInt(),
                headFont = "asset:fonts/AlfaSlabOne-Regular.ttf",
                numFont = "asset:fonts/AlfaSlabOne-Regular.ttf",
                headStroke = 0f, numStroke = 0f, headShadow = false
            ),
            IconStyle(
                id = 2, asset = "stil2.png",
                head = RectF(0.2742f, 0.0805f, 0.7299f, 0.2436f),
                num = RectF(0.12f, 0.3725f, 0.88f, 0.8679f),
                bodyTop = 0.0f,
                headColor = 0xFFFFFFFF.toInt(), numColor = 0xFF121212.toInt(),
                headFont = "sans-serif-black",
                numFont = "sans-serif-black",
                headStroke = 0f, numStroke = 0f, headShadow = false
            ),
            IconStyle(
                id = 3, asset = "stil3.png",
                head = RectF(0.3290f, 0.2105f, 0.6723f, 0.3392f),
                num = RectF(0.2409f, 0.5029f, 0.7500f, 0.8596f),
                bodyTop = 0.094f,
                headColor = 0xFFFFFFFF.toInt(), numColor = 0xFF3A4252.toInt(),
                headFont = "asset:fonts/VarelaRound-Regular.ttf",
                numFont = "asset:fonts/VarelaRound-Regular.ttf",
                headStroke = 0.05f, numStroke = 0.07f, headShadow = true
            )
        )

        fun byId(id: Int): IconStyle = ALL.firstOrNull { it.id == id } ?: ALL[0]
    }
}
