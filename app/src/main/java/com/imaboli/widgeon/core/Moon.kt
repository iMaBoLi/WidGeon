package com.imaboli.widgeon.core

import kotlin.math.PI
import kotlin.math.cos

/** The phase of the moon from the mean length of a lunar month; good to within a day. */
object Moon {
    private const val MONTH_DAYS = 29.530588853

    /** The new moon of 6 January 2000, 18:14 UTC. */
    private const val KNOWN_NEW_MOON = 947_182_440_000L

    /** 0 is a new moon, 0.5 a full moon, and it grows towards 1 until the next new moon. */
    fun phase(millis: Long): Float {
        val months = (millis - KNOWN_NEW_MOON) / 86_400_000.0 / MONTH_DAYS
        return (((months % 1.0) + 1.0) % 1.0).toFloat()
    }

    /** Share of the visible disc that is lit. */
    fun lit(phase: Float): Float = ((1 - cos(2 * PI * phase)) / 2).toFloat()

    fun name(phase: Float): String = listOf(
        "New moon", "Waxing crescent", "First quarter", "Waxing gibbous",
        "Full moon", "Waning gibbous", "Last quarter", "Waning crescent",
    )[((phase * 8 + 0.5f).toInt()) % 8]

    fun daysToFull(phase: Float): Int = ((((0.5 - phase) % 1.0 + 1.0) % 1.0) * MONTH_DAYS).toInt()
}
