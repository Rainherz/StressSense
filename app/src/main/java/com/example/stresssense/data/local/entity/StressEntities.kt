package com.example.stresssense.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

/**
 * Room entity for storing stress analysis results
 */
@Entity(tableName = "stress_results")
data class StressResultEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val timestamp: Long,
    val stressLevel: Int, // 0-3 mapping to StressLevel enum
    val stressScore: Int, // 0-100
    val confidence: Float,
    val factorsJson: String, // JSON serialized contributing factors
    val recommendationsJson: String // JSON serialized recommendations
)

/**
 * Room entity for screen usage events
 */
@Entity(tableName = "screen_usage_events")
data class ScreenUsageEventEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val timestamp: Long,
    val eventType: String, // "UNLOCK", "SCREEN_ON", "SCREEN_OFF"
    val sessionDurationMs: Long = 0
)

/**
 * Room entity for notification events
 */
@Entity(tableName = "notification_events")
data class NotificationEventEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val timestamp: Long,
    val packageName: String,
    val category: String,
    val notificationId: String,
    val wasOpened: Boolean = false,
    val responseTimeMs: Long = 0,
    val wasIgnored: Boolean = false
)

/**
 * Room entity for typing sessions
 */
@Entity(tableName = "typing_sessions")
data class TypingSessionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val timestamp: Long,
    val totalChars: Int,
    val backspaceCount: Int,
    val durationMs: Long,
    val averageIntervalMs: Long
)

/**
 * Room entity for app usage snapshots
 */
@Entity(tableName = "app_usage")
data class AppUsageEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val date: Long, // Start of day timestamp
    val packageName: String,
    val appName: String,
    val usageTimeMs: Long,
    val launchCount: Int,
    val category: String,
    val lastUsed: Long
)

/**
 * Room entity for chat messages
 */
@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey
    val id: String,
    val sessionId: String,
    val content: String,
    val sender: String, // "USER" or "AI"
    val timestamp: Long,
    val status: String // "SENDING", "SENT", "ERROR"
)

/**
 * Room entity for advice
 */
@Entity(tableName = "advice")
data class AdviceEntity(
    @PrimaryKey
    val id: String,
    val title: String,
    val description: String,
    val category: String,
    val stressLevel: Int,
    val priority: Int,
    val isFavorite: Boolean = false,
    val usedCount: Int = 0,
    val createdAt: Long
)

/**
 * Type converters for Room
 */
class Converters {
    private val gson = Gson()

    @TypeConverter
    fun fromStringList(value: List<String>): String = gson.toJson(value)

    @TypeConverter
    fun toStringList(value: String): List<String> {
        val type = object : TypeToken<List<String>>() {}.type
        return gson.fromJson(value, type) ?: emptyList()
    }

    @TypeConverter
    fun fromStringMap(value: Map<String, Int>): String = gson.toJson(value)

    @TypeConverter
    fun toStringMap(value: String): Map<String, Int> {
        val type = object : TypeToken<Map<String, Int>>() {}.type
        return gson.fromJson(value, type) ?: emptyMap()
    }
}
