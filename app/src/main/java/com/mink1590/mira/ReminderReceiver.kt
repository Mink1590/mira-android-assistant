package com.mink1590.mira

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build

internal fun deliverReminderThenConsume(deliverNotification: () -> Unit, consumeReminder: () -> Unit) {
    deliverNotification()
    consumeReminder()
}

object ReminderNotificationAccess {
    fun isAllowed(context: Context): Boolean {
        if (Build.VERSION.SDK_INT >= 33 &&
            context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) return false

        val manager = context.getSystemService(NotificationManager::class.java)
        if (!manager.areNotificationsEnabled()) return false

        if (Build.VERSION.SDK_INT >= 26) {
            val channel = manager.getNotificationChannel(ReminderReceiver.CHANNEL_ID)
            if (channel != null && channel.importance == NotificationManager.IMPORTANCE_NONE) {
                return false
            }
        }
        return true
    }
}

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val message = intent.getStringExtra(EXTRA_MESSAGE) ?: "You asked Mira to remind you."
        val notificationId = intent.getIntExtra(EXTRA_NOTIFICATION_ID, 1001)
        // Keep the reminder persisted if permission was revoked after it was scheduled.
        // Mira will surface it as overdue when opened; restore() can deliver it if permission returns.
        if (!ReminderNotificationAccess.isAllowed(context)) return

        val manager = context.getSystemService(NotificationManager::class.java)

        if (Build.VERSION.SDK_INT >= 26) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Mira reminders",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Reminders scheduled with Mira"
            }
            manager.createNotificationChannel(channel)
        }

        val openApp = PendingIntent.getActivity(
            context,
            notificationId,
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = Notification.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle("Mira reminder")
            .setContentText(message)
            .setContentIntent(openApp)
            .setAutoCancel(true)
            .setDefaults(Notification.DEFAULT_ALL)
            .setCategory(Notification.CATEGORY_REMINDER)
            .build()
        // Consume the persisted reminder only after Android accepts the notification.
        // If delivery throws, the record remains available for a later restore/retry.
        deliverReminderThenConsume(
            deliverNotification = { manager.notify(notificationId, notification) },
            consumeReminder = {
                ReminderStore.remove(context, notificationId)
                ReminderScheduler.removeLegacyId(context, notificationId)
            }
        )
    }

    companion object {
        const val EXTRA_MESSAGE = "com.mink1590.mira.REMINDER_MESSAGE"
        const val EXTRA_NOTIFICATION_ID = "com.mink1590.mira.REMINDER_ID"
        const val CHANNEL_ID = "mira_reminders"
    }
}
