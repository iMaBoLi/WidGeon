package com.imaboli.widgeon.ui

import android.view.HapticFeedbackConstants
import androidx.annotation.DrawableRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDp
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.updateTransition
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.imaboli.widgeon.ui.theme.LocalAnimate

class NavItem(val title: String, @DrawableRes val icon: Int)

/**
 * A rounded bar that floats over the content. The highlight stretches towards the tapped
 * tab like a drop of liquid: its leading edge moves faster than its trailing edge.
 */
@Composable
fun FloatingNavBar(
    items: List<NavItem>,
    selected: Int,
    haptics: Boolean,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val animate = LocalAnimate.current
    val view = LocalView.current
    BoxWithConstraints(
        modifier
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .widthIn(max = 480.dp)
            .fillMaxWidth()
            .height(74.dp)
            .shadow(20.dp, ControlShape)
            .clip(ControlShape)
            .background(colors.surfaceContainerHigh)
            .border(1.dp, colors.onBackground.copy(alpha = 0.14f), ControlShape)
            .padding(6.dp),
    ) {
        val slot = maxWidth / items.size
        val transition = updateTransition(selected, label = "tab")
        val left by transition.animateDp(
            transitionSpec = {
                if (!animate) snap() else spring(0.72f, if (targetState > initialState) 180f else 650f)
            },
            label = "left",
        ) { slot * it }
        val right by transition.animateDp(
            transitionSpec = {
                if (!animate) snap() else spring(0.72f, if (targetState > initialState) 650f else 180f)
            },
            label = "right",
        ) { slot * (it + 1) }

        Box(
            Modifier
                .offset(x = left)
                .width((right - left).coerceAtLeast(0.dp))
                .fillMaxHeight()
                .background(Brush.linearGradient(listOf(colors.primary, colors.secondary)), ControlShape),
        )
        Row(Modifier.fillMaxWidth().fillMaxHeight()) {
            items.forEachIndexed { index, item ->
                NavSlot(
                    item,
                    index == selected,
                    Modifier.weight(1f).fillMaxHeight(),
                ) {
                    if (haptics) view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                    onSelect(index)
                }
            }
        }
    }
}

@Composable
private fun NavSlot(item: NavItem, isSelected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val animate = LocalAnimate.current
    val tint by animateColorAsState(
        if (isSelected) colors.onPrimary else colors.onBackground,
        if (animate) tween(220) else snap(),
        label = "tint",
    )
    val scale by animateFloatAsState(
        if (isSelected) 1.16f else 1f,
        if (animate) spring(Spring.DampingRatioHighBouncy, Spring.StiffnessMediumLow) else snap(),
        label = "scale",
    )
    val wobble = remember { Animatable(0f) }
    // Only a change of selection wobbles, not the first time the bar appears.
    var wasSelected by remember { mutableStateOf(isSelected) }
    LaunchedEffect(isSelected) {
        val becameSelected = isSelected && !wasSelected
        wasSelected = isSelected
        if (becameSelected && animate) {
            wobble.animateTo(0f, keyframes { durationMillis = 520; -18f at 90; 14f at 200; -8f at 320; 4f at 420 })
        } else {
            wobble.snapTo(0f)
        }
    }
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier
            .clip(ControlShape)
            .selectable(
                selected = isSelected,
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.Tab,
                onClick = onClick,
            ),
    ) {
        Icon(
            painterResource(item.icon),
            null,
            tint = tint,
            modifier = Modifier.size(24.dp).graphicsLayer {
                scaleX = scale
                scaleY = scale
                rotationZ = wobble.value
            },
        )
        Text(item.title, style = MaterialTheme.typography.labelSmall, color = tint, maxLines = 1)
    }
}
