package com.example.alarmhostage

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.widget.Toast

class SnoozeReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val id = intent.getIntExtra("alarmId", 1)
        val label = intent.getStringExtra("label") ?: "Wake up!"
        val selfie = intent.getStringExtra("selfieUri") ?: ""
        AlarmScheduling.snooze(context, id, label, selfie, 5)
        Toast.makeText(context, "Snoozed for 5 minutes. Your challenge is waiting!", Toast.LENGTH_LONG).show()
    }
}
