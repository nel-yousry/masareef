package com.nelyousry.masareef.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.nelyousry.masareef.MainActivity
import com.nelyousry.masareef.R
import com.nelyousry.masareef.data.AppDb
import com.nelyousry.masareef.data.Calc
import com.nelyousry.masareef.data.Fmt
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/** دجت الشاشة الرئيسية: مصروف النهاردة والمتبقي الشهر ده. */
class MasareefWidget : AppWidgetProvider() {

    override fun onUpdate(ctx: Context, manager: AppWidgetManager, ids: IntArray) {
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val dao = AppDb.get(ctx).dao()
                val all = dao.allTxs().first()
                val month = Fmt.month()
                val today = Fmt.today()
                val todaySpent = all.filter { it.date == today && it.type == "expense" }.sumOf { it.amount }
                val monthTxs = all.filter { it.date.startsWith(month) }
                val budget = dao.cats().first().sumOf { it.budget }
                val spent = Calc.expense(monthTxs)
                val left = if (budget > 0) budget - spent else Calc.income(monthTxs) - spent

                ids.forEach { id ->
                    val v = RemoteViews(ctx.packageName, R.layout.widget)
                    v.setTextViewText(R.id.w_title, Fmt.monthLabel(month))
                    v.setTextViewText(R.id.w_today_val, Fmt.money(todaySpent))
                    v.setTextViewText(R.id.w_left_val, Fmt.money(left))
                    v.setOnClickPendingIntent(R.id.w_today_val, openApp(ctx))
                    v.setOnClickPendingIntent(R.id.w_left_val, openApp(ctx))
                    manager.updateAppWidget(id, v)
                }
            } finally {
                pending.finish()
            }
        }
    }

    private fun openApp(ctx: Context): PendingIntent {
        val i = Intent(ctx, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        return PendingIntent.getActivity(
            ctx, 0, i, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    companion object {
        /** بينادي عليه بعد أي حركة عشان الدجت يتحدّث فورًا. */
        fun refresh(ctx: Context) {
            runCatching {
                val manager = AppWidgetManager.getInstance(ctx)
                val ids = manager.getAppWidgetIds(ComponentName(ctx, MasareefWidget::class.java))
                if (ids.isNotEmpty()) {
                    val i = Intent(ctx, MasareefWidget::class.java).apply {
                        action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
                        putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids)
                    }
                    ctx.sendBroadcast(i)
                }
            }
        }
    }
}
