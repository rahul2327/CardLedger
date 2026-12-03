package com.rahul2327.cardledger.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.widget.RemoteViews
import com.rahul2327.cardledger.MainActivity
import com.rahul2327.cardledger.R
import com.rahul2327.cardledger.data.LocalStorage
import com.rahul2327.cardledger.domain.FinanceEngine
import com.rahul2327.cardledger.notifications.BillReminderScheduler

class CardLedgerWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray,
    ) {
        for (appWidgetId in appWidgetIds) {
            updateWidget(context, appWidgetManager, appWidgetId)
        }
    }

    companion object {
        private const val REQUEST_OPEN_APP = 2000
        private const val REQUEST_QUICK_ADD = 2001

        fun requestUpdate(context: Context) {
            val appContext = context.applicationContext
            val manager = AppWidgetManager.getInstance(appContext)
            val ids = manager.getAppWidgetIds(
                ComponentName(appContext, CardLedgerWidgetProvider::class.java),
            )
            if (ids.isEmpty()) return
            for (id in ids) {
                updateWidget(appContext, manager, id)
            }
        }

        private fun updateWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int,
        ) {
            val storage = LocalStorage(context)
            val data = storage.loadAll()
            val hideBalances = storage.isHideBalancesCached()
            val today = FinanceEngine.getTodayDateString()
            val summary = FinanceEngine.computeDashboardSummary(
                settings = data.settings,
                cards = data.cards,
                transactions = data.transactions,
                today = today,
                recurringItems = data.recurringItems,
            )
            val currency = data.settings.currency
            val masked = "${currency.symbol}••••"

            val netText = if (hideBalances) {
                masked
            } else {
                FinanceEngine.formatMoney(summary.balanceAfterCCPayments, currency)
            }
            val ccDuesText = if (hideBalances) {
                masked
            } else {
                FinanceEngine.formatMoney(summary.personalCCOutstanding, currency, compact = true)
            }

            val nextBill = summary.upcomingDueBills.firstOrNull()
            val nextDueText = if (nextBill != null) {
                val dueLabel = when {
                    nextBill.daysUntilDue < 0 -> "Overdue ${-nextBill.daysUntilDue}d"
                    nextBill.daysUntilDue == 0 -> "Due today"
                    nextBill.daysUntilDue == 1 -> "Due tomorrow"
                    else -> FinanceEngine.formatDayMonth(nextBill.statement.dueDate)
                }
                "${nextBill.card.name} · $dueLabel"
            } else if (data.cards.isEmpty()) {
                "No cards added"
            } else {
                "All bills clear"
            }

            val views = RemoteViews(context.packageName, R.layout.widget_cardledger)
            views.setTextViewText(R.id.widget_net_value, netText)
            views.setTextColor(
                R.id.widget_net_value,
                if (summary.balanceAfterCCPayments < 0.0 && !hideBalances) {
                    Color.parseColor("#F2B8B5")
                } else {
                    Color.parseColor("#82D5C5")
                },
            )
            views.setTextViewText(R.id.widget_cc_dues_value, ccDuesText)
            views.setTextViewText(R.id.widget_next_due_value, nextDueText)

            val openAppIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            }
            val openAppPi = PendingIntent.getActivity(
                context,
                REQUEST_OPEN_APP,
                openAppIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
            views.setOnClickPendingIntent(R.id.widget_root, openAppPi)

            val quickAddIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                putExtra(BillReminderScheduler.EXTRA_OPEN_QUICK_ADD, true)
            }
            val quickAddPi = PendingIntent.getActivity(
                context,
                REQUEST_QUICK_ADD,
                quickAddIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
            views.setOnClickPendingIntent(R.id.widget_add_button, quickAddPi)

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}
