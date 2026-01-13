package com.agriscan.app.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.agriscan.app.R
import com.agriscan.app.ui.dashboard.DashboardActivity
import com.agriscan.app.data.weather.WeatherRepository
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.runBlocking

/**
 * WorkManager worker for daily spraying condition notifications
 * Sends notification at scheduled time with current weather and spraying recommendation
 */
class DailySprayNotificationWorker(
    private val context: Context,
    workerParams: WorkerParameters
) : Worker(context, workerParams) {

    companion object {
        const val CHANNEL_ID = "spraying_conditions_channel"
        const val NOTIFICATION_ID = 1001
        private const val TAG = "DailySprayWorker"
    }

    override fun doWork(): Result {
        Log.d(TAG, "Starting daily spray notification work")
        
        try {
            // Create notification channel (required for Android 8.0+)
            createNotificationChannel()
            
            // Get weather and spraying condition
            val (condition, title) = getSprayingCondition()
            
            // Send notification
            sendNotification(title, condition)
            
            Log.d(TAG, "✅ Notification sent successfully")
            return Result.success()
            
        } catch (e: Exception) {
            Log.e(TAG, "❌ Error sending notification: ${e.message}", e)
            return Result.retry()
        }
    }

    private fun getSprayingCondition(): Pair<String, String> {
        val weatherRepository = WeatherRepository()
        
        return try {
            // Try to get weather data
            val prefs = context.getSharedPreferences("AgriScan", Context.MODE_PRIVATE)
            val lastCity = prefs.getString("last_city", "London") ?: "London"
            
            // Fetch weather synchronously (we're already in background thread)
            val weatherResult = runBlocking {
                weatherRepository.getWeatherByCity(lastCity)
            }
            
            val weather = weatherResult.getOrNull()
            
            if (weather != null) {
                // Calculate spraying condition
                val windSpeed = weather.wind?.speed ?: 0.0
                val condition = weather.weather.firstOrNull()?.main ?: "Clear"
                
                val sprayCondition = when {
                    condition.contains("Rain", ignoreCase = true) || 
                    condition.contains("Storm", ignoreCase = true) -> "Unfavorable"
                    windSpeed > 15 -> "Moderate"
                    condition.contains("Clear", ignoreCase = true) && windSpeed < 10 -> "Favorable"
                    else -> "Moderate"
                }
                
                val message = when(sprayCondition) {
                    "Favorable" -> "Great conditions for spraying! ☀️ Wind: ${String.format("%.1f", windSpeed)} km/h"
                    "Moderate" -> "Moderate conditions. Wind: ${String.format("%.1f", windSpeed)} km/h. Check before spraying."
                    else -> "Not recommended today. ${condition} conditions detected."
                }
                
                Pair(message, "Spraying Condition: $sprayCondition")
            } else {
                Pair("Check the app for current spraying conditions", "Daily Spraying Reminder")
            }
            
        } catch (e: Exception) {
            Log.e(TAG, "Error fetching weather: ${e.message}")
            Pair("Open app to check today's spraying conditions", "Daily Spraying Reminder")
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = "Spraying Conditions"
            val descriptionText = "Daily notifications about spraying conditions"
            val importance = NotificationManager.IMPORTANCE_DEFAULT
            val channel = NotificationChannel(CHANNEL_ID, name, importance).apply {
                description = descriptionText
                enableVibration(true)
                enableLights(true)
            }
            
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
            
            Log.d(TAG, "Notification channel created")
        }
    }

    private fun sendNotification(title: String, message: String) {
        // Create intent to open app
        val intent = Intent(context, DashboardActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        
        // Build notification
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification) // You need to add this icon
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()
        
        // Show notification
        with(NotificationManagerCompat.from(context)) {
            try {
                notify(NOTIFICATION_ID, notification)
                Log.d(TAG, "Notification displayed")
            } catch (e: SecurityException) {
                Log.e(TAG, "Permission denied for notification: ${e.message}")
            }
        }
    }
}
