package com.imaboli.widgeon.ui

import android.content.Context
import android.content.SharedPreferences
import android.provider.Settings
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.imaboli.widgeon.fonts.FontCatalog
import com.imaboli.widgeon.render.BackShape
import com.imaboli.widgeon.render.Design
import com.imaboli.widgeon.render.Designs
import com.imaboli.widgeon.render.Palettes
import com.imaboli.widgeon.render.TapAction
import com.imaboli.widgeon.render.Topic
import com.imaboli.widgeon.render.WidgetStyle
import kotlin.properties.ReadWriteProperty
import kotlin.reflect.KProperty

const val SYSTEM_THEME = "system"

/** One stored value that is also Compose state, so the UI reacts immediately. */
private class Pref<T : Any>(
    private val prefs: SharedPreferences,
    private val key: String,
    private val default: T,
) : ReadWriteProperty<Any, T> {
    @Suppress("UNCHECKED_CAST")
    private fun stored(): T = (prefs.all[key]?.takeIf { it::class == default::class } as T?) ?: default

    private var state by mutableStateOf(stored())

    override fun getValue(thisRef: Any, property: KProperty<*>): T = state

    override fun setValue(thisRef: Any, property: KProperty<*>, value: T) {
        state = value
        val editor = prefs.edit()
        when (value) {
            is Boolean -> editor.putBoolean(key, value)
            is Int -> editor.putInt(key, value)
            is Float -> editor.putFloat(key, value)
            else -> editor.putString(key, value.toString())
        }
        editor.apply()
    }
}

/** App preferences. */
class AppSettings private constructor(context: Context) {
    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences("app", Context.MODE_PRIVATE)

    // Appearance and motion.
    var theme by Pref(prefs, "theme", "nova")
    var motion by Pref(prefs, "motion", true)
    var backgroundGlow by Pref(prefs, "glow", true)
    var floatingWidgets by Pref(prefs, "floating", true)
    var haptics by Pref(prefs, "haptics", true)

    // Home screen. Zero columns means "as many as fit".
    var columns by Pref(prefs, "columns", 0)
    var showNames by Pref(prefs, "names", true)
    private var startTopicName by Pref(prefs, "startTopic", Topic.CLOCK.name)

    var startTopic: Topic
        get() = Topic.values().firstOrNull { it.name == startTopicName } ?: Topic.CLOCK
        set(value) { startTopicName = value.name }

    // Defaults for new widgets.
    var persianDigits by Pref(prefs, "faDigits", false)
    var use24h by Pref(prefs, "h24", true)
    var jalali by Pref(prefs, "jalali", false)

    /** Empty means "pick a different font for every design". */
    var defaultFont by Pref(prefs, "font", "")

    /** Empty means "pick a different color for every design". */
    var defaultPalette by Pref(prefs, "palette", "")
    var defaultOpacity by Pref(prefs, "opacity", 1f)
    private var defaultShapeName by Pref(prefs, "shape", BackShape.ROUNDED.name)

    var defaultShape: BackShape
        get() = BackShape.values().firstOrNull { it.name == defaultShapeName } ?: BackShape.ROUNDED
        set(value) { defaultShapeName = value.name }

    /** In-app switch and the system "remove animations" setting both turn motion off. */
    val animate: Boolean
        get() = motion && Settings.Global.getFloat(
            appContext.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f,
        ) > 0f

    /** Puts every preference back to how it was on first start. Placed widgets are not touched. */
    fun reset() {
        theme = "nova"
        motion = true
        backgroundGlow = true
        floatingWidgets = true
        haptics = true
        columns = 0
        showNames = true
        startTopic = Topic.CLOCK
        persianDigits = false
        use24h = true
        jalali = false
        defaultFont = ""
        defaultPalette = ""
        defaultOpacity = 1f
        defaultShape = BackShape.ROUNDED
    }

    /** [style] with the look chosen in Settings; its design, text and date stay as they were. */
    fun applyDefaults(style: WidgetStyle): WidgetStyle {
        val font = defaultFont.ifEmpty { style.fontId }
        return style.copy(
            paletteId = defaultPalette.ifEmpty { style.paletteId },
            fontId = font,
            shape = defaultShape,
            opacity = defaultOpacity,
            persianDigits = persianDigits && FontCatalog.get(font).group.persian,
            use24h = use24h,
            jalali = jalali,
        )
    }

    /** The starting style of a design, varied so the gallery shows the range on offer. */
    fun newStyle(design: Design): WidgetStyle {
        val index = Designs.all.indexOf(design).coerceAtLeast(0)
        val rotation = listOf(
            "poppins", "bebasneue", "playfairdisplay", "righteous", "comfortaa", "orbitron",
            "lobster", "fredoka", "oswald", "caveat", "audiowide", "dmserifdisplay",
        )
        return WidgetStyle(
            designId = design.id,
            paletteId = defaultPalette.ifEmpty { Palettes.all[(index * 5) % Palettes.all.size].id },
            fontId = defaultFont.ifEmpty { rotation[index % rotation.size] },
            shape = defaultShape,
            opacity = defaultOpacity,
            persianDigits = persianDigits && (defaultFont.isEmpty() || FontCatalog.get(defaultFont).group.persian),
            use24h = use24h,
            jalali = jalali,
            tap = when (design.topic) {
                Topic.COUNTER -> TapAction.COUNT
                Topic.PRICE -> TapAction.REFRESH
                else -> TapAction.EDIT
            },
            goal = 8,
        )
    }

    companion object {
        @Volatile
        private var instance: AppSettings? = null

        fun get(context: Context): AppSettings =
            instance ?: synchronized(this) { instance ?: AppSettings(context).also { instance = it } }
    }
}
