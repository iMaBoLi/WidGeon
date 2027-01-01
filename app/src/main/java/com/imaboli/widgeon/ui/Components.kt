package com.imaboli.widgeon.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.Lifecycle
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.imaboli.widgeon.market.Prices
import com.imaboli.widgeon.render.Designs
import com.imaboli.widgeon.render.Renderer
import com.imaboli.widgeon.render.Topic
import com.imaboli.widgeon.render.WidgetStyle
import com.imaboli.widgeon.ui.theme.LocalAnimate
import com.imaboli.widgeon.widget.WidgetSize
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

/** Emits the current minute so previews tick like the real widgets. */
@Composable
fun rememberMinute(): Long {
    val minute by produceState(System.currentTimeMillis() / 60_000L) {
        while (true) {
            delay(60_000L - System.currentTimeMillis() % 60_000L)
            value = System.currentTimeMillis() / 60_000L
        }
    }
    return minute
}

/** Live preview drawn by the same renderer as the home-screen widget. */
@Composable
fun WidgetPreview(
    style: WidgetStyle,
    size: WidgetSize,
    modifier: Modifier = Modifier,
    description: String? = null,
    count: Int? = null,
) {
    val context = LocalContext.current
    val density = LocalDensity.current.density
    val minute = rememberMinute()
    val market = Designs.get(style.designId).topic == Topic.PRICE
    val prices = if (market) Prices.stamp else 0L
    if (market) {
        LaunchedEffect(minute) { withContext(Dispatchers.IO) { Prices.refresh(context) } }
    }
    // Usage access is switched on in system settings, so look again on return.
    var returns by remember { mutableIntStateOf(0) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { returns++ }
    val resumed = if (Designs.get(style.designId).topic == Topic.USAGE) returns else 0
    val bitmap by produceState<ImageBitmap?>(null, style, size, minute, density, count, prices, resumed) {
        value = withContext(Dispatchers.Default) {
            Renderer.render(
                context,
                style,
                (size.widthDp * density).toInt(),
                (size.heightDp * density).toInt(),
                Renderer.readData(context).copy(count = count),
            )
                .asImageBitmap()
        }
    }
    // The box reserves the final space, so nothing jumps when the bitmap arrives.
    // The bitmap has its own dp size, so the image fills the box to stay centred in it.
    Box(modifier.aspectRatio(size.widthDp.toFloat() / size.heightDp), contentAlignment = Alignment.Center) {
        bitmap?.let { Image(it, description, Modifier.fillMaxSize(), contentScale = ContentScale.Fit) }
    }
}

/** Clickable with ripple plus a small spring "give" while pressed. */
fun Modifier.bouncyClick(label: String? = null, shape: Shape = RectangleShape, onClick: () -> Unit): Modifier = composed {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val animate = LocalAnimate.current
    val scale by animateFloatAsState(
        if (pressed && animate) 0.94f else 1f,
        spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMedium),
        label = "press",
    )
    graphicsLayer { scaleX = scale; scaleY = scale }
        .clip(shape)
        .clickable(interaction, LocalIndication.current, onClickLabel = label, role = Role.Button, onClick = onClick)
}

/** A one-off staggered entrance: items land like a flock settling on water. */
fun Modifier.settleIn(index: Int, play: Boolean): Modifier = composed {
    val animate = LocalAnimate.current && play
    val progress = remember { Animatable(if (animate) 0f else 1f) }
    LaunchedEffect(Unit) {
        if (progress.value < 1f) {
            delay(index.coerceAtMost(8) * 45L)
            progress.animateTo(1f, spring(0.62f, 220f))
        }
    }
    graphicsLayer {
        alpha = progress.value.coerceIn(0f, 1f)
        translationY = (1f - progress.value) * 56.dp.toPx()
        rotationZ = (1f - progress.value) * if (index % 2 == 0) -7f else 7f
        scaleX = 0.78f + 0.22f * progress.value
        scaleY = 0.78f + 0.22f * progress.value
    }
}
