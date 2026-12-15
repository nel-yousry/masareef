package com.nelyousry.masareef.notify

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(ctx: Context, intent: Intent?) {
        Notifications.ensureChannels(ctx)
        Notifications.show(
            ctx,
            id = 1001,
            channel = Notifications.CH_REMINDER,
            title = "سجّل مصروف النهاردة",
            text = "دقيقة واحدة وتكون خلصت.",
            action = "com.nelyousry.masareef.NEW_EXPENSE"
        )
    }
}
