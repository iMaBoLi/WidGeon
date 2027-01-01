package com.imaboli.widgeon.render

import android.graphics.Path
import kotlin.math.sin

private fun shape(id: String, title: String, draw: Scene.() -> Unit) = Design("shape_$id", title, Topic.SHAPE, draw)

private val Scene.caption get() = style.text.ifBlank { weekday }

private fun Scene.wave(base: Float, amplitude: Float, phase: Float, color: Int) {
    val path = Path()
    path.moveTo(0f, h)
    for (i in 0..48) {
        path.lineTo(w * i / 48f, h * base + h * amplitude * sin(i / 48f * 6.283f + phase))
    }
    path.lineTo(w, h)
    path.close()
    canvas.drawPath(path, fill(color))
}

val shapeDesigns: List<Design> = listOf(
    shape("waves", "Waves") {
        wave(0.62f, 0.08f, 0f, alpha(soft, 0.35f))
        wave(0.70f, 0.07f, 2f, alpha(accent, 0.6f))
        wave(0.80f, 0.05f, 4f, accent)
        text(caption, cx, h * 0.32f, u * 0.2f, ink)
    },
    shape("star", "Star") {
        // Two overlapping squares make the eight-pointed star of Persian tilework.
        val r = u * 0.44f
        listOf(0f, 45f).forEach { turn ->
            val corners = Array(4) { polar(cx, cy, r, turn + it * 90f) }
            polygon(*corners, paint = fill(alpha(accent, 0.22f)))
            polygon(*corners, paint = stroke(accent, u * 0.014f))
        }
        circle(cx, cy, r * 0.56f, fill(palette.start))
        circle(cx, cy, r * 0.56f, stroke(soft, u * 0.01f))
        text(caption, cx, cy, r * 0.3f, ink, r * 0.9f)
    },
    shape("sunset", "Sunrise") {
        val horizon = h * 0.64f
        canvas.save()
        canvas.clipRect(0f, 0f, w, horizon)
        circle(cx, horizon, u * 0.34f, fill(accent))
        canvas.restore()
        for (i in 0..3) {
            val y = horizon + h * 0.045f * (i + 1)
            canvas.drawLine(w * (0.22f + i * 0.07f), y, w * (0.78f - i * 0.07f), y, stroke(alpha(accent, 0.8f - i * 0.18f), u * 0.022f))
        }
        text(caption, cx, h * 0.18f, u * 0.13f, ink)
    },
    shape("blobs", "Color blobs") {
        circle(w * 0.18f, h * 0.22f, u * 0.38f, fill(alpha(accent, 0.55f)))
        circle(w * 0.86f, h * 0.72f, u * 0.46f, fill(alpha(soft, 0.35f)))
        circle(w * 0.7f, h * 0.12f, u * 0.14f, fill(alpha(ink, 0.22f)))
        text(caption, cx, cy, u * 0.22f, ink)
    },
    shape("heart", "Heart") {
        val s = u * 0.4f
        val path = Path()
        path.moveTo(cx, cy + s)
        path.cubicTo(cx - s * 1.7f, cy, cx - s * 0.85f, cy - s * 1.3f, cx, cy - s * 0.45f)
        path.cubicTo(cx + s * 0.85f, cy - s * 1.3f, cx + s * 1.7f, cy, cx, cy + s)
        canvas.drawPath(path, fill(accent))
        text(caption, cx, cy - s * 0.02f, s * 0.38f, palette.start, s * 1.3f)
    },
    shape("frame", "Frame") {
        for (i in 0..2) {
            val inset = u * (0.06f + i * 0.045f)
            box(inset, inset, w - inset, h - inset, u * (0.12f - i * 0.03f), stroke(alpha(accent, 1f - i * 0.3f), u * 0.012f))
        }
        text(caption, cx, cy, u * 0.18f, ink, w * 0.62f)
    },
    shape("tiles", "Tiles") {
        val cell = u / 4f
        var row = 0
        var y = 0f
        while (y < h) {
            var x = 0f
            var column = 0
            while (x < w) {
                val r = cell * 0.46f
                val mx = x + cell / 2
                val my = y + cell / 2
                val color = if ((row + column) % 2 == 0) alpha(accent, 0.4f) else alpha(soft, 0.22f)
                polygon(mx to my - r, mx + r to my, mx to my + r, mx - r to my, paint = fill(color))
                x += cell
                column++
            }
            y += cell
            row++
        }
        box(w * 0.14f, cy - u * 0.14f, w * 0.86f, cy + u * 0.14f, u * 0.14f, fill(palette.start))
        text(caption, cx, cy, u * 0.15f, ink, w * 0.62f)
    },
)
