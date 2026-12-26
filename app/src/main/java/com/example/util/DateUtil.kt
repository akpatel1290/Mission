package com.example.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object DateUtil {
    fun todayKey(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return sdf.format(Date())
    }

    fun dayKeyDaysAgo(daysAgo: Int): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -daysAgo)
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
    }

    fun shortWeekdayLabel(daysAgo: Int, isHindi: Boolean): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -daysAgo)
        val locale = if (isHindi) Locale("hi", "IN") else Locale.ENGLISH
        return SimpleDateFormat("EEE", locale).format(cal.time)
    }

    fun formattedToday(isHindi: Boolean): String {
        val locale = if (isHindi) Locale("hi", "IN") else Locale.ENGLISH
        return SimpleDateFormat("EEEE, d MMM yyyy", locale).format(Date())
    }

    fun formatDuration(seconds: Int): String {
        val hrs = seconds / 3600
        val mins = (seconds % 3600) / 60
        val secs = seconds % 60
        return if (hrs > 0) {
            String.format(Locale.US, "%d:%02d:%02d", hrs, mins, secs)
        } else {
            String.format(Locale.US, "%02d:%02d", mins, secs)
        }
    }

    fun formatPace(secPerKm: Int): String {
        if (secPerKm <= 0) return "--:--"
        val mins = secPerKm / 60
        val secs = secPerKm % 60
        return String.format(Locale.US, "%d:%02d", mins, secs)
    }

    fun formatTime12h(hour: Int, minute: Int): String {
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
        }
        return SimpleDateFormat("hh:mm a", Locale.US).format(cal.time)
    }
}
