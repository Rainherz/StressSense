package com.example.stresssense.service.phenotyping

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.AccessibilityServiceInfo
import android.view.KeyEvent
import android.view.accessibility.AccessibilityEvent
import com.example.stresssense.data.local.dao.PhenotypingDao
import com.example.stresssense.data.local.entity.TypingSessionEntity
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Accessibility Service for analyzing typing patterns
 * Tracks typing speed, error rate (backspaces), and rhythm
 * Requires BIND_ACCESSIBILITY_SERVICE permission
 */
@AndroidEntryPoint
class TypingAnalyzerService : AccessibilityService() {

    @Inject
    lateinit var phenotypingDao: PhenotypingDao

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    // Session tracking
    private var sessionStartTime: Long = 0
    private var charCount: Int = 0
    private var backspaceCount: Int = 0
    private var keyPressTimestamps: MutableList<Long> = mutableListOf()
    private var sessionJob: Job? = null

    // Session timeout (ms) - if no typing for this duration, save session
    private val sessionTimeoutMs = 5000L
    private val minSessionChars = 10 // Minimum chars to consider a valid session

    override fun onServiceConnected() {
        super.onServiceConnected()
        
        val info = AccessibilityServiceInfo().apply {
            eventTypes = AccessibilityEvent.TYPE_VIEW_TEXT_CHANGED
            feedbackType = AccessibilityServiceInfo.FEEDBACK_GENERIC
            flags = AccessibilityServiceInfo.FLAG_REQUEST_FILTER_KEY_EVENTS
            notificationTimeout = 100
        }
        serviceInfo = info
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event?.eventType != AccessibilityEvent.TYPE_VIEW_TEXT_CHANGED) return

        val currentTime = System.currentTimeMillis()

        // Start new session if needed
        if (sessionStartTime == 0L) {
            startNewSession(currentTime)
        }

        // Reset session timeout
        resetSessionTimeout()

        // Analyze text change
        val beforeText = event.beforeText?.toString() ?: ""
        val text = event.text?.firstOrNull()?.toString() ?: ""

        when {
            text.length > beforeText.length -> {
                // Characters added
                val charsAdded = text.length - beforeText.length
                charCount += charsAdded
                keyPressTimestamps.add(currentTime)
            }
            text.length < beforeText.length -> {
                // Backspace/delete
                backspaceCount++
                keyPressTimestamps.add(currentTime)
            }
        }
    }

    override fun onKeyEvent(event: KeyEvent?): Boolean {
        event ?: return false

        if (event.action == KeyEvent.ACTION_DOWN) {
            val currentTime = System.currentTimeMillis()

            when (event.keyCode) {
                KeyEvent.KEYCODE_DEL -> {
                    if (sessionStartTime > 0) {
                        backspaceCount++
                        keyPressTimestamps.add(currentTime)
                        resetSessionTimeout()
                    }
                }
            }
        }

        return false // Don't consume the event
    }

    override fun onInterrupt() {
        // Service interrupted
        saveCurrentSession()
    }

    override fun onDestroy() {
        super.onDestroy()
        saveCurrentSession()
        serviceScope.cancel()
    }

    private fun startNewSession(time: Long) {
        sessionStartTime = time
        charCount = 0
        backspaceCount = 0
        keyPressTimestamps.clear()
    }

    private fun resetSessionTimeout() {
        sessionJob?.cancel()
        sessionJob = serviceScope.launch {
            delay(sessionTimeoutMs)
            saveCurrentSession()
        }
    }

    private fun saveCurrentSession() {
        if (sessionStartTime == 0L || charCount < minSessionChars) {
            // Reset without saving if session is too short
            startNewSession(0)
            return
        }

        val sessionEndTime = System.currentTimeMillis()
        val durationMs = sessionEndTime - sessionStartTime

        // Calculate average key press interval
        val avgInterval = if (keyPressTimestamps.size > 1) {
            var totalInterval = 0L
            for (i in 1 until keyPressTimestamps.size) {
                totalInterval += keyPressTimestamps[i] - keyPressTimestamps[i - 1]
            }
            totalInterval / (keyPressTimestamps.size - 1)
        } else {
            0L
        }

        val session = TypingSessionEntity(
            timestamp = sessionStartTime,
            totalChars = charCount,
            backspaceCount = backspaceCount,
            durationMs = durationMs,
            averageIntervalMs = avgInterval
        )

        serviceScope.launch {
            try {
                phenotypingDao.insertTypingSession(session)
            } catch (e: Exception) {
                // Handle silently
            }
        }

        // Reset session
        startNewSession(0)
    }

    companion object {
        /**
         * Check if accessibility service is enabled
         */
        fun isAccessibilityEnabled(context: android.content.Context): Boolean {
            val accessibilityManager = context.getSystemService(
                android.content.Context.ACCESSIBILITY_SERVICE
            ) as? android.view.accessibility.AccessibilityManager

            val enabledServices = android.provider.Settings.Secure.getString(
                context.contentResolver,
                android.provider.Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
            ) ?: return false

            return enabledServices.contains(context.packageName)
        }
    }
}
