package com.jrockgym.app.util

import java.text.SimpleDateFormat
import java.util.*

object DateUtils {
    private val displayFormat = SimpleDateFormat("dd MMM yyyy", Locale("id", "ID"))
    private val displayTimeFormat = SimpleDateFormat("dd MMM yyyy HH:mm", Locale("id", "ID"))
    private val timeFormat = SimpleDateFormat("HH:mm", Locale("id", "ID"))
    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    fun formatDate(timestamp: Long): String =
        if (timestamp == 0L) "-" else displayFormat.format(Date(timestamp))

    fun formatDateTime(timestamp: Long): String =
        if (timestamp == 0L) "-" else displayTimeFormat.format(Date(timestamp))

    fun formatTime(timestamp: Long): String =
        if (timestamp == 0L) "-" else timeFormat.format(Date(timestamp))

    fun formatIso(timestamp: Long): String =
        if (timestamp == 0L) "-" else dateFormat.format(Date(timestamp))

    fun startOfDay(timestamp: Long = System.currentTimeMillis()): Long {
        val cal = Calendar.getInstance()
        cal.timeInMillis = timestamp
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    fun endOfDay(timestamp: Long = System.currentTimeMillis()): Long {
        val cal = Calendar.getInstance()
        cal.timeInMillis = timestamp
        cal.set(Calendar.HOUR_OF_DAY, 23)
        cal.set(Calendar.MINUTE, 59)
        cal.set(Calendar.SECOND, 59)
        cal.set(Calendar.MILLISECOND, 999)
        return cal.timeInMillis
    }

    fun addMonths(timestamp: Long, months: Int): Long {
        val cal = Calendar.getInstance()
        cal.timeInMillis = timestamp
        cal.add(Calendar.MONTH, months)
        return cal.timeInMillis
    }

    fun addYears(timestamp: Long, years: Int): Long {
        val cal = Calendar.getInstance()
        cal.timeInMillis = timestamp
        cal.add(Calendar.YEAR, years)
        return cal.timeInMillis
    }

    fun daysUntil(timestamp: Long): Long {
        val today = startOfDay()
        val target = startOfDay(timestamp)
        return (target - today) / (24 * 60 * 60 * 1000)
    }

    fun isSunday(): Boolean = Calendar.getInstance().get(Calendar.DAY_OF_WEEK) == Calendar.SUNDAY

    fun millisUntilNextSyncTime(hour: Int = 20, minute: Int = 15): Long {
        val cal = Calendar.getInstance()
        val now = cal.timeInMillis
        cal.set(Calendar.HOUR_OF_DAY, hour)
        cal.set(Calendar.MINUTE, minute)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        if (cal.timeInMillis <= now) {
            cal.add(Calendar.DAY_OF_YEAR, 1)
        }
        return cal.timeInMillis - now
    }

    fun formatDuration(startMs: Long, endMs: Long): String {
        if (endMs == 0L) return "Masih di dalam"
        val diffMs = endMs - startMs
        val hours = diffMs / (1000 * 60 * 60)
        val minutes = (diffMs % (1000 * 60 * 60)) / (1000 * 60)
        return if (hours > 0) "${hours}j ${minutes}m" else "${minutes}m"
    }
}
