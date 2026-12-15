package com.nelyousry.masareef.sms

import android.content.Context
import android.net.Uri
import org.json.JSONArray
import org.json.JSONObject

/** قراءة الوارد من مرسلين البنوك بس — الاستعلام نفسه مبني على القائمة. */
object SmsReader {

    const val MAX_ROWS = 400
    private const val PREFS = "masareef_sms"
    private const val KEY = "senders"

    fun savedSenders(ctx: Context): List<String> {
        val raw = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, null)
        if (raw == null) return SmsSenders.DEFAULTS
        val list = runCatching {
            val a = JSONArray(raw)
            (0 until a.length()).map { a.optString(it, "") }
        }.getOrDefault(emptyList())
        val cleaned = SmsSenders.cleanAll(list)
        return cleaned.ifEmpty { SmsSenders.DEFAULTS }
    }

    fun saveSenders(ctx: Context, list: List<String>) {
        val cleaned = SmsSenders.cleanAll(list)
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString(KEY, JSONArray(cleaned).toString())
            .apply()
    }

    data class Msg(val id: String, val address: String, val body: String, val date: Long)

    fun fetch(ctx: Context, senders: List<String> = savedSenders(ctx), since: Long = 0): List<Msg> {
        val clean = SmsSenders.cleanAll(senders)
        if (clean.isEmpty()) return emptyList()
        val args = ArrayList<String>()
        val selection = SmsSenders.selection(clean, since, args)

        val out = ArrayList<Msg>()
        val c = ctx.contentResolver.query(
            Uri.parse("content://sms/inbox"),
            arrayOf("_id", "address", "body", "date"),
            selection,
            args.toTypedArray(),
            "date DESC"
        ) ?: return emptyList()

        c.use { cur ->
            while (cur.moveToNext() && out.size < MAX_ROWS) {
                out.add(
                    Msg(
                        id = cur.getString(0) ?: "",
                        address = cur.getString(1) ?: "",
                        body = cur.getString(2) ?: "",
                        date = cur.getLong(3)
                    )
                )
            }
        }
        return out
    }

    fun toJson(list: List<Msg>): String {
        val arr = JSONArray()
        list.forEach {
            arr.put(
                JSONObject()
                    .put("id", it.id)
                    .put("address", it.address)
                    .put("body", it.body)
                    .put("date", it.date)
            )
        }
        return arr.toString()
    }
}
