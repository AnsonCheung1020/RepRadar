package com.example.repradar.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.repradar.MainActivity
import com.example.repradar.R
import com.example.repradar.settings.UserSettings

class NotificationHelper(private val context: Context) {
    companion object {
        private const val CHANNEL_ID = "repradar_notifications"
        private const val WORKOUT_REMINDER_CHANNEL_ID = "workout_reminders"
        private const val CHANNEL_NAME = "RepRadar Notifications"
        private const val WORKOUT_REMINDER_CHANNEL_NAME = "Workout Reminders"
    }

    init {
        createNotificationChannels()
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            // Create main notification channel
            val mainChannel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "General notifications from RepRadar"
            }

            // Create workout reminder channel
            val workoutChannel = NotificationChannel(
                WORKOUT_REMINDER_CHANNEL_ID,
                WORKOUT_REMINDER_CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notifications for workout reminders"
            }

            // Register the channels
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(mainChannel)
            notificationManager.createNotificationChannel(workoutChannel)
        }
    }

    fun showNotification(
        title: String,
        message: String,
        notificationId: Int,
        userSettings: UserSettings
    ) {
        // Only show notification if they are enabled in settings
        if (!userSettings.notificationsEnabled || !userSettings.pushNotificationsEnabled) {
            return
        }

        // Create intent to launch app when notification is tapped
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context, 0, intent, PendingIntent.FLAG_IMMUTABLE
        )

        // Build the notification
        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification) // You need to create this icon
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)

        // Show the notification
        with(NotificationManagerCompat.from(context)) {
            try {
                notify(notificationId, builder.build())
            } catch (e: SecurityException) {
                // Handle missing permission gracefully
            }
        }
    }

    fun showWorkoutReminder(
        title: String,
        message: String,
        notificationId: Int,
        userSettings: UserSettings
    ) {
        // Only show notification if they are enabled in settings
        if (!userSettings.notificationsEnabled || !userSettings.pushNotificationsEnabled) {
            return
        }

        // Create intent to launch app when notification is tapped
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context, 0, intent, PendingIntent.FLAG_IMMUTABLE
        )

        // Build the notification
        val builder = NotificationCompat.Builder(context, WORKOUT_REMINDER_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification) // You need to create this icon
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)

        // Show the notification
        with(NotificationManagerCompat.from(context)) {
            try {
                notify(notificationId, builder.build())
            } catch (e: SecurityException) {
                // Handle missing permission gracefully
            }
        }
    }
}
