package com.nelyousry.masareef.notify

import android.Manifest
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import com.nelyousry.masareef.sms.SmsReader
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/** بيدور على رسايل بنك جديدة ويطلع إشعار — من غير صلاحية إنترنت. */
class BankSmsReceiver : BroadcastReceiver() {

    override fun onReceive(ctx: Context, intent: Intent?) {
        val granted = ContextCompat.checkSelfPermission(ctx, Manifest.permission.READ_SMS) ==
            PackageManager.PERMISSION_GRANTED
        if (!granted) return

        val pending = goAsync()
        val app = ctx.applicationContext
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val prefs = app.getSharedPreferences("masareef_sms_seen", Context.MODE_PRIVATE)
                val last = prefs.getLong("last", 0L)
                val since = if (last > 0) last else System.currentTimeMillis()
                val messages = SmsReader.fetch(app, since = since)
                if (messages.isNotEmpty()) {
                    Notifications.ensureChannels(app)
                    Notifications.show(
                        app,
                        id = 2001,
                        channel = Notifications.CH_BANK,
                        title = if (messages.size == 1) "رسالة بنك جديدة"
                        else messages.size.toString() + " رسايل بنك جديدة",
                        text = "افتح مصاريفي وراجعها."
                    )
                }
                prefs.edit().putLong("last", System.currentTimeMillis()).apply()
            } finally {
                pending.finish()
            }
        }
    }
}
