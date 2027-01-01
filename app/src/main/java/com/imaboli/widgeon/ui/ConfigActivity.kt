package com.imaboli.widgeon.ui

import android.appwidget.AppWidgetManager
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.imaboli.widgeon.render.Designs
import com.imaboli.widgeon.ui.theme.WidgeonTheme
import com.imaboli.widgeon.widget.StyleStore
import com.imaboli.widgeon.widget.TickScheduler
import com.imaboli.widgeon.widget.WidgetKind
import com.imaboli.widgeon.widget.WidgetUpdater

/** Shown when a widget is added from the launcher, and when a placed widget is tapped. */
class ConfigActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val id = intent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID)
        val result = Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id)
        // Backing out while adding a widget cancels the placement.
        setResult(RESULT_CANCELED, result)

        // The activity is exported, so accept only ids that belong to our own widgets.
        val info = AppWidgetManager.getInstance(this).getAppWidgetInfo(id)
        val kind = info?.takeIf { it.provider.packageName == packageName }
            ?.let { WidgetKind.of(it.provider.className) }
        if (kind == null) {
            finish()
            return
        }

        val settings = AppSettings.get(this)
        val initial = StyleStore.load(this, id) ?: settings.newStyle(Designs.of(kind.topic).first())

        setContent {
            WidgeonTheme(settings) {
                Surface {
                    AmbientBackground(settings.backgroundGlow)
                    EditorScreen(
                        initial = initial,
                        sizes = emptyList(),
                        fixedSize = kind.size,
                        actionLabel = "Save widget",
                        onBack = { finish() },
                        onDone = { style, _ ->
                            StyleStore.save(this, id, style)
                            WidgetUpdater.update(this, id)
                            TickScheduler.schedule(this)
                            setResult(RESULT_OK, result)
                            finish()
                        },
                        modifier = Modifier.safeDrawingPadding(),
                    )
                }
            }
        }
    }
}
