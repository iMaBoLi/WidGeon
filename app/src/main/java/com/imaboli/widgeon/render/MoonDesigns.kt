package com.imaboli.widgeon.render

import android.graphics.Path
import android.graphics.RectF
import com.imaboli.widgeon.core.Moon
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos

private fun moon(id: String, title: String, draw: Scene.() -> Unit) = Design("moon_$id", title, Topic.MOON, draw)

private val Scene.phase get() = Moon.phase(data.now.timeInMillis)
private val Scene.litPercent get() = num((Moon.lit(phase) * 100 + 0.5f).toInt()) + "% lit"

/** A moon of radius [r]: the dark disc, then the lit part bounded by the limb and the terminator. */
private fun Scene.disc(x: Float, y: Float, r: Float) {
    circle(x, y, r, fill(alpha(ink, 0.14f)))
    val waxing = phase < 0.5f
    // A waning moon is the mirror image of a waxing one.
    val p = if (waxing) phase else 1f - phase
    val c = cos(2 * PI * p).toFloat()
    val half = r * abs(c).coerceAtLeast(0.001f)
    val path = Path()
    path.arcTo(RectF(x - r, y - r, x + r, y + r), -90f, 180f, true)
    path.arcTo(RectF(x - half, y - r, x + half, y + r), 90f, if (c > 0) -180f else 180f, false)
    path.close()
    canvas.save()
    if (!waxing) canvas.scale(-1f, 1f, x, y)
    canvas.drawPath(path, fill(accent))
    canvas.restore()
}

private fun Scene.stars() {
    val spots = listOf(
        0.08f to 0.14f, 0.22f to 0.78f, 0.34f to 0.09f, 0.61f to 0.16f, 0.72f to 0.84f,
        0.88f to 0.22f, 0.93f to 0.62f, 0.13f to 0.47f, 0.47f to 0.9f, 0.82f to 0.46f,
    )
    spots.forEachIndexed { i, (sx, sy) -> circle(w * sx, h * sy, u * (0.007f + (i % 3) * 0.004f), fill(alpha(ink, 0.55f))) }
}

val moonDesigns: List<Design> = listOf(
    moon("phase", "Moon phase") {
        disc(cx, h * 0.41f, u * 0.3f)
        text(Moon.name(phase), cx, h * 0.84f, u * 0.11f, ink)
    },
    moon("sky", "Night sky") {
        stars()
        disc(cx, h * 0.44f, u * 0.28f)
        text(litPercent, cx, h * 0.85f, u * 0.1f, soft)
    },
    moon("halo", "Halo") {
        val r = u * 0.43f
        circle(cx, cy, r, stroke(alpha(ink, 0.12f), u * 0.035f))
        arc(cx, cy, r, -90f, 360f * Moon.lit(phase), stroke(accent, u * 0.035f))
        disc(cx, cy, r * 0.72f)
    },
    moon("full", "To full moon") {
        val days = Moon.daysToFull(phase)
        disc(w * 0.76f, h * 0.27f, u * 0.15f)
        text(num(days), w * 0.4f, h * 0.44f, u * 0.44f, accent, w * 0.56f, h * 0.4f)
        text(if (days == 1) "day to full moon" else "days to full moon", cx, h * 0.8f, u * 0.11f, ink)
    },
)
