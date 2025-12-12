package com.example.stresssense.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log

/**
 * Broadcast receiver to restart services after device boot
 */
class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context?, intent: Intent?) {
        if (intent?.action == Intent.ACTION_BOOT_COMPLETED) {
            Log.d("BootReceiver", "Device booted, services will be started by Hilt")
            // Services are started automatically by the system when needed
            // NotificationListenerService and AccessibilityService are managed by Android
        }
    }
}
