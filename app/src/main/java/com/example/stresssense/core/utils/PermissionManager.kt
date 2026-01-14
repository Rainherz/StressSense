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

@Singleton
class PermissionManager @Inject constructor(
    @ApplicationContext private val context: Context
) {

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

    fun hasNotificationListenerPermission(): Boolean {
        return NotificationTrackerService.isNotificationAccessEnabled(context)
    }

    fun hasAccessibilityPermission(): Boolean {
        return TypingAnalyzerService.isAccessibilityEnabled(context)
    }

    fun hasPostNotificationsPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) ==
                    android.content.pm.PackageManager.PERMISSION_GRANTED
        } else {
            true // Not required before Android 13
        }
    }

    fun getUsageStatsSettingsIntent(): Intent {
        return Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)
    }

    fun getNotificationListenerSettingsIntent(): Intent {
        return Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
    }

    fun getAccessibilitySettingsIntent(): Intent {
        return Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
    }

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

enum class PermissionType {
    USAGE_STATS,
    NOTIFICATION_LISTENER,
    ACCESSIBILITY,
    POST_NOTIFICATIONS
}

data class PermissionInfo(
    val type: PermissionType,
    val title: String,
    val description: String,
    val intent: Intent
)
