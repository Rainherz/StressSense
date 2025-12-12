package com.example.stresssense

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * Application class for StressSense
 * Initializes Hilt dependency injection
 */
@HiltAndroidApp
class StressSenseApp : Application() {

    override fun onCreate() {
        super.onCreate()
        // Initialize any app-wide configurations here
    }
}
