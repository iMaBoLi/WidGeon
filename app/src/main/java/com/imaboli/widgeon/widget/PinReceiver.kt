package com.imaboli.widgeon.widget

import android.appwidget.AppWidgetManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.imaboli.widgeon.render.WidgetStyle

/** Called by the launcher once a widget pinned from inside the app has been placed. */
class PinReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val id = intent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID)
        val style = WidgetStyle.fromJson(intent.getStringExtra(EXTRA_STYLE))
        if (id == AppWidgetManager.INVALID_APPWIDGET_ID || style == null) return
        StyleStore.save(context, id, style)
        WidgetUpdater.update(context, id)
        TickScheduler.schedule(context)
        context.sendBroadcast(Intent(context, TickReceiver::class.java).setAction(TickScheduler.ACTION_TICK))
    }

    companion object {
        const val EXTRA_STYLE = "style"
    }
}
