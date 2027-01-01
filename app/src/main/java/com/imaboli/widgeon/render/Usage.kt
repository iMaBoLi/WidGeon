package com.imaboli.widgeon.render

import android.app.AppOpsManager
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import android.os.Build
import android.os.Process
import java.util.Calendar

/** Time one app spent on screen today. */
data class AppTime(val name: String, val minutes: Int, val icon: Drawable? = null)

/** Today's screen time, most used app first. */
data class UsageDay(val totalMinutes: Int, val apps: List<AppTime>)

/** Reads the system's usage log. It needs the "usage access" switch and never leaves the phone. */
object Usage {
    private var cached: UsageDay? = null
    private var cachedAt = 0L

    fun allowed(context: Context): Boolean {
        val ops = context.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
        @Suppress("DEPRECATION")
        val mode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ops.unsafeCheckOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, Process.myUid(), context.packageName)
        } else {
            ops.checkOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, Process.myUid(), context.packageName)
        }
        return mode == AppOpsManager.MODE_ALLOWED
    }

    /** Null without usage access. Reading the log is slow, so it is reused for half a minute. */
    @Synchronized
    fun today(context: Context): UsageDay? {
        if (!allowed(context)) return null
        val now = System.currentTimeMillis()
        cached?.takeIf { now - cachedAt in 0 until 30_000L }?.let { return it }
        return read(context.applicationContext, now).also {
            cached = it
            cachedAt = now
        }
    }

    private fun read(context: Context, now: Long): UsageDay {
        val midnight = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        val manager = context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
        val events = manager.queryEvents(midnight, now)
        val event = UsageEvents.Event()
        val total = HashMap<String, Long>()
        val since = HashMap<String, Long>()
        val screens = HashMap<String, MutableSet<String>>()
        val seen = HashSet<String>()

        fun close(name: String, at: Long) {
            val start = since.remove(name) ?: return
            total[name] = (total[name] ?: 0L) + (at - start)
        }

        while (events.hasNextEvent()) {
            events.getNextEvent(event)
            // 1 and 2 are "screen resumed" and "screen paused"; 16 is the display turning off.
            if (event.eventType == 16) {
                since.keys.toList().forEach { close(it, event.timeStamp) }
                screens.clear()
                continue
            }
            val app = event.packageName ?: continue
            when (event.eventType) {
                1 -> {
                    seen += app
                    screens.getOrPut(app) { mutableSetOf() } += event.className.orEmpty()
                    if (app !in since) since[app] = event.timeStamp
                }
                2 -> {
                    // An app already open at midnight only logs the pause.
                    if (seen.add(app)) since[app] = midnight
                    val open = screens[app]
                    open?.remove(event.className.orEmpty())
                    if (open == null || open.isEmpty()) close(app, event.timeStamp)
                }
            }
        }
        since.keys.toList().forEach { close(it, now) }

        val packages = context.packageManager
        val home = packages.resolveActivity(
            Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME),
            PackageManager.MATCH_DEFAULT_ONLY,
        )?.activityInfo?.packageName
        // Only apps the user can open: this leaves out the launcher and system services.
        val apps = total.entries
            .filter { it.key != home && it.value >= 60_000L && packages.getLaunchIntentForPackage(it.key) != null }
            .sortedByDescending { it.value }
        val top = apps.take(6).map { (name, millis) ->
            val info = runCatching { packages.getApplicationInfo(name, 0) }.getOrNull()
            AppTime(
                info?.let { packages.getApplicationLabel(it).toString() } ?: name,
                (millis / 60_000L).toInt(),
                info?.let { packages.getApplicationIcon(it) },
            )
        }
        return UsageDay((apps.sumOf { it.value } / 60_000L).toInt(), top)
    }
}
