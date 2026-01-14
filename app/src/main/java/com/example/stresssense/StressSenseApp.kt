package com.example.stresssense

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class StressSenseApp : Application() {

    override fun onCreate() {
        super.onCreate()
    }
}
