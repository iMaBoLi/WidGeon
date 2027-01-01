package com.imaboli.widgeon.ui

import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.imaboli.widgeon.BuildConfig
import com.imaboli.widgeon.render.Palettes
import com.imaboli.widgeon.widget.WidgetUpdater

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(settings: AppSettings) {
    val context = LocalContext.current
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 8.dp),
    ) {
        Text("Settings", style = MaterialTheme.typography.headlineLarge)
        Text("App theme", style = MaterialTheme.typography.titleMedium)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            ThemeSwatch("Auto", Color(0xFF0B2027), Color(0xFFF5F8F9), settings.theme == SYSTEM_THEME) {
                settings.theme = SYSTEM_THEME
            }
            Palettes.all.forEach {
                ThemeSwatch(it.title, Color(it.start), Color(it.accent), settings.theme == it.id) {
                    settings.theme = it.id
                }
            }
        }

        Text("Motion and display", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 12.dp))
        Toggle("Animations", settings.motion) { settings.motion = it }
        Text("Defaults for new widgets", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 12.dp))
        Toggle("Persian digits", settings.persianDigits) { settings.persianDigits = it }
        Toggle("24-hour clock", settings.use24h) { settings.use24h = it }
        Toggle("Persian (Jalali) calendar", settings.jalali) { settings.jalali = it }

        Text("If widget clocks fall behind", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 12.dp))
        Text(
            "Some phones stop apps in the background. In the app settings, remove the battery restriction and turn on Autostart if your phone has it.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        OutlinedButton(
            onClick = {
                val page = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${context.packageName}"))
                context.startActivity(page)
            },
            modifier = Modifier.heightIn(min = 48.dp),
        ) { Text("Open app settings") }
        OutlinedButton(onClick = { WidgetUpdater.updateAll(context) }, modifier = Modifier.heightIn(min = 48.dp)) {
            Text("Refresh all widgets")
        }

        Text(
            "Widgeon version ${BuildConfig.VERSION_NAME}",
            style = MaterialTheme.typography.bodySmall,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
        )
    }
}

@Composable
private fun ThemeSwatch(title: String, base: Color, accent: Color, isSelected: Boolean, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.size(width = 76.dp, height = 88.dp).bouncyClick(onClick = onClick).semantics { selected = isSelected },
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(52.dp)
                .background(base, CircleShape)
                .border(
                    if (isSelected) 4.dp else 1.dp,
                    if (isSelected) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.outline,
                    CircleShape,
                ),
        ) {
            Box(Modifier.size(20.dp).background(accent, CircleShape))
        }
        Text(title, style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.Center, maxLines = 2)
    }
}
