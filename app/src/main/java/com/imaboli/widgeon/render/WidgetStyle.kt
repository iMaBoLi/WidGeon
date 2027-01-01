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

enum class BackPattern(val title: String) {
    NONE("Plain"),
    DOTS("Dots"),
    STRIPES("Stripes"),
    GRID("Grid"),
    GLOW("Glow"),
}

/** What happens when a placed widget is tapped. */
enum class TapAction(val title: String) {
    EDIT("Edit widget"),
    COUNT("Add one"),
    REFRESH("Refresh"),
    ALARMS("Alarms"),
    CALENDAR("Calendar"),
    BATTERY("Battery usage"),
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
    /** Colour overrides; zero keeps the palette's colour. */
    val inkColor: Int = 0,
    val accentColor: Int = 0,
    val contentScale: Float = 1f,
    val textShadow: Boolean = false,
    val border: Boolean = false,
    val pattern: BackPattern = BackPattern.NONE,
    /** File name of a background photo in the app's storage, or empty. */
    val photo: String = "",
    val photoDim: Float = 0.35f,
    val tap: TapAction = TapAction.EDIT,
    /** Daily target of a counter widget. */
    val goal: Int = 8,
    /** Comma-separated market assets of a price widget; empty shows the design's own list. */
    val assets: String = "",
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
        .put("ink", inkColor)
        .put("accent", accentColor)
        .put("scale", contentScale.toDouble())
        .put("shadow", textShadow)
        .put("border", border)
        .put("pattern", pattern.name)
        .put("photo", photo)
        .put("dim", photoDim.toDouble())
        .put("tap", tap.name)
        .put("goal", goal)
        .put("assets", assets)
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
                inkColor = o.optInt("ink", 0),
                accentColor = o.optInt("accent", 0),
                contentScale = o.optDouble("scale", 1.0).toFloat(),
                textShadow = o.optBoolean("shadow", false),
                border = o.optBoolean("border", false),
                pattern = BackPattern.values().firstOrNull { it.name == o.optString("pattern") } ?: BackPattern.NONE,
                photo = o.optString("photo", ""),
                photoDim = o.optDouble("dim", 0.35).toFloat(),
                tap = TapAction.values().firstOrNull { it.name == o.optString("tap") } ?: TapAction.EDIT,
                goal = o.optInt("goal", 8),
                assets = o.optString("assets", ""),
            )
        }.getOrNull()
    }
}
