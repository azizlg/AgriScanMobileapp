package com.agriscan.app.notifications

import android.content.Context
import android.util.Log
import androidx.work.*
import java.util.Calendar
import java.util.concurrent.TimeUnit

/**
 * Manager for scheduling daily spraying condition notifications
 */
object NotificationScheduler {
    
    private const val TAG = "NotificationScheduler"
    private const val WORK_NAME = "daily_spray_notification"
    private const val NOTIFICATION_HOUR = 8 // 8 AM
    private const val NOTIFICATION_MINUTE = 0
    
    /**
     * Schedule daily notification at 8:00 AM
     */
    fun scheduleDailyNotification(context: Context) {
        Log.d(TAG, "Scheduling daily spray notification")
        
        // Calculate initial delay to next 8:00 AM
        val currentTime = Calendar.getInstance()
        val targetTime = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, NOTIFICATION_HOUR)
            set(Calendar.MINUTE, NOTIFICATION_MINUTE)
            set(Calendar.SECOND, 0)
            
            // If it's past 8 AM today, schedule for tomorrow
            if (before(currentTime)) {
                add(Calendar.DAY_OF_MONTH, 1)
            }
        }
        
        val initialDelay = targetTime.timeInMillis - currentTime.timeInMillis
        
        Log.d(TAG, "Initial delay: ${initialDelay / 1000 / 60} minutes")
        
        // Create periodic work request
        val workRequest = PeriodicWorkRequestBuilder<DailySprayNotificationWorker>(
            1, TimeUnit.DAYS
        )
            .setInitialDelay(initialDelay, TimeUnit.MILLISECONDS)
            .setConstraints(
                Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.CONNECTED) // Need internet for weather
                    .build()
            )
            .build()
        
        // Schedule the work
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            WORK_NAME,
            ExistingPeriodicWorkPolicy.REPLACE,
            workRequest
        )
        
        // Save preference that notifications are enabled
        context.getSharedPreferences("AgriScan", Context.MODE_PRIVATE)
            .edit()
            .putBoolean("spray_notifications_enabled", true)
            .apply()
        
        Log.d(TAG, "✅ Daily notification scheduled for 8:00 AM")
    }
    
    /**
     * Cancel daily notifications
     */
    fun cancelDailyNotification(context: Context) {
        Log.d(TAG, "Cancelling daily spray notification")
        
        WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
        
        // Save preference that notifications are disabled
        context.getSharedPreferences("AgriScan", Context.MODE_PRIVATE)
            .edit()
            .putBoolean("spray_notifications_enabled", false)
            .apply()
        
        Log.d(TAG, "✅ Daily notification cancelled")
    }
    
    /**
     * Check if notifications are currently enabled
     */
    fun areNotificationsEnabled(context: Context): Boolean {
        return context.getSharedPreferences("AgriScan", Context.MODE_PRIVATE)
            .getBoolean("spray_notifications_enabled", false)
    }
}
