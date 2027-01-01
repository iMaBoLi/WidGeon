package com.imaboli.widgeon.render

import android.graphics.BlurMaskFilter
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Shader
import com.imaboli.widgeon.core.englishTimeInWords
import java.util.Calendar
import kotlin.math.min

private fun clock(id: String, title: String, draw: Scene.() -> Unit) = Design("clock_$id", title, Topic.CLOCK, draw)

private val Scene.hourAngle get() = (hour24 % 12) * 30f + minute * 0.5f
private val Scene.minuteAngle get() = minute * 6f

private fun Scene.hands(r: Float, hourColor: Int = ink, minuteColor: Int = accent) {
    ray(cx, cy, 0f, r * 0.5f, hourAngle, stroke(hourColor, r * 0.09f))
    ray(cx, cy, 0f, r * 0.76f, minuteAngle, stroke(minuteColor, r * 0.055f))
    circle(cx, cy, r * 0.07f, fill(minuteColor))
}

private fun Scene.dialNumbers(labels: List<String>, r: Float) {
    labels.forEachIndexed { i, label ->
        val (x, y) = polar(cx, cy, r * 0.78f, (i + 1) * 30f)
        text(label, x, y, r * 0.17f, ink, r * 0.26f)
    }
}

private val segments = listOf(
    "1111110", "0110000", "1101101", "1111001", "0110011",
    "1011011", "1011111", "1110000", "1111111", "1111011",
)

private val dotDigits = listOf(
    "01110100011001110101110011000101110", "00100011000010000100001000010001110",
    "01110100010000100010001000100011111", "11111000100010000010000011000101110",
    "00010001100101010010111110001000010", "11111100001111000001000011000101110",
    "00110010001000011110100011000101110", "11111000010001000100010000100001000",
    "01110100011000101110100011000101110", "01110100011000101111000010001001100",
)

/** The four time digits as numbers, for designs that draw their own glyphs. */
private val Scene.digitValues
    get() = listOf(hourShown / 10, hourShown % 10, minute / 10, minute % 10)

val clockDesigns: List<Design> = listOf(
    clock("stack", "Stacked") {
        text(hh, cx, h * 0.3f, u * 0.48f, ink, maxHeight = h * 0.36f)
        text(mm, cx, h * 0.7f, u * 0.48f, accent, maxHeight = h * 0.36f)
    },
    clock("line", "One line") {
        text(time, cx, h * 0.43f, h * 0.5f, ink, maxHeight = h * 0.5f)
        text(dateLine, cx, h * 0.8f, u * 0.1f, soft)
    },
    clock("analog", "Simple analog") {
        val r = u * 0.46f
        for (i in 0 until 12) ray(cx, cy, r * 0.86f, r * 0.96f, i * 30f, stroke(if (i % 3 == 0) accent else soft, r * 0.035f))
        hands(r)
    },
    clock("numbers", "Numbered analog") {
        val r = u * 0.48f
        circle(cx, cy, r * 0.96f, stroke(alpha(soft, 0.5f), r * 0.02f))
        dialNumbers((1..12).map { num(it) }, r)
        hands(r * 0.85f)
    },
    clock("roman", "Roman") {
        val r = u * 0.48f
        circle(cx, cy, r * 0.97f, stroke(accent, r * 0.03f))
        circle(cx, cy, r * 0.6f, stroke(alpha(soft, 0.4f), r * 0.012f))
        dialNumbers(listOf("I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX", "X", "XI", "XII"), r)
        hands(r * 0.8f, ink, ink)
    },
    clock("dots", "Dotted") {
        val r = u * 0.45f
        for (i in 0 until 60) {
            val (x, y) = polar(cx, cy, r, i * 6f)
            circle(x, y, if (i % 5 == 0) r * 0.035f else r * 0.015f, fill(if (i <= minute) accent else alpha(soft, 0.35f)))
        }
        text(time, cx, cy, r * 0.5f, ink, r * 1.5f)
    },
    clock("rings", "Rings") {
        val r = u * 0.43f
        circle(cx, cy, r, stroke(alpha(ink, 0.14f), u * 0.06f))
        circle(cx, cy, r * 0.74f, stroke(alpha(ink, 0.14f), u * 0.06f))
        arc(cx, cy, r, -90f, minute * 6f, stroke(accent, u * 0.06f))
        arc(cx, cy, r * 0.74f, -90f, hourAngle, stroke(soft, u * 0.06f))
        text(time, cx, cy, r * 0.38f, ink, r * 1.05f)
    },
    clock("words", "In words") {
        val (hourWord, minuteWord) = englishTimeInWords(hour24, minute)
        text(hourWord, cx, h * 0.38f, u * 0.34f, accent, maxHeight = h * 0.42f)
        text(minuteWord, cx, h * 0.74f, u * 0.14f, ink)
    },
    clock("flip", "Flip") {
        val gap = w * 0.04f
        val cardW = (w * 0.9f - gap) / 2f
        val cardH = min(h * 0.72f, cardW * 1.25f)
        listOf(hh, mm).forEachIndexed { i, value ->
            val left = w * 0.05f + i * (cardW + gap)
            box(left, cy - cardH / 2, left + cardW, cy + cardH / 2, cardW * 0.14f, fill(alpha(ink, 0.12f)))
            text(value, left + cardW / 2, cy, cardH * 0.62f, ink, cardW * 0.8f, cardH * 0.7f)
            canvas.drawLine(left, cy, left + cardW, cy, stroke(palette.start, cardH * 0.018f))
        }
    },
    clock("binary", "Binary") {
        val step = min(w / 5f, h / 5f)
        digitValues.forEachIndexed { column, digit ->
            val x = cx + (column - 1.5f) * step + if (column > 1) step * 0.2f else -step * 0.2f
            for (bit in 0 until 4) {
                val on = digit and (1 shl bit) != 0
                circle(x, cy + (1.5f - bit) * step, step * 0.32f, fill(if (on) accent else alpha(soft, 0.22f)))
            }
        }
    },
    clock("neon", "Neon") {
        val size = u * 0.4f
        text(time, cx, cy, size, accent, maxHeight = h * 0.6f) {
            maskFilter = BlurMaskFilter(size * 0.16f, BlurMaskFilter.Blur.NORMAL)
        }
        text(time, cx, cy, size, ink, maxHeight = h * 0.6f)
    },
    clock("outline", "Outline") {
        text(hh, cx, h * 0.3f, u * 0.5f, ink, maxHeight = h * 0.36f) {
            style = Paint.Style.STROKE
            strokeWidth = textSize * 0.025f
        }
        text(mm, cx, h * 0.7f, u * 0.5f, accent, maxHeight = h * 0.36f)
    },
    clock("split", "Split") {
        canvas.drawRect(0f, cy, w, h, fill(accent))
        text(hh, cx, h * 0.27f, u * 0.4f, accent, maxHeight = h * 0.34f)
        text(mm, cx, h * 0.73f, u * 0.4f, palette.start, maxHeight = h * 0.34f)
    },
    clock("matrix", "Dot matrix") {
        val cell = min(w * 0.92f / 25f, h * 0.7f / 7f)
        var x = cx - cell * 12.5f
        val top = cy - cell * 3.5f
        digitValues.forEachIndexed { index, digit ->
            for (i in 0 until 35) {
                val on = dotDigits[digit][i] == '1'
                circle(x + (i % 5 + 0.5f) * cell, top + (i / 5 + 0.5f) * cell, cell * 0.4f, fill(if (on) ink else alpha(ink, 0.08f)))
            }
            x += cell * 6f
            if (index == 1) {
                circle(x - cell * 0.5f + cell / 2, cy - cell, cell * 0.4f, fill(accent))
                circle(x - cell * 0.5f + cell / 2, cy + cell, cell * 0.4f, fill(accent))
                x += cell
            }
        }
    },
    clock("segment", "Seven segment") {
        val dw = min(w * 0.92f / 4.9f, h * 0.62f / 1.8f)
        val dh = dw * 1.8f
        val t = dw * 0.14f
        var x = cx - dw * 2.4f
        val top = cy - dh / 2
        digitValues.forEachIndexed { index, digit ->
            val l = x + t / 2
            val r = x + dw * 0.84f
            val m = top + dh / 2
            val b = top + dh
            val lines = listOf(
                floatArrayOf(l, top, r, top), floatArrayOf(r, top, r, m), floatArrayOf(r, m, r, b),
                floatArrayOf(l, b, r, b), floatArrayOf(l, m, l, b), floatArrayOf(l, top, l, m), floatArrayOf(l, m, r, m),
            )
            lines.forEachIndexed { i, s ->
                val on = segments[digit][i] == '1'
                canvas.drawLine(s[0], s[1], s[2], s[3], stroke(if (on) accent else alpha(ink, 0.07f), t))
            }
            x += dw * 1.1f
            if (index == 1) {
                circle(x + dw * 0.1f, cy - dh * 0.18f, t * 0.6f, fill(accent))
                circle(x + dw * 0.1f, cy + dh * 0.18f, t * 0.6f, fill(accent))
                x += dw * 0.4f
            }
        }
    },
    clock("sunpath", "Sun path") {
        val r = min(w * 0.42f, h * 0.55f)
        val base = h * 0.68f
        val day = (hour24 * 60 + minute) / 1440f
        arc(cx, base, r, 180f, 180f, stroke(alpha(soft, 0.35f), u * 0.018f))
        arc(cx, base, r, 180f, 180f * day, stroke(accent, u * 0.03f))
        val (sx, sy) = polar(cx, base, r, 270f + 180f * day)
        circle(sx, sy, u * 0.055f, fill(accent))
        text(time, cx, base - r * 0.36f, r * 0.42f, ink, r * 1.4f)
        text(dateLine, cx, h * 0.84f, u * 0.09f, soft)
    },
    clock("bubbles", "Bubbles") {
        val r = min(w * 0.22f, h * 0.22f)
        val values = digitValues
        listOf(-1f to -1f, 1f to -1f, -1f to 1f, 1f to 1f).forEachIndexed { i, (dx, dy) ->
            val x = cx + dx * r * 1.05f
            val y = cy + dy * r * 1.05f
            circle(x, y, r, fill(if (i < 2) accent else alpha(ink, 0.14f)))
            text(num(values[i]), x, y, r * 1.25f, if (i < 2) palette.start else ink, r * 1.4f, r * 1.2f)
        }
    },
    clock("bars", "Bars") {
        val barW = w * 0.2f
        val top = h * 0.1f
        val bottom = h * 0.74f
        listOf(Triple(-1f, (hour24 % 24) / 24f, hh), Triple(1f, minute / 60f, mm)).forEach { (side, part, label) ->
            val x = cx + side * barW * 0.8f
            box(x - barW / 2, top, x + barW / 2, bottom, barW * 0.3f, fill(alpha(ink, 0.12f)))
            box(x - barW / 2, bottom - (bottom - top) * part, x + barW / 2, bottom, barW * 0.3f, fill(if (side < 0) accent else soft))
            text(label, x, h * 0.86f, u * 0.14f, ink, barW * 1.4f)
        }
    },
    clock("giant", "Giant") {
        text(hh, w * 0.38f, h * 0.45f, h * 0.9f, alpha(accent, 0.95f), w * 0.72f, h * 0.8f)
        text(mm, w * 0.76f, h * 0.74f, u * 0.28f, ink, w * 0.38f, h * 0.24f)
    },
    clock("pill", "Capsules") {
        val ph = min(h * 0.46f, w * 0.36f)
        box(w * 0.06f, cy - ph / 2, cx - w * 0.01f, cy + ph / 2, ph / 2, fill(accent))
        box(cx + w * 0.01f, cy - ph / 2, w * 0.94f, cy + ph / 2, ph / 2, stroke(accent, ph * 0.04f))
        text(hh, w * 0.275f, cy, ph * 0.56f, palette.start, w * 0.3f, ph * 0.6f)
        text(mm, w * 0.725f, cy, ph * 0.56f, ink, w * 0.3f, ph * 0.6f)
    },
    clock("radar", "Radar") {
        val r = u * 0.47f
        for (i in 1..3) circle(cx, cy, r * i / 3f, stroke(alpha(accent, 0.28f), u * 0.008f))
        for (i in 0 until 8) ray(cx, cy, 0f, r, i * 45f, stroke(alpha(accent, 0.18f), u * 0.006f))
        for (i in 0..12) ray(cx, cy, 0f, r, minuteAngle - i * 3f, stroke(alpha(accent, 0.5f - i * 0.038f), u * 0.02f))
        val (hx, hy) = polar(cx, cy, r * 0.6f, hourAngle)
        circle(hx, hy, u * 0.04f, fill(ink))
        text(time, cx, cy + r * 0.45f, r * 0.24f, ink, r)
    },
    clock("orbit", "Orbit") {
        val r = u * 0.43f
        circle(cx, cy, r, stroke(alpha(soft, 0.3f), u * 0.01f))
        circle(cx, cy, r * 0.64f, stroke(alpha(soft, 0.3f), u * 0.01f))
        val (mx, my) = polar(cx, cy, r, minuteAngle)
        val (hx, hy) = polar(cx, cy, r * 0.64f, hourAngle)
        circle(mx, my, u * 0.06f, fill(accent))
        circle(hx, hy, u * 0.08f, fill(ink))
        circle(cx, cy, u * 0.13f, fill(alpha(accent, 0.22f)))
        text(hh, cx, cy, u * 0.14f, ink, u * 0.2f)
    },
    clock("echo", "Echo") {
        for (i in 4 downTo 1) {
            text(time, cx, cy - i * u * 0.065f, u * 0.38f, alpha(accent, 0.62f - i * 0.12f), maxHeight = h * 0.4f)
        }
        text(time, cx, cy, u * 0.38f, ink, maxHeight = h * 0.4f)
    },
    clock("gradient", "Gradient") {
        val gradient = LinearGradient(0f, h * 0.2f, w, h * 0.8f, intArrayOf(accent, soft, ink), null, Shader.TileMode.CLAMP)
        text(time, cx, cy, h * 0.6f, ink, w * 0.9f, h * 0.6f) { shader = gradient }
    },
    clock("agenda", "Time and date") {
        if (wide) {
            text(time, w * 0.31f, cy, h * 0.46f, ink, w * 0.52f)
            canvas.drawLine(w * 0.62f, h * 0.24f, w * 0.62f, h * 0.76f, stroke(accent, h * 0.025f))
            text(weekday, w * 0.81f, h * 0.38f, h * 0.17f, accent, w * 0.3f)
            text("${num(dayOfMonth)} $monthName", w * 0.81f, h * 0.64f, h * 0.14f, soft, w * 0.3f)
        } else {
            text(weekday, cx, h * 0.2f, u * 0.12f, accent)
            text(time, cx, cy, u * 0.34f, ink, maxHeight = h * 0.36f)
            text("${num(dayOfMonth)} $monthName ${num(year)}", cx, h * 0.8f, u * 0.09f, soft)
        }
    },
    clock("seconds", "Tick tock") {
        val count = 30
        for (i in 0 until count) {
            val x = w * 0.07f + i * (w * 0.86f / (count - 1))
            val active = i <= minute / 2
            canvas.drawLine(x, h * 0.74f, x, h * (if (i % 5 == 0) 0.86f else 0.81f), stroke(if (active) accent else alpha(soft, 0.35f), w * 0.009f))
        }
        text(time, cx, h * 0.42f, h * 0.44f, ink, maxHeight = h * 0.44f)
    },
    clock("noon", "Day and night") {
        val isDay = data.now.get(Calendar.HOUR_OF_DAY) in 6..17
        val r = u * 0.15f
        circle(cx, h * 0.24f, r, fill(accent))
        if (!isDay) circle(cx + r * 0.55f, h * 0.24f - r * 0.35f, r * 0.85f, fill(palette.start))
        text(time, cx, h * 0.57f, u * 0.32f, ink, maxHeight = h * 0.3f)
        val greeting = when (hour24) {
            in 5..11 -> "Good morning"
            in 12..16 -> "Good afternoon"
            in 17..19 -> "Good evening"
            else -> "Good night"
        }
        text(greeting, cx, h * 0.83f, u * 0.11f, soft)
    },
)
