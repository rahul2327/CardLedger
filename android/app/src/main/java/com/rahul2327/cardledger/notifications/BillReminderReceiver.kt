package com.rahul2327.cardledger.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class BillReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action != BillReminderScheduler.ACTION_CHECK_BILLS) return
        val pendingResult = goAsync()
        Thread {
            try {
                BillReminderScheduler.checkAndNotifyDueBills(context, forceCheck = false)
            } finally {
                pendingResult.finish()
            }
        }.start()
    }
}
