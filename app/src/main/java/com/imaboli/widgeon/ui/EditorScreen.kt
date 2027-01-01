package com.imaboli.widgeon.ui

import android.app.DatePickerDialog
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
import androidx.compose.foundation.rememberScrollState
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
            WidgetPreview(style, size, width.popOnChange(listOf(style.designId, style.paletteId, style.fontId, style.shape, size)), "${design.title} preview")
        }

        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp),
        ) {
            if (sizes.size > 1) {
                Section("Size") {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(sizes) {
                            PillChip(it.label, it == size) { size = it }
                        }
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
            if (design.topic == Topic.TEXT || design.topic == Topic.SHAPE || design.topic == Topic.COUNTDOWN || design.topic == Topic.GREETING) {
                OutlinedTextField(
                    value = style.text,
                    onValueChange = { update(style.copy(text = it.take(120))) },
                    shape = TileShape,
                    label = {
                        Text(
                            when (design.topic) {
                                Topic.COUNTDOWN -> "Occasion (e.g. until my birthday)"
                                Topic.GREETING -> "Your name"
                                else -> "Your text"
                            },
                        )
                    },
                    supportingText = { Text("Leave empty to show the suggested text") },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            if (design.topic == Topic.COUNTDOWN) DateButton(style, update)
            Section("Color") { PaletteRow(style.paletteId) { update(style.copy(paletteId = it)) } }
            Section("Font") { FontPicker(style, update) }
            Section("Background shape") {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(BackShape.values().toList()) {
                        PillChip(it.title, it == style.shape) { update(style.copy(shape = it)) }
                    }
                }
            }
            if (style.shape != BackShape.NONE) {
                Section("Background opacity") {
                    Slider(
                        value = style.opacity,
                        onValueChange = { update(style.copy(opacity = it)) },
                        valueRange = 0.2f..1f,
                        modifier = Modifier.semantics { contentDescription = "Background opacity" },
                    )
                }
            }
            Toggle("Persian digits", style.persianDigits) { update(style.copy(persianDigits = it)) }
            if (design.topic in listOf(Topic.CLOCK, Topic.WORLD, Topic.DEVICE, Topic.GREETING)) Toggle("24-hour clock", style.use24h) { update(style.copy(use24h = it)) }
            if (design.topic in listOf(Topic.CLOCK, Topic.CALENDAR, Topic.PROGRESS, Topic.GREETING)) {
                Toggle("Persian (Jalali) calendar", style.jalali) { update(style.copy(jalali = it)) }
            }
        }

        PrimaryButton(actionLabel, Modifier.fillMaxWidth().padding(20.dp)) { onDone(style, size) }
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
