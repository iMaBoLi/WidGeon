package com.imaboli.widgeon.widget

import android.content.Context
import com.imaboli.widgeon.render.WidgetStyle

/** Per-widget styles, keyed by the system's appWidgetId. */
object StyleStore {
    private fun prefs(context: Context) = context.getSharedPreferences("widgets", Context.MODE_PRIVATE)

    fun load(context: Context, id: Int): WidgetStyle? =
        WidgetStyle.fromJson(prefs(context).getString(id.toString(), null))

    fun save(context: Context, id: Int, style: WidgetStyle) {
        prefs(context).edit().putString(id.toString(), style.toJson()).apply()
    }

    fun delete(context: Context, id: Int) {
        prefs(context).edit().remove(id.toString()).apply()
    }

    /** Moves styles to the new ids the launcher assigns after a backup restore. */
    fun remap(context: Context, oldIds: IntArray, newIds: IntArray) {
        val saved = oldIds.map { load(context, it) }
        oldIds.forEach { delete(context, it) }
        saved.forEachIndexed { i, style -> if (style != null) save(context, newIds[i], style) }
    }
}
