package com.nelyousry.masareef.notify

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import java.util.Calendar

object Reminders {

    private const val PREFS = "masareef_reminder"
    private const val KEY_ON = "on"
    private const val KEY_H = "hour"
    private const val KEY_M = "minute"
    private const val REQ = 4711

    fun isOn(ctx: Context) = prefs(ctx).getBoolean(KEY_ON, false)
    fun hour(ctx: Context) = prefs(ctx).getInt(KEY_H, 21)
    fun minute(ctx: Context) = prefs(ctx).getInt(KEY_M, 0)

    private fun prefs(ctx: Context) = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    private fun pending(ctx: Context): PendingIntent {
        val i = Intent(ctx, ReminderReceiver::class.java)
        return PendingIntent.getBroadcast(
            ctx, REQ, i, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    fun set(ctx: Context, on: Boolean, hour: Int, minute: Int) {
        prefs(ctx).edit().putBoolean(KEY_ON, on).putInt(KEY_H, hour).putInt(KEY_M, minute).apply()
        val am = ctx.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        if (!on) {
            am.cancel(pending(ctx))
            return
        }
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) add(Calendar.DAY_OF_YEAR, 1)
        }
        am.setInexactRepeating(
            AlarmManager.RTC_WAKEUP,
            cal.timeInMillis,
            AlarmManager.INTERVAL_DAY,
            pending(ctx)
        )
    }
}
