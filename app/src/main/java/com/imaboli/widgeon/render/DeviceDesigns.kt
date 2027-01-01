package com.imaboli.widgeon.render

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private fun device(id: String, title: String, draw: Scene.() -> Unit) = Design("device_$id", title, Topic.DEVICE, draw)

private fun Scene.gauge(label: String, used: Float, freeGb: Float) {
    val r = u * 0.43f
    circle(cx, cy, r, stroke(alpha(ink, 0.13f), u * 0.075f))
    arc(cx, cy, r, -90f, 360f * used, stroke(accent, u * 0.075f))
    text(num((used * 100).toInt()) + "%", cx, cy - r * 0.16f, r * 0.5f, ink, r * 1.3f)
    text(label, cx, cy + r * 0.24f, r * 0.2f, soft, r * 1.2f)
    text(num(String.format(Locale.US, "%.1f", freeGb)) + " GB free", cx, cy + r * 0.52f, r * 0.17f, ink, r * 1.1f)
}

val deviceDesigns: List<Design> = listOf(
    device("storage", "Storage") { gauge("Storage", data.device.storageUsed, data.device.storageFreeGb) },
    device("memory", "Memory") { gauge("Memory", data.device.memoryUsed, data.device.memoryFreeGb) },
    device("overview", "Phone overview") {
        val rows = listOf(
            "Battery" to data.battery / 100f,
            "Storage" to data.device.storageUsed,
            "Memory" to data.device.memoryUsed,
        )
        rows.forEachIndexed { i, (label, value) ->
            val y = h * (0.24f + i * 0.28f)
            text(label, w * 0.22f, y - h * 0.05f, u * 0.09f, ink, w * 0.3f)
            text(num((value * 100).toInt()) + "%", w * 0.8f, y - h * 0.05f, u * 0.09f, soft, w * 0.24f)
            box(w * 0.09f, y + h * 0.04f, w * 0.91f, y + h * 0.1f, h * 0.03f, fill(alpha(ink, 0.13f)))
            box(w * 0.09f, y + h * 0.04f, w * (0.09f + 0.82f * value), y + h * 0.1f, h * 0.03f, fill(accent))
        }
    },
    device("alarm", "Next alarm") {
        val next = data.device.nextAlarm
        text("Next alarm", cx, h * 0.2f, u * 0.12f, soft)
        if (next == null) {
            text("Off", cx, h * 0.53f, u * 0.32f, ink, maxHeight = h * 0.3f)
            text("No alarm is set", cx, h * 0.82f, u * 0.1f, accent)
        } else {
            val date = Date(next)
            val clock = SimpleDateFormat(if (style.use24h) "HH:mm" else "h:mm", Locale.US).format(date)
            text(num(clock), cx, h * 0.53f, u * 0.34f, ink, w * 0.86f, h * 0.32f)
            text(SimpleDateFormat("EEEE", Locale.US).format(date), cx, h * 0.82f, u * 0.11f, accent)
        }
    },
)
