package com.imaboli.widgeon.render

import java.util.Calendar

private fun progress(id: String, title: String, draw: Scene.() -> Unit) = Design("progress_$id", title, Topic.PROGRESS, draw)

private val Scene.dayDone get() = (hour24 * 60 + minute) / 1440f

/** Weeks start on Saturday with the Persian calendar and on Monday otherwise. */
private val Scene.weekDay: Int
    get() = (data.now.get(Calendar.DAY_OF_WEEK) + if (style.jalali) 0 else 5) % 7

private val Scene.weekDone get() = (weekDay + dayDone) / 7f

private val Scene.monthDone: Float
    get() = (data.now.get(Calendar.DAY_OF_MONTH) - 1 + dayDone) / data.now.getActualMaximum(Calendar.DAY_OF_MONTH)

private val Scene.yearDone: Float
    get() = (data.now.get(Calendar.DAY_OF_YEAR) - 1 + dayDone) / data.now.getActualMaximum(Calendar.DAY_OF_YEAR)

private val Scene.spans get() = listOf("Day" to dayDone, "Week" to weekDone, "Month" to monthDone, "Year" to yearDone)

private fun Scene.percentOf(value: Float) = num((value * 100).toInt()) + "%"

val progressDesigns: List<Design> = listOf(
    progress("bars", "Time bars") {
        spans.forEachIndexed { i, (label, done) ->
            val y = h * (0.17f + i * 0.22f)
            text(label, w * 0.17f, y, u * 0.085f, ink, w * 0.22f)
            box(w * 0.31f, y - h * 0.035f, w * 0.74f, y + h * 0.035f, h * 0.035f, fill(alpha(ink, 0.13f)))
            box(w * 0.31f, y - h * 0.035f, w * (0.31f + 0.43f * done), y + h * 0.035f, h * 0.035f, fill(accent))
            text(percentOf(done), w * 0.86f, y, u * 0.085f, soft, w * 0.2f)
        }
    },
    progress("rings", "Time rings") {
        spans.forEachIndexed { i, (_, done) ->
            val r = u * (0.45f - i * 0.085f)
            circle(cx, cy, r, stroke(alpha(ink, 0.1f), u * 0.055f))
            arc(cx, cy, r, -90f, 360f * done, stroke(if (i % 2 == 0) accent else soft, u * 0.055f))
        }
        text(percentOf(dayDone), cx, cy, u * 0.11f, ink, u * 0.24f)
    },
    progress("day", "Day so far") {
        canvas.drawRect(0f, h * (1f - dayDone), w, h, fill(alpha(accent, 0.28f)))
        text(percentOf(dayDone), cx, h * 0.44f, u * 0.36f, ink, maxHeight = h * 0.36f)
        text("of today is done", cx, h * 0.76f, u * 0.1f, soft)
    },
    progress("week", "Week blocks") {
        text("This week", cx, h * 0.24f, u * 0.13f, ink)
        val cell = w * 0.9f / 7f
        for (i in 0 until 7) {
            val left = w * 0.05f + i * cell + cell * 0.1f
            val right = left + cell * 0.8f
            box(left, h * 0.42f, right, h * 0.66f, cell * 0.25f, fill(alpha(ink, 0.13f)))
            val done = (weekDone * 7f - i).coerceIn(0f, 1f)
            if (done > 0f) box(left, h * 0.42f, left + (right - left) * done, h * 0.66f, cell * 0.25f, fill(accent))
        }
        text(percentOf(weekDone), cx, h * 0.83f, u * 0.12f, soft)
    },
)
