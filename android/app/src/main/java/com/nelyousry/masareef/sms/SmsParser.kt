package com.nelyousry.masareef.sms

/**
 * محلّل رسايل البنك — قواعد بس، مفيش أي اتصال بأي حاجة.
 * بيتدرّب لكل مرسل: لو الرسالة مش مفهومة، المستخدم بيعلّمها مرة واحدة وبتتحفظ قاعدة للمرسل.
 */
object SmsParser {

    data class Parsed(
        val amount: Double,
        val type: String,          // expense | income | ""
        val merchant: String,
        val card: String,
        val confidence: String     // ok | amountOnly | none
    )

    data class Rule(val type: String = "", val pick: String = "", val index: Int = -1)

    private val CREDIT = listOf(
        "ايداع", "إيداع", "اضافه", "إضافة", "راتب", "دخل", "دائن", "استرداد",
        "حوالة واردة", "ورد لنا", "credit", "deposit", "salary", "received", "refund", "credited", "addition"
    )
    private val DEBIT = listOf(
        "خصم", "سحب", "مدين", "شراء", "مشتريات", "دفع", "مسحوب", "سداد", "تحويل من",
        "debit", "purchase", "withdraw", "pos", "payment", "spent", "charge", "paid"
    )
    private val BALANCE = listOf("رصيد", "المتاح", "balance", "الرصيد")

    private const val CUR = "(?:EGP|L\\.?E|ج\\.?م|جنيه|جنية|ج\\.)"
    private const val NUM = "([0-9][0-9,]*(?:\\.[0-9]{1,2})?)"

    private fun toNum(s: String): Double = s.replace(",", "").toDoubleOrNull() ?: 0.0

    private fun has(list: List<String>, text: String): Boolean =
        list.any { text.contains(it, ignoreCase = true) }

    private data class Cand(val value: Double, val at: Int, var weight: Int)

    private fun candidates(body: String): List<Cand> {
        val out = ArrayList<Cand>()
        fun scan(regex: Regex, weight: Int) {
            regex.findAll(body).forEach { m ->
                val v = toNum(m.groupValues[1])
                if (v > 0) out.add(Cand(v, m.range.first, weight))
            }
        }
        scan(Regex(CUR + "\\s*" + NUM, RegexOption.IGNORE_CASE), 3)
        scan(Regex(NUM + "\\s*" + CUR, RegexOption.IGNORE_CASE), 2)
        scan(Regex("(?:مبلغ|بمبلغ|قيمة|amount|amt)\\s*:?\\s*" + NUM, RegexOption.IGNORE_CASE), 4)
        out.forEach { c ->
            val ctx = body.substring(maxOf(0, c.at - 26), c.at).lowercase()
            if (BALANCE.any { ctx.contains(it.lowercase()) }) c.weight -= 6
        }
        return out
    }

    private fun cleanName(s: String): String =
        s.trim().trimEnd('.', '،', ',', ';', ':', '-').trim()

    private fun merchantOf(body: String): String {
        Regex("[\"«]([^\"»]{3,40})[\"»]").find(body)?.let { return cleanName(it.groupValues[1]) }
        Regex("(?:لدى|عند|من متجر|في متجر|اسم التاجر|التاجر)\\s*:?\\s*([^\\n,،.\\d]{3,40})").find(body)
            ?.let { return cleanName(it.groupValues[1]) }
        Regex("(?:merchant|at|to)\\s*:?\\s*([A-Za-z][A-Za-z0-9 &'\\-.]{2,40})", RegexOption.IGNORE_CASE).find(body)
            ?.let { return cleanName(it.groupValues[1]) }
        Regex("(?:في|من|لدى|عند)\\s+([A-Za-z][A-Za-z0-9 &'\\-.]{2,40})").find(body)
            ?.let { return cleanName(it.groupValues[1]) }
        return ""
    }

    private fun cardOf(body: String): String =
        Regex("(?:بطاق|كارت|card)[^\\d]{0,24}(\\d{4})", RegexOption.IGNORE_CASE)
            .find(body)?.groupValues?.get(1) ?: ""

    private fun directionOf(body: String): String =
        when {
            has(CREDIT, body) -> "income"
            has(DEBIT, body) -> "expense"
            else -> ""
        }

    /** الأرقام اللي في الرسالة — عشان المستخدم يدوس على المبلغ. */
    fun numbers(body: String): List<Double> =
        Regex("([0-9][0-9,]*(?:\\.[0-9]{1,2})?)").findAll(body)
            .map { toNum(it.groupValues[1]) }.filter { it > 0.0 }.toList()

    fun parse(body: String, rule: Rule? = null): Parsed {
        val list = candidates(body)
        val best = list.maxWithOrNull(compareBy({ it.weight }, { -it.at }))

        var amount = best?.value ?: 0.0
        if (amount <= 0.0 && rule != null) {
            val nums = Regex("([0-9][0-9,]*(?:\\.[0-9]{1,2})?)").findAll(body)
                .map { toNum(it.groupValues[1]) }.filter { it > 0.0 }.toList()
            amount = when {
                rule.pick == "last" -> nums.lastOrNull() ?: 0.0
                rule.pick == "first" -> nums.firstOrNull() ?: 0.0
                rule.index in nums.indices -> nums[rule.index]
                else -> 0.0
            }
        }

        var type = directionOf(body)
        if (type.isEmpty() && rule != null) type = rule.type

        val conf = when {
            amount > 0 && type.isNotEmpty() -> "ok"
            amount > 0 -> "amountOnly"
            else -> "none"
        }
        return Parsed(amount, type, merchantOf(body), cardOf(body), conf)
    }
}
