package com.nelyousry.masareef.sms

/** قائمة مرسلين البنوك: بتنضّف هنا، ومفيش طريقة توسّعها لغير البنوك. */
object SmsSenders {

    val DEFAULTS = listOf(
        "CIB", "CIBANK", "BANQUE MISR", "BANK MISR", "BMISR", "BANKMISR",
        "NBE", "BANK AHLI", "BANKAHLI", "AHLI", "AAIB", "QNB", "QNBA",
        "HSBC", "ALEXBANK", "ADIB", "FAB", "MASHREQ", "EGBANK", "SAIB",
        "MIDBANK", "ALBARAKA", "KUVEYT", "ATTIJARI", "NBK", "BDC",
        "VALU", "INSTAPAY", "FAWRY", "EASY CASH", "VODAFONE CASH", "MEEZA",
        "BANK", "BANQUE", "بنك", "مصرف", "فاليو", "انستاباي"
    )

    const val MAX = 40

    /** شيل رموز LIKE، وحوّل لحروف كبيرة، وارفض اللي أقصر من حرفين. */
    fun clean(raw: String?): String {
        if (raw == null) return ""
        val t = raw.replace("%", "").replace("_", "").trim().uppercase()
        return if (t.length > 40) t.take(40) else t
    }

    fun cleanAll(list: List<String>): List<String> {
        val out = ArrayList<String>()
        list.forEach { raw ->
            val t = clean(raw)
            if (t.length >= 2 && !out.contains(t) && out.size < MAX) out.add(t)
        }
        return out
    }

    /** شرط الاستعلام — المرسلين بس، واختياري حد زمني. */
    fun selection(senders: List<String>, since: Long, args: MutableList<String>): String {
        val sb = StringBuilder("(")
        senders.forEachIndexed { i, s ->
            if (i > 0) sb.append(" OR ")
            sb.append("address LIKE ?")
            args.add("%" + s + "%")
        }
        sb.append(")")
        if (since > 0) {
            sb.append(" AND date >= ?")
            args.add(since.toString())
        }
        return sb.toString()
    }
}
