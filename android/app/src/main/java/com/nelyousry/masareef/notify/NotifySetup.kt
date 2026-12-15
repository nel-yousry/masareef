package com.nelyousry.masareef.notify

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent

object NotifySetup {

    private const val REQ = 4712

    /** فحص خفيف كل ربع ساعة برسالة إنذار — من غير WorkManager ولا صلاحيات زيادة. */
    fun start(ctx: Context) {
        Notifications.ensureChannels(ctx)
        val am = ctx.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pi = PendingIntent.getBroadcast(
            ctx, REQ,
            Intent(ctx, BankSmsReceiver::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        runCatching {
            am.setInexactRepeating(
                AlarmManager.RTC,
                System.currentTimeMillis() + 15 * 60 * 1000L,
                15 * 60 * 1000L,
                pi
            )
        }
    }
}
