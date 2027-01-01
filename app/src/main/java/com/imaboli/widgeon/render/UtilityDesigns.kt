package com.imaboli.widgeon.render

import kotlin.math.min

/** The user's lines; a line starting with "x " is ticked off. */
private fun Scene.items(max: Int): List<Pair<String, Boolean>> {
    val source = style.text.ifBlank { "Buy bread\nx Call home\nRead ten pages" }
    return source.split('\n').filter { it.isNotBlank() }.take(max).map {
        if (it.startsWith("x ")) it.drop(2) to true else it to false
    }
}

private val Scene.goal get() = style.goal.coerceAtLeast(1)

/** Today's count; previews that belong to no widget show a sample. */
private val Scene.count get() = data.count ?: (goal * 5 / 8)

private val Scene.counterName get() = style.text.ifBlank { "Glasses of water" }

private fun note(id: String, title: String, draw: Scene.() -> Unit) = Design("note_$id", title, Topic.NOTE, draw)

private fun counter(id: String, title: String, draw: Scene.() -> Unit) = Design("counter_$id", title, Topic.COUNTER, draw)

val utilityDesigns: List<Design> = listOf(
    note("list", "Checklist") {
        val rows = items(if (h > u * 0.9f && !wide) 6 else 4)
        val step = h * 0.84f / rows.size.coerceAtLeast(4)
        val r = min(step * 0.24f, u * 0.05f)
        rows.forEachIndexed { i, (label, done) ->
            val y = h * 0.08f + step * (i + 0.5f)
            val x = w * 0.13f
            circle(x, y, r, if (done) fill(accent) else stroke(accent, r * 0.35f))
            val size = min(u * 0.095f, step * 0.55f)
            val left = x + r * 2.2f
            val room = w * 0.92f - left
            val width = min(textPaint(size, ink).measureText(label), room)
            text(label, left + width / 2f, y, size, if (done) soft else ink, room, step * 0.7f)
            if (done) canvas.drawLine(left, y, left + width, y, stroke(soft, u * 0.008f))
        }
    },
    note("big", "Big note") {
        paragraph(style.text.ifBlank { "Write your note here" }, cx, cy, u * 0.14f, ink, w * 0.84f, 5)
    },
    note("focus", "Today's focus") {
        text("Today's focus", cx, h * 0.18f, u * 0.1f, accent)
        box(w * 0.4f, h * 0.29f, w * 0.6f, h * 0.31f, h * 0.01f, fill(alpha(accent, 0.6f)))
        paragraph(style.text.ifBlank { "Finish one thing well" }, cx, h * 0.62f, u * 0.13f, ink, w * 0.84f, 3)
    },
    counter("ring", "Goal ring") {
        val r = u * 0.43f
        circle(cx, cy, r, stroke(alpha(ink, 0.13f), u * 0.08f))
        arc(cx, cy, r, -90f, 360f * min(count, goal) / goal, stroke(accent, u * 0.08f))
        text(num(count), cx, cy - r * 0.08f, r * 0.62f, ink, r * 1.2f)
        text("of " + num(goal), cx, cy + r * 0.46f, r * 0.22f, soft, r * 1.1f)
    },
    counter("cells", "Filling cells") {
        text(counterName, cx, h * 0.18f, u * 0.11f, ink)
        val cells = min(goal, 12)
        val filled = count * cells / goal
        val step = w * 0.86f / cells
        for (i in 0 until cells) {
            val x = w * 0.07f + i * step
            box(x + step * 0.12f, h * 0.36f, x + step * 0.88f, h * 0.68f, step * 0.3f, fill(if (i < filled) accent else alpha(ink, 0.13f)))
        }
        text(num(count) + " / " + num(goal), cx, h * 0.84f, u * 0.13f, soft)
    },
    counter("big", "Big tally") {
        text(num(count), cx, h * 0.42f, u * 0.52f, accent, w * 0.86f, h * 0.48f)
        text(counterName, cx, h * 0.76f, u * 0.11f, ink)
        text("Tap to add one", cx, h * 0.89f, u * 0.075f, soft)
    },
)
