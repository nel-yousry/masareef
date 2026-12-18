package com.nelyousry.masareef.notify

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/** بعد ما التليفون يرستر، التذكير بيرجع يشتغل لو كان مفتوح. */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(ctx: Context, intent: Intent?) {
        if (intent?.action != Intent.ACTION_BOOT_COMPLETED) return
        if (!Reminders.isOn(ctx)) return
        Reminders.set(ctx, true, Reminders.hour(ctx), Reminders.minute(ctx))
    }
}
