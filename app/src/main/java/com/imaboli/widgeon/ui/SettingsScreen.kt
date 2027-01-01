package com.imaboli.widgeon.ui

import android.app.AlarmManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.imaboli.widgeon.BuildConfig
import com.imaboli.widgeon.fonts.FontCatalog
import com.imaboli.widgeon.render.BackShape
import com.imaboli.widgeon.render.Designs
import com.imaboli.widgeon.render.Palettes
import com.imaboli.widgeon.render.Topic
import com.imaboli.widgeon.widget.StyleStore
import com.imaboli.widgeon.widget.TickScheduler
import com.imaboli.widgeon.widget.WidgetKind
import com.imaboli.widgeon.widget.WidgetUpdater

private const val REPOSITORY = "https://github.com/iMaBoLi/WidGeon"

private enum class Ask { APPLY_TO_ALL, RESET, LICENSES }

@Composable
fun SettingsScreen(settings: AppSettings) {
    val context = LocalContext.current
    var ask by rememberSaveable { mutableStateOf<Ask?>(null) }
    // Permissions and widgets can change while the user is away in system screens.
    var version by remember { mutableIntStateOf(0) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { version++ }
    val placed = remember(version) { WidgetUpdater.widgetIds(context).size }
    val exactAlarms = remember(version) { canUseExactAlarms(context) }
    val unrestricted = remember(version) { ignoresBatteryOptimizations(context) }

    Column(Modifier.fillMaxSize()) {
        ScreenHeader("Settings", "Make WidGeon yours")
        Column(
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = LocalBottomSpace.current),
        ) {
            ThemePanel(settings)

            Panel("Motion and effects") {
                Toggle("Animations", settings.motion, "Also off when your phone removes animations") { settings.motion = it }
                Toggle("Background light", settings.backgroundGlow) { settings.backgroundGlow = it }
                Toggle("Floating widgets", settings.floatingWidgets, "Previews on the home page gently move") {
                    settings.floatingWidgets = it
                }
                Toggle("Vibrate on tab change", settings.haptics) { settings.haptics = it }
            }

            Panel("Home page") {
                Label("Cards per row")
                Choices(listOf(0, 1, 2, 3), settings.columns, { if (it == 0) "Auto" else "$it" }) { settings.columns = it }
                Toggle("Widget names", settings.showNames) { settings.showNames = it }
                Label("Category shown first")
                Choices(Topic.values().toList(), settings.startTopic, { it.title }) { settings.startTopic = it }
            }

            DefaultsPanel(settings)

            Panel("Your widgets") {
                Label(if (placed == 1) "1 widget on your home screen" else "$placed widgets on your home screen")
                SecondaryButton("Refresh all widgets", Modifier.fillMaxWidth()) {
                    WidgetUpdater.updateAll(context)
                    TickScheduler.schedule(context)
                }
                if (placed > 0) {
                    SecondaryButton("Apply my defaults to all", Modifier.fillMaxWidth()) { ask = Ask.APPLY_TO_ALL }
                }
            }

            Panel("Keeping clocks on time") {
                Label("Exact alarms: " + if (exactAlarms) "allowed" else "not allowed, clocks may lag")
                Label("Battery optimization: " + if (unrestricted) "off for WidGeon" else "on, may pause updates")
                Label("If your phone has Autostart, turn it on for WidGeon.")
                SecondaryButton("Battery settings", Modifier.fillMaxWidth()) {
                    val action = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                        Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS
                    } else {
                        Settings.ACTION_SETTINGS
                    }
                    open(context, Intent(action))
                }
                SecondaryButton("App settings", Modifier.fillMaxWidth()) {
                    open(context, Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${context.packageName}")))
                }
            }

            Panel("About") {
                Label("WidGeon ${BuildConfig.VERSION_NAME}")
                Label("${Designs.all.size} designs, ${WidgetKind.all.size} widget sizes, ${FontCatalog.all.size} fonts")
                SecondaryButton("Share WidGeon", Modifier.fillMaxWidth()) {
                    val send = Intent(Intent.ACTION_SEND).setType("text/plain")
                        .putExtra(Intent.EXTRA_TEXT, "WidGeon, widgets for your home screen: $REPOSITORY")
                    open(context, Intent.createChooser(send, "Share WidGeon"))
                }
                SecondaryButton("Source code", Modifier.fillMaxWidth()) {
                    open(context, Intent(Intent.ACTION_VIEW, Uri.parse(REPOSITORY)))
                }
                SecondaryButton("Report a problem", Modifier.fillMaxWidth()) {
                    open(context, Intent(Intent.ACTION_VIEW, Uri.parse("$REPOSITORY/issues")))
                }
                SecondaryButton("Font licenses", Modifier.fillMaxWidth()) { ask = Ask.LICENSES }
                SecondaryButton("Reset settings", Modifier.fillMaxWidth()) { ask = Ask.RESET }
            }
        }
    }

    when (ask) {
        Ask.APPLY_TO_ALL -> Confirm(
            "Restyle all widgets?",
            "Every placed widget gets your default shape, opacity, digits, clock and calendar, and your default color " +
                "and font if you chose them. Designs and texts stay. This cannot be undone.",
            "Restyle",
            onDismiss = { ask = null },
        ) {
            applyToAll(context, settings)
            ask = null
        }
        Ask.RESET -> Confirm(
            "Reset settings?",
            "Theme, motion, home page and new-widget defaults go back to the start. Placed widgets do not change.",
            "Reset",
            onDismiss = { ask = null },
        ) {
            settings.reset()
            ask = null
        }
        Ask.LICENSES -> Licenses { ask = null }
        null -> Unit
    }
}

@Composable
private fun Label(text: String) {
    Text(text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun <T> Choices(options: List<T>, selected: T, label: (T) -> String, onPick: (T) -> Unit) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        options.forEach { PillChip(label(it), it == selected) { onPick(it) } }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ThemePanel(settings: AppSettings) {
    Panel("App theme") {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Swatch("Auto", Color(0xFF100E24), Color(0xFFF5F8F9), settings.theme == SYSTEM_THEME) {
                settings.theme = SYSTEM_THEME
            }
            Palettes.all.forEach {
                Swatch(it.title, Color(it.start), Color(it.accent), settings.theme == it.id) { settings.theme = it.id }
            }
        }
    }
}

@Composable
private fun DefaultsPanel(settings: AppSettings) {
    Panel("New widgets") {
        Label("Color")
        Choices(listOf("") + Palettes.all.map { it.id }, settings.defaultPalette, {
            if (it.isEmpty()) "Varied" else Palettes.get(it).title
        }) { settings.defaultPalette = it }
        Label("Background shape")
        Choices(BackShape.values().toList(), settings.defaultShape, { it.title }) { settings.defaultShape = it }
        Label("Background opacity")
        Slider(
            value = settings.defaultOpacity,
            onValueChange = { settings.defaultOpacity = it },
            valueRange = 0.2f..1f,
            modifier = Modifier.semantics { contentDescription = "Default background opacity" },
        )
        Label(
            if (settings.defaultFont.isEmpty()) {
                "Font: varied. Pick one on the Fonts tab."
            } else {
                "Font: ${FontCatalog.get(settings.defaultFont).label}"
            },
        )
        if (settings.defaultFont.isNotEmpty()) {
            SecondaryButton("Use varied fonts", Modifier.fillMaxWidth()) { settings.defaultFont = "" }
        }
        Toggle("Persian digits", settings.persianDigits) { settings.persianDigits = it }
        Toggle("24-hour clock", settings.use24h) { settings.use24h = it }
        Toggle("Persian (Jalali) calendar", settings.jalali) { settings.jalali = it }
    }
}

@Composable
private fun Swatch(title: String, base: Color, accent: Color, isSelected: Boolean, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .size(width = 72.dp, height = 90.dp)
            .bouncyClick(shape = TileShape, onClick = onClick)
            .semantics { selected = isSelected },
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(52.dp)
                .background(base, CircleShape)
                .border(
                    if (isSelected) 4.dp else 1.dp,
                    if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                    CircleShape,
                ),
        ) {
            Box(Modifier.size(20.dp).background(accent, CircleShape))
        }
        Text(title, style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.Center, maxLines = 2)
    }
}

@Composable
private fun Confirm(title: String, text: String, action: String, onDismiss: () -> Unit, onConfirm: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = PanelShape,
        title = { Text(title) },
        text = { Text(text) },
        confirmButton = { TextButton(onClick = onConfirm) { Text(action) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

/** The license files shipped with the fonts: a list first, then the chosen text. */
@Composable
private fun Licenses(onDismiss: () -> Unit) {
    val context = LocalContext.current
    val files = remember { context.assets.list("licenses").orEmpty().toList() }
    var open by rememberSaveable { mutableStateOf<String?>(null) }
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = PanelShape,
        title = { Text(open?.substringBeforeLast('.') ?: "Font licenses") },
        text = {
            val file = open
            if (file == null) {
                LazyColumn(Modifier.heightIn(max = 420.dp)) {
                    items(files) { name ->
                        TextButton(onClick = { open = name }) { Text(name.substringBeforeLast('.')) }
                    }
                }
            } else {
                val text = remember(file) { context.assets.open("licenses/$file").bufferedReader().use { it.readText() } }
                Text(text, Modifier.heightIn(max = 420.dp).verticalScroll(rememberScrollState()))
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Close") } },
        dismissButton = {
            if (open != null) TextButton(onClick = { open = null }) { Text("All licenses") }
        },
    )
}

/** Some phones lack one of these system screens, and a missing one must not crash the app. */
private fun open(context: Context, intent: Intent) {
    runCatching { context.startActivity(intent) }
}

private fun canUseExactAlarms(context: Context): Boolean =
    Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
        (context.getSystemService(Context.ALARM_SERVICE) as AlarmManager).canScheduleExactAlarms()

private fun ignoresBatteryOptimizations(context: Context): Boolean =
    Build.VERSION.SDK_INT < Build.VERSION_CODES.M ||
        (context.getSystemService(Context.POWER_SERVICE) as PowerManager).isIgnoringBatteryOptimizations(context.packageName)

private fun applyToAll(context: Context, settings: AppSettings) {
    WidgetUpdater.widgetIds(context).forEach { id ->
        val style = StyleStore.load(context, id) ?: return@forEach
        StyleStore.save(context, id, settings.applyDefaults(style))
        WidgetUpdater.update(context, id)
    }
}
