package com.heroes.gpt.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.heroes.gpt.R

class EmulatorService : Service() {

    companion object {
        const val CHANNEL_ID = "emulator_channel"
        const val NOTIFICATION_ID = 1002
    }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val notification = buildNotification("المحاكي يعمل...", 0)
        startForeground(NOTIFICATION_ID, notification)

        Thread {
            for (i in 0..100 step 10) {
                Thread.sleep(300)
                val n = buildNotification("المحاكي يعمل... $i%", i)
                val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                manager.notify(NOTIFICATION_ID, n)
            }
            val done = buildNotification("✅ المحاكي جاهز!", 100)
            val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.notify(NOTIFICATION_ID, done)
            stopSelf()
        }.start()

        return START_NOT_STICKY
    }

    private fun buildNotification(text: String, progress: Int): Notification {
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("HEROES AGENTS - المحاكي")
            .setContentText(text)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setProgress(100, progress, progress < 100)
            .setOngoing(progress < 100)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setAutoCancel(progress >= 100)
            .build()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Emulator Notifications",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "إشعارات المحاكي الداخلي في HEROES AGENTS"
                enableVibration(false)
                setShowBadge(false)
            }
            val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null
}