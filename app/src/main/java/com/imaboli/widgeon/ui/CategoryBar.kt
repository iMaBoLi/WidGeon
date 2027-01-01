package com.imaboli.widgeon.ui

import androidx.annotation.DrawableRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.imaboli.widgeon.R
import com.imaboli.widgeon.render.Designs
import com.imaboli.widgeon.render.Topic
import com.imaboli.widgeon.ui.theme.LocalAnimate

/** How a category looks in the app: its icon and the colour that identifies it. */
data class TopicLook(@DrawableRes val icon: Int, val color: Color)

val Topic.look: TopicLook
    get() = when (this) {
        Topic.CLOCK -> TopicLook(R.drawable.ic_cat_clock, Color(0xFF9D8CFF))
        Topic.CALENDAR -> TopicLook(R.drawable.ic_cat_calendar, Color(0xFFFF8F8F))
        Topic.TEXT -> TopicLook(R.drawable.ic_cat_quote, Color(0xFFFFC46B))
        Topic.SHAPE -> TopicLook(R.drawable.ic_cat_shape, Color(0xFFFF8AD0))
        Topic.BATTERY -> TopicLook(R.drawable.ic_cat_battery, Color(0xFF7EE38F))
        Topic.COUNTDOWN -> TopicLook(R.drawable.ic_cat_countdown, Color(0xFF5FD4F4))
        Topic.MOON -> TopicLook(R.drawable.ic_cat_moon, Color(0xFFB8C4FF))
        Topic.WORLD -> TopicLook(R.drawable.ic_cat_world, Color(0xFF6FE3D6))
        Topic.PROGRESS -> TopicLook(R.drawable.ic_cat_progress, Color(0xFFFFA878))
        Topic.DEVICE -> TopicLook(R.drawable.ic_cat_device, Color(0xFFC5E86C))
        Topic.GREETING -> TopicLook(R.drawable.ic_cat_greeting, Color(0xFFFFE27A))
        Topic.NOTE -> TopicLook(R.drawable.ic_cat_note, Color(0xFFFFD88A))
        Topic.COUNTER -> TopicLook(R.drawable.ic_cat_counter, Color(0xFF7FD8FF))
        Topic.PRICE -> TopicLook(R.drawable.ic_cat_price, Color(0xFFFFD45C))
        Topic.USAGE -> TopicLook(R.drawable.ic_cat_usage, Color(0xFFA78BFA))
    }

/** Dark ink that reads on every category colour. */
private val OnCategory = Color(0xFF17123A)

@Composable
fun CategoryBar(selected: Topic, onSelect: (Topic) -> Unit, modifier: Modifier = Modifier) {
    val state = rememberLazyListState()
    // Keep the chosen category in view, with its neighbour before it still showing.
    LaunchedEffect(selected) { state.animateScrollToItem((selected.ordinal - 1).coerceAtLeast(0)) }
    LazyRow(
        state = state,
        modifier = modifier,
        contentPadding = PaddingValues(vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        items(Topic.values().toList()) { CategoryTile(it, it == selected) { onSelect(it) } }
    }
}

@Composable
private fun CategoryTile(topic: Topic, isSelected: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val animate = LocalAnimate.current
    val look = topic.look
    val width by animateDpAsState(
        if (isSelected) 116.dp else 88.dp,
        if (animate) spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMediumLow) else snap(),
        label = "width",
    )
    val fill by animateColorAsState(
        if (isSelected) look.color else colors.surfaceContainerHigh,
        if (animate) tween(280) else snap(),
        label = "fill",
    )
    val turn by animateFloatAsState(
        if (isSelected) 360f else 0f,
        if (animate) spring(0.6f, 90f) else snap(),
        label = "turn",
    )
    val text = if (isSelected) OnCategory else colors.onBackground
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .width(width.coerceAtLeast(80.dp))
            .height(108.dp)
            .bouncyClick(shape = TileShape, onClick = onClick)
            .background(Brush.verticalGradient(listOf(fill, fill.copy(alpha = 0.82f))), TileShape)
            .border(1.dp, if (isSelected) Color.White.copy(alpha = 0.5f) else look.color.copy(alpha = 0.35f), TileShape)
            .semantics { selected = isSelected; role = Role.Tab }
            .padding(horizontal = 6.dp),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(44.dp)
                .background(if (isSelected) Color.White.copy(alpha = 0.65f) else look.color, CircleShape),
        ) {
            Icon(
                painterResource(look.icon),
                null,
                tint = OnCategory,
                modifier = Modifier.size(24.dp).graphicsLayer { rotationZ = turn },
            )
        }
        Text(
            topic.title,
            style = MaterialTheme.typography.labelLarge,
            color = text,
            maxLines = 1,
            modifier = Modifier.padding(top = 6.dp),
        )
        Text("${Designs.of(topic).size} designs", style = MaterialTheme.typography.labelSmall, color = text, maxLines = 1)
    }
}
