package com.example.alarmhostage

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.room.Room
import com.example.alarmhostage.data.AlarmDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val db = Room.databaseBuilder(context, AlarmDatabase::class.java, "alarm_hostage_db").build()
                db.alarmDao().observeAll().first().filter { it.enabled }.forEach {
                    AlarmScheduling.schedule(context, it)
                }
                db.close()
            } finally {
                pending.finish()
            }
        }
    }
}
