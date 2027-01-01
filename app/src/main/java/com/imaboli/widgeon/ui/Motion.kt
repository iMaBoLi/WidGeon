package com.imaboli.widgeon.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.imaboli.widgeon.ui.theme.LocalAnimate
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** Three soft lights drifting slowly behind every screen, in the colours of the theme. */
@Composable
fun AmbientBackground(enabled: Boolean, modifier: Modifier = Modifier) {
    if (!enabled) return
    val colors = MaterialTheme.colorScheme
    val lights = listOf(colors.primary, colors.secondary, Color(0xFFFF7A8A))
    // Read while drawing, so the drift never recomposes the screen.
    val turn: State<Float>? = if (LocalAnimate.current) {
        rememberInfiniteTransition(label = "ambient").animateFloat(
            0f,
            (2 * PI).toFloat(),
            infiniteRepeatable(tween(24_000, easing = LinearEasing), RepeatMode.Restart),
            label = "turn",
        )
    } else {
        null
    }
    Canvas(modifier.fillMaxSize()) {
        lights.forEachIndexed { i, color ->
            val angle = (turn?.value ?: 0f) + i * 2.1f
            val center = Offset(
                size.width * (0.5f + 0.42f * cos(angle)),
                size.height * (0.18f + 0.32f * i + 0.08f * sin(angle * 2)),
            )
            val radius = size.width * 0.7f
            drawCircle(Brush.radialGradient(listOf(color.copy(alpha = 0.14f), Color.Transparent), center, radius), radius, center)
        }
    }
}

/** A slow bob, out of step with its neighbours, so widgets seem to float in their boxes. */
fun Modifier.floating(enabled: Boolean, seed: Int): Modifier = composed {
    if (!enabled || !LocalAnimate.current) return@composed this
    val phase by rememberInfiniteTransition(label = "float").animateFloat(
        -1f,
        1f,
        infiniteRepeatable(
            tween(2200 + (seed and 7) * 160, easing = FastOutSlowInEasing),
            RepeatMode.Reverse,
        ),
        label = "bob",
    )
    graphicsLayer {
        translationY = phase * 3.dp.toPx()
        rotationZ = phase * if (seed % 2 == 0) 0.9f else -0.9f
    }
}

/** A quick spring pop whenever [key] changes, to show that a choice took effect. */
fun Modifier.popOnChange(key: Any?): Modifier = composed {
    val animate = LocalAnimate.current
    val scale = remember { Animatable(1f) }
    LaunchedEffect(key) {
        if (animate) {
            scale.snapTo(0.9f)
            scale.animateTo(1f, spring(0.4f, 320f))
        }
    }
    graphicsLayer {
        scaleX = scale.value
        scaleY = scale.value
    }
}
