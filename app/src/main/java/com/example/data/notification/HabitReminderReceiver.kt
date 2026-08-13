package com.example.data.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class HabitReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val habitId = intent.getLongExtra("HABIT_ID", 0L)
        val habitName = intent.getStringExtra("HABIT_NAME") ?: "Your Habit"
        if (habitId != 0L) {
            NotificationHelper.showNotification(context, habitId, habitName)
        }
    }
}
