package com.nelyousry.masareef.data

import java.text.NumberFormat
import java.time.LocalDate
import java.time.YearMonth
import java.util.Locale

object Fmt {
    private val nf = NumberFormat.getInstance(Locale.US).apply {
        maximumFractionDigits = 2
        minimumFractionDigits = 0
    }

    private val months = arrayOf(
        "يناير", "فبراير", "مارس", "أبريل", "مايو", "يونيو",
        "يوليو", "أغسطس", "سبتمبر", "أكتوبر", "نوفمبر", "ديسمبر"
    )

    fun num(v: Double): String = nf.format(v)

    fun money(v: Double): String = nf.format(v) + " ج.م"

    fun today(): String = LocalDate.now().toString()

    fun month(): String = YearMonth.now().toString()

    fun monthLabel(m: String): String {
        val p = m.split("-")
        val y = p.getOrNull(0)?.toIntOrNull() ?: 0
        val mo = p.getOrNull(1)?.toIntOrNull() ?: 1
        return months[(mo - 1).coerceIn(0, 11)] + " " + y
    }

    fun dayLabel(date: String): String {
        val d = runCatching { LocalDate.parse(date) }.getOrNull() ?: return date
        val now = LocalDate.now()
        return when (d) {
            now -> "النهاردة"
            now.minusDays(1) -> "امبارح"
            else -> d.dayOfMonth.toString() + " " + months[d.monthValue - 1]
        }
    }

    fun lastMonths(n: Int): List<String> {
        val out = ArrayList<String>()
        var ym = YearMonth.now()
        for (i in 0 until n) { out.add(ym.toString()); ym = ym.minusMonths(1) }
        return out.reversed()
    }

    fun newId(prefix: String): String =
        prefix + "-" + System.currentTimeMillis().toString(36) + "-" + (1000..9999).random().toString(36)
}
