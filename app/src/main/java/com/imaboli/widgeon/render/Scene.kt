package com.imaboli.widgeon.render

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Typeface
import com.imaboli.widgeon.core.JalaliDate
import com.imaboli.widgeon.core.PersianCalendar
import com.imaboli.widgeon.core.localizeDigits
import com.imaboli.widgeon.market.Asset
import com.imaboli.widgeon.market.Quote
import java.util.Calendar
import java.util.Locale
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/** The live values a design can show. */
data class SceneData(
    val now: Calendar,
    val battery: Int,
    val charging: Boolean,
    val device: DeviceInfo = DeviceInfo(),
    /** Today's tally of a counter widget, or null when there is no placed widget. */
    val count: Int? = null,
    val prices: Map<Asset, Quote> = emptyMap(),
    val pricesUpdated: Long = 0L,
    /** Filled for usage designs only; null without usage access. */
    val usage: UsageDay? = null,
)

/** One drawing pass: the canvas, the user's style and small drawing helpers. */
class Scene(
    val canvas: Canvas,
    val w: Float,
    val h: Float,
    val style: WidgetStyle,
    val palette: Palette,
    val typeface: Typeface,
    val data: SceneData,
) {
    val cx = w / 2f
    val cy = h / 2f

    /** Shorter side; sizes are expressed as fractions of it. */
    val u = min(w, h)
    val wide = w > h * 1.5f

    val ink get() = palette.ink
    val accent get() = palette.accent
    val soft get() = palette.soft

    val hour24 get() = data.now.get(Calendar.HOUR_OF_DAY)
    val minute get() = data.now.get(Calendar.MINUTE)
    val hourShown get() = if (style.use24h) hour24 else (hour24 % 12).let { if (it == 0) 12 else it }
    val hh get() = num(String.format(Locale.US, "%02d", hourShown))
    val mm get() = num(String.format(Locale.US, "%02d", minute))
    val time get() = "$hh:$mm"

    val jalaliDate: JalaliDate get() = PersianCalendar.from(data.now)
    val dayOfMonth: Int get() = if (style.jalali) jalaliDate.day else data.now.get(Calendar.DAY_OF_MONTH)
    val year: Int get() = if (style.jalali) jalaliDate.year else data.now.get(Calendar.YEAR)
    val monthName: String
        get() = if (style.jalali) {
            PersianCalendar.monthNames[jalaliDate.month - 1]
        } else {
            PersianCalendar.gregorianMonthName(data.now.get(Calendar.MONTH))
        }
    val weekday: String get() = PersianCalendar.weekdayNames[data.now.get(Calendar.DAY_OF_WEEK) - 1]
    val dateLine: String get() = "$weekday ${num(dayOfMonth)} $monthName"

    fun num(value: Any): String = value.toString().localizeDigits(style.persianDigits)

    fun fill(color: Int) = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        this.color = color
        this.style = Paint.Style.FILL
    }

    fun stroke(color: Int, width: Float) = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        this.color = color
        this.style = Paint.Style.STROKE
        strokeWidth = width
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }

    fun textPaint(size: Float, color: Int) = Paint(Paint.ANTI_ALIAS_FLAG or Paint.SUBPIXEL_TEXT_FLAG).apply {
        this.typeface = this@Scene.typeface
        textSize = size
        this.color = color
        textAlign = Paint.Align.CENTER
        if (this@Scene.style.textShadow) setShadowLayer(size * 0.14f, 0f, size * 0.07f, 0x99000000.toInt())
    }

    /**
     * Draws text visually centred on (x, y), shrinking it until it fits [maxWidth] x [maxHeight].
     * [tweak] lets a design add shadows, outlines or shaders.
     */
    fun text(
        value: String,
        x: Float,
        y: Float,
        size: Float,
        color: Int = ink,
        maxWidth: Float = w * 0.88f,
        maxHeight: Float = size * 1.4f,
        tweak: Paint.() -> Unit = {},
    ) {
        if (value.isEmpty()) return
        val paint = textPaint(size, color).apply(tweak)
        val bounds = Rect()
        paint.getTextBounds(value, 0, value.length, bounds)
        val width = paint.measureText(value)
        var scale = 1f
        if (width > maxWidth) scale = maxWidth / width
        if (bounds.height() * scale > maxHeight) scale = maxHeight / bounds.height()
        if (scale < 1f) {
            paint.textSize = size * scale
            paint.getTextBounds(value, 0, value.length, bounds)
        }
        canvas.drawText(value, x, y - bounds.exactCenterY(), paint)
    }

    /** Word-wraps [value] into at most [maxLines] centred lines. */
    fun paragraph(value: String, x: Float, y: Float, size: Float, color: Int, maxWidth: Float, maxLines: Int = 4) {
        val paint = textPaint(size, color)
        val lines = mutableListOf<String>()
        value.split('\n').forEach { block ->
            var line = ""
            block.split(' ').forEach { word ->
                val candidate = if (line.isEmpty()) word else "$line $word"
                if (paint.measureText(candidate) > maxWidth && line.isNotEmpty()) {
                    lines += line
                    line = word
                } else {
                    line = candidate
                }
            }
            lines += line
        }
        val shown = lines.take(maxLines)
        val step = size * 1.55f
        val top = y - step * (shown.size - 1) / 2f
        shown.forEachIndexed { i, line -> text(line, x, top + i * step, size, color, maxWidth) }
    }

    fun circle(x: Float, y: Float, r: Float, paint: Paint) = canvas.drawCircle(x, y, r, paint)

    fun box(left: Float, top: Float, right: Float, bottom: Float, radius: Float, paint: Paint) =
        canvas.drawRoundRect(RectF(left, top, right, bottom), radius, radius, paint)

    fun arc(x: Float, y: Float, r: Float, startDeg: Float, sweepDeg: Float, paint: Paint) =
        canvas.drawArc(RectF(x - r, y - r, x + r, y + r), startDeg, sweepDeg, false, paint)

    /** Point on a circle; 0 degrees is 12 o'clock and angles grow clockwise. */
    fun polar(x: Float, y: Float, r: Float, deg: Float): Pair<Float, Float> {
        val rad = Math.toRadians(deg - 90.0)
        return x + r * cos(rad).toFloat() to y + r * sin(rad).toFloat()
    }

    fun ray(x: Float, y: Float, from: Float, to: Float, deg: Float, paint: Paint) {
        val a = polar(x, y, from, deg)
        val b = polar(x, y, to, deg)
        canvas.drawLine(a.first, a.second, b.first, b.second, paint)
    }

    fun polygon(vararg points: Pair<Float, Float>, paint: Paint) {
        val path = Path()
        points.forEachIndexed { i, (px, py) -> if (i == 0) path.moveTo(px, py) else path.lineTo(px, py) }
        path.close()
        canvas.drawPath(path, paint)
    }

    fun alpha(color: Int, fraction: Float): Int = (color and 0x00FFFFFF) or ((fraction * 255).toInt() shl 24)
}
