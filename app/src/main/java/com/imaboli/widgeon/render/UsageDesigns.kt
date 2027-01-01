package com.imaboli.widgeon.render

import kotlin.math.min

/** Shown by previews in the app before usage access is given. */
private val sample = UsageDay(
    261,
    listOf(
        AppTime("Instagram", 94), AppTime("Telegram", 71), AppTime("YouTube", 48),
        AppTime("Browser", 27), AppTime("Camera", 13), AppTime("Maps", 8),
    ),
)

private fun Scene.duration(minutes: Int): String =
    if (minutes >= 60) num(minutes / 60) + "h " + num(minutes % 60) + "m" else num(minutes) + "m"

/** Draws [content] with today's numbers, or asks for access on a placed widget. */
private fun Scene.withUsage(content: Scene.(UsageDay) -> Unit) {
    val usage = data.usage
    when {
        usage == null && data.count != null -> {
            paragraph("Tap to allow\nusage access", cx, cy, u * 0.12f, ink, w * 0.86f)
        }
        usage == null -> {
            content(sample)
            text("Sample", w * 0.86f, h * 0.05f, u * 0.065f, soft, w * 0.24f)
        }
        usage.apps.isEmpty() -> paragraph("No app time\nyet today", cx, cy, u * 0.12f, ink, w * 0.86f)
        else -> content(usage)
    }
}

private fun Scene.icon(app: AppTime, x: Float, y: Float, r: Float) {
    val drawable = app.icon
    if (drawable != null) {
        drawable.setBounds((x - r).toInt(), (y - r).toInt(), (x + r).toInt(), (y + r).toInt())
        drawable.draw(canvas)
    } else {
        circle(x, y, r, fill(alpha(accent, 0.35f)))
        text(app.name.take(1), x, y, r * 1.2f, ink, r * 1.6f)
    }
}

private fun usage(id: String, title: String, draw: Scene.() -> Unit) = Design("usage_$id", title, Topic.USAGE, draw)

val usageDesigns: List<Design> = listOf(
    usage("list", "Hours per app") {
        withUsage { day ->
            val fits = if (h > w * 0.75f && !wide) {
                if (h > 500f) 6 else 4
            } else {
                3
            }
            val rows = day.apps.take(fits)
            val step = h * 0.86f / fits
            val r = min(step * 0.34f, w * 0.07f)
            val longest = rows.first().minutes.coerceAtLeast(1)
            rows.forEachIndexed { i, app ->
                val y = h * 0.08f + step * (i + 0.5f)
                icon(app, w * 0.07f + r, y, r)
                val left = w * 0.1f + r * 2f
                val right = w * 0.93f
                val nameRoom = (right - left) * 0.55f
                val size = min(step * 0.3f, u * 0.09f)
                text(app.name, left + nameRoom / 2, y - step * 0.14f, size, ink, nameRoom, step * 0.38f)
                val timeRoom = (right - left) * 0.4f
                text(duration(app.minutes), right - timeRoom / 2, y - step * 0.14f, size, soft, timeRoom, step * 0.38f)
                val bar = step * 0.09f
                box(left, y + step * 0.16f, right, y + step * 0.16f + bar, bar / 2, fill(alpha(ink, 0.13f)))
                box(left, y + step * 0.16f, left + (right - left) * app.minutes / longest, y + step * 0.16f + bar, bar / 2, fill(accent))
            }
        }
    },
    usage("total", "Screen time") {
        withUsage { day ->
            text("Screen time today", cx, h * 0.2f, u * 0.1f, soft)
            text(duration(day.totalMinutes), cx, h * 0.48f, u * 0.3f, ink, w * 0.9f, h * 0.32f)
            val shown = day.apps.take(if (wide) 5 else 3)
            val r = min(u * 0.09f, w * 0.8f / shown.size / 2.4f)
            shown.forEachIndexed { i, app -> icon(app, cx + (i - (shown.size - 1) / 2f) * r * 2.6f, h * 0.78f, r) }
        }
    },
    usage("top", "Most used app") {
        withUsage { day ->
            val app = day.apps.first()
            icon(app, cx, h * 0.3f, u * 0.18f)
            text(app.name, cx, h * 0.6f, u * 0.12f, ink)
            text(duration(app.minutes), cx, h * 0.8f, u * 0.17f, accent, w * 0.86f, h * 0.2f)
        }
    },
    usage("ring", "Top three share") {
        withUsage { day ->
            val r = u * 0.43f
            circle(cx, cy, r, stroke(alpha(ink, 0.13f), u * 0.09f))
            var start = -90f
            day.apps.take(3).forEachIndexed { i, app ->
                val sweep = 360f * app.minutes / day.totalMinutes.coerceAtLeast(1)
                val color = if (i == 0) accent else if (i == 1) ink else soft
                arc(cx, cy, r, start + 2f, (sweep - 4f).coerceAtLeast(1f), stroke(color, u * 0.09f))
                start += sweep
            }
            text(duration(day.totalMinutes), cx, cy - r * 0.08f, r * 0.34f, ink, r * 1.4f)
            text(day.apps.first().name, cx, cy + r * 0.38f, r * 0.2f, soft, r * 1.2f)
        }
    },
)
