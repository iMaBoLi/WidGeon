package com.imaboli.widgeon.render

import com.imaboli.widgeon.core.Moon
import com.imaboli.widgeon.core.PersianCalendar
import java.util.Calendar
import java.util.GregorianCalendar
import kotlin.math.min

/** Further designs for the original topics. */
val extraDesigns: List<Design> = listOf(
    Design("clock_split", "Big hour", Topic.CLOCK) {
        text(hh, cx, h * 0.4f, u * 0.55f, ink, w * 0.9f, h * 0.52f)
        box(cx - u * 0.26f, h * 0.7f, cx + u * 0.26f, h * 0.9f, h * 0.1f, fill(accent))
        text(mm, cx, h * 0.8f, u * 0.15f, palette.start, u * 0.4f, h * 0.13f)
    },
    Design("clock_daybar", "Time and day bar", Topic.CLOCK) {
        text(time, cx, h * 0.4f, u * 0.4f, ink, w * 0.9f, h * 0.4f)
        text(dateLine, cx, h * 0.68f, u * 0.095f, soft)
        val done = (hour24 * 60 + minute) / 1440f
        box(w * 0.1f, h * 0.81f, w * 0.9f, h * 0.87f, h * 0.03f, fill(alpha(ink, 0.15f)))
        box(w * 0.1f, h * 0.81f, w * (0.1f + 0.8f * done), h * 0.87f, h * 0.03f, fill(accent))
    },
    Design("cal_strip", "Week strip", Topic.CALENDAR) {
        text("$monthName ${num(year)}", cx, h * 0.24f, u * 0.13f, ink)
        val today = data.now.get(Calendar.DAY_OF_WEEK)
        // Saturday starts the Persian week, Sunday the other one.
        val column = if (style.jalali) today % 7 else today - 1
        val cell = w * 0.94f / 7f
        for (i in 0 until 7) {
            val day = data.now.clone() as Calendar
            day.add(Calendar.DAY_OF_MONTH, i - column)
            val number = if (style.jalali) PersianCalendar.from(day).day else day.get(Calendar.DAY_OF_MONTH)
            val x = w * 0.03f + cell * (i + 0.5f)
            if (i == column) box(x - cell * 0.46f, h * 0.42f, x + cell * 0.46f, h * 0.86f, cell * 0.4f, fill(accent))
            val color = if (i == column) palette.start else ink
            text(PersianCalendar.weekdayNames[day.get(Calendar.DAY_OF_WEEK) - 1].take(2), x, h * 0.54f, u * 0.08f, color, cell * 0.8f)
            text(num(number), x, h * 0.72f, u * 0.12f, color, cell * 0.8f)
        }
    },
    Design("cal_dual", "Two calendars", Topic.CALENDAR) {
        val jalali = jalaliDate
        text(weekday, cx, h * 0.18f, u * 0.13f, accent)
        text(num(jalali.day) + " " + PersianCalendar.monthNames[jalali.month - 1], cx, h * 0.43f, u * 0.17f, ink, w * 0.86f)
        box(w * 0.3f, h * 0.595f, w * 0.7f, h * 0.61f, h * 0.01f, fill(alpha(ink, 0.25f)))
        val month = PersianCalendar.gregorianMonthName(data.now.get(Calendar.MONTH))
        text(num(data.now.get(Calendar.DAY_OF_MONTH)) + " " + month, cx, h * 0.76f, u * 0.13f, soft, w * 0.86f)
    },
    Design("text_margin", "Margin note", Topic.TEXT) {
        box(w * 0.09f, h * 0.18f, w * 0.12f, h * 0.82f, w * 0.015f, fill(accent))
        paragraph(style.text.ifBlank { "Little by little\nbecomes a lot" }, w * 0.55f, cy, u * 0.12f, ink, w * 0.72f)
    },
    Design("shape_bubbles", "Bubbles", Topic.SHAPE) {
        circle(w * 0.2f, h * 0.24f, u * 0.22f, fill(alpha(accent, 0.5f)))
        circle(w * 0.84f, h * 0.7f, u * 0.3f, fill(alpha(soft, 0.35f)))
        circle(w * 0.7f, h * 0.18f, u * 0.09f, fill(accent))
        circle(w * 0.18f, h * 0.82f, u * 0.12f, fill(alpha(soft, 0.5f)))
        text(style.text.ifBlank { weekday }, cx, cy, u * 0.2f, ink)
    },
    Design("battery_pill", "Standing pill", Topic.BATTERY) {
        val half = u * 0.2f
        val top = h * 0.1f
        val bottom = h * 0.74f
        box(cx - half, top, cx + half, bottom, half, fill(alpha(ink, 0.13f)))
        val level = data.battery / 100f
        canvas.save()
        canvas.clipRect(cx - half, bottom - (bottom - top) * level, cx + half, bottom)
        box(cx - half, top, cx + half, bottom, half, fill(accent))
        canvas.restore()
        text(num(data.battery) + "%" + if (data.charging) " charging" else "", cx, h * 0.87f, u * 0.13f, ink)
    },
    Design("count_weeks", "Weeks and days", Topic.COUNTDOWN) {
        val target = if (style.targetMillis > 0) {
            style.targetMillis
        } else {
            val year = data.now.get(Calendar.YEAR)
            val next = GregorianCalendar(year, Calendar.MARCH, 21)
            if (next.before(data.now)) next.add(Calendar.YEAR, 1)
            next.timeInMillis
        }
        val days = ((target - data.now.timeInMillis + 86_399_999L) / 86_400_000L).coerceAtLeast(0L)
        text(num(days / 7), w * 0.3f, h * 0.4f, u * 0.34f, accent, w * 0.34f, h * 0.36f)
        text("weeks", w * 0.3f, h * 0.67f, u * 0.1f, soft, w * 0.3f)
        text(num(days % 7), w * 0.7f, h * 0.4f, u * 0.34f, ink, w * 0.34f, h * 0.36f)
        text("days", w * 0.7f, h * 0.67f, u * 0.1f, soft, w * 0.3f)
        text(style.text.ifBlank { "until Nowruz" }, cx, h * 0.85f, u * 0.1f, ink)
    },
    Design("moon_plain", "Moonlight", Topic.MOON) {
        val phase = Moon.phase(data.now.timeInMillis)
        val r = u * 0.28f
        circle(cx, h * 0.42f, r * 1.35f, fill(alpha(accent, 0.12f)))
        circle(cx, h * 0.42f, r, fill(alpha(accent, 0.15f + 0.85f * Moon.lit(phase).toFloat())))
        text(num((Moon.lit(phase) * 100 + 0.5f).toInt()) + "% lit tonight", cx, h * 0.84f, u * 0.11f, ink)
    },
    Design("progress_year", "Year gone", Topic.PROGRESS) {
        val day = data.now.get(Calendar.DAY_OF_YEAR)
        val total = data.now.getActualMaximum(Calendar.DAY_OF_YEAR)
        text(num(day * 100 / total) + "%", cx, h * 0.4f, u * 0.4f, ink, w * 0.86f, h * 0.4f)
        text("of ${num(data.now.get(Calendar.YEAR))} is gone", cx, h * 0.68f, u * 0.11f, soft)
        text("${num(total - day)} days left", cx, h * 0.83f, u * 0.1f, accent)
    },
    Design("device_uptime", "Time since restart", Topic.DEVICE) {
        val hours = data.device.uptimeHours
        val r = u * 0.43f
        circle(cx, cy, r, stroke(alpha(ink, 0.13f), u * 0.05f))
        arc(cx, cy, r, -90f, 360f * min(hours % 24, 24) / 24f, stroke(accent, u * 0.05f))
        text(num(hours / 24) + "d " + num(hours % 24) + "h", cx, cy - r * 0.1f, r * 0.42f, ink, r * 1.4f)
        text("since restart", cx, cy + r * 0.38f, r * 0.2f, soft, r * 1.3f)
    },
    Design("greet_day", "Hello and today", Topic.GREETING) {
        val hello = when (hour24) {
            in 5..11 -> "Good morning"
            in 12..16 -> "Good afternoon"
            in 17..20 -> "Good evening"
            else -> "Good night"
        }
        text(num(dayOfMonth), cx, h * 0.37f, u * 0.44f, accent, w * 0.8f, h * 0.38f)
        text("$weekday, $monthName", cx, h * 0.65f, u * 0.1f, soft)
        text("$hello, ${style.text.ifBlank { "friend" }}", cx, h * 0.82f, u * 0.12f, ink)
    },
)
