package com.imaboli.widgeon.ui

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.imaboli.widgeon.render.Design
import com.imaboli.widgeon.render.Designs
import com.imaboli.widgeon.render.Topic
import com.imaboli.widgeon.ui.theme.LocalAnimate
import com.imaboli.widgeon.widget.WidgetSize
import kotlinx.coroutines.delay

@Composable
fun GalleryScreen(settings: AppSettings, onOpen: (Design) -> Unit) {
    var topic by rememberSaveable { mutableStateOf(Topic.CLOCK) }
    var intro by remember { mutableStateOf(true) }
    // The entrance plays when a topic is shown, not every time a card scrolls back into view.
    LaunchedEffect(topic) {
        intro = true
        delay(700)
        intro = false
    }
    val animate = LocalAnimate.current

    Column(Modifier.fillMaxSize()) {
        Text(
            "Widgets",
            style = MaterialTheme.typography.headlineLarge,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(Topic.values().toList()) {
                FilterChip(selected = it == topic, onClick = { topic = it }, label = { Text(it.title) })
            }
        }
        Crossfade(topic, animationSpec = if (animate) tween(220) else snap(), label = "topic") { shown ->
            LazyVerticalGrid(
                columns = GridCells.Adaptive(150.dp),
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                val designs = Designs.of(shown)
                item(span = { GridItemSpan(maxLineSpan) }) {
                    val first = designs.first()
                    WidgetPreview(
                        settings.newStyle(first),
                        WidgetSize.WIDE,
                        Modifier.fillMaxWidth().settleIn(0, intro).bouncyClick("Customize ${first.title}") { onOpen(first) },
                        first.title,
                    )
                }
                itemsIndexed(designs, key = { _, design -> design.id }) { index, design ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.settleIn(index + 1, intro).bouncyClick("Customize ${design.title}") { onOpen(design) },
                    ) {
                        WidgetPreview(settings.newStyle(design), WidgetSize.SMALL, Modifier.fillMaxWidth())
                        Text(
                            design.title,
                            style = MaterialTheme.typography.labelLarge,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(top = 8.dp),
                        )
                    }
                }
            }
        }
    }
}
