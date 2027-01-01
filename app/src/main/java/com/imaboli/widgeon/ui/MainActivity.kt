package com.imaboli.widgeon.ui

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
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

private enum class Tab(val title: String, @DrawableRes val icon: Int) {
    GALLERY("ویجت‌ها", R.drawable.ic_widgets),
    MINE("ویجت‌های من", R.drawable.ic_home),
    FONTS("فونت‌ها", R.drawable.ic_fonts),
    SETTINGS("تنظیمات", R.drawable.ic_settings),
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
        snackbarHost = { SnackbarHost(snackbar) },
        bottomBar = {
            if (editing == null) {
                NavigationBar {
                    Tab.values().forEach {
                        NavigationBarItem(
                            selected = it == tab,
                            onClick = { tab = it },
                            icon = { Icon(painterResource(it.icon), null) },
                            label = { Text(it.title) },
                        )
                    }
                }
            }
        },
    ) { padding ->
        AnimatedContent(
            targetState = tab to editing,
            modifier = Modifier.padding(padding),
            transitionSpec = {
                if (!animate) {
                    EnterTransition.None togetherWith ExitTransition.None
                } else if (initialState.second != targetState.second) {
                    // Opening the editor grows from the gallery; closing shrinks back.
                    (fadeIn(tween(260)) + scaleIn(tween(260), initialScale = 0.9f)) togetherWith
                        (fadeOut(tween(160)) + scaleOut(tween(160), targetScale = 1.04f))
                } else {
                    // Right to left: later tabs enter from the left.
                    val direction = if (targetState.first.ordinal > initialState.first.ordinal) -1 else 1
                    (slideInHorizontally(tween(280)) { direction * it / 5 } + fadeIn(tween(280))) togetherWith
                        (slideOutHorizontally(tween(180)) { -direction * it / 5 } + fadeOut(tween(180)))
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
                    actionLabel = "افزودن به صفحه اصلی",
                    onBack = { editing = null },
                    onDone = { style, size ->
                        val kind = kinds.first { it.size == size }
                        if (!Pinning.pin(this@WidgeonApp, kind, style)) {
                            val how = if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) "در این نسخه اندروید" else "در این لانچر"
                            scope.launch {
                                snackbar.showSnackbar("$how انگشتتان را روی صفحه اصلی نگه دارید و از «ویجت‌ها» Widgeon را انتخاب کنید.")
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
}
