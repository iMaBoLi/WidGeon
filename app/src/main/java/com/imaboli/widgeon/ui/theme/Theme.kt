package com.imaboli.widgeon.ui.theme

import android.app.Activity
import android.graphics.Color as AndroidColor
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import com.imaboli.widgeon.render.Palettes
import com.imaboli.widgeon.ui.AppSettings
import com.imaboli.widgeon.ui.SYSTEM_THEME

/** Whether decorative motion is allowed. */
val LocalAnimate = staticCompositionLocalOf { true }

@OptIn(ExperimentalTextApi::class)
@Composable
private fun rememberTypography(): Typography {
    val assets = LocalContext.current.assets
    return remember {
        val body = FontFamily(
            listOf(FontWeight.Normal, FontWeight.Medium, FontWeight.Bold).map {
                Font("fonts/vazirmatn.ttf", assets, it, variationSettings = FontVariation.Settings(FontVariation.weight(it.weight)))
            },
        )
        val display = FontFamily(Font("fonts/lalezar.ttf", assets))
        val base = Typography()
        Typography(
            headlineLarge = base.headlineLarge.copy(fontFamily = display),
            headlineMedium = base.headlineMedium.copy(fontFamily = display),
            headlineSmall = base.headlineSmall.copy(fontFamily = display),
            titleLarge = base.titleLarge.copy(fontFamily = display),
            titleMedium = base.titleMedium.copy(fontFamily = body, fontWeight = FontWeight.Bold),
            titleSmall = base.titleSmall.copy(fontFamily = body),
            bodyLarge = base.bodyLarge.copy(fontFamily = body),
            bodyMedium = base.bodyMedium.copy(fontFamily = body),
            bodySmall = base.bodySmall.copy(fontFamily = body),
            labelLarge = base.labelLarge.copy(fontFamily = body),
            labelMedium = base.labelMedium.copy(fontFamily = body),
            labelSmall = base.labelSmall.copy(fontFamily = body),
        )
    }
}

@Composable
private fun animated(color: Int, animate: Boolean): Color {
    val value by animateColorAsState(Color(color), if (animate) tween(450) else snap(), label = "theme")
    return value
}

/** App themes are built from the same palettes as the widgets. The English UI is always laid out left to right. */
@Composable
fun WidgeonTheme(settings: AppSettings, content: @Composable () -> Unit) {
    val dark = isSystemInDarkTheme()
    val id = if (settings.theme == SYSTEM_THEME) (if (dark) "drake" else "flank") else settings.theme
    val palette = Palettes.get(id)
    val animate = settings.animate

    val background = animated(palette.start, animate)
    val ink = animated(palette.ink, animate)
    val accent = animated(palette.accent, animate)
    val soft = animated(palette.soft, animate)
    val surface = ink.copy(alpha = 0.06f).compositeOver(background)
    val raised = ink.copy(alpha = 0.11f).compositeOver(background)
    val isLight = Color(palette.start).luminance() > 0.35f

    val base = if (isLight) lightColorScheme() else darkColorScheme()
    val scheme = base.copy(
        primary = accent,
        onPrimary = background,
        primaryContainer = accent,
        onPrimaryContainer = background,
        secondary = soft,
        onSecondary = background,
        secondaryContainer = accent,
        onSecondaryContainer = background,
        background = background,
        onBackground = ink,
        surface = background,
        onSurface = ink,
        surfaceVariant = raised,
        onSurfaceVariant = soft,
        surfaceContainerLowest = background,
        surfaceContainerLow = surface,
        surfaceContainer = surface,
        surfaceContainerHigh = raised,
        surfaceContainerHighest = raised,
        outline = soft,
        outlineVariant = raised,
    )

    val activity = LocalContext.current as? Activity
    LaunchedEffect(isLight) {
        val bars = if (isLight) {
            SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
        } else {
            SystemBarStyle.dark(AndroidColor.TRANSPARENT)
        }
        (activity as? ComponentActivity)?.enableEdgeToEdge(bars, bars)
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr, LocalAnimate provides animate) {
        MaterialTheme(colorScheme = scheme, typography = rememberTypography(), content = content)
    }
}
