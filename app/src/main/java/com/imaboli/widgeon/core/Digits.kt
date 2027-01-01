package com.imaboli.widgeon.core

fun String.localizeDigits(persian: Boolean): String =
    if (!persian) this else map { if (it in '0'..'9') '\u06F0' + (it - '0') else it }.joinToString("")

private val ones = listOf(
    "Twelve", "One", "Two", "Three", "Four", "Five", "Six", "Seven", "Eight", "Nine", "Ten", "Eleven",
    "Twelve", "Thirteen", "Fourteen", "Fifteen", "Sixteen", "Seventeen", "Eighteen", "Nineteen",
)
private val tens = listOf("", "", "Twenty", "Thirty", "Forty", "Fifty")

private fun englishNumber(n: Int): String = when {
    n < 20 -> ones[n]
    n % 10 == 0 -> tens[n / 10]
    else -> tens[n / 10] + " " + ones[n % 10].lowercase()
}

/** The time written out in English, as two lines: hour and minute. */
fun englishTimeInWords(hour: Int, minute: Int): Pair<String, String> {
    val minuteWords = when {
        minute == 0 -> "o'clock"
        minute < 10 -> "oh " + englishNumber(minute).lowercase()
        else -> englishNumber(minute).lowercase()
    }
    return ones[hour % 12] to minuteWords
}
