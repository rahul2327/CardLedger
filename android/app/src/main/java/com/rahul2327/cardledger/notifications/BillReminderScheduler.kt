package com.rahul2327.cardledger.notifications

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.rahul2327.cardledger.MainActivity
import com.rahul2327.cardledger.R
import com.rahul2327.cardledger.data.LocalStorage
import com.rahul2327.cardledger.domain.FinanceEngine
import java.util.Calendar

object BillReminderScheduler {
    const val CHANNEL_ID = "cardledger_bill_reminders"
    const val ACTION_CHECK_BILLS = "com.rahul2327.cardledger.ACTION_CHECK_BILLS"
    const val EXTRA_OPEN_TAB = "open_tab"
    const val EXTRA_OPEN_QUICK_ADD = "open_quick_add"

    private const val ALARM_REQUEST_CODE = 4201
    private const val PREFS_NAME = "cardledger_bill_notif_log"

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Bill Due Reminders",
                NotificationManager.IMPORTANCE_DEFAULT,
            ).apply {
                description = "Offline reminders 3 days before, 1 day before, and on your credit card bill due dates."
            }
            nm.createNotificationChannel(channel)
        }
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun scheduleDailyCheck(context: Context) {
        val appContext = context.applicationContext
        ensureChannel(appContext)
        val alarmManager = appContext.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val pi = buildAlarmPendingIntent(appContext)

        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 9)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) {
                add(Calendar.DAY_OF_MONTH, 1)
            }
        }

        alarmManager.setInexactRepeating(
            AlarmManager.RTC_WAKEUP,
            cal.timeInMillis,
            AlarmManager.INTERVAL_DAY,
            pi,
        )
    }

    fun cancelDailyCheck(context: Context) {
        val appContext = context.applicationContext
        val alarmManager = appContext.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        alarmManager.cancel(buildAlarmPendingIntent(appContext))
    }

    private fun buildAlarmPendingIntent(context: Context): PendingIntent {
        val intent = Intent(context, BillReminderReceiver::class.java).apply {
            action = ACTION_CHECK_BILLS
        }
        return PendingIntent.getBroadcast(
            context,
            ALARM_REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    /**
     * Checks local bills and posts offline notifications for unpaid statements
     * due in 3 days, tomorrow, today, or overdue. Returns count of notifications posted.
     */
    fun checkAndNotifyDueBills(context: Context, forceCheck: Boolean = false): Int {
        val appContext = context.applicationContext
        if (!hasNotificationPermission(appContext)) return 0

        val storage = LocalStorage(appContext)
        val data = storage.loadAll()
        if (!data.settings.billNotificationsEnabled && !forceCheck) return 0

        ensureChannel(appContext)
        val today = FinanceEngine.getTodayDateString()
        val summary = FinanceEngine.computeDashboardSummary(
            settings = data.settings,
            cards = data.cards,
            transactions = data.transactions,
            today = today,
            recurringItems = data.recurringItems,
        )

        val nm = appContext.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return 0
        val logPrefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val hideAmounts = storage.isHideBalancesCached()
        var postedCount = 0

        for (item in summary.upcomingDueBills) {
            val days = item.daysUntilDue
            val shouldAlert = when {
                forceCheck -> days <= 7
                else -> days < 0 || days == 0 || days == 1 || days == 3
            }
            if (!shouldAlert) continue

            val dedupKey = "sent_${item.card.id}_${item.statement.cycleKey}_$today"
            if (!forceCheck && logPrefs.getBoolean(dedupKey, false)) continue

            val urgencyTitle = when {
                days < 0 -> "${item.card.name} bill overdue (${-days}d)"
                days == 0 -> "${item.card.name} bill due today"
                days == 1 -> "${item.card.name} bill due tomorrow"
                else -> "${item.card.name} bill due in $days days"
            }
            val amountLabel = if (hideAmounts) {
                "Open CardLedger to view bill amount"
            } else {
                val amt = FinanceEngine.formatMoney(item.statement.remainingAmount, data.settings.currency)
                "$amt remaining · Due ${FinanceEngine.formatShortDate(item.statement.dueDate)}"
            }

            val openIntent = Intent(appContext, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                putExtra(EXTRA_OPEN_TAB, "bills")
            }
            val notifId = ("${item.card.id}_${item.statement.cycleKey}".hashCode() and 0x7FFFFFFF) + 100
            val contentPi = PendingIntent.getActivity(
                appContext,
                notifId,
                openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )

            val notification = NotificationCompat.Builder(appContext, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_stat_bill)
                .setContentTitle(urgencyTitle)
                .setContentText(amountLabel)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setAutoCancel(true)
                .setContentIntent(contentPi)
                .build()

            nm.notify(notifId, notification)
            logPrefs.edit().putBoolean(dedupKey, true).apply()
            postedCount += 1
        }
        return postedCount
    }
}
