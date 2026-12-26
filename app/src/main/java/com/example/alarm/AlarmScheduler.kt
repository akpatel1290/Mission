package com.example.alarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import java.util.Calendar

object AlarmScheduler {
    const val ACTION_TRIGGER = "com.aistudio.missionacademy.ALARM_TRIGGER"
    const val ACTION_SNOOZE = "com.aistudio.missionacademy.ALARM_SNOOZE"
    const val ACTION_DISMISS = "com.aistudio.missionacademy.ALARM_DISMISS"
    const val EXTRA_LANG = "extra_lang"
    const val EXTRA_SNOOZE_MIN = "extra_snooze_min"
    const val EXTRA_TONE = "extra_tone"
    const val EXTRA_DAYS_CSV = "extra_days_csv"
    const val EXTRA_HOUR = "extra_hour"
    const val EXTRA_MINUTE = "extra_minute"

    private const val REQ_CODE = 5001

    fun canScheduleExact(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            am.canScheduleExactAlarms()
        } else true
    }

    fun scheduleDailyAlarm(
        context: Context,
        hour: Int,
        minute: Int,
        enabled: Boolean,
        language: String,
        snoozeMinutes: Int,
        tone: String,
        daysCsv: String
    ) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, MissionAlarmReceiver::class.java).apply {
            action = ACTION_TRIGGER
            putExtra(EXTRA_LANG, language)
            putExtra(EXTRA_SNOOZE_MIN, snoozeMinutes)
            putExtra(EXTRA_TONE, tone)
            putExtra(EXTRA_DAYS_CSV, daysCsv)
            putExtra(EXTRA_HOUR, hour)
            putExtra(EXTRA_MINUTE, minute)
        }
        val pi = PendingIntent.getBroadcast(
            context,
            REQ_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        if (!enabled) {
            am.cancel(pi)
            return
        }

        // Persist minimal settings for BootReceiver
        context.getSharedPreferences("mission_alarm_prefs", Context.MODE_PRIVATE).edit()
            .putInt("hour", hour)
            .putInt("minute", minute)
            .putBoolean("enabled", true)
            .putString("lang", language)
            .putInt("snooze", snoozeMinutes)
            .putString("tone", tone)
            .putString("days", daysCsv)
            .apply()

        val allowedDays = daysCsv.split(",").mapNotNull { it.trim().toIntOrNull() }.ifEmpty { listOf(1,2,3,4,5,6,7) }
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
            var guard = 0
            while (guard < 7) {
                val isoDay = when (get(Calendar.DAY_OF_WEEK)) {
                    Calendar.MONDAY -> 1
                    Calendar.TUESDAY -> 2
                    Calendar.WEDNESDAY -> 3
                    Calendar.THURSDAY -> 4
                    Calendar.FRIDAY -> 5
                    Calendar.SATURDAY -> 6
                    Calendar.SUNDAY -> 7
                    else -> 1
                }
                if (isoDay in allowedDays) break
                add(Calendar.DAY_OF_YEAR, 1)
                guard++
            }
        }

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !am.canScheduleExactAlarms()) {
                am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, cal.timeInMillis, pi)
            } else {
                am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, cal.timeInMillis, pi)
            }
        } catch (_: SecurityException) {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, cal.timeInMillis, pi)
        }
    }

    fun scheduleSnooze(context: Context, snoozeMinutes: Int, language: String, tone: String) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, MissionAlarmReceiver::class.java).apply {
            action = ACTION_TRIGGER
            putExtra(EXTRA_LANG, language)
            putExtra(EXTRA_SNOOZE_MIN, snoozeMinutes)
            putExtra(EXTRA_TONE, tone)
        }
        val pi = PendingIntent.getBroadcast(
            context,
            REQ_CODE + 1,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val triggerAt = System.currentTimeMillis() + snoozeMinutes * 60_000L
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !am.canScheduleExactAlarms()) {
                am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi)
            } else {
                am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi)
            }
        } catch (_: SecurityException) {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi)
        }
    }

    fun cancelAll(context: Context) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, MissionAlarmReceiver::class.java).apply { action = ACTION_TRIGGER }
        val pi = PendingIntent.getBroadcast(
            context,
            REQ_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        am.cancel(pi)
        context.getSharedPreferences("mission_alarm_prefs", Context.MODE_PRIVATE)
            .edit().putBoolean("enabled", false).apply()
    }
}
