package com.wird.app.ui.util

private fun westernDigit(c: Char): Char = when (c) {
    in '٠'..'٩' -> '0' + (c - '٠')
    in '۰'..'۹' -> '0' + (c - '۰')
    else -> c
}

/** Formats a number with Western digits (0-9) for display everywhere in the app. */
fun displayDigits(value: Int): String = value.toString()

/** Normalizes Arabic-Indic or Persian digits inside text to Western digits (0-9). */
fun displayDigits(text: String): String =
    if (text.any { it in '٠'..'٩' || it in '۰'..'۹' }) text.map(::westernDigit).joinToString("") else text

fun countLabel(count: Int, singular: String, dual: String, plural: String, many: String = plural): String = when {
    count == 1 -> singular
    count == 2 -> dual
    count in 3..10 -> "$count $plural"
    else -> "$count $many"
}

fun remainingLabel(dhikr: Int, tasks: Int): String {
    val parts = mutableListOf<String>()
    if (dhikr > 0) {
        parts += when {
            dhikr == 1 -> "ذكرٌ واحد"
            dhikr == 2 -> "ذكران"
            dhikr <= 10 -> "${displayDigits(dhikr)} أذكار"
            else -> "${displayDigits(dhikr)} ذكرًا"
        }
    }
    if (tasks > 0) {
        parts += when {
            tasks == 1 -> "مهمة واحدة"
            tasks == 2 -> "مهمتان"
            tasks <= 10 -> "${displayDigits(tasks)} مهام"
            else -> "${displayDigits(tasks)} مهمة"
        }
    }
    return if (parts.isEmpty()) "أتممت وِرْد اليوم، تقبّل الله" else "بقي " + parts.joinToString(" و ")
}

fun streakLabel(days: Int): String = when (days) {
    0 -> "ابدأ استمراريتك اليوم"
    1 -> "استمرارية يوم واحد"
    2 -> "استمرارية يومان"
    in 3..10 -> "استمرارية ${displayDigits(days)} أيام"
    else -> "استمرارية ${displayDigits(days)} يومًا"
}
