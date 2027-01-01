package com.imaboli.widgeon.widget

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.imaboli.widgeon.market.Prices
import com.imaboli.widgeon.render.Topic
import kotlin.concurrent.thread

/** Handles the minute alarm and system events that invalidate what widgets show. */
class TickReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        WidgetUpdater.updateAll(context)
        TickScheduler.schedule(context)
        refreshPrices(context, intent.getBooleanExtra(EXTRA_FORCE, false))
    }

    /** Downloads off the main thread, then redraws, and keeps the broadcast alive meanwhile. */
    private fun refreshPrices(context: Context, force: Boolean) {
        if (!WidgetUpdater.hasTopic(context, Topic.PRICE)) return
        val pending = goAsync()
        val app = context.applicationContext
        thread {
            try {
                if (Prices.refresh(app, force)) WidgetUpdater.updateAll(app)
            } finally {
                pending.finish()
            }
        }
    }

    companion object {
        const val EXTRA_FORCE = "force"
    }
}
