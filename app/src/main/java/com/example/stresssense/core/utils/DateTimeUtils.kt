package com.example.stresssense.core.utils

import com.example.stresssense.core.constants.AppConstants
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

/**
 * Utility functions for date and time operations
 */
object DateTimeUtils {

    private val dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")
    private val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")
    private val dateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")

    /**
     * Check if current time is within night hours (12 AM - 6 AM)
     */
    fun isNightTime(): Boolean {
        val currentHour = LocalTime.now().hour
        return currentHour in AppConstants.NIGHT_START_HOUR until AppConstants.NIGHT_END_HOUR
    }

    /**
     * Check if given timestamp is within night hours
     */
    fun isNightTime(timestamp: Long): Boolean {
        val hour = Instant.ofEpochMilli(timestamp)
            .atZone(ZoneId.systemDefault())
            .hour
        return hour in AppConstants.NIGHT_START_HOUR until AppConstants.NIGHT_END_HOUR
    }

    /**
     * Get start of today as epoch millis
     */
    fun getStartOfDay(): Long {
        return LocalDate.now()
            .atStartOfDay(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()
    }

    /**
     * Get start of current week as epoch millis
     */
    fun getStartOfWeek(): Long {
        return LocalDate.now()
            .minusDays(LocalDate.now().dayOfWeek.value.toLong() - 1)
            .atStartOfDay(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()
    }

    /**
     * Get start of current month as epoch millis
     */
    fun getStartOfMonth(): Long {
        return LocalDate.now()
            .withDayOfMonth(1)
            .atStartOfDay(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()
    }

    /**
     * Format milliseconds to readable duration (e.g., "2h 30m")
     */
    fun formatDuration(millis: Long): String {
        val hours = millis / (1000 * 60 * 60)
        val minutes = (millis % (1000 * 60 * 60)) / (1000 * 60)
        return when {
            hours > 0 -> "${hours}h ${minutes}m"
            else -> "${minutes}m"
        }
    }

    /**
     * Format timestamp to date string
     */
    fun formatDate(timestamp: Long): String {
        return Instant.ofEpochMilli(timestamp)
            .atZone(ZoneId.systemDefault())
            .format(dateFormatter)
    }

    /**
     * Format timestamp to time string
     */
    fun formatTime(timestamp: Long): String {
        return Instant.ofEpochMilli(timestamp)
            .atZone(ZoneId.systemDefault())
            .format(timeFormatter)
    }

    /**
     * Get current timestamp
     */
    fun now(): Long = System.currentTimeMillis()

    /**
     * Get hours ago from now
     */
    fun hoursAgo(hours: Int): Long {
        return Instant.now()
            .minus(hours.toLong(), ChronoUnit.HOURS)
            .toEpochMilli()
    }

    /**
     * Get days ago from now
     */
    fun daysAgo(days: Int): Long {
        return Instant.now()
            .minus(days.toLong(), ChronoUnit.DAYS)
            .toEpochMilli()
    }
}
