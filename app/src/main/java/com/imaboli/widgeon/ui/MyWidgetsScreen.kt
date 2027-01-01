package com.imaboli.widgeon.ui

import android.appwidget.AppWidgetManager
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.imaboli.widgeon.fonts.FontCatalog
import com.imaboli.widgeon.render.Designs
import com.imaboli.widgeon.render.Palettes
import com.imaboli.widgeon.render.Topic
import com.imaboli.widgeon.render.WidgetStyle
import com.imaboli.widgeon.widget.Counter
import com.imaboli.widgeon.widget.Pinning
import com.imaboli.widgeon.widget.StyleStore
import com.imaboli.widgeon.widget.WidgetKind
import com.imaboli.widgeon.widget.WidgetSize
import com.imaboli.widgeon.widget.WidgetUpdater

private data class Placed(val id: Int, val kind: WidgetKind, val style: WidgetStyle, val count: Int)

/** The user's shelf: every widget on the home screen, live, with its actions under it. */
@Composable
fun MyWidgetsScreen(settings: AppSettings, onBrowse: () -> Unit) {
    val context = LocalContext.current
    // Reload after returning from the editor or the launcher, and after a change made here.
    var version by remember { mutableIntStateOf(0) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { version++ }
    val widgets = remember(version) {
        val manager = AppWidgetManager.getInstance(context)
        WidgetUpdater.widgetIds(context).mapNotNull { id ->
            val kind = manager.getAppWidgetInfo(id)?.let { WidgetKind.of(it.provider.className) } ?: return@mapNotNull null
            val style = StyleStore.load(context, id) ?: settings.newStyle(Designs.of(kind.topic).first())
            Placed(id, kind, style, Counter.get(context, id))
        }
    }
    var filter by rememberSaveable { mutableStateOf<Topic?>(null) }
    val topics = widgets.map { it.kind.topic }.distinct()
    val active = filter?.takeIf { it in topics }
    val shown = widgets.filter { active == null || it.kind.topic == active }
    // The look each widget had before its last shuffle.
    val undo = remember { mutableStateMapOf<Int, WidgetStyle>() }

    fun save(id: Int, style: WidgetStyle) {
        StyleStore.save(context, id, style)
        WidgetUpdater.update(context, id)
        version++
    }

    if (widgets.isEmpty()) {
        Column(Modifier.fillMaxSize().padding(bottom = LocalBottomSpace.current)) {
            ScreenHeader("My widgets")
            EmptyShelf(settings, onBrowse)
        }
        return
    }

    LazyVerticalGrid(
        columns = GridCells.Adaptive(300.dp),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = LocalBottomSpace.current),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ScreenHeader(
                    "My widgets",
                    if (widgets.size == 1) "1 widget on your home screen" else "${widgets.size} widgets on your home screen",
                )
                if (topics.size > 1) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item { PillChip("All", active == null) { filter = null } }
                        items(topics) { topic -> PillChip(topic.title, topic == active) { filter = topic } }
                    }
                }
            }
        }
        items(shown, key = { it.id }) { widget ->
            ShelfCard(
                settings = settings,
                widget = widget,
                canUndo = widget.id in undo,
                onEdit = {
                    undo.remove(widget.id)
                    context.startActivity(
                        Intent(context, ConfigActivity::class.java)
                            .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widget.id),
                    )
                },
                onCopy = {
                    if (!Pinning.pin(context, widget.kind, widget.style)) {
                        Toast.makeText(context, "Your launcher cannot add widgets from apps. Add it from the home screen.", Toast.LENGTH_LONG).show()
                    }
                },
                onShuffle = {
                    undo.getOrPut(widget.id) { widget.style }
                    val font = FontCatalog.all.filter { !widget.style.persianDigits || it.group.persian }.random()
                    save(
                        widget.id,
                        widget.style.copy(paletteId = Palettes.all.filter { it.id != widget.style.paletteId }.random().id, fontId = font.id),
                    )
                },
                onUndo = { undo.remove(widget.id)?.let { save(widget.id, it) } },
                onZero = {
                    Counter.set(context, widget.id, 0)
                    WidgetUpdater.update(context, widget.id)
                    version++
                },
            )
        }
    }
}

@Composable
private fun ShelfCard(
    settings: AppSettings,
    widget: Placed,
    canUndo: Boolean,
    onEdit: () -> Unit,
    onCopy: () -> Unit,
    onShuffle: () -> Unit,
    onUndo: () -> Unit,
    onZero: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val design = Designs.get(widget.style.designId)
    val size = widget.kind.size
    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxWidth().panel().padding(12.dp),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1.55f)
                .bouncyClick("Edit ${design.title}", TileShape, onEdit)
                .stage(design.topic.look.color, colors.onBackground.copy(alpha = 0.12f))
                .padding(16.dp),
        ) {
            // Square sizes are limited by the height of the stage, wide ones by its width.
            val fraction = if (size == WidgetSize.SMALL || size == WidgetSize.LARGE) 0.62f else 1f
            WidgetPreview(widget.style, size, Modifier.fillMaxWidth(fraction), "${design.title} preview", widget.count)
        }
        Column(Modifier.padding(horizontal = 6.dp)) {
            Text(design.title, style = MaterialTheme.typography.titleMedium)
            Text(
                "${design.topic.title}, ${size.label}",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant,
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PrimaryButton("Edit", Modifier.weight(1f), onEdit)
            SecondaryButton("Add copy", Modifier.weight(1f), onCopy)
        }
        Row(horizontalArrangement = Arrangement.Center, modifier = Modifier.fillMaxWidth()) {
            TextButton(onClick = onShuffle) { Text("Shuffle look") }
            if (canUndo) TextButton(onClick = onUndo) { Text("Undo shuffle") }
            if (design.topic == Topic.COUNTER && widget.count > 0) TextButton(onClick = onZero) { Text("Reset count") }
        }
    }
}

@Composable
private fun EmptyShelf(settings: AppSettings, onBrowse: () -> Unit) {
    val design = Designs.of(Topic.CLOCK).first()
    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxSize().padding(32.dp),
    ) {
        WidgetPreview(
            settings.newStyle(design),
            WidgetSize.SMALL,
            Modifier.fillMaxWidth(0.5f).floating(settings.floatingWidgets, 1),
        )
        Text("Your home screen has no widgets yet", style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
        Text(
            "Pick a design, change its look and tap Add to home screen.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        PrimaryButton("Choose a widget", onClick = onBrowse)
    }
}
