package com.imaboli.widgeon.widget

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import java.util.Calendar

/** Per-widget tallies that start again at midnight. */
object Counter {
    private fun prefs(context: Context) = context.getSharedPreferences("counters", Context.MODE_PRIVATE)

    private fun today(): String = Calendar.getInstance().let { "${it.get(Calendar.YEAR)}-${it.get(Calendar.DAY_OF_YEAR)}" }

    fun get(context: Context, id: Int): Int {
        val parts = prefs(context).getString(id.toString(), null)?.split(':') ?: return 0
        return if (parts[0] == today()) parts.getOrNull(1)?.toIntOrNull() ?: 0 else 0
    }

    fun set(context: Context, id: Int, value: Int) {
        prefs(context).edit().putString(id.toString(), "${today()}:$value").apply()
    }

    fun delete(context: Context, id: Int) {
        prefs(context).edit().remove(id.toString()).apply()
    }
}

/** A tap on a counter widget. */
class CountReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val id = intent.getIntExtra(EXTRA_ID, -1)
        if (id == -1) return
        Counter.set(context, id, Counter.get(context, id) + 1)
        WidgetUpdater.update(context, id)
    }

    companion object {
        const val EXTRA_ID = "id"
    }
}
