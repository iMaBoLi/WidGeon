package com.imaboli.widgeon.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.imaboli.widgeon.fonts.FontCatalog
import com.imaboli.widgeon.fonts.FontGroup

@Composable
fun FontsScreen(settings: AppSettings) {
    val context = LocalContext.current
    var group by rememberSaveable { mutableStateOf(FontGroup.PERSIAN_MODERN) }

    Column(Modifier.fillMaxSize()) {
        ScreenHeader("${FontCatalog.all.size} fonts", "Tap a font to make it the default for new widgets")
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(FontGroup.values().toList()) {
                PillChip(it.title, it == group) { group = it }
            }
        }
        LazyColumn(
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = LocalBottomSpace.current),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(FontCatalog.all.filter { it.group == group }, key = { it.id }) { font ->
                val isDefault = settings.defaultFont == font.id
                Column(
                    Modifier
                        .fillMaxWidth()
                        .bouncyClick(shape = PanelShape) { settings.defaultFont = if (isDefault) "" else font.id }
                        .panel(highlighted = isDefault)
                        .semantics { selected = isDefault }
                        .padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        "Still water, 12:34",
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontFamily = rememberFontFamily(context, font.id),
                            fontSize = 26.sp,
                            lineHeight = 44.sp,
                        ),
                    )
                    Text(
                        if (isDefault) "${font.label}, default" else font.label,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}
