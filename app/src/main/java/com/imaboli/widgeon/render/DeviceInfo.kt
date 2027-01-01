package com.imaboli.widgeon.render

import android.app.ActivityManager
import android.app.AlarmManager
import android.content.Context
import android.os.Environment
import android.os.StatFs
import android.os.SystemClock

/** Facts about the phone. None of them needs a permission. */
data class DeviceInfo(
    val storageUsed: Float = 0.5f,
    val storageFreeGb: Float = 0f,
    val memoryUsed: Float = 0.5f,
    val memoryFreeGb: Float = 0f,
    val uptimeHours: Int = 0,
    /** When the next alarm clock rings, or null when none is set. */
    val nextAlarm: Long? = null,
) {
    companion object {
        private const val GB = 1_073_741_824f

        fun read(context: Context): DeviceInfo {
            val app = context.applicationContext
            val storage = StatFs(Environment.getDataDirectory().path)
            val memory = ActivityManager.MemoryInfo()
            (app.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager).getMemoryInfo(memory)
            val alarms = app.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            return DeviceInfo(
                storageUsed = 1f - storage.availableBytes.toFloat() / storage.totalBytes.coerceAtLeast(1L),
                storageFreeGb = storage.availableBytes / GB,
                memoryUsed = 1f - memory.availMem.toFloat() / memory.totalMem.coerceAtLeast(1L),
                memoryFreeGb = memory.availMem / GB,
                uptimeHours = (SystemClock.elapsedRealtime() / 3_600_000L).toInt(),
                nextAlarm = alarms.nextAlarmClock?.triggerTime,
            )
        }
    }
}
