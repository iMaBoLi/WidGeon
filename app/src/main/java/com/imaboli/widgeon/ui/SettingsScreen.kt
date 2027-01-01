package com.imaboli.widgeon.ui

import android.app.AlarmManager
import kotlinx.coroutines.withContext
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import java.util.Locale
import java.util.Date
import java.text.SimpleDateFormat
import com.imaboli.widgeon.widget.WidgetSize
import com.imaboli.widgeon.ui.theme.LocalAnimate
import com.imaboli.widgeon.render.Usage
import com.imaboli.widgeon.market.Prices
import com.imaboli.widgeon.R
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.draw.clip
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.material3.IconButton
import androidx.compose.material3.Icon
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.animation.togetherWith
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.fadeOut
import androidx.compose.animation.fadeIn
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.spring
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.AnimatedContent
import androidx.annotation.DrawableRes
import androidx.activity.compose.BackHandler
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

/** The settings are one studio page with six rooms behind it. */
private enum class Room(val title: String, @DrawableRes val icon: Int, val color: Color) {
    LOOK("App look", R.drawable.ic_cat_shape, Color(0xFFFF8AD0)),
    HOME("Home page", R.drawable.ic_home, Color(0xFF9D8CFF)),
    NEW("New widgets", R.drawable.ic_widgets, Color(0xFFFFC46B)),
    ACCESS("Permissions", R.drawable.ic_cat_battery, Color(0xFF7EE38F)),
    DATA("Widgets and prices", R.drawable.ic_cat_progress, Color(0xFF5FD4F4)),
    ABOUT("About", R.drawable.ic_cat_greeting, Color(0xFFFFE27A)),
}

/** What the system says right now; read again every time the screen comes back. */
private class Status(context: Context) {
    val placed = WidgetUpdater.widgetIds(context).size
    val exactAlarms = canUseExactAlarms(context)
    val unrestricted = ignoresBatteryOptimizations(context)
    val usage = Usage.allowed(context)
    val missing = listOf(exactAlarms, unrestricted, usage).count { !it }
}

@Composable
fun SettingsScreen(settings: AppSettings) {
    val context = LocalContext.current
    val animate = LocalAnimate.current
    var room by rememberSaveable { mutableStateOf<Room?>(null) }
    var ask by rememberSaveable { mutableStateOf<Ask?>(null) }
    var version by remember { mutableIntStateOf(0) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { version++ }
    val status = remember(version) { Status(context) }

    BackHandler(room != null) { room = null }

    AnimatedContent(
        targetState = room,
        transitionSpec = {
            if (!animate) {
                EnterTransition.None togetherWith ExitTransition.None
            } else {
                // Rooms come in from the right and leave the same way.
                val direction = if (targetState != null) 1 else -1
                (slideInHorizontally(spring(0.85f, 380f)) { it / 4 * direction } + fadeIn()) togetherWith
                    (slideOutHorizontally(tween(160)) { -it / 5 * direction } + fadeOut(tween(160)))
            }
        },
        label = "room",
    ) { shown ->
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, bottom = LocalBottomSpace.current),
        ) {
            if (shown == null) {
                ScreenHeader("Settings", "Make WidGeon yours")
                Studio(settings, status)
                Room.values().toList().chunked(2).forEach { pair ->
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.height(IntrinsicSize.Max)) {
                        pair.forEach {
                            RoomTile(it, summary(it, settings, status), Modifier.weight(1f).fillMaxHeight()) { room = it }
                        }
                    }
                }
            } else {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 8.dp)) {
                    IconButton(onClick = { room = null }) { Icon(painterResource(R.drawable.ic_back), "Back to settings") }
                    Text(shown.title, style = MaterialTheme.typography.headlineSmall)
                }
                when (shown) {
                    Room.LOOK -> LookRoom(settings)
                    Room.HOME -> HomeRoom(settings)
                    Room.NEW -> DefaultsPanel(settings)
                    Room.ACCESS -> AccessRoom(status)
                    Room.DATA -> DataRoom(status) { ask = Ask.APPLY_TO_ALL }
                    Room.ABOUT -> AboutRoom({ ask = Ask.LICENSES }) { ask = Ask.RESET }
                }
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

private fun summary(room: Room, settings: AppSettings, status: Status): String = when (room) {
    Room.LOOK -> if (settings.theme == SYSTEM_THEME) "Follows your phone" else Palettes.get(settings.theme).title + " theme"
    Room.HOME -> if (settings.columns == 0) "Starts on ${settings.startTopic.title}" else "${settings.columns} per row"
    Room.NEW -> settings.defaultShape.title + if (settings.defaultFont.isEmpty()) ", varied fonts" else ", one font"
    Room.ACCESS -> if (status.missing == 0) "All allowed" else "${status.missing} to check"
    Room.DATA -> if (status.placed == 1) "1 widget placed" else "${status.placed} widgets placed"
    Room.ABOUT -> "Version ${BuildConfig.VERSION_NAME}"
}

/** A live sample of the default look, so a change in "New widgets" shows at once. */
@Composable
private fun Studio(settings: AppSettings, status: Status) {
    val colors = MaterialTheme.colorScheme
    val design = Designs.of(Topic.CLOCK).first()
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxWidth().panel().padding(12.dp),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.fillMaxWidth().clip(TileShape).stage(colors.primary, colors.onBackground.copy(alpha = 0.12f)).padding(18.dp),
        ) {
            WidgetPreview(
                settings.newStyle(design),
                WidgetSize.WIDE,
                Modifier.fillMaxWidth().floating(settings.floatingWidgets, 3),
                "A clock with your default look",
            )
        }
        Text(
            "${Designs.all.size} designs ready, ${status.placed} on your home screen",
            style = MaterialTheme.typography.bodyMedium,
            color = colors.onSurfaceVariant,
        )
    }
}

@Composable
private fun RoomTile(room: Room, summary: String, modifier: Modifier, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier.bouncyClick("Open ${room.title}", PanelShape, onClick).panel().padding(16.dp),
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(48.dp).background(room.color, TileShape)) {
            Icon(painterResource(room.icon), null, tint = Color(0xFF17123A), modifier = Modifier.size(26.dp))
        }
        Text(room.title, style = MaterialTheme.typography.titleMedium)
        Text(summary, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
    }
}

@Composable
private fun LookRoom(settings: AppSettings) {
    ThemePanel(settings)
    Panel("Motion and effects") {
        Toggle("Animations", settings.motion, "Also off when your phone removes animations") { settings.motion = it }
        Toggle("Background light", settings.backgroundGlow) { settings.backgroundGlow = it }
        Toggle("Floating widgets", settings.floatingWidgets, "Previews gently move") { settings.floatingWidgets = it }
        Toggle("Vibrate on tab change", settings.haptics) { settings.haptics = it }
    }
}

@Composable
private fun HomeRoom(settings: AppSettings) {
    Panel("Layout") {
        Label("Cards per row")
        Choices(listOf(0, 1, 2, 3), settings.columns, { if (it == 0) "Auto" else "$it" }) { settings.columns = it }
        Toggle("Widget names", settings.showNames) { settings.showNames = it }
    }
    Panel("Category shown first") {
        Choices(Topic.values().toList(), settings.startTopic, { it.title }) { settings.startTopic = it }
    }
}

@Composable
private fun Permission(title: String, why: String, granted: Boolean, action: String, onClick: () -> Unit) {
    Panel(title) {
        Label(why)
        Text(
            if (granted) "Allowed" else "Not allowed yet",
            style = MaterialTheme.typography.labelLarge,
            color = if (granted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
        )
        SecondaryButton(action, Modifier.fillMaxWidth(), onClick)
    }
}

@Composable
private fun AccessRoom(status: Status) {
    val context = LocalContext.current
    val appPage = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${context.packageName}"))
    Permission("App usage", "Needed by the app hours widgets. The numbers stay on your phone.", status.usage, "Open usage access") {
        open(context, Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
    }
    Permission("Battery", "Battery optimization can pause widget updates.", status.unrestricted, "Open battery settings") {
        val action = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS
        } else {
            Settings.ACTION_SETTINGS
        }
        open(context, Intent(action))
    }
    Permission("Exact alarms", "Keeps clocks changing on the minute.", status.exactAlarms, "Open app settings") {
        open(context, appPage)
    }
    Panel("Autostart") {
        Label("Some phones stop apps in the background. If yours has Autostart, turn it on for WidGeon.")
        SecondaryButton("Open app settings", Modifier.fillMaxWidth()) { open(context, appPage) }
    }
}

@Composable
private fun DataRoom(status: Status, onApplyToAll: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var busy by remember { mutableStateOf(false) }
    var failed by remember { mutableStateOf(false) }
    val updated = remember(Prices.stamp) { Prices.updated(context) }
    Panel("Market prices") {
        Label(
            if (updated == 0L) {
                "Not downloaded yet"
            } else {
                "Last updated " + SimpleDateFormat("d MMM, HH:mm", Locale.US).format(Date(updated))
            },
        )
        Label("From tgju.org, every 15 minutes while a price widget is placed.")
        if (failed) Text("No answer from the price server. Check your internet and try again.", color = MaterialTheme.colorScheme.error)
        SecondaryButton(if (busy) "Updating prices" else "Update prices now", Modifier.fillMaxWidth()) {
            if (!busy) {
                busy = true
                scope.launch {
                    failed = !withContext(Dispatchers.IO) { Prices.refresh(context, true) }
                    WidgetUpdater.updateAll(context)
                    busy = false
                }
            }
        }
    }
    Panel("Your widgets") {
        Label(if (status.placed == 1) "1 widget on your home screen" else "${status.placed} widgets on your home screen")
        SecondaryButton("Refresh all widgets", Modifier.fillMaxWidth()) {
            WidgetUpdater.updateAll(context)
            TickScheduler.schedule(context)
        }
        if (status.placed > 0) SecondaryButton("Apply my defaults to all", Modifier.fillMaxWidth(), onApplyToAll)
    }
}

@Composable
private fun AboutRoom(onLicenses: () -> Unit, onReset: () -> Unit) {
    val context = LocalContext.current
    Panel("WidGeon ${BuildConfig.VERSION_NAME}") {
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
        SecondaryButton("Font licenses", Modifier.fillMaxWidth(), onLicenses)
    }
    Panel("Start over") {
        Label("Puts theme, home page and new-widget defaults back. Placed widgets do not change.")
        SecondaryButton("Reset settings", Modifier.fillMaxWidth(), onReset)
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
