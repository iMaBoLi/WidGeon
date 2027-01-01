package com.imaboli.widgeon.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

/*
 * The shared building blocks. Every screen uses these, so panels, buttons,
 * chips and titles look the same everywhere.
 */

/** Three shapes only: panels, things inside panels, and controls. */
val PanelShape = RoundedCornerShape(28.dp)
val TileShape = RoundedCornerShape(20.dp)
val ControlShape: Shape = CircleShape

/** Room that scrolling screens leave at the bottom for the floating navigation bar. */
val LocalBottomSpace = compositionLocalOf { 16.dp }

/** The surface behind a card: a tonal fill with a light edge along the top. */
@Composable
fun Modifier.panel(shape: Shape = PanelShape, highlighted: Boolean = false): Modifier {
    val colors = MaterialTheme.colorScheme
    val edge = if (highlighted) {
        Brush.linearGradient(listOf(colors.primary, colors.primary.copy(alpha = 0.5f)))
    } else {
        Brush.verticalGradient(listOf(colors.onBackground.copy(alpha = 0.18f), colors.onBackground.copy(alpha = 0.04f)))
    }
    return clip(shape)
        .background(colors.surfaceContainerHigh.copy(alpha = 0.86f))
        .border(BorderStroke(if (highlighted) 2.dp else 1.dp, edge), shape)
}

/** A titled card that groups related controls. */
@Composable
fun Panel(title: String? = null, modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier.fillMaxWidth().panel().padding(18.dp),
    ) {
        if (title != null) Text(title, style = MaterialTheme.typography.titleMedium)
        content()
    }
}

@Composable
fun ScreenHeader(title: String, subtitle: String? = null, modifier: Modifier = Modifier) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp),
    ) {
        Text(title, style = MaterialTheme.typography.headlineMedium, textAlign = TextAlign.Center)
        if (subtitle != null) {
            Text(
                subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
fun PrimaryButton(label: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .heightIn(min = 52.dp)
            .bouncyClick(shape = ControlShape, onClick = onClick)
            .background(colors.primary, ControlShape)
            .padding(horizontal = 28.dp, vertical = 12.dp),
    ) {
        Text(label, style = MaterialTheme.typography.titleMedium, color = colors.onPrimary, textAlign = TextAlign.Center)
    }
}

@Composable
fun SecondaryButton(label: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .heightIn(min = 52.dp)
            .bouncyClick(shape = ControlShape, onClick = onClick)
            .border(1.5.dp, colors.primary.copy(alpha = 0.7f), ControlShape)
            .padding(horizontal = 28.dp, vertical = 12.dp),
    ) {
        Text(label, style = MaterialTheme.typography.titleMedium, color = colors.onBackground, textAlign = TextAlign.Center)
    }
}

/** One choice in a row of choices. */
@Composable
fun PillChip(label: String, isSelected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val fill by animateColorAsState(
        if (isSelected) colors.primary else colors.surfaceContainerHigh,
        tween(220),
        label = "chip",
    )
    val text: Color = if (isSelected) colors.onPrimary else colors.onBackground
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .heightIn(min = 48.dp)
            .bouncyClick(shape = ControlShape, onClick = onClick)
            .background(fill, ControlShape)
            .semantics { selected = isSelected; role = Role.Tab }
            .padding(horizontal = 18.dp, vertical = 10.dp),
    ) {
        Text(label, style = MaterialTheme.typography.labelLarge, color = text)
    }
}

@Composable
fun Toggle(title: String, checked: Boolean, subtitle: String? = null, onChange: (Boolean) -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp).bouncyClick(shape = TileShape) { onChange(!checked) },
    ) {
        Column(Modifier.weight(1f).padding(end = 12.dp, top = 6.dp, bottom = 6.dp)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            if (subtitle != null) {
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Switch(checked = checked, onCheckedChange = onChange)
    }
}
