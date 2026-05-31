package com.scheduling.app.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.scheduling.app.data.AppDatabase
import com.scheduling.app.ui.MainActivity
import kotlinx.coroutines.*

class ReminderService : Service() {
    
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private lateinit var db: AppDatabase
    private var checkJob: Job? = null
    
    companion object {
        const val CHANNEL_ID = "reminder_channel"
        const val NOTIFICATION_ID = 1001
        private const val CHECK_INTERVAL = 60000L // 1 minute
    }
    
    override fun onCreate() {
        super.onCreate()
        db = AppDatabase.getInstance(this)
        createNotificationChannel()
        startReminderCheck()
    }
    
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        startForeground(NOTIFICATION_ID, buildNotification("جاري فحص التذكيرات..."))
        return START_STICKY
    }
    
    private fun startReminderCheck() {
        checkJob = scope.launch {
            while (isActive) {
                try {
                    checkAndNotifyReminders()
                    delay(CHECK_INTERVAL)
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }
    
    private suspend fun checkAndNotifyReminders() {
        val currentTime = System.currentTimeMillis()
        val reminders = db.reminderDao().getPendingReminders(currentTime).value ?: return
        
        for (reminder in reminders) {
            if (reminder.reminderTime <= currentTime && !reminder.isNotified) {
                val event = db.eventDao().getById(reminder.eventId)
                if (event != null) {
                    showNotification(event.title, event.description)
                    db.reminderDao().markAsNotified(reminder.id, currentTime)
                }
            }
        }
    }
    
    private fun showNotification(title: String, description: String) {
        val intent = Intent(this, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            this, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(description)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .build()
        
        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(System.currentTimeMillis().toInt(), notification)
    }
    
    private fun buildNotification(message: String): android.app.Notification {
        val intent = Intent(this, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            this, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("تطبيق الجدولة")
            .setContentText(message)
            .setContentIntent(pendingIntent)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }
    
    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "التذكيرات",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "تذكيرات الأحداث"
            }
            val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }
    
    override fun onDestroy() {
        super.onDestroy()
        checkJob?.cancel()
        scope.cancel()
    }
    
    override fun onBind(intent: Intent?): IBinder? = null
}
