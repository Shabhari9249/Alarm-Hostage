package com.example.alarmhostage

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val id = intent.getIntExtra("alarmId", 1)
        val label = intent.getStringExtra("label") ?: "Wake up!"
        val selfie = intent.getStringExtra("selfieUri") ?: ""

        val channelId = "alarm_hostage_channel"
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= 26) {
            manager.createNotificationChannel(
                NotificationChannel(channelId, "Alarm Hostage alerts", NotificationManager.IMPORTANCE_HIGH)
            )
        }

        val snoozeIntent = Intent(context, SnoozeReceiver::class.java).apply {
            putExtra("alarmId", id)
            putExtra("label", label)
            putExtra("selfieUri", selfie)
        }
        val snoozePending = PendingIntent.getBroadcast(
            context, id + 200000, snoozeIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val shareIntent = Intent(context, ShareSelfieActivity::class.java).apply {
            putExtra("selfieUri", selfie)
            putExtra("alarmLabel", label)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val sharePending = PendingIntent.getActivity(
            context, id + 300000, shareIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle("ALARM HOSTAGE: $label")
            .setContentText("Wake up! Snooze and your pre-approved selfie challenge awaits.")
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setAutoCancel(true)
            .addAction(android.R.drawable.ic_media_pause, "Snooze 5 min", snoozePending)
            .addAction(android.R.drawable.ic_menu_share, "Share selfie", sharePending)
            .build()

        try { NotificationManagerCompat.from(context).notify(id, notification) } catch (_: SecurityException) { }
    }
}
