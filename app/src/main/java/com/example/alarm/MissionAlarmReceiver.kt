package com.example.alarm

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.RingtoneManager
import android.os.Build
import android.speech.tts.TextToSpeech
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R
import com.example.data.localization.stringsFor
import java.util.Locale

class MissionAlarmReceiver : BroadcastReceiver() {
    companion object {
        const val CHANNEL_ID = "mission_morning_alarm"
        const val NOTIF_ID = 7001
    }

    override fun onReceive(context: Context, intent: Intent) {
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val lang = intent.getStringExtra(AlarmScheduler.EXTRA_LANG) ?: "en"
        val snoozeMin = intent.getIntExtra(AlarmScheduler.EXTRA_SNOOZE_MIN, 5)
        val tone = intent.getStringExtra(AlarmScheduler.EXTRA_TONE) ?: "DEFAULT"

        when (intent.action) {
            AlarmScheduler.ACTION_DISMISS -> {
                nm.cancel(NOTIF_ID)
                return
            }
            AlarmScheduler.ACTION_SNOOZE -> {
                nm.cancel(NOTIF_ID)
                AlarmScheduler.scheduleSnooze(context, snoozeMin, lang, tone)
                return
            }
        }

        val s = stringsFor(lang)
        ensureChannel(context, nm)

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val openPi = PendingIntent.getActivity(
            context, 0, openIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val snoozeIntent = Intent(context, MissionAlarmReceiver::class.java).apply {
            action = AlarmScheduler.ACTION_SNOOZE
            putExtra(AlarmScheduler.EXTRA_LANG, lang)
            putExtra(AlarmScheduler.EXTRA_SNOOZE_MIN, snoozeMin)
            putExtra(AlarmScheduler.EXTRA_TONE, tone)
        }
        val snoozePi = PendingIntent.getBroadcast(
            context, 1, snoozeIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val dismissIntent = Intent(context, MissionAlarmReceiver::class.java).apply {
            action = AlarmScheduler.ACTION_DISMISS
        }
        val dismissPi = PendingIntent.getBroadcast(
            context, 2, dismissIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val soundUri = RingtoneManager.getDefaultUri(
            if (tone == "GENTLE") RingtoneManager.TYPE_NOTIFICATION else RingtoneManager.TYPE_ALARM
        )

        val notif = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(if (lang == "hi") "मिशन — सुबह का अलार्म" else "MISSION — Morning Alarm")
            .setContentText(s.alarmVoiceMessage)
            .setStyle(NotificationCompat.BigTextStyle().bigText(s.alarmVoiceMessage))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setAutoCancel(true)
            .setSound(soundUri)
            .setContentIntent(openPi)
            .addAction(0, if (lang == "hi") "स्नूज़ ($snoozeMin मि)" else "Snooze (${snoozeMin}m)", snoozePi)
            .addAction(0, if (lang == "hi") "बंद करें" else "Dismiss", dismissPi)
            .build()

        nm.notify(NOTIF_ID, notif)

        // Speak motivational message using Android TextToSpeech
        val pendingResult = goAsync()
        var tts: TextToSpeech? = null
        tts = TextToSpeech(context.applicationContext) { status ->
            try {
                if (status == TextToSpeech.SUCCESS) {
                    tts?.language = if (lang == "hi") Locale("hi", "IN") else Locale("en", "IN")
                    tts?.speak(s.alarmVoiceMessage, TextToSpeech.QUEUE_FLUSH, null, "mission_alarm_utt")
                }
            } finally {
                pendingResult.finish()
            }
        }

        // Reschedule next repeating day
        val hour = intent.getIntExtra(AlarmScheduler.EXTRA_HOUR, -1)
        val minute = intent.getIntExtra(AlarmScheduler.EXTRA_MINUTE, -1)
        val days = intent.getStringExtra(AlarmScheduler.EXTRA_DAYS_CSV) ?: "1,2,3,4,5,6,7"
        if (hour >= 0 && minute >= 0) {
            AlarmScheduler.scheduleDailyAlarm(
                context, hour, minute, true, lang, snoozeMin, tone, days
            )
        }
    }

    private fun ensureChannel(context: Context, nm: NotificationManager) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                context.getString(R.string.app_name) + " Alarm",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Daily wake-up mission alarm notifications"
                enableVibration(true)
            }
            nm.createNotificationChannel(channel)
        }
    }
}
