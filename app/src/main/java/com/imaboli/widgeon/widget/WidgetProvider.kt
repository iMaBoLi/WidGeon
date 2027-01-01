package com.imaboli.widgeon.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.os.Bundle

/** Shared behaviour; each subclass is one entry (topic and size) in the system widget picker. */
abstract class WidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        ids.forEach { WidgetUpdater.update(context, it) }
        TickScheduler.schedule(context)
        context.sendBroadcast(Intent(context, TickReceiver::class.java).setAction(TickScheduler.ACTION_TICK))
    }

    override fun onAppWidgetOptionsChanged(context: Context, manager: AppWidgetManager, id: Int, options: Bundle) {
        WidgetUpdater.update(context, id)
    }

    override fun onDeleted(context: Context, ids: IntArray) {
        ids.forEach {
            StyleStore.delete(context, it)
            Counter.delete(context, it)
        }
        TickScheduler.schedule(context)
    }

    override fun onRestored(context: Context, oldIds: IntArray, newIds: IntArray) {
        StyleStore.remap(context, oldIds, newIds)
    }
}
