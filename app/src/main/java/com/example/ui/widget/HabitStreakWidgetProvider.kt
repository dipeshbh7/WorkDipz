package com.example.ui.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import com.example.data.StreakCalculator
import com.example.data.local.AppDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class HabitStreakWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                kotlinx.coroutines.withTimeoutOrNull(5000) {
                    appWidgetIds.forEach { appWidgetId ->
                        updateAppWidgetInternal(context, appWidgetManager, appWidgetId)
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                pendingResult.finish()
            }
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == AppWidgetManager.ACTION_APPWIDGET_UPDATE || 
            intent.action == ACTION_WIDGET_UPDATE) {
            val appWidgetManager = AppWidgetManager.getInstance(context)
            val componentName = ComponentName(context, HabitStreakWidgetProvider::class.java)
            val appWidgetIds = appWidgetManager.getAppWidgetIds(componentName)
            
            val pendingResult = goAsync()
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    kotlinx.coroutines.withTimeoutOrNull(5000) {
                        appWidgetIds.forEach { appWidgetId ->
                            updateAppWidgetInternal(context, appWidgetManager, appWidgetId)
                        }
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                } finally {
                    pendingResult.finish()
                }
            }
        }
    }

    companion object {
        const val ACTION_WIDGET_UPDATE = "com.example.ui.widget.ACTION_WIDGET_UPDATE"

        fun triggerUpdate(context: Context) {
            val intent = Intent(context, HabitStreakWidgetProvider::class.java).apply {
                action = ACTION_WIDGET_UPDATE
            }
            context.sendBroadcast(intent)
        }

        private suspend fun updateAppWidgetInternal(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int
        ) {
            val views = RemoteViews(context.packageName, R.layout.widget_streak)

            // Clicking any element launches the main app
            val pendingIntent = PendingIntent.getActivity(
                context,
                0,
                Intent(context, MainActivity::class.java),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_brand, pendingIntent)
            views.setOnClickPendingIntent(R.id.widget_streak_count, pendingIntent)
            views.setOnClickPendingIntent(R.id.widget_longest_streak, pendingIntent)

            // Dynamic Brand Text
            views.setTextViewText(R.id.widget_brand, "workDipZ")

            try {
                val db = AppDatabase.getDatabase(context.applicationContext)
                val tasks = db.taskDao().getAllTasksSync()
                
                val completedDates = tasks
                    .filter { it.completed && it.date.isNotEmpty() }
                    .map { it.date }
                
                val streakState = StreakCalculator.calculateStreak(completedDates)

                views.setTextViewText(R.id.widget_streak_count, "${streakState.currentStreak}")
                views.setTextViewText(R.id.widget_longest_streak, "Longest: ${streakState.longestStreak} days")
            } catch (e: Exception) {
                views.setTextViewText(R.id.widget_streak_count, "0")
                views.setTextViewText(R.id.widget_longest_streak, "Longest: 0 days")
            } finally {
                appWidgetManager.updateAppWidget(appWidgetId, views)
            }
        }
    }
}
