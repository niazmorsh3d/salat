package com.example

import android.app.Application
import com.example.notifications.AdhanNotificationHelper

class NoorSalahApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        AdhanNotificationHelper.ensureChannels(this)
    }
}
