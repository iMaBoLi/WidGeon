package com.imaboli.widgeon.ui

import android.appwidget.AppWidgetManager
import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.imaboli.widgeon.render.Designs
import com.imaboli.widgeon.widget.StyleStore
import com.imaboli.widgeon.widget.WidgetKind
import com.imaboli.widgeon.widget.WidgetUpdater

/** The widgets currently on the home screen. */
@Composable
fun MyWidgetsScreen(settings: AppSettings, onBrowse: () -> Unit) {
    val context = LocalContext.current
    // Reload after returning from the editor or the launcher.
    var version by remember { mutableIntStateOf(0) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { version++ }
    val widgets = remember(version) {
        val manager = AppWidgetManager.getInstance(context)
        WidgetUpdater.widgetIds(context).mapNotNull { id ->
            val kind = manager.getAppWidgetInfo(id)?.let { WidgetKind.of(it.provider.className) } ?: return@mapNotNull null
            val style = StyleStore.load(context, id) ?: settings.newStyle(Designs.of(kind.topic).first())
            Triple(id, kind, style)
        }
    }

    Column(Modifier.fillMaxSize()) {
        Text(
            "My widgets",
            style = MaterialTheme.typography.headlineLarge,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
        )
        if (widgets.isEmpty()) {
            Column(
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxSize().padding(32.dp),
            ) {
                Text("No widgets on your home screen yet.", style = MaterialTheme.typography.bodyLarge)
                Button(onClick = onBrowse, modifier = Modifier.padding(top = 16.dp).heightIn(min = 48.dp)) {
                    Text("Choose a widget")
                }
            }
        } else {
            LazyColumn(contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
                items(widgets, key = { it.first }) { (id, kind, style) ->
                    val title = "${Designs.get(style.designId).title}, ${kind.size.label}"
                    Column(
                        Modifier.fillMaxWidth().bouncyClick("Edit $title") {
                            context.startActivity(
                                Intent(context, ConfigActivity::class.java)
                                    .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id),
                            )
                        },
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        WidgetPreview(style, kind.size, Modifier.fillMaxWidth(if (kind.size.widthDp < 200) 0.5f else 1f))
                        Text(title, style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(top = 8.dp))
                    }
                }
            }
        }
    }
}
