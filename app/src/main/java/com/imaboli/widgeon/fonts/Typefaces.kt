package com.imaboli.widgeon.fonts

import android.content.Context
import android.graphics.Typeface
import java.util.concurrent.ConcurrentHashMap

/** Loads bundled fonts once and shares them between widgets and the app. */
object Typefaces {
    private val cache = ConcurrentHashMap<String, Typeface>()

    fun get(context: Context, id: String): Typeface = cache.getOrPut(id) {
        runCatching { Typeface.createFromAsset(context.assets, FontCatalog.get(id).asset) }
            .getOrDefault(Typeface.DEFAULT)
    }
}
