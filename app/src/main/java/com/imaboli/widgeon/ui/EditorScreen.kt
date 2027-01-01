package com.imaboli.widgeon.ui

import android.app.DatePickerDialog
import com.imaboli.widgeon.render.Usage
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.Lifecycle
import android.provider.Settings
import android.content.Intent
import kotlinx.coroutines.withContext
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import com.imaboli.widgeon.render.TapAction
import com.imaboli.widgeon.render.Photos
import com.imaboli.widgeon.render.Design
import com.imaboli.widgeon.render.BackPattern
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.remember
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.ScrollState
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.imaboli.widgeon.R
import com.imaboli.widgeon.fonts.FontCatalog
import com.imaboli.widgeon.fonts.FontGroup
import com.imaboli.widgeon.market.Asset
import com.imaboli.widgeon.render.BackShape
import com.imaboli.widgeon.render.Designs
import com.imaboli.widgeon.render.Palettes
import com.imaboli.widgeon.render.Topic
import com.imaboli.widgeon.render.WidgetStyle
import com.imaboli.widgeon.ui.theme.LocalAnimate
import com.imaboli.widgeon.widget.WidgetSize
import java.util.Calendar
import java.util.GregorianCalendar

/**
 * Edits one widget style. The preview stays pinned above the scrolling options.
 * [sizes] is empty when the widget already exists on the home screen and its size is fixed.
 */
@Composable
fun EditorScreen(
    initial: WidgetStyle,
    sizes: List<WidgetSize>,
    fixedSize: WidgetSize,
    actionLabel: String,
    onBack: () -> Unit,
    onDone: (WidgetStyle, WidgetSize) -> Unit,
    modifier: Modifier = Modifier,
) {
    // Saved as JSON so edits survive rotation.
    var json by rememberSaveable { mutableStateOf(initial.toJson()) }
    val style = WidgetStyle.fromJson(json) ?: initial
    val update = { next: WidgetStyle -> json = next.toJson() }
    var size by rememberSaveable { mutableStateOf(if (sizes.isEmpty()) fixedSize else sizes.first()) }
    val design = Designs.get(style.designId)
    val animate = LocalAnimate.current

    Column(modifier.fillMaxSize().imePadding()) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 8.dp)) {
            IconButton(onClick = onBack) { Icon(painterResource(R.drawable.ic_back), "Back") }
            Text(design.title, style = MaterialTheme.typography.headlineSmall)
        }
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp)
                .panel()
                .height(228.dp)
                .padding(12.dp)
                .animateContentSize(if (animate) spring() else snap()),
        ) {
            val width = when (size) {
                WidgetSize.SMALL -> Modifier.size(180.dp)
                WidgetSize.LARGE -> Modifier.size(204.dp)
                else -> Modifier.fillMaxWidth().heightIn(max = 204.dp)
            }
            WidgetPreview(style, size, width.popOnChange(listOf(style.designId, style.paletteId, style.fontId, style.shape, style.pattern, size)), "${design.title} preview")
        }

        var tab by rememberSaveable { mutableStateOf(EditorTab.DESIGN) }
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(horizontal = 20.dp),
            modifier = Modifier.padding(bottom = 8.dp),
        ) {
            items(EditorTab.values().toList()) { PillChip(it.title, it == tab) { tab = it } }
        }
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            // A new scroll state per tab, so every tab opens at its top.
            modifier = Modifier.weight(1f).verticalScroll(remember(tab) { ScrollState(0) }).padding(horizontal = 20.dp),
        ) {
            when (tab) {
                EditorTab.DESIGN -> DesignTab(design, style, sizes, size, { size = it }, update)
                EditorTab.COLORS -> ColorsTab(style, update)
                EditorTab.TEXT -> TextTab(design, style, update)
                EditorTab.BACKGROUND -> BackgroundTab(style, update)
                EditorTab.ACTIONS -> ActionsTab(design, style, update)
            }
        }

        PrimaryButton(actionLabel, Modifier.fillMaxWidth().padding(20.dp)) { onDone(style, size) }
    }
}

private enum class EditorTab(val title: String) {
    DESIGN("Design"),
    COLORS("Colors"),
    TEXT("Text"),
    BACKGROUND("Background"),
    ACTIONS("Tap and more"),
}

@Composable
private fun DesignTab(
    design: Design,
    style: WidgetStyle,
    sizes: List<WidgetSize>,
    size: WidgetSize,
    onSize: (WidgetSize) -> Unit,
    update: (WidgetStyle) -> Unit,
) {
    if (sizes.size > 1) {
        Section("Size") {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(sizes) { PillChip(it.label, it == size) { onSize(it) } }
            }
        }
    }
    Section("Design") {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(Designs.of(design.topic)) {
                PillChip(it.title, it.id == design.id) { update(style.copy(designId = it.id)) }
            }
        }
    }
    Section("Content size") {
        Slider(
            value = style.contentScale,
            onValueChange = { update(style.copy(contentScale = it)) },
            valueRange = 0.7f..1.15f,
            modifier = Modifier.semantics { contentDescription = "Content size" },
        )
    }
    if (design.topic == Topic.COUNTDOWN) DateButton(style, update)
    if (design.topic == Topic.PRICE) AssetPicker(style, update)
    if (design.topic == Topic.USAGE) UsageAccess()
    if (design.topic == Topic.COUNTER) {
        Section("Daily goal: ${style.goal}") {
            Slider(
                value = style.goal.toFloat(),
                onValueChange = { update(style.copy(goal = it.toInt())) },
                valueRange = 1f..30f,
                modifier = Modifier.semantics { contentDescription = "Daily goal" },
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AssetPicker(style: WidgetStyle, update: (WidgetStyle) -> Unit) {
    val picked = style.assets.split(',').filter { it.isNotEmpty() }
    Section("Prices to show, in the order you pick them") {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            PillChip("Design's list", picked.isEmpty()) { update(style.copy(assets = "")) }
            Asset.values().forEach { asset ->
                PillChip(asset.title, asset.name in picked) {
                    val next = if (asset.name in picked) picked - asset.name else (picked + asset.name).takeLast(6)
                    update(style.copy(assets = next.joinToString(",")))
                }
            }
        }
        Text(
            "Prices come from tgju.org. Tap the widget to update it now.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun UsageAccess() {
    val context = LocalContext.current
    var allowed by remember { mutableStateOf(Usage.allowed(context)) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { allowed = Usage.allowed(context) }
    if (!allowed) {
        Section("Usage access is off") {
            Text("The preview shows sample numbers. Allow usage access so the widget can count your app hours. They stay on your phone.")
            SecondaryButton("Allow usage access", Modifier.fillMaxWidth()) {
                runCatching { context.startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)) }
            }
        }
    }
}

@Composable
private fun ColorsTab(style: WidgetStyle, update: (WidgetStyle) -> Unit) {
    Section("Palette") {
        PaletteRow(style.paletteId) { update(style.copy(paletteId = it, inkColor = 0, accentColor = 0)) }
    }
    Section("Text color") { ColorRow(style.inkColor) { update(style.copy(inkColor = it)) } }
    Section("Highlight color") { ColorRow(style.accentColor) { update(style.copy(accentColor = it)) } }
}

@Composable
private fun TextTab(design: Design, style: WidgetStyle, update: (WidgetStyle) -> Unit) {
    if (design.topic == Topic.TEXT || design.topic == Topic.SHAPE || design.topic == Topic.COUNTDOWN || design.topic == Topic.GREETING ||
        design.topic == Topic.NOTE || design.topic == Topic.COUNTER
    ) {
        OutlinedTextField(
            value = style.text,
            onValueChange = { update(style.copy(text = it.take(240))) },
            shape = TileShape,
            label = {
                Text(
                    when (design.topic) {
                        Topic.COUNTDOWN -> "Occasion (e.g. until my birthday)"
                        Topic.GREETING -> "Your name"
                        Topic.NOTE -> "Your note, one item per line"
                        Topic.COUNTER -> "What are you counting?"
                        else -> "Your text"
                    },
                )
            },
            supportingText = {
                Text(
                    if (design.topic == Topic.NOTE) "Start a line with x and a space to tick it off"
                    else "Leave empty to show the suggested text",
                )
            },
            modifier = Modifier.fillMaxWidth(),
        )
    }
    Section("Font") { FontPicker(style, update) }
    Toggle("Text shadow", style.textShadow) { update(style.copy(textShadow = it)) }
    Toggle("Persian digits", style.persianDigits) { update(style.copy(persianDigits = it)) }
}

@Composable
private fun BackgroundTab(style: WidgetStyle, update: (WidgetStyle) -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var failed by remember { mutableStateOf(false) }
    val latest by rememberUpdatedState(style)
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            scope.launch {
                val name = withContext(Dispatchers.IO) { Photos.save(context, uri) }
                failed = name == null
                if (name != null) {
                    val shape = if (latest.shape == BackShape.NONE) BackShape.ROUNDED else latest.shape
                    update(latest.copy(photo = name, shape = shape))
                }
            }
        }
    }
    Section("Shape") {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(BackShape.values().toList()) {
                PillChip(it.title, it == style.shape) { update(style.copy(shape = it)) }
            }
        }
    }
    SecondaryButton(if (style.photo.isEmpty()) "Use a photo" else "Change photo", Modifier.fillMaxWidth()) {
        picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
    }
    if (failed) Text("That image could not be opened. Pick another one.", color = MaterialTheme.colorScheme.error)
    if (style.photo.isNotEmpty()) {
        Section("Photo dimming") {
            Slider(
                value = style.photoDim,
                onValueChange = { update(style.copy(photoDim = it)) },
                valueRange = 0f..0.8f,
                modifier = Modifier.semantics { contentDescription = "Photo dimming" },
            )
        }
        SecondaryButton("Remove photo", Modifier.fillMaxWidth()) { update(style.copy(photo = "")) }
    }
    if (style.shape != BackShape.NONE) {
        Section("Pattern") {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(BackPattern.values().toList()) {
                    PillChip(it.title, it == style.pattern) { update(style.copy(pattern = it)) }
                }
            }
        }
        Section("Opacity") {
            Slider(
                value = style.opacity,
                onValueChange = { update(style.copy(opacity = it)) },
                valueRange = 0.2f..1f,
                modifier = Modifier.semantics { contentDescription = "Background opacity" },
            )
        }
    }
    Toggle("Border", style.border) { update(style.copy(border = it)) }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ActionsTab(design: Design, style: WidgetStyle, update: (WidgetStyle) -> Unit) {
    Section("When tapped on the home screen") {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            TapAction.values().filter { it != TapAction.COUNT || design.topic == Topic.COUNTER }.forEach { PillChip(it.title, it == style.tap) { update(style.copy(tap = it)) } }
        }
        if (style.tap != TapAction.EDIT) {
            Text(
                "To edit it later, long-press the widget or open My widgets.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
    if (design.topic in listOf(Topic.CLOCK, Topic.WORLD, Topic.DEVICE, Topic.GREETING)) {
        Toggle("24-hour clock", style.use24h) { update(style.copy(use24h = it)) }
    }
    if (design.topic in listOf(Topic.CLOCK, Topic.CALENDAR, Topic.PROGRESS, Topic.GREETING)) {
        Toggle("Persian (Jalali) calendar", style.jalali) { update(style.copy(jalali = it)) }
    }
    SecondaryButton("Reset look", Modifier.fillMaxWidth()) {
        update(WidgetStyle(designId = style.designId, text = style.text, targetMillis = style.targetMillis))
    }
}

/** "Palette" keeps the palette's own colour; the swatches override it. */
@Composable
private fun ColorRow(selectedColor: Int, onPick: (Int) -> Unit) {
    val colors = listOf(
        "White" to 0xFFFFFFFF, "Black" to 0xFF101014, "Gold" to 0xFFFFC94D, "Orange" to 0xFFFF8A4C,
        "Red" to 0xFFFF5C6C, "Pink" to 0xFFFF7AC8, "Purple" to 0xFFB79CFF, "Blue" to 0xFF5CB8FF,
        "Cyan" to 0xFF6FFFF3, "Green" to 0xFF8CE86B,
    )
    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
        item { PillChip("Palette", selectedColor == 0) { onPick(0) } }
        items(colors) { (name, value) ->
            val argb = value.toInt()
            val isSelected = argb == selectedColor
            Box(
                Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(Color(argb))
                    .border(
                        if (isSelected) 4.dp else 1.dp,
                        if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                        CircleShape,
                    )
                    .bouncyClick { onPick(argb) }
                    .semantics { contentDescription = name; selected = isSelected },
            )
        }
    }
}

@Composable
private fun Section(title: String, content: @Composable () -> Unit) {
    Panel(title) { content() }
}

@Composable
private fun PaletteRow(selectedId: String, onPick: (String) -> Unit) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        items(Palettes.all) { palette ->
            val isSelected = palette.id == selectedId
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(Color(palette.start), Color(palette.end))))
                    .border(
                        if (isSelected) 3.dp else 1.dp,
                        if (isSelected) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.outline,
                        CircleShape,
                    )
                    .bouncyClick { onPick(palette.id) }
                    .semantics { contentDescription = palette.title; selected = isSelected },
            ) {
                Box(Modifier.size(18.dp).background(Color(palette.accent), CircleShape))
            }
        }
    }
}

@Composable
private fun FontPicker(style: WidgetStyle, update: (WidgetStyle) -> Unit) {
    val context = LocalContext.current
    var group by rememberSaveable { mutableStateOf(FontCatalog.get(style.fontId).group) }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(FontGroup.values().toList()) {
                PillChip(it.title, it == group) { group = it }
            }
        }
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(FontCatalog.all.filter { it.group == group }, key = { it.id }) { font ->
                val isSelected = font.id == style.fontId
                Surface(
                    shape = TileShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    border = if (isSelected) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null,
                    modifier = Modifier
                        .bouncyClick {
                            // Latin-only fonts cannot draw Persian digits, so switch them off.
                            update(style.copy(fontId = font.id, persianDigits = style.persianDigits && font.group.persian))
                        }
                        .semantics { selected = isSelected },
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(12.dp)) {
                        Text(
                            "Ag 12",
                            style = MaterialTheme.typography.titleLarge.copy(fontFamily = rememberFontFamily(context, font.id)),
                        )
                        Text(font.label, style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }
    }
}

@Composable
private fun DateButton(style: WidgetStyle, update: (WidgetStyle) -> Unit) {
    val context = LocalContext.current
    val current = GregorianCalendar().apply { if (style.targetMillis > 0) timeInMillis = style.targetMillis }
    SecondaryButton(
        if (style.targetMillis > 0) "Change the date" else "Pick a date (default: Nowruz)",
        Modifier.fillMaxWidth(),
    ) {
            DatePickerDialog(
                context,
                { _, year, month, day -> update(style.copy(targetMillis = GregorianCalendar(year, month, day).timeInMillis)) },
                current.get(Calendar.YEAR),
                current.get(Calendar.MONTH),
                current.get(Calendar.DAY_OF_MONTH),
            ).show()
    }
}
