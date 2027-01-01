package com.imaboli.widgeon.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.imaboli.widgeon.render.Design
import com.imaboli.widgeon.widget.WidgetSize

/** The little wallpaper a widget sits on: a soft glow in the category colour over a dot grid. */
internal fun Modifier.stage(color: Color, dot: Color): Modifier = clip(TileShape)
    .background(Brush.linearGradient(listOf(color.copy(alpha = 0.34f), color.copy(alpha = 0.06f))))
    .drawBehind {
        val step = 14.dp.toPx()
        var y = step / 2
        while (y < size.height) {
            var x = step / 2
            while (x < size.width) {
                drawCircle(dot, 1.dp.toPx(), Offset(x, y))
                x += step
            }
            y += step
        }
    }

/** One design in its own box, with the widget centred on its stage. */
@Composable
fun DesignCard(
    design: Design,
    settings: AppSettings,
    modifier: Modifier = Modifier,
    size: WidgetSize = WidgetSize.SMALL,
    showName: Boolean = true,
    onOpen: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val wide = size != WidgetSize.SMALL
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .bouncyClick("Customize ${design.title}", PanelShape, onOpen)
            .panel()
            .padding(10.dp),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(if (wide) 1.9f else 1f)
                .stage(design.topic.look.color, colors.onBackground.copy(alpha = 0.12f))
                .padding(if (wide) 18.dp else 14.dp),
        ) {
            WidgetPreview(
                settings.newStyle(design),
                size,
                Modifier.fillMaxWidth().floating(settings.floatingWidgets, design.id.hashCode()),
                if (showName) null else design.title,
            )
        }
        if (showName) {
            Text(
                design.title,
                style = MaterialTheme.typography.labelLarge,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 10.dp, bottom = 2.dp),
            )
        }
    }
}
