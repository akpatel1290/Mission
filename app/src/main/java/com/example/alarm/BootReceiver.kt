package com.example.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        val prefs = context.getSharedPreferences("mission_alarm_prefs", Context.MODE_PRIVATE)
        if (!prefs.getBoolean("enabled", false)) return
        AlarmScheduler.scheduleDailyAlarm(
            context = context,
            hour = prefs.getInt("hour", 5),
            minute = prefs.getInt("minute", 0),
            enabled = true,
            language = prefs.getString("lang", "en") ?: "en",
            snoozeMinutes = prefs.getInt("snooze", 5),
            tone = prefs.getString("tone", "DEFAULT") ?: "DEFAULT",
            daysCsv = prefs.getString("days", "1,2,3,4,5,6,7") ?: "1,2,3,4,5,6,7"
        )
    }
}
