package com.imaboli.widgeon.render

import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlin.math.min

private fun world(id: String, title: String, draw: Scene.() -> Unit) = Design("world_$id", title, Topic.WORLD, draw)

private class City(val name: String, val zone: String)

private val cities = listOf(
    City("Tehran", "Asia/Tehran"),
    City("London", "Europe/London"),
    City("New York", "America/New_York"),
    City("Tokyo", "Asia/Tokyo"),
)

private fun Scene.there(city: City): Calendar =
    Calendar.getInstance(TimeZone.getTimeZone(city.zone)).apply { timeInMillis = data.now.timeInMillis }

private fun Scene.clockText(c: Calendar): String {
    val hour = c.get(Calendar.HOUR_OF_DAY)
    val shown = if (style.use24h) hour else (hour % 12).let { if (it == 0) 12 else it }
    return num(String.format(Locale.US, "%02d:%02d", shown, c.get(Calendar.MINUTE)))
}

private fun isDay(c: Calendar) = c.get(Calendar.HOUR_OF_DAY) in 6..17

val worldDesigns: List<Design> = listOf(
    world("grid", "Four cities") {
        cities.forEachIndexed { i, city ->
            val x = w * (0.27f + (i % 2) * 0.46f)
            val y = h * (0.27f + (i / 2) * 0.46f)
            box(x - w * 0.21f, y - h * 0.19f, x + w * 0.21f, y + h * 0.19f, u * 0.08f, fill(alpha(ink, 0.09f)))
            text(clockText(there(city)), x, y - h * 0.04f, u * 0.16f, if (i == 0) accent else ink, w * 0.36f)
            text(city.name, x, y + h * 0.11f, u * 0.075f, soft, w * 0.36f)
        }
    },
    world("list", "City list") {
        cities.forEachIndexed { i, city ->
            val y = h * (0.17f + i * 0.22f)
            val c = there(city)
            circle(w * 0.1f, y, u * 0.025f, fill(if (isDay(c)) accent else alpha(soft, 0.45f)))
            text(city.name, w * 0.36f, y, u * 0.1f, ink, w * 0.4f, h * 0.13f)
            text(clockText(c), w * 0.77f, y, u * 0.12f, accent, w * 0.34f, h * 0.14f)
        }
    },
    world("dials", "Four dials") {
        val columns = if (wide) 4 else 2
        val rows = 4 / columns
        val cellW = w / columns
        val cellH = h / rows
        cities.forEachIndexed { i, city ->
            val x = cellW * (i % columns + 0.5f)
            val y = cellH * (i / columns + 0.42f)
            val r = min(cellW, cellH) * 0.3f
            val c = there(city)
            circle(x, y, r, fill(alpha(ink, if (isDay(c)) 0.18f else 0.06f)))
            circle(x, y, r, stroke(soft, r * 0.06f))
            ray(x, y, 0f, r * 0.5f, (c.get(Calendar.HOUR_OF_DAY) % 12) * 30f + c.get(Calendar.MINUTE) * 0.5f, stroke(ink, r * 0.12f))
            ray(x, y, 0f, r * 0.78f, c.get(Calendar.MINUTE) * 6f, stroke(accent, r * 0.08f))
            text(city.name, x, y + r + cellH * 0.13f, r * 0.34f, ink, cellW * 0.86f)
        }
    },
    world("home", "Tehran") {
        val c = there(cities.first())
        text("Tehran", cx, h * 0.2f, u * 0.13f, soft)
        text(clockText(c), cx, h * 0.52f, u * 0.36f, ink, w * 0.88f, h * 0.34f)
        text(if (isDay(c)) "Daytime there" else "Night there", cx, h * 0.82f, u * 0.1f, accent)
    },
)
