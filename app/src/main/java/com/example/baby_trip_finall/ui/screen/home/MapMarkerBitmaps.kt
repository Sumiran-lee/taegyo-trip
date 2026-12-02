package com.example.baby_trip_finall.ui.screen.home

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.DrawableCompat
import androidx.core.graphics.toColorInt
import com.example.baby_trip_finall.R

/** 카테고리별로 색깔+아이콘이 다른 원형 마커를 직접 그려서 만든다 */
object MapMarkerBitmaps {
    private val cache = mutableMapOf<Pair<String, String>, Bitmap>()

    // 선택된 마커 테두리 색 — 카테고리 색과 상관없이 항상 이 색이라 "지금 이게 선택됨"이 헷갈리지 않는다
    private const val SELECTED_RING_COLOR = "#FF3B30"

    private val EMOJI_TO_ICON: Map<String, Int> = mapOf(
        "🏥" to R.drawable.ic_hospital,
        "🚻" to R.drawable.ic_restroom,
        "❤️" to R.drawable.ic_fill_heart,
        "🖼️" to R.drawable.ic_exhibition,
        "🛒" to R.drawable.ic_mart,
        "🏪" to R.drawable.ic_convenience,
        "🍎" to R.drawable.ic_produce,
        "🏬" to R.drawable.ic_mart,
        "💊" to R.drawable.ic_pharmacy,
        "🎭" to R.drawable.ic_culture,
        "🧳" to R.drawable.ic_attraction,
        "🍽️" to R.drawable.ic_restaurant,
        "☕" to R.drawable.coffee,
        "🛏️" to R.drawable.ic_lodging,
        "🛍️" to R.drawable.ic_shopping,
        "📍" to R.drawable.ic_map_pin
    )

    fun get(context: Context, colorHex: String, emoji: String, selected: Boolean = false): Bitmap =
        cache.getOrPut(colorHex to (if (selected) "$emoji|selected" else emoji)) { draw(context, colorHex, emoji, selected) }

    private const val BASE_SIZE_PX = 72
    private const val SELECTED_SIZE_PX = 92

    /** 줌 아웃해서 여러 장소가 겹칠 때 보여줄 "여러개의 장소" 개수 배지(원 + 흰 숫자) */
    fun getCluster(count: Int, selected: Boolean = false, colorHex: String = "#3A9E6F"): Bitmap {
        val label = if (count > 99) "99+" else count.toString()
        return cache.getOrPut(colorHex to "__cluster__${label}${if (selected) "|selected" else ""}") { drawCluster(label, selected, colorHex) }
    }

    private fun drawCluster(label: String, selected: Boolean, colorHex: String): Bitmap {
        val sizePx = if (selected) 96 else 76
        val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val center = sizePx / 2f

        val circlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = colorHex.toColorInt() }
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (selected) SELECTED_RING_COLOR.toColorInt() else Color.WHITE
            style = Paint.Style.STROKE
            strokeWidth = if (selected) 9f else 6f
        }
        val radius = if (selected) center - 8f else center - 4f
        canvas.drawCircle(center, center, radius, circlePaint)
        canvas.drawCircle(center, center, radius, borderPaint)

        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textAlign = Paint.Align.CENTER
            textSize = sizePx * 0.4f
            typeface = Typeface.DEFAULT_BOLD
        }
        val textY = center - (textPaint.descent() + textPaint.ascent()) / 2f
        canvas.drawText(label, center, textY, textPaint)

        return bitmap
    }

    fun getLocationDot(colorHex: String = "#4285F4", pulse: Boolean = false): Bitmap =
        cache.getOrPut(colorHex to (if (pulse) "__dot_pulse__" else "__dot__")) { drawDot(colorHex, pulse) }

    private fun drawDot(colorHex: String, pulse: Boolean): Bitmap {
        val sizePx = 72
        val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val center = sizePx / 2f

        val haloRadius = if (pulse) center - 2f else center - 16f
        val haloPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = colorHex.toColorInt()
            alpha = if (pulse) 90 else 45
        }
        canvas.drawCircle(center, center, haloRadius, haloPaint)

        val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = colorHex.toColorInt() }
        val dotRadius = center - 24f
        canvas.drawCircle(center, center, dotRadius, dotPaint)

        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            style = Paint.Style.STROKE
            strokeWidth = 6f
        }
        canvas.drawCircle(center, center, dotRadius, borderPaint)

        return bitmap
    }

    private fun draw(context: Context, colorHex: String, emoji: String, selected: Boolean = false): Bitmap {
        val sizePx = if (selected) SELECTED_SIZE_PX else BASE_SIZE_PX
        val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val center = sizePx / 2f

        val circleRadius = if (selected) center - 12f else center - 4f
        val circlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = colorHex.toColorInt() }
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (selected) SELECTED_RING_COLOR.toColorInt() else Color.WHITE
            style = Paint.Style.STROKE
            strokeWidth = if (selected) 9f else 6f
        }
        canvas.drawCircle(center, center, circleRadius, circlePaint)
        canvas.drawCircle(center, center, circleRadius, borderPaint)

        val iconRes = EMOJI_TO_ICON[emoji]
        if (iconRes != null) {
            val iconSize = (circleRadius * 1.15f).toInt().coerceAtLeast(1)
            val drawable = ContextCompat.getDrawable(context, iconRes)?.mutate()
            if (drawable != null) {
                DrawableCompat.setTint(drawable, Color.WHITE)
                val half = iconSize / 2
                drawable.setBounds(
                    (center - half).toInt(),
                    (center - half).toInt(),
                    (center + half).toInt(),
                    (center + half).toInt()
                )
                drawable.draw(canvas)
                return bitmap
            }
        }

        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = Paint.Align.CENTER
            textSize = circleRadius * 1.05f
            typeface = Typeface.DEFAULT
        }
        val textY = center - (textPaint.descent() + textPaint.ascent()) / 2f
        canvas.drawText(emoji, center, textY, textPaint)

        return bitmap
    }

    fun getTranslucentCircle(radiusPx: Int, colorHex: String = "#FF3B30", alpha: Int = 70): Bitmap =
        cache.getOrPut(colorHex to "__circle__${radiusPx}_$alpha") { drawTranslucentCircle(radiusPx, colorHex, alpha) }

    private fun drawTranslucentCircle(radiusPx: Int, colorHex: String, alpha: Int): Bitmap {
        val r = radiusPx.coerceAtLeast(4)
        val sizePx = r * 2
        val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val center = sizePx / 2f

        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = colorHex.toColorInt()
            this.alpha = alpha
        }
        canvas.drawCircle(center, center, center, fillPaint)

        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = colorHex.toColorInt()
            style = Paint.Style.STROKE
            strokeWidth = 4f
            this.alpha = (alpha * 2).coerceAtMost(255)
        }
        canvas.drawCircle(center, center, center - 2f, borderPaint)

        return bitmap
    }

    /** 자전거 사고 다발 구역을 확대해서 가까이 봤을 때 보여줄 마커 */
    fun getPulsingWarningZone(radiusPx: Int, iconSizePx: Int, pulse: Boolean, selected: Boolean = false, colorHex: String = "#FF3B30", emoji: String = "⚠️"): Bitmap =
        cache.getOrPut(colorHex to "__warnzone__${radiusPx}_${iconSizePx}_${pulse}_$selected") { drawPulsingWarningZone(radiusPx, iconSizePx, pulse, selected, colorHex, emoji) }

    private fun drawPulsingWarningZone(radiusPx: Int, iconSizePx: Int, pulse: Boolean, selected: Boolean, colorHex: String, emoji: String): Bitmap {
        val r = radiusPx.coerceAtLeast(28)
        val sizePx = r * 2
        val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val center = sizePx / 2f

        val outerRadius = if (pulse) center else center * 0.85f
        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = colorHex.toColorInt()
            alpha = if (pulse) 100 else 65
        }
        canvas.drawCircle(center, center, outerRadius, fillPaint)

        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (selected) SELECTED_RING_COLOR.toColorInt() else Color.WHITE
            style = Paint.Style.STROKE
            strokeWidth = if (selected) 7f else 4f
        }
        canvas.drawCircle(center, center, outerRadius - strokeInset(selected), borderPaint)

        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = Paint.Align.CENTER
            textSize = iconSizePx.toFloat()
            typeface = Typeface.DEFAULT
        }
        val textY = center - (textPaint.descent() + textPaint.ascent()) / 2f
        canvas.drawText(emoji, center, textY, textPaint)

        return bitmap
    }

    private fun strokeInset(selected: Boolean) = if (selected) 3.5f else 2f
}
