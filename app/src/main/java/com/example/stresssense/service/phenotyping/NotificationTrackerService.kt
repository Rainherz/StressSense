package com.example.stresssense.service.phenotyping

import android.app.Notification
import android.content.Intent
import android.os.IBinder
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.example.stresssense.data.local.dao.PhenotypingDao
import com.example.stresssense.data.local.entity.NotificationEventEntity
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

/**
 * Service that listens to all notifications and tracks interaction patterns
 * Requires BIND_NOTIFICATION_LISTENER_SERVICE permission
 */
@AndroidEntryPoint
class NotificationTrackerService : NotificationListenerService() {

    @Inject
    lateinit var phenotypingDao: PhenotypingDao

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    
    // Track pending notifications for response time calculation
    private val pendingNotifications = mutableMapOf<String, Long>()

    override fun onBind(intent: Intent?): IBinder? {
        return super.onBind(intent)
    }

    override fun onCreate() {
        super.onCreate()
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
    }

    /**
     * Called when a notification is posted
     */
    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        sbn ?: return

        val packageName = sbn.packageName
        val notification = sbn.notification
        val category = notification.category ?: "unknown"
        val notificationId = "${sbn.id}_${sbn.postTime}"

        // Store notification arrival time for response time tracking
        pendingNotifications[notificationId] = sbn.postTime

        // Get notification category/channel
        val channelId = notification.channelId ?: "default"

        serviceScope.launch {
            try {
                phenotypingDao.insertNotificationEvent(
                    NotificationEventEntity(
                        timestamp = sbn.postTime,
                        packageName = packageName,
                        category = categorizeNotification(category, packageName),
                        notificationId = notificationId,
                        wasOpened = false,
                        responseTimeMs = 0,
                        wasIgnored = false
                    )
                )
            } catch (e: Exception) {
                // Handle exception silently to not crash the service
            }
        }
    }

    /**
     * Called when a notification is removed (dismissed or opened)
     */
    override fun onNotificationRemoved(sbn: StatusBarNotification?, rankingMap: RankingMap?, reason: Int) {
        sbn ?: return

        val notificationId = "${sbn.id}_${sbn.postTime}"
        val arrivalTime = pendingNotifications.remove(notificationId) ?: return
        val responseTime = System.currentTimeMillis() - arrivalTime

        serviceScope.launch {
            try {
                when (reason) {
                    REASON_CLICK -> {
                        // User clicked/opened the notification
                        phenotypingDao.markNotificationOpened(notificationId, responseTime)
                    }
                    REASON_CANCEL, REASON_CANCEL_ALL -> {
                        // User dismissed/cancelled the notification
                        if (responseTime > 300000) { // > 5 minutes without interaction
                            phenotypingDao.markNotificationIgnored(notificationId)
                        } else {
                            phenotypingDao.markNotificationOpened(notificationId, responseTime)
                        }
                    }
                    REASON_TIMEOUT, REASON_APP_CANCEL, REASON_APP_CANCEL_ALL -> {
                        // App cancelled or timeout - consider as ignored
                        phenotypingDao.markNotificationIgnored(notificationId)
                    }
                }
            } catch (e: Exception) {
                // Handle exception silently
            }
        }
    }

    /**
     * Categorize notification based on category and package name
     */
    private fun categorizeNotification(category: String?, packageName: String): String {
        return when {
            category == Notification.CATEGORY_MESSAGE ||
            packageName.contains("whatsapp") ||
            packageName.contains("messenger") ||
            packageName.contains("telegram") -> "message"

            category == Notification.CATEGORY_SOCIAL ||
            packageName.contains("instagram") ||
            packageName.contains("twitter") ||
            packageName.contains("facebook") -> "social"

            category == Notification.CATEGORY_EMAIL -> "email"

            category == Notification.CATEGORY_CALL -> "call"

            category == Notification.CATEGORY_ALARM ||
            category == Notification.CATEGORY_REMINDER -> "reminder"

            category == Notification.CATEGORY_PROMO -> "promotion"

            else -> "other"
        }
    }

    companion object {
        /**
         * Check if notification listener service is enabled
         */
        fun isNotificationAccessEnabled(context: android.content.Context): Boolean {
            val enabledListeners = android.provider.Settings.Secure.getString(
                context.contentResolver,
                "enabled_notification_listeners"
            )
            return enabledListeners?.contains(context.packageName) == true
        }
    }
}
