package com.imaboli.widgeon.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.provider.AlarmClock
import android.provider.Settings
import android.widget.RemoteViews
import com.imaboli.widgeon.R
import com.imaboli.widgeon.render.Designs
import com.imaboli.widgeon.render.Renderer
import com.imaboli.widgeon.render.TapAction
import com.imaboli.widgeon.render.Topic
import com.imaboli.widgeon.render.Usage
import com.imaboli.widgeon.render.WidgetStyle
import com.imaboli.widgeon.ui.ConfigActivity

object WidgetUpdater {
    fun widgetIds(context: Context): List<Int> {
        val manager = AppWidgetManager.getInstance(context)
        return WidgetKind.all.flatMap {
            manager.getAppWidgetIds(ComponentName(context, it.provider)).toList()
        }
    }

    fun hasTopic(context: Context, topic: Topic): Boolean {
        val manager = AppWidgetManager.getInstance(context)
        return WidgetKind.of(topic).any { manager.getAppWidgetIds(ComponentName(context, it.provider)).isNotEmpty() }
    }

    fun updateAll(context: Context) {
        widgetIds(context).forEach { update(context, it) }
    }

    fun update(context: Context, id: Int) {
        val manager = AppWidgetManager.getInstance(context)
        val info = manager.getAppWidgetInfo(id) ?: return
        val kind = WidgetKind.of(info.provider.className) ?: return
        val style = StyleStore.load(context, id)
            ?: WidgetStyle(designId = Designs.of(kind.topic).first().id)

        val options = manager.getAppWidgetOptions(id)
        val portrait = context.resources.configuration.orientation != Configuration.ORIENTATION_LANDSCAPE
        val widthDp = options.getInt(
            if (portrait) AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH else AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH,
        ).takeIf { it > 0 } ?: kind.size.widthDp
        val heightDp = options.getInt(
            if (portrait) AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT else AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT,
        ).takeIf { it > 0 } ?: kind.size.heightDp

        val density = context.resources.displayMetrics.density
        val data = Renderer.readData(context).copy(count = Counter.get(context, id))
        val bitmap = Renderer.render(context, style, (widthDp * density).toInt(), (heightDp * density).toInt(), data)

        val views = RemoteViews(context.packageName, R.layout.widget_image)
        views.setImageViewBitmap(R.id.widget_image, bitmap)
        views.setContentDescription(R.id.widget_image, Designs.get(style.designId).let { "${it.topic.title}, ${it.title}" })

        views.setOnClickPendingIntent(R.id.widget_image, tapIntent(context, id, style))
        manager.updateAppWidget(id, views)
    }

    private fun tapIntent(context: Context, id: Int, style: WidgetStyle): PendingIntent {
        val flags = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        val action = style.tap
        if (Designs.get(style.designId).topic == Topic.USAGE && !Usage.allowed(context)) {
            val access = Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            if (access.resolveActivity(context.packageManager) != null) {
                return PendingIntent.getActivity(context, id * 10 + 9, access, flags)
            }
        }
        if (action == TapAction.REFRESH) {
            val tick = Intent(context, TickReceiver::class.java).setAction(TickScheduler.ACTION_TICK)
                .putExtra(TickReceiver.EXTRA_FORCE, true)
            return PendingIntent.getBroadcast(context, 1, tick, flags)
        }
        if (action == TapAction.COUNT) {
            val add = Intent(context, CountReceiver::class.java).putExtra(CountReceiver.EXTRA_ID, id)
            return PendingIntent.getBroadcast(context, id, add, flags)
        }
        val target = when (action) {
            TapAction.ALARMS -> Intent(AlarmClock.ACTION_SHOW_ALARMS)
            TapAction.CALENDAR -> Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_CALENDAR)
            TapAction.BATTERY -> Intent(Intent.ACTION_POWER_USAGE_SUMMARY)
            else -> null
        }?.takeIf { it.resolveActivity(context.packageManager) != null }
        // A phone without that app still opens the editor.
        val intent = target ?: Intent(context, ConfigActivity::class.java)
            .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id)
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        // The action is part of the request code, so a changed action never reuses the old intent.
        return PendingIntent.getActivity(context, id * 10 + action.ordinal, intent, flags)
    }
}
