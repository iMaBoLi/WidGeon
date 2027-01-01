package com.imaboli.widgeon.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import com.imaboli.widgeon.render.WidgetStyle

object Pinning {
    /** Asks the launcher to add a widget. Returns false when the launcher cannot do it. */
    fun pin(context: Context, kind: WidgetKind, style: WidgetStyle): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return false
        val manager = AppWidgetManager.getInstance(context)
        if (!manager.isRequestPinAppWidgetSupported) return false
        // Mutable so the system can fill in the new widget id; the intent is explicit.
        val mutable = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) PendingIntent.FLAG_MUTABLE else 0
        val callback = PendingIntent.getBroadcast(
            context,
            System.currentTimeMillis().toInt(),
            Intent(context, PinReceiver::class.java).putExtra(PinReceiver.EXTRA_STYLE, style.toJson()),
            PendingIntent.FLAG_UPDATE_CURRENT or mutable,
        )
        return manager.requestPinAppWidget(ComponentName(context, kind.provider), null, callback)
    }
}
