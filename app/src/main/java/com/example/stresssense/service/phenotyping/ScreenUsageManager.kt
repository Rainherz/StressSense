package com.example.stresssense.service.phenotyping

import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.pm.PackageManager
import com.example.stresssense.core.utils.DateTimeUtils
import com.example.stresssense.data.local.dao.PhenotypingDao
import com.example.stresssense.data.local.entity.AppUsageEntity
import com.example.stresssense.data.local.entity.ScreenUsageEventEntity
import com.example.stresssense.domain.model.AppCategory
import com.example.stresssense.domain.model.AppUsageInfo
import com.example.stresssense.domain.model.ScreenUsageMetrics
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Manager for collecting screen usage and app usage statistics
 * Uses UsageStatsManager API
 */
@Singleton
class ScreenUsageManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val phenotypingDao: PhenotypingDao
) {
    private val usageStatsManager: UsageStatsManager? by lazy {
        context.getSystemService(Context.USAGE_STATS_SERVICE) as? UsageStatsManager
    }

    private val packageManager: PackageManager by lazy {
        context.packageManager
    }

    /**
     * Check if usage stats permission is granted
     */
    fun hasUsageStatsPermission(): Boolean {
        val usageStats = usageStatsManager?.queryUsageStats(
            UsageStatsManager.INTERVAL_DAILY,
            System.currentTimeMillis() - 1000 * 60,
            System.currentTimeMillis()
        )
        return usageStats?.isNotEmpty() == true
    }

    /**
     * Collect screen usage metrics for a time range
     */
    suspend fun getScreenUsageMetrics(
        startTime: Long = DateTimeUtils.getStartOfDay(),
        endTime: Long = System.currentTimeMillis()
    ): ScreenUsageMetrics = withContext(Dispatchers.IO) {
        if (!hasUsageStatsPermission()) {
            return@withContext ScreenUsageMetrics()
        }

        val events = mutableListOf<UsageEvents.Event>()
        val usageEvents = usageStatsManager?.queryEvents(startTime, endTime)
        
        var screenOnTime = 0L
        var lastScreenOnTimestamp = 0L
        var unlockCount = 0
        var sessionCount = 0
        var totalSessionDuration = 0L

        while (usageEvents?.hasNextEvent() == true) {
            val event = UsageEvents.Event()
            usageEvents.getNextEvent(event)
            
            when (event.eventType) {
                UsageEvents.Event.SCREEN_INTERACTIVE -> {
                    lastScreenOnTimestamp = event.timeStamp
                    sessionCount++
                }
                UsageEvents.Event.SCREEN_NON_INTERACTIVE -> {
                    if (lastScreenOnTimestamp > 0) {
                        val sessionDuration = event.timeStamp - lastScreenOnTimestamp
                        screenOnTime += sessionDuration
                        totalSessionDuration += sessionDuration
                        lastScreenOnTimestamp = 0
                    }
                }
                UsageEvents.Event.KEYGUARD_HIDDEN -> {
                    unlockCount++
                }
            }
            events.add(event)
        }

        // If screen is still on, count time until now
        if (lastScreenOnTimestamp > 0) {
            screenOnTime += endTime - lastScreenOnTimestamp
        }

        val durationHours = (endTime - startTime).toFloat() / (1000 * 60 * 60)
        val sessionsPerHour = if (durationHours > 0) sessionCount / durationHours else 0f
        val avgSessionDuration = if (sessionCount > 0) totalSessionDuration / sessionCount else 0L

        // Get last unlock time from database
        val lastUnlock = phenotypingDao.getLastUnlock()?.timestamp ?: 0L

        ScreenUsageMetrics(
            totalScreenTimeMs = screenOnTime,
            unlockCount = unlockCount,
            sessionsPerHour = sessionsPerHour,
            averageSessionDurationMs = avgSessionDuration,
            lastUnlockTime = lastUnlock
        )
    }

    /**
     * Record a screen event (called by broadcast receiver)
     */
    suspend fun recordScreenEvent(eventType: String, timestamp: Long = System.currentTimeMillis()) {
        withContext(Dispatchers.IO) {
            phenotypingDao.insertScreenEvent(
                ScreenUsageEventEntity(
                    timestamp = timestamp,
                    eventType = eventType
                )
            )
        }
    }

    /**
     * Get app usage statistics for a time range
     */
    suspend fun getAppUsage(
        startTime: Long = DateTimeUtils.getStartOfDay(),
        endTime: Long = System.currentTimeMillis()
    ): List<AppUsageInfo> = withContext(Dispatchers.IO) {
        if (!hasUsageStatsPermission()) {
            return@withContext emptyList()
        }

        val usageStatsList = usageStatsManager?.queryUsageStats(
            UsageStatsManager.INTERVAL_DAILY,
            startTime,
            endTime
        ) ?: return@withContext emptyList()

        usageStatsList
            .filter { it.totalTimeInForeground > 0 }
            .map { stats ->
                val appName = getAppName(stats.packageName)

                AppUsageInfo(
                    packageName = stats.packageName,
                    appName = appName,
                    usageTimeMs = stats.totalTimeInForeground,
                    launchCount = 1, // UsageStats doesn't provide this directly
                    lastUsed = stats.lastTimeUsed,
                    category = categorizeApp(stats.packageName)
                )
            }
            .sortedByDescending { it.usageTimeMs }
    }

    /**
     * Get human-readable app name from package name
     */
    private fun getAppName(packageName: String): String {
        // First try to get from PackageManager
        try {
            val appInfo = packageManager.getApplicationInfo(packageName, 0)
            val label = packageManager.getApplicationLabel(appInfo).toString()
            // Only use if it's different from package name
            if (label != packageName && label.isNotBlank()) {
                return label
            }
        } catch (e: Exception) {
            // Fall through to known apps mapping
        }

        // Fallback: Map known package names to friendly names
        return knownApps[packageName] ?: extractAppNameFromPackage(packageName)
    }

    /**
     * Extract a readable name from package name as last resort
     */
    private fun extractAppNameFromPackage(packageName: String): String {
        // Get last part of package name and capitalize
        val parts = packageName.split(".")
        val name = parts.lastOrNull() ?: packageName
        return name.replaceFirstChar { it.uppercase() }
            .replace("_", " ")
    }

    companion object {
        /**
         * Mapping of known package names to friendly app names
         */
        private val knownApps = mapOf(
            // Social Media
            "com.facebook.katana" to "Facebook",
            "com.facebook.lite" to "Facebook Lite",
            "com.facebook.orca" to "Messenger",
            "com.instagram.android" to "Instagram",
            "com.twitter.android" to "Twitter/X",
            "com.zhiliaoapp.musically" to "TikTok",
            "com.ss.android.ugc.trill" to "TikTok",
            "com.zhiliaoapp.music" to "TikTok",
            "com.snapchat.android" to "Snapchat",
            "com.linkedin.android" to "LinkedIn",
            "com.pinterest" to "Pinterest",
            "com.reddit.frontpage" to "Reddit",
            
            // Communication
            "com.whatsapp" to "WhatsApp",
            "com.whatsapp.w4b" to "WhatsApp Business",
            "org.telegram.messenger" to "Telegram",
            "com.discord" to "Discord",
            "com.Slack" to "Slack",
            "com.skype.raider" to "Skype",
            "us.zoom.videomeetings" to "Zoom",
            "com.google.android.apps.meetings" to "Google Meet",
            
            // Entertainment
            "com.google.android.youtube" to "YouTube",
            "com.youtube.music" to "YouTube Music",
            "com.netflix.mediaclient" to "Netflix",
            "com.spotify.music" to "Spotify",
            "com.amazon.avod.thirdpartyclient" to "Prime Video",
            "com.disney.disneyplus" to "Disney+",
            "tv.twitch.android.app" to "Twitch",
            
            // Productivity
            "com.google.android.apps.docs" to "Google Docs",
            "com.google.android.apps.docs.editors.docs" to "Google Docs",
            "com.google.android.apps.docs.editors.sheets" to "Google Sheets",
            "com.google.android.apps.docs.editors.slides" to "Google Slides",
            "com.microsoft.office.word" to "Word",
            "com.microsoft.office.excel" to "Excel",
            "com.microsoft.office.powerpoint" to "PowerPoint",
            "com.microsoft.teams" to "Microsoft Teams",
            "notion.id" to "Notion",
            "com.todoist" to "Todoist",
            
            // Google Apps
            "com.google.android.gm" to "Gmail",
            "com.google.android.apps.maps" to "Google Maps",
            "com.google.android.apps.photos" to "Google Photos",
            "com.google.android.calendar" to "Google Calendar",
            "com.android.chrome" to "Chrome",
            "com.google.android.googlequicksearchbox" to "Google",
            
            // System/Utilities
            "com.android.settings" to "Configuración",
            "com.android.vending" to "Play Store",
            "com.google.android.apps.messaging" to "Mensajes",
            "com.android.dialer" to "Teléfono",
            "com.android.contacts" to "Contactos",
            "com.android.camera" to "Cámara",
            "com.android.gallery3d" to "Galería",
            "com.android.calculator2" to "Calculadora"
        )
    }

    /**
     * Get top N most used apps
     */
    suspend fun getTopApps(
        limit: Int = 10,
        startTime: Long = DateTimeUtils.getStartOfDay(),
        endTime: Long = System.currentTimeMillis()
    ): List<AppUsageInfo> {
        return getAppUsage(startTime, endTime).take(limit)
    }

    /**
     * Save app usage snapshot to database
     */
    suspend fun saveAppUsageSnapshot() = withContext(Dispatchers.IO) {
        val today = DateTimeUtils.getStartOfDay()
        val appUsage = getAppUsage(today)

        val entities = appUsage.map { app ->
            AppUsageEntity(
                date = today,
                packageName = app.packageName,
                appName = app.appName,
                usageTimeMs = app.usageTimeMs,
                launchCount = app.launchCount,
                category = app.category.name,
                lastUsed = app.lastUsed
            )
        }

        phenotypingDao.insertAppUsageList(entities)
    }

    /**
     * Categorize an app based on its package name
     * This is a simplified categorization - in production, use Play Store API
     */
    private fun categorizeApp(packageName: String): AppCategory {
        return when {
            // Social Media
            packageName.contains("facebook") || 
            packageName.contains("instagram") ||
            packageName.contains("twitter") || 
            packageName.contains("tiktok") ||
            packageName.contains("snapchat") ||
            packageName.contains("linkedin") -> AppCategory.SOCIAL_MEDIA

            // Communication
            packageName.contains("whatsapp") ||
            packageName.contains("telegram") ||
            packageName.contains("messenger") ||
            packageName.contains("discord") ||
            packageName.contains("slack") -> AppCategory.COMMUNICATION

            // Entertainment
            packageName.contains("youtube") ||
            packageName.contains("netflix") ||
            packageName.contains("spotify") ||
            packageName.contains("twitch") -> AppCategory.ENTERTAINMENT

            // Games
            packageName.contains("game") ||
            packageName.contains("games") -> AppCategory.GAMES

            // Productivity
            packageName.contains("docs") ||
            packageName.contains("sheets") ||
            packageName.contains("office") ||
            packageName.contains("notion") ||
            packageName.contains("trello") -> AppCategory.PRODUCTIVITY

            // Education
            packageName.contains("duolingo") ||
            packageName.contains("coursera") ||
            packageName.contains("udemy") ||
            packageName.contains("classroom") -> AppCategory.EDUCATION

            // Health
            packageName.contains("health") ||
            packageName.contains("fitness") ||
            packageName.contains("calm") ||
            packageName.contains("headspace") -> AppCategory.HEALTH

            else -> AppCategory.OTHER
        }
    }
}
