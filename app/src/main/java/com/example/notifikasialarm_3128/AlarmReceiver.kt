package com.example.notifikasialarm_3128

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat

// [cite: 35, 36]
class AlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        // 1. Ambil pesan kustom yang dikirim dari MainActivity
        val message = intent.getStringExtra("PESAN") ?: "Waktunya aktivitas!"

        val channelId = "alarm_channel"
        val channelName = "Alarm Channel"

        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // 2. Buat Channel (Wajib untuk Android Oreo+) [cite: 49-53]
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(channelId, channelName, NotificationManager.IMPORTANCE_HIGH)
            notificationManager.createNotificationChannel(channel)
        }

        // 3. Builder Notifikasi [cite: 55-60]
        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_launcher_foreground) // Pastikan ikon ini ada
            .setContentTitle("Alarm Berbunyi!")
            .setContentText(message) // Tampilkan pesan kustom di sini
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)

        // 4. Tampilkan Notifikasi [cite: 62]
        notificationManager.notify(123, builder.build())
    }
}