package com.imaboli.widgeon.render

import java.util.Calendar
import java.util.GregorianCalendar
import kotlin.math.ceil
import kotlin.math.min

private fun battery(id: String, title: String, draw: Scene.() -> Unit) = Design("battery_$id", title, Topic.BATTERY, draw)

private fun countdown(id: String, title: String, draw: Scene.() -> Unit) = Design("count_$id", title, Topic.COUNTDOWN, draw)

private val Scene.level get() = data.battery / 100f
private val Scene.levelColor get() = if (data.battery <= 20 && !data.charging) 0xFFE5484D.toInt() else accent
private val Scene.batteryLabel get() = if (data.charging) "Charging" else "Battery"
private val Scene.percent get() = num(data.battery) + "%"

val batteryDesigns: List<Design> = listOf(
    battery("ring", "Ring") {
        val r = u * 0.43f
        circle(cx, cy, r, stroke(alpha(ink, 0.13f), u * 0.08f))
        arc(cx, cy, r, -90f, 360f * level, stroke(levelColor, u * 0.08f))
        text(percent, cx, cy - r * 0.08f, r * 0.56f, ink, r * 1.3f)
        text(batteryLabel, cx, cy + r * 0.44f, r * 0.2f, soft, r * 1.2f)
    },
    battery("cell", "Classic cell") {
        val bw = w * 0.7f
        val bh = min(h * 0.4f, bw * 0.52f)
        val left = cx - bw / 2
        box(left, cy - bh / 2, left + bw, cy + bh / 2, bh * 0.24f, stroke(ink, bh * 0.07f))
        box(left + bw + bh * 0.08f, cy - bh * 0.18f, left + bw + bh * 0.2f, cy + bh * 0.18f, bh * 0.05f, fill(ink))
        val pad = bh * 0.14f
        box(left + pad, cy - bh / 2 + pad, left + pad + (bw - pad * 2) * level, cy + bh / 2 - pad, bh * 0.12f, fill(levelColor))
        text("$batteryLabel $percent", cx, cy + bh / 2 + h * 0.14f, u * 0.12f, ink)
    },
    battery("big", "Big number") {
        canvas.drawRect(0f, h * (1f - level), w, h, fill(alpha(levelColor, 0.35f)))
        text(percent, cx, h * 0.46f, u * 0.4f, ink, maxHeight = h * 0.4f)
        text(batteryLabel, cx, h * 0.78f, u * 0.11f, soft)
    },
    battery("steps", "Steps") {
        val count = 10
        val step = w * 0.86f / count
        for (i in 0 until count) {
            val x = w * 0.07f + i * step
            val top = h * (0.62f - i * 0.04f)
            box(x + step * 0.14f, top, x + step * 0.86f, h * 0.84f, step * 0.3f, fill(if (i < ceil(level * count).toInt()) levelColor else alpha(ink, 0.13f)))
        }
        text(percent, w * 0.28f, h * 0.24f, u * 0.22f, ink, w * 0.4f)
    },
)

private val Scene.daysLeft: Int
    get() {
        val target = if (style.targetMillis > 0) {
            GregorianCalendar().apply { timeInMillis = style.targetMillis }
        } else {
            // Default target: the next Nowruz (21 March is within a day of the equinox).
            val year = data.now.get(Calendar.YEAR)
            val after = data.now.get(Calendar.MONTH) > 2 ||
                (data.now.get(Calendar.MONTH) == 2 && data.now.get(Calendar.DAY_OF_MONTH) > 21)
            GregorianCalendar(if (after) year + 1 else year, Calendar.MARCH, 21)
        }
        return (epochDay(target) - epochDay(data.now)).coerceAtLeast(0L).toInt()
    }

/** Whole local days since the epoch, so daylight-saving shifts never lose a day. */
private fun epochDay(c: Calendar): Long {
    val local = c.timeInMillis + c.get(Calendar.ZONE_OFFSET) + c.get(Calendar.DST_OFFSET)
    return local.floorDiv(86_400_000L)
}

private val Scene.dayWord get() = if (daysLeft == 1) "day" else "days"

private val Scene.occasion get() = style.text.ifBlank { "until Nowruz" }

val countdownDesigns: List<Design> = listOf(
    countdown("big", "Big countdown") {
        text(num(daysLeft), cx, h * 0.4f, u * 0.48f, accent, maxHeight = h * 0.42f)
        text("$dayWord $occasion", cx, h * 0.77f, u * 0.13f, ink)
    },
    countdown("ring", "Countdown ring") {
        val r = u * 0.43f
        circle(cx, cy, r, stroke(alpha(ink, 0.13f), u * 0.05f))
        arc(cx, cy, r, -90f, 360f * (1f - min(daysLeft, 365) / 365f), stroke(accent, u * 0.05f))
        text(num(daysLeft), cx, cy - r * 0.14f, r * 0.7f, ink, r * 1.3f, r * 0.6f)
        text(occasion, cx, cy + r * 0.44f, r * 0.2f, soft, r * 1.3f)
    },
    countdown("ticket", "Day ticket") {
        box(w * 0.08f, h * 0.1f, w * 0.92f, h * 0.9f, u * 0.08f, stroke(accent, u * 0.018f))
        text(occasion, cx, h * 0.27f, u * 0.11f, ink, w * 0.72f)
        for (i in 0..12) circle(w * (0.14f + i * 0.06f), h * 0.43f, u * 0.008f, fill(soft))
        text("${num(daysLeft)} $dayWord", cx, h * 0.66f, u * 0.24f, accent, w * 0.72f, h * 0.24f)
    },
)
