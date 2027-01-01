package com.imaboli.widgeon.ui

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.imaboli.widgeon.R
import com.imaboli.widgeon.render.Designs
import com.imaboli.widgeon.ui.theme.LocalAnimate
import com.imaboli.widgeon.ui.theme.WidgeonTheme
import com.imaboli.widgeon.widget.Pinning
import com.imaboli.widgeon.widget.TickScheduler
import com.imaboli.widgeon.widget.WidgetKind
import com.imaboli.widgeon.widget.WidgetUpdater
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val settings = AppSettings.get(this)
        setContent {
            WidgeonTheme(settings) { WidgeonApp(settings) }
        }
    }

    override fun onResume() {
        super.onResume()
        // Restarts the minute updates in case the system stopped them.
        WidgetUpdater.updateAll(this)
        TickScheduler.schedule(this)
    }
}

/** Height the floating navigation bar covers at the bottom of the screen. */
private val NAV_SPACE = 102.dp

private enum class Tab(val title: String, @DrawableRes val icon: Int) {
    GALLERY("Widgets", R.drawable.ic_widgets),
    MINE("My widgets", R.drawable.ic_home),
    FONTS("Fonts", R.drawable.ic_fonts),
    SETTINGS("Settings", R.drawable.ic_settings),
}

@Composable
private fun ComponentActivity.WidgeonApp(settings: AppSettings) {
    var tab by rememberSaveable { mutableStateOf(Tab.GALLERY) }
    var editing by rememberSaveable { mutableStateOf<String?>(null) }
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val saved = rememberSaveableStateHolder()
    val animate = LocalAnimate.current

    BackHandler(enabled = editing != null || tab != Tab.GALLERY) {
        if (editing != null) editing = null else tab = Tab.GALLERY
    }

    Scaffold(
        snackbarHost = {
            SnackbarHost(snackbar, Modifier.padding(bottom = if (editing == null) NAV_SPACE else 0.dp))
        },
    ) { padding ->
        Box(Modifier.fillMaxSize()) {
            AmbientBackground(settings.backgroundGlow)
            Box(Modifier.fillMaxSize().padding(padding)) {
                CompositionLocalProvider(LocalBottomSpace provides if (editing == null) NAV_SPACE else 16.dp) {
                    AnimatedContent(
                        targetState = tab to editing,
                        modifier = Modifier.fillMaxSize(),
                        transitionSpec = {
                            if (!animate) {
                                EnterTransition.None togetherWith ExitTransition.None
                            } else if (initialState.second != targetState.second) {
                                // The editor rises from below; closing it lets the gallery come forward again.
                                val opening = targetState.second != null
                                (fadeIn(tween(240)) + scaleIn(spring(0.72f, 260f), initialScale = if (opening) 0.82f else 1.08f) +
                                    slideInVertically(spring(0.75f, 260f)) { if (opening) it / 4 else 0 }) togetherWith
                                    (fadeOut(tween(160)) + scaleOut(tween(160), targetScale = if (opening) 1.08f else 0.86f))
                            } else {
                                // Later tabs swing in from the right, earlier ones from the left.
                                val direction = if (targetState.first.ordinal > initialState.first.ordinal) 1 else -1
                                (slideInHorizontally(spring(0.78f, 300f)) { direction * it / 2 } + fadeIn(tween(260)) +
                                    scaleIn(tween(320), initialScale = 0.9f)) togetherWith
                                    (slideOutHorizontally(tween(200)) { -direction * it / 3 } + fadeOut(tween(160)) +
                                        scaleOut(tween(200), targetScale = 0.94f))
                            }
                        },
                        label = "screen",
                    ) { (shownTab, designId) ->
                        if (designId != null) {
                            val design = Designs.get(designId)
                            val kinds = WidgetKind.of(design.topic)
                            EditorScreen(
                                initial = settings.newStyle(design),
                                sizes = kinds.map { it.size },
                                fixedSize = kinds.first().size,
                                actionLabel = "Add to home screen",
                                onBack = { editing = null },
                                onDone = { style, size ->
                                    val kind = kinds.first { it.size == size }
                                    if (!Pinning.pin(this@WidgeonApp, kind, style)) {
                                        val how = if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) "On this Android version" else "With this launcher"
                                        scope.launch {
                                            snackbar.showSnackbar("$how, long-press the home screen, open Widgets and choose WidGeon.")
                                        }
                                    }
                                },
                            )
                        } else {
                            saved.SaveableStateProvider(shownTab.name) {
                                when (shownTab) {
                                    Tab.GALLERY -> GalleryScreen(settings) { editing = it.id }
                                    Tab.MINE -> MyWidgetsScreen(settings) { tab = Tab.GALLERY }
                                    Tab.FONTS -> FontsScreen(settings)
                                    Tab.SETTINGS -> SettingsScreen(settings)
                                }
                            }
                        }
                    }
                }
                AnimatedVisibility(
                    visible = editing == null,
                    modifier = Modifier.align(Alignment.BottomCenter),
                    enter = if (animate) slideInVertically(spring(0.7f, 300f)) { it } + fadeIn() else EnterTransition.None,
                    exit = if (animate) slideOutVertically(tween(180)) { it } + fadeOut(tween(180)) else ExitTransition.None,
                ) {
                    FloatingNavBar(
                        items = Tab.values().map { NavItem(it.title, it.icon) },
                        selected = tab.ordinal,
                        haptics = settings.haptics,
                        onSelect = { tab = Tab.values()[it] },
                    )
                }
            }
        }
    }
}
