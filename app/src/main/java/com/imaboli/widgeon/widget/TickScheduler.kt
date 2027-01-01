package com.imaboli.widgeon.widget

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build

/**
 * Redraws widgets at each minute boundary. The alarm is RTC without wake-up, so a sleeping
 * phone is not woken and the widgets catch up as soon as the screen turns on.
 */
object TickScheduler {
    const val ACTION_TICK = "com.imaboli.widgeon.TICK"

    private fun pendingIntent(context: Context) = PendingIntent.getBroadcast(
        context,
        0,
        Intent(context, TickReceiver::class.java).setAction(ACTION_TICK),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )

    fun schedule(context: Context) {
        val alarms = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = pendingIntent(context)
        if (WidgetUpdater.widgetIds(context).isEmpty()) {
            alarms.cancel(intent)
            return
        }
        val next = (System.currentTimeMillis() / 60_000L + 1) * 60_000L
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarms.canScheduleExactAlarms()) {
            alarms.setExact(AlarmManager.RTC, next, intent)
        } else {
            alarms.set(AlarmManager.RTC, next, intent)
        }
    }
}
