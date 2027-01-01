package com.imaboli.widgeon.render

import android.graphics.BlurMaskFilter
import java.util.Calendar

private fun txt(id: String, title: String, draw: Scene.() -> Unit) = Design("text_$id", title, Topic.TEXT, draw)

/** Classic lines in the public domain. One is shown per day. */
private val verses = listOf(
    "A thing of beauty is a joy for ever" to "John Keats",
    "Hope is the thing with feathers\nthat perches in the soul" to "Emily Dickinson",
    "To see a world in a grain of sand\nand a heaven in a wild flower" to "William Blake",
    "Awake! for Morning in the Bowl of Night\nhas flung the Stone that puts the Stars to Flight" to "Omar Khayyam",
    "No man is an island,\nentire of itself" to "John Donne",
    "I wandered lonely as a cloud" to "William Wordsworth",
    "We are such stuff\nas dreams are made on" to "William Shakespeare",
)

private val Scene.verse get() = verses[data.now.get(Calendar.DAY_OF_YEAR) % verses.size]

/** The user's own text, or today's verse when they left it empty. */
private val Scene.message get() = style.text.ifBlank { verse.first }
private val Scene.author get() = if (style.text.isBlank()) verse.second else ""

val textDesigns: List<Design> = listOf(
    txt("verse", "Daily verse") {
        paragraph(message, cx, h * 0.45f, u * 0.11f, ink, w * 0.86f)
        text(author, cx, h * 0.84f, u * 0.08f, accent)
    },
    txt("quote", "Quote") {
        text("”", w * 0.84f, h * 0.24f, u * 0.5f, alpha(accent, 0.8f), maxHeight = h * 0.22f)
        paragraph(message, cx, h * 0.54f, u * 0.11f, ink, w * 0.8f)
        text(author, w * 0.24f, h * 0.86f, u * 0.08f, soft, w * 0.4f)
    },
    txt("headline", "Headline") {
        paragraph(message, cx, cy, u * 0.2f, ink, w * 0.9f, 3)
        box(cx - w * 0.14f, h * 0.87f, cx + w * 0.14f, h * 0.91f, h * 0.02f, fill(accent))
    },
    txt("note", "Sticky note") {
        box(w * 0.07f, h * 0.12f, w * 0.93f, h * 0.9f, u * 0.05f, fill(accent))
        box(cx - w * 0.14f, h * 0.06f, cx + w * 0.14f, h * 0.18f, u * 0.02f, fill(alpha(soft, 0.75f)))
        paragraph(message, cx, h * 0.53f, u * 0.1f, palette.start, w * 0.74f)
    },
    txt("neon", "Neon sign") {
        val size = u * 0.18f
        box(w * 0.07f, h * 0.14f, w * 0.93f, h * 0.86f, u * 0.14f, stroke(accent, u * 0.018f))
        val line = message.substringBefore('\n')
        text(line, cx, cy, size, accent, w * 0.74f) {
            maskFilter = BlurMaskFilter(size * 0.25f, BlurMaskFilter.Blur.NORMAL)
        }
        text(line, cx, cy, size, ink, w * 0.74f)
    },
    txt("lines", "Ruled paper") {
        for (i in 1..5) canvas.drawLine(w * 0.08f, h * (0.12f + i * 0.14f), w * 0.92f, h * (0.12f + i * 0.14f), stroke(alpha(soft, 0.3f), u * 0.006f))
        paragraph(message, cx, cy, u * 0.1f, ink, w * 0.82f)
    },
)
