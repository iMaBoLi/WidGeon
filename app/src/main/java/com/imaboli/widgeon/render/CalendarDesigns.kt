package com.imaboli.widgeon.render

import com.imaboli.widgeon.core.PersianCalendar
import java.util.Calendar
import kotlin.math.min

private fun cal(id: String, title: String, draw: Scene.() -> Unit) = Design("cal_$id", title, Topic.CALENDAR, draw)

private val Scene.monthDays: Int
    get() = if (style.jalali) {
        PersianCalendar.monthLength(jalaliDate, data.now)
    } else {
        data.now.getActualMaximum(Calendar.DAY_OF_MONTH)
    }

private val Scene.yearProgress: Float
    get() {
        val day = if (style.jalali) {
            val j = jalaliDate
            if (j.month <= 7) (j.month - 1) * 31 + j.day else 186 + (j.month - 7) * 30 + j.day
        } else {
            data.now.get(Calendar.DAY_OF_YEAR)
        }
        return (day / 365f).coerceAtMost(1f)
    }

val calendarDesigns: List<Design> = listOf(
    cal("page", "برگه تقویم") {
        canvas.drawRect(0f, 0f, w, h * 0.27f, fill(accent))
        text(monthName, cx, h * 0.14f, u * 0.13f, palette.start)
        text(num(dayOfMonth), cx, h * 0.55f, u * 0.44f, ink, maxHeight = h * 0.36f)
        text(weekday, cx, h * 0.85f, u * 0.11f, soft)
    },
    cal("month", "ماه کامل") {
        // Column 0 is the first day of the week: Saturday (Jalali) or Sunday (Gregorian).
        val first = data.now.clone() as Calendar
        first.add(Calendar.DAY_OF_MONTH, 1 - dayOfMonth)
        val dow = first.get(Calendar.DAY_OF_WEEK)
        val offset = if (style.jalali) dow % 7 else dow - 1
        val cellW = w * 0.92f / 7f
        val rows = (offset + monthDays + 6) / 7
        val cellH = h * 0.74f / rows
        text("$monthName ${num(year)}", cx, h * 0.11f, u * 0.09f, accent)
        for (day in 1..monthDays) {
            val slot = offset + day - 1
            val column = slot % 7
            // Persian calendars read right to left.
            val visual = if (style.jalali) 6 - column else column
            val x = w * 0.04f + (visual + 0.5f) * cellW
            val y = h * 0.22f + (slot / 7 + 0.5f) * cellH
            val today = day == dayOfMonth
            if (today) circle(x, y, min(cellW, cellH) * 0.48f, fill(accent))
            val holiday = column == if (style.jalali) 6 else 0
            val color = if (today) palette.start else if (holiday) accent else ink
            text(num(day), x, y, min(cellW, cellH) * 0.52f, color, cellW * 0.8f)
        }
    },
    cal("big", "روز بزرگ") {
        text(num(dayOfMonth), cx, h * 0.46f, h * 0.9f, alpha(accent, 0.28f), maxHeight = h * 0.86f)
        text(weekday, cx, h * 0.4f, u * 0.24f, ink)
        text("$monthName ${num(year)}", cx, h * 0.68f, u * 0.11f, soft)
    },
    cal("week", "هفته") {
        val dow = data.now.get(Calendar.DAY_OF_WEEK)
        val today = if (style.jalali) dow % 7 else dow - 1
        val cell = w * 0.94f / 7f
        val letters = if (style.jalali) listOf("ش", "ی", "د", "س", "چ", "پ", "ج") else listOf("S", "M", "T", "W", "T", "F", "S")
        text(dateLine, cx, h * 0.24f, u * 0.14f, ink)
        for (i in 0 until 7) {
            val visual = if (style.jalali) 6 - i else i
            val x = w * 0.03f + (visual + 0.5f) * cell
            box(x - cell * 0.42f, h * 0.46f, x + cell * 0.42f, h * 0.84f, cell * 0.4f, fill(if (i == today) accent else alpha(ink, 0.1f)))
            text(letters[i], x, h * 0.65f, min(cell * 0.5f, h * 0.18f), if (i == today) palette.start else ink, cell * 0.7f)
        }
    },
    cal("year", "پیشرفت سال") {
        val percent = (yearProgress * 100).toInt()
        text("${num(percent)}٪ از سال ${num(year)} گذشت", cx, h * 0.18f, u * 0.1f, ink)
        val columns = 13
        val rows = 4
        val cell = min(w * 0.9f / columns, h * 0.6f / rows)
        val done = (yearProgress * columns * rows).toInt()
        for (i in 0 until columns * rows) {
            val column = columns - 1 - i % columns
            val x = cx + (column - (columns - 1) / 2f) * cell
            val y = h * 0.6f + (i / columns - (rows - 1) / 2f) * cell
            circle(x, y, cell * 0.34f, fill(if (i < done) accent else alpha(soft, 0.25f)))
        }
    },
    cal("ring", "حلقه ماه") {
        val r = u * 0.44f
        circle(cx, cy, r, stroke(alpha(ink, 0.13f), u * 0.055f))
        arc(cx, cy, r, -90f, 360f * dayOfMonth / monthDays, stroke(accent, u * 0.055f))
        text(num(dayOfMonth), cx, cy - r * 0.12f, r * 0.8f, ink, r * 1.2f, r * 0.7f)
        text(monthName, cx, cy + r * 0.48f, r * 0.24f, soft, r * 1.2f)
    },
)
