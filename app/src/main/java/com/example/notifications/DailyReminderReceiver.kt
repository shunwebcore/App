package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class DailyReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pendingCount = intent.getIntExtra(EXTRA_PENDING_COUNT, -1)
        val classesCount = intent.getIntExtra(EXTRA_CLASSES_COUNT, -1)
        ReminderScheduler.showReminderNotification(
            context = context,
            pendingTasks = pendingCount,
            classesToday = classesCount
        )
    }

    companion object {
        const val EXTRA_PENDING_COUNT = "extra_pending_count"
        const val EXTRA_CLASSES_COUNT = "extra_classes_count"
    }
}
