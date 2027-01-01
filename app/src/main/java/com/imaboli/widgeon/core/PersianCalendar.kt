package com.imaboli.widgeon.core

import java.util.Calendar
import java.util.GregorianCalendar

data class JalaliDate(val year: Int, val month: Int, val day: Int)

/** Gregorian to Solar Hijri conversion (arithmetic algorithm, valid for the modern era). */
object PersianCalendar {
    val monthNames = listOf(
        "فروردین", "اردیبهشت", "خرداد", "تیر", "مرداد", "شهریور",
        "مهر", "آبان", "آذر", "دی", "بهمن", "اسفند",
    )

    /** Indexed by Calendar.DAY_OF_WEEK - 1, so Sunday comes first. */
    val weekdayNames = listOf(
        "یکشنبه", "دوشنبه", "سه‌شنبه", "چهارشنبه", "پنجشنبه", "جمعه", "شنبه",
    )

    private val daysBeforeMonth = intArrayOf(0, 31, 59, 90, 120, 151, 181, 212, 243, 273, 304, 334)

    fun from(calendar: Calendar): JalaliDate {
        val gy = calendar.get(Calendar.YEAR)
        val gm = calendar.get(Calendar.MONTH) + 1
        val gd = calendar.get(Calendar.DAY_OF_MONTH)
        val gy2 = if (gm > 2) gy + 1 else gy
        var days = 355666 + 365 * gy + (gy2 + 3) / 4 - (gy2 + 99) / 100 +
            (gy2 + 399) / 400 + gd + daysBeforeMonth[gm - 1]
        var jy = -1595 + 33 * (days / 12053)
        days %= 12053
        jy += 4 * (days / 1461)
        days %= 1461
        if (days > 365) {
            jy += (days - 1) / 365
            days = (days - 1) % 365
        }
        return if (days < 186) {
            JalaliDate(jy, 1 + days / 31, 1 + days % 31)
        } else {
            JalaliDate(jy, 7 + (days - 186) / 30, 1 + (days - 186) % 30)
        }
    }

    fun monthLength(date: JalaliDate, today: Calendar): Int {
        if (date.month <= 6) return 31
        if (date.month <= 11) return 30
        // Esfand: look ahead to see whether day 30 exists this year.
        val probe = today.clone() as Calendar
        probe.add(Calendar.DAY_OF_MONTH, 30 - date.day)
        return if (from(probe).month == 12) 30 else 29
    }

    fun gregorianMonthName(month: Int, persian: Boolean): String {
        val fa = listOf(
            "ژانویه", "فوریه", "مارس", "آوریل", "مه", "ژوئن",
            "ژوئیه", "اوت", "سپتامبر", "اکتبر", "نوامبر", "دسامبر",
        )
        val en = listOf(
            "January", "February", "March", "April", "May", "June",
            "July", "August", "September", "October", "November", "December",
        )
        return (if (persian) fa else en)[month]
    }

    fun today(): Calendar = GregorianCalendar.getInstance()
}
