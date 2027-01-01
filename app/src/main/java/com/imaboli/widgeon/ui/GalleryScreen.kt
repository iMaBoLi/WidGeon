package com.imaboli.widgeon.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.imaboli.widgeon.render.Design
import com.imaboli.widgeon.render.Designs
import com.imaboli.widgeon.render.Topic
import com.imaboli.widgeon.widget.WidgetSize
import kotlinx.coroutines.delay

@Composable
fun GalleryScreen(settings: AppSettings, onOpen: (Design) -> Unit) {
    var topic by rememberSaveable { mutableStateOf(settings.startTopic) }
    // The entrance plays when a topic is shown, not every time a card scrolls back into view.
    var settled by remember { mutableStateOf<Topic?>(null) }
    LaunchedEffect(topic) {
        delay(800)
        settled = topic
    }
    val intro = settled != topic
    val header = rememberHeaderIntro()
    val designs = Designs.of(topic)

    LazyVerticalGrid(
        columns = if (settings.columns == 0) GridCells.Adaptive(150.dp) else GridCells.Fixed(settings.columns),
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = LocalBottomSpace.current),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "header", span = { GridItemSpan(maxLineSpan) }) { HomeHeader(header) }
        item(key = "categories", span = { GridItemSpan(maxLineSpan) }) { CategoryBar(topic, { topic = it }) }
        item(key = "featured-$topic", span = { GridItemSpan(maxLineSpan) }) {
            val first = designs.first()
            DesignCard(
                first,
                settings,
                Modifier.fillMaxWidth().settleIn(0, intro),
                WidgetSize.WIDE,
            ) { onOpen(first) }
        }
        itemsIndexed(designs, key = { _, design -> design.id }) { index, design ->
            DesignCard(
                design,
                settings,
                Modifier.settleIn(index + 1, intro),
                // A single column is wide enough for the 4×2 shape.
                if (settings.columns == 1) WidgetSize.WIDE else WidgetSize.SMALL,
                settings.showNames,
            ) { onOpen(design) }
        }
    }
}
