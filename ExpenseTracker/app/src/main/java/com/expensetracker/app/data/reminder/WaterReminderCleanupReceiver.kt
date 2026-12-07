package com.expensetracker.app.data.reminder

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationManagerCompat
import androidx.room.Room
import com.expensetracker.app.data.local.ExpenseDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * One-time cleanup for installations upgrading from a version that scheduled
 * hydration alarms. It deliberately does not schedule any future reminders.
 */
class WaterReminderCleanupReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_MY_PACKAGE_REPLACED) return

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            var database: ExpenseDatabase? = null
            try {
                val db = Room.databaseBuilder(
                    context.applicationContext,
                    ExpenseDatabase::class.java,
                    ExpenseDatabase.DATABASE_NAME,
                ).addMigrations(*ExpenseDatabase.allMigrations()).build()
                database = db

                val alarmManager = context.getSystemService(AlarmManager::class.java)
                val notifications = NotificationManagerCompat.from(context)
                db.waterDao().getAllSettingsForCleanup().forEach { settings ->
                    val profileCode = (settings.profileId % 100000).toInt()

                    val alarmIntent = Intent().setClassName(
                        context.packageName,
                        "com.expensetracker.app.data.reminder.WaterReminderReceiver",
                    )
                    val alarmPendingIntent = PendingIntent.getBroadcast(
                        context,
                        900000 + profileCode,
                        alarmIntent,
                        PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE,
                    )
                    alarmPendingIntent?.let {
                        alarmManager.cancel(it)
                        it.cancel()
                    }

                    val actionIntent = Intent().setClassName(
                        context.packageName,
                        "com.expensetracker.app.data.reminder.WaterReminderActionReceiver",
                    )
                    PendingIntent.getBroadcast(
                        context,
                        920000 + profileCode,
                        actionIntent,
                        PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE,
                    )?.cancel()

                    notifications.cancel(910000 + profileCode)
                }
            } catch (_: Exception) {
                // Cleanup is best-effort and must never prevent the app from opening.
            } finally {
                database?.close()
                pendingResult.finish()
            }
        }
    }
}
