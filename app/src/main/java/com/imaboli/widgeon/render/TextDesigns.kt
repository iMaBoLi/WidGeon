package com.imaboli.widgeon.render

import android.graphics.BlurMaskFilter
import java.util.Calendar

private fun txt(id: String, title: String, draw: Scene.() -> Unit) = Design("text_$id", title, Topic.TEXT, draw)

/** Classical Persian poetry (public domain). One verse is shown per day. */
private val verses = listOf(
    "توانا بود هر که دانا بود" to "فردوسی",
    "بنی آدم اعضای یکدیگرند\nکه در آفرینش ز یک گوهرند" to "سعدی",
    "درخت دوستی بنشان\nکه کام دل به بار آرد" to "حافظ",
    "این کوزه چو من عاشق زاری بوده‌ست" to "خیام",
    "هر کسی کاو دور ماند از اصل خویش\nباز جوید روزگار وصل خویش" to "مولانا",
    "از دی که گذشت هیچ از او یاد مکن\nفردا که نیامده‌ست فریاد مکن" to "خیام",
    "ای دوست بیا تا غم فردا نخوریم" to "خیام",
)

private val Scene.verse get() = verses[data.now.get(Calendar.DAY_OF_YEAR) % verses.size]

/** The user's own text, or today's verse when they left it empty. */
private val Scene.message get() = style.text.ifBlank { verse.first }
private val Scene.author get() = if (style.text.isBlank()) verse.second else ""

val textDesigns: List<Design> = listOf(
    txt("verse", "بیت روز") {
        paragraph(message, cx, h * 0.45f, u * 0.11f, ink, w * 0.86f)
        text(author, cx, h * 0.84f, u * 0.08f, accent)
    },
    txt("quote", "نقل قول") {
        text("”", w * 0.84f, h * 0.24f, u * 0.5f, alpha(accent, 0.8f), maxHeight = h * 0.22f)
        paragraph(message, cx, h * 0.54f, u * 0.11f, ink, w * 0.8f)
        text(author, w * 0.24f, h * 0.86f, u * 0.08f, soft, w * 0.4f)
    },
    txt("headline", "تیتر درشت") {
        paragraph(message, cx, cy, u * 0.2f, ink, w * 0.9f, 3)
        box(cx - w * 0.14f, h * 0.87f, cx + w * 0.14f, h * 0.91f, h * 0.02f, fill(accent))
    },
    txt("note", "یادداشت") {
        box(w * 0.07f, h * 0.12f, w * 0.93f, h * 0.9f, u * 0.05f, fill(accent))
        box(cx - w * 0.14f, h * 0.06f, cx + w * 0.14f, h * 0.18f, u * 0.02f, fill(alpha(soft, 0.75f)))
        paragraph(message, cx, h * 0.53f, u * 0.1f, palette.start, w * 0.74f)
    },
    txt("neon", "تابلو نئون") {
        val size = u * 0.18f
        box(w * 0.07f, h * 0.14f, w * 0.93f, h * 0.86f, u * 0.14f, stroke(accent, u * 0.018f))
        val line = message.substringBefore('\n')
        text(line, cx, cy, size, accent, w * 0.74f) {
            maskFilter = BlurMaskFilter(size * 0.25f, BlurMaskFilter.Blur.NORMAL)
        }
        text(line, cx, cy, size, ink, w * 0.74f)
    },
    txt("lines", "دفتر خط‌دار") {
        for (i in 1..5) canvas.drawLine(w * 0.08f, h * (0.12f + i * 0.14f), w * 0.92f, h * (0.12f + i * 0.14f), stroke(alpha(soft, 0.3f), u * 0.006f))
        paragraph(message, cx, cy, u * 0.1f, ink, w * 0.82f)
    },
)
