package com.imaboli.widgeon.render

private fun greet(id: String, title: String, draw: Scene.() -> Unit) = Design("greet_$id", title, Topic.GREETING, draw)

private val Scene.greeting: String
    get() = when (hour24) {
        in 5..11 -> "Good morning"
        in 12..16 -> "Good afternoon"
        in 17..20 -> "Good evening"
        else -> "Good night"
    }

private val Scene.who get() = style.text.ifBlank { "friend" }

/** A sun by day and a crescent by night. */
private fun Scene.skyMark(x: Float, y: Float, r: Float) {
    if (hour24 in 6..17) {
        circle(x, y, r * 0.5f, fill(accent))
        for (i in 0 until 8) ray(x, y, r * 0.68f, r, i * 45f, stroke(accent, r * 0.13f))
    } else {
        circle(x, y, r * 0.78f, fill(accent))
        circle(x + r * 0.34f, y - r * 0.24f, r * 0.66f, fill(palette.start))
    }
}

val greetingDesigns: List<Design> = listOf(
    greet("hello", "Hello") {
        text(greeting, cx, h * 0.3f, u * 0.15f, soft)
        text(who, cx, h * 0.54f, u * 0.24f, ink, w * 0.86f, h * 0.26f)
        text(dateLine, cx, h * 0.8f, u * 0.09f, accent)
    },
    greet("sky", "Sun and moon") {
        skyMark(cx, h * 0.34f, u * 0.22f)
        text(greeting, cx, h * 0.7f, u * 0.13f, ink)
        text(who, cx, h * 0.86f, u * 0.09f, soft)
    },
    greet("time", "Hello with time") {
        text(time, cx, h * 0.4f, u * 0.38f, ink, w * 0.88f, h * 0.38f)
        box(w * 0.1f, h * 0.65f, w * 0.9f, h * 0.88f, h * 0.115f, fill(accent))
        text("$greeting, $who", cx, h * 0.765f, u * 0.1f, palette.start, w * 0.7f, h * 0.15f)
    },
)
