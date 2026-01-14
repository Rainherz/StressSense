package com.example.stresssense.core.utils

import com.example.stresssense.core.constants.AppConstants
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

object DateTimeUtils {

    private val dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")
    private val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")
    private val dateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")

    fun isNightTime(): Boolean {
        val currentHour = LocalTime.now().hour
        return currentHour in AppConstants.NIGHT_START_HOUR until AppConstants.NIGHT_END_HOUR
    }

    fun isNightTime(timestamp: Long): Boolean {
        val hour = Instant.ofEpochMilli(timestamp)
            .atZone(ZoneId.systemDefault())
            .hour
        return hour in AppConstants.NIGHT_START_HOUR until AppConstants.NIGHT_END_HOUR
    }

    fun getStartOfDay(): Long {
        return LocalDate.now()
            .atStartOfDay(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()
    }

    fun getStartOfWeek(): Long {
        return LocalDate.now()
            .minusDays(LocalDate.now().dayOfWeek.value.toLong() - 1)
            .atStartOfDay(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()
    }

    fun getStartOfMonth(): Long {
        return LocalDate.now()
            .withDayOfMonth(1)
            .atStartOfDay(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()
    }

    fun formatDuration(millis: Long): String {
        val hours = millis / (1000 * 60 * 60)
        val minutes = (millis % (1000 * 60 * 60)) / (1000 * 60)
        return when {
            hours > 0 -> "${hours}h ${minutes}m"
            else -> "${minutes}m"
        }
    }

    fun formatDate(timestamp: Long): String {
        return Instant.ofEpochMilli(timestamp)
            .atZone(ZoneId.systemDefault())
            .format(dateFormatter)
    }

    fun formatTime(timestamp: Long): String {
        return Instant.ofEpochMilli(timestamp)
            .atZone(ZoneId.systemDefault())
            .format(timeFormatter)
    }

    fun now(): Long = System.currentTimeMillis()

    fun hoursAgo(hours: Int): Long {
        return Instant.now()
            .minus(hours.toLong(), ChronoUnit.HOURS)
            .toEpochMilli()
    }

    fun daysAgo(days: Int): Long {
        return Instant.now()
            .minus(days.toLong(), ChronoUnit.DAYS)
            .toEpochMilli()
    }
}
