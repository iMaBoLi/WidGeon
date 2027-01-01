package com.imaboli.widgeon.widget

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/** Handles the minute alarm and system events that invalidate what widgets show. */
class TickReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        WidgetUpdater.updateAll(context)
        TickScheduler.schedule(context)
    }
}
