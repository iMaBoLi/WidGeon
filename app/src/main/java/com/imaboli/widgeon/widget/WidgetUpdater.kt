package com.imaboli.widgeon.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.widget.RemoteViews
import com.imaboli.widgeon.R
import com.imaboli.widgeon.render.Designs
import com.imaboli.widgeon.render.Renderer
import com.imaboli.widgeon.render.WidgetStyle
import com.imaboli.widgeon.ui.ConfigActivity

object WidgetUpdater {
    fun widgetIds(context: Context): List<Int> {
        val manager = AppWidgetManager.getInstance(context)
        return WidgetKind.all.flatMap {
            manager.getAppWidgetIds(ComponentName(context, it.provider)).toList()
        }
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
        val bitmap = Renderer.render(context, style, (widthDp * density).toInt(), (heightDp * density).toInt())

        val views = RemoteViews(context.packageName, R.layout.widget_image)
        views.setImageViewBitmap(R.id.widget_image, bitmap)
        views.setContentDescription(R.id.widget_image, Designs.get(style.designId).let { "${it.topic.title}، ${it.title}" })

        val edit = Intent(context, ConfigActivity::class.java)
            .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        views.setOnClickPendingIntent(
            R.id.widget_image,
            PendingIntent.getActivity(context, id, edit, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE),
        )
        manager.updateAppWidget(id, views)
    }
}
