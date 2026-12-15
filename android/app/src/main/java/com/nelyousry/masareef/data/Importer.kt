package com.nelyousry.masareef.data

import org.json.JSONObject

/** استيراد نسخة JSON اللي صدّرها التطبيق القديم (نسخة المتصفح). */
object Importer {

    data class Result(val cats: Int, val txs: Int, val error: String? = null) {
        val ok: Boolean get() = error == null
    }

    private fun colorOf(hex: String?): Long {
        val h = (hex ?: "").removePrefix("#")
        val v = h.toLongOrNull(16) ?: return 0xFF94A3B8
        return if (h.length <= 6) 0xFF000000L or v else v
    }

    fun parse(text: String): Pair<List<Cat>, List<Tx>>? {
        val root = runCatching { JSONObject(text) }.getOrNull() ?: return null
        val data = root.optJSONObject("data") ?: root
        val catsJson = data.optJSONArray("cats") ?: return null
        val txsJson = data.optJSONArray("txs")

        val cats = ArrayList<Cat>()
        for (i in 0 until catsJson.length()) {
            val c = catsJson.optJSONObject(i) ?: continue
            val id = c.optString("id")
            val name = c.optString("name")
            if (id.isEmpty() || name.isEmpty()) continue
            cats.add(
                Cat(
                    id = id,
                    name = name,
                    icon = c.optString("icon", "🏷️").ifBlank { "🏷️" },
                    color = colorOf(c.optString("color")),
                    budget = c.optDouble("budget", 0.0),
                    archived = c.optBoolean("archived", false)
                )
            )
        }

        val txs = ArrayList<Tx>()
        if (txsJson != null) {
            for (i in 0 until txsJson.length()) {
                val t = txsJson.optJSONObject(i) ?: continue
                val id = t.optString("id")
                val date = t.optString("date")
                val amount = t.optDouble("amount", 0.0)
                if (id.isEmpty() || date.isEmpty() || amount <= 0) continue
                val type = when (t.optString("type")) {
                    "income" -> "income"
                    "expense" -> "expense"
                    else -> continue
                }
                txs.add(
                    Tx(
                        id = id,
                        type = type,
                        amount = amount,
                        catId = t.optString("catId"),
                        note = t.optString("note"),
                        date = date,
                        createdAt = t.optLong("createdAt", System.currentTimeMillis())
                    )
                )
            }
        }
        return cats to txs
    }
}
