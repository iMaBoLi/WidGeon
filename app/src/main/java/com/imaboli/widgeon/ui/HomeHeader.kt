package com.imaboli.widgeon.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.imaboli.widgeon.ui.theme.LocalAnimate
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.sin

private const val NAME = "WidGeon"

/** Progress of the one-off entrance, hoisted so that scrolling the list does not replay it. */
class HeaderIntro(start: Float) {
    val tiles = List(3) { Animatable(start) }
    val letters = List(NAME.length) { Animatable(start) }
}

@Composable
fun rememberHeaderIntro(): HeaderIntro {
    val animate = LocalAnimate.current
    val intro = remember { HeaderIntro(if (animate) 0f else 1f) }
    LaunchedEffect(Unit) {
        intro.tiles.forEachIndexed { i, tile ->
            launch {
                delay(i * 130L)
                tile.animateTo(1f, spring(0.55f, 170f))
            }
        }
        intro.letters.forEachIndexed { i, letter ->
            launch {
                delay(320L + i * 70L)
                letter.animateTo(1f, spring(0.5f, 260f))
            }
        }
    }
    return intro
}

/** Loops from 0 to 1 while motion is allowed and stays at 0 otherwise. */
@Composable
private fun loop(millis: Int): State<Float> {
    if (!LocalAnimate.current) return remember { mutableStateOf(0f) }
    return rememberInfiniteTransition(label = "header").animateFloat(
        0f,
        1f,
        infiniteRepeatable(tween(millis, easing = LinearEasing), RepeatMode.Restart),
        label = "loop",
    )
}

/**
 * The app icon assembles itself from its three widget tiles, then the name drops in letter
 * by letter. Afterwards a light wave runs through the name every few seconds.
 */
@Composable
fun HomeHeader(intro: HeaderIntro, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val spin = loop(9000)
    val wave = loop(4200)
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.fillMaxWidth().padding(top = 12.dp, bottom = 4.dp).clearAndSetSemantics {
            contentDescription = NAME
            heading()
        },
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(128.dp)) {
            // A slowly turning halo behind the icon.
            Canvas(Modifier.size(128.dp)) {
                rotate(spin.value * 360f) {
                    drawCircle(
                        Brush.sweepGradient(
                            listOf(Color.Transparent, colors.primary, Color.Transparent, Color(0xFFFF7A8A), Color.Transparent),
                        ),
                        radius = size.minDimension / 2f - 3.dp.toPx(),
                        style = Stroke(3.dp.toPx(), cap = StrokeCap.Round),
                    )
                }
            }
            Canvas(Modifier.size(92.dp)) { logo(intro, spin.value) }
        }
        Row(Modifier.padding(top = 6.dp)) {
            NAME.forEachIndexed { i, char ->
                val enter = intro.letters[i]
                // The wave front travels from before the first letter to past the last one.
                val front = wave.value * (NAME.length + 8) - 3
                val glow = (1f - abs(front - i) / 2f).coerceAtLeast(0f)
                Text(
                    char.toString(),
                    style = MaterialTheme.typography.headlineLarge.copy(fontSize = 40.sp, lineHeight = 52.sp),
                    color = lerp(colors.onBackground, colors.primary, glow),
                    modifier = Modifier.graphicsLayer {
                        alpha = enter.value.coerceIn(0f, 1f)
                        translationY = (1f - enter.value) * -30.dp.toPx() - sin(glow * 1.57f) * 5.dp.toPx()
                        scaleX = 0.6f + 0.4f * enter.value
                        scaleY = 0.6f + 0.4f * enter.value
                    },
                )
            }
        }
    }
}

/** The launcher icon on its own 108-unit grid, with each tile flying in from its side. */
private fun DrawScope.logo(intro: HeaderIntro, spin: Float) {
    val unit = size.minDimension / 90f
    scale(unit, unit, Offset.Zero) {
        translate(-9f, -9f) {
            val board = intro.tiles[0].value.coerceIn(0f, 1f)
            drawRoundRect(
                Brush.linearGradient(listOf(Color(0xFF6C4CF1), Color(0xFF17123A)), Offset(9f, 9f), Offset(99f, 99f)),
                Offset(9f, 9f),
                Size(90f, 90f),
                CornerRadius(26f, 26f),
                alpha = board,
            )
            // Clock tile, from the top left.
            val clock = intro.tiles[0].value
            translate((clock - 1f) * 40f, (clock - 1f) * 30f) {
                val center = Offset(41.5f, 41.5f)
                drawCircle(Color.White, 11.5f, center, alpha = clock.coerceIn(0f, 1f))
                rotate(spin * 360f, center) {
                    drawLine(Color(0xFF241A5E), center, Offset(41.5f, 34f), 2.8f, StrokeCap.Round)
                }
                drawLine(Color(0xFF241A5E), center, Offset(46.5f, 44.5f), 2.8f, StrokeCap.Round)
            }
            // Spark tile, from the top right.
            val spark = intro.tiles[1].value
            translate((1f - spark) * 40f, (spark - 1f) * 30f) {
                drawRoundRect(
                    Color(0xFF5BE8C0),
                    Offset(55f, 30f),
                    Size(23f, 23f),
                    CornerRadius(8f, 8f),
                    alpha = spark.coerceIn(0f, 1f),
                )
                rotate(spin * 720f, Offset(66.5f, 41.5f)) {
                    val star = Path().apply {
                        moveTo(66.5f, 34.5f)
                        quadraticTo(67.5f, 40.5f, 73.5f, 41.5f)
                        quadraticTo(67.5f, 42.5f, 66.5f, 48.5f)
                        quadraticTo(65.5f, 42.5f, 59.5f, 41.5f)
                        quadraticTo(65.5f, 40.5f, 66.5f, 34.5f)
                    }
                    drawPath(star, Color(0xFF17123A), alpha = spark.coerceIn(0f, 1f))
                }
            }
            // Name tile, from below.
            val bar = intro.tiles[2].value
            translate(0f, (1f - bar) * 44f) {
                drawRoundRect(
                    Brush.linearGradient(listOf(Color(0xFFFF7A8A), Color(0xFFFFC46B)), Offset(30f, 55f), Offset(78f, 78f)),
                    Offset(30f, 55f),
                    Size(48f, 23f),
                    CornerRadius(11.5f, 11.5f),
                    alpha = bar.coerceIn(0f, 1f),
                )
                val letter = Path().apply {
                    moveTo(40f, 62f)
                    lineTo(46f, 71.5f)
                    lineTo(54f, 63.5f)
                    lineTo(62f, 71.5f)
                    lineTo(68f, 62f)
                }
                drawPath(letter, Color.White, alpha = bar.coerceIn(0f, 1f), style = Stroke(4.2f, cap = StrokeCap.Round, join = StrokeJoin.Round))
            }
        }
    }
}
