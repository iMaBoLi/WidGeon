package com.imaboli.widgeon.render

import org.json.JSONObject

enum class BackShape(val title: String) {
    ROUNDED("Rounded"),
    SQUARE("Sharp"),
    PILL("Pill"),
    CIRCLE("Circle"),
    LEAF("Leaf"),
    TICKET("Ticket"),
    NONE("No background"),
}

/** Everything the user can customise on one widget. */
data class WidgetStyle(
    val designId: String,
    val paletteId: String = "drake",
    val fontId: String = "vazirmatn",
    val shape: BackShape = BackShape.ROUNDED,
    val opacity: Float = 1f,
    val persianDigits: Boolean = false,
    val use24h: Boolean = true,
    val jalali: Boolean = false,
    val text: String = "",
    val targetMillis: Long = 0L,
) {
    fun toJson(): String = JSONObject()
        .put("design", designId)
        .put("palette", paletteId)
        .put("font", fontId)
        .put("shape", shape.name)
        .put("opacity", opacity.toDouble())
        .put("faDigits", persianDigits)
        .put("h24", use24h)
        .put("jalali", jalali)
        .put("text", text)
        .put("target", targetMillis)
        .toString()

    companion object {
        fun fromJson(raw: String?): WidgetStyle? = runCatching {
            val o = JSONObject(raw!!)
            WidgetStyle(
                designId = o.getString("design"),
                paletteId = o.optString("palette", "drake"),
                fontId = o.optString("font", "vazirmatn"),
                shape = BackShape.valueOf(o.optString("shape", BackShape.ROUNDED.name)),
                opacity = o.optDouble("opacity", 1.0).toFloat(),
                persianDigits = o.optBoolean("faDigits", false),
                use24h = o.optBoolean("h24", true),
                jalali = o.optBoolean("jalali", false),
                text = o.optString("text", ""),
                targetMillis = o.optLong("target", 0L),
            )
        }.getOrNull()
    }
}
