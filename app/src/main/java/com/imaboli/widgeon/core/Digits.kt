package com.imaboli.widgeon.core

fun String.localizeDigits(persian: Boolean): String =
    if (!persian) this else map { if (it in '0'..'9') '۰' + (it - '0') else it }.joinToString("")

private val ones = listOf(
    "دوازده", "یک", "دو", "سه", "چهار", "پنج", "شش", "هفت", "هشت", "نه", "ده", "یازده",
    "دوازده", "سیزده", "چهارده", "پانزده", "شانزده", "هفده", "هجده", "نوزده",
)
private val tens = listOf("", "", "بیست", "سی", "چهل", "پنجاه")

private fun persianNumber(n: Int): String = when {
    n < 20 -> ones[n]
    n % 10 == 0 -> tens[n / 10]
    else -> tens[n / 10] + " و " + ones[n % 10]
}

/** The time written out in Persian, as two lines: hour and minute. */
fun persianTimeInWords(hour: Int, minute: Int): Pair<String, String> {
    val hourWord = ones[hour % 12]
    val minuteWord = when (minute) {
        0 -> "تمام"
        15 -> "و ربع"
        30 -> "و نیم"
        else -> "و " + persianNumber(minute) + " دقیقه"
    }
    return hourWord to minuteWord
}
