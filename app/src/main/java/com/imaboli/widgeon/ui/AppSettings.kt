package com.imaboli.widgeon.ui

import android.content.Context
import android.provider.Settings
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.imaboli.widgeon.fonts.FontCatalog
import com.imaboli.widgeon.render.Design
import com.imaboli.widgeon.render.Designs
import com.imaboli.widgeon.render.Palettes
import com.imaboli.widgeon.render.WidgetStyle

const val SYSTEM_THEME = "system"

/** App preferences, exposed as Compose state so the UI reacts immediately. */
class AppSettings private constructor(context: Context) {
    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences("app", Context.MODE_PRIVATE)

    private var themeState by mutableStateOf(prefs.getString("theme", "nova")!!)
    private var motionState by mutableStateOf(prefs.getBoolean("motion", true))
    private var digitsState by mutableStateOf(prefs.getBoolean("faDigits", false))
    private var hapticsState by mutableStateOf(prefs.getBoolean("haptics", true))
    private var glowState by mutableStateOf(prefs.getBoolean("glow", true))
    private var floatState by mutableStateOf(prefs.getBoolean("floating", true))
    private var h24State by mutableStateOf(prefs.getBoolean("h24", true))
    private var jalaliState by mutableStateOf(prefs.getBoolean("jalali", false))
    private var fontState by mutableStateOf(prefs.getString("font", "")!!)

    var theme: String
        get() = themeState
        set(value) { themeState = value; prefs.edit().putString("theme", value).apply() }

    var motion: Boolean
        get() = motionState
        set(value) { motionState = value; prefs.edit().putBoolean("motion", value).apply() }

    var haptics: Boolean
        get() = hapticsState
        set(value) { hapticsState = value; prefs.edit().putBoolean("haptics", value).apply() }

    var backgroundGlow: Boolean
        get() = glowState
        set(value) { glowState = value; prefs.edit().putBoolean("glow", value).apply() }

    var floatingWidgets: Boolean
        get() = floatState
        set(value) { floatState = value; prefs.edit().putBoolean("floating", value).apply() }

    var persianDigits: Boolean
        get() = digitsState
        set(value) { digitsState = value; prefs.edit().putBoolean("faDigits", value).apply() }

    var use24h: Boolean
        get() = h24State
        set(value) { h24State = value; prefs.edit().putBoolean("h24", value).apply() }

    var jalali: Boolean
        get() = jalaliState
        set(value) { jalaliState = value; prefs.edit().putBoolean("jalali", value).apply() }

    /** Empty means "pick a different font for every design". */
    var defaultFont: String
        get() = fontState
        set(value) { fontState = value; prefs.edit().putString("font", value).apply() }

    /** In-app switch and the system "remove animations" setting both turn motion off. */
    val animate: Boolean
        get() = motion && Settings.Global.getFloat(
            appContext.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f,
        ) > 0f

    /** The starting style of a design, varied so the gallery shows the range on offer. */
    fun newStyle(design: Design): WidgetStyle {
        val index = Designs.all.indexOf(design).coerceAtLeast(0)
        val rotation = listOf(
            "poppins", "bebasneue", "playfairdisplay", "righteous", "comfortaa", "orbitron",
            "lobster", "fredoka", "oswald", "caveat", "audiowide", "dmserifdisplay",
        )
        return WidgetStyle(
            designId = design.id,
            paletteId = Palettes.all[(index * 5) % Palettes.all.size].id,
            fontId = defaultFont.ifEmpty { rotation[index % rotation.size] },
            persianDigits = persianDigits && (defaultFont.isEmpty() || FontCatalog.get(defaultFont).group.persian),
            use24h = use24h,
            jalali = jalali,
        )
    }

    companion object {
        @Volatile
        private var instance: AppSettings? = null

        fun get(context: Context): AppSettings =
            instance ?: synchronized(this) { instance ?: AppSettings(context).also { instance = it } }
    }
}
