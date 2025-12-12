package com.example.stresssense.core.utils

import android.app.AppOpsManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import com.example.stresssense.domain.repository.PermissionsStatus
import com.example.stresssense.service.phenotyping.NotificationTrackerService
import com.example.stresssense.service.phenotyping.TypingAnalyzerService
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Manager for handling special permissions required by the app
 */
@Singleton
class PermissionManager @Inject constructor(
    @ApplicationContext private val context: Context
) {

    /**
     * Check all permissions status
     */
    fun checkAllPermissions(): PermissionsStatus {
        val usageStats = hasUsageStatsPermission()
        val notifications = hasNotificationListenerPermission()
        val accessibility = hasAccessibilityPermission()
        val postNotifications = hasPostNotificationsPermission()

        return PermissionsStatus(
            usageStatsGranted = usageStats,
            notificationListenerGranted = notifications,
            accessibilityGranted = accessibility,
            notificationPermissionGranted = postNotifications,
            allGranted = usageStats && notifications && accessibility && postNotifications
        )
    }

    /**
     * Check if PACKAGE_USAGE_STATS permission is granted
     */
    fun hasUsageStatsPermission(): Boolean {
        val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
        val mode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            appOps.unsafeCheckOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS,
                android.os.Process.myUid(),
                context.packageName
            )
        } else {
            @Suppress("DEPRECATION")
            appOps.checkOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS,
                android.os.Process.myUid(),
                context.packageName
            )
        }
        return mode == AppOpsManager.MODE_ALLOWED
    }

    /**
     * Check if notification listener permission is granted
     */
    fun hasNotificationListenerPermission(): Boolean {
        return NotificationTrackerService.isNotificationAccessEnabled(context)
    }

    /**
     * Check if accessibility service is enabled
     */
    fun hasAccessibilityPermission(): Boolean {
        return TypingAnalyzerService.isAccessibilityEnabled(context)
    }

    /**
     * Check if POST_NOTIFICATIONS permission is granted (Android 13+)
     */
    fun hasPostNotificationsPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) ==
                    android.content.pm.PackageManager.PERMISSION_GRANTED
        } else {
            true // Not required before Android 13
        }
    }

    /**
     * Get intent to open Usage Stats settings
     */
    fun getUsageStatsSettingsIntent(): Intent {
        return Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)
    }

    /**
     * Get intent to open Notification Listener settings
     */
    fun getNotificationListenerSettingsIntent(): Intent {
        return Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
    }

    /**
     * Get intent to open Accessibility settings
     */
    fun getAccessibilitySettingsIntent(): Intent {
        return Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
    }

    /**
     * Get intent to open App Notification settings
     */
    fun getAppNotificationSettingsIntent(): Intent {
        return Intent().apply {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                action = Settings.ACTION_APP_NOTIFICATION_SETTINGS
                putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
            } else {
                action = Settings.ACTION_APPLICATION_DETAILS_SETTINGS
                data = android.net.Uri.parse("package:${context.packageName}")
            }
        }
    }

    /**
     * Get list of missing permissions with descriptions
     */
    fun getMissingPermissions(): List<PermissionInfo> {
        val missing = mutableListOf<PermissionInfo>()
        val status = checkAllPermissions()

        if (!status.usageStatsGranted) {
            missing.add(
                PermissionInfo(
                    type = PermissionType.USAGE_STATS,
                    title = "Estadísticas de uso",
                    description = "Permite analizar el tiempo de pantalla y uso de apps",
                    intent = getUsageStatsSettingsIntent()
                )
            )
        }

        if (!status.notificationListenerGranted) {
            missing.add(
                PermissionInfo(
                    type = PermissionType.NOTIFICATION_LISTENER,
                    title = "Acceso a notificaciones",
                    description = "Permite analizar patrones de notificaciones",
                    intent = getNotificationListenerSettingsIntent()
                )
            )
        }

        if (!status.accessibilityGranted) {
            missing.add(
                PermissionInfo(
                    type = PermissionType.ACCESSIBILITY,
                    title = "Servicio de accesibilidad",
                    description = "Permite analizar patrones de tipeo",
                    intent = getAccessibilitySettingsIntent()
                )
            )
        }

        return missing
    }
}

/**
 * Types of special permissions
 */
enum class PermissionType {
    USAGE_STATS,
    NOTIFICATION_LISTENER,
    ACCESSIBILITY,
    POST_NOTIFICATIONS
}

/**
 * Information about a permission
 */
data class PermissionInfo(
    val type: PermissionType,
    val title: String,
    val description: String,
    val intent: Intent
)
