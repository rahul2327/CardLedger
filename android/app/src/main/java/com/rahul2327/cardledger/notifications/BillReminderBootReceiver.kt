package com.rahul2327.cardledger.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.rahul2327.cardledger.data.LocalStorage

class BillReminderBootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action ?: return
        if (action != Intent.ACTION_BOOT_COMPLETED && action != Intent.ACTION_MY_PACKAGE_REPLACED) return
        val storage = LocalStorage(context.applicationContext)
        if (storage.isBillNotificationsCached()) {
            BillReminderScheduler.scheduleDailyCheck(context.applicationContext)
        }
    }
}
